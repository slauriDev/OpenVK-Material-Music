package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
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
    val accentHex: String = "#1DB954"
)

object AppearanceSettingsManager {
    private val themeMode = stringPreferencesKey("theme_mode")
    private val amoledBlack = booleanPreferencesKey("amoled_black")
    private val materialYou = booleanPreferencesKey("material_you")
    private val accentHex = stringPreferencesKey("accent_hex")

    fun observe(context: Context): Flow<AppearanceSettings> =
        context.appearanceStore.data.map { p ->
            AppearanceSettings(
                themeMode = p[themeMode] ?: "system",
                amoledBlack = p[amoledBlack] ?: false,
                materialYou = p[materialYou] ?: true,
                accentHex = p[accentHex] ?: "#1DB954"
            )
        }

    suspend fun update(context: Context, value: AppearanceSettings) {
        context.appearanceStore.edit { p ->
            p[themeMode] = value.themeMode
            p[amoledBlack] = value.amoledBlack
            p[materialYou] = value.materialYou
            p[accentHex] = value.accentHex
        }
    }
}
