package org.slauridev.openvkmaterialmusic.player

import android.content.Context
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.slauridev.openvkmaterialmusic.OpenVkAudio
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext

private data class TrackSearchCandidate(
    val title: String,
    val artist: String
)

private data class CoverSearchResult(
    val title: String,
    val artist: String,
    val artworkUrl: String
)

/**
 * Resolves missing or stale track artwork from public music catalogs.
 *
 * Search requests are deliberately kept outside the playback path. The caller
 * can resolve covers after loading its track list and update the UI/player later.
 */
class CoverSearchManager(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "cover_search_cache",
        Context.MODE_PRIVATE
    )

    private val client = OkHttpClient.Builder()
        .addInterceptor(org.slauridev.openvkmaterialmusic.data.OfflineNetworkInterceptor())
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(12, TimeUnit.SECONDS)
        .build()

    private val itunesRequestMutex = Mutex()
    private var lastItunesRequestAt = 0L

    suspend fun findCover(track: OpenVkAudio): String? = withContext(Dispatchers.IO) {
        val cacheKey = cacheKey(track.title, track.artist)
        val cached = preferences.getString(cacheKey, null)

        if (cached != null && cached != NOT_FOUND) {
            if (cached.startsWith("$NOT_FOUND:")) {
                val cachedAt = cached.substringAfter(':').toLongOrNull() ?: 0L
                if (System.currentTimeMillis() - cachedAt < NEGATIVE_CACHE_TTL_MS) {
                    return@withContext null
                }
                preferences.edit().remove(cacheKey).apply()
            } else {
                return@withContext cached
            }
        } else if (cached == NOT_FOUND) {
            preferences.edit().remove(cacheKey).apply()
        }

        val candidates = buildCandidates(track.title, track.artist)
        if (candidates.isEmpty()) {
            preferences.edit()
                .putString(cacheKey, "$NOT_FOUND:${System.currentTimeMillis()}")
                .apply()
            return@withContext null
        }

        // The token set is the same for reversed "artist - title" variants.
        // We search once and score every possible orientation against the results.
        val query = candidates.first().let { "${it.title} ${it.artist}" }.trim()
        val itunesResults = searchItunes(query)
        val itunesMatch = chooseBest(itunesResults, candidates)

        val artwork = if (itunesMatch != null && itunesMatch.score >= MATCH_THRESHOLD) {
            itunesMatch.result.artworkUrl
        } else {
            val deezerResults = searchDeezer(query)
            val deezerMatch = chooseBest(deezerResults, candidates)
            if (deezerMatch != null && deezerMatch.score >= MATCH_THRESHOLD) {
                deezerMatch.result.artworkUrl
            } else {
                null
            }
        }

        preferences.edit()
            .putString(
                cacheKey,
                artwork ?: "$NOT_FOUND:${System.currentTimeMillis()}"
            )
            .apply()

        artwork
    }

    private suspend fun searchItunes(query: String): List<CoverSearchResult> {
        if (query.isBlank()) return emptyList()

        // Apple's Search API documents an approximate limit of 20 requests/minute.
        itunesRequestMutex.lock()
        try {
            val waitMs = ITUNES_INTERVAL_MS - (System.currentTimeMillis() - lastItunesRequestAt)
            if (waitMs > 0L) delay(waitMs)
            lastItunesRequestAt = System.currentTimeMillis()
        } finally {
            itunesRequestMutex.unlock()
        }

        return runCatching {
            val url = "https://itunes.apple.com/search".toHttpUrl()
                .newBuilder()
                .addQueryParameter("term", query)
                .addQueryParameter("media", "music")
                .addQueryParameter("entity", "song")
                .addQueryParameter("country", "us")
                .addQueryParameter("limit", "15")
                .build()

            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use emptyList()
                val json = JSONObject(response.body?.string().orEmpty())
                val items = json.optJSONArray("results") ?: return@use emptyList()
                buildList {
                    for (index in 0 until items.length()) {
                        val item = items.optJSONObject(index) ?: continue
                        val artwork = item.optString("artworkUrl100")
                            .takeIf { it.startsWith("http") }
                            ?: continue
                        val largeArtwork = artwork
                            .replace("100x100bb", "600x600bb")
                            .replace("100x100-75", "600x600-75")

                        add(
                            CoverSearchResult(
                                title = item.optString("trackName"),
                                artist = item.optString("artistName"),
                                artworkUrl = largeArtwork
                            )
                        )
                    }
                }
            }
        }.getOrElse { emptyList() }
    }

    private suspend fun searchDeezer(query: String): List<CoverSearchResult> =
        withContext(Dispatchers.IO) {
            if (query.isBlank()) return@withContext emptyList()

            runCatching {
                val url = "https://api.deezer.com/search".toHttpUrl()
                    .newBuilder()
                    .addQueryParameter("q", query)
                    .addQueryParameter("limit", "15")
                    .build()

                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use emptyList()
                    val json = JSONObject(response.body?.string().orEmpty())
                    val items = json.optJSONArray("data") ?: return@use emptyList()

                    buildList {
                        for (index in 0 until items.length()) {
                            val item = items.optJSONObject(index) ?: continue
                            val artist = item.optJSONObject("artist")
                                ?.optString("name")
                                .orEmpty()
                            val album = item.optJSONObject("album")
                            val artwork = album?.optString("cover_xl")
                                ?.takeIf { it.startsWith("http") }
                                ?: album?.optString("cover_big")
                                    ?.takeIf { it.startsWith("http") }
                                ?: continue

                            add(
                                CoverSearchResult(
                                    title = item.optString("title"),
                                    artist = artist,
                                    artworkUrl = artwork
                                )
                            )
                        }
                    }
                }
            }.getOrElse { emptyList() }
        }

    private fun buildCandidates(
        rawTitle: String,
        rawArtist: String
    ): List<TrackSearchCandidate> {
        val title = cleanMetadata(rawTitle)
        val artist = cleanMetadata(rawArtist)
        val knownArtist = artist.takeUnless(::isUnknownArtist)
        val candidates = linkedSetOf<TrackSearchCandidate>()

        if (title.isNotBlank() && knownArtist != null) {
            candidates += TrackSearchCandidate(title, knownArtist)
        }

        val split = splitCombinedTitle(title)
        if (split != null) {
            val (left, right) = split
            if (knownArtist == null) {
                // Both conventions occur in OpenVK uploads:
                // "title - artist" and "artist - title".
                candidates += TrackSearchCandidate(left, right)
                candidates += TrackSearchCandidate(right, left)
            } else {
                candidates += TrackSearchCandidate(left, knownArtist)
                candidates += TrackSearchCandidate(right, knownArtist)

                val artistMatchesLeft = similarity(left, knownArtist)
                val artistMatchesRight = similarity(right, knownArtist)
                when {
                    artistMatchesLeft > artistMatchesRight ->
                        candidates.add(TrackSearchCandidate(right, left))
                    artistMatchesRight > artistMatchesLeft ->
                        candidates.add(TrackSearchCandidate(left, right))
                }
            }
        }

        if (title.isNotBlank() && knownArtist == null && split == null) {
            candidates += TrackSearchCandidate(title, "")
        }

        return candidates.filter { it.title.isNotBlank() }.distinct()
    }

    private fun splitCombinedTitle(title: String): Pair<String, String>? {
        val separators = listOf(" — ", " – ", " - ", " —", "–", "-")
        for (separator in separators) {
            val index = title.indexOf(separator)
            if (index <= 0) continue
            val left = title.substring(0, index).trim()
            val right = title.substring(index + separator.length).trim()
            if (left.isNotBlank() && right.isNotBlank()) {
                return left to right
            }
        }
        return null
    }

    private fun cleanMetadata(value: String): String =
        value.trim()
            .replace(Regex("\\s+"), " ")
            .trim(' ', '-', '—', '–', '·', '•')

    private fun isUnknownArtist(value: String): Boolean {
        val normalized = normalize(value).replace(" ", "")
        if (normalized.isBlank()) return true
        return normalized in setOf(
            "unknown",
            "unknownartist",
            "unknownperformer",
            "artist",
            "исполнитель",
            "неизвестно",
            "неизвестный",
            "неизвестнопоумолчанию",
            "неизвестныйисполнитель",
            "неизвестныйартист"
        ) || normalized.contains("unknownartist") ||
            normalized.contains("неизвестныйисполнитель")
    }

    private fun chooseBest(
        results: List<CoverSearchResult>,
        candidates: List<TrackSearchCandidate>
    ): ScoredResult? {
        var best: ScoredResult? = null

        for (result in results) {
            for (candidate in candidates) {
                val titleScore = similarity(candidate.title, result.title)
                val artistScore = if (candidate.artist.isBlank()) {
                    0.5f
                } else {
                    similarity(candidate.artist, result.artist)
                }
                val score = titleScore * 0.68f + artistScore * 0.32f

                if (best == null || score > best.score) {
                    best = ScoredResult(result, score)
                }
            }
        }

        return best
    }

    private fun similarity(first: String, second: String): Float {
        val a = normalize(first)
        val b = normalize(second)
        if (a.isBlank() || b.isBlank()) return 0f
        if (a == b) return 1f
        if (a.contains(b) || b.contains(a)) return 0.88f

        val firstWords = a.split(' ').filter(String::isNotBlank).toSet()
        val secondWords = b.split(' ').filter(String::isNotBlank).toSet()
        val union = firstWords union secondWords
        val jaccard = if (union.isEmpty()) 0f else {
            (firstWords intersect secondWords).size.toFloat() / union.size
        }
        return jaccard
    }

    private fun normalize(value: String): String =
        value.lowercase()
            .replace(Regex("\\([^)]*\\)"), " ")
            .replace(Regex("\\[[^]]*]"), " ")
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun cacheKey(title: String, artist: String): String {
        val source = "${normalize(title)}|${normalize(artist)}"
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(source.toByteArray(Charsets.UTF_8))
        return "cover_${digest.joinToString("") { "%02x".format(it) }}"
    }

    private data class ScoredResult(
        val result: CoverSearchResult,
        val score: Float
    )

    private companion object {
        const val NOT_FOUND = "__not_found__"
        const val MATCH_THRESHOLD = 0.72f
        const val ITUNES_INTERVAL_MS = 3_100L
        const val NEGATIVE_CACHE_TTL_MS = 6 * 60 * 60 * 1000L
    }
}
