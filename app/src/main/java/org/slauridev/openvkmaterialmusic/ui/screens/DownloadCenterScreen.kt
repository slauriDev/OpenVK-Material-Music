package org.slauridev.openvkmaterialmusic.ui.screens

import org.slauridev.openvkmaterialmusic.R

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.saveable.rememberSaveable
import android.widget.Toast
import androidx.media3.session.MediaController
import org.slauridev.openvkmaterialmusic.player.playDownloadedTracks
import coil3.compose.AsyncImage
import org.slauridev.openvkmaterialmusic.data.DownloadManager
import org.slauridev.openvkmaterialmusic.data.DownloadHistoryEntry
import org.slauridev.openvkmaterialmusic.data.DownloadQueueItem
import org.slauridev.openvkmaterialmusic.data.DownloadStatus
import org.slauridev.openvkmaterialmusic.data.DownloadStorage
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadCenterScreen(
    onBack: () -> Unit,
    controller: MediaController?
) {
    val context = LocalContext.current
    val manager = remember(context) { DownloadManager.get(context) }

    val queue by manager.queue.collectAsState()
    val history by manager.history.collectAsState()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.downloads_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(stringResource(R.string.downloads_queue_tab, queue.size)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(stringResource(R.string.downloads_history_tab, history.size)) }
                )
            }

            when (selectedTab) {
                0 -> DownloadQueueContent(
                    queue = queue,
                    onPause = manager::pause,
                    onResume = manager::resume,
                    onCancel = manager::cancel,
                    onRetry = manager::retry
                )

                1 -> DownloadHistoryContent(
                    history = history,
                    onPlay = { entry ->
                        val activeController = controller
                        when {
                            activeController == null -> {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.downloads_player_connecting),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            !activeController.playDownloadedTracks(
                                context,
                                history,
                                entry
                            ) -> {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.downloads_local_files_not_found),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    onDelete = { entry -> manager.deleteDownloaded(entry.key) }
                )
            }
        }
    }
}

@Composable
private fun DownloadQueueContent(
    queue: List<DownloadQueueItem>,
    onPause: (String) -> Unit,
    onResume: (String) -> Unit,
    onCancel: (String) -> Unit,
    onRetry: (String) -> Unit
) {
    if (queue.isEmpty()) {
        EmptyDownloadsMessage(
            icon = Icons.Default.Download,
            title = stringResource(R.string.downloads_queue_empty),
            description = stringResource(R.string.downloads_queue_empty_description)
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(queue, key = { it.key }) { item ->
            DownloadQueueRow(
                item = item,
                onPause = { onPause(item.key) },
                onResume = { onResume(item.key) },
                onCancel = { onCancel(item.key) },
                onRetry = { onRetry(item.key) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DownloadQueueRow(
    item: DownloadQueueItem,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainer
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AsyncImage(
                    model = item.track.coverUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(13.dp))
                )

                Column(Modifier.weight(1f)) {
                    Text(
                        item.track.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        item.track.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        when (item.status) {
                            DownloadStatus.QUEUED -> stringResource(R.string.download_status_queued)
                            DownloadStatus.DOWNLOADING -> stringResource(R.string.download_status_downloading)
                            DownloadStatus.PAUSED -> stringResource(R.string.download_status_paused)
                            DownloadStatus.FAILED -> item.error ?: stringResource(R.string.download_status_failed)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (item.status == DownloadStatus.FAILED) {
                            colors.error
                        } else {
                            colors.onSurfaceVariant
                        }
                    )
                }

                when (item.status) {
                    DownloadStatus.DOWNLOADING -> {
                        IconButton(onClick = onPause) {
                            Icon(Icons.Default.Pause, contentDescription = stringResource(R.string.action_pause))
                        }
                    }

                    DownloadStatus.QUEUED,
                    DownloadStatus.PAUSED -> {
                        IconButton(
                            onClick = onResume,
                            enabled = item.status == DownloadStatus.PAUSED
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = stringResource(R.string.action_resume))
                        }
                    }

                    DownloadStatus.FAILED -> {
                        IconButton(onClick = onRetry) {
                            Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.action_retry))
                        }
                    }
                }

                IconButton(onClick = onCancel) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.action_remove_from_queue))
                }
            }

            when (item.status) {
                DownloadStatus.DOWNLOADING -> {
                    LinearWavyProgressIndicator(
                        progress = { item.progress },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        if (item.totalBytes > 0L) {
                            "${formatDownloadSize(item.downloadedBytes, context)} / ${formatDownloadSize(item.totalBytes, context)}"
                        } else {
                            formatDownloadSize(item.downloadedBytes, context)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }

                DownloadStatus.QUEUED -> {
                    LinearWavyProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                else -> Unit
            }
        }
    }
}

@Composable
private fun DownloadHistoryContent(
    history: List<DownloadHistoryEntry>,
    onPlay: (DownloadHistoryEntry) -> Unit,
    onDelete: (DownloadHistoryEntry) -> Unit
) {
    if (history.isEmpty()) {
        EmptyDownloadsMessage(
            icon = Icons.Default.Download,
            title = stringResource(R.string.downloads_history_empty),
            description = stringResource(R.string.downloads_history_empty_description)
        )
        return
    }

    val zone = remember { ZoneId.systemDefault() }
    val today = LocalDate.now(zone)
    val yesterday = today.minusDays(1)

    val grouped = remember(history, today) {
        history.sortedByDescending { it.downloadedAt }
            .groupBy {
                Instant.ofEpochMilli(it.downloadedAt)
                    .atZone(zone)
                    .toLocalDate()
            }
            .toList()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        grouped.forEach { (date, entries) ->
            item(key = "date_$date") {
                Text(
                    when (date) {
                        today -> stringResource(R.string.date_today)
                        yesterday -> stringResource(R.string.date_yesterday)
                        else -> date.format(
                            DateTimeFormatter.ofPattern("d MMMM", Locale("ru"))
                        )
                    },
                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            items(entries, key = { it.key }) { entry ->
                DownloadHistoryRow(
                    entry = entry,
                    onPlay = { onPlay(entry) },
                    onDelete = { onDelete(entry) }
                )
            }
        }
    }
}

@Composable
private fun DownloadHistoryRow(
    entry: DownloadHistoryEntry,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val localCover = remember(context, entry.key) {
        DownloadStorage(context).coverFile(
            entry.instanceKey,
            entry.ownerId,
            entry.audioId
        ).takeIf { it.isFile }
    }

    val time = remember(entry.downloadedAt) {
        Instant.ofEpochMilli(entry.downloadedAt)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("HH:mm"))
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = localCover ?: entry.coverUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Column(Modifier.weight(1f)) {
                Text(
                    entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    entry.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "$time · ${formatDownloadSize(entry.fileSize, context)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onPlay) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = stringResource(R.string.action_play)
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = stringResource(R.string.action_delete_download),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptyDownloadsMessage(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(52.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatDownloadSize(bytes: Long, context: android.content.Context): String {
    if (bytes < 1024L) return "$bytes ${context.getString(R.string.unit_b)}"

    val kb = bytes / 1024.0
    if (kb < 1024.0) return "%.1f %s".format(Locale.ROOT, kb, context.getString(R.string.unit_kb))

    val mb = kb / 1024.0
    if (mb < 1024.0) return "%.1f %s".format(Locale.ROOT, mb, context.getString(R.string.unit_mb))

    return "%.2f %s".format(Locale.ROOT, mb / 1024.0, context.getString(R.string.unit_gb))
}
