package org.slauridev.openvkmaterialmusic.data

/**
 * Active account identity used when a new playback queue is created.
 * The identity is copied into each MediaItem, so switching accounts does not
 * reassign an already queued track to the newly selected account.
 */
object PlaybackStatsAccountContext {
    @Volatile
    var currentAccount: PlaybackStatsAccount? = null
}
