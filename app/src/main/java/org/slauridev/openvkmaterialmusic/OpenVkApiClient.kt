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
}