package app.darek.listen

import app.darek.speak.PlaybackEnd

/** Why a Command that calls did not call, which the Listening notification says. */
enum class DialRefusal { UNHEARD_REPLY, FAILED }

fun dialsAfter(
    reply: PlaybackEnd,
    onScreen: Boolean,
): Boolean = reply == PlaybackEnd.MARKER || reply == PlaybackEnd.WATCHDOG || onScreen
