package io.github.d4vram369.bloqueo400

const val MAX_RULES = 100
const val MINUTE = 60_000L
const val HOUR = 60 * MINUTE
const val DAY = 24 * HOUR

/** A temporary rule: blocks until [until] (epoch millis); [length] is kept so it can be repeated. */
data class Timer(val until: Long, val length: Long)

/**
 * Timer to store when saving a rule. Editing only the number keeps a running countdown;
 * a new or finished rule, or a changed duration, starts counting now.
 */
fun savedTimer(old: Timer?, durationChanged: Boolean, length: Long?, now: Long): Timer? =
    if (!durationChanged && old != null && now < old.until) old
    else length?.let { Timer(now + it, it) }

/** Rules without a timer are permanent. */
fun activeRules(rules: Set<String>, timers: Map<String, Timer>, now: Long): Set<String> =
    rules.filterTo(mutableSetOf()) { rule -> timers[rule]?.let { now < it.until } ?: true }

enum class TimeUnitName { DAYS, HOURS, MINUTES }
data class Remaining(val count: Int, val unit: TimeUnitName)

/** Rounds up, so a rule just added for 3 days reads "3 days". */
fun remaining(until: Long, now: Long): Remaining {
    val left = (until - now).coerceAtLeast(0)
    fun up(size: Long) = ((left + size - 1) / size).toInt()
    return when {
        left > DAY -> Remaining(up(DAY), TimeUnitName.DAYS)
        left > HOUR -> Remaining(up(HOUR), TimeUnitName.HOURS)
        else -> Remaining(up(MINUTE), TimeUnitName.MINUTES)
    }
}

/** The "Other" field: 1–999 hours or 1–365 days, or null. */
fun customLength(text: String, inDays: Boolean): Long? {
    val count = text.toIntOrNull() ?: return null
    return if (count in 1..(if (inDays) 365 else 999)) count * (if (inDays) DAY else HOUR) else null
}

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
    data class Valid(
        val rule: String,
        val needsConfirmation: Boolean,
        /** Stored temporary rule that this one overwrites, to change its duration. */
        val replaces: String? = null,
    ) : NewRule
    object Invalid : NewRule
    object Duplicate : NewRule
    object LimitReached : NewRule
}

fun checkNewRule(input: String, existing: Set<String>, temporary: Set<String> = emptySet()): NewRule {
    val rule = PrefixMatcher.rule(input) ?: return NewRule.Invalid
    // 400 and +34400 block the same calls.
    fun canonical(value: String) = spanishDigits(value) ?: value
    val same = existing.firstOrNull { canonical(it) == canonical(rule) }
    return when {
        same != null && same !in temporary -> NewRule.Duplicate
        same == null && existing.size >= MAX_RULES -> NewRule.LimitReached
        else -> NewRule.Valid(rule, needsConfirmation = coversAllSpain(rule), replaces = same)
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
