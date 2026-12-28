package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.slauridev.openvkmaterialmusic.BuildConfig
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

object UpdateManager {

    private const val REPOSITORY =
        "slauriDev/OpenVK-Material-Music"

    private const val RELEASES_API =
        "https://api.github.com/repos/$REPOSITORY/releases/latest"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private fun request(url: String): Request {
        return Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "OpenVK-Material-Music")
            .build()
    }

    private fun getJson(url: String): JSONObject {
        client.newCall(request(url)).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("HTTP ${response.code}")
            }

            val body = response.body
                ?: throw Exception("Empty response")

            return JSONObject(body.string())
        }
    }

    suspend fun checkForUpdate(
        context: Context
    ): UpdateInfo? = withContext(Dispatchers.IO) {

        try {
            val release = getJson(RELEASES_API)

            if (release.optBoolean("draft", false) ||
                release.optBoolean("prerelease", false)
            ) {
                return@withContext null
            }

            val tagName = release.optString("tag_name")
            if (tagName.isBlank()) return@withContext null

            val releaseBody = release.optString("body")

            val versionCodeMatch = Regex(
                """<!--\s*versionCode:\s*(\d+)\s*-->"""
            ).find(releaseBody)

            val remoteVersionCode =
                versionCodeMatch?.groupValues?.getOrNull(1)?.toIntOrNull()
                    ?: return@withContext null

            if (remoteVersionCode <= BuildConfig.VERSION_CODE) {
                return@withContext null
            }

            if (!UpdatePreferencesManager.shouldShowUpdate(
                    context,
                    remoteVersionCode
                )
            ) {
                return@withContext null
            }

            val versionName = tagName.removePrefix("v")

            val changelog = releaseBody
                .replace(
                    Regex("""<!--\s*versionCode:\s*\d+\s*-->"""),
                    ""
                )
                .trim()

            val assets = release.optJSONArray("assets")
                ?: return@withContext null

            var apkUrl: String? = null

            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val name = asset.optString("name")

                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = asset.optString("browser_download_url")
                    break
                }
            }

            if (apkUrl.isNullOrBlank()) {
                return@withContext null
            }

            val encodedTag = URLEncoder.encode(tagName, "UTF-8")

            val commit = getJson(
                "https://api.github.com/repos/$REPOSITORY/commits/$encodedTag"
            )

            val fullSha = commit.optString("sha")

            if (fullSha.length < 7) {
                return@withContext null
            }

            UpdateInfo(
                versionName = versionName,
                versionCode = remoteVersionCode,
                commitSha = fullSha.take(7),
                changelog = changelog,
                apkUrl = apkUrl,
                releaseUrl = release.optString("html_url")
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun downloadAndInstall(
        context: Context,
        update: UpdateInfo
    ) = withContext(Dispatchers.IO) {

        val directory = File(context.cacheDir, "updates")

        if (!directory.exists() && !directory.mkdirs()) {
            throw Exception("Не удалось создать папку загрузки")
        }

        val safeVersion = update.versionName.replace(
            Regex("[^A-Za-z0-9._-]"),
            "_"
        )

        val apkFile = File(
            directory,
            "OpenVK-Material-Music-$safeVersion.apk"
        )

        val temporaryFile = File(
            directory,
            "OpenVK-Material-Music-$safeVersion.apk.part"
        )

        client.newCall(request(update.apkUrl)).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("Ошибка загрузки: HTTP ${response.code}")
            }

            val body = response.body
                ?: throw Exception("Пустой файл")

            body.byteStream().use { input ->
                temporaryFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            if (temporaryFile.length() <= 0L) {
                temporaryFile.delete()
                throw Exception("Загруженный APK пуст")
            }

            if (apkFile.exists()) {
                apkFile.delete()
            }

            if (!temporaryFile.renameTo(apkFile)) {
                temporaryFile.copyTo(apkFile, overwrite = true)
                temporaryFile.delete()
            }
        }

        withContext(Dispatchers.Main) {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )

            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(
                    uri,
                    "application/vnd.android.package-archive"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(installIntent)
        }
    }
}
