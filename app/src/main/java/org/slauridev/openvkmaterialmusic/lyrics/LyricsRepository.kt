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
    val ttmlLyrics: String?
) {
    val isSynced: Boolean
        get() = !syncedLyrics.isNullOrBlank() || !ttmlLyrics.isNullOrBlank()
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
                    try {
                        Result.success(searchLrcLib(query))
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Result.failure(e)
                    }
                }
                val betterLyrics = async {
                    try {
                        Result.success(
                            searchBetterLyrics(
                                title = trackTitle,
                                artist = artist,
                                album = album.orEmpty(),
                                durationSeconds = durationSeconds
                            )
                        )
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Result.failure(e)
                    }
                }

                val lrclibResult = lrclib.await()
                val betterLyricsResult = betterLyrics.await()

                if (lrclibResult.isFailure && betterLyricsResult.isFailure) {
                    throw lrclibResult.exceptionOrNull()
                        ?: betterLyricsResult.exceptionOrNull()
                        ?: IllegalStateException("Не удалось выполнить поиск текстов")
                }

                (listOfNotNull(betterLyricsResult.getOrNull()) +
                    lrclibResult.getOrDefault(emptyList()))
                    .distinctBy { "${it.source}:${it.id}" }
            }
        }
    }

    private fun searchLrcLib(query: String): List<LyricsSearchResult> {
        val url = "https://lrclib.net/api/search".toHttpUrl().newBuilder()
            .addQueryParameter("q", query)
            .build()

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "OpenVK-Material-Music/1.0 (Android)")
            .get()
            .build()

        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("LRCLIB: HTTP ${response.code}")
            }
            val body = response.body?.string().orEmpty()
            val array = JSONArray(body)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val plain = item.optString("plainLyrics").takeIf { it.isNotBlank() && it != "null" }
                    val synced = item.optString("syncedLyrics").takeIf { it.isNotBlank() && it != "null" }
                    if (plain == null && synced == null) continue
                    add(
                        LyricsSearchResult(
                            id = item.optLong("id").toString(),
                            title = item.optString("trackName", "Без названия"),
                            artist = item.optString("artistName", "Неизвестный исполнитель"),
                            album = item.optString("albumName").takeIf { it.isNotBlank() && it != "null" },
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
            if (!response.isSuccessful) {
                null
            } else {
                val json = JSONObject(response.body?.string().orEmpty())
                val ttml = json.optString("ttml").takeIf { it.isNotBlank() && it != "null" }

                if (ttml == null) {
                    null
                } else {
                    LyricsSearchResult(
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
}
