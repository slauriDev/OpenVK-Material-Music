package org.slauridev.openvkmaterialmusic.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class PlaybackStatsAggregatorTest {

    private val zone = ZoneId.of("UTC")

    private fun event(
        id: Long,
        day: LocalDate,
        artist: String,
        listenedMs: Long,
        completed: Boolean
    ) = PlaybackStatsEvent(
        eventId = "event-$id",
        accountKey = "account",
        instanceUrl = "https://openvk.org",
        userId = 42L,
        ownerId = 100L,
        audioId = id,
        title = "Track $id",
        artist = artist,
        coverUrl = null,
        durationMs = 180_000L,
        startedAt = day.atStartOfDay(zone).toInstant().toEpochMilli(),
        listenedMs = listenedMs,
        completed = completed
    )

    @Test
    fun summaryCountsOnlyCompletedPlaysInTrackTop() {
        val today = LocalDate.of(2026, 12, 18)
        val events = listOf(
            event(1, today, "Artist A", 180_000L, true),
            event(1, today, "Artist A", 90_000L, false),
            event(2, today.minusDays(1), "Artist B", 180_000L, true),
            event(3, today.minusDays(2), "Artist A", 45_000L, false)
        )

        val summary = PlaybackStatsAggregator.summarize(
            events,
            PlaybackStatsRange(today.minusDays(6), today),
            zone
        )

        assertEquals(2, summary.totalCompletedPlays)
        assertEquals(495_000L, summary.totalListenedMs)
        assertEquals(2, summary.topTracks.size)
        assertEquals(1, summary.topTracks.first().audioId)
        assertEquals(1, summary.topTracks.first().completedPlays)
    }

    @Test
    fun artistTimeCombinesCaseInsensitiveNames() {
        val today = LocalDate.of(2026, 12, 18)
        val events = listOf(
            event(1, today, "Artist A", 3_600_000L, true),
            event(2, today, " artist a ", 1_800_000L, false),
            event(3, today, "Artist B", 900_000L, false)
        )

        val summary = PlaybackStatsAggregator.summarize(
            events,
            PlaybackStatsRange(today, today),
            zone
        )

        assertEquals(2, summary.topArtists.size)
        assertEquals("Artist A", summary.topArtists.first().name)
        assertEquals(5_400_000L, summary.topArtists.first().listenedMs)
        assertEquals(1.5, summary.topArtists.first().listenedHours, 0.0001)
    }

    @Test
    fun yearRangeUsesMonthlyBuckets() {
        val today = LocalDate.of(2026, 12, 18)
        val range = PlaybackStatsAggregator.rangeFor(
            PlaybackStatsPeriod.YEAR,
            today
        )
        val summary = PlaybackStatsAggregator.summarize(
            emptyList(),
            range,
            zone
        )

        assertEquals(PlaybackStatsBucketSize.MONTH, summary.bucketSize)
        assertEquals(12, summary.buckets.size)
        assertTrue(summary.buckets.all { it.listenedMs == 0L })
    }

    @Test(expected = IllegalArgumentException::class)
    fun customPeriodRequiresExplicitDates() {
        PlaybackStatsAggregator.rangeFor(
            PlaybackStatsPeriod.CUSTOM,
            LocalDate.of(2026, 12, 18)
        )
    }
}
