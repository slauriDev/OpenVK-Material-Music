package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.audioEffectsStore by preferencesDataStore(name = "audio_effects")

data class AudioEffectsSettings(
    val bassLevel: Int = 0,
    val equalizerEnabled: Boolean = false,
    val equalizerPreset: String = "flat",
    val equalizerBandsDb: List<Float> = List(9) { 0f },
    val preampDb: Float = 0f,
    val playbackSpeed: Float = 1f
) {
    companion object {
        val bandFrequenciesHz = listOf(60, 120, 250, 500, 1000, 2000, 4000, 8000, 16000)

        val presets = linkedMapOf(
            "flat" to ("Обычный" to listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)),
            "rock" to ("Рок" to listOf(4f, 3f, 1f, -1f, -1f, 1f, 3f, 4f, 4f)),
            "pop" to ("Поп" to listOf(-1f, 0f, 2f, 3f, 4f, 3f, 1f, 0f, -1f)),
            "classical" to ("Классика" to listOf(3f, 2f, 1f, 0f, 0f, 1f, 2f, 3f, 3f)),
            "electronic" to ("Электроника" to listOf(4f, 3f, 0f, -1f, 0f, 2f, 3f, 4f, 4f)),
            "vocal" to ("Вокал" to listOf(-2f, -1f, 0f, 2f, 4f, 3f, 1f, 0f, -1f)),
            "jazz" to ("Джаз" to listOf(3f, 2f, 0f, -1f, -1f, 0f, 2f, 3f, 3f))
        )
    }

    fun normalized(): AudioEffectsSettings = copy(
        bassLevel = bassLevel.coerceIn(0, 3),
        equalizerBandsDb = equalizerBandsDb.take(9).map { it.coerceIn(-12f, 12f) }
            .let { values -> values + List(9 - values.size) { 0f } },
        preampDb = preampDb.coerceIn(-12f, 12f),
        playbackSpeed = when (playbackSpeed) {
            0.8f -> 0.8f
            1.2f -> 1.2f
            else -> 1f
        },
        equalizerPreset = equalizerPreset.takeIf { it == "custom" || it in presets } ?: "flat"
    )
}

object AudioEffectsSettingsManager {
    private val bassLevelKey = intPreferencesKey("bass_level")
    private val equalizerEnabledKey = booleanPreferencesKey("equalizer_enabled")
    private val equalizerPresetKey = stringPreferencesKey("equalizer_preset")
    private val equalizerBandsKey = stringPreferencesKey("equalizer_bands")
    private val preampKey = floatPreferencesKey("preamp_db")
    private val playbackSpeedKey = floatPreferencesKey("playback_speed")

    suspend fun load(context: Context): AudioEffectsSettings {
        val preferences = context.audioEffectsStore.data.first()
        val bands = preferences[equalizerBandsKey]
            ?.split(",")
            ?.mapNotNull { it.toFloatOrNull() }
            ?: List(9) { 0f }

        return AudioEffectsSettings(
            bassLevel = preferences[bassLevelKey] ?: 0,
            equalizerEnabled = preferences[equalizerEnabledKey] ?: false,
            equalizerPreset = preferences[equalizerPresetKey] ?: "flat",
            equalizerBandsDb = bands,
            preampDb = preferences[preampKey] ?: 0f,
            playbackSpeed = preferences[playbackSpeedKey] ?: 1f
        ).normalized()
    }

    suspend fun save(context: Context, value: AudioEffectsSettings) {
        val settings = value.normalized()
        context.audioEffectsStore.edit { preferences ->
            preferences[bassLevelKey] = settings.bassLevel
            preferences[equalizerEnabledKey] = settings.equalizerEnabled
            preferences[equalizerPresetKey] = settings.equalizerPreset
            preferences[equalizerBandsKey] = settings.equalizerBandsDb.joinToString(",")
            preferences[preampKey] = settings.preampDb
            preferences[playbackSpeedKey] = settings.playbackSpeed
        }
    }
}
