package org.slauridev.openvkmaterialmusic.data

data class DownloadHistoryEntry(
    val key: String,
    val instanceKey: String,
    val ownerId: Long,
    val audioId: Long,
    val title: String,
    val artist: String,
    val coverUrl: String?,
    val duration: Int,
    val downloadedAt: Long,
    val fileSize: Long,
    val mimeType: String,
    val date: Long? = null,
    val albumId: Long? = null,
    val albumTitle: String? = null,
    val isExplicit: Boolean = false
)

data class DownloadedPlaylistTrack(
    val ownerId: Long,
    val audioId: Long
)

data class DownloadedPlaylistEntry(
    val key: String,
    val instanceKey: String,
    val ownerId: Long,
    val albumId: Long,
    val title: String,
    val artist: String,
    val coverUrl: String?,
    val description: String?,
    val tracks: List<DownloadedPlaylistTrack>,
    val savedAt: Long
)
