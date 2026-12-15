package org.slauridev.openvkmaterialmusic.player

import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.TransferListener
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import java.io.IOException

class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()

        val dataSourceFactory = OvkAudioRoutingDataSourceFactory(this)

        val player = ExoPlayer.Builder(this)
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

        mediaSession = MediaSession.Builder(this, player)
            .build()
    }

    override fun onGetSession(
        controllerInfo: MediaSession.ControllerInfo
    ): MediaSession? {
        return mediaSession
    }

    override fun onDestroy() {
        mediaSession?.let { session ->
            session.player.release()
            session.release()
        }

        mediaSession = null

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
