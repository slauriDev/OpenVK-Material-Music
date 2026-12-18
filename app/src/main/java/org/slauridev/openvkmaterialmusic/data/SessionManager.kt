
package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.sessionDataStore by preferencesDataStore(
    name = "user_session"
)

data class SavedAccount(
    val id: Int,
    val token: String,
    val instanceUrl: String,
    val firstName: String? = null,
    val lastName: String? = null,
    val avatarUrl: String? = null,
    val userId: Long? = null,
    val lastProfileUpdate: Long = 0L
)

object SessionManager {

    private val ACCESS_TOKEN = stringPreferencesKey("access_token")
    private val INSTANCE_URL = stringPreferencesKey("instance_url")

    private val ACCOUNT_1_TOKEN = stringPreferencesKey("account_1_token")
    private val ACCOUNT_1_URL = stringPreferencesKey("account_1_url")
    private val ACCOUNT_2_TOKEN = stringPreferencesKey("account_2_token")
    private val ACCOUNT_2_URL = stringPreferencesKey("account_2_url")
    private val ACTIVE_ACCOUNT = stringPreferencesKey("active_account")

    private val ACCOUNT_1_FIRST_NAME = stringPreferencesKey("account_1_first_name")
    private val ACCOUNT_1_LAST_NAME = stringPreferencesKey("account_1_last_name")
    private val ACCOUNT_1_AVATAR = stringPreferencesKey("account_1_avatar")
    private val ACCOUNT_1_PROFILE_UPDATE = longPreferencesKey("account_1_profile_update")
    private val ACCOUNT_1_USER_ID = longPreferencesKey("account_1_user_id")

    private val ACCOUNT_2_FIRST_NAME = stringPreferencesKey("account_2_first_name")
    private val ACCOUNT_2_LAST_NAME = stringPreferencesKey("account_2_last_name")
    private val ACCOUNT_2_AVATAR = stringPreferencesKey("account_2_avatar")
    private val ACCOUNT_2_PROFILE_UPDATE = longPreferencesKey("account_2_profile_update")
    private val ACCOUNT_2_USER_ID = longPreferencesKey("account_2_user_id")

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
            accounts.add(
                SavedAccount(
                    id = 1,
                    token = token1,
                    instanceUrl = url1,
                    firstName = preferences[ACCOUNT_1_FIRST_NAME],
                    lastName = preferences[ACCOUNT_1_LAST_NAME],
                    avatarUrl = preferences[ACCOUNT_1_AVATAR],
                    userId = preferences[ACCOUNT_1_USER_ID],
                    lastProfileUpdate = preferences[ACCOUNT_1_PROFILE_UPDATE] ?: 0L
                )
            )
        }

        val token2 = preferences[ACCOUNT_2_TOKEN]
        val url2 = preferences[ACCOUNT_2_URL]

        if (token2 != null && url2 != null) {
            accounts.add(
                SavedAccount(
                    id = 2,
                    token = token2,
                    instanceUrl = url2,
                    firstName = preferences[ACCOUNT_2_FIRST_NAME],
                    lastName = preferences[ACCOUNT_2_LAST_NAME],
                    avatarUrl = preferences[ACCOUNT_2_AVATAR],
                    userId = preferences[ACCOUNT_2_USER_ID],
                    lastProfileUpdate = preferences[ACCOUNT_2_PROFILE_UPDATE] ?: 0L
                )
            )
        }

        return accounts
    }

    suspend fun saveProfile(
        context: Context,
        accountId: Int,
        userId: Long,
        firstName: String,
        lastName: String,
        avatarUrl: String?
    ) {
        context.sessionDataStore.edit { preferences ->
            when (accountId) {
                1 -> {
                    preferences[ACCOUNT_1_USER_ID] = userId
                    preferences[ACCOUNT_1_FIRST_NAME] = firstName
                    preferences[ACCOUNT_1_LAST_NAME] = lastName

                    if (avatarUrl != null) {
                        preferences[ACCOUNT_1_AVATAR] = avatarUrl
                    } else {
                        preferences.remove(ACCOUNT_1_AVATAR)
                    }

                    preferences[ACCOUNT_1_PROFILE_UPDATE] =
                        System.currentTimeMillis()
                }

                2 -> {
                    preferences[ACCOUNT_2_USER_ID] = userId
                    preferences[ACCOUNT_2_FIRST_NAME] = firstName
                    preferences[ACCOUNT_2_LAST_NAME] = lastName

                    if (avatarUrl != null) {
                        preferences[ACCOUNT_2_AVATAR] = avatarUrl
                    } else {
                        preferences.remove(ACCOUNT_2_AVATAR)
                    }

                    preferences[ACCOUNT_2_PROFILE_UPDATE] =
                        System.currentTimeMillis()
                }
            }
        }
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

            preferences.remove(ACCOUNT_1_FIRST_NAME)
            preferences.remove(ACCOUNT_1_LAST_NAME)
            preferences.remove(ACCOUNT_1_AVATAR)
            preferences.remove(ACCOUNT_1_PROFILE_UPDATE)
            preferences.remove(ACCOUNT_1_USER_ID)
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
                preferences.remove(ACCOUNT_1_FIRST_NAME)
                preferences.remove(ACCOUNT_1_LAST_NAME)
                preferences.remove(ACCOUNT_1_AVATAR)
                preferences.remove(ACCOUNT_1_PROFILE_UPDATE)
                preferences.remove(ACCOUNT_1_USER_ID)

                if (preferences[ACCOUNT_2_TOKEN] != null) {
                    preferences[ACTIVE_ACCOUNT] = "2"
                } else {
                    preferences.clear()
                }
            } else {
                preferences.remove(ACCOUNT_2_TOKEN)
                preferences.remove(ACCOUNT_2_URL)
                preferences.remove(ACCOUNT_2_FIRST_NAME)
                preferences.remove(ACCOUNT_2_LAST_NAME)
                preferences.remove(ACCOUNT_2_AVATAR)
                preferences.remove(ACCOUNT_2_PROFILE_UPDATE)
                preferences.remove(ACCOUNT_2_USER_ID)

                if (preferences[ACCOUNT_1_TOKEN] != null) {
                    preferences[ACTIVE_ACCOUNT] = "1"
                } else {
                    preferences.clear()
                }
            }
        }
    }
}
