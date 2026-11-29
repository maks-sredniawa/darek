package app.darek.listen

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Listening's turns and the Reply editor's *Play* never overlap, so the microphone is never open while
 * *Play* speaks: a Reply that says *„Darek, otwórz bramę"* must not fire the gate. A turn is one
 * recording and what Darek says after it, the cancel window included; *Play* ends a recording that
 * is only waiting ([playWanted]), waits for a turn that has already heard something, and holds the
 * next one back until it has finished.
 */
class Airtime {
    private val turns = Mutex()
    private val plays = MutableStateFlow(0)

    /** Returns once a *Play* wants the speaker; a recording racing it stops there. */
    suspend fun playWanted() {
        plays.first { it > 0 }
    }

    suspend fun <T> listen(turn: suspend () -> T): T {
        plays.first { it == 0 }
        return turns.withLock { turn() }
    }

    suspend fun <T> play(speak: suspend () -> T): T {
        plays.update { it + 1 }
        try {
            return turns.withLock { speak() }
        } finally {
            plays.update { it - 1 }
        }
    }
}
