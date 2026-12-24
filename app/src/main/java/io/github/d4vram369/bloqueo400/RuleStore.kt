package io.github.d4vram369.bloqueo400

import android.content.Context

class RuleStore(context: Context) {
    private val prefs = context.getSharedPreferences("rules", Context.MODE_PRIVATE)
    var enabled: Boolean
        get() = prefs.getBoolean("enabled", true)
        set(value) { prefs.edit().putBoolean("enabled", value).apply() }
    var prefixes: Set<String>
        get() = prefs.getStringSet("prefixes", setOf("400"))!!.toSet()
        set(value) { prefs.edit().putStringSet("prefixes", value.toSet()).apply() }
}
