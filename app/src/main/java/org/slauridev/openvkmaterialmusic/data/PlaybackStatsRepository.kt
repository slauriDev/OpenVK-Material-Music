package org.slauridev.openvkmaterialmusic.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.time.LocalDate

/**
 * IO boundary for playback statistics. UI code should use this repository
 * rather than opening SQLite directly.
 */
class PlaybackStatsRepository(context: Context) {

    private val storage = PlaybackStatsStorage(context.applicationContext)

    suspend fun getSummary(
        account: PlaybackStatsAccount,
        range: PlaybackStatsRange
    ): PlaybackStatsSummary = withContext(Dispatchers.IO) {
        val events = storage.getEvents(account.key)
        PlaybackStatsAggregator.summarize(events, range)
    }

    suspend fun getAllTimeSummary(
        account: PlaybackStatsAccount
    ): PlaybackStatsSummary = withContext(Dispatchers.IO) {
        val events = storage.getEvents(account.key)
        val today = LocalDate.now()
        val range = if (events.isEmpty()) {
            PlaybackStatsRange(today, today)
        } else {
            val firstDate = java.time.Instant.ofEpochMilli(events.minOf { it.startedAt })
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate()
            PlaybackStatsRange(firstDate, today)
        }
        PlaybackStatsAggregator.summarize(events, range)
    }

    suspend fun exportAccount(account: PlaybackStatsAccount): String =
        withContext(Dispatchers.IO) {
            storage.exportAccount(account).toString(2)
        }

    suspend fun importAccount(
        json: String,
        account: PlaybackStatsAccount,
        merge: Boolean
    ): Int = withContext(Dispatchers.IO) {
        storage.importAccount(JSONObject(json), account, merge)
    }

    suspend fun close() = withContext(Dispatchers.IO) {
        storage.close()
    }
}
