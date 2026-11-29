package app.darek.fuchy

import app.darek.listen.Command

private val separators = Regex("[\\s\\u00A0()\\-\\u2010-\\u2015]")
private val allowed = Regex("\\+?[0-9]{3,15}")

@JvmInline
value class Number private constructor(
    val digits: String,
) {
    companion object {
        fun normalised(typed: String): Number? =
            typed.replace(separators, "").takeIf { allowed.matches(it) }?.let(::Number)
    }
}

/** The Number typed for [command] in its own fucha's state, never another Command's. */
fun Map<String, FuchaState>.numberFor(command: Command): String? = this[command.fucha]?.numbers?.get(command.id)
