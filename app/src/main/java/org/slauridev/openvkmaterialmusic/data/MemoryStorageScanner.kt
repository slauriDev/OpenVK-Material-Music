package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import java.io.File

data class MemoryFileItem(
    val name: String,
    val category: String,
    val sizeBytes: Long,
    val protected: Boolean = false
)

data class MemoryCategory(
    val id: String,
    val title: String,
    val sizeBytes: Long,
    val files: List<MemoryFileItem>,
    val protected: Boolean = false
)

data class MemorySnapshot(
    val categories: List<MemoryCategory>,
    val totalBytes: Long,
    val scannedAt: Long
)

object MemoryStorageScanner {

    fun scan(context: Context): MemorySnapshot {
        val appContext = context.applicationContext
        val downloadStorage = DownloadStorage(appContext)
        val categories = mutableListOf<MemoryCategory>()
        val excludedPaths = mutableSetOf<String>()

        fun exclude(file: File) {
            excludedPaths += file.absoluteFile.normalize().path
        }

        fun collectFiles(
            roots: List<File>,
            excluded: Set<String> = emptySet()
        ): List<MemoryFileItem> {
            val result = mutableListOf<MemoryFileItem>()
            val visited = mutableSetOf<String>()

            fun visit(file: File) {
                val normalized = file.absoluteFile.normalize().path
                if (normalized in excluded || !visited.add(normalized)) return

                if (file.isFile) {
                    val size = file.length()
                    if (size > 0L) {
                        result += MemoryFileItem(
                            name = file.name,
                            category = "",
                            sizeBytes = size
                        )
                    }
                } else if (file.isDirectory) {
                    file.listFiles()?.forEach(::visit)
                }
            }

            roots.forEach(::visit)
            return result
        }

        fun addCategory(
            id: String,
            title: String,
            files: List<MemoryFileItem>,
            protected: Boolean = false
        ) {
            val normalized = files.map {
                it.copy(category = title, protected = protected)
            }
            categories += MemoryCategory(
                id = id,
                title = title,
                sizeBytes = normalized.sumOf { it.sizeBytes },
                files = normalized,
                protected = protected
            )
        }

        val audioFiles = collectFiles(listOf(downloadStorage.audioDir))
        val lyricsFiles = collectFiles(listOf(downloadStorage.lyricsDir))
        val coverFiles = collectFiles(listOf(downloadStorage.coversDir))

        addCategory("audio", "Музыка", audioFiles)
        addCategory("lyrics", "Тексты", lyricsFiles)
        addCategory("covers", "Обложки", coverFiles)

        listOf(
            downloadStorage.audioDir,
            downloadStorage.lyricsDir,
            downloadStorage.coversDir
        ).forEach(::exclude)

        val downloadMetadata = downloadStorage.rootDir.listFiles()
            ?.filter { it.isFile }
            .orEmpty()
        addCategory(
            "download_data",
            "Данные загрузок",
            collectFiles(downloadMetadata)
        )
        downloadMetadata.forEach(::exclude)
        exclude(downloadStorage.rootDir)

        val statsDatabase = appContext.getDatabasePath("playback_stats.db")
        val statsFiles = listOf(
            statsDatabase,
            File(statsDatabase.path + "-wal"),
            File(statsDatabase.path + "-shm"),
            File(statsDatabase.path + "-journal")
        ).filter { it.isFile }
        addCategory(
            "stats",
            "Статистика",
            collectFiles(statsFiles),
            protected = true
        )
        statsFiles.forEach(::exclude)

        val cacheRoots = listOfNotNull(
            appContext.cacheDir,
            appContext.externalCacheDir
        ).distinctBy { it.absoluteFile.normalize().path }
        addCategory("cache", "Кэш", collectFiles(cacheRoots))
        cacheRoots.forEach(::exclude)

        val otherRoots = listOfNotNull(
            appContext.filesDir,
            appContext.getExternalFilesDir(null),
            appContext.noBackupFilesDir,
            appContext.getDatabasePath("placeholder").parentFile,
            appContext.getSharedPreferences("__memory_scan__", Context.MODE_PRIVATE)
                .let { File(appContext.applicationInfo.dataDir, "shared_prefs") }
        ).distinctBy { it.absoluteFile.normalize().path }

        val otherFiles = collectFiles(otherRoots, excludedPaths)
        addCategory("other", "Прочие данные", otherFiles)

        val sortedCategories = categories
            .filter { it.sizeBytes > 0L }
            .sortedByDescending { it.sizeBytes }

        return MemorySnapshot(
            categories = sortedCategories,
            totalBytes = sortedCategories.sumOf { it.sizeBytes },
            scannedAt = System.currentTimeMillis()
        )
    }
}
