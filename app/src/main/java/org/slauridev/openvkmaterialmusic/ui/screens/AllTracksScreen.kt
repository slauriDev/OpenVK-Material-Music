@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class
)

package org.slauridev.openvkmaterialmusic.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DockedSearchBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import org.slauridev.openvkmaterialmusic.OpenVkAudio
import org.slauridev.openvkmaterialmusic.R

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PlaylistScreen(
    album: OpenVkAlbum,
    accessToken: String? = null,
    instanceUrl: String? = null,
    currentUserId: Long = 0L,
    onAlbumUpdated: (OpenVkAlbum) -> Unit = {},
    onAlbumDeleted: () -> Unit = {},
    tracks: List<OpenVkAudio>,
    isLoading: Boolean,
    error: String?,
    currentMediaId: String?,
    playerIsPlaying: Boolean,
    controller: MediaController?,
    onPlay: (List<OpenVkAudio>) -> Unit,
    onShuffle: (List<OpenVkAudio>) -> Unit,
    onDisableShuffle: () -> Unit,
    onTrackClick: (List<OpenVkAudio>, OpenVkAudio) -> Unit,
    onTrackMenu: (OpenVkAudio) -> Unit = {},
    onDownloadTrack: (OpenVkAudio) -> Unit = {},
    isArtist: Boolean = false,
    onBack: (() -> Unit)? = null,
    downloadSnapshotTracks: List<OpenVkAudio> = tracks
) {
    var sortMode by rememberSaveable(album.id, album.ownerId, album.title) {
        mutableStateOf(PlaylistSortMode.ORDER)
    }
    var showSortSheet by rememberSaveable {
        mutableStateOf(false)
    }
    var shuffleEnabled by remember(controller) {
        mutableStateOf(controller?.shuffleModeEnabled == true)
    }

    DisposableEffect(controller) {
        val listener = object : Player.Listener {
            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                shuffleEnabled = shuffleModeEnabled
            }
        }
        controller?.addListener(listener)
        onDispose {
            controller?.removeListener(listener)
        }
    }

    val sortedTracks = remember(tracks, sortMode) {
        when (sortMode) {
            PlaylistSortMode.ORDER -> tracks
            PlaylistSortMode.DURATION -> tracks.sortedBy { it.duration }
            PlaylistSortMode.TITLE -> tracks.sortedWith(
                compareBy<OpenVkAudio> { it.title.lowercase() }
                    .thenBy { it.artist.lowercase() }
            )
        }
    }

    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val downloadManager = remember(context) { DownloadManager.get(context) }
    val downloadHistory by downloadManager.history.collectAsState()
    val playlistInstanceKey = remember(instanceUrl) {
        instanceUrl?.takeIf { it.isNotBlank() }?.let {
            DownloadStorage(context).instanceKey(it)
        }
    }
    val downloadedTrackKeys = remember(downloadHistory, playlistInstanceKey) {
        if (playlistInstanceKey == null) emptySet()
        else downloadHistory
            .filter { it.instanceKey == playlistInstanceKey }
            .map { "${it.ownerId}_${it.audioId}" }
            .toSet()
    }
    val offlineModeEnabled by OfflineModeManager.enabled.collectAsState()
    val canDownloadAllTracks = downloadSnapshotTracks.any { !it.url.isNullOrBlank() } &&
        !isLoading &&
        !instanceUrl.isNullOrBlank() &&
        !offlineModeEnabled &&
        (isArtist || album.id >= 0L || album.id == PODCASTS_PLAYLIST_ID)
    val canManageAlbum = !isArtist &&
        album.id > 0L &&
        currentUserId > 0L &&
        album.ownerId == currentUserId
    var shownAlbum by remember(album.id, album.ownerId) {
        mutableStateOf(album)
    }
    var showAlbumMenu by remember { mutableStateOf(false) }
    var showEditAlbumDialog by remember { mutableStateOf(false) }
    var showDeleteAlbumDialog by remember { mutableStateOf(false) }
    val editedTitleFieldState = key(album.id) {
        rememberTextFieldState(initialText = album.title)
    }
    val editedDescriptionFieldState = key(album.id) {
        rememberTextFieldState(initialText = album.description.orEmpty())
    }
    var showAlbumSubmenu by remember { mutableStateOf(false) }
    val albumMenuItemInteractionSource = remember { MutableInteractionSource() }
    val albumMenuItemHovered by albumMenuItemInteractionSource.collectIsHoveredAsState()
    var isSavingAlbum by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            top = 14.dp,
            end = 20.dp,
            bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (onBack != null) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.main_21)
                        )
                    }
                    Text(
                        text = if (isArtist) stringResource(R.string.main_118) else stringResource(R.string.main_115),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }

        if (canManageAlbum) {
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                        IconButton(onClick = { showAlbumMenu = true }) {
                            Icon(
                                Icons.Default.MoreHoriz,
                                contentDescription = stringResource(R.string.main_124)
                            )
                        }
                        DropdownMenuPopup(
                            expanded = showAlbumMenu,
                            onDismissRequest = {
                                showAlbumMenu = false
                                showAlbumSubmenu = false
                            }
                        ) {
                            DropdownMenuGroup(
                                shapes = MenuDefaults.groupShape(0, 1),
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                Box {
                                    DropdownMenuItem(
                                        interactionSource = albumMenuItemInteractionSource,
                                        shape = MaterialTheme.shapes.medium,
