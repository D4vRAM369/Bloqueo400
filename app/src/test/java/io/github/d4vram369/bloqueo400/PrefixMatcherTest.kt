package io.github.d4vram369.bloqueo400
import org.junit.Assert.*
import org.junit.Test
class PrefixMatcherTest {
    @Test fun spanishFormsMatch() {
        listOf("400123456", "+34 400 123 456", "0034 (400) 123-456").forEach {
            assertTrue(it, PrefixMatcher.matches(it, setOf("400")))
        }
    }
    @Test fun foreignAndMalformedPass() {
        listOf(null, "", "+1 400123456", "0049400123456", "400", "4001234567", "abc400123456", "400123456;123", "+34400123456#").forEach {
            assertFalse(it, PrefixMatcher.matches(it, setOf("400")))
        }
    }
    @Test fun configurableRulesAndEmptySet() {
        assertTrue(PrefixMatcher.matches("912345678", setOf("912")))
        assertFalse(PrefixMatcher.matches("400123456", emptySet()))
        assertFalse(PrefixMatcher.matches("912345678", setOf("400")))
        assertTrue(PrefixMatcher.matches("+14001234567", setOf("+1400")))
        assertTrue(PrefixMatcher.matches("400123456", setOf("+34400")))
    }
    @Test fun invalidInternationalLengthPasses() {
        assertFalse(PrefixMatcher.matches("+14001234567890123", setOf("+1400")))
        assertFalse(PrefixMatcher.matches("+00400123456", setOf("+004")))
    }
    @Test fun validation() {
        assertEquals("+34400", PrefixMatcher.rule("0034 400"))
        listOf("", "4", "00", "+", "+0", "400x", "1234567890").forEach { assertNull(PrefixMatcher.rule(it)) }
    }
    @Test fun reportsMostSpecificRule() {
        assertEquals("62023", PrefixMatcher.matchingRule("620 231 234", setOf("620", "62023")))
        assertNull(PrefixMatcher.matchingRule("620 241 234", setOf("62023")))
        assertEquals("612345678", PrefixMatcher.matchingRule("+34612345678", setOf("612345678")))
    }
    @Test fun damagedStoredRulesNeverBlock() {
        assertNull(PrefixMatcher.matchingRule("400123456", setOf("", "abc", "4", "+")))
    }
}
