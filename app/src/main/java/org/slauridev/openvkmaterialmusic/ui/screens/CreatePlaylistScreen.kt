package org.slauridev.openvkmaterialmusic.ui.screens

import org.slauridev.openvkmaterialmusic.R

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.slauridev.openvkmaterialmusic.OpenVkAlbum
import org.slauridev.openvkmaterialmusic.OpenVkApiClient
import org.slauridev.openvkmaterialmusic.OpenVkAudio

@Composable
fun CreatePlaylistScreen(
    tracks: List<OpenVkAudio>,
    isLoadingTracks: Boolean,
    tracksError: String?,
    accessToken: String?,
    instanceUrl: String?,
    userId: Long,
    onCreated: (OpenVkAlbum) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var selectedTrackKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isCreating by remember { mutableStateOf(false) }
    var creationError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val filteredTracks = remember(tracks, query) {
        if (query.isBlank()) tracks
        else tracks.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.artist.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.playlist_new_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold
        )

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it.take(125)
                creationError = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.playlist_name)) },
            placeholder = { Text(stringResource(R.string.playlist_name_placeholder)) },
            singleLine = true,
            shape = RoundedCornerShape(24.dp)
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it.take(2045) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.playlist_description)) },
            placeholder = { Text(stringResource(R.string.optional)) },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(24.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.playlist_add_tracks),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.playlist_selected_count, selectedTrackKeys.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.playlist_search_library)) },
            singleLine = true,
            shape = RoundedCornerShape(24.dp)
        )

        when {
            isLoadingTracks -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator()
                }
            }

            tracks.isEmpty() -> {
                Text(
                    text = tracksError ?: stringResource(R.string.playlist_library_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.weight(1f))
            }

            filteredTracks.isEmpty() -> {
                Text(
                    text = stringResource(R.string.search_no_results),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(
                        items = filteredTracks,
                        key = { "${it.ownerId}_${it.id}" }
                    ) { track ->
                        val key = "${track.ownerId}_${track.id}"
                        val checked = key in selectedTrackKeys

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedTrackKeys = if (checked) {
                                        selectedTrackKeys - key
                                    } else {
                                        selectedTrackKeys + key
                                    }
                                },
                            shape = RoundedCornerShape(18.dp),
                            color = if (checked) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 8.dp
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { selected ->
                                        selectedTrackKeys = if (selected) {
                                            selectedTrackKeys + key
                                        } else {
                                            selectedTrackKeys - key
                                        }
                                    }
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 8.dp)
                                ) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = track.artist,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (creationError != null) {
            Text(
                text = creationError.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Button(
            onClick = {
                val token = accessToken
                val url = instanceUrl
                if (token.isNullOrBlank() || url.isNullOrBlank()) {
                    creationError = context.getString(R.string.error_login_required)
                    return@Button
                }
                if (title.isBlank()) {
                    creationError = context.getString(R.string.error_playlist_title_required)
                    return@Button
                }
                if (selectedTrackKeys.isEmpty()) {
                    creationError = context.getString(R.string.error_playlist_track_required)
                    return@Button
                }

                val selectedTracks = tracks.filter {
                    "${it.ownerId}_${it.id}" in selectedTrackKeys
                }
                isCreating = true
                creationError = null
                scope.launch {
                    try {
                        val api = OpenVkApiClient(url)
                        val created = api.createAudioAlbum(
                            accessToken = token,
                            title = title.trim(),
                            description = description.trim().takeIf { it.isNotEmpty() }
                        )
                        created.onSuccess { albumId ->
                            val moved = api.moveAudioToAlbum(
                                accessToken = token,
                                albumId = albumId,
                                audioIds = selectedTracks
                            )
                            moved.onSuccess {
                                onCreated(
                                    OpenVkAlbum(
                                        id = albumId,
                                        ownerId = userId,
                                        title = title.trim(),
                                        artist = "",
                                        coverUrl = null,
                                        description = description.trim().takeIf { it.isNotEmpty() }
                                    )
                                )
                            }.onFailure { error ->
                                creationError = context.getString(R.string.error_playlist_created_tracks_failed, error.message.orEmpty())
                            }
                        }.onFailure { error ->
                            creationError = error.message ?: context.getString(R.string.error_playlist_create_failed)
                        }
                    } catch (error: Exception) {
                        creationError = error.message ?: context.getString(R.string.error_playlist_create_exception)
                    } finally {
                        isCreating = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isCreating && !isLoadingTracks
        ) {
            if (isCreating) {
                CircularProgressIndicator(
                    modifier = Modifier.height(18.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(stringResource(R.string.playlist_create))
            }
        }
    }
}
