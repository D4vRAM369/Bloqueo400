package io.github.d4vram369.bloqueo400

import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import android.graphics.Color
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
import io.github.d4vram369.bloqueo400.ui.OnboardingScreen

class MainActivity : ComponentActivity() {
    private lateinit var store: RuleStore
    private var rules by mutableStateOf(emptySet<String>())
    private var timers by mutableStateOf(emptyMap<String, Timer>())
    private var darkChoice by mutableStateOf<Boolean?>(null)
    private var onboarding by mutableStateOf(false)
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
        darkChoice = store.darkTheme
        onboarding = !store.onboarded
        setContent {
            val systemDark = isSystemInDarkTheme()
            val dark = darkChoice ?: systemDark
            var showHelp by rememberSaveable { mutableStateOf(false) }
            // Status bar icons must contrast with the screen; the guide's header is always dark.
            LaunchedEffect(dark, onboarding) {
                val bars = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
                enableEdgeToEdge(
                    statusBarStyle = if (onboarding) SystemBarStyle.dark(Color.TRANSPARENT) else bars,
                    navigationBarStyle = bars,
                )
            }
            Bloqueo400Theme(dark) {
                if (onboarding) {
                    OnboardingScreen(
                        authorized = roleHeld || !roleAvailable,
                        onFinish = ::finishOnboarding,
                        onAuthorize = { finishOnboarding(); authorize() },
                    )
                } else if (showHelp) {
                    BackHandler { showHelp = false }
                    HelpScreen(
                        version, onBack = { showHelp = false }, onOpenLink = ::openLink,
                        onOpenGuide = { showHelp = false; onboarding = true },
                    )
                } else HomeScreen(
                    status = { now -> filterStatus(roleAvailable, roleHeld, enabled, activeRules(rules, timers, now).size) },
                    rules = rules,
                    timers = timers,
                    enabled = enabled,
                    dark = dark,
                    onToggleDark = {
                        // Choosing what the phone already uses goes back to following it.
                        darkChoice = (!dark).takeIf { it != systemDark }
                        store.darkTheme = darkChoice
                    },
                    onAuthorize = ::authorize,
                    onEnabledChange = { store.enabled = it; enabled = it },
                    onPut = { rule, timer, replaces -> store.put(rule, timer, replaces); reload() },
                    onRemove = { store.remove(it); reload() },
                    onOpenHelp = { showHelp = true },
                )
            }
        }
    }

    private fun finishOnboarding() { store.onboarded = true; onboarding = false }

    private fun reload() { rules = store.prefixes; timers = store.timers }

    // While in the background, Android settings can revoke the filter and
    // a second copy of this screen can change the rules.
    override fun onResume() {
        super.onResume()
        reload()
        enabled = store.enabled
        refreshRole()
    }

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
