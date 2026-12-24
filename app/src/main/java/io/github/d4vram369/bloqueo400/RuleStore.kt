package io.github.d4vram369.bloqueo400

import android.content.Context

class RuleStore(context: Context) {
    private val prefs = context.getSharedPreferences("rules", Context.MODE_PRIVATE)
    var enabled: Boolean
        get() = prefs.getBoolean("enabled", true)
        set(value) { prefs.edit().putBoolean("enabled", value).apply() }
    var prefixes: Set<String>
        get() = try {
            prefs.getStringSet("prefixes", DEFAULT_RULES)!!.toSet()
        } catch (_: ClassCastException) { DEFAULT_RULES }
        set(value) { prefs.edit().putStringSet("prefixes", value.toSet()).apply() }

    private companion object { val DEFAULT_RULES = setOf("400") }
}
