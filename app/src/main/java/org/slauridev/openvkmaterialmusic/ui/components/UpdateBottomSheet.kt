package org.slauridev.openvkmaterialmusic.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.slauridev.openvkmaterialmusic.data.UpdateInfo
import org.slauridev.openvkmaterialmusic.data.UpdateManager
import org.slauridev.openvkmaterialmusic.data.UpdateSources

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateBottomSheet(
    update: UpdateInfo,
    onDismiss: () -> Unit,
    onSkipVersion: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var menuExpanded by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    fun openExternal(url: String) {
        try {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(url)
                )
            )
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Не удалось открыть ссылку",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun downloadUpdate() {
        if (isDownloading) return

        scope.launch {
            isDownloading = true

            try {
                UpdateManager.downloadAndInstall(context, update)
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    e.message ?: "Не удалось скачать обновление",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                isDownloading = false
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Доступно обновление",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "${update.versionName} · (${update.commitSha})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Что нового",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = update.changelog.ifBlank {
                        "Описание изменений отсутствует."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = { downloadUpdate() },
                    enabled = !isDownloading,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(
                        topStart = 50.dp,
                        bottomStart = 50.dp,
                        topEnd = 4.dp,
                        bottomEnd = 4.dp
                    )
                ) {
                    if (isDownloading) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .height(18.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Скачивание…",
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    } else {
                        Text("Скачать")
                    }
                }

                IconButton(
                    onClick = { menuExpanded = true },
                    enabled = !isDownloading
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Другие источники"
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("GitHub Releases") },
                        onClick = {
                            menuExpanded = false
                            downloadUpdate()
                        }
                    )

                    HorizontalDivider()

                    DropdownMenuItem(
                        text = { Text("Telegram") },
                        onClick = {
                            menuExpanded = false
                            openExternal(UpdateSources.TELEGRAM)
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("4PDA") },
                        onClick = {
                            menuExpanded = false
                            openExternal(UpdateSources.FOUR_PDA)
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("Appteka") },
                        onClick = {
                            menuExpanded = false
                            openExternal(UpdateSources.APPTEKA)
                        }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onSkipVersion
                ) {
                    Text("Пропустить эту версию")
                }

                TextButton(
                    onClick = onDismiss
                ) {
                    Text("Позже")
                }
            }
        }
    }
}
