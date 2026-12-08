package org.slauridev.openvkmaterialmusic.player

import androidx.media3.session.MediaController
import org.slauridev.openvkmaterialmusic.OpenVkAudio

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
