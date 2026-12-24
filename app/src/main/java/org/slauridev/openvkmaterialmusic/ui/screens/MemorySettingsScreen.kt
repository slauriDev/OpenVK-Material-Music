package org.slauridev.openvkmaterialmusic.ui.screens

import org.slauridev.openvkmaterialmusic.R

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.slauridev.openvkmaterialmusic.data.DownloadManager
import org.slauridev.openvkmaterialmusic.data.MemoryCategory
import org.slauridev.openvkmaterialmusic.data.MemorySnapshot
import org.slauridev.openvkmaterialmusic.data.MemoryStorageScanner
import java.text.DecimalFormat

private val deletableMemoryCategories = setOf("audio", "lyrics", "covers", "cache")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemorySettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val downloadManager = remember(context) { DownloadManager.get(context) }
    var snapshot by remember { mutableStateOf<MemorySnapshot?>(null) }
    var isScanning by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var selectedPaths by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    fun scanStorage() {
        if (isScanning || isDeleting) return
        scope.launch {
            isScanning = true
            snapshot = withContext(Dispatchers.IO) { MemoryStorageScanner.scan(context) }
            selectedPaths = emptySet()
            isScanning = false
        }
    }

    LaunchedEffect(Unit) { scanStorage() }

    val chartBackgroundColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val chartColors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.error,
        MaterialTheme.colorScheme.primaryContainer,
        MaterialTheme.colorScheme.secondaryContainer
    )
    val currentSnapshot = snapshot
    val allFiles = remember(currentSnapshot) {
        currentSnapshot?.categories.orEmpty().flatMap { it.files }
    }
    val selectedFiles = remember(allFiles, selectedPaths) {
        allFiles.filter { it.filePath in selectedPaths && !it.protected }
    }
    val selectedBytes = remember(selectedFiles) {
        selectedFiles.sumOf { it.sizeBytes }
    }
    val sortedFiles = remember(currentSnapshot) {
        currentSnapshot?.categories.orEmpty().flatMap { category ->
            category.files.map { Triple(it, category.id, category.id in deletableMemoryCategories) }
        }.sortedByDescending { it.first.sizeBytes }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.memory_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    IconButton(onClick = ::scanStorage, enabled = !isScanning && !isDeleting) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.action_refresh))
                    }
                }
            )
        },
        bottomBar = {
            if (selectedFiles.isNotEmpty()) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainer, shadowElevation = 4.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.memory_selected_count, selectedFiles.size), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(formatMemorySize(selectedBytes, context), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(onClick = { showDeleteConfirmation = true }, enabled = !isDeleting) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                            Text(stringResource(R.string.action_delete), modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (currentSnapshot == null) {
                item(key = "loading") {
                    Box(
                        Modifier.fillMaxWidth().padding(vertical = 56.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else {
                item(key = "summary") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(Modifier.size(196.dp), contentAlignment = Alignment.Center) {
                                Canvas(Modifier.fillMaxSize().padding(12.dp)) {
                                    val strokeWidth = 22.dp.toPx()
                                    drawArc(
                                        color = chartBackgroundColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(strokeWidth, cap = StrokeCap.Round)
                                    )
                                    if (currentSnapshot.totalBytes > 0L) {
                                        var startAngle = -90f
                                        currentSnapshot.categories.forEachIndexed { index, category ->
                                            val sweep = category.sizeBytes.toFloat() /
                                                currentSnapshot.totalBytes.toFloat() * 360f
                                            if (sweep > 0f) {
                                                drawArc(
                                                    color = chartColors[index % chartColors.size],
                                                    startAngle = startAngle,
                                                    sweepAngle = sweep,
                                                    useCenter = false,
                                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                                )
                                                startAngle += sweep
                                            }
                                        }
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        formatMemorySize(currentSnapshot.totalBytes, context),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        stringResource(R.string.memory_used_by_app),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (isScanning) {
                                Text(
                                    stringResource(R.string.memory_refreshing),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item(key = "categories") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            stringResource(R.string.memory_categories),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        currentSnapshot.categories.forEachIndexed { index, category ->
                            val canDelete = category.id in deletableMemoryCategories &&
                                category.files.isNotEmpty()
                            val isSelected = canDelete &&
                                category.files.all { it.filePath in selectedPaths }
                            MemoryCategoryRow(
                                category = category,
                                color = chartColors[index % chartColors.size],
                                totalBytes = currentSnapshot.totalBytes,
                                selected = isSelected,
                                canSelect = canDelete,
                                onToggle = {
                                    val paths = category.files.map { it.filePath }.toSet()
                                    selectedPaths = if (isSelected) {
                                        selectedPaths - paths
                                    } else {
                                        selectedPaths + paths
                                    }
                                }
                            )
                        }
                    }
                }

                if (sortedFiles.isNotEmpty()) {
                    item(key = "files_header") {
                        Text(
                            stringResource(R.string.memory_files),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    items(
                        items = sortedFiles,
                        key = { (file, _, _) -> file.filePath },
                        contentType = { "memory_file" }
                    ) { (file, categoryId, canDelete) ->
                        val checked = file.filePath in selectedPaths && canDelete
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .clickable(
                                        enabled = canDelete && !file.protected && !isDeleting
                                    ) {
                                        selectedPaths = if (checked) {
                                            selectedPaths - file.filePath
                                        } else {
                                            selectedPaths + file.filePath
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        file.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1
                                    )
                                    Text(
                                        memoryCategoryTitle(categoryId),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        formatMemorySize(file.sizeBytes, context),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (file.protected) {
                                        Text(
                                            stringResource(R.string.memory_protected),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    } else if (!canDelete) {
                                        Text(
                                            stringResource(R.string.memory_read_only),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (canDelete && !file.protected) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = { selected ->
                                            selectedPaths = if (selected) {
                                                selectedPaths + file.filePath
                                            } else {
                                                selectedPaths - file.filePath
                                            }
                                        },
                                        enabled = !isDeleting
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "disclaimer") {
                    Text(
                        stringResource(R.string.memory_info),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { if (!isDeleting) showDeleteConfirmation = false },
            title = { Text(stringResource(R.string.memory_delete_confirm_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.memory_delete_confirmation_body,
                        selectedFiles.size,
                        formatMemorySize(selectedBytes, context),
                        stringResource(R.string.action_irreversible_warning)
                    )
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !isDeleting,
                    onClick = {
                        showDeleteConfirmation = false
                        scope.launch {
                            isDeleting = true
                            val result = runCatching {
                                val deletedCount = downloadManager.deleteMemoryFiles(selectedFiles)
                                val updatedSnapshot = withContext(Dispatchers.IO) {
                                    MemoryStorageScanner.scan(context)
                                }
                                deletedCount to updatedSnapshot
                            }
                            result.onSuccess { (deletedCount, updatedSnapshot) ->
                                selectedPaths = emptySet()
                                snapshot = updatedSnapshot
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.memory_deleted_count, deletedCount),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }.onFailure {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.memory_delete_failed),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            isDeleting = false
                        }
                    }
                ) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = {
                TextButton(enabled = !isDeleting, onClick = { showDeleteConfirmation = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
}

@Composable
private fun memoryCategoryTitle(categoryId: String): String = stringResource(
    when (categoryId) {
        "audio" -> R.string.memory_category_audio
        "lyrics" -> R.string.memory_category_lyrics
        "covers" -> R.string.memory_category_covers
        "download_data" -> R.string.memory_category_download_data
        "stats" -> R.string.memory_category_stats
        "cache" -> R.string.memory_category_cache
        else -> R.string.memory_category_other
    }
)

@Composable
private fun MemoryCategoryRow(
    category: MemoryCategory,
    color: Color,
    totalBytes: Long,
    selected: Boolean,
    canSelect: Boolean,
    onToggle: () -> Unit
) {
    val context = LocalContext.current
    val fraction = if (totalBytes > 0L) category.sizeBytes.toFloat() / totalBytes.toFloat() else 0f
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.then(if (canSelect) Modifier.clickable(onClick = onToggle) else Modifier)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(color))
                Text(memoryCategoryTitle(category.id), modifier = Modifier.weight(1f).padding(start = 10.dp), style = MaterialTheme.typography.bodyMedium)
                Text(formatMemorySize(category.sizeBytes, context), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                if (canSelect) {
                    Checkbox(checked = selected, onCheckedChange = { onToggle() })
                } else if (category.protected) {
                    Text(stringResource(R.string.memory_protected), modifier = Modifier.padding(start = 8.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            Box(
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(6.dp)
                        .clip(CircleShape).background(color)
                )
            }
            if (!canSelect && !category.protected) {
                Text(stringResource(R.string.memory_read_only), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun formatMemorySize(bytes: Long, context: android.content.Context): String {
    if (bytes < 1024L) return "$bytes Б"
    val units = listOf(context.getString(R.string.unit_kb), context.getString(R.string.unit_mb), context.getString(R.string.unit_gb), context.getString(R.string.unit_tb))
    var value = bytes.toDouble()
    var unitIndex = -1
    do {
        value /= 1024.0
        unitIndex++
    } while (value >= 1024.0 && unitIndex < units.lastIndex)
    return "${DecimalFormat("#,##0.##").format(value)} ${units[unitIndex]}"
}
