package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Synchronous read access is intentional: network interceptors must be able
 * to check the current mode without blocking on DataStore or coroutines.
 */
object OfflineModeManager {
    private const val PREFERENCES_NAME = "offline_mode"
    private const val KEY_ENABLED = "enabled"

    @Volatile
    private var preferences: SharedPreferences? = null

    private val _enabled = MutableStateFlow(false)
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    fun initialize(context: Context) {
        if (preferences != null) return

        synchronized(this) {
            if (preferences != null) return

            val prefs = context.applicationContext.getSharedPreferences(
                PREFERENCES_NAME,
                Context.MODE_PRIVATE
            )

            preferences = prefs
            _enabled.value = prefs.getBoolean(KEY_ENABLED, false)
        }
    }

    fun isEnabled(): Boolean = _enabled.value

    fun setEnabled(context: Context, enabled: Boolean) {
        initialize(context)
        preferences?.edit()
            ?.putBoolean(KEY_ENABLED, enabled)
            ?.apply()

        _enabled.value = enabled
    }
}
