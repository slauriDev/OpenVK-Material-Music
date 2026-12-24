package org.slauridev.openvkmaterialmusic

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.json.JSONArray
import java.util.concurrent.TimeUnit

data class OpenVkUser(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val avatarUrl: String?
)

data class OpenVkAudio(
    val id: Long,
    val ownerId: Long,
    val artist: String,
    val title: String,
    val duration: Int,
    val date: Long? = null,
    val url: String?,
    val albumTitle: String?,
    val albumId: Long?,
    val coverUrl: String?,
    val isExplicit: Boolean = false,
)

data class OpenVkAlbum(
    val id: Long,
    val ownerId: Long,
    val title: String,
    val artist: String,
    val coverUrl: String?,
    val description: String? = null
)

data class OpenVkArtist(
    val name: String,
    val coverUrl: String?
)

class OpenVkApiClient(
    instanceUrl: String
) {
    private val baseUrl = instanceUrl
        .trim()
        .trimEnd('/')
        .let {
            if (it.startsWith("http://") || it.startsWith("https://")) {
                it
            } else {
                "https://$it"
            }
        }

    private val client = OkHttpClient.Builder()
        .addInterceptor(org.slauridev.openvkmaterialmusic.data.OfflineNetworkInterceptor())
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun authorize(
        login: String,
        password: String,
        code: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val requestBody = FormBody.Builder()
                .add("grant_type", "password")
                .add("username", login)
                .add("password", password)
                .add("code", code.orEmpty())
                .add("client_name", "OpenVK Material Music")
                .build()

            val request = Request.Builder()
                .url("$baseUrl/token")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()

                val json = try {
                    JSONObject(body)
                } catch (_: Exception) {
                    return@withContext Result.failure(
                        ApiException(
                            message = "Сервер вернул некорректный ответ (HTTP ${response.code})"
                        )
                    )
                }

                if (!response.isSuccessful || !json.has("access_token")) {
                    val errorMessage = parseError(json, body)

                    return@withContext Result.failure(
                        ApiException(
                            message = errorMessage,
                            errorCode = json.optInt("error_code")
                                .takeIf { it != 0 },
                            requiresTwoFactor = isTwoFactorRequired(
                                errorMessage,
                                body
                            )
                        )
                    )
                }

                val accessToken = json.optString("access_token")

                if (accessToken.isBlank()) {
                    return@withContext Result.failure(
                        ApiException("Сервер вернул пустой токен")
                    )
                }

                Result.success(accessToken)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(
                ApiException(
                    message = "Ошибка подключения: ${e.message ?: "неизвестная ошибка"}",
                    cause = e
                )
            )
        }
    }

    suspend fun getCurrentUser(
        accessToken: String
    ): Result<OpenVkUser> = withContext(Dispatchers.IO) {
        try {
            val url = baseUrl.toHttpUrl()
                .newBuilder()
                .addPathSegment("method")
                .addPathSegment("users.get")
                .addQueryParameter(
                    "fields",
                    "photo_100,photo_200,photo_max,photo_max_orig"
                )
                .addQueryParameter("access_token", accessToken)
                .build()

            val request = Request.Builder()
                .url(url)
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()

                val json = try {
                    JSONObject(body)
                } catch (_: Exception) {
                    return@withContext Result.failure(
                        ApiException("Некорректный ответ сервера")
                    )
                }

                if (!response.isSuccessful || json.has("error")) {
                    return@withContext Result.failure(
                        ApiException(parseError(json, body))
                    )
                }

                val user = json.optJSONArray("response")
                    ?.optJSONObject(0)

                if (user == null) {
                    return@withContext Result.failure(
                        ApiException("Сервер не вернул данные профиля")
                    )
                }

                val avatarUrl = listOf(
                    "photo_max_orig",
                    "photo_max",
                    "photo_200",
                    "photo_100"
                ).firstNotNullOfOrNull { field ->
                    user.optString(field)
                        .takeIf { it.isNotBlank() && it != "null" }
                }

                Result.success(
                    OpenVkUser(
                        id = user.optLong("id"),
                        firstName = user.optString("first_name"),
                        lastName = user.optString("last_name"),
                        avatarUrl = avatarUrl
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(
                ApiException(
                    message = "Ошибка получения профиля: ${e.message ?: "неизвестная ошибка"}",
                    cause = e
                )
            )
        }
    }

    suspend fun getGroupAvatar(
        accessToken: String,
        groupId: Long
    ): Result<String?> = withContext(Dispatchers.IO) {
        try {
            val url = baseUrl.toHttpUrl().newBuilder()
                .addPathSegment("method")
                .addPathSegment("groups.getById")
                .addQueryParameter("group_id", groupId.toString())
                .addQueryParameter("fields", "photo_200,photo_400_orig,photo_max,photo_max_orig")
                .addQueryParameter("access_token", accessToken)
                .build()
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val json = runCatching { JSONObject(body) }.getOrNull()
                    ?: return@withContext Result.failure(ApiException("Некорректный ответ данных сообщества"))
                if (!response.isSuccessful || json.has("error")) {
                    return@withContext Result.failure(ApiException(parseError(json, body)))
                }
                val group = json.optJSONArray("response")?.optJSONObject(0)
                    ?: json.optJSONObject("response")
                    ?: return@withContext Result.success(null)
                val avatar = listOf("photo_max_orig", "photo_400_orig", "photo_max", "photo_200")
                    .firstNotNullOfOrNull { key -> group.optString(key).takeIf { it.isNotBlank() && it != "null" } }
                    ?.let(::normalizeCoverUrl)
                Result.success(avatar)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(ApiException("Ошибка загрузки аватара сообщества: ${e.message}", cause = e))
        }
    }

    suspend fun getRecentAudio(
        accessToken: String,
        count: Int = 20,
        offset: Int = 0,
        ownerId: Long? = null,
        albumId: Long? = null
    ): Result<List<OpenVkAudio>> = withContext(Dispatchers.IO) {
        try {
            val url = baseUrl.toHttpUrl()
                .newBuilder()
                .addPathSegment("method")
                .addPathSegment("audio.get")
                .addQueryParameter("count", count.toString())
                .addQueryParameter("access_token", accessToken)
                .addQueryParameter("offset", offset.toString())
                .apply {
                    ownerId?.let {
                        addQueryParameter("owner_id", it.toString())
                    }
                    albumId?.let {
                        addQueryParameter("album_id", it.toString())
                    }
                }
                .build()
    
            val request = Request.Builder()
                .url(url)
                .get()
                .build()
    
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
    
                val json = try {
                    JSONObject(body)
                } catch (_: Exception) {
                    return@withContext Result.failure(
                        ApiException("Некорректный ответ аудио API")
                    )
                }
    
                if (!response.isSuccessful || json.has("error")) {
                    return@withContext Result.failure(
                        ApiException(parseError(json, body))
                    )
                }
    
                val responseObject = json.optJSONObject("response")
    
                val items = responseObject?.optJSONArray("items")
                    ?: responseObject?.optJSONArray("audios")
                    ?: json.optJSONArray("response")
    
                Result.success(parseAudioItems(items))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(
                ApiException(
                    message = "Ошибка загрузки аудио: ${e.message}",
                    cause = e
                )
            )
        }
    }
    
    suspend fun searchAudio(
        accessToken: String,
        query: String,
        count: Int = 50,
        offset: Int = 0,
        performerOnly: Boolean = false
    ): Result<List<OpenVkAudio>> = withContext(Dispatchers.IO) {
        try {
            val url = baseUrl.toHttpUrl()
                .newBuilder()
                .addPathSegment("method")
                .addPathSegment("audio.search")
                .addQueryParameter("q", query)
                .addQueryParameter("count", count.toString())
                .addQueryParameter("offset", offset.toString())
                .addQueryParameter("performer_only", if (performerOnly) "1" else "0")
                .addQueryParameter("access_token", accessToken)
                .build()

            val request = Request.Builder().url(url).get().build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val json = runCatching { JSONObject(body) }.getOrNull()
                    ?: return@withContext Result.failure(
                        ApiException("Некорректный ответ поиска аудио")
                    )

                if (!response.isSuccessful || json.has("error")) {
                    return@withContext Result.failure(ApiException(parseError(json, body)))
                }

                val responseObject = json.optJSONObject("response")
                val items = responseObject?.optJSONArray("items")
                    ?: responseObject?.optJSONArray("audios")
                    ?: json.optJSONArray("response")

                Result.success(parseAudioItems(items))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(
                ApiException(
                    message = "Ошибка поиска музыки: ${e.message}",
                    cause = e
                )
            )
        }
    }

    suspend fun addAudio(
        accessToken: String,
        ownerId: Long,
        audioId: Long
    ): Result<Unit> = performAudioAction("audio.add", accessToken, ownerId, audioId)

    suspend fun deleteAudio(
        accessToken: String,
        ownerId: Long,
        audioId: Long
    ): Result<Unit> = performAudioAction("audio.delete", accessToken, ownerId, audioId)

    private suspend fun performAudioAction(
        method: String,
        accessToken: String,
        ownerId: Long,
        audioId: Long
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val url = baseUrl.toHttpUrl().newBuilder()
                .addPathSegment("method")
                .addPathSegment(method)
                .addQueryParameter("owner_id", ownerId.toString())
                .addQueryParameter("audio_id", audioId.toString())
                .addQueryParameter("access_token", accessToken)
                .build()
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val json = runCatching { JSONObject(body) }.getOrNull()
                    ?: return@withContext Result.failure(ApiException("Некорректный ответ аудио API"))
                if (!response.isSuccessful || json.has("error")) {
                    return@withContext Result.failure(ApiException(parseError(json, body)))
                }
                Result.success(Unit)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(ApiException("Ошибка изменения медиатеки: ${e.message ?: "неизвестная ошибка"}", cause = e))
        }
    }

    suspend fun getAlbums(
        accessToken: String,
        count: Int = 10,
        offset: Int = 0
    ): Result<List<OpenVkAlbum>> = withContext(Dispatchers.IO) {
        try {
            val url = baseUrl.toHttpUrl()
                .newBuilder()
                .addPathSegment("method")
                .addPathSegment("audio.getAlbums")
                .addQueryParameter("count", count.toString())
                .addQueryParameter("offset", offset.toString())
                .addQueryParameter("access_token", accessToken)
                .build()
    
            val request = Request.Builder()
                .url(url)
                .get()
                .build()
    
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
    
                val json = try {
                    JSONObject(body)
                } catch (_: Exception) {
                    return@withContext Result.failure(
                        ApiException("Некорректный ответ API альбомов")
                    )
                }
    
                if (!response.isSuccessful || json.has("error")) {
                    return@withContext Result.failure(
                        ApiException(parseError(json, body))
                    )
                }
    
                val responseObject = json.optJSONObject("response")
    
                val items = responseObject?.optJSONArray("items")
                    ?: responseObject?.optJSONArray("albums")
                    ?: json.optJSONArray("response")
    
                val albums = mutableListOf<OpenVkAlbum>()
    
                if (items != null) {
                    for (i in 0 until items.length()) {
                        val item = items.optJSONObject(i) ?: continue
    
                        val cover = findCoverUrl(item)
    
                        albums.add(
                            OpenVkAlbum(
                                id = item.optLong("id"),
                                ownerId = item.optLong("owner_id"),
                                title = item.optString("title"),
                                artist = item.optString("artist"),
                                coverUrl = cover,
                                description = item.optString("description")
                                    .takeIf { it.isNotBlank() && it != "null" }
                            )
                        )
                    }
                }
    
                Result.success(albums)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(
                ApiException(
                    message = "Ошибка загрузки альбомов: ${e.message}",
                    cause = e
                )
            )
        }
    }

    suspend fun createAudioAlbum(
        accessToken: String,
        title: String,
        description: String? = null
    ): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val url = baseUrl.toHttpUrl().newBuilder()
                .addPathSegment("method")
                .addPathSegment("audio.addAlbum")
                .addQueryParameter("title", title)
                .apply {
                    description?.let { addQueryParameter("description", it) }
                }
                .addQueryParameter("access_token", accessToken)
                .build()

            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val json = runCatching { JSONObject(body) }.getOrNull()
                    ?: return@withContext Result.failure(
                        ApiException("Некорректный ответ при создании плейлиста")
                    )

                if (!response.isSuccessful || json.has("error")) {
                    return@withContext Result.failure(
                        ApiException(parseError(json, body))
                    )
                }

                val responseValue = json.opt("response")
                val albumId = when (responseValue) {
                    is org.json.JSONObject -> responseValue.optLong("album_id")
                        .takeIf { it > 0L }
                    is Number -> responseValue.toLong().takeIf { it > 0L }
                    is String -> responseValue.toLongOrNull()?.takeIf { it > 0L }
                    else -> null
                } ?: return@withContext Result.failure(
                    ApiException("Сервер не вернул идентификатор плейлиста")
                )

                Result.success(albumId)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(
                ApiException(
                    "Ошибка создания плейлиста: ${e.message ?: "неизвестная ошибка"}",
                    cause = e
                )
            )
        }
    }

    suspend fun editAudioAlbum(
        accessToken: String,
        albumId: Long,
        title: String,
        description: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val url = baseUrl.toHttpUrl().newBuilder()
                .addPathSegment("method")
                .addPathSegment("audio.editAlbum")
                .addQueryParameter("album_id", albumId.toString())
                .addQueryParameter("title", title)
                .addQueryParameter("description", description)
                .addQueryParameter("access_token", accessToken)
                .build()

            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val json = runCatching { JSONObject(body) }.getOrNull()
                    ?: return@withContext Result.failure(
                        ApiException("Некорректный ответ при редактировании плейлиста")
                    )
                if (!response.isSuccessful || json.has("error")) {
                    return@withContext Result.failure(ApiException(parseError(json, body)))
                }
                Result.success(Unit)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(ApiException(
                "Ошибка редактирования плейлиста: ${e.message ?: "неизвестная ошибка"}",
                cause = e
            ))
        }
    }

    suspend fun deleteAudioAlbum(
        accessToken: String,
        albumId: Long
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val url = baseUrl.toHttpUrl().newBuilder()
                .addPathSegment("method")
                .addPathSegment("audio.deleteAlbum")
                .addQueryParameter("album_id", albumId.toString())
                .addQueryParameter("access_token", accessToken)
                .build()

            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val json = runCatching { JSONObject(body) }.getOrNull()
                    ?: return@withContext Result.failure(
                        ApiException("Некорректный ответ при удалении плейлиста")
                    )
                if (!response.isSuccessful || json.has("error")) {
                    return@withContext Result.failure(ApiException(parseError(json, body)))
                }
                Result.success(Unit)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(ApiException(
                "Ошибка удаления плейлиста: ${e.message ?: "неизвестная ошибка"}",
                cause = e
            ))
        }
    }

    suspend fun moveAudioToAlbum(
        accessToken: String,
        albumId: Long,
        audioIds: List<OpenVkAudio>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (audioIds.isEmpty()) {
                return@withContext Result.failure(
                    ApiException("Не выбраны аудиозаписи")
                )
            }

            val url = baseUrl.toHttpUrl().newBuilder()
                .addPathSegment("method")
                .addPathSegment("audio.moveToAlbum")
                .addQueryParameter("album_id", albumId.toString())
                .addQueryParameter(
                    "audio_ids",
                    audioIds.distinctBy { it.ownerId to it.id }
                        .joinToString(",") { "${it.ownerId}_${it.id}" }
                )
                .addQueryParameter("access_token", accessToken)
                .build()

            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val json = runCatching { JSONObject(body) }.getOrNull()
                    ?: return@withContext Result.failure(
                        ApiException("Некорректный ответ при добавлении музыки")
                    )

                if (!response.isSuccessful || json.has("error")) {
                    return@withContext Result.failure(
                        ApiException(parseError(json, body))
                    )
                }

                Result.success(Unit)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(
                ApiException(
                    "Ошибка добавления музыки в плейлист: ${e.message ?: "неизвестная ошибка"}",
                    cause = e
                )
            )
        }
    }

    private fun parseAudioItems(items: JSONArray?): List<OpenVkAudio> {
        val tracks = mutableListOf<OpenVkAudio>()

        if (items != null) {
            for (i in 0 until items.length()) {
                val item = items.optJSONObject(i) ?: continue
                val album = item.optJSONObject("album")
                val cover = findCoverUrl(album) ?: findCoverUrl(item)

                tracks.add(
                    OpenVkAudio(
                        id = item.optLong("id"),
                        ownerId = item.optLong("owner_id"),
                        artist = item.optString("artist"),
                        title = item.optString("title"),
                        duration = item.optInt("duration"),
                        date = item.optLong("date").takeIf { it > 0L },
                        url = item.optString("url")
                            .takeIf { it.isNotBlank() && it != "null" },
                        albumTitle = album?.optString("title")
                            ?.takeIf { it.isNotBlank() }
                            ?: item.optString("album_title")
                                .takeIf { it.isNotBlank() && it != "null" },
                        albumId = album?.optLong("id")
                            ?.takeIf { it != 0L }
                            ?: item.optLong("album_id").takeIf { it != 0L },
                        coverUrl = cover,
                        isExplicit = item.optBoolean("explicit", false)
                    )
                )
            }
        }

        return tracks
    }

    private fun normalizeCoverUrl(candidate: String): String? {
        if (candidate.isBlank() || candidate == "null") return null
        if (candidate.startsWith("https://") || candidate.startsWith("http://")) {
            return candidate
        }
        if (candidate.startsWith("//")) return "https:$candidate"
        return runCatching {
            baseUrl.toHttpUrl().resolve(candidate)?.toString()
        }.getOrNull()
    }

    private fun findCoverUrl(
        source: JSONObject?,
        depth: Int = 0
    ): String? {
        if (source == null || depth > 4) return null

        val preferredKeys = listOf(
            "photo_max_orig", "photo_1200", "photo_600", "photo_300",
            "cover_url", "cover", "thumb", "photo", "image", "artwork",
            "url", "src", "sizes"
        )

        for (key in preferredKeys) {
            val value = source.opt(key)
            when (value) {
                is String -> {
                    val candidate = value.trim()
                    normalizeCoverUrl(candidate)?.let { return it }
                }
                is JSONObject -> findCoverUrl(value, depth + 1)?.let { return it }
                is org.json.JSONArray -> {
                    for (i in value.length() - 1 downTo 0) {
                        findCoverUrl(value.optJSONObject(i), depth + 1)?.let { return it }
                        val candidate = value.optString(i).trim()
                        normalizeCoverUrl(candidate)?.let { return it }
                    }
                }
            }
        }

        val keys = source.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val value = source.opt(key)
            if (value is JSONObject) {
                findCoverUrl(value, depth + 1)?.let { return it }
            } else if (value is org.json.JSONArray) {
                for (i in value.length() - 1 downTo 0) {
                    findCoverUrl(value.optJSONObject(i), depth + 1)?.let { return it }
                }
            }
        }
        return null
    }

    private fun parseError(
        json: JSONObject,
        rawBody: String
    ): String {
        if (rawBody.isBlank()) {
            return "Сервер вернул пустой ответ"
        }

        return when {
            json.has("error_description") ->
                json.optString("error_description")

            json.has("error_msg") ->
                json.optString("error_msg")

            json.opt("error") is JSONObject -> {
                val error = json.optJSONObject("error")
                error?.optString("error_msg")
                    ?.takeIf { it.isNotBlank() }
                    ?: rawBody
            }

            json.has("error") ->
                json.optString("error")

            else -> rawBody
        }
    }

    private fun isTwoFactorRequired(
        errorMessage: String,
        rawBody: String
    ): Boolean {
        val text = "$errorMessage $rawBody"

        return listOf(
            "need_validation",
            "validation",
            "2fa",
            "two-factor",
            "two factor",
            "use app code",
            "verification code",
            "auth code"
        ).any { marker ->
            text.contains(marker, ignoreCase = true)
        }
    }
}

class ApiException(
    message: String,
    val errorCode: Int? = null,
    val requiresTwoFactor: Boolean = false,
    cause: Throwable? = null
) : Exception(message, cause)
