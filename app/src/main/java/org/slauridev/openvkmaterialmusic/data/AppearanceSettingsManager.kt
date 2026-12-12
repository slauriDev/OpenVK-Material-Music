package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appearanceStore by preferencesDataStore(name = "appearance_settings")

data class AppearanceSettings(
    val themeMode: String = "system",
    val amoledBlack: Boolean = false,
    val materialYou: Boolean = true,
    val accentHex: String = "#1DB954",
    val snowfallEnabled: Boolean = true,
    val snowfallCount: Int = 26,
    val snowfallSize: Float = 2.35f,
    val snowfallIntensity: Float = 1f
)

object AppearanceSettingsManager {
    private val themeMode = stringPreferencesKey("theme_mode")
    private val amoledBlack = booleanPreferencesKey("amoled_black")
    private val materialYou = booleanPreferencesKey("material_you")
    private val accentHex = stringPreferencesKey("accent_hex")
    private val snowfallEnabled = booleanPreferencesKey("snowfall_enabled")
    private val snowfallCount = intPreferencesKey("snowfall_count")
    private val snowfallSize = floatPreferencesKey("snowfall_size")
    private val snowfallIntensity = floatPreferencesKey("snowfall_intensity")

    fun observe(context: Context): Flow<AppearanceSettings> =
        context.appearanceStore.data.map { p ->
            AppearanceSettings(
                themeMode = p[themeMode] ?: "system",
                amoledBlack = p[amoledBlack] ?: false,
                materialYou = p[materialYou] ?: true,
                accentHex = p[accentHex] ?: "#1DB954",
                snowfallEnabled = p[snowfallEnabled] ?: true,
                snowfallCount = p[snowfallCount] ?: 26,
                snowfallSize = p[snowfallSize] ?: 2.35f,
                snowfallIntensity = p[snowfallIntensity] ?: 1f
            )
        }

    suspend fun update(context: Context, value: AppearanceSettings) {
        context.appearanceStore.edit { p ->
            p[themeMode] = value.themeMode
            p[amoledBlack] = value.amoledBlack
            p[materialYou] = value.materialYou
            p[accentHex] = value.accentHex
            p[snowfallEnabled] = value.snowfallEnabled
            p[snowfallCount] = value.snowfallCount
            p[snowfallSize] = value.snowfallSize
            p[snowfallIntensity] = value.snowfallIntensity
        }
    }
}
