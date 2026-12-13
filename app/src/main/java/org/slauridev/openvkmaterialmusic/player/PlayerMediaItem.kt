
package org.slauridev.openvkmaterialmusic.player

import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import org.slauridev.openvkmaterialmusic.OpenVkAudio

fun OpenVkAudio.toMediaItem(): MediaItem? {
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

    val metadata = MediaMetadata.Builder()
        .setTitle(title)
        .setArtist(artist)
        .setAlbumTitle(albumTitle)
        .setArtworkUri(
            coverUrl?.let { Uri.parse(it) }
        )
        .setExtras(
            Bundle().apply {
                putLong("album_id", albumId ?: -1L)
            }
        )
        .build()

    return MediaItem.Builder()
        .setMediaId("${ownerId}_${id}")
        .setUri(uri)
        .setMediaMetadata(metadata)
        .build()
}
