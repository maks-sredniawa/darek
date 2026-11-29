package app.darek.listen

import app.darek.speak.PlaybackEnd
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** ADR-0011's unheard Reply: fails towards a call nobody heard announced. */
class UnheardReplyTest {
    @Test
    fun a_reply_that_never_played_does_not_dial_with_darek_s_screen_away() {
        assertFalse(dialsAfter(PlaybackEnd.FAILED, onScreen = false))
        assertFalse(dialsAfter(PlaybackEnd.NOTHING_TO_PLAY, onScreen = false))
    }

    @Test
    fun a_played_reply_dials() {
        assertTrue(dialsAfter(PlaybackEnd.MARKER, onScreen = false))
        assertTrue(dialsAfter(PlaybackEnd.WATCHDOG, onScreen = false))
    }

    @Test
    fun a_reply_that_never_played_dials_with_darek_s_screen_in_front() {
        assertTrue(dialsAfter(PlaybackEnd.FAILED, onScreen = true))
        assertTrue(dialsAfter(PlaybackEnd.NOTHING_TO_PLAY, onScreen = true))
    }
}
