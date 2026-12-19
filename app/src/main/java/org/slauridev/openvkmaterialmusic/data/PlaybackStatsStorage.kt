package org.slauridev.openvkmaterialmusic.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID

/**
 * One record represents one playback session. A session is updated while audio
 * is playing and marked completed only when the player reaches its natural end.
 */
data class PlaybackStatsEvent(
    val eventId: String = UUID.randomUUID().toString(),
    val accountKey: String,
    val instanceUrl: String,
    val userId: Long,
    val ownerId: Long,
    val audioId: Long,
    val title: String,
    val artist: String,
    val coverUrl: String?,
    val durationMs: Long,
    val startedAt: Long,
    val listenedMs: Long,
    val completed: Boolean
)

data class PlaybackStatsAccount(
    val key: String,
    val instanceUrl: String,
    val userId: Long
) {
    companion object {
        fun create(instanceUrl: String, userId: Long): PlaybackStatsAccount {
            require(userId > 0L) { "OpenVK user ID must be positive" }

            val normalizedUrl = if (
                instanceUrl.startsWith("http://", ignoreCase = true) ||
                instanceUrl.startsWith("https://", ignoreCase = true)
            ) {
                instanceUrl.trim().trimEnd('/')
            } else {
                "https://${instanceUrl.trim().trimEnd('/')}"
            }

            val uri = Uri.parse(normalizedUrl)
            val host = uri.host
                ?.lowercase(Locale.ROOT)
                ?: throw IllegalArgumentException("Invalid OpenVK instance URL")
            val port = if (uri.port != -1) ":${uri.port}" else ""
            val path = uri.path.orEmpty().trimEnd('/')
            val identity = "$host$port$path|$userId"
            val hash = MessageDigest.getInstance("SHA-256")
                .digest(identity.toByteArray(Charsets.UTF_8))
                .take(16)
                .joinToString("") { "%02x".format(it.toInt() and 0xff) }

            return PlaybackStatsAccount(
                key = hash,
                instanceUrl = normalizedUrl,
                userId = userId
            )
        }
    }
}

/**
 * Local event database for listening statistics.
 *
 * Call database operations from Dispatchers.IO. The event ID is the merge key,
 * so importing the same backup more than once does not duplicate plays.
 */
class PlaybackStatsStorage(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_EVENTS (
                event_id TEXT PRIMARY KEY NOT NULL,
                account_key TEXT NOT NULL,
                instance_url TEXT NOT NULL,
                user_id INTEGER NOT NULL,
                owner_id INTEGER NOT NULL,
                audio_id INTEGER NOT NULL,
                title TEXT NOT NULL,
                artist TEXT NOT NULL,
                cover_url TEXT,
                duration_ms INTEGER NOT NULL,
                started_at INTEGER NOT NULL,
                listened_ms INTEGER NOT NULL,
                completed INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            "CREATE INDEX index_stats_account_date ON $TABLE_EVENTS(account_key, started_at)"
        )
        db.execSQL(
            "CREATE INDEX index_stats_account_track ON $TABLE_EVENTS(account_key, owner_id, audio_id)"
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        // Future schema migrations will be added here. Existing events must
        // never be discarded during an upgrade.
    }

    fun saveEvent(event: PlaybackStatsEvent) {
        writableDatabase.insertWithOnConflict(
            TABLE_EVENTS,
            null,
            event.toContentValues(),
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun getEvents(
        accountKey: String,
        fromTimestamp: Long = 0L,
        untilTimestamp: Long = Long.MAX_VALUE
    ): List<PlaybackStatsEvent> {
        val events = mutableListOf<PlaybackStatsEvent>()
        val cursor = readableDatabase.query(
            TABLE_EVENTS,
            null,
            "account_key = ? AND started_at >= ? AND started_at < ?",
            arrayOf(
                accountKey,
                fromTimestamp.toString(),
                untilTimestamp.toString()
            ),
            null,
            null,
            "started_at ASC"
        )

        cursor.use {
            while (it.moveToNext()) {
                events += it.toStatsEvent()
            }
        }
        return events
    }

    fun mergeEvents(
        accountKey: String,
        events: List<PlaybackStatsEvent>
    ) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            events
                .filter { it.accountKey == accountKey }
                .forEach { event ->
                    db.insertWithOnConflict(
                        TABLE_EVENTS,
                        null,
                        event.toContentValues(),
                        SQLiteDatabase.CONFLICT_IGNORE
                    )
                }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun replaceEvents(
        accountKey: String,
        events: List<PlaybackStatsEvent>
    ) {
        require(events.all { it.accountKey == accountKey }) {
            "Backup contains events for another account"
        }

        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABLE_EVENTS, "account_key = ?", arrayOf(accountKey))
            events.forEach { event ->
                db.insertWithOnConflict(
                    TABLE_EVENTS,
                    null,
                    event.toContentValues(),
                    SQLiteDatabase.CONFLICT_REPLACE
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun exportAccount(account: PlaybackStatsAccount): JSONObject {
        val events = getEvents(account.key)
        val eventArray = JSONArray()
        events.forEach { event -> eventArray.put(event.toJson()) }

        return JSONObject().apply {
            put("format", "openvk-material-music-stats")
            put("version", EXPORT_VERSION)
            put("exportedAt", System.currentTimeMillis())
            put("account", JSONObject().apply {
                put("key", account.key)
                put("instanceUrl", account.instanceUrl)
                put("userId", account.userId)
            })
            put("events", eventArray)
        }
    }

    /**
     * Validates backup format and account identity before writing anything.
     * With merge=true, duplicate event IDs are ignored. With merge=false,
     * existing events for this account are replaced atomically.
     */
    fun importAccount(
        backup: JSONObject,
        expectedAccount: PlaybackStatsAccount,
        merge: Boolean
    ): Int {
        require(backup.optString("format") == "openvk-material-music-stats") {
            "Unsupported statistics backup"
        }
        require(backup.optInt("version") == EXPORT_VERSION) {
            "Unsupported statistics backup version"
        }

        val account = backup.optJSONObject("account")
            ?: throw IllegalArgumentException("Backup has no account information")

        require(account.optString("key") == expectedAccount.key) {
            "Backup belongs to another OpenVK account"
        }
        require(account.optLong("userId") == expectedAccount.userId) {
            "OpenVK user ID does not match"
        }

        val eventsArray = backup.optJSONArray("events")
            ?: throw IllegalArgumentException("Backup has no event list")

        val events = buildList {
            for (index in 0 until eventsArray.length()) {
                val item = eventsArray.optJSONObject(index) ?: continue
                add(item.toStatsEvent(expectedAccount))
            }
        }

        if (merge) {
            mergeEvents(expectedAccount.key, events)
        } else {
            replaceEvents(expectedAccount.key, events)
        }
        return events.size
    }

    fun exportAllEvents(): JSONArray {
        val result = JSONArray()
        val cursor = readableDatabase.query(
            TABLE_EVENTS,
            null,
            null,
            null,
            null,
            null,
            "started_at ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                result.put(it.toStatsEvent().toJson())
            }
        }
        return result
    }

    fun mergeAllEvents(events: JSONArray): Int {
        val db = writableDatabase
        var imported = 0
        db.beginTransaction()
        try {
            for (index in 0 until events.length()) {
                val item = events.optJSONObject(index)
                    ?: throw IllegalArgumentException("Invalid statistics event at index $index")
                val event = item.toStatsEventForBackup()
                val rowId = db.insertWithOnConflict(
                    TABLE_EVENTS,
                    null,
                    event.toContentValues(),
                    SQLiteDatabase.CONFLICT_IGNORE
                )
                if (rowId != -1L) imported++
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return imported
    }

    private fun JSONObject.toStatsEventForBackup(): PlaybackStatsEvent {
        val accountKey = getString("accountKey")
        require(accountKey.isNotBlank()) { "Statistics event has no account identity" }
        val instanceUrl = getString("instanceUrl")
        require(instanceUrl.startsWith("http://") || instanceUrl.startsWith("https://")) {
            "Statistics event has an invalid instance URL"
        }
        val userId = getLong("userId")
        require(userId > 0L) { "Statistics event has an invalid user ID" }
        return PlaybackStatsEvent(
            eventId = getString("eventId"),
            accountKey = accountKey,
            instanceUrl = instanceUrl,
            userId = userId,
            ownerId = getLong("ownerId"),
            audioId = getLong("audioId"),
            title = optString("title"),
            artist = optString("artist"),
            coverUrl = optString("coverUrl").takeIf { it.isNotBlank() && it != "null" },
            durationMs = optLong("durationMs").coerceAtLeast(0L),
            startedAt = getLong("startedAt"),
            listenedMs = optLong("listenedMs").coerceAtLeast(0L),
            completed = optBoolean("completed", false)
        )
    }

    private fun PlaybackStatsEvent.toContentValues() = ContentValues().apply {
        put("event_id", eventId)
        put("account_key", accountKey)
        put("instance_url", instanceUrl)
        put("user_id", userId)
        put("owner_id", ownerId)
        put("audio_id", audioId)
        put("title", title)
        put("artist", artist)
        put("cover_url", coverUrl)
        put("duration_ms", durationMs)
        put("started_at", startedAt)
        put("listened_ms", listenedMs)
        put("completed", if (completed) 1 else 0)
    }

    private fun android.database.Cursor.toStatsEvent() = PlaybackStatsEvent(
        eventId = getString(getColumnIndexOrThrow("event_id")),
        accountKey = getString(getColumnIndexOrThrow("account_key")),
        instanceUrl = getString(getColumnIndexOrThrow("instance_url")),
        userId = getLong(getColumnIndexOrThrow("user_id")),
        ownerId = getLong(getColumnIndexOrThrow("owner_id")),
        audioId = getLong(getColumnIndexOrThrow("audio_id")),
        title = getString(getColumnIndexOrThrow("title")),
        artist = getString(getColumnIndexOrThrow("artist")),
        coverUrl = getString(getColumnIndexOrThrow("cover_url")),
        durationMs = getLong(getColumnIndexOrThrow("duration_ms")),
        startedAt = getLong(getColumnIndexOrThrow("started_at")),
        listenedMs = getLong(getColumnIndexOrThrow("listened_ms")),
        completed = getInt(getColumnIndexOrThrow("completed")) != 0
    )

    private fun PlaybackStatsEvent.toJson() = JSONObject().apply {
        put("eventId", eventId)
        put("accountKey", accountKey)
        put("instanceUrl", instanceUrl)
        put("userId", userId)
        put("ownerId", ownerId)
        put("audioId", audioId)
        put("title", title)
        put("artist", artist)
        put("coverUrl", coverUrl ?: JSONObject.NULL)
        put("durationMs", durationMs)
        put("startedAt", startedAt)
        put("listenedMs", listenedMs)
        put("completed", completed)
    }

    private fun JSONObject.toStatsEvent(
        expectedAccount: PlaybackStatsAccount
    ): PlaybackStatsEvent {
        require(optString("accountKey") == expectedAccount.key) {
            "Backup event belongs to another account"
        }
        require(optLong("userId") == expectedAccount.userId) {
            "Backup event has a different OpenVK user ID"
        }

        return PlaybackStatsEvent(
        eventId = getString("eventId"),
        accountKey = expectedAccount.key,
        instanceUrl = expectedAccount.instanceUrl,
        userId = expectedAccount.userId,
        ownerId = getLong("ownerId"),
        audioId = getLong("audioId"),
        title = optString("title"),
        artist = optString("artist"),
        coverUrl = optString("coverUrl")
            .takeIf { it.isNotBlank() && it != "null" },
        durationMs = optLong("durationMs").coerceAtLeast(0L),
        startedAt = getLong("startedAt"),
        listenedMs = optLong("listenedMs").coerceAtLeast(0L),
        completed = optBoolean("completed", false)
        )
    }

    companion object {
        private const val DATABASE_NAME = "playback_stats.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_EVENTS = "playback_events"
        private const val EXPORT_VERSION = 1
    }
}
