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

    suspend fun saveToken(
        context: Context,
        token: String
    ) {
        context.sessionDataStore.edit { preferences ->
            preferences[ACCESS_TOKEN] = token
        }
    }

    suspend fun getToken(
        context: Context
    ): String? {
        val preferences = context.sessionDataStore.data.first()
        return preferences[ACCESS_TOKEN]
    }

    suspend fun clearSession(
        context: Context
    ) {
        context.sessionDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
