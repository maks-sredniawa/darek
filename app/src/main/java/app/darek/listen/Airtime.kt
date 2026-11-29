package app.darek.listen

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Listening's turns and *Play* never overlap, so a Reply can't fire its own Command (phase-3.md section 4). */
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
