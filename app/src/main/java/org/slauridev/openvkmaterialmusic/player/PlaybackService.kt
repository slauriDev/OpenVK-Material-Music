package org.slauridev.openvkmaterialmusic.player

import android.app.PendingIntent
import android.content.Intent
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.TransferListener
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.session.CommandButton
import androidx.media3.session.MediaSession
import org.slauridev.openvkmaterialmusic.R
import androidx.media3.session.MediaSessionService
import androidx.media3.common.Player
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import org.slauridev.openvkmaterialmusic.MainActivity
import org.slauridev.openvkmaterialmusic.data.OfflineModeManager
import org.slauridev.openvkmaterialmusic.data.AudioEffectsSettingsManager

@OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private var player: ExoPlayer? = null
    private var statsTracker: PlaybackStatsTracker? = null
    private var audioEffectsProcessor: AudioEffectsProcessor? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private fun updateMediaButtonPreferences(
        notificationController: MediaSession.ControllerInfo? = null
    ) {
        val exoPlayer = player ?: return
        val session = mediaSession ?: return

        val shuffleButton = CommandButton.Builder(
            if (exoPlayer.shuffleModeEnabled) {
                CommandButton.ICON_SHUFFLE_ON
            } else {
                CommandButton.ICON_SHUFFLE_OFF
            }
        )
            .setPlayerCommand(Player.COMMAND_SET_SHUFFLE_MODE)
            .setDisplayName(getString(R.string.notification_shuffle))
            .setSlots(CommandButton.SLOT_BACK_SECONDARY)
            .build()

        val nextRepeatMode = when (exoPlayer.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }

        val repeatIcon = when (exoPlayer.repeatMode) {
            Player.REPEAT_MODE_OFF -> CommandButton.ICON_REPEAT_OFF
            Player.REPEAT_MODE_ONE -> CommandButton.ICON_REPEAT_ONE
            else -> CommandButton.ICON_REPEAT_ALL
        }

        val repeatButton = CommandButton.Builder(repeatIcon)
            .setPlayerCommand(Player.COMMAND_SET_REPEAT_MODE, nextRepeatMode)
            .setDisplayName(getString(R.string.notification_repeat))
            .setSlots(CommandButton.SLOT_FORWARD_SECONDARY)
            .build()

        val buttons = listOf(shuffleButton, repeatButton)
        session.setMediaButtonPreferences(buttons)

        val controller = notificationController
            ?: session.mediaNotificationControllerInfo
            ?: return

        if (session.isMediaNotificationController(controller)) {
            // The notification controller needs explicit access to the commands used by
            // the custom buttons. The player's real command set is still enforced by Media3.
            session.setAvailableCommands(
                controller,
                MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS,
                MediaSession.ConnectionResult.DEFAULT_PLAYER_COMMANDS
            )
            session.setMediaButtonPreferences(controller, buttons)
        }
    }

    override fun onCreate() {
        super.onCreate()

        val dataSourceFactory = OvkAudioRoutingDataSourceFactory(this)

        val effectsProcessor = AudioEffectsProcessor()
        audioEffectsProcessor = effectsProcessor
        val exoPlayer = ExoPlayer.Builder(this, EffectsRenderersFactory(this, effectsProcessor))
            .setMediaSourceFactory(
                androidx.media3.exoplayer.source.DefaultMediaSourceFactory(
                    dataSourceFactory
                )
            )
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()

            player = exoPlayer
            AudioEffectsRuntime.attach(effectsProcessor, exoPlayer)
            statsTracker = PlaybackStatsTracker(this, exoPlayer, serviceScope)

            // Восстанавливаем предыдущую очередь, если она существует.
            PlaybackStateStore.restore(this, exoPlayer)

            // Сохраняем состояние при изменениях плеера.
            exoPlayer.addListener(object : Player.Listener {

                private fun saveState() {
                    PlaybackStateStore.createSnapshot(exoPlayer)?.let { snapshot ->
                        PlaybackStateStore.save(this@PlaybackService, snapshot)
                    }
                }

                override fun onMediaItemTransition(
                    mediaItem: androidx.media3.common.MediaItem?,
                    reason: Int
                ) {
                    saveState()
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    saveState()
                }

                override fun onPositionDiscontinuity(
                    oldPosition: Player.PositionInfo,
                    newPosition: Player.PositionInfo,
                    reason: Int
                ) {
                    saveState()
                }

                override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                    saveState()
                    updateMediaButtonPreferences()
                }

                override fun onRepeatModeChanged(repeatMode: Int) {
                    saveState()
                    updateMediaButtonPreferences()
                }

                override fun onTimelineChanged(
                    timeline: androidx.media3.common.Timeline,
                    reason: Int
                ) {
                    if (exoPlayer.mediaItemCount > 0) {
                        PlaybackStateStore.markActive(this@PlaybackService)
                        saveState()
                    }
                }
            })

            // Дополнительно сохраняем позицию каждые 5 секунд.
            serviceScope.launch {
                while (true) {
                    delay(5_000)

                    PlaybackStateStore.createSnapshot(exoPlayer)?.let { snapshot ->
                        PlaybackStateStore.save(this@PlaybackService, snapshot)
                    }
                }
            }

            val sessionIntent = PendingIntent.getActivity(
                this,
                0,
                Intent(this, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            mediaSession = MediaSession.Builder(this, exoPlayer)
                .setSessionActivity(sessionIntent)
                .setCallback(object : MediaSession.Callback {
                    override fun onPostConnect(
                        session: MediaSession,
                        controller: MediaSession.ControllerInfo
                    ) {
                        if (session.isMediaNotificationController(controller)) {
                            updateMediaButtonPreferences(controller)
                        }
                    }
                })
                .build()

            updateMediaButtonPreferences()

        serviceScope.launch {
            val effects = AudioEffectsSettingsManager.load(this@PlaybackService)
            effectsProcessor.setSettings(effects)
            exoPlayer.setPlaybackParameters(PlaybackParameters(effects.playbackSpeed))
        }

        serviceScope.launch {
            OfflineModeManager.enabled.collect { offline ->
                if (offline) {
                    val currentUri = exoPlayer.currentMediaItem
                        ?.localConfiguration
                        ?.uri

                    if (currentUri?.scheme in listOf("http", "https")) {
                        exoPlayer.stop()
                    }
                }
            }
        }
    }

    override fun onGetSession(
        controllerInfo: MediaSession.ControllerInfo
    ): MediaSession? {
        return mediaSession
    }

    override fun onDestroy() {
        statsTracker?.release()
        statsTracker = null

        mediaSession?.let { session ->
            session.player.release()
            session.release()
        }

        mediaSession = null
        player = null
        AudioEffectsRuntime.attach(null, null)
        audioEffectsProcessor = null
        serviceScope.cancel()

        player?.let { exoPlayer ->
            PlaybackStateStore.createSnapshot(exoPlayer)?.let { snapshot ->
                PlaybackStateStore.save(this, snapshot)
            }
        }

        super.onDestroy()
    }
}

/**
 * Направляет .ovkaudio в специальный DataSource, который пропускает
 * контейнерный заголовок, а остальные URI — в стандартный Media3 DataSource.
 */
private class OvkAudioRoutingDataSourceFactory(
    context: android.content.Context
) : DataSource.Factory {

    private val defaultFactory = DefaultDataSource.Factory(context)

    override fun createDataSource(): DataSource {
        return object : DataSource {

            private val transferListeners = mutableListOf<TransferListener>()
            private var activeSource: DataSource? = null

            override fun addTransferListener(transferListener: TransferListener) {
                transferListeners += transferListener
                activeSource?.addTransferListener(transferListener)
            }

            override fun open(dataSpec: DataSpec): Long {
                val uri = dataSpec.uri

                if (
                    OfflineModeManager.isEnabled() &&
                    uri.scheme in listOf("http", "https")
                ) {
                    throw IOException("Сетевое воспроизведение отключено в офлайн-режиме")
                }

                val isOvkAudio = uri.scheme == "file" &&
                    uri.lastPathSegment?.endsWith(".ovkaudio", ignoreCase = true) == true

                val source = if (isOvkAudio) {
                    OvkAudioDataSource()
                } else {
                    defaultFactory.createDataSource()
                }

                transferListeners.forEach(source::addTransferListener)
                activeSource = source

                return try {
                    source.open(dataSpec)
                } catch (error: IOException) {
                    activeSource = null
                    throw error
                }
            }

            override fun read(
                buffer: ByteArray,
                offset: Int,
                length: Int
            ): Int {
                return activeSource?.read(buffer, offset, length)
                    ?: throw IOException("Источник данных не открыт")
            }

            override fun getUri() = activeSource?.uri

            override fun getResponseHeaders() =
                activeSource?.responseHeaders ?: emptyMap()

            override fun close() {
                try {
                    activeSource?.close()
                } finally {
                    activeSource = null
                }
            }
        }
    }
}


@OptIn(UnstableApi::class)
private class EffectsRenderersFactory(
    context: android.content.Context,
    private val effectsProcessor: AudioEffectsProcessor
) : DefaultRenderersFactory(context) {

    override fun buildAudioSink(
        context: android.content.Context,
        enableFloatOutput: Boolean,
        enableAudioOutputPlaybackParams: Boolean
    ): AudioSink {
        return DefaultAudioSink.Builder(context)
            .setAudioProcessors(arrayOf(effectsProcessor))
            .setEnableFloatOutput(enableFloatOutput)
            .build()
    }
}
