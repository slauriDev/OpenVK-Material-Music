package org.slauridev.openvkmaterialmusic.player

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import org.json.JSONArray
import org.json.JSONObject

object PlaybackStateStore {

    private const val PREFS_NAME = "playback_state"
    private const val STATE_KEY = "saved_state"
    private const val DISMISSED_KEY = "player_dismissed"

    fun isDismissed(context: Context): Boolean {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(DISMISSED_KEY, false)
    }

    /**
     * Сбрасывает закрытие при появлении новой очереди.
     */
    fun markActive(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(DISMISSED_KEY, false)
            .apply()
    }

    fun createSnapshot(player: Player): String? {
        if (player.mediaItemCount == 0) return null

        return runCatching {
            val tracks = JSONArray()

            for (index in 0 until player.mediaItemCount) {
                val item = player.getMediaItemAt(index)
                val uri = item.localConfiguration?.uri ?: continue
                val metadata = item.mediaMetadata

                val track = JSONObject().apply {
                    put("mediaId", item.mediaId)
                    put("uri", uri.toString())
                    put("title", metadata.title?.toString())
                    put("artist", metadata.artist?.toString())
                    put("albumTitle", metadata.albumTitle?.toString())
                    put("artworkUri", metadata.artworkUri?.toString())

                    val extras = JSONObject()
                    metadata.extras?.keySet()?.forEach { key ->
                        when (val value = metadata.extras?.get(key)) {
                            is String,
                            is Long,
                            is Int,
                            is Boolean,
                            is Double,
                            is Float -> extras.put(key, value)
                        }
                    }
                    put("extras", extras)
                }

                tracks.put(track)
            }

            if (tracks.length() == 0) return null

            JSONObject().apply {
                put("version", 1)
                put("tracks", tracks)
                put("currentIndex", player.currentMediaItemIndex)
                put("position", player.currentPosition.coerceAtLeast(0L))
                put("shuffle", player.shuffleModeEnabled)
                put("repeat", player.repeatMode)
            }.toString()
        }.getOrNull()
    }

    fun save(context: Context, snapshot: String) {
        val appContext = context.applicationContext
        val preferences = appContext.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        if (preferences.getBoolean(DISMISSED_KEY, false)) return

        preferences.edit()
            .putString(STATE_KEY, snapshot)
            .apply()
    }

    fun restore(context: Context, player: Player): Boolean {
        val preferences = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        if (preferences.getBoolean(DISMISSED_KEY, false)) return false

        val snapshot = preferences.getString(STATE_KEY, null)
            ?: return false

        return runCatching {
            val root = JSONObject(snapshot)
            val tracks = root.getJSONArray("tracks")
            val items = mutableListOf<MediaItem>()

            for (index in 0 until tracks.length()) {
                val track = tracks.getJSONObject(index)
                val uri = Uri.parse(track.getString("uri"))

                val extrasJson = track.optJSONObject("extras")
                val extras = Bundle()

                extrasJson?.keys()?.forEach { key ->
                    when (val value = extrasJson.opt(key)) {
                        is String -> extras.putString(key, value)
                        is Long -> extras.putLong(key, value)
                        is Int -> extras.putInt(key, value)
                        is Boolean -> extras.putBoolean(key, value)
                        is Double -> extras.putDouble(key, value)
                        is Float -> extras.putFloat(key, value)
                    }
                }

                val metadata = MediaMetadata.Builder()
                    .setTitle(track.optString("title").takeIf { it.isNotBlank() })
                    .setArtist(track.optString("artist").takeIf { it.isNotBlank() })
                    .setAlbumTitle(
                        track.optString("albumTitle").takeIf { it.isNotBlank() }
                    )
                    .setArtworkUri(
                        track.optString("artworkUri")
                            .takeIf { it.isNotBlank() }
                            ?.let(Uri::parse)
                    )
                    .setExtras(extras.takeIf { it.size() > 0 })
                    .build()

                items += MediaItem.Builder()
                    .setMediaId(track.getString("mediaId"))
                    .setUri(uri)
                    .setMediaMetadata(metadata)
                    .build()
            }

            if (items.isEmpty()) return false

            val index = root.optInt("currentIndex", 0)
                .coerceIn(items.indices)

            val position = root.optLong("position", 0L)
                .coerceAtLeast(0L)

            player.setMediaItems(items, index, position)
            player.shuffleModeEnabled = root.optBoolean("shuffle", false)
            player.repeatMode = root.optInt("repeat", Player.REPEAT_MODE_OFF)

            player.prepare()
            player.pause()

            true
        }.getOrElse {
            it.printStackTrace()
            false
        }
    }

    /**
     * Полностью закрывает плеер и запрещает восстановление очереди.
     */
    fun clear(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(DISMISSED_KEY, true)
            .remove(STATE_KEY)
            .commit()
    }
}
