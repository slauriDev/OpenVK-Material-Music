package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.playerSettingsStore by preferencesDataStore(name = "player_settings")

data class PlayerSettings(
    val swipeCoverToChangeTrack: Boolean = true,
    val titleAlignment: String = "center",
    val titleSize: String = "medium",
    val fullscreenWaveEnabled: Boolean = true,
    val progressColor: String = "cover",
    val controlsSize: String = "normal",
    val shuffleRepeatVisible: Boolean = true,
    val miniProgress: String = "wave"
)

object PlayerSettingsManager {
    private val swipeCover = booleanPreferencesKey("swipe_cover")
    private val titleAlignment = stringPreferencesKey("title_alignment")
    private val titleSize = stringPreferencesKey("title_size")
    private val fullscreenWaveEnabled = booleanPreferencesKey("fullscreen_wave_enabled")
    private val progressColor = stringPreferencesKey("progress_color")
    private val controlsSize = stringPreferencesKey("controls_size")
    private val shuffleRepeatVisible = booleanPreferencesKey("shuffle_repeat_visible")
    private val miniProgress = stringPreferencesKey("mini_progress")

    suspend fun load(context: Context): PlayerSettings {
        val p = context.playerSettingsStore.data.first()
        return PlayerSettings(
            swipeCoverToChangeTrack = p[swipeCover] ?: true,
            titleAlignment = p[titleAlignment] ?: "center",
            titleSize = p[titleSize] ?: "medium",
            fullscreenWaveEnabled = p[fullscreenWaveEnabled] ?: true,
            progressColor = p[progressColor] ?: "cover",
            controlsSize = p[controlsSize] ?: "normal",
            shuffleRepeatVisible = p[shuffleRepeatVisible] ?: true,
            miniProgress = p[miniProgress] ?: "wave"
        )
    }

    suspend fun save(context: Context, value: PlayerSettings) {
        context.playerSettingsStore.edit { p ->
            p[swipeCover] = value.swipeCoverToChangeTrack
            p[titleAlignment] = value.titleAlignment
            p[titleSize] = value.titleSize
            p[fullscreenWaveEnabled] = value.fullscreenWaveEnabled
            p[progressColor] = value.progressColor
            p[controlsSize] = value.controlsSize
            p[shuffleRepeatVisible] = value.shuffleRepeatVisible
            p[miniProgress] = value.miniProgress
        }
    }

    suspend fun reset(context: Context) = save(context, PlayerSettings())
}
