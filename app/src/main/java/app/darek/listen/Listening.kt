package app.darek.listen

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.os.SystemClock
import android.telecom.TelecomManager
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.core.content.ContextCompat
import app.darek.speak.LoadedLine
import app.darek.speak.PlaybackEnd
import app.darek.speak.ReplyPlayer
import app.darek.speak.Voice
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.vosk.Model
import java.util.concurrent.ConcurrentHashMap

/**
 * Listening (`CONTEXT.md`): the microphone open and the enabled Commands able to fire. Held by
 * `AppContainer`, so the model and the voice stay loaded between starts; [ListeningService] keeps it
 * running with the screen off (ADR-0010).
 *
 * Each Command ends the recording before Darek speaks and starts a new one when his Reply is
 * finished, so he never hears a Reply. Only *„No?"*, the answer to his name, plays with the microphone
 * open, since it comes while the Command is still being said (ADR-0011).
 */
class Listening(
    context: Context,
    scope: CoroutineScope,
    private val models: LoadedModel,
    private val volume: () -> Float,
    /** What a Command whose action builds its own Reply says (`Action.speaksReply`), such as the weather. */
    private val built: suspend (Command) -> Line,
    /** Read when the cancel window ends, so a Number cleared meanwhile is not dialled. */
    private val numberFor: suspend (Command) -> String?,
    /** The Reply the user wrote, read when the Command fires, so an edit needs no restart. */
    private val replyFor: suspend (Command) -> String?,
    /** Whether Darek's own screen is in the foreground, which ADR-0011's unheard-Reply rule reads. */
    private val onScreen: () -> Boolean,
) {
    enum class Phase { OFF, PREPARING, ON }

    data class State(
        val phase: Phase = Phase.OFF,
        val lastReply: String? = null,
        val failed: Boolean = false,
        /** A partial result holds the Persona's name: it shows it is hearing before the Command is finished. */
        val hearingName: Boolean = false,
        val hearing: Hearing = Hearing.HEARS,
        /** The last Command that calls did not call; shown in the notification until another Command fires. */
        val refused: DialRefusal? = null,
    )

    private val appContext = context.applicationContext
    private val audio = appContext.getSystemService(AudioManager::class.java)
    private val mutableState = MutableStateFlow(State())
    val state: StateFlow<State> = mutableState.asStateFlow()

    @Volatile private var voice: Pair<Persona, Voice>? = null

    private val voiceLoading = Mutex()

    private val airtime = Airtime()

    private val rendered = ConcurrentHashMap<Pair<Persona, String>, ShortArray>()

    @Volatile private var lastNotUnderstood: Line? = null

    @Volatile private var cancelWindow: CancelWindow? = null

    private data class Wanted(
        val enabled: Set<Command>,
        val decoys: List<String>,
        val persona: Persona,
    )

    private val runs =
        LatestRun<Wanted>(scope, { listen(it.enabled, it.decoys, it.persona) }) {
            mutableState.update { it.copy(phase = Phase.OFF, hearingName = false, hearing = Hearing.HEARS) }
        }

    /** [text] is null for a Command whose Reply is built after the recording has ended. */
    private data class Answer(
        val label: String,
        val text: String?,
        val command: Command? = null,
    ) {
        val calls: Boolean get() = command?.calls == true
    }

    /** True from [start] until Listening is stopped or fails. */
    val running: Flow<Boolean> get() = runs.requested

    /** Started again under another Persona, a running Listening restarts (ADR-0016). */
    fun start(
        enabled: Set<Command>,
        decoys: List<String>,
        persona: Persona,
    ) {
        if (enabled.isEmpty()) return
        runs.run(Wanted(enabled, decoys, persona))
    }

    /** A running Listening restarts under [persona]; a stopped one stays stopped (ADR-0016). */
    fun switchTo(persona: Persona) = runs.change { it.copy(persona = persona) }

    /** A fucha switched on or off is a new grammar, like a Persona switch (phase-F.md section 0). */
    fun switchTo(
        enabled: Set<Command>,
        decoys: List<String>,
    ) = runs.change { it.copy(enabled = enabled, decoys = decoys) }

    fun stop() {
        if (cancelWindow?.listeningStopped() == CancelWindow.Decision.STOPPED) {
            Log.i(TAG, "cancel window=${CancelWindow.Decision.STOPPED}")
        }
        runs.stop()
    }

    private suspend fun listen(
        enabled: Set<Command>,
        decoys: List<String>,
        persona: Persona,
    ) {
        if (ContextCompat.checkSelfPermission(appContext, Manifest.permission.RECORD_AUDIO) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        mutableState.update { it.copy(phase = Phase.PREPARING, failed = false, refused = null) }
        var nameAnswer: LoadedLine? = null
        try {
            coroutineScope {
                val loaded = models.get()
                val replies = enabled.mapNotNull { command -> replyFor(command)?.let(::Line) ?: command.reply }
                withContext(Dispatchers.Default) {
                    voiceLoading.withLock { prepareVoice(persona) }
                    renderAhead(persona, replies)
                }
                withContext(Dispatchers.Default) { renderAhead(persona, listOf(NAME_HEARD)) }
                // An answer that cannot load or play costs the hint, never Listening.
                nameAnswer =
                    rendered[persona to NAME_HEARD.by(persona)]?.let { samples ->
                        runCatching { LoadedLine(samples) }
                            .onFailure { Log.e(TAG, "name answer failed to load", it) }
                            .getOrNull()
                    }
                if (enabled.any { it.calls }) {
                    withContext(Dispatchers.Default) {
                        renderAhead(persona, NOT_UNDERSTOOD.take(1) + CALL_CANCELLED + CALL_FAILED)
                    }
                    launch(Dispatchers.Default) { renderAhead(persona, NOT_UNDERSTOOD.drop(1)) }
                }
                val grammar = Grammar.json(enabled, decoys, persona, ListeningExtras.phrases(persona))
                mutableState.update { it.copy(phase = Phase.ON) }
                while (true) {
                    pauseWhileInCall()
                    airtime.listen {
                        val nameHeard = NameHeard(persona.word)
                        val answer =
                            try {
                                merge(
                                    Recogniser(loaded)
                                        .heard(
                                            grammar,
                                            holdAfter = persona.word,
                                            onRecording = ::recordingStarted,
                                            onHears = ::hears,
                                        ).onEach { heard ->
                                            val hearing = heard is Heard.Partial && persona.word in heard.tokens
                                            mutableState.update { it.copy(hearingName = hearing) }
                                            if (nameHeard.isFirst(heard)) answerName(nameAnswer)
                                        }.filterIsInstance<Heard.Final>()
                                        .mapNotNull { answerTo(it.tokens, enabled, persona) },
                                    callStarted(),
                                    playStarted(),
                                ).first()
                            } catch (e: MicrophoneUnavailable) {
                                Log.e(TAG, "microphone unavailable, trying again", e)
                                hears(false)
                                delay(MICROPHONE_RETRY_MS)
                                null
                            }
                        if (answer == null) return@listen
                        Log.i(TAG, "reaction=${answer.label}")
                        mutableState.update { it.copy(hearingName = false, refused = null) }
                        val text = answer.text ?: built(checkNotNull(answer.command)).by(persona)
                        if (answer.command?.action?.speaksReply == true) {
                            withContext(Dispatchers.Default) { renderAhead(persona, listOf(Line(text))) }
                        }
                        mutableState.update { it.copy(lastReply = text) }
                        if (answer.calls) {
                            callPlaced(loaded, grammar, persona, checkNotNull(answer.command), text)
                        } else {
                            Log.i(VOICE_TAG, "reply reaction=${answer.label} end=${speak(persona, text)}")
                        }
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.e(TAG, "listening failed", e)
            mutableState.update { it.copy(failed = true) }
        } finally {
            nameAnswer?.close()
        }
    }

    private fun inCall(): Boolean = inCall(audio.mode)

    /** The microphone is freed for the call and taken back when the call ends (phase-2.md, section 3). */
    private suspend fun pauseWhileInCall() {
        if (inCall()) {
            Log.i(TAG, "paused for a call")
            mutableState.update { it.copy(hearing = Hearing.PAUSED_FOR_CALL, hearingName = false) }
            while (inCall()) delay(CALL_POLL_MS)
            Log.i(TAG, "call ended, listening again")
        }
    }

    /** Only a recording that has started clears *paused* or *cannot hear*; a zero run sets the latter again. */
    private fun recordingStarted() = mutableState.update { it.copy(hearing = Hearing.HEARS) }

    private fun callStarted(): Flow<Answer?> =
        flow {
            while (!inCall()) delay(CALL_POLL_MS)
            emit(null)
        }

    private fun playStarted(): Flow<Answer?> =
        flow {
            airtime.playWanted()
            emit(null)
        }

    private fun hears(hears: Boolean) {
        Log.i(TAG, "microphone hears=$hears")
        mutableState.update { it.copy(hearing = if (hears) Hearing.HEARS else Hearing.CANNOT_HEAR) }
    }

    private fun answerName(line: LoadedLine?) {
        val outcome =
            when {
                line == null -> "none"
                else ->
                    runCatching { line.play(volume()) }.fold(
                        onSuccess = { "played" },
                        onFailure = {
                            Log.e(TAG, "name answer failed to play", it)
                            "failed"
                        },
                    )
            }
        Log.i(TAG, "name heard answer=$outcome")
    }

    private suspend fun answerTo(
        tokens: List<String>,
        enabled: Set<Command>,
        persona: Persona,
    ): Answer? {
        val reaction = reactionTo(tokens, enabled, persona)
        if (reaction is Reaction.Fires) {
            val command = reaction.command
            return Answer(command.label, replyFor(command) ?: command.reply?.by(persona), command)
        }
        ListeningExtras.reply(appContext, tokens, persona)?.let { return Answer("EXTRA", it) }
        return when (reaction) {
            null, is Reaction.Fires -> null
            Reaction.Corrected -> Answer("CORRECTED", persona.correction)
            Reaction.NotUnderstood -> Answer("NOT_UNDERSTOOD", pickNotUnderstood(persona))
            Reaction.NotConfigured -> Answer("NOT_CONFIGURED", NOT_CONFIGURED.by(persona))
        }
    }

    private fun pickNotUnderstood(persona: Persona): String {
        val ready =
            NOT_UNDERSTOOD
                .filter { rendered.containsKey(persona to it.by(persona)) }
                .ifEmpty { NOT_UNDERSTOOD.take(1) }
        return ready
            .filter { it != lastNotUnderstood }
            .ifEmpty { ready }
            .random()
            .also { lastNotUnderstood = it }
            .by(persona)
    }

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    private suspend fun callPlaced(
        model: Model,
        grammar: String,
        persona: Persona,
        command: Command,
        text: String,
    ) {
        val window = CancelWindow().also { cancelWindow = it }
        var reply = PlaybackEnd.FAILED
        val decision =
            try {
                reply = speak(persona, text)
                Log.i(VOICE_TAG, "reply reaction=${command.label} end=$reply")
                val replyEnded = SystemClock.elapsedRealtime()
                merge(
                    Recogniser(model)
                        .heard(grammar, onRecording = {
                            val now = SystemClock.elapsedRealtime()
                            window.recordingStarted(now)
                            Log.i(TAG, "cancel window open startup=${now - replyEnded}ms")
                        }, onHears = { if (!it) window.cannotHear() })
                        .map { window.heard(it.tokens, SystemClock.elapsedRealtime()) }
                        .catch { e ->
                            if (e is CancellationException) throw e
                            Log.e(TAG, "cancel window could not listen", e)
                            emit(window.cannotHear())
                        },
                    flow {
                        while (true) {
                            delay(WINDOW_TICK_MS)
                            emit(window.tick(SystemClock.elapsedRealtime()))
                        }
                    },
                ).first { it != CancelWindow.Decision.WAIT }
            } finally {
                cancelWindow = null
            }
        Log.i(TAG, "cancel window=$decision")
        when (decision) {
            CancelWindow.Decision.DIAL -> {
                currentCoroutineContext().ensureActive()
                when {
                    !dialsAfter(reply, onScreen()) -> refuse(DialRefusal.UNHEARD_REPLY)
                    !dial(numberFor(command)) -> {
                        refuse(DialRefusal.FAILED)
                        say(persona, CALL_FAILED)
                    }
                }
            }
            CancelWindow.Decision.CANCELLED -> say(persona, CALL_CANCELLED)
            CancelWindow.Decision.CANNOT_HEAR -> {
                hears(false)
                refuse(DialRefusal.FAILED)
                say(persona, CALL_FAILED)
            }
            CancelWindow.Decision.STOPPED, CancelWindow.Decision.WAIT -> Unit
        }
    }

    private fun refuse(refusal: DialRefusal) {
        Log.i(TAG, "dial refused=$refusal")
        mutableState.update { it.copy(refused = refusal) }
    }

    // A denied CALL_PHONE is a failed dial, said and shown like any other (ADR-0011).
    @SuppressLint("MissingPermission")
    private fun dial(number: String?): Boolean {
        if (number == null) return false
        return runCatching {
            appContext
                .getSystemService(TelecomManager::class.java)
                .placeCall(Uri.fromParts("tel", number, null), null)
        }.onFailure { Log.e(TAG, "dial failed", it) }.isSuccess
    }

    private suspend fun say(
        persona: Persona,
        line: Line,
    ) {
        val text = line.by(persona)
        mutableState.update { it.copy(lastReply = text) }
        Log.i(VOICE_TAG, "reply end=${speak(persona, text)}")
    }

    /**
     * *Play* in the Reply editor: [persona]'s voice, loaded here when Listening has not loaded it yet,
     * and never while Listening records ([Airtime]).
     */
    suspend fun play(
        persona: Persona,
        text: String,
    ): PlaybackEnd {
        withContext(Dispatchers.Default) { voiceLoading.withLock { prepareVoice(persona) } }
        return airtime.play { speak(persona, text) }
    }

    private suspend fun speak(
        persona: Persona,
        text: String,
    ): PlaybackEnd {
        val samples =
            rendered[persona to text]
                ?: voice
                    ?.takeIf { it.first == persona }
                    ?.let { (_, loaded) -> withContext(Dispatchers.Default) { synthesized(loaded, text) } }
                ?: return PlaybackEnd.FAILED
        return ReplyPlayer.play(samples, volume())
    }

    // A voice that fails to load or to synthesize leaves the Replies shown but silent; Listening
    // goes on, and the next start tries again. Only the chosen Persona's voice is held (ADR-0016).
    private suspend fun prepareVoice(persona: Persona) {
        if (voice?.first == persona) return
        voice?.second?.close()
        voice = null
        val started = SystemClock.elapsedRealtime()
        voice =
            runCatching { Voice.load(appContext, persona.voice, persona.voiceScales) }
                .onFailure { Log.e(VOICE_TAG, "voice failed to load", it) }
                .getOrNull()
                ?.let { persona to it } ?: return
        renderAhead(persona, listOf(NOT_CONFIGURED, Line(persona.correction)))
        Log.i(VOICE_TAG, "persona=$persona ready=${SystemClock.elapsedRealtime() - started}ms")
    }

    private suspend fun renderAhead(
        persona: Persona,
        lines: List<Line>,
    ) {
        val (owner, loaded) = voice ?: return
        if (owner != persona) return
        for (line in lines) {
            currentCoroutineContext().ensureActive()
            val key = persona to line.by(persona)
            if (rendered.containsKey(key)) continue
            synthesized(loaded, key.second)?.let { rendered[key] = it }
        }
    }

    private fun synthesized(
        loaded: Voice,
        text: String,
    ): ShortArray? =
        runCatching { loaded.synthesize(text) }
            .onFailure { Log.e(VOICE_TAG, "synthesis failed", it) }
            .getOrNull()

    private companion object {
        const val TAG = "DarekListen"
        const val VOICE_TAG = "DarekVoice"
        const val WINDOW_TICK_MS = 50L
        const val CALL_POLL_MS = 500L
        const val MICROPHONE_RETRY_MS = 2_000L
    }
}
