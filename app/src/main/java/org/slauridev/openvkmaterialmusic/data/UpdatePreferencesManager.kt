package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.updatePreferencesStore by preferencesDataStore(
    name = "update_preferences"
)

object UpdatePreferencesManager {

    private val skippedVersionCode =
        intPreferencesKey("skipped_version_code")

    suspend fun getSkippedVersionCode(context: Context): Int {
        return context.updatePreferencesStore.data.first()[
            skippedVersionCode
        ] ?: -1
    }

    suspend fun skipVersion(
        context: Context,
        versionCode: Int
    ) {
        context.updatePreferencesStore.edit { preferences ->
            preferences[skippedVersionCode] = versionCode
        }
    }

    suspend fun shouldShowUpdate(
        context: Context,
        versionCode: Int
    ): Boolean {
        return versionCode >
            getSkippedVersionCode(context)
    }
}
