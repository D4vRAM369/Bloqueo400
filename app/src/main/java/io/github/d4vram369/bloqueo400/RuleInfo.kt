package io.github.d4vram369.bloqueo400

const val MAX_RULES = 100

enum class RuleKind { PREFIX, NUMBER }

/** Digits of a Spanish rule without +34, or null when the rule targets another country. */
private fun spanishDigits(rule: String): String? = when {
    !rule.startsWith("+") -> rule
    rule.startsWith("+34") && rule.length in 6..12 -> rule.drop(3)
    else -> null
}

/** Only Spanish numbers have a known fixed length, so foreign rules always count as prefixes. */
fun ruleKind(rule: String): RuleKind =
    if (spanishDigits(rule)?.length == 9) RuleKind.NUMBER else RuleKind.PREFIX

/** Numbers a rule blocks, for display: 62023 becomes "620 23x xxx". */
fun blockedPattern(rule: String): String =
    spanishDigits(rule)?.padEnd(9, 'x')?.chunked(3)?.joinToString(" ") ?: "$rule…"

fun coversAllSpain(rule: String): Boolean = rule == "+34"

sealed interface NewRule {
    data class Valid(val rule: String, val needsConfirmation: Boolean) : NewRule
    object Invalid : NewRule
    object Duplicate : NewRule
    object LimitReached : NewRule
}

fun checkNewRule(input: String, existing: Set<String>): NewRule {
    val rule = PrefixMatcher.rule(input) ?: return NewRule.Invalid
    // 400 and +34400 block the same calls.
    fun canonical(value: String) = spanishDigits(value) ?: value
    return when {
        existing.any { canonical(it) == canonical(rule) } -> NewRule.Duplicate
        existing.size >= MAX_RULES -> NewRule.LimitReached
        else -> NewRule.Valid(rule, needsConfirmation = coversAllSpain(rule))
    }
}

enum class FilterStatus { UNSUPPORTED, NOT_AUTHORIZED, PAUSED, NO_RULES, PROTECTED }

fun filterStatus(available: Boolean, held: Boolean, enabled: Boolean, ruleCount: Int): FilterStatus = when {
    !available -> FilterStatus.UNSUPPORTED
    !held -> FilterStatus.NOT_AUTHORIZED
    !enabled -> FilterStatus.PAUSED
    ruleCount == 0 -> FilterStatus.NO_RULES
    else -> FilterStatus.PROTECTED
}
