
package org.slauridev.openvkmaterialmusic.player

import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import org.slauridev.openvkmaterialmusic.OpenVkAudio
import org.slauridev.openvkmaterialmusic.data.PlaybackStatsAccountContext
import org.slauridev.openvkmaterialmusic.data.PlaybackStatsMetadata

fun OpenVkAudio.toMediaItem(existingExtras: Bundle? = null): MediaItem? {
    val audioUrl = url
        ?.takeIf { it.isNotBlank() }
        ?: return null

    val uri = Uri.parse(audioUrl)

    if (
        uri.scheme !in listOf("http", "https") ||
        uri.host.isNullOrBlank()
    ) {
        return null
    }

    val extras = Bundle(existingExtras ?: Bundle()).apply {
        putLong("album_id", albumId ?: -1L)
        putLong(PlaybackStatsMetadata.OWNER_ID, ownerId)
        putLong(PlaybackStatsMetadata.AUDIO_ID, id)
        putLong(PlaybackStatsMetadata.DURATION_MS, duration.toLong() * 1000L)

        val account = PlaybackStatsAccountContext.currentAccount
        if (!containsKey(PlaybackStatsMetadata.ACCOUNT_KEY) && account != null) {
            putString(PlaybackStatsMetadata.ACCOUNT_KEY, account.key)
            putString(PlaybackStatsMetadata.INSTANCE_URL, account.instanceUrl)
            putLong(PlaybackStatsMetadata.USER_ID, account.userId)
        }
    }

    val metadata = MediaMetadata.Builder()
        .setTitle(title)
        .setArtist(artist)
        .setAlbumTitle(albumTitle)
        .setArtworkUri(
            coverUrl?.let { Uri.parse(it) }
        )
        .setExtras(extras)
        .build()

    return MediaItem.Builder()
        .setMediaId("${ownerId}_${id}")
        .setUri(uri)
        .setMediaMetadata(metadata)
        .build()
}
