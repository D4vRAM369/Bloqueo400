package io.github.d4vram369.bloqueo400

import android.content.Context

class RuleStore(context: Context) {
    private val prefs = context.getSharedPreferences("rules", Context.MODE_PRIVATE)
    var enabled: Boolean
        get() = prefs.getBoolean("enabled", true)
        set(value) { prefs.edit().putBoolean("enabled", value).apply() }
    val prefixes: Set<String>
        get() = try {
            prefs.getStringSet("prefixes", DEFAULT_RULES)!!.toSet()
        } catch (_: ClassCastException) { DEFAULT_RULES }

    /** Missing entry = permanent. A damaged one reads as finished: never block because of an error. */
    val timers: Map<String, Timer>
        get() = prefixes.filter { prefs.contains("until:$it") }.associateWith {
            try { Timer(prefs.getLong("until:$it", 0), prefs.getLong("for:$it", 0)) }
            catch (_: ClassCastException) { Timer(0, 0) }
        }

    fun activeRules(now: Long = System.currentTimeMillis()): Set<String> = activeRules(prefixes, timers, now)

    /** Adds or overwrites [rule], in one write. A null [timer] makes it permanent. */
    fun put(rule: String, timer: Timer?, replaces: String? = null) {
        val edit = prefs.edit()
        if (replaces != null) edit.remove("until:$replaces").remove("for:$replaces")
        if (timer == null) edit.remove("until:$rule").remove("for:$rule")
        else edit.putLong("until:$rule", timer.until).putLong("for:$rule", timer.length)
        edit.putStringSet("prefixes", prefixes - setOfNotNull(replaces) + rule).apply()
    }

    fun remove(rule: String) {
        prefs.edit().remove("until:$rule").remove("for:$rule")
            .putStringSet("prefixes", prefixes - rule).apply()
    }

    /** null = follow the phone's theme. */
    var darkTheme: Boolean?
        get() = if (prefs.contains("dark")) prefs.getBoolean("dark", false) else null
        set(value) {
            val edit = prefs.edit()
            if (value == null) edit.remove("dark") else edit.putBoolean("dark", value)
            edit.apply()
        }
    var onboarded: Boolean
        get() = prefs.getBoolean("onboarded", false)
        set(value) { prefs.edit().putBoolean("onboarded", value).apply() }

    private companion object { val DEFAULT_RULES = setOf("400") }
}
