package com.orion.orionclaw.security

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages on/off toggles for each core capability.
 * All capabilities are OFF by default — user must manually enable each one.
 */
@Singleton
class CapabilityManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("capabilities", Context.MODE_PRIVATE)

    enum class Capability(val key: String, val label: String, val description: String) {
        SCREEN_READ("screen_read", "Screen Reading", "Read screen content as text (UI tree)"),
        SCREENSHOT("screenshot", "Screenshot", "Capture screen as image"),
        DEVICE_CONTROL("device_control", "Device Control", "Tap, type, swipe, navigate"),
        APP_MANAGE("app_manage", "App Management", "Open and list installed apps"),
    }

    private val states = mutableMapOf<Capability, MutableStateFlow<Boolean>>()

    init {
        Capability.entries.forEach { cap ->
            states[cap] = MutableStateFlow(prefs.getBoolean(cap.key, false))
        }
    }

    fun isEnabled(capability: Capability): Boolean {
        return states[capability]?.value ?: false
    }

    fun getState(capability: Capability): StateFlow<Boolean> {
        return states[capability]!!
    }

    fun setEnabled(capability: Capability, enabled: Boolean) {
        states[capability]?.value = enabled
        prefs.edit().putBoolean(capability.key, enabled).apply()
    }

    fun allStates(): Map<Capability, StateFlow<Boolean>> = states.toMap()
}
