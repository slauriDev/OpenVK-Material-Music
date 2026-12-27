package org.slauridev.openvkmaterialmusic.data

enum class PodcastSourceType {
    USER,
    COMMUNITY,
    PLAYLIST
}

data class PodcastSource(
    val type: PodcastSourceType,
    val instanceUrl: String,
    val ownerId: Long,
    val albumId: Long? = null,
    val displayName: String = "",
    val enabled: Boolean = true
) {
    /**
     * Уникальный ключ источника с учётом OpenVK-инстанса.
     */
    val sourceKey: String
        get() = buildString {
            append(instanceUrl.trim().trimEnd('/'))
            append('|')
            append(type.name)
            append('|')
            append(ownerId)
            if (type == PodcastSourceType.PLAYLIST) {
                append('|')
                append(albumId ?: 0L)
            }
        }
}

data class PodcastSettings(
    val enabled: Boolean = true,
    val sources: List<PodcastSource> = emptyList()
)
