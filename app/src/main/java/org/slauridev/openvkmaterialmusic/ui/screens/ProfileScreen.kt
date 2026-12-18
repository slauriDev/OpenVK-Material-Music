@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package org.slauridev.openvkmaterialmusic.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
    var customStart by remember { mutableStateOf<LocalDate?>(null) }
    var customEnd by remember { mutableStateOf<LocalDate?>(null) }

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
            return@LaunchedEffect
        }
        loading = true
        summary = runCatching { repository.getSummary(statsAccount, range) }.getOrNull()
        allTimeSummary = runCatching { repository.getAllTimeSummary(statsAccount) }.getOrNull()
        loading = false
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
                Text("Общая статистика", style = MaterialTheme.typography.titleLarge)
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    val options = listOf(
                        PlaybackStatsPeriod.WEEK to "Неделя",
                        PlaybackStatsPeriod.LAST_30_DAYS to "30 дней",
                        PlaybackStatsPeriod.YEAR to "1 год",
                        PlaybackStatsPeriod.CUSTOM to "Свой"
                    )
                    options.forEachIndexed { index, (value, label) ->
                        SegmentedButton(
                            selected = selectedPeriod == value,
                            onClick = {
                                if (value == PlaybackStatsPeriod.CUSTOM) {
                                    customStart = customRange?.startDate ?: today.minusDays(6)
                                    customEnd = customRange?.endDate ?: today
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
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (selectedPeriod == PlaybackStatsPeriod.CUSTOM && customRange != null)
                                    "${customRange!!.startDate.format(DateTimeFormatter.ofPattern("dd.MM.yy"))} — ${customRange!!.endDate.format(DateTimeFormatter.ofPattern("dd.MM.yy"))}"
                                else "Время прослушивания",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                formatListeningTime(summary?.totalListenedMs ?: 0L),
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
                                modifier = Modifier.fillMaxWidth().height(174.dp)
                            )
                        }
                    }
                }
            }
        }
        item {
            StatsRankingCard(
                title = "Треки",
                emptyText = "Пока нет завершённых прослушиваний",
                tracks = summary?.topTracks.orEmpty()
            )
        }
        item {
            StatsArtistCard(artists = summary?.topArtists.orEmpty())
        }
    }

    if (showDateDialog) {
        CustomStatsDateDialog(
            initialStart = customStart ?: today.minusDays(6),
            initialEnd = customEnd ?: today,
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
            contentDescription = "Аватар профиля",
            modifier = Modifier.size(76.dp).clip(CircleShape)
        )
        Column(Modifier.weight(1f)) {
            Text(
                listOfNotNull(user?.firstName, user?.lastName).joinToString(" ")
                    .ifBlank { "Профиль" },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                user?.let { "OpenVK ID: ${it.id}" } ?: "Аккаунт OpenVK",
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
            Text("Всего прослушано", style = MaterialTheme.typography.labelLarge,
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
                    label = "Треков"
                )
                OverviewMetric(
                    modifier = Modifier.weight(1f),
                    icon = { Icon(Icons.Default.PlaylistPlay, null) },
                    value = if (loading) "…" else playlistCount.toString(),
                    label = "Плейлистов"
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
    modifier: Modifier = Modifier
) {
    if (buckets.isEmpty()) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Text("Нет данных за этот период", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    val primary = MaterialTheme.colorScheme.primary
    val inactive = MaterialTheme.colorScheme.surfaceVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val maxValue = max(1L, buckets.maxOfOrNull { it.listenedMs } ?: 0L).toFloat()
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.Bottom) {
        buckets.forEach { bucket ->
            Column(
                Modifier.weight(1f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Canvas(Modifier.weight(1f).fillMaxWidth()) {
                    val barWidth = size.width * 0.62f
                    val barHeight = (bucket.listenedMs / maxValue * size.height)
                        .coerceAtLeast(if (bucket.listenedMs > 0) 3.dp.toPx() else 0f)
                    drawRoundRect(
                        color = if (bucket.listenedMs > 0L) primary else inactive,
                        topLeft = androidx.compose.ui.geometry.Offset(
                            (size.width - barWidth) / 2f,
                            size.height - barHeight
                        ),
                        size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2f)
                    )
                }
                Spacer(Modifier.height(7.dp))
                Text(
                    bucket.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor,
                    maxLines = 1
                )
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
                        Column(Modifier.weight(1f)) {
                            Text(track.title, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleSmall)
                            Text(track.artist, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            "${track.completedPlays} раз",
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
            Text("Исполнители", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            if (artists.isEmpty()) {
                Text("Пока нет данных о прослушивании исполнителей",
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
                            String.format(Locale.getDefault(), "%.2f ч", artist.listenedHours),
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
    var selectingStart by remember { mutableStateOf(true) }
    var start by remember { mutableStateOf(initialStart) }
    var end by remember { mutableStateOf(initialEnd) }
    val startState = rememberDatePickerState(
        initialSelectedDateMillis = start.atStartOfDay(ZoneId.of("UTC"))
            .toInstant().toEpochMilli()
    )
    val endState = rememberDatePickerState(
        initialSelectedDateMillis = end.atStartOfDay(ZoneId.of("UTC"))
            .toInstant().toEpochMilli()
    )
    val dateState = if (selectingStart) startState else endState
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Выбор периода") },
        text = {
            Column {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectingStart,
                        onClick = { selectingStart = true },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text("Начало") }
                    SegmentedButton(
                        selected = !selectingStart,
                        onClick = { selectingStart = false },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text("Конец") }
                }
                DatePicker(
                    state = dateState,
                    title = null,
                    showModeToggle = false
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val millis = dateState.selectedDateMillis ?: return@TextButton
                val date = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
                if (selectingStart) {
                    start = date
                    selectingStart = false
                } else {
                    end = date
                    val normalizedEnd = if (end.isBefore(start)) start else end
                    end = normalizedEnd
                    onApply(start, normalizedEnd)
                }
            }) {
                Text(if (selectingStart) "Далее" else "Готово")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

private fun formatListeningTime(milliseconds: Long): String {
    val totalMinutes = milliseconds.coerceAtLeast(0L) / 60_000L
    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    return when {
        hours > 0L -> "${hours} ч ${minutes} мин"
        else -> "${minutes} мин"
    }
}
