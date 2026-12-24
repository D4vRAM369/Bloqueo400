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
}
