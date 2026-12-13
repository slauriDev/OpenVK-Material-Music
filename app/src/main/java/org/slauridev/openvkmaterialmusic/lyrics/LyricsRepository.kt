package org.slauridev.openvkmaterialmusic.lyrics

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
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
                val lrclib = async {
                    runCatching {
                        searchLrclib(
                            query = query,
                            title = trackTitle,
                            artist = artist,
                            album = album.orEmpty(),
                            durationSeconds = durationSeconds
                        )
                    }.getOrDefault(emptyList())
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

                val results = (lrclib.await() + listOfNotNull(betterLyrics.await()))
                    .distinctBy { "${it.source}:${it.id}" }
                    .sortedWith(
                        compareByDescending<LyricsSearchResult> { it.isSynced }
                            .thenBy { it.source != "LRCLIB" }
                    )
                if (results.isEmpty()) {
                    throw IllegalStateException("Не удалось найти текст ни в LRCLIB, ни в Better Lyrics")
                }
                results
            }
        }
    }

    private fun searchLrclib(
        query: String,
        title: String,
        artist: String,
        album: String,
        durationSeconds: Int
    ): List<LyricsSearchResult> {
        val url = "https://lrclib.net/api/search".toHttpUrl().newBuilder().apply {
            if (title.isNotBlank()) addQueryParameter("track_name", title)
            if (artist.isNotBlank()) addQueryParameter("artist_name", artist)
            if (album.isNotBlank()) addQueryParameter("album_name", album)
            if (durationSeconds > 0) addQueryParameter("duration", durationSeconds.toString())
            if (title.isBlank() && artist.isBlank()) addQueryParameter("q", query)
        }.build()

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "OpenVK-Material-Music/1.0 (https://github.com/slauriDev/OpenVK-Material-Music)")
            .get()
            .build()

        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return emptyList()
            val array = JSONArray(response.body?.string().orEmpty())
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val plain = item.optString("plainLyrics").takeIf { it.isNotBlank() && it != "null" }
                    val synced = item.optString("syncedLyrics").takeIf { it.isNotBlank() && it != "null" }
                    if (plain == null && synced == null) continue
                    add(
                        LyricsSearchResult(
                            id = item.optString("id", index.toString()),
                            title = item.optString("trackName").ifBlank { title.ifBlank { query } },
                            artist = item.optString("artistName").ifBlank { artist },
                            album = item.optString("albumName").takeIf { it.isNotBlank() && it != "null" }
                                ?: album.takeIf { it.isNotBlank() },
                            source = "LRCLIB",
                            plainLyrics = plain,
                            syncedLyrics = synced,
                            ttmlLyrics = null
                        )
                    )
                }
            }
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
