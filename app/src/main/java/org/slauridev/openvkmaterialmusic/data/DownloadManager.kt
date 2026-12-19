package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import org.slauridev.openvkmaterialmusic.OpenVkAudio
import org.slauridev.openvkmaterialmusic.OpenVkAlbum
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

enum class DownloadStatus {
    QUEUED,
    DOWNLOADING,
    PAUSED,
    FAILED
}

data class DownloadQueueItem(
    val key: String,
    val track: OpenVkAudio,
    val instanceUrl: String,
    val status: DownloadStatus,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = -1L,
    val error: String? = null
) {
    val progress: Float
        get() = if (totalBytes > 0L) {
            (downloadedBytes.toFloat() / totalBytes)
                .coerceIn(0f, 1f)
        } else {
            0f
        }

    val isIndeterminate: Boolean
        get() = totalBytes <= 0L
}

class DownloadManager private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val storage = DownloadStorage(appContext)

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    private val client = OkHttpClient.Builder()
        .addInterceptor(OfflineNetworkInterceptor())
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .callTimeout(0, TimeUnit.MILLISECONDS)
        .followRedirects(true)
        .build()

    private val coverClient = client.newBuilder()
        .readTimeout(12, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .build()

    private val workerMutex = Mutex()

    private val calls = ConcurrentHashMap<String, Call>()
    private val pauseSignals =
        ConcurrentHashMap<String, MutableStateFlow<Boolean>>()

    private val cancelledKeys =
        ConcurrentHashMap.newKeySet<String>()

    @Volatile
    private var activeKey: String? = null

    private val _queue =
        MutableStateFlow<List<DownloadQueueItem>>(emptyList())

    val queue: StateFlow<List<DownloadQueueItem>> =
        _queue.asStateFlow()

    private val _history =
        MutableStateFlow<List<DownloadHistoryEntry>>(emptyList())

    val history: StateFlow<List<DownloadHistoryEntry>> =
        _history.asStateFlow()

    private val _playlists =
        MutableStateFlow<List<DownloadedPlaylistEntry>>(emptyList())

    val playlists: StateFlow<List<DownloadedPlaylistEntry>> =
        _playlists.asStateFlow()

    init {
        scope.launch {
            _history.value = storage.reconcileHistory()
        }

        scope.launch {
            _playlists.value = storage.readPlaylists()
        }

        scope.launch {
            OfflineModeManager.enabled.collect { offline ->
                if (offline) {
                    _queue.value = _queue.value.map { item ->
                        if (
                            item.status == DownloadStatus.QUEUED ||
                            item.status == DownloadStatus.DOWNLOADING
                        ) {
                            item.copy(
                                status = DownloadStatus.PAUSED,
                                error = null
                            )
                        } else {
                            item
                        }
                    }

                    calls.values.forEach { it.cancel() }
                }
            }
        }
    }

    /**
     * Добавляет трек в очередь.
     */
    fun enqueue(
        track: OpenVkAudio,
        instanceUrl: String
    ): Boolean {
        if (OfflineModeManager.isEnabled()) return false

        val url = track.url?.takeIf { it.isNotBlank() }
            ?: return false

        val uri = Uri.parse(url)

        if (
            uri.scheme !in listOf("http", "https") ||
            uri.host.isNullOrBlank()
        ) {
            return false
        }

        val instanceKey = storage.instanceKey(instanceUrl)

        val key = storage.trackKey(
            instanceUrl,
            track.ownerId,
            track.id
        )

        if (_queue.value.any { it.key == key }) {
            return false
        }

        val existingFile = storage.audioFile(
            instanceKey,
            track.ownerId,
            track.id
        )

        if (existingFile.exists()) {
            return false
        }

        cancelledKeys.remove(key)

        pauseSignals[key] = MutableStateFlow(false)

        _queue.value = _queue.value + DownloadQueueItem(
            key = key,
            track = track,
            instanceUrl = instanceUrl,
            status = DownloadStatus.QUEUED
        )

        startWorker()
        return true
    }

    /**
     * Приостанавливает загрузку или ожидающий элемент.
     */
    fun pause(key: String) {
        val item = _queue.value.firstOrNull {
            it.key == key
        } ?: return

        if (
            item.status != DownloadStatus.QUEUED &&
            item.status != DownloadStatus.DOWNLOADING
        ) return

        pauseSignals[key]?.value = true

        updateItem(key) {
            it.copy(status = DownloadStatus.PAUSED)
        }
    }

    /**
     * Возобновляет загрузку.
     */
    fun resume(key: String) {
        if (OfflineModeManager.isEnabled()) return

        val item = _queue.value.firstOrNull {
            it.key == key
        } ?: return

        if (item.status != DownloadStatus.PAUSED) return

        cancelledKeys.remove(key)
        pauseSignals[key]?.value = false

        updateItem(key) {
            it.copy(
                status = if (activeKey == key) {
                    DownloadStatus.DOWNLOADING
                } else {
                    DownloadStatus.QUEUED
                },
                error = null
            )
        }

        startWorker()
    }

    /**
     * Отменяет загрузку или удаляет элемент из очереди.
     */
    fun cancel(key: String) {
        cancelledKeys.add(key)

        pauseSignals[key]?.value = false
        calls[key]?.cancel()

        _queue.value = _queue.value.filterNot {
            it.key == key
        }

        if (activeKey != key) {
            pauseSignals.remove(key)
            cancelledKeys.remove(key)
        }

        startWorker()
    }

    /**
     * Повторяет неудачную загрузку.
     */
    fun retry(key: String) {
        if (OfflineModeManager.isEnabled()) {
            updateItem(key) {
                it.copy(status = DownloadStatus.PAUSED)
            }
            return
        }

        pauseSignals[key] = MutableStateFlow(false)

        updateItem(key) {
            it.copy(
                status = DownloadStatus.QUEUED,
                downloadedBytes = 0L,
                totalBytes = -1L,
                error = null
            )
        }

        startWorker()
    }

    /**
     * Сохраняет исходную структуру плейлиста для офлайн-библиотеки.
     * Сам плейлист будет показан только после загрузки каждого трека.
     */
    fun savePlaylistSnapshot(
        album: OpenVkAlbum,
        tracks: List<OpenVkAudio>,
        instanceUrl: String
    ) {
        if (album.id <= 0L || tracks.isEmpty()) return

        scope.launch {
            val instanceKey = storage.instanceKey(instanceUrl)
            val snapshot = DownloadedPlaylistEntry(
                key = "${instanceKey}_${album.ownerId}_${album.id}",
                instanceKey = instanceKey,
                ownerId = album.ownerId,
                albumId = album.id,
                title = album.title,
                artist = album.artist,
                coverUrl = album.coverUrl,
                description = album.description,
                tracks = tracks.distinctBy { it.ownerId to it.id }.map {
                    DownloadedPlaylistTrack(
                        ownerId = it.ownerId,
                        audioId = it.id
                    )
                },
                savedAt = System.currentTimeMillis()
            )
            storage.savePlaylist(snapshot)
            _playlists.value = storage.readPlaylists()
        }
    }

    /**
     * Удаляет скачанный трек и его запись из истории.
     */
    fun deleteDownloaded(key: String) {
        scope.launch {
            val entry = _history.value.firstOrNull {
                it.key == key
            } ?: return@launch

            if (storage.deleteDownloaded(entry)) {
                _history.value = storage.readHistory()
            }
        }
    }

    /**
     * Удаляет только явно разрешённые файлы менеджера памяти.
     * Для аудиозагрузок использует штатное удаление вместе с историей.
     */
    suspend fun deleteMemoryFiles(files: List<MemoryFileItem>): Int =
        kotlinx.coroutines.withContext(Dispatchers.IO) {
            var deletedCount = 0
            val historyEntries = storage.readHistory()
            val audioRoot = storage.audioDir.canonicalFile
            val lyricsRoot = storage.lyricsDir.canonicalFile
            val coversRoot = storage.coversDir.canonicalFile
            val cacheRoots = listOfNotNull(
                appContext.cacheDir,
                appContext.externalCacheDir
            ).map { it.canonicalFile }

            fun isInside(file: File, root: File): Boolean {
                val path = file.canonicalPath
                val rootPath = root.canonicalPath
                return path.startsWith(rootPath + File.separator)
            }

            files.distinctBy { it.filePath }.forEach { item ->
                if (item.protected) return@forEach

                val file = runCatching { File(item.filePath).canonicalFile }
                    .getOrNull() ?: return@forEach
                if (!file.isFile) return@forEach

                val deleted = when (item.category) {
                    "Музыка" -> {
                        if (!isInside(file, audioRoot)) {
                            false
                        } else {
                            val entry = historyEntries.firstOrNull { history ->
                                storage.audioFile(
                                    history.instanceKey,
                                    history.ownerId,
                                    history.audioId
                                ).canonicalPath == file.path
                            }
                            if (entry != null) {
                                storage.deleteDownloaded(entry)
                            } else if (file.name.endsWith(".part")) {
                                file.delete()
                            } else {
                                false
                            }
                        }
                    }

                    "Тексты" -> isInside(file, lyricsRoot) && file.delete()
                    "Обложки" -> isInside(file, coversRoot) && file.delete()
                    "Кэш" -> cacheRoots.any { isInside(file, it) } && file.delete()
                    else -> false
                }

                if (deleted) deletedCount++
            }

            _history.value = storage.readHistory()
            deletedCount
        }

    private fun startWorker() {
        scope.launch {
            workerMutex.withLock {
                processQueue()
            }
        }
    }

    private suspend fun processQueue() {
        if (OfflineModeManager.isEnabled()) return

        while (true) {
            val item = _queue.value.firstOrNull {
                it.status == DownloadStatus.QUEUED
            } ?: return

            activeKey = item.key

            updateItem(item.key) {
                it.copy(
                    status = DownloadStatus.DOWNLOADING,
                    error = null
                )
            }

            try {
                val entry = downloadOne(item)

                storage.addToHistory(entry)
                _history.value = storage.readHistory()

                _queue.value = _queue.value.filterNot {
                    it.key == item.key
                }

            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                if (OfflineModeManager.isEnabled()) {
                    updateItem(item.key) {
                        it.copy(
                            status = DownloadStatus.PAUSED,
                            error = null
                        )
                    }
                } else if (item.key !in cancelledKeys) {
                    updateItem(item.key) {
                        it.copy(
                            status = DownloadStatus.FAILED,
                            error = error.message
                                ?: "Не удалось скачать трек"
                        )
                    }
                } else {
                    _queue.value = _queue.value.filterNot {
                        it.key == item.key
                    }
                }
            } finally {
                calls.remove(item.key)
                activeKey = null
                pauseSignals.remove(item.key)
                cancelledKeys.remove(item.key)
            }
        }
    }

    private suspend fun downloadOne(
        item: DownloadQueueItem
    ): DownloadHistoryEntry {
        val track = item.track
        val url = track.url
            ?: throw IOException("У трека отсутствует ссылка")

        val instanceKey = storage.instanceKey(item.instanceUrl)

        val destination = storage.audioFile(
            instanceKey,
            track.ownerId,
            track.id
        )

        val tempFile = storage.audioTempFile(
            instanceKey,
            track.ownerId,
            track.id
        )

        tempFile.parentFile?.mkdirs()
        tempFile.delete()

        val request = Request.Builder()
            .url(url)
            .header(
                "User-Agent",
                "OpenVK-Material-Music/1.0"
            )
            .get()
            .build()

        val call = client.newCall(request)
        calls[item.key] = call

        if (item.key in cancelledKeys) {
            throw IOException("Загрузка отменена")
        }

        val response = call.execute()

        var mimeType = "audio/mpeg"

        try {
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code}")
            }

            val body = response.body
                ?: throw IOException("Сервер вернул пустой файл")

            mimeType = body.contentType()
                ?.toString()
                ?.substringBefore(";")
                ?.takeIf { it.isNotBlank() }
                ?: "audio/mpeg"

            val totalBytes = body.contentLength()

            updateItem(item.key) {
                it.copy(totalBytes = totalBytes)
            }

            FileOutputStream(tempFile).use { output ->
                OvkAudioContainer.writeHeader(
                    output,
                    mimeType
                )

                body.byteStream().use { input ->
                    val buffer = ByteArray(64 * 1024)
                    var downloaded = 0L

                    while (true) {
                        pauseSignals[item.key]?.first {
                            !it
                        }

                        if (item.key in cancelledKeys) {
                            throw IOException("Загрузка отменена")
                        }

                        val count = input.read(buffer)

                        if (count == -1) break

                        output.write(buffer, 0, count)
                        downloaded += count

                        updateItem(item.key) {
                            it.copy(
                                downloadedBytes = downloaded,
                                totalBytes = totalBytes
                            )
                        }
                    }
                }

                output.flush()
                output.fd.sync()
            }
        } finally {
            response.close()
        }

        if (item.key in cancelledKeys) {
            tempFile.delete()
            throw IOException("Загрузка отменена")
        }

        if (destination.exists() && !destination.delete()) {
            tempFile.delete()
            throw IOException("Не удалось заменить старый файл")
        }

        if (!tempFile.renameTo(destination)) {
            tempFile.delete()
            throw IOException("Не удалось сохранить загруженный файл")
        }

        saveCover(
            url = track.coverUrl,
            destination = storage.coverFile(
                instanceKey,
                track.ownerId,
                track.id
            )
        )
        saveSelectedLyrics(item)

        return DownloadHistoryEntry(
            key = item.key,
            instanceKey = instanceKey,
            ownerId = track.ownerId,
            audioId = track.id,
            title = track.title,
            artist = track.artist,
            coverUrl = track.coverUrl,
            duration = track.duration,
            downloadedAt = System.currentTimeMillis(),
            fileSize = destination.length(),
            mimeType = mimeType,
            date = track.date,
            albumId = track.albumId,
            albumTitle = track.albumTitle,
            isExplicit = track.isExplicit
        )
    }

    /**
     * Сохраняет обложку рядом с офлайн-загрузкой.
     * Ошибка загрузки обложки не должна ломать загрузку аудио.
     */
    private fun saveCover(url: String?, destination: File) {
        val coverUrl = url?.takeIf { it.isNotBlank() } ?: return
        val uri = runCatching { Uri.parse(coverUrl) }.getOrNull() ?: return

        if (uri.scheme !in listOf("http", "https") || uri.host.isNullOrBlank()) {
            return
        }

        val tempFile = File(destination.parentFile, "${destination.name}.part")
        tempFile.delete()

        try {
            destination.parentFile?.mkdirs()

            val request = Request.Builder()
                .url(coverUrl)
                .header("User-Agent", "OpenVK-Material-Music/1.0")
                .get()
                .build()

            coverClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return
                val body = response.body ?: return
                if (body.contentLength() > MAX_COVER_SIZE) return

                FileOutputStream(tempFile).use { output ->
                    body.byteStream().use { input ->
                        val buffer = ByteArray(8 * 1024)
                        var totalBytes = 0L

                        while (true) {
                            val count = input.read(buffer)
                            if (count == -1) break

                            totalBytes += count
                            if (totalBytes > MAX_COVER_SIZE) {
                                throw IOException("Обложка слишком большая")
                            }

                            output.write(buffer, 0, count)
                        }
                    }

                    output.flush()
                    output.fd.sync()
                }
            }

            if (tempFile.isFile && tempFile.length() > 0L) {
                if (destination.exists()) destination.delete()
                if (!tempFile.renameTo(destination)) tempFile.delete()
            } else {
                tempFile.delete()
            }
        } catch (_: Exception) {
            tempFile.delete()
        }
    }

    private fun saveSelectedLyrics(item: DownloadQueueItem) {
        val track = item.track
        val trackKey = "${track.ownerId}_${track.id}"

        val selectedLyrics = appContext
            .getSharedPreferences(
                "lyrics_cache",
                Context.MODE_PRIVATE
            )
            .getString("selected_$trackKey", null)
            ?: return

        val instanceKey = storage.instanceKey(item.instanceUrl)

        val file = storage.lyricsFile(
            instanceKey,
            track.ownerId,
            track.id
        )

        file.writeText(selectedLyrics, Charsets.UTF_8)
    }

    private fun updateItem(
        key: String,
        transform: (DownloadQueueItem) -> DownloadQueueItem
    ) {
        _queue.value = _queue.value.map { item ->
            if (item.key == key) transform(item) else item
        }
    }

    companion object {
        private const val MAX_COVER_SIZE = 12L * 1024L * 1024L

        @Volatile
        private var INSTANCE: DownloadManager? = null

        fun get(context: Context): DownloadManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: DownloadManager(context)
                    .also { INSTANCE = it }
            }
        }
    }
}
