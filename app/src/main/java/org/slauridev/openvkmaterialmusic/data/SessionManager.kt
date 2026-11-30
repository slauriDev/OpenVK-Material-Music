package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.sessionDataStore by preferencesDataStore(
    name = "user_session"
)

object SessionManager {

    private val ACCESS_TOKEN = stringPreferencesKey("access_token")
    private val INSTANCE_URL = stringPreferencesKey("instance_url")

    suspend fun saveSession(
        context: Context,
        token: String,
        instanceUrl: String
    ) {
        context.sessionDataStore.edit { preferences ->
            preferences[ACCESS_TOKEN] = token
            preferences[INSTANCE_URL] = instanceUrl
        }
    }

    suspend fun getToken(context: Context): String? {
        val preferences = context.sessionDataStore.data.first()
        return preferences[ACCESS_TOKEN]
    }

    suspend fun getInstanceUrl(context: Context): String? {
        val preferences = context.sessionDataStore.data.first()
        return preferences[INSTANCE_URL]
    }

    suspend fun clearSession(context: Context) {
        context.sessionDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
