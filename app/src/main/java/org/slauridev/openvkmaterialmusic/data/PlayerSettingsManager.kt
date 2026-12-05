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
    val fullscreenProgress: String = "ring",
    val progressColor: String = "cover",
    val controlsSize: String = "normal",
    val shuffleRepeatVisible: Boolean = true,
    val miniCoverStyle: String = "rounded",
    val miniShape: String = "rounded",
    val miniProgress: String = "wave",
    val miniActionsStyle: String = "buttons",
    val miniActionsVisible: Boolean = true
)

object PlayerSettingsManager {
    private val swipeCover = booleanPreferencesKey("swipe_cover")
    private val titleAlignment = stringPreferencesKey("title_alignment")
    private val titleSize = stringPreferencesKey("title_size")
    private val fullscreenProgress = stringPreferencesKey("fullscreen_progress")
    private val progressColor = stringPreferencesKey("progress_color")
    private val controlsSize = stringPreferencesKey("controls_size")
    private val shuffleRepeatVisible = booleanPreferencesKey("shuffle_repeat_visible")
    private val miniCoverStyle = stringPreferencesKey("mini_cover_style")
    private val miniShape = stringPreferencesKey("mini_shape")
    private val miniProgress = stringPreferencesKey("mini_progress")
    private val miniActionsStyle = stringPreferencesKey("mini_actions_style")
    private val miniActionsVisible = booleanPreferencesKey("mini_actions_visible")

    suspend fun load(context: Context): PlayerSettings {
        val p = context.playerSettingsStore.data.first()
        return PlayerSettings(
            swipeCoverToChangeTrack = p[swipeCover] ?: true,
            titleAlignment = p[titleAlignment] ?: "center",
            titleSize = p[titleSize] ?: "medium",
            fullscreenProgress = p[fullscreenProgress] ?: "wave",
            progressColor = p[progressColor] ?: "cover",
            controlsSize = p[controlsSize] ?: "normal",
            shuffleRepeatVisible = p[shuffleRepeatVisible] ?: true,
            miniCoverStyle = p[miniCoverStyle] ?: "rounded",
            miniShape = p[miniShape] ?: "rounded",
            miniProgress = p[miniProgress] ?: "wave",
            miniActionsStyle = p[miniActionsStyle] ?: "buttons",
            miniActionsVisible = p[miniActionsVisible] ?: true
        )
    }

    suspend fun save(context: Context, value: PlayerSettings) {
        context.playerSettingsStore.edit { p ->
            p[swipeCover] = value.swipeCoverToChangeTrack
            p[titleAlignment] = value.titleAlignment
            p[titleSize] = value.titleSize
            p[fullscreenProgress] = value.fullscreenProgress
            p[progressColor] = value.progressColor
            p[controlsSize] = value.controlsSize
            p[shuffleRepeatVisible] = value.shuffleRepeatVisible
            p[miniCoverStyle] = value.miniCoverStyle
            p[miniShape] = value.miniShape
            p[miniProgress] = value.miniProgress
            p[miniActionsStyle] = value.miniActionsStyle
            p[miniActionsVisible] = value.miniActionsVisible
        }
    }

    suspend fun reset(context: Context) = save(context, PlayerSettings())
}
