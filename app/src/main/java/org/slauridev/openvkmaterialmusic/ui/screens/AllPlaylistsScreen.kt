package org.slauridev.openvkmaterialmusic.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import org.slauridev.openvkmaterialmusic.R

import org.slauridev.openvkmaterialmusic.OpenVkAlbum

@Composable
internal fun AllPlaylistsScreen(
    albums: List<OpenVkAlbum>,
    isLoading: Boolean,
    hasMore: Boolean,
    error: String?,
    onAlbumClick: (OpenVkAlbum) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (albums.isEmpty() && isLoading) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        if (albums.isEmpty() && !isLoading) {
            item {
                Text(
                    text = error ?: stringResource(R.string.main_113),
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(albums, key = { "${it.ownerId}_${it.id}" }) { album ->
            SearchCollectionRow(
                title = album.title.ifBlank { stringResource(R.string.main_114) },
                subtitle = album.artist.ifBlank { stringResource(R.string.main_115) },
                coverUrl = album.coverUrl,
                circular = false,
                onClick = { onAlbumClick(album) }
            )
        }

        if (isLoading && albums.isNotEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        if (!hasMore && albums.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.main_116),
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        if (error != null && albums.isNotEmpty()) {
            item {
                Text(
                    text = error,
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
