package org.slauridev.openvkmaterialmusic.player

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaController
import org.slauridev.openvkmaterialmusic.OpenVkAudio
import org.slauridev.openvkmaterialmusic.data.DownloadHistoryEntry
import org.slauridev.openvkmaterialmusic.data.DownloadStorage
import org.slauridev.openvkmaterialmusic.data.PlaybackStatsAccountContext
import org.slauridev.openvkmaterialmusic.data.PlaybackStatsMetadata

fun MediaController.playTracks(
    tracks: List<OpenVkAudio>,
    selectedTrack: OpenVkAudio,
    shuffle: Boolean = false
): Boolean {
    val playableTracks = tracks.mapNotNull { track ->
        track.toMediaItem()?.let { mediaItem ->
            track to mediaItem
        }
    }

    if (playableTracks.isEmpty()) {
        return false
    }

    val selectedIndex = if (shuffle) {
        playableTracks.indices.random()
    } else {
        playableTracks.indexOfFirst { (track, _) ->
            track.id == selectedTrack.id &&
                track.ownerId == selectedTrack.ownerId
        }.let { index ->
            if (index >= 0) index else 0
        }
    }

    setMediaItems(
        playableTracks.map { it.second },
        selectedIndex,
        0L
    )

    shuffleModeEnabled = shuffle
    prepare()
    play()

    return true
}


/**
 * Запускает локальную библиотеку загрузок с выбранного трека.
 * Отсутствующие файлы пропускаются, сетевые URL не используются.
 */
fun MediaController.playDownloadedTracks(
    context: Context,
    entries: List<DownloadHistoryEntry>,
    selectedEntry: DownloadHistoryEntry
): Boolean {
    val storage = DownloadStorage(context)
    val playable = entries.mapNotNull { entry ->
        val audioFile = storage.audioFile(
            entry.instanceKey,
            entry.ownerId,
            entry.audioId
        ).takeIf { it.isFile } ?: return@mapNotNull null

        val coverFile = storage.coverFile(
            entry.instanceKey,
            entry.ownerId,
            entry.audioId
        ).takeIf { it.isFile }

        val account = PlaybackStatsAccountContext.currentAccount
        val extras = Bundle().apply {
            putLong(PlaybackStatsMetadata.OWNER_ID, entry.ownerId)
            putLong(PlaybackStatsMetadata.AUDIO_ID, entry.audioId)
            putLong(PlaybackStatsMetadata.DURATION_MS, entry.duration.toLong() * 1000L)
            if (account != null) {
                putString(PlaybackStatsMetadata.ACCOUNT_KEY, account.key)
                putString(PlaybackStatsMetadata.INSTANCE_URL, account.instanceUrl)
                putLong(PlaybackStatsMetadata.USER_ID, account.userId)
            }
        }

        val metadata = MediaMetadata.Builder()
            .setTitle(entry.title)
            .setArtist(entry.artist)
            .setArtworkUri(coverFile?.let { Uri.fromFile(it) })
            .setExtras(extras)
            .build()

        MediaItem.Builder()
            .setMediaId("download_${entry.key}")
            .setUri(Uri.fromFile(audioFile))
            .setMediaMetadata(metadata)
            .build()
    }

    if (playable.isEmpty()) return false

    val selectedIndex = playable.indexOfFirst {
        it.mediaId == "download_${selectedEntry.key}"
    }.takeIf { it >= 0 } ?: 0

    setMediaItems(playable, selectedIndex, 0L)
    shuffleModeEnabled = false
    prepare()
    play()
    return true
}
