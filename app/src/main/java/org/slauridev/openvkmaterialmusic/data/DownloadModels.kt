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
