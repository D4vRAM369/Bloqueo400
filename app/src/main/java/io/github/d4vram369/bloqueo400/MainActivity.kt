package io.github.d4vram369.bloqueo400

import android.app.Activity
import android.app.role.RoleManager
import android.os.Bundle
import android.widget.*
import android.text.InputType

class MainActivity : Activity() {
    private lateinit var store: RuleStore
    private lateinit var status: TextView
    private lateinit var rows: LinearLayout
    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.AppTheme)
        super.onCreate(savedInstanceState)
        store = RuleStore(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 20, 28, 20)
            setOnApplyWindowInsetsListener { view, insets ->
                @Suppress("DEPRECATION")
                view.setPadding(28 + insets.systemWindowInsetLeft, 20 + insets.systemWindowInsetTop,
                    28 + insets.systemWindowInsetRight, 20 + insets.systemWindowInsetBottom)
                insets
            }
        }
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
        fun text(value: String, size: Float = 16f) = TextView(this).apply {
            text = value; textSize = size; setPadding(0, 14, 0, 14); root.addView(this)
        }
        text(getString(R.string.app_name), 26f)
        text(getString(R.string.message_2))
        status = text("")
        root.addView(Button(this).apply {
            text = getString(R.string.message_3)
            setOnClickListener {
                val roles = getSystemService(RoleManager::class.java)
                if (roles.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
                    if (!roles.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
                        try { startActivityForResult(roles.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING), 1) }
                        catch (_: android.content.ActivityNotFoundException) { status.text = getString(R.string.message_4) }
                    } else refreshStatus()
                } else status.text = getString(R.string.message_5)
            }
        })
        root.addView(Switch(this).apply {
            text = getString(R.string.message_6); isChecked = store.enabled
            setOnCheckedChangeListener { _, checked -> store.enabled = checked; refreshStatus() }
        })
        text(getString(R.string.message_7), 20f)
        text(getString(R.string.message_8))
        rows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; root.addView(this) }
        val input = EditText(this).apply {
            hint = getString(R.string.message_9); inputType = InputType.TYPE_CLASS_PHONE; maxLines = 1
            root.addView(this)
        }
        root.addView(Button(this).apply {
            text = getString(R.string.message_10)
            setOnClickListener {
                val rule = PrefixMatcher.rule(input.text.toString())
                if (rule == null) input.error = getString(R.string.message_11)
                else if (store.prefixes.size >= 100 && rule !in store.prefixes) input.error = getString(R.string.message_12)
                else { store.prefixes = store.prefixes + rule; input.text.clear(); renderRules() }
            }
        })
        text(getString(R.string.message_13), 20f)
        val sample = EditText(this).apply { hint = getString(R.string.message_14); inputType = InputType.TYPE_CLASS_PHONE; root.addView(this) }
        val result = text("")
        root.addView(Button(this).apply {
            text = getString(R.string.message_15)
            setOnClickListener {
                result.text = if (PrefixMatcher.matches(sample.text.toString(), store.prefixes))
                    getString(R.string.message_16)
                else getString(R.string.message_17)
            }
        })
        text(getString(R.string.message_18))
        renderRules()
    }
    override fun onResume() { super.onResume(); if (::status.isInitialized) refreshStatus() }
    private fun refreshStatus() {
        val roles = getSystemService(RoleManager::class.java)
        val authorized = roles.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) && roles.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
        status.text = when { !authorized -> getString(R.string.message_19)
            !store.enabled -> getString(R.string.message_20)
            else -> getString(R.string.message_21) }
    }
    private fun renderRules() {
        rows.removeAllViews()
        if (store.prefixes.isEmpty()) rows.addView(TextView(this).apply { text = getString(R.string.message_22) })
        store.prefixes.sorted().forEach { prefix ->
            rows.addView(Button(this).apply {
                text = getString(R.string.remove_prefix, prefix); contentDescription = getString(R.string.remove_prefix_accessible, prefix)
                setOnClickListener { store.prefixes = store.prefixes - prefix; renderRules() }
            })
        }
    }
}
