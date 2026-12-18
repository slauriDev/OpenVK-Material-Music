package org.slauridev.openvkmaterialmusic.data

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Locale

enum class PlaybackStatsPeriod {
    WEEK,
    LAST_30_DAYS,
    YEAR,
    CUSTOM
}

enum class PlaybackStatsBucketSize {
    DAY,
    MONTH
}

data class PlaybackStatsRange(
    val startDate: LocalDate,
    val endDate: LocalDate
) {
    init {
        require(!endDate.isBefore(startDate)) {
            "End date cannot be before start date"
        }
    }

    fun startTimestamp(zoneId: ZoneId = ZoneId.systemDefault()): Long =
        startDate.atStartOfDay(zoneId).toInstant().toEpochMilli()

    fun endExclusiveTimestamp(zoneId: ZoneId = ZoneId.systemDefault()): Long =
        endDate.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
}

data class PlaybackStatsBucket(
    val label: String,
    val startDate: LocalDate,
    val listenedMs: Long
)

data class PlaybackStatsTrack(
    val ownerId: Long,
    val audioId: Long,
    val title: String,
    val artist: String,
    val coverUrl: String?,
    val completedPlays: Int,
    val listenedMs: Long
)

data class PlaybackStatsArtist(
    val name: String,
    val listenedMs: Long,
    val listenedHours: Double,
    val coverUrl: String? = null
)

data class PlaybackStatsSummary(
    val totalCompletedPlays: Int,
    val totalListenedMs: Long,
    val buckets: List<PlaybackStatsBucket>,
    val bucketSize: PlaybackStatsBucketSize,
    val topTracks: List<PlaybackStatsTrack>,
    val topArtists: List<PlaybackStatsArtist>
)

object PlaybackStatsAggregator {

    fun summarize(
        events: List<PlaybackStatsEvent>,
        range: PlaybackStatsRange,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): PlaybackStatsSummary {
        val inRange = events.filter {
            it.startedAt >= range.startTimestamp(zoneId) &&
                it.startedAt < range.endExclusiveTimestamp(zoneId)
        }

        val totalListenedMs = inRange.sumOf { it.listenedMs.coerceAtLeast(0L) }
        val completedPlays = inRange.count { it.completed }

        val bucketSize = if (
            ChronoUnit.DAYS.between(range.startDate, range.endDate) >= 60L
        ) {
            PlaybackStatsBucketSize.MONTH
        } else {
            PlaybackStatsBucketSize.DAY
        }

        val buckets = buildBuckets(inRange, range, bucketSize, zoneId)

        val tracks = inRange
            .groupBy { it.ownerId to it.audioId }
            .map { (trackId, trackEvents) ->
                val latest = trackEvents.maxByOrNull { it.startedAt }!!
                PlaybackStatsTrack(
                    ownerId = trackId.first,
                    audioId = trackId.second,
                    title = latest.title,
                    artist = latest.artist,
                    coverUrl = latest.coverUrl,
                    completedPlays = trackEvents.count { it.completed },
                    listenedMs = trackEvents.sumOf { it.listenedMs.coerceAtLeast(0L) }
                )
            }
            .filter { it.completedPlays > 0 }
            .sortedWith(
                compareByDescending<PlaybackStatsTrack> { it.completedPlays }
                    .thenByDescending { it.listenedMs }
            )
            .take(5)

        val artists = inRange
            .filter { it.artist.isNotBlank() }
            .groupBy { normalizeArtist(it.artist) }
            .map { (_, artistEvents) ->
                val listenedMs = artistEvents.sumOf { it.listenedMs.coerceAtLeast(0L) }
                val latestEvent = artistEvents.maxByOrNull { it.startedAt }!!
                PlaybackStatsArtist(
                    name = latestEvent.artist,
                    listenedMs = listenedMs,
                    listenedHours = listenedMs / 3_600_000.0,
                    coverUrl = latestEvent.coverUrl
                )
            }
            .sortedByDescending { it.listenedMs }
            .take(5)

        return PlaybackStatsSummary(
            totalCompletedPlays = completedPlays,
            totalListenedMs = totalListenedMs,
            buckets = buckets,
            bucketSize = bucketSize,
            topTracks = tracks,
            topArtists = artists
        )
    }

    fun rangeFor(
        period: PlaybackStatsPeriod,
        today: LocalDate = LocalDate.now()
    ): PlaybackStatsRange = when (period) {
        PlaybackStatsPeriod.WEEK ->
            PlaybackStatsRange(today.minusDays(6), today)
        PlaybackStatsPeriod.LAST_30_DAYS ->
            PlaybackStatsRange(today.minusDays(29), today)
        PlaybackStatsPeriod.YEAR ->
            PlaybackStatsRange(today.minusMonths(11).withDayOfMonth(1), today)
        PlaybackStatsPeriod.CUSTOM ->
            throw IllegalArgumentException("Custom period requires an explicit date range")
    }

    private fun buildBuckets(
        events: List<PlaybackStatsEvent>,
        range: PlaybackStatsRange,
        bucketSize: PlaybackStatsBucketSize,
        zoneId: ZoneId
    ): List<PlaybackStatsBucket> {
        val totals = events.groupBy { event ->
            val date = Instant.ofEpochMilli(event.startedAt)
                .atZone(zoneId)
                .toLocalDate()
            when (bucketSize) {
                PlaybackStatsBucketSize.DAY -> date
                PlaybackStatsBucketSize.MONTH -> date.withDayOfMonth(1)
            }
        }.mapValues { (_, grouped) ->
            grouped.sumOf { it.listenedMs.coerceAtLeast(0L) }
        }

        val result = mutableListOf<PlaybackStatsBucket>()
        when (bucketSize) {
            PlaybackStatsBucketSize.DAY -> {
                var date = range.startDate
                while (!date.isAfter(range.endDate)) {
                    result += PlaybackStatsBucket(
                        label = date.dayOfMonth.toString(),
                        startDate = date,
                        listenedMs = totals[date] ?: 0L
                    )
                    date = date.plusDays(1)
                }
            }

            PlaybackStatsBucketSize.MONTH -> {
                var month = YearMonth.from(range.startDate)
                val lastMonth = YearMonth.from(range.endDate)
                while (!month.isAfter(lastMonth)) {
                    val date = month.atDay(1)
                    result += PlaybackStatsBucket(
                        label = month.month.getDisplayName(
                            java.time.format.TextStyle.SHORT,
                            Locale.getDefault()
                        ),
                        startDate = date,
                        listenedMs = totals[date] ?: 0L
                    )
                    month = month.plusMonths(1)
                }
            }
        }
        return result
    }

    private fun normalizeArtist(value: String): String =
        value.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")
}
