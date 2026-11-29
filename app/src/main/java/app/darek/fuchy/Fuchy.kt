package app.darek.fuchy

import android.util.Log
import app.darek.data.AppPreferences
import app.darek.listen.Command
import app.darek.listen.ListenFor
import app.darek.listen.commandDecoys
import app.darek.listen.enabledCommands
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.security.PublicKey

/**
 * [on] is what the user switched; [isOn] decides whether it counts. [granted] holds the per-fucha
 * grants; [numbers] each Command that calls by its ID, normalised (`Number.normalised`); [replies] the
 * Replies the user wrote, by Command ID (`WrittenReply`).
 */
@Serializable
data class FuchaState(
    val on: Boolean,
    val granted: Set<Permission> = emptySet(),
    val city: City? = null,
    val numbers: Map<String, String> = emptyMap(),
    val replies: Map<String, String> = emptyMap(),
)

/** [off] was switched off because it can never be on beside [by], which was switched on. */
data class SwitchedOff(
    val off: Fucha,
    val by: Fucha,
)

/** *The city you chose* (phase-F.md section 5): picked from the geocoding search, sent as its coordinates. */
@Serializable
data class City(
    val name: String,
    val region: String? = null,
    val latitude: Double,
    val longitude: Double,
)

/**
 * The fuchy on this phone: Darek's own, then each installed file in [dir], kept as it came so its
 * signature is checked again on every start (phase-F.md section 2). A fucha with no stored state is
 * on only if it is Darek's own. Its words were checked against the model at install, so a start does
 * not wait for the model to load.
 */
class Fuchy(
    private val dir: File,
    private val own: Fucha,
    private val preferences: AppPreferences,
    private val key: PublicKey = FuchyKey.maksForge,
) {
    private val files = MutableStateFlow<List<Fucha>?>(null)
    private val writes = Mutex()
    private val switchOffs = MutableSharedFlow<SwitchedOff>(extraBufferCapacity = 16)

    /** Whichever screen switched a fucha on, *Fuchy* tells the user what that turned off. */
    val switchedOff: SharedFlow<SwitchedOff> = switchOffs.asSharedFlow()

    val installed: Flow<List<Installed>> =
        combine(files.filterNotNull(), preferences.fuchy, preferences.grantDefaults) { files, states, defaults ->
            (listOf(own) + files).map { Installed(it, isOn(it, states[it.id], defaults), states[it.id]) }
        }

    val on: Flow<List<Fucha>> = installed.map { all -> all.filter { it.on }.map { it.fucha } }.distinctUntilChanged()

    val listenFor: Flow<ListenFor> = installed.map(::listenFor).distinctUntilChanged()

    val enabled: Flow<Set<Command>> = listenFor.map { it.enabled }.distinctUntilChanged()

    suspend fun load() = writes.withLock { if (files.value == null) files.value = read() }

    /** Throws [IOException] when the file cannot be saved, leaving no partial file and the state untouched. */
    suspend fun install(
        file: ByteArray,
        plan: InstallPlan,
    ) = writes.withLock {
        val id = plan.candidate.id
        withContext(Dispatchers.IO) {
            dir.mkdirs()
            val partial = File(dir, "$id.tmp")
            try {
                FileOutputStream(partial).use { output ->
                    output.write(file)
                    output.fd.sync()
                }
                if (!partial.renameTo(fileOf(id))) throw IOException("could not rename $partial")
            } catch (e: IOException) {
                partial.delete()
                throw e
            }
        }
        preferences.editFuchy { states -> states + (id to stateAfter(plan, states[id])) }
        files.value = files.value.orEmpty().filter { it.id != id } + plan.candidate
    }

    suspend fun remove(id: String) =
        writes.withLock {
            withContext(Dispatchers.IO) { fileOf(id).delete() }
            preferences.editFuchy { it - id }
            files.value = files.value.orEmpty().filter { it.id != id }
        }

    /** Switches [fucha] on and off what can never be on beside it, told on [switchedOff] (ADR-0015). */
    suspend fun switchOn(fucha: Fucha) {
        val turnsOff = switchingOn(fucha, installed.first()).turnsOff
        switch(mapOf(fucha.id to true) + turnsOff.associate { it.id to false })
        turnsOff.forEach { switchOffs.emit(SwitchedOff(it, fucha)) }
    }

    val grantDefaults: Flow<Map<Permission, GrantDefault>> get() = preferences.grantDefaults

    suspend fun switch(changes: Map<String, Boolean>) =
        preferences.editFuchy { states ->
            states + changes.map { (id, on) -> id to (states[id]?.copy(on = on) ?: FuchaState(on)) }
        }

    suspend fun find(id: String): Installed? = installed.first().firstOrNull { it.fucha.id == id }

    suspend fun grantedTo(
        id: String,
        permission: Permission,
    ): Boolean {
        val found = find(id) ?: return false
        return granted(found.fucha, permission, found.state, preferences.grantDefaults.first())
    }

    /** Kept on the fucha whether or not it is on, so a later switch-on asks nothing it was already told. */
    suspend fun grant(
        id: String,
        permissions: Collection<Permission>,
    ) = edit(id) { it.copy(granted = it.granted + permissions) }

    suspend fun revoke(
        id: String,
        permission: Permission,
    ) = edit(id) { it.copy(granted = it.granted - permission) }

    suspend fun setCity(
        id: String,
        city: City,
    ) = edit(id) { it.copy(city = city) }

    /** A null [number] clears it, which switches that Command off. */
    suspend fun setNumber(
        command: Command,
        number: Number?,
    ) = edit(command.fucha) { state ->
        val numbers = state.numbers - command.id
        state.copy(numbers = number?.let { numbers + (command.id to it.digits) } ?: numbers)
    }

    suspend fun numberFor(command: Command): String? = preferences.fuchy.first().numberFor(command)

    /** A null [reply] restores the fucha's own. */
    suspend fun setReply(
        command: Command,
        reply: WrittenReply?,
    ) = edit(command.fucha) { state ->
        val replies = state.replies - command.id
        state.copy(replies = reply?.let { replies + (command.id to it.text) } ?: replies)
    }

    suspend fun replyFor(command: Command): String? = preferences.fuchy.first().replyFor(command)

    private suspend fun edit(
        id: String,
        change: (FuchaState) -> FuchaState,
    ) = preferences.editFuchy { states -> states + (id to change(states[id] ?: missingState(id == own.id))) }

    private suspend fun read(): List<Fucha> =
        withContext(Dispatchers.IO) {
            dir
                .listFiles { file -> file.name.endsWith(SUFFIX) }
                .orEmpty()
                .sortedBy { it.name }
                .mapNotNull { file ->
                    when (val checked = checked(file.readBytes(), knows = { true }, key = key)) {
                        is Checked.Accepted -> checked.fucha.takeIf { fileOf(it.id) == file }
                        is Checked.Refused -> null.also { Log.w(TAG, "${file.name} refused: ${checked.refusals}") }
                    }
                }
        }

    private fun fileOf(id: String) = File(dir, "$id$SUFFIX")

    private companion object {
        const val TAG = "DarekFuchy"
        const val SUFFIX = ".darek"
    }
}

/** Created wherever a fucha has no state yet, so a Number saved on a fresh install leaves Darek's own on. */
fun missingState(bundled: Boolean) = FuchaState(on = bundled)

/**
 * A fresh install starts from nothing (ADR-0015); an update keeps the city, the grants for permissions
 * it still declares, and the Numbers of Commands that still call and the Replies of those that still
 * speak one, by ID.
 */
fun stateAfter(
    plan: InstallPlan,
    old: FuchaState?,
): FuchaState {
    if (plan.fresh || old == null) return FuchaState(plan.startsOn)
    val calling =
        plan.candidate.commands
            .filter { it.calls }
            .map { it.id }
            .toSet()
    val speaking =
        plan.candidate.rewritable
            .map { it.id }
            .toSet()
    return old.copy(
        on = plan.startsOn,
        granted = old.granted intersect plan.candidate.permissions.toSet(),
        numbers = old.numbers.filterKeys { it in calling },
        replies = old.replies.filterKeys { it in speaking },
    )
}

fun listenFor(all: List<Installed>): ListenFor {
    val on = all.filter { it.on }.map { it.fucha }
    val states = all.mapNotNull { installed -> installed.state?.let { installed.fucha.id to it } }.toMap()
    return ListenFor(enabledCommands(on, states), commandDecoys(on))
}
