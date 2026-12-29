package io.github.d4vram369.bloqueo400

import org.junit.Assert.*
import org.junit.Test

class RuleInfoTest {
    @Test fun kind() {
        listOf("612345678", "+34612345678").forEach { assertEquals(it, RuleKind.NUMBER, ruleKind(it)) }
        listOf("400", "62023", "+44", "+34400", "+447911123456").forEach { assertEquals(it, RuleKind.PREFIX, ruleKind(it)) }
    }
    @Test fun pattern() {
        assertEquals("400 xxx xxx", blockedPattern("400"))
        assertEquals("620 23x xxx", blockedPattern("62023"))
        assertEquals("400 xxx xxx", blockedPattern("+34400"))
        assertEquals("612 345 678", blockedPattern("612345678"))
        assertEquals("+44…", blockedPattern("+44"))
    }
    @Test fun newRules() {
        assertEquals(NewRule.Valid("62023", false), checkNewRule("620-23", setOf("400")))
        assertEquals(NewRule.Valid("+34", true), checkNewRule("0034", emptySet()))
        assertEquals(NewRule.Invalid, checkNewRule("40", emptySet()))
        assertEquals(NewRule.Duplicate, checkNewRule("400", setOf("400")))
        assertEquals(NewRule.Duplicate, checkNewRule("+34400", setOf("400")))
        assertEquals(NewRule.LimitReached, checkNewRule("400", (500..599).map { "$it" }.toSet()))
    }
    @Test fun spanishRulesNeedThreeDigitsWithOrWithoutCountryCode() {
        listOf("+346", "+3462", "003462", "+346123456789").forEach { assertEquals(it, NewRule.Invalid, checkNewRule(it, emptySet())) }
        listOf("+34620", "+34612345678").forEach { assertEquals(it, NewRule.Valid(it, false), checkNewRule(it, emptySet())) }
    }
    @Test fun status() {
        assertEquals(FilterStatus.UNSUPPORTED, filterStatus(false, false, true, 1))
        assertEquals(FilterStatus.NOT_AUTHORIZED, filterStatus(true, false, true, 1))
        assertEquals(FilterStatus.PAUSED, filterStatus(true, true, false, 1))
        assertEquals(FilterStatus.NO_RULES, filterStatus(true, true, true, 0))
        assertEquals(FilterStatus.PROTECTED, filterStatus(true, true, true, 1))
    }
    @Test fun finishedRulesStopBeingActive() {
        val timers = mapOf("614" to Timer(until = 1000, length = 500))
        val rules = setOf("400", "614")
        assertEquals(rules, activeRules(rules, timers, 999))
        assertEquals(setOf("400"), activeRules(rules, timers, 1000))
    }
    @Test fun remainingTimeRoundsUp() {
        assertEquals(Remaining(3, TimeUnitName.DAYS), remaining(3 * DAY, 0))
        assertEquals(Remaining(2, TimeUnitName.DAYS), remaining(DAY + HOUR, 0))
        assertEquals(Remaining(5, TimeUnitName.HOURS), remaining(4 * HOUR + 1, 0))
        assertEquals(Remaining(1, TimeUnitName.MINUTES), remaining(1, 0))
    }
    @Test fun customDuration() {
        assertEquals(36 * HOUR, customLength("36", inDays = false))
        assertEquals(365 * DAY, customLength("365", inDays = true))
        listOf("" to false, "0" to false, "1000" to false, "366" to true, "x" to true).forEach { (text, days) ->
            assertNull(text, customLength(text, days))
        }
    }
    @Test fun addingATemporaryRuleAgainReplacesIt() {
        assertEquals(NewRule.Valid("+34400", false, replaces = "400"), checkNewRule("+34400", setOf("400"), setOf("400")))
        assertEquals(NewRule.Duplicate, checkNewRule("400", setOf("400"), emptySet()))
        val full = (500..599).map { "$it" }.toSet()
        assertEquals(NewRule.Valid("500", false, replaces = "500"), checkNewRule("500", full, setOf("500")))
    }
    @Test fun finishedRuleLetsTheCallThrough() {
        val timers = mapOf("614" to Timer(until = 1000, length = 500))
        assertNull(PrefixMatcher.matchingRule("614024458", activeRules(setOf("614"), timers, 1000)))
        // A permanent narrower rule keeps working after the broad temporary one ends.
        assertEquals("61402", PrefixMatcher.matchingRule("614024458", activeRules(setOf("614", "61402"), timers, 1000)))
    }
    @Test fun remainingAtTheBorders() {
        assertEquals(Remaining(24, TimeUnitName.HOURS), remaining(DAY, 0))
        assertEquals(Remaining(60, TimeUnitName.MINUTES), remaining(HOUR, 0))
        assertEquals(Remaining(0, TimeUnitName.MINUTES), remaining(0, 5000))
    }
    @Test fun customDurationBorders() {
        assertEquals(HOUR, customLength("1", inDays = false))
        assertEquals(999 * HOUR, customLength("999", inDays = false))
        listOf("-1", "1.5", " 2", "99999999999").forEach { assertNull(it, customLength(it, inDays = false)) }
    }
    @Test fun editingKeepsTheCountdownUnlessTheDurationChanges() {
        val running = Timer(until = 1000, length = 900)
        assertEquals(running, savedTimer(running, durationChanged = false, length = 900, now = 500))
        assertEquals(Timer(500 + DAY, DAY), savedTimer(running, durationChanged = true, length = DAY, now = 500))
        assertEquals(Timer(2000 + 900, 900), savedTimer(running, durationChanged = false, length = 900, now = 2000))
        assertNull(savedTimer(running, durationChanged = true, length = null, now = 500))
        assertNull(savedTimer(null, durationChanged = false, length = null, now = 500))
    }
}
