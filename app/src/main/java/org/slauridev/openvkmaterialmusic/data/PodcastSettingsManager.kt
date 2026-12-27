package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.podcastSettingsStore by preferencesDataStore(
    name = "podcast_settings"
)

object PodcastSettingsManager {

    private val enabledKey = booleanPreferencesKey("enabled")
    private val sourcesKey = stringPreferencesKey("sources")

    suspend fun load(context: Context): PodcastSettings {
        val preferences = context.podcastSettingsStore.data.first()

        val sources = runCatching {
            val array = JSONArray(preferences[sourcesKey].orEmpty())

            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue

                    val type = runCatching {
                        PodcastSourceType.valueOf(item.getString("type"))
                    }.getOrNull() ?: continue

                    add(
                        PodcastSource(
                            type = type,
                            instanceUrl = item.optString("instanceUrl"),
                            ownerId = item.optLong("ownerId"),
                            albumId = if (item.isNull("albumId")) {
                                null
                            } else {
                                item.optLong("albumId")
                            },
                            displayName = item.optString("displayName"),
                            enabled = item.optBoolean("enabled", true)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())

        return PodcastSettings(
            enabled = preferences[enabledKey] ?: true,
            sources = sources
        )
    }

    suspend fun save(
        context: Context,
        settings: PodcastSettings
    ) {
        val array = JSONArray()

        settings.sources.forEach { source ->
            array.put(
                JSONObject().apply {
                    put("type", source.type.name)
                    put("instanceUrl", source.instanceUrl)
                    put("ownerId", source.ownerId)
                    put("albumId", source.albumId ?: JSONObject.NULL)
                    put("displayName", source.displayName)
                    put("enabled", source.enabled)
                }
            )
        }

        context.podcastSettingsStore.edit { preferences ->
            preferences[enabledKey] = settings.enabled
            preferences[sourcesKey] = array.toString()
        }
    }

    suspend fun reset(context: Context) {
        save(context, PodcastSettings())
    }
}
