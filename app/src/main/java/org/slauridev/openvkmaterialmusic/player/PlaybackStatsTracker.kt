package org.slauridev.openvkmaterialmusic.player

import android.content.Context
import android.os.SystemClock
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.slauridev.openvkmaterialmusic.data.PlaybackStatsEvent
import org.slauridev.openvkmaterialmusic.data.PlaybackStatsMetadata
import org.slauridev.openvkmaterialmusic.data.PlaybackStatsStorage

/**
 * Collects playback time in the service, so tracking continues while the UI
 * is closed. Events are attributed using the account identity embedded in
 * each MediaItem when its queue was created.
 */
class PlaybackStatsTracker(
    context: Context,
    private val player: Player,
    private val scope: CoroutineScope
) : Player.Listener {

    private val storage = PlaybackStatsStorage(context)
    private val pendingWrites = Channel<PlaybackStatsEvent>(Channel.UNLIMITED)
    private val writerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val writerJob = writerScope.launch {
        for (event in pendingWrites) {
            runCatching { storage.saveEvent(event) }
        }
    }

    private var activeEvent: PlaybackStatsEvent? = null
    private var lastPositionMs = 0L
    private var lastSampleRealtime = 0L
    private var samplerJob: Job? = null

    init {
        player.addListener(this)
        if (player.isPlaying) {
            startSessionIfPossible()
            startSampler()
        }
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        if (isPlaying) {
            startSessionIfPossible()
            startSampler()
        } else {
            samplePosition(allowStoppedPlayer = true)
            stopSampler()
        }
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        when (playbackState) {
            Player.STATE_ENDED -> {
                samplePosition(allowStoppedPlayer = true)
                finishSession(naturalCompletion = true)
                stopSampler()
            }
            Player.STATE_IDLE -> {
                samplePosition(allowStoppedPlayer = true)
                finishSession()
                stopSampler()
            }
            Player.STATE_READY -> {
                if (player.isPlaying) {
                    startSessionIfPossible()
                    startSampler()
                }
            }
        }
    }

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        // The player has already switched items here, so the previous session
        // must be finalized from its last sampled position, not the new item.
        finishSession(
            naturalCompletion = reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO
        )
        if (player.isPlaying) {
            startSessionIfPossible()
            startSampler()
        } else {
            stopSampler()
        }
    }

    override fun onPositionDiscontinuity(
        oldPosition: Player.PositionInfo,
        newPosition: Player.PositionInfo,
        reason: Int
    ) {
        // A seek must not be counted as listening time.
        lastPositionMs = newPosition.positionMs.coerceAtLeast(0L)
        lastSampleRealtime = SystemClock.elapsedRealtime()
    }

    fun release() {
        samplePosition()
        finishSession()
        stopSampler()
        player.removeListener(this)
        pendingWrites.close()
        writerJob.invokeOnCompletion {
            storage.close()
            writerScope.cancel()
        }
    }

    private fun startSessionIfPossible() {
        if (activeEvent != null) return

        val item = player.currentMediaItem ?: return
        val extras = item.mediaMetadata.extras ?: return
        val accountKey = extras.getString(PlaybackStatsMetadata.ACCOUNT_KEY)
            ?.takeIf { it.isNotBlank() }
            ?: return
        val instanceUrl = extras.getString(PlaybackStatsMetadata.INSTANCE_URL)
            ?.takeIf { it.isNotBlank() }
            ?: return
        val userId = extras.getLong(PlaybackStatsMetadata.USER_ID)
        val ownerId = extras.getLong(PlaybackStatsMetadata.OWNER_ID)
        val audioId = extras.getLong(PlaybackStatsMetadata.AUDIO_ID)

        if (userId <= 0L || ownerId == 0L || audioId == 0L) return

        val metadata = item.mediaMetadata
        val durationFromMetadata = extras.getLong(PlaybackStatsMetadata.DURATION_MS)
        val playerDuration = player.duration.takeIf { it > 0L } ?: 0L
        val duration = playerDuration.takeIf { it > 0L }
            ?: durationFromMetadata.coerceAtLeast(0L)

        activeEvent = PlaybackStatsEvent(
            accountKey = accountKey,
            instanceUrl = instanceUrl,
            userId = userId,
            ownerId = ownerId,
            audioId = audioId,
            title = metadata.title?.toString().orEmpty(),
            artist = metadata.artist?.toString().orEmpty(),
            coverUrl = metadata.artworkUri?.toString(),
            durationMs = duration,
            startedAt = System.currentTimeMillis(),
            listenedMs = 0L,
            completed = false
        )

        lastPositionMs = player.currentPosition.coerceAtLeast(0L)
        lastSampleRealtime = SystemClock.elapsedRealtime()
        persistActiveEvent()
    }

    private fun samplePosition(allowStoppedPlayer: Boolean = false) {
        val event = activeEvent ?: return
        val now = SystemClock.elapsedRealtime()
        val position = player.currentPosition.coerceAtLeast(0L)
        val elapsed = (now - lastSampleRealtime).coerceAtLeast(0L)
        val delta = position - lastPositionMs

        if ((player.isPlaying || allowStoppedPlayer) &&
            delta > 0L &&
            delta <= elapsed * 2L + 1_500L
        ) {
            val updatedDuration = player.duration.takeIf { it > 0L }
                ?: event.durationMs
            activeEvent = event.copy(
                durationMs = updatedDuration,
                listenedMs = event.listenedMs + delta
            )
        }

        lastPositionMs = position
        lastSampleRealtime = now
        persistActiveEvent()
    }

    private fun finishSession(naturalCompletion: Boolean = false) {
        val event = activeEvent ?: return
        val duration = event.durationMs
        // At natural transitions Media3 has already switched to the next item,
        // so player.currentPosition no longer belongs to this session. Completion
        // is therefore based on the accumulated listening time, not the new item position.
        val reachedEnd = naturalCompletion && duration > 0L &&
            event.listenedMs >= duration * 0.90

        activeEvent = event.copy(completed = reachedEnd)
        persistActiveEvent()
        activeEvent = null
    }

    private fun persistActiveEvent() {
        activeEvent?.let { pendingWrites.trySend(it) }
    }

    private fun startSampler() {
        if (samplerJob?.isActive == true) return
        samplerJob = scope.launch {
            while (isActive) {
                delay(SAMPLE_INTERVAL_MS)
                if (player.isPlaying) {
                    if (activeEvent == null) startSessionIfPossible()
                    samplePosition()
                }
            }
        }
    }

    private fun stopSampler() {
        samplerJob?.cancel()
        samplerJob = null
    }

    companion object {
        private const val SAMPLE_INTERVAL_MS = 1_000L
    }
}
