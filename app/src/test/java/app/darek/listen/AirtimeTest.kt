package app.darek.listen

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Fails towards *Play* speaking a Reply into an open microphone, which could fire the Command it names. */
class AirtimeTest {
    private val airtime = Airtime()
    private val log = mutableListOf<String>()

    private fun recordingUntilPlay() =
        merge(
            flow<String?> {
                log += "recording"
                awaitCancellation()
            },
            flow {
                airtime.playWanted()
                emit(null)
            },
        )

    @Test
    fun a_play_ends_a_recording_that_is_waiting_and_speaks_after_it() =
        runTest {
            val listening = launch { airtime.listen { recordingUntilPlay().first().also { log += "recording ended" } } }
            runCurrent()
            airtime.play { log += "play" }
            listening.join()
            assertEquals(listOf("recording", "recording ended", "play"), log)
        }

    @Test
    fun a_play_waits_for_a_turn_that_already_heard_a_command() =
        runTest {
            val replyDone = CompletableDeferred<Unit>()
            launch {
                airtime.listen {
                    log += "reply"
                    replyDone.await()
                    log += "reply ended"
                }
            }
            runCurrent()
            val play = async { airtime.play { log += "play" } }
            runCurrent()
            assertFalse("play" in log)
            replyDone.complete(Unit)
            play.await()
            assertEquals(listOf("reply", "reply ended", "play"), log)
        }

    @Test
    fun no_recording_starts_while_a_play_speaks() =
        runTest {
            val playDone = CompletableDeferred<Unit>()
            val play =
                launch {
                    airtime.play {
                        log += "play"
                        playDone.await()
                        log += "play ended"
                    }
                }
            runCurrent()
            val listening = launch { airtime.listen { log += "recording" } }
            runCurrent()
            assertEquals(listOf("play"), log)
            playDone.complete(Unit)
            play.join()
            listening.join()
            assertTrue(log.indexOf("recording") > log.indexOf("play ended"))
        }
}
