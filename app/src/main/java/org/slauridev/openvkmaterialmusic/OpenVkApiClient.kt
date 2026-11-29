
package org.slauridev.openvkmaterialmusic

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class OpenVkUser(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val avatarUrl: String?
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
