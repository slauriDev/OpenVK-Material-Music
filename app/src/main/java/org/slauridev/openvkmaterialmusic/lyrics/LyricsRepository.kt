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
    val syncLevel: String? = null,
    val durationSeconds: Int? = null,
    val submitterName: String? = null,
    val submitterKeyId: String? = null
) {
    val isSynced: Boolean
        get() = !syncedLyrics.isNullOrBlank() ||
            !ttmlLyrics.isNullOrBlank() ||
            syncLevel == "line" ||
            syncLevel == "word"
}

class LyricsRepository {
    private val client = OkHttpClient.Builder()
        .addInterceptor(org.slauridev.openvkmaterialmusic.data.OfflineNetworkInterceptor())
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun search(query: String): Result<List<LyricsSearchResult>> = withContext(Dispatchers.IO) {
        runCatching {
            coroutineScope {
                val lrclib = async { runCatching { searchLrclib(query) } }
                val unison = async { runCatching { searchUnison(query) } }
                val lrclibResult = lrclib.await()
                val unisonResult = unison.await()
                val results = (lrclibResult.getOrDefault(emptyList()) + unisonResult.getOrDefault(emptyList()))
                    .distinctBy { "${it.source}:${it.id}" }
                    .sortedWith(
                        compareByDescending<LyricsSearchResult> { it.isSynced }
                            .thenBy { it.source != "LRCLIB" }
                    )
                if (results.isEmpty() && lrclibResult.isFailure && unisonResult.isFailure) {
                    throw IllegalStateException("Не удалось выполнить поиск в источниках текстов")
                }
                results
            }
        }
    }

    private fun searchLrclib(query: String): List<LyricsSearchResult> {
        val url = "https://lrclib.net/api/search".toHttpUrl().newBuilder()
            .addQueryParameter("q", query)
            .build()

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "OpenVK-Material-Music/1.0 (https://github.com/slauriDev/OpenVK-Material-Music)")
            .get()
            .build()

        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("LRCLIB: HTTP ${response.code}")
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
                            title = item.optString("trackName"),
                            artist = item.optString("artistName"),
                            album = item.optString("albumName").takeIf { it.isNotBlank() && it != "null" },
                            source = "LRCLIB",
                            plainLyrics = plain,
                            syncedLyrics = synced,
                            ttmlLyrics = null,
                            durationSeconds = item.optDouble("duration", -1.0)
                                .takeIf { it > 0.0 }?.toInt()
                        )
                    )
                }
            }
        }
    }

    private suspend fun searchUnison(query: String): List<LyricsSearchResult> = coroutineScope {
        val searchUrl = "https://unison.betterlyrics.org/lyrics/search".toHttpUrl().newBuilder()
            .addQueryParameter("q", query)
            .addQueryParameter("limit", "12")
            .build()
        val searchRequest = Request.Builder()
            .url(searchUrl)
            .header("User-Agent", "OpenVK-Material-Music/1.0 (https://github.com/slauriDev/OpenVK-Material-Music)")
            .get()
            .build()

        val candidates = client.newCall(searchRequest).execute().use { response ->
            if (!response.isSuccessful) error("Unison: HTTP ${response.code}")
            val root = JSONObject(response.body?.string().orEmpty())
            val data = root.optJSONArray("data") ?: JSONArray()
            buildList {
                for (index in 0 until data.length()) {
                    data.optJSONObject(index)?.let(::add)
                }
            }
        }

        candidates.map { candidate ->
            async {
                runCatching {
                    val id = candidate.optString("id")
                    require(id.isNotBlank()) { "Unison result has no ID" }
                    val detailUrl = "https://unison.betterlyrics.org/lyrics/$id".toHttpUrl()
                    val detailRequest = Request.Builder()
                        .url(detailUrl)
                        .header("User-Agent", "OpenVK-Material-Music/1.0 (https://github.com/slauriDev/OpenVK-Material-Music)")
                        .get()
                        .build()
                    client.newCall(detailRequest).execute().use { response ->
                        if (!response.isSuccessful) error("Unison lyric: HTTP ${response.code}")
                        val data = JSONObject(response.body?.string().orEmpty()).optJSONObject("data")
                            ?: error("Unison returned an empty lyric")
                        val lyrics = data.optString("lyrics").takeIf { it.isNotBlank() && it != "null" }
                            ?: error("Unison lyric body is empty")
                        val format = data.optString("format")
                        val submitter = data.optJSONObject("submitter")
                        val duration = candidate.optInt("duration", 0).takeIf { it > 0 }
                        LyricsSearchResult(
                            id = id,
                            title = data.optString("song").ifBlank { candidate.optString("song") },
                            artist = data.optString("artist").ifBlank { candidate.optString("artist") },
                            album = data.optString("album").takeIf { it.isNotBlank() && it != "null" }
                                ?: candidate.optString("album").takeIf { it.isNotBlank() && it != "null" },
                            source = "Unison",
                            plainLyrics = lyrics.takeIf { format == "plain" },
                            syncedLyrics = lyrics.takeIf { format == "lrc" },
                            ttmlLyrics = lyrics.takeIf { format == "ttml" },
                            durationSeconds = duration,
                            submitterName = submitter?.optString("displayName")?.takeIf { it.isNotBlank() },
                            submitterKeyId = submitter?.optString("keyId")?.takeIf { it.isNotBlank() }
                        )
                    }
                }
            }
        }.awaitAll().mapNotNull { it.getOrNull() }
    }
}
