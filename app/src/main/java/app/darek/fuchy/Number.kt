package app.darek.fuchy

import app.darek.listen.Command

private val separators = Regex("[\\s\\u00A0()\\-\\u2010-\\u2015]")
private val digits = Regex("\\+?[0-9]{3,15}")

/** What the user typed, without spaces, dashes and brackets; null unless 3 to 15 digits remain, with at most a leading `+` (phase-3.md section 2). */
fun normalisedNumber(typed: String): String? = typed.replace(separators, "").takeIf { digits.matches(it) }

/** The Number typed for [command] in its own fucha's state, never another Command's. */
fun Map<String, FuchaState>.numberFor(command: Command): String? = this[command.fucha]?.numbers?.get(command.id)
