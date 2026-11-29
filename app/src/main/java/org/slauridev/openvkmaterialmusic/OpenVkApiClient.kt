package org.slauridev.openvkmaterialmusic

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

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
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun testConnection(): JSONObject = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("$baseUrl/")
            .get()
            .build()
    
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
    
            JSONObject().apply {
                put("http_code", response.code)
                put("successful", response.isSuccessful)
                put("server", baseUrl)
                put("body_preview", body.take(300))
            }
        }
    }

    suspend fun authorize(
        login: String,
        password: String,
        code: String? = null
    ): JSONObject = withContext(Dispatchers.IO) {
        val requestBody = okhttp3.FormBody.Builder()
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
            } catch (e: Exception) {
                throw IllegalStateException(
                    "Некорректный ответ сервера (HTTP ${response.code})"
                )
            }

            if (!response.isSuccessful || !json.has("access_token")) {
                val error = json.optString(
                    "error_description",
                    json.optString(
                        "error_msg",
                        json.optString("error", "Ошибка авторизации")
                    )
                )

                throw IllegalStateException(error)
            }

            json
        }
    }
}