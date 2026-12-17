package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.security.MessageDigest
import java.util.Locale

class DownloadStorage(context: Context) {

    private val appContext = context.applicationContext

    val rootDir: File = File(
        appContext.getExternalFilesDir(null) ?: appContext.filesDir,
        "downloads"
    )

    val audioDir = File(rootDir, "audio")
    val lyricsDir = File(rootDir, "lyrics")
    val coversDir = File(rootDir, "covers")

    val manifestFile = File(rootDir, "downloads.json")
    val playlistsFile = File(rootDir, "playlists.json")

    init {
        rootDir.mkdirs()
        audioDir.mkdirs()
        lyricsDir.mkdirs()
        coversDir.mkdirs()
    }

    fun instanceKey(instanceUrl: String): String {
        val host = Uri.parse(
            if (instanceUrl.startsWith("http")) {
                instanceUrl
            } else {
                "https://$instanceUrl"
            }
        ).host
            ?.lowercase(Locale.ROOT)
            ?: instanceUrl.trim().lowercase(Locale.ROOT)

        val hash = MessageDigest.getInstance("SHA-256")
            .digest(host.toByteArray(Charsets.UTF_8))

        return hash.take(6).joinToString("") {
            "%02x".format(it)
        }
    }

    fun trackKey(
        instanceUrl: String,
        ownerId: Long,
        audioId: Long
    ): String {
        return "${instanceKey(instanceUrl)}_${ownerId}_${audioId}"
    }

    fun audioFile(
        instanceKey: String,
        ownerId: Long,
        audioId: Long
    ) = File(
        audioDir,
        "${instanceKey}_${ownerId}_${audioId}.ovkaudio"
    )

    fun audioTempFile(
        instanceKey: String,
        ownerId: Long,
        audioId: Long
    ) = File(
        audioDir,
        "${instanceKey}_${ownerId}_${audioId}.ovkaudio.part"
    )

    fun lyricsFile(
        instanceKey: String,
        ownerId: Long,
        audioId: Long
    ) = File(
        lyricsDir,
        "${instanceKey}_${ownerId}_${audioId}.ovklyrics"
    )

    fun coverFile(
        instanceKey: String,
        ownerId: Long,
        audioId: Long
    ) = File(
        coversDir,
        "${instanceKey}_${ownerId}_${audioId}.img"
    )

    /**
     * Читает историю загрузок.
     * Вызывать на Dispatchers.IO.
     */
    fun readHistory(): List<DownloadHistoryEntry> {
        if (!manifestFile.exists()) return emptyList()

        val root = runCatching {
            JSONObject(manifestFile.readText(Charsets.UTF_8))
        }.getOrElse {
            return emptyList()
        }

        val array = root.optJSONArray("history")
            ?: return emptyList()

        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue

                val entry = runCatching {
                    DownloadHistoryEntry(
                        key = item.getString("key"),
                        instanceKey = item.getString("instanceKey"),
                        ownerId = item.getLong("ownerId"),
                        audioId = item.getLong("audioId"),
                        title = item.optString("title"),
                        artist = item.optString("artist"),
                        coverUrl = item.optString("coverUrl")
                            .takeIf { it.isNotBlank() && it != "null" },
                        duration = item.optInt("duration"),
                        downloadedAt = item.getLong("downloadedAt"),
                        fileSize = item.optLong("fileSize"),
                        mimeType = item.optString(
                            "mimeType",
                            "audio/mpeg"
                        ),
                        date = item.optLong("date").takeIf { it > 0L },
                        albumId = item.optLong("albumId").takeIf { it != 0L },
                        albumTitle = item.optString("albumTitle")
                            .takeIf { it.isNotBlank() && it != "null" },
                        isExplicit = item.optBoolean("isExplicit", false)
                    )
                }.getOrNull()

                if (entry != null) add(entry)
            }
        }.sortedByDescending { it.downloadedAt }
    }

    /**
     * Полностью сохраняет историю.
     * Вызывать на Dispatchers.IO.
     */
    fun writeHistory(entries: List<DownloadHistoryEntry>) {
        rootDir.mkdirs()

        val array = JSONArray()

        entries
            .sortedByDescending { it.downloadedAt }
            .forEach { entry ->
                array.put(
                    JSONObject().apply {
                        put("key", entry.key)
                        put("instanceKey", entry.instanceKey)
                        put("ownerId", entry.ownerId)
                        put("audioId", entry.audioId)
                        put("title", entry.title)
                        put("artist", entry.artist)
                        put("coverUrl", entry.coverUrl ?: JSONObject.NULL)
                        put("duration", entry.duration)
                        put("downloadedAt", entry.downloadedAt)
                        put("fileSize", entry.fileSize)
                        put("mimeType", entry.mimeType)
                        put("date", entry.date ?: JSONObject.NULL)
                        put("albumId", entry.albumId ?: JSONObject.NULL)
                        put("albumTitle", entry.albumTitle ?: JSONObject.NULL)
                        put("isExplicit", entry.isExplicit)
                    }
                )
            }

        val root = JSONObject().apply {
            put("version", 1)
            put("history", array)
        }

        val tempFile = File(rootDir, "downloads.json.tmp")

        FileOutputStream(tempFile).use { output ->
            output.write(root.toString().toByteArray(Charsets.UTF_8))
            output.fd.sync()
        }

        if (manifestFile.exists() && !manifestFile.delete()) {
            tempFile.delete()
            throw IOException("Не удалось обновить downloads.json")
        }

        if (!tempFile.renameTo(manifestFile)) {
            tempFile.delete()
            throw IOException("Не удалось сохранить downloads.json")
        }
    }

    /**
     * Добавляет запись или обновляет существующую.
     */
    fun addToHistory(entry: DownloadHistoryEntry) {
        val updated = readHistory()
            .filterNot { it.key == entry.key }
            .plus(entry)

        writeHistory(updated)
    }

    /**
     * Удаляет запись из истории.
     */
    fun removeFromHistory(key: String) {
        writeHistory(
            readHistory().filterNot { it.key == key }
        )
    }

    /**
     * Читает сохранённые снимки плейлистов.
     * Вызывать на Dispatchers.IO.
     */
    fun readPlaylists(): List<DownloadedPlaylistEntry> {
        if (!playlistsFile.exists()) return emptyList()

        val root = runCatching {
            JSONObject(playlistsFile.readText(Charsets.UTF_8))
        }.getOrNull() ?: return emptyList()

        val array = root.optJSONArray("playlists") ?: return emptyList()

        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val trackArray = item.optJSONArray("tracks") ?: continue
                val tracks = buildList {
                    for (trackIndex in 0 until trackArray.length()) {
                        val track = trackArray.optJSONObject(trackIndex) ?: continue
                        val ownerId = track.optLong("ownerId")
                        val audioId = track.optLong("audioId")
                        if (ownerId != 0L && audioId != 0L) {
                            add(DownloadedPlaylistTrack(ownerId, audioId))
                        }
                    }
                }
                val entry = runCatching {
                    DownloadedPlaylistEntry(
                        key = item.getString("key"),
                        instanceKey = item.getString("instanceKey"),
                        ownerId = item.getLong("ownerId"),
                        albumId = item.getLong("albumId"),
                        title = item.optString("title"),
                        artist = item.optString("artist"),
                        coverUrl = item.optString("coverUrl")
                            .takeIf { it.isNotBlank() && it != "null" },
                        description = item.optString("description")
                            .takeIf { it.isNotBlank() && it != "null" },
                        tracks = tracks,
                        savedAt = item.optLong("savedAt")
                    )
                }.getOrNull()
                if (entry != null && entry.tracks.isNotEmpty()) add(entry)
            }
        }.sortedByDescending { it.savedAt }
    }

    /**
     * Полностью сохраняет снимки плейлистов.
     * Вызывать на Dispatchers.IO.
     */
    fun writePlaylists(entries: List<DownloadedPlaylistEntry>) {
        rootDir.mkdirs()
        val array = JSONArray()

        entries.forEach { entry ->
            val tracks = JSONArray().apply {
                entry.tracks.forEach { track ->
                    put(JSONObject().apply {
                        put("ownerId", track.ownerId)
                        put("audioId", track.audioId)
                    })
                }
            }
            array.put(JSONObject().apply {
                put("key", entry.key)
                put("instanceKey", entry.instanceKey)
                put("ownerId", entry.ownerId)
                put("albumId", entry.albumId)
                put("title", entry.title)
                put("artist", entry.artist)
                put("coverUrl", entry.coverUrl ?: JSONObject.NULL)
                put("description", entry.description ?: JSONObject.NULL)
                put("tracks", tracks)
                put("savedAt", entry.savedAt)
            })
        }

        val root = JSONObject().apply {
            put("version", 1)
            put("playlists", array)
        }
        val tempFile = File(rootDir, "playlists.json.tmp")
        FileOutputStream(tempFile).use { output ->
            output.write(root.toString().toByteArray(Charsets.UTF_8))
            output.fd.sync()
        }
        if (playlistsFile.exists() && !playlistsFile.delete()) {
            tempFile.delete()
            throw IOException("Не удалось обновить playlists.json")
        }
        if (!tempFile.renameTo(playlistsFile)) {
            tempFile.delete()
            throw IOException("Не удалось сохранить playlists.json")
        }
    }

    fun savePlaylist(entry: DownloadedPlaylistEntry) {
        writePlaylists(
            readPlaylists().filterNot { it.key == entry.key } + entry
        )
    }

    /**
     * Удаляет запись, если соответствующего файла больше нет.
     * Полезно при запуске приложения.
     */
    fun reconcileHistory(): List<DownloadHistoryEntry> {
        val current = readHistory()

        val valid = current.filter { entry ->
            audioFile(
                entry.instanceKey,
                entry.ownerId,
                entry.audioId
            ).isFile
        }

        if (valid.size != current.size) {
            writeHistory(valid)
        }

        return valid
    }

    /**
     * Удаляет скачанный файл, текстовый файл lyrics
     * и соответствующую запись истории.
     */
    fun deleteDownloaded(entry: DownloadHistoryEntry): Boolean {
        val audio = audioFile(
            entry.instanceKey,
            entry.ownerId,
            entry.audioId
        )

        if (audio.exists() && !audio.delete()) {
            return false
        }

        lyricsFile(
            entry.instanceKey,
            entry.ownerId,
            entry.audioId
        ).delete()

        coverFile(
            entry.instanceKey,
            entry.ownerId,
            entry.audioId
        ).delete()

        removeFromHistory(entry.key)

        return true
    }
}

object OvkAudioContainer {

    private val MAGIC = byteArrayOf(
        0x4F, 0x56, 0x4B, 0x41,
        0x55, 0x44, 0x30, 0x31
    )

    data class Header(
        val mimeType: String,
        val payloadOffset: Long
    )

    fun writeHeader(
        output: OutputStream,
        mimeType: String
    ): Long {
        val mimeBytes = mimeType
            .takeIf { it.isNotBlank() }
            ?.toByteArray(Charsets.UTF_8)
            ?: "audio/mpeg".toByteArray(Charsets.UTF_8)

        require(mimeBytes.size in 1..1024)

        val header = DataOutputStream(output)

        header.write(MAGIC)
        header.writeShort(mimeBytes.size)
        header.write(mimeBytes)
        header.flush()

        return MAGIC.size.toLong() + 2L + mimeBytes.size
    }

    fun readHeader(file: File): Header {
        DataInputStream(file.inputStream().buffered()).use { input ->

            val magic = ByteArray(MAGIC.size)
            input.readFully(magic)

            require(magic.contentEquals(MAGIC)) {
                "Некорректный формат OVK Audio"
            }

            val mimeLength = input.readUnsignedShort()

            require(mimeLength in 1..1024) {
                "Некорректная длина MIME-заголовка"
            }

            val mimeBytes = ByteArray(mimeLength)
            input.readFully(mimeBytes)

            return Header(
                mimeType = String(mimeBytes, Charsets.UTF_8),
                payloadOffset = MAGIC.size.toLong() + 2L + mimeLength
            )
        }
    }
}
