@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package org.slauridev.openvkmaterialmusic.ui.screens

import org.slauridev.openvkmaterialmusic.R

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material3.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import org.slauridev.openvkmaterialmusic.OpenVkApiClient
import org.slauridev.openvkmaterialmusic.OpenVkUser
import org.slauridev.openvkmaterialmusic.data.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max

@Composable
fun ProfileScreen(
    user: OpenVkUser?,
    statsAccount: PlaybackStatsAccount?,
    accessToken: String?,
    instanceUrl: String?,
    trackCount: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember(context) { PlaybackStatsRepository(context) }
    var period by rememberSaveable { mutableStateOf(PlaybackStatsPeriod.WEEK.name) }
    var customRange by remember { mutableStateOf<PlaybackStatsRange?>(null) }
    var summary by remember { mutableStateOf<PlaybackStatsSummary?>(null) }
    var allTimeSummary by remember { mutableStateOf<PlaybackStatsSummary?>(null) }
    var playlistCount by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    var showDateDialog by remember { mutableStateOf(false) }
    var selectedBucketStart by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedBucketSummary by remember { mutableStateOf<PlaybackStatsSummary?>(null) }

    val selectedPeriod = PlaybackStatsPeriod.valueOf(period)
    val today = LocalDate.now()
    val range = if (selectedPeriod == PlaybackStatsPeriod.CUSTOM) {
        customRange ?: PlaybackStatsRange(today.minusDays(6), today)
    } else {
        PlaybackStatsAggregator.rangeFor(selectedPeriod, today)
    }

    LaunchedEffect(statsAccount, range) {
        if (statsAccount == null) {
            summary = null
            allTimeSummary = null
            return@LaunchedEffect
        }
        loading = true
        summary = runCatching { repository.getSummary(statsAccount, range) }.getOrNull()
        allTimeSummary = runCatching { repository.getAllTimeSummary(statsAccount) }.getOrNull()
        loading = false
    }

    LaunchedEffect(statsAccount, selectedBucketStart, summary?.bucketSize) {
        val selectedStart = selectedBucketStart?.let {
            runCatching { LocalDate.parse(it) }.getOrNull()
        }
        if (statsAccount == null || selectedStart == null) {
            selectedBucketSummary = null
            return@LaunchedEffect
        }

        val selectedBucket = summary?.buckets?.firstOrNull { it.startDate == selectedStart }
            ?: run {
                selectedBucketSummary = null
                return@LaunchedEffect
            }
        val selectedRange = if (summary?.bucketSize == PlaybackStatsBucketSize.MONTH) {
            val monthStart = selectedBucket.startDate.withDayOfMonth(1)
            val monthEnd = monthStart.plusMonths(1).minusDays(1)
            PlaybackStatsRange(
                maxOf(range.startDate, monthStart),
                minOf(range.endDate, monthEnd)
            )
        } else {
            PlaybackStatsRange(selectedStart, selectedStart)
        }
        selectedBucketSummary = runCatching {
            repository.getSummary(statsAccount, selectedRange)
        }.getOrNull()
    }

    LaunchedEffect(period, customRange) {
        selectedBucketStart = null
        selectedBucketSummary = null
    }

    LaunchedEffect(accessToken, instanceUrl) {
        playlistCount = 0
        if (accessToken.isNullOrBlank() || instanceUrl.isNullOrBlank()) return@LaunchedEffect
        val api = OpenVkApiClient(instanceUrl)
        var offset = 0
        var total = 0
        while (true) {
            val page = api.getAlbums(accessToken, count = 50, offset = offset).getOrNull() ?: break
            total += page.size
            offset += page.size
            if (page.size < 50) break
        }
        playlistCount = total
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ProfileHeader(user)
        }
        item {
            ProfileOverviewCard(
                trackCount = trackCount,
                playlistCount = playlistCount,
                listenedMs = allTimeSummary?.totalListenedMs ?: 0L,
                loading = loading
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.stats_overview), style = MaterialTheme.typography.titleLarge)
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    val options = listOf(
                        PlaybackStatsPeriod.WEEK to stringResource(R.string.period_week),
                        PlaybackStatsPeriod.LAST_30_DAYS to stringResource(R.string.period_30_days),
                        PlaybackStatsPeriod.YEAR to stringResource(R.string.period_year),
                        PlaybackStatsPeriod.CUSTOM to stringResource(R.string.period_custom)
                    )
                    options.forEachIndexed { index, (value, label) ->
                        SegmentedButton(
                            selected = selectedPeriod == value,
                            onClick = {
                                if (value == PlaybackStatsPeriod.CUSTOM) {
                                    showDateDialog = true
                                } else {
                                    period = value.name
                                }
                            },
                            shape = SegmentedButtonDefaults.itemShape(index, options.size)
                        ) {
                            Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                val detailsSummary = if (selectedBucketStart != null) {
                    selectedBucketSummary
                } else {
                    summary
                }
                val selectedBucketDate = selectedBucketStart?.let {
                    runCatching { LocalDate.parse(it) }.getOrNull()
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                when {
                                    selectedBucketDate != null && summary?.bucketSize == PlaybackStatsBucketSize.MONTH ->
                                        selectedBucketDate.format(DateTimeFormatter.ofPattern("LLLL yyyy", Locale.getDefault()))
                                    selectedBucketDate != null ->
                                        selectedBucketDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                                    selectedPeriod == PlaybackStatsPeriod.CUSTOM && customRange != null ->
                                        "${customRange!!.startDate.format(DateTimeFormatter.ofPattern("dd.MM.yy"))} — ${customRange!!.endDate.format(DateTimeFormatter.ofPattern("dd.MM.yy"))}"
                                    else -> stringResource(R.string.stats_listening_time)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                formatListeningTime(detailsSummary?.totalListenedMs ?: 0L),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(18.dp))
                        if (loading) {
                            LinearProgressIndicator(Modifier.fillMaxWidth())
                        } else {
                            ListeningBarChart(
                                buckets = summary?.buckets.orEmpty(),
                                scrollable = selectedPeriod == PlaybackStatsPeriod.LAST_30_DAYS ||
                                    selectedPeriod == PlaybackStatsPeriod.CUSTOM,
                                selectedBucketStart = selectedBucketStart?.let {
                                    runCatching { LocalDate.parse(it) }.getOrNull()
                                },
                                onBucketClick = { bucket ->
                                    selectedBucketStart =
                                        if (selectedBucketStart == bucket.startDate.toString()) null
                                        else bucket.startDate.toString()
                                },
                                modifier = Modifier.fillMaxWidth().height(174.dp)
                            )
                        }
                    }
                }
            }
        }
        item {
            StatsRankingCard(
                title = stringResource(R.string.stats_tracks),
                emptyText = stringResource(R.string.stats_no_completed_plays),
                tracks = (if (selectedBucketStart != null) selectedBucketSummary else summary)
                    ?.topTracks.orEmpty()
            )
        }
        item {
            StatsArtistCard(
                artists = (if (selectedBucketStart != null) selectedBucketSummary else summary)
                    ?.topArtists.orEmpty()
            )
        }
    }

    if (showDateDialog) {
        CustomStatsDateDialog(
            initialStart = customRange?.startDate ?: today.minusDays(6),
            initialEnd = customRange?.endDate ?: today,
            onDismiss = { showDateDialog = false },
            onApply = { start, end ->
                customRange = PlaybackStatsRange(start, end)
                period = PlaybackStatsPeriod.CUSTOM.name
                showDateDialog = false
            }
        )
    }
}

@Composable
private fun ProfileHeader(user: OpenVkUser?) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AsyncImage(
            model = user?.avatarUrl,
            contentDescription = stringResource(R.string.profile_avatar),
            modifier = Modifier.size(76.dp).clip(CircleShape)
        )
        Column(Modifier.weight(1f)) {
            Text(
                listOfNotNull(user?.firstName, user?.lastName).joinToString(" ")
                    .ifBlank { stringResource(R.string.profile_title) },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                user?.let { "OpenVK ID: ${it.id}" } ?: stringResource(R.string.profile_openvk_account),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProfileOverviewCard(
    trackCount: Int,
    playlistCount: Int,
    listenedMs: Long,
    loading: Boolean
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text(stringResource(R.string.stats_total_listened), style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                formatListeningTime(listenedMs),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OverviewMetric(
                    modifier = Modifier.weight(1f),
                    icon = { Icon(Icons.Default.MusicNote, null) },
                    value = trackCount.toString(),
                    label = stringResource(R.string.stats_tracks_count)
                )
                OverviewMetric(
                    modifier = Modifier.weight(1f),
                    icon = { Icon(Icons.Default.PlaylistPlay, null) },
                    value = if (loading) "…" else playlistCount.toString(),
                    label = stringResource(R.string.stats_playlists_count)
                )
            }
        }
    }
}

@Composable
private fun OverviewMetric(
    modifier: Modifier,
    icon: @Composable () -> Unit,
    value: String,
    label: String
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            icon()
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(label, style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ListeningBarChart(
    buckets: List<PlaybackStatsBucket>,
    scrollable: Boolean = false,
    selectedBucketStart: LocalDate? = null,
    onBucketClick: (PlaybackStatsBucket) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (buckets.isEmpty()) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.stats_no_period_data), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    val primary = MaterialTheme.colorScheme.primary
    val selectedColor = MaterialTheme.colorScheme.tertiary
    val inactive = MaterialTheme.colorScheme.surfaceVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val maxValue = max(1L, buckets.maxOfOrNull { it.listenedMs } ?: 0L).toFloat()
    val scrollState = rememberScrollState()

    BoxWithConstraints(modifier) {
        val spacing = 5.dp
        val barWidth = (maxWidth - spacing * 6) / 7

        LaunchedEffect(buckets, scrollable) {
            if (scrollable) {
                snapshotFlow { scrollState.maxValue }.first { it > 0 }
                scrollState.scrollTo(scrollState.maxValue)
            } else {
                scrollState.scrollTo(0)
            }
        }

        Row(
            modifier = if (scrollable) {
                Modifier.height(maxHeight).horizontalScroll(scrollState)
            } else {
                Modifier.fillMaxSize()
            },
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.Bottom
        ) {
            buckets.forEach { bucket ->
                val selected = selectedBucketStart == bucket.startDate
                Column(
                    modifier = if (scrollable) {
                        Modifier.width(barWidth).fillMaxHeight().clickable { onBucketClick(bucket) }
                    } else {
                        Modifier.weight(1f).fillMaxHeight().clickable { onBucketClick(bucket) }
                    },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Canvas(Modifier.weight(1f).fillMaxWidth()) {
                        val barWidthPx = size.width * 0.62f
                        val barHeight = (bucket.listenedMs / maxValue * size.height)
                            .coerceAtLeast(if (bucket.listenedMs > 0) 3.dp.toPx() else 0f)
                        drawRoundRect(
                            color = when {
                                selected -> selectedColor
                                bucket.listenedMs > 0L -> primary
                                else -> inactive
                            },
                            topLeft = androidx.compose.ui.geometry.Offset(
                                (size.width - barWidthPx) / 2f,
                                size.height - barHeight
                            ),
                            size = androidx.compose.ui.geometry.Size(barWidthPx, barHeight),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidthPx / 2f)
                        )
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(
                        bucket.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) selectedColor else labelColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsRankingCard(
    title: String,
    emptyText: String,
    tracks: List<PlaybackStatsTrack>
) {
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            if (tracks.isEmpty()) {
                Text(emptyText, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp))
            } else {
                val maxPlays = tracks.maxOfOrNull { it.completedPlays }?.coerceAtLeast(1) ?: 1
                tracks.forEachIndexed { index, track ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("${index + 1}", style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary)
                        AsyncImage(
                            model = track.coverUrl,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(track.title, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleSmall)
                            Text(track.artist, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LinearProgressIndicator(
                                progress = { track.completedPlays.toFloat() / maxPlays },
                                modifier = Modifier.fillMaxWidth().height(5.dp),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                        Text(
                            stringResource(R.string.stats_play_count, track.completedPlays),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsArtistCard(artists: List<PlaybackStatsArtist>) {
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(stringResource(R.string.stats_artists), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            if (artists.isEmpty()) {
                Text(stringResource(R.string.stats_no_artists),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp))
            } else {
                artists.forEachIndexed { index, artist ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "${index + 1}",
                            modifier = Modifier.width(16.dp),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        AsyncImage(
                            model = artist.coverUrl,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp).clip(CircleShape)
                        )
                        Text(
                            artist.name,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            stringResource(R.string.stats_hours_format, artist.listenedHours),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomStatsDateDialog(
    initialStart: LocalDate,
    initialEnd: LocalDate,
    onDismiss: () -> Unit,
    onApply: (LocalDate, LocalDate) -> Unit
) {
    val dateRangeState = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialStart.atStartOfDay(ZoneId.of("UTC"))
            .toInstant().toEpochMilli(),
        initialSelectedEndDateMillis = initialEnd.atStartOfDay(ZoneId.of("UTC"))
            .toInstant().toEpochMilli()
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Column(Modifier.fillMaxWidth().padding(8.dp)) {
                DateRangePicker(
                    state = dateRangeState,
                    title = { Text(stringResource(R.string.period_select)) },
                    headline = null,
                    showModeToggle = false,
                    modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
                    TextButton(
                        enabled = dateRangeState.selectedStartDateMillis != null &&
                            dateRangeState.selectedEndDateMillis != null,
                        onClick = {
                            val startMillis = dateRangeState.selectedStartDateMillis
                                ?: return@TextButton
                            val endMillis = dateRangeState.selectedEndDateMillis
                                ?: return@TextButton
                            val start = Instant.ofEpochMilli(startMillis)
                                .atZone(ZoneId.of("UTC")).toLocalDate()
                            val end = Instant.ofEpochMilli(endMillis)
                                .atZone(ZoneId.of("UTC")).toLocalDate()
                            onApply(start, end)
                        }
                    ) {
                        Text(stringResource(R.string.action_apply))
                    }
                }
            }
        }
    }
}

@Composable
private fun formatListeningTime(milliseconds: Long): String {
    val totalMinutes = milliseconds.coerceAtLeast(0L) / 60_000L
    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    return when {
        hours > 0L -> stringResource(R.string.stats_time_hours_minutes, hours, minutes)
        else -> stringResource(R.string.stats_time_minutes, minutes)
    }
}
