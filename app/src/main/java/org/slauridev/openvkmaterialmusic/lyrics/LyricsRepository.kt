package org.slauridev.openvkmaterialmusic.lyrics

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class LyricsSearchResult(
    val id: String,
    val title: String,
    val artist: String,
    val album: String?,
    val source: String,
    val plainLyrics: String?,
    val syncedLyrics: String?,
    val ttmlLyrics: String?,
    val lrcmuxJson: String? = null,
    val syncLevel: String? = null
) {
    val isSynced: Boolean
        get() = !syncedLyrics.isNullOrBlank() ||
            !ttmlLyrics.isNullOrBlank() ||
            syncLevel == "line" ||
            syncLevel == "word"
}

class LyricsRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun search(
        query: String,
        trackTitle: String,
        artist: String,
        album: String?,
        durationSeconds: Int
    ): Result<List<LyricsSearchResult>> = withContext(Dispatchers.IO) {
        runCatching {
            coroutineScope {
                val muxSources = listOf("lrclib", "genius", "kugou", "ytmusic")
                val muxRequests = muxSources.map { source ->
                    async {
                        runCatching {
                            searchLrcMux(
                                title = trackTitle.ifBlank { query },
                                artist = artist,
                                album = album.orEmpty(),
                                durationSeconds = durationSeconds,
                                source = source
                            )
                        }.getOrNull()
                    }
                }
                val betterLyrics = async {
                    runCatching {
                        searchBetterLyrics(
                            title = trackTitle,
                            artist = artist,
                            album = album.orEmpty(),
                            durationSeconds = durationSeconds
                        )
                    }.getOrNull()
                }

                val muxResults = muxRequests.awaitAll().filterNotNull()
                val betterResult = betterLyrics.await()
                (listOfNotNull(betterResult) + muxResults)
                    .distinctBy { "${it.source}:${it.id}" }
                    .sortedWith(
                        compareByDescending<LyricsSearchResult> { it.syncLevel == "word" }
                            .thenByDescending { it.syncLevel == "line" }
                    )
                    .also { results ->
                        if (results.isEmpty()) {
                            throw IllegalStateException("Не удалось найти текст ни в одном источнике")
                        }
                    }
            }
        }
    }

    private fun searchLrcMux(
        title: String,
        artist: String,
        album: String,
        durationSeconds: Int,
        source: String
    ): LyricsSearchResult? {
        if (title.isBlank() || artist.isBlank()) return null

        val url = "https://api.lrcmux.dev/get".toHttpUrl().newBuilder()
            .addQueryParameter("title", title)
            .addQueryParameter("artist", artist)
            .addQueryParameter("format", "json")
            .addQueryParameter("level", "word")
            .addQueryParameter("sources", source)
            .apply {
                if (album.isNotBlank()) addQueryParameter("album", album)
                if (durationSeconds > 0) addQueryParameter("duration", durationSeconds.toString())
            }
            .build()

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "OpenVK-Material-Music/1.0 (https://github.com/slauriDev/OpenVK-Material-Music)")
            .get()
            .build()

        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val raw = response.body?.string().orEmpty()
            if (raw.isBlank()) return null
            val json = JSONObject(raw)
            val lines = json.optJSONArray("lines") ?: return null
            if (lines.length() == 0) return null

            val track = json.optJSONObject("track") ?: JSONObject()
            val meta = json.optJSONObject("meta") ?: JSONObject()
            val sourceMeta = meta.optJSONObject("source")
            val sourceName = sourceMeta?.optString("name")
                ?.takeIf { !it.isNullOrBlank() && it != "null" }
                ?: source.replaceFirstChar { it.uppercase() }
            val level = meta.optString("level").takeIf { it.isNotBlank() && it != "null" }
            val plainText = buildString {
                for (index in 0 until lines.length()) {
                    val line = lines.optJSONObject(index) ?: continue
                    val text = line.optString("text").trim()
                    if (text.isNotBlank()) {
                        if (isNotEmpty()) append('\n')
                        append(text)
                    }
                }
            }.takeIf { it.isNotBlank() }

            LyricsSearchResult(
                id = "lrcmux_$source",
                title = track.optString("title").takeIf { it.isNotBlank() && it != "null" } ?: title,
                artist = track.optString("artist").takeIf { it.isNotBlank() && it != "null" } ?: artist,
                album = track.optString("album").takeIf { it.isNotBlank() && it != "null" }
                    ?: album.takeIf { it.isNotBlank() },
                source = "LRCMux · $sourceName",
                plainLyrics = if (level == "none") plainText else null,
                syncedLyrics = null,
                ttmlLyrics = null,
                lrcmuxJson = raw,
                syncLevel = level
            )
        }
    }

    private fun searchBetterLyrics(
        title: String,
        artist: String,
        album: String,
        durationSeconds: Int
    ): LyricsSearchResult? {
        if (title.isBlank() || artist.isBlank() || durationSeconds <= 0) return null

        val url = "https://api.betterlyrics.org/getLyrics".toHttpUrl().newBuilder()
            .addQueryParameter("s", title)
            .addQueryParameter("a", artist)
            .addQueryParameter("al", album)
            .addQueryParameter("d", durationSeconds.toString())
            .build()

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "OpenVK-Material-Music/1.0 (Android)")
            .get()
            .build()

        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) null else {
                val json = JSONObject(response.body?.string().orEmpty())
                val ttml = json.optString("ttml").takeIf { it.isNotBlank() && it != "null" }
                if (ttml == null) null else LyricsSearchResult(
                    id = "betterlyrics",
                    title = title,
                    artist = artist,
                    album = album.takeIf { it.isNotBlank() },
                    source = "Better Lyrics",
                    plainLyrics = null,
                    syncedLyrics = null,
                    ttmlLyrics = ttml
                )
            }
        }
    }
}
