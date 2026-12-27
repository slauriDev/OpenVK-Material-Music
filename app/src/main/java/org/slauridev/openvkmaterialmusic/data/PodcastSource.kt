package org.slauridev.openvkmaterialmusic.data

import android.net.Uri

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
    val sourceKey: String
        get() = buildString {
            append(instanceHost(instanceUrl))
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

object PodcastSourceParser {

    fun parse(
        rawUrl: String,
        expectedInstanceUrl: String
    ): Result<PodcastSource> = runCatching {
        val uri = Uri.parse(rawUrl.trim())

        require(uri.scheme == "https" || uri.scheme == "http") {
            "Некорректная ссылка"
        }

        val host = uri.host?.lowercase()
            ?: error("В ссылке отсутствует домен")

        val expectedHost = Uri.parse(
            normalizeInstanceUrl(expectedInstanceUrl)
        ).host?.lowercase()
            ?: error("Некорректный адрес текущего инстанса")

        require(host == expectedHost) {
            "Эта ссылка принадлежит другому инстансу OpenVK"
        }

        val path = uri.path.orEmpty().trimEnd('/')

        val playlistMatch = Regex(
            "^/playlist(-?\\d+)_(\\d+)$"
        ).matchEntire(path)

        if (playlistMatch != null) {
            val ownerId = playlistMatch.groupValues[1].toLong()
            val albumId = playlistMatch.groupValues[2].toLong()

            require(ownerId != 0L && albumId > 0L) {
                "Некорректный идентификатор плейлиста"
            }

            return@runCatching PodcastSource(
                type = PodcastSourceType.PLAYLIST,
                instanceUrl = normalizeInstanceUrl(expectedInstanceUrl),
                ownerId = ownerId,
                albumId = albumId
            )
        }

        val audioMatch = Regex(
            "^/audios(-?\\d+)$"
        ).matchEntire(path)

        require(audioMatch != null) {
            "Неизвестный формат ссылки. Поддерживаются ссылки на аудио профиля, сообщества и плейлисты."
        }

        val ownerId = audioMatch.groupValues[1].toLong()

        require(ownerId != 0L) {
            "Некорректный идентификатор владельца"
        }

        PodcastSource(
            type = if (ownerId < 0L) {
                PodcastSourceType.COMMUNITY
            } else {
                PodcastSourceType.USER
            },
            instanceUrl = normalizeInstanceUrl(expectedInstanceUrl),
            ownerId = ownerId
        )
    }
}

internal fun normalizeInstanceUrl(url: String): String {
    val trimmed = url.trim().trimEnd('/')

    return if (
        trimmed.startsWith("http://") ||
        trimmed.startsWith("https://")
    ) {
        trimmed
    } else {
        "https://$trimmed"
    }
}

internal fun instanceHost(url: String): String =
    Uri.parse(normalizeInstanceUrl(url)).host
        ?.lowercase()
        ?: ""
