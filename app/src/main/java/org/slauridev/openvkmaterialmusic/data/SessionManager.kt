package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.sessionDataStore by preferencesDataStore(
    name = "user_session"
)

data class SavedAccount(
    val id: Int,
    val token: String,
    val instanceUrl: String
)

object SessionManager {

    private val ACCESS_TOKEN = stringPreferencesKey("access_token")
    private val INSTANCE_URL = stringPreferencesKey("instance_url")

    private val ACCOUNT_1_TOKEN = stringPreferencesKey("account_1_token")
    private val ACCOUNT_1_URL = stringPreferencesKey("account_1_url")
    private val ACCOUNT_2_TOKEN = stringPreferencesKey("account_2_token")
    private val ACCOUNT_2_URL = stringPreferencesKey("account_2_url")
    private val ACTIVE_ACCOUNT = stringPreferencesKey("active_account")

    private suspend fun migrateLegacySession(context: Context) {
        context.sessionDataStore.edit { preferences ->
            if (preferences[ACCOUNT_1_TOKEN] == null) {
                val legacyToken = preferences[ACCESS_TOKEN]
                val legacyUrl = preferences[INSTANCE_URL]

                if (legacyToken != null && legacyUrl != null) {
                    preferences[ACCOUNT_1_TOKEN] = legacyToken
                    preferences[ACCOUNT_1_URL] = legacyUrl
                    preferences[ACTIVE_ACCOUNT] = "1"
                }
            }

            preferences.remove(ACCESS_TOKEN)
            preferences.remove(INSTANCE_URL)
        }
    }

    suspend fun getAccounts(context: Context): List<SavedAccount> {
        migrateLegacySession(context)

        val preferences = context.sessionDataStore.data.first()
        val accounts = mutableListOf<SavedAccount>()

        val token1 = preferences[ACCOUNT_1_TOKEN]
        val url1 = preferences[ACCOUNT_1_URL]

        if (token1 != null && url1 != null) {
            accounts.add(SavedAccount(1, token1, url1))
        }

        val token2 = preferences[ACCOUNT_2_TOKEN]
        val url2 = preferences[ACCOUNT_2_URL]

        if (token2 != null && url2 != null) {
            accounts.add(SavedAccount(2, token2, url2))
        }

        return accounts
    }

    suspend fun getActiveAccountId(context: Context): Int {
        migrateLegacySession(context)

        val preferences = context.sessionDataStore.data.first()

        return preferences[ACTIVE_ACCOUNT]?.toIntOrNull() ?: 1
    }

    suspend fun saveSession(
        context: Context,
        token: String,
        instanceUrl: String
    ) {
        context.sessionDataStore.edit { preferences ->
            preferences[ACCOUNT_1_TOKEN] = token
            preferences[ACCOUNT_1_URL] = instanceUrl
            preferences[ACTIVE_ACCOUNT] = "1"
        }
    }

    suspend fun addAccount(
        context: Context,
        token: String,
        instanceUrl: String
    ): Int {
        migrateLegacySession(context)

        val preferences = context.sessionDataStore.data.first()

        val slot = when {
            preferences[ACCOUNT_1_TOKEN] == null -> 1
            preferences[ACCOUNT_2_TOKEN] == null -> 2
            else -> throw IllegalStateException("Maximum of two accounts reached")
        }

        context.sessionDataStore.edit { current ->
            if (slot == 1) {
                current[ACCOUNT_1_TOKEN] = token
                current[ACCOUNT_1_URL] = instanceUrl
            } else {
                current[ACCOUNT_2_TOKEN] = token
                current[ACCOUNT_2_URL] = instanceUrl
            }

            current[ACTIVE_ACCOUNT] = slot.toString()
        }

        return slot
    }

    suspend fun switchAccount(
        context: Context,
        accountId: Int
    ) {
        migrateLegacySession(context)

        context.sessionDataStore.edit { preferences ->
            val exists = when (accountId) {
                1 -> preferences[ACCOUNT_1_TOKEN] != null
                2 -> preferences[ACCOUNT_2_TOKEN] != null
                else -> false
            }

            if (exists) {
                preferences[ACTIVE_ACCOUNT] = accountId.toString()
            }
        }
    }

    suspend fun getToken(context: Context): String? {
        migrateLegacySession(context)

        val preferences = context.sessionDataStore.data.first()

        return when (preferences[ACTIVE_ACCOUNT]?.toIntOrNull() ?: 1) {
            2 -> preferences[ACCOUNT_2_TOKEN]
            else -> preferences[ACCOUNT_1_TOKEN]
        }
    }

    suspend fun getInstanceUrl(context: Context): String? {
        migrateLegacySession(context)

        val preferences = context.sessionDataStore.data.first()

        return when (preferences[ACTIVE_ACCOUNT]?.toIntOrNull() ?: 1) {
            2 -> preferences[ACCOUNT_2_URL]
            else -> preferences[ACCOUNT_1_URL]
        }
    }

    suspend fun clearSession(context: Context) {
        migrateLegacySession(context)

        context.sessionDataStore.edit { preferences ->
            val active = preferences[ACTIVE_ACCOUNT]?.toIntOrNull() ?: 1

            if (active == 1) {
                preferences.remove(ACCOUNT_1_TOKEN)
                preferences.remove(ACCOUNT_1_URL)

                if (preferences[ACCOUNT_2_TOKEN] != null) {
                    preferences[ACTIVE_ACCOUNT] = "2"
                } else {
                    preferences.clear()
                }
            } else {
                preferences.remove(ACCOUNT_2_TOKEN)
                preferences.remove(ACCOUNT_2_URL)

                if (preferences[ACCOUNT_1_TOKEN] != null) {
                    preferences[ACTIVE_ACCOUNT] = "1"
                } else {
                    preferences.clear()
                }
            }
        }
    }
}
