package io.github.d4vram369.bloqueo400

import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.d4vram369.bloqueo400.ui.Bloqueo400Theme
import io.github.d4vram369.bloqueo400.ui.HelpScreen
import io.github.d4vram369.bloqueo400.ui.HomeScreen

class MainActivity : ComponentActivity() {
    private lateinit var store: RuleStore
    private var rules by mutableStateOf(emptySet<String>())
    private var enabled by mutableStateOf(true)
    private var roleAvailable by mutableStateOf(false)
    private var roleHeld by mutableStateOf(false)

    private val requestRole = registerForActivityResult(StartActivityForResult()) {
        refreshRole()
        // After two refusals Android stops showing the dialog, so say where the setting lives.
        if (!roleHeld) Toast.makeText(this, R.string.authorize_declined, Toast.LENGTH_LONG).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.AppTheme)
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        store = RuleStore(this)
        val version = packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()
        setContent {
            Bloqueo400Theme {
                var showHelp by rememberSaveable { mutableStateOf(false) }
                if (showHelp) {
                    BackHandler { showHelp = false }
                    HelpScreen(version, onBack = { showHelp = false }, onOpenLink = ::openLink)
                } else HomeScreen(
                    status = filterStatus(roleAvailable, roleHeld, enabled, rules.size),
                    rules = rules,
                    enabled = enabled,
                    onAuthorize = ::authorize,
                    onEnabledChange = { store.enabled = it; enabled = it },
                    onAdd = { saveRules(store.prefixes + it) },
                    onRemove = { saveRules(store.prefixes - it) },
                    onOpenHelp = { showHelp = true },
                )
            }
        }
    }

    // While in the background, Android settings can revoke the filter and
    // a second copy of this screen can change the rules.
    override fun onResume() {
        super.onResume()
        rules = store.prefixes
        enabled = store.enabled
        refreshRole()
    }

    private fun saveRules(value: Set<String>) { store.prefixes = value; rules = value }

    private fun refreshRole() {
        val roles = getSystemService(RoleManager::class.java)
        roleAvailable = roles.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)
        roleHeld = roleAvailable && roles.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
    }

    private fun authorize() {
        val roles = getSystemService(RoleManager::class.java)
        try {
            requestRole.launch(roles.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING))
        } catch (_: ActivityNotFoundException) { roleAvailable = false }
    }

    private fun openLink(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.link_no_app, Toast.LENGTH_LONG).show()
        }
    }
}
