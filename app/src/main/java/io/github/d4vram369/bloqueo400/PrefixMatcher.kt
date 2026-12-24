package io.github.d4vram369.bloqueo400

/** Local rules apply only to nine-digit Spanish numbers. International rules start with +. */
object PrefixMatcher {
    private fun compact(value: String): String? {
        val clean = value.filterNot { it.isWhitespace() || it in "()- ." }
        return clean.takeIf { it.matches(Regex("\\+?[0-9]+")) }
    }
    fun rule(value: String): String? {
        val clean = compact(value) ?: return null
        val normalized = if (clean.startsWith("00")) "+" + clean.drop(2) else clean
        return normalized.takeIf {
            // +34 alone covers Spain; anything longer follows the same 3–9 digits as national rules.
            if (it.startsWith("+34") && it.length > 3) it.length in 6..12
            else if (it.startsWith("+")) it.length in 3..16 && it[1] != '0'
            else it.length in 3..9 && it[0] != '0'
        }
    }
    fun matches(number: String?, prefixes: Set<String>): Boolean = matchingRule(number, prefixes) != null

    /** The most specific rule that blocks [number], or null if the call should go through. */
    fun matchingRule(number: String?, prefixes: Set<String>): String? {
        val clean = number?.let(::compact) ?: return null
        val international = if (clean.startsWith("00")) "+" + clean.drop(2) else clean
        if (international.startsWith("+") &&
            (international.length !in 3..16 || international[1] == '0')) return null
        val national = when {
            international.startsWith("+34") && international.length == 12 -> international.drop(3)
            !international.startsWith("+") && international.length == 9 -> international
            else -> null
        }
        return prefixes.filter { prefix ->
            rule(prefix) == prefix && if (prefix.startsWith("+")) {
                val canonical = if (international.startsWith("+")) international
                    else national?.let { "+34$it" }
                canonical?.startsWith(prefix) == true
            } else national?.startsWith(prefix) == true
        }.maxByOrNull { it.length }
    }
}
