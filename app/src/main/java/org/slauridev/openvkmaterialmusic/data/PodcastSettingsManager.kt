package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

private val Context.podcastSettingsStore by preferencesDataStore(
    name = "podcast_settings"
)

object PodcastSettingsManager {

    private fun accountSuffix(
        instanceUrl: String,
        userId: Long
    ): String {
        require(userId > 0L) {
            "Для настроек подкастов нужен ID пользователя"
        }

        val identity = "${instanceHost(instanceUrl)}|$userId"

        return MessageDigest.getInstance("SHA-256")
            .digest(identity.toByteArray(Charsets.UTF_8))
            .joinToString("") {
                "%02x".format(it.toInt() and 0xff)
            }
    }

    private fun enabledKey(suffix: String) =
        booleanPreferencesKey("enabled_$suffix")

    private fun sourcesKey(suffix: String) =
        stringPreferencesKey("sources_$suffix")

    suspend fun load(
        context: Context,
        instanceUrl: String,
        userId: Long
    ): PodcastSettings {
        if (userId <= 0L) return PodcastSettings()
    
        val suffix = accountSuffix(instanceUrl, userId)
        val preferences = context.podcastSettingsStore.data.first()
        val storedSources = preferences[sourcesKey(suffix)]
    
        // Совместимость со старой секцией подкастов.
        // После первого сохранения пустого списка источник не восстановится.
        if (storedSources == null && instanceHost(instanceUrl) == "openvk.org") {
            return PodcastSettings(
                sources = listOf(
                    PodcastSource(
                        type = PodcastSourceType.COMMUNITY,
                        instanceUrl = normalizeInstanceUrl(instanceUrl),
                        ownerId = -10067L
                    )
                )
            )
        }
    
        val sources = runCatching {
            val array = JSONArray(storedSources.orEmpty())
    
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
    
                    val type = runCatching {
                        PodcastSourceType.valueOf(item.getString("type"))
                    }.getOrNull() ?: continue
    
                    val source = PodcastSource(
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
    
                    if (
                        source.ownerId != 0L &&
                        instanceHost(source.instanceUrl) == instanceHost(instanceUrl)
                    ) {
                        add(source)
                    }
                }
            }
        }.getOrDefault(emptyList())
    
        return PodcastSettings(
            enabled = preferences[enabledKey(suffix)] ?: true,
            sources = sources
        )
    }

    suspend fun save(
        context: Context,
        instanceUrl: String,
        userId: Long,
        settings: PodcastSettings
    ) {
        val suffix = accountSuffix(instanceUrl, userId)
        val expectedHost = instanceHost(instanceUrl)

        require(settings.sources.all {
            instanceHost(it.instanceUrl) == expectedHost
        }) {
            "Нельзя сохранить источники другого инстанса"
        }

        val array = JSONArray()

        settings.sources.forEach { source ->
            array.put(
                JSONObject().apply {
                    put("type", source.type.name)
                    put("instanceUrl", normalizeInstanceUrl(instanceUrl))
                    put("ownerId", source.ownerId)
                    put("albumId", source.albumId ?: JSONObject.NULL)
                    put("displayName", source.displayName)
                    put("enabled", source.enabled)
                }
            )
        }

        context.podcastSettingsStore.edit { preferences ->
            preferences[enabledKey(suffix)] = settings.enabled
            preferences[sourcesKey(suffix)] = array.toString()
        }
    }

    suspend fun reset(
        context: Context,
        instanceUrl: String,
        userId: Long
    ) {
        save(
            context,
            instanceUrl,
            userId,
            PodcastSettings()
        )
    }
}
