package app.darek.listen

import app.darek.speak.PlaybackEnd

/** Why a Command that calls did not call, which the Listening notification says. */
enum class DialRefusal { UNHEARD_REPLY, FAILED }

/**
 * ADR-0011's unheard Reply: one that never played dials only while Darek's own screen shows it,
 * since a call nobody heard announced is the silent dial the consent rules out.
 */
fun dialsAfter(
    reply: PlaybackEnd,
    onScreen: Boolean,
): Boolean = reply == PlaybackEnd.MARKER || reply == PlaybackEnd.WATCHDOG || onScreen
