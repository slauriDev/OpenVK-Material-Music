package org.slauridev.openvkmaterialmusic.ui.screens

import org.slauridev.openvkmaterialmusic.R

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Upload
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import android.app.Activity
import android.content.Intent
import kotlinx.coroutines.launch
import org.slauridev.openvkmaterialmusic.data.AppBackupManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtherSettingsScreen(
    onBack: () -> Unit,
    onLanguageClick: () -> Unit,
    onMemoryClick: () -> Unit,
    onIconClick: () -> Unit,
    onPodcastsClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingImportUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var isImporting by remember { mutableStateOf(false) }
    var showRestartDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching { AppBackupManager.export(context, uri) }
                    .onSuccess {
                        Toast.makeText(context, context.getString(R.string.backup_export_success), Toast.LENGTH_LONG).show()
                    }
                    .onFailure {
                        Toast.makeText(
                            context,
                            context.getString(R.string.backup_export_failure, it.localizedMessage ?: context.getString(R.string.error_unknown)),
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        pendingImportUri = uri
    }

    if (showRestartDialog) {
        AlertDialog(
            onDismissRequest = { showRestartDialog = false },
            title = { Text(stringResource(R.string.restart_confirm_title)) },
            text = { Text(stringResource(R.string.restart_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRestartDialog = false
                        val launchIntent = context.packageManager
                            .getLaunchIntentForPackage(context.packageName)
                            ?.apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            }
                        if (launchIntent != null) {
                            context.startActivity(launchIntent)
                            (context as? Activity)?.finish()
                        } else {
                            Toast.makeText(
                                context,
                                context.getString(R.string.restart_failed),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                ) { Text(stringResource(R.string.action_restart)) }
            },
            dismissButton = {
                TextButton(onClick = { showRestartDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (pendingImportUri != null) {
        AlertDialog(
            onDismissRequest = { if (!isImporting) pendingImportUri = null },
            title = { Text(stringResource(R.string.backup_import_confirm_title)) },
            text = {
                Text(
                    stringResource(R.string.backup_import_confirmation_message)
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !isImporting,
                    onClick = {
                        val uri = pendingImportUri ?: return@TextButton
                        isImporting = true
                        scope.launch {
                            runCatching { AppBackupManager.restore(context, uri) }
                                .onSuccess { count ->
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.backup_import_success, count),
                                        Toast.LENGTH_LONG
                                    ).show()
                                    pendingImportUri = null
                                }
                                .onFailure {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.backup_import_failure, it.localizedMessage ?: context.getString(R.string.error_unknown)),
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            isImporting = false
                        }
                    }
                ) { Text(if (isImporting) stringResource(R.string.backup_importing) else stringResource(R.string.backup_import)) }
            },
            dismissButton = {
                TextButton(
                    enabled = !isImporting,
                    onClick = { pendingImportUri = null }
                ) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_other)) },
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
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SettingsGroup(title = stringResource(R.string.settings_app)) {
                SettingsPlaceholderItem(
                    title = stringResource(R.string.settings_app_icon),
                    description = stringResource(R.string.settings_app_icon_description),
                    icon = { Icon(Icons.Default.Apps, contentDescription = null) },
                    onClick = onIconClick
                )
                SettingsPlaceholderItem(
                    title = stringResource(R.string.settings_language),
                    description = stringResource(R.string.settings_language_description),
                    icon = { Icon(Icons.Default.Language, contentDescription = null) },
                    onClick = onLanguageClick
                )
                SettingsPlaceholderItem(
                    title = stringResource(R.string.settings_memory),
                    description = stringResource(R.string.settings_memory_description),
                    icon = { Icon(Icons.Default.Storage, contentDescription = null) },
                    onClick = onMemoryClick
                )
            }

            SettingsGroup(title = stringResource(R.string.podcasts_title)) {
                SettingsPlaceholderItem(
                    title = stringResource(R.string.podcasts_settings_title),
                    description = stringResource(R.string.podcasts_settings_description),
                    icon = {
                        Icon(Icons.Default.QueueMusic, contentDescription = null)
                    },
                    onClick = onPodcastsClick
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.settings_import_export),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsActionButton(
                        title = stringResource(R.string.backup_import),
                        icon = { Icon(Icons.Default.Download, contentDescription = null) },
                        modifier = Modifier.weight(1f),
                        onClick = { importLauncher.launch(arrayOf("*/*")) }
                    )
                    SettingsActionButton(
                        title = stringResource(R.string.backup_export),
                        icon = { Icon(Icons.Default.Upload, contentDescription = null) },
                        modifier = Modifier.weight(1f),
                        onClick = { exportLauncher.launch("OpenVK-Material-Music-backup.ovmb") }
                    )
                }
            }

            SettingsGroup(title = stringResource(R.string.settings_other)) {
                SettingsPlaceholderItem(
                    title = stringResource(R.string.settings_restart_app),
                    description = stringResource(R.string.restart_description),
                    icon = { Icon(Icons.Default.Refresh, contentDescription = null) },
                    onClick = { showRestartDialog = true }
                )
            }
        }
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            content()
        }
    }
}

@Composable
private fun SettingsPlaceholderItem(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = onClick != null) { onClick?.invoke() }
                .padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            icon()
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsActionButton(
    title: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()
            Text(
                title,
                modifier = Modifier.padding(start = 8.dp),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
