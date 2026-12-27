package org.slauridev.openvkmaterialmusic.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import android.widget.Toast
import kotlinx.coroutines.launch
import org.slauridev.openvkmaterialmusic.R
import org.slauridev.openvkmaterialmusic.data.PodcastSettings
import org.slauridev.openvkmaterialmusic.data.PodcastSettingsManager
import org.slauridev.openvkmaterialmusic.data.PodcastSource
import org.slauridev.openvkmaterialmusic.data.PodcastSourceParser
import org.slauridev.openvkmaterialmusic.data.PodcastSourceType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PodcastSettingsScreen(
    instanceUrl: String?,
    userId: Long,
    onBack: () -> Unit,
    onSettingsChanged: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var settings by remember(instanceUrl, userId) {
        mutableStateOf(PodcastSettings())
    }
    var link by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var addError by remember { mutableStateOf<String?>(null) }

    val accountReady = !instanceUrl.isNullOrBlank() && userId > 0L

    LaunchedEffect(instanceUrl, userId) {
        isLoading = true

        if (accountReady) {
            settings = runCatching {
                PodcastSettingsManager.load(
                    context = context,
                    instanceUrl = instanceUrl!!,
                    userId = userId
                )
            }.getOrElse {
                Toast.makeText(
                    context,
                    it.localizedMessage ?: context.getString(R.string.podcasts_save_error),
                    Toast.LENGTH_LONG
                ).show()
                PodcastSettings()
            }
        }

        isLoading = false
    }

    fun persist(updated: PodcastSettings) {
        settings = updated

        val host = instanceUrl ?: return
        if (userId <= 0L) return

        scope.launch {
            runCatching {
                PodcastSettingsManager.save(
                    context = context,
                    instanceUrl = host,
                    userId = userId,
                    settings = updated
                )
            }.onSuccess {
                onSettingsChanged()
            }.onFailure {
                Toast.makeText(
                    context,
                    it.localizedMessage ?: context.getString(R.string.podcasts_save_error),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun sourceTitle(source: PodcastSource): String {
        return when (source.type) {
            PodcastSourceType.USER ->
                context.getString(
                    R.string.podcasts_source_profile,
                    source.ownerId
                )

            PodcastSourceType.COMMUNITY ->
                context.getString(
                    R.string.podcasts_source_community,
                    -source.ownerId
                )

            PodcastSourceType.PLAYLIST ->
                context.getString(
                    R.string.podcasts_source_playlist,
                    source.albumId ?: 0L
                )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.podcasts_settings_title))
                },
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                stringResource(R.string.podcasts_settings_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else if (!accountReady) {
                Text(
                    stringResource(R.string.podcasts_account_unavailable),
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                Card {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                stringResource(R.string.podcasts_enabled),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                stringResource(R.string.podcasts_enabled_description),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Switch(
                            checked = settings.enabled,
                            onCheckedChange = {
                                persist(settings.copy(enabled = it))
                            }
                        )
                    }
                }

                Text(
                    stringResource(R.string.podcasts_add_source),
                    style = MaterialTheme.typography.titleMedium
                )

                OutlinedTextField(
                    value = link,
                    onValueChange = {
                        link = it
                        addError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = {
                        Text(stringResource(R.string.podcasts_link_hint))
                    },
                    placeholder = {
                        Text("https://openvk.org/audios31296")
                    },
                    isError = addError != null
                )

                if (addError != null) {
                    Text(
                        addError.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = {
                        val host = instanceUrl ?: return@Button

                        val parsed = PodcastSourceParser.parse(
                            rawUrl = link,
                            expectedInstanceUrl = host
                        )

                        parsed.onSuccess { parsedSource ->
                            if (
                                settings.sources.any {
                                    it.sourceKey == parsedSource.sourceKey
                                }
                            ) {
                                addError = context.getString(
                                    R.string.podcasts_duplicate
                                )
                            } else {
                                val updated = settings.copy(
                                    sources = settings.sources + parsedSource
                                )
                                persist(updated)
                                link = ""
                                addError = null
                            }
                        }.onFailure {
                            addError = it.localizedMessage
                                ?: context.getString(R.string.podcasts_invalid_link)
                        }
                    },
                    enabled = link.isNotBlank()
                ) {
                    Icon(Icons.Default.QueueMusic, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.podcasts_add))
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    stringResource(R.string.podcasts_sources),
                    style = MaterialTheme.typography.titleMedium
                )

                if (settings.sources.isEmpty()) {
                    Text(
                        stringResource(R.string.podcasts_empty_sources),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                settings.sources.forEach { source ->
                    Card {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    sourceTitle(source),
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    source.instanceUrl,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Switch(
                                checked = source.enabled,
                                onCheckedChange = { enabled ->
                                    persist(
                                        settings.copy(
                                            sources = settings.sources.map {
                                                if (it.sourceKey == source.sourceKey) {
                                                    it.copy(enabled = enabled)
                                                } else {
                                                    it
                                                }
                                            }
                                        )
                                    )
                                }
                            )

                            IconButton(
                                onClick = {
                                    persist(
                                        settings.copy(
                                            sources = settings.sources.filterNot {
                                                it.sourceKey == source.sourceKey
                                            }
                                        )
                                    )
                                }
                            ) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = stringResource(R.string.action_delete)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
