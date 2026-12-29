package io.github.d4vram369.bloqueo400

import android.telecom.Call
import android.telecom.CallScreeningService
import android.telecom.TelecomManager

class PrefixScreeningService : CallScreeningService() {
    override fun onScreenCall(details: Call.Details) {
        if (details.callDirection != Call.Details.DIRECTION_INCOMING) return
        // Unknown or restricted identities always pass. No network, contacts or call-log access.
        val block = try {
            val store = RuleStore(this)
            store.enabled && details.handlePresentation == TelecomManager.PRESENTATION_ALLOWED &&
                details.handle?.scheme == "tel" &&
                PrefixMatcher.matches(details.handle?.schemeSpecificPart, store.activeRules())
        } catch (_: RuntimeException) { false }
        respondToCall(details, CallResponse.Builder()
            .setDisallowCall(block).setRejectCall(block)
            .setSkipCallLog(false).setSkipNotification(false).build())
    }
}
