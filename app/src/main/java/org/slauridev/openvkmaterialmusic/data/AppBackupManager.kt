package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Versioned .ovmb archive containing app preferences and playback statistics.
 * Authentication sessions and downloaded media are intentionally excluded.
 */
object AppBackupManager {
    private const val ARCHIVE_FORMAT = "openvk-material-music-backup"
    private const val ARCHIVE_VERSION = 1
    private const val MANIFEST_ENTRY = "manifest.json"
    private const val SETTINGS_ENTRY = "settings.json"
    private const val STATS_ENTRY = "playback_stats.json"
    private const val MAX_ENTRY_BYTES = 100 * 1024 * 1024

    suspend fun export(context: Context, uri: Uri) = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val appearance = AppearanceSettingsManager.observe(appContext).first()
        val player = PlayerSettingsManager.load(appContext)
        val audioEffects = AudioEffectsSettingsManager.load(appContext)
        OfflineModeManager.initialize(appContext)
        val offlineMode = OfflineModeManager.isEnabled()
        val stats = PlaybackStatsStorage(appContext).use { it.exportAllEvents() }

        val manifest = JSONObject().apply {
            put("format", ARCHIVE_FORMAT)
            put("version", ARCHIVE_VERSION)
            put("createdAt", System.currentTimeMillis())
            put("contents", JSONArray().put("settings").put("playback_statistics"))
        }
        val settings = JSONObject().apply {
            put("appearance", appearance.toJson())
            put("player", player.toJson())
            put("audioEffects", audioEffects.toJson())
            put("offlineMode", offlineMode)
        }

        val output = appContext.contentResolver.openOutputStream(uri)
            ?: throw IllegalStateException("Cannot open destination")
        ZipOutputStream(output.buffered()).use { zip ->
            zip.putNextEntry(ZipEntry(MANIFEST_ENTRY))
            zip.write(manifest.toString().toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry(SETTINGS_ENTRY))
            zip.write(settings.toString().toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry(STATS_ENTRY))
            zip.write(stats.toString().toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
    }

    suspend fun restore(context: Context, uri: Uri): Int = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val input = appContext.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("Cannot open backup")

        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(input.buffered()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                if (!entry.isDirectory && entry.name in setOf(
                        MANIFEST_ENTRY,
                        SETTINGS_ENTRY,
                        STATS_ENTRY
                    )
                ) {
                    val bytes = zip.readBounded(MAX_ENTRY_BYTES)
                    entries[entry.name] = bytes
                }
                zip.closeEntry()
            }
        }

        val manifest = entries[MANIFEST_ENTRY]?.toString(Charsets.UTF_8)
            ?.let(::JSONObject)
            ?: throw IllegalArgumentException("Backup manifest is missing")
        require(manifest.optString("format") == ARCHIVE_FORMAT) {
            "This is not an OpenVK Material Music backup"
        }
        require(manifest.optInt("version") == ARCHIVE_VERSION) {
            "Unsupported backup version"
        }

        val settings = entries[SETTINGS_ENTRY]?.toString(Charsets.UTF_8)
            ?.let(::JSONObject)
            ?: throw IllegalArgumentException("Backup settings are missing")
        val stats = entries[STATS_ENTRY]?.toString(Charsets.UTF_8)
            ?.let(::JSONArray)
            ?: throw IllegalArgumentException("Playback statistics are missing")

        val appearance = settings.optJSONObject("appearance")
            ?.toAppearanceSettings()
            ?: throw IllegalArgumentException("Invalid appearance settings")
        val player = settings.optJSONObject("player")
            ?.toPlayerSettings()
            ?: throw IllegalArgumentException("Invalid player settings")
        val audioEffects = settings.optJSONObject("audioEffects")
            ?.toAudioEffectsSettings() ?: AudioEffectsSettings()
        val offlineMode = settings.optBoolean("offlineMode", false)

        // Merge first: duplicate event IDs are ignored, existing records are never replaced.
        val importedEvents = PlaybackStatsStorage(appContext).use {
            it.mergeAllEvents(stats)
        }
        AppearanceSettingsManager.update(appContext, appearance)
        PlayerSettingsManager.save(appContext, player)
        AudioEffectsSettingsManager.save(appContext, audioEffects)
        org.slauridev.openvkmaterialmusic.player.AudioEffectsRuntime.apply(audioEffects)
        OfflineModeManager.setEnabled(appContext, offlineMode)
        importedEvents
    }

    private fun AppearanceSettings.toJson() = JSONObject().apply {
        put("themeMode", themeMode)
        put("amoledBlack", amoledBlack)
        put("materialYou", materialYou)
        put("accentHex", accentHex)
        put("snowfallEnabled", snowfallEnabled)
        put("snowfallCount", snowfallCount)
        put("snowfallSize", snowfallSize.toDouble())
        put("snowfallIntensity", snowfallIntensity.toDouble())
    }

    private fun JSONObject.toAppearanceSettings(): AppearanceSettings {
        val defaults = AppearanceSettings()
        return AppearanceSettings(
            themeMode = optString("themeMode", defaults.themeMode),
            amoledBlack = optBoolean("amoledBlack", defaults.amoledBlack),
            materialYou = optBoolean("materialYou", defaults.materialYou),
            accentHex = optString("accentHex", defaults.accentHex),
            snowfallEnabled = optBoolean("snowfallEnabled", defaults.snowfallEnabled),
            snowfallCount = optInt("snowfallCount", defaults.snowfallCount).coerceIn(0, 200),
            snowfallSize = optDouble("snowfallSize", defaults.snowfallSize.toDouble())
                .toFloat().coerceIn(0.1f, 20f),
            snowfallIntensity = optDouble("snowfallIntensity", defaults.snowfallIntensity.toDouble())
                .toFloat().coerceIn(0f, 5f)
        )
    }

    private fun AudioEffectsSettings.toJson() = JSONObject().apply {
        put("bassLevel", bassLevel)
        put("equalizerEnabled", equalizerEnabled)
        put("equalizerPreset", equalizerPreset)
        put("equalizerBandsDb", JSONArray().apply {
            equalizerBandsDb.forEach { put(it.toDouble()) }
        })
        put("preampDb", preampDb.toDouble())
        put("playbackSpeed", playbackSpeed.toDouble())
    }

    private fun JSONObject.toAudioEffectsSettings(): AudioEffectsSettings {
        val defaults = AudioEffectsSettings()
        val bandsJson = optJSONArray("equalizerBandsDb")
        val bands = if (bandsJson != null) {
            List(bandsJson.length()) { index -> bandsJson.optDouble(index, 0.0).toFloat() }
        } else {
            defaults.equalizerBandsDb
        }
        return AudioEffectsSettings(
            bassLevel = optInt("bassLevel", defaults.bassLevel),
            equalizerEnabled = optBoolean("equalizerEnabled", defaults.equalizerEnabled),
            equalizerPreset = optString("equalizerPreset", defaults.equalizerPreset),
            equalizerBandsDb = bands,
            preampDb = optDouble("preampDb", defaults.preampDb.toDouble()).toFloat(),
            playbackSpeed = optDouble("playbackSpeed", defaults.playbackSpeed.toDouble()).toFloat()
        ).normalized()
    }

    private fun PlayerSettings.toJson() = JSONObject().apply {
        put("swipeCoverToChangeTrack", swipeCoverToChangeTrack)
        put("titleAlignment", titleAlignment)
        put("titleSize", titleSize)
        put("fullscreenWaveEnabled", fullscreenWaveEnabled)
        put("progressColor", progressColor)
        put("controlsSize", controlsSize)
        put("shuffleRepeatVisible", shuffleRepeatVisible)
        put("miniProgress", miniProgress)
    }

    private fun JSONObject.toPlayerSettings(): PlayerSettings {
        val defaults = PlayerSettings()
        return PlayerSettings(
            swipeCoverToChangeTrack = optBoolean(
                "swipeCoverToChangeTrack", defaults.swipeCoverToChangeTrack
            ),
            titleAlignment = optString("titleAlignment", defaults.titleAlignment),
            titleSize = optString("titleSize", defaults.titleSize),
            fullscreenWaveEnabled = optBoolean(
                "fullscreenWaveEnabled", defaults.fullscreenWaveEnabled
            ),
            progressColor = optString("progressColor", defaults.progressColor),
            controlsSize = optString("controlsSize", defaults.controlsSize),
            shuffleRepeatVisible = optBoolean(
                "shuffleRepeatVisible", defaults.shuffleRepeatVisible
            ),
            miniProgress = optString("miniProgress", defaults.miniProgress)
        )
    }

    private fun ZipInputStream.readBounded(maxBytes: Int): ByteArray {
        val output = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var total = 0
        while (true) {
            val count = read(buffer)
            if (count < 0) break
            total += count
            require(total <= maxBytes) { "Backup entry is too large" }
            output.write(buffer, 0, count)
        }
        return output.toByteArray()
    }
}
