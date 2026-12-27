@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class
)

package org.slauridev.openvkmaterialmusic.ui.screens

import org.slauridev.openvkmaterialmusic.data.DownloadManager
import org.slauridev.openvkmaterialmusic.data.DownloadHistoryEntry
import org.slauridev.openvkmaterialmusic.data.DownloadStorage
import org.slauridev.openvkmaterialmusic.data.DownloadStatus
import org.slauridev.openvkmaterialmusic.data.OfflineModeManager
import android.app.Activity
import android.graphics.Shader
import android.os.Build
import android.content.Intent
import android.net.Uri
import android.widget.Toast

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

import androidx.compose.foundation.border
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder

import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Star

import androidx.compose.material3.*
import androidx.compose.material3.DockedSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState

import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.compose.ui.window.PopupProperties
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.material.icons.automirrored.filled.ArrowRight

import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

import coil3.compose.AsyncImage

import java.time.LocalTime
import java.net.URL
import java.net.URLDecoder

import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import org.slauridev.openvkmaterialmusic.OpenVkAlbum
import org.slauridev.openvkmaterialmusic.OpenVkArtist
import org.slauridev.openvkmaterialmusic.OpenVkApiClient
import org.slauridev.openvkmaterialmusic.OpenVkAudio
import org.slauridev.openvkmaterialmusic.OpenVkUser
import org.slauridev.openvkmaterialmusic.R

import org.slauridev.openvkmaterialmusic.data.SavedAccount
import org.slauridev.openvkmaterialmusic.data.SessionManager
import org.slauridev.openvkmaterialmusic.data.PlaybackStatsAccount
import org.slauridev.openvkmaterialmusic.data.PlaybackStatsAccountContext
import org.slauridev.openvkmaterialmusic.data.PlayerSettings
import org.slauridev.openvkmaterialmusic.data.PlayerSettingsManager
import org.slauridev.openvkmaterialmusic.data.AppearanceSettings
import org.slauridev.openvkmaterialmusic.data.AppearanceSettingsManager
import org.slauridev.openvkmaterialmusic.player.PlaybackStateStore

import org.slauridev.openvkmaterialmusic.ui.components.UserAvatar
import android.content.ComponentName

import androidx.core.content.ContextCompat

import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken

import org.slauridev.openvkmaterialmusic.player.PlaybackService
import org.slauridev.openvkmaterialmusic.player.CoverSearchManager
import org.slauridev.openvkmaterialmusic.player.toMediaItem
import org.slauridev.openvkmaterialmusic.player.playTracks
import org.slauridev.openvkmaterialmusic.player.playDownloadedTracks

import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween

import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

import androidx.media3.common.Player

import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun PlaylistScreen(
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
                                        text = { Text(stringResource(R.string.main_124)) },
                                        trailingContent = {
                                            Icon(
                                                Icons.AutoMirrored.Filled.ArrowRight,
                                                contentDescription = null,
                                                modifier = Modifier.size(MenuDefaults.TrailingIconSize)
                                            )
                                        },
                                        onClick = {
                                            showAlbumSubmenu = !showAlbumSubmenu
                                        }
                                    )
                                    DropdownMenuPopup(
                                        popupPositionProvider =
                                            MenuDefaults.rememberDropdownMenuPopupPositionProvider(
                                                MenuAnchorPosition.End
                                            ),
                                        expanded = showAlbumSubmenu || albumMenuItemHovered,
                                        onDismissRequest = { showAlbumSubmenu = false },
                                        properties = PopupProperties(focusable = false)
                                    ) {
                                        DropdownMenuGroup(
                                            shapes = MenuDefaults.groupShape(0, 1),
                                            interactionSource = remember { MutableInteractionSource() }
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text(stringResource(R.string.main_125)) },
                                                onClick = {
                                                    showAlbumMenu = false
                                                    showAlbumSubmenu = false
                                                    editedTitleFieldState.setTextAndPlaceCursorAtEnd(shownAlbum.title)
                                                    editedDescriptionFieldState.setTextAndPlaceCursorAtEnd(
                                                        shownAlbum.description.orEmpty()
                                                    )
                                                    showEditAlbumDialog = true
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text(stringResource(R.string.main_126)) },
                                                onClick = {
                                                    showAlbumMenu = false
                                                    showAlbumSubmenu = false
                                                    showDeleteAlbumDialog = true
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TrackCover(
                    imageUrl = shownAlbum.coverUrl,
                    size = 184.dp,
                    shape = if (isArtist) CircleShape else RoundedCornerShape(24.dp),
                    fallbackIcon = if (isArtist) Icons.Default.Person else Icons.Default.LibraryMusic
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = shownAlbum.title.ifBlank { stringResource(R.string.main_114) },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (!isArtist && shownAlbum.artist.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = shownAlbum.artist,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(5.dp))

                Text(
                    text = if (tracks.isEmpty()) {
                        if (isLoading) stringResource(R.string.main_127) else stringResource(R.string.main_115)
                    } else {
                        stringResource(R.string.main_album_tracks_duration, tracks.size, formatAudioDuration(tracks.sumOf { it.duration }))
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { showSortSheet = true },
                    modifier = Modifier.size(48.dp)
                ) {
                    FilterLinesIcon(color = colors.onSurface)
                }

                IconButton(
                    onClick = {
                        val host = instanceUrl
                        if (host.isNullOrBlank()) {
                            Toast.makeText(context, context.getString(R.string.main_129), Toast.LENGTH_SHORT).show()
                            return@IconButton
                        }

                        if (!isArtist && album.id > 0L) {
                            downloadManager.savePlaylistSnapshot(album, downloadSnapshotTracks, host)
                        }

                        var addedCount = 0
                        var skippedCount = 0
                        downloadSnapshotTracks.forEach { track ->
                            if (downloadManager.enqueue(track, host)) {
                                addedCount++
                            } else {
                                skippedCount++
                            }
                        }

                        val message = when {
                            addedCount == 0 && skippedCount > 0 ->
                                context.getString(R.string.main_130)
                            skippedCount > 0 ->
                                context.getString(R.string.main_download_summary, addedCount, skippedCount)
                            else ->
                                context.getString(R.string.main_download_queued_count, addedCount)
                        }
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    },
                    enabled = canDownloadAllTracks,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = stringResource(R.string.main_133),
                        tint = if (canDownloadAllTracks) {
                            colors.onSurface
                        } else {
                            colors.onSurfaceVariant.copy(alpha = 0.38f)
                        },
                        modifier = Modifier.size(23.dp)
                    )
                }

                Spacer(Modifier.weight(1f))

                IconButton(
                    onClick = {
                        if (shuffleEnabled) {
                            onDisableShuffle()
                        } else {
                            onShuffle(sortedTracks)
                        }
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = if (shuffleEnabled) {
                            stringResource(R.string.main_134)
                        } else {
                            stringResource(R.string.main_135)
                        },
                        tint = if (shuffleEnabled) colors.primary else colors.onSurface,
                        modifier = Modifier.size(25.dp)
                    )
                }

                Spacer(Modifier.width(6.dp))

                Surface(
                    onClick = { onPlay(sortedTracks) },
                    shape = Cookie8Shape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = stringResource(R.string.main_136),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }

        if (tracks.isEmpty() && isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        } else if (tracks.isEmpty()) {
            item {
                Text(
                    text = error ?: stringResource(R.string.main_137),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    textAlign = TextAlign.Center,
                    color = colors.onSurfaceVariant
                )
            }
        }

        items(
            items = sortedTracks,
            key = { "${it.ownerId}_${it.id}" }
        ) { track ->
            val isCurrentTrack = currentMediaId == "${track.ownerId}_${track.id}"
            Row(
                modifier = Modifier
                    .animateItem()
                    .fillMaxWidth()
                    .height(68.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isCurrentTrack) {
                            colors.primaryContainer.copy(alpha = 0.34f)
                        } else {
                            Color.Transparent
                        }
                    )
                    .clickable { onTrackClick(sortedTracks, track) }
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TrackCover(
                    imageUrl = track.coverUrl,
                    size = 56.dp,
                    shape = RoundedCornerShape(12.dp),
                    isCurrentTrack = isCurrentTrack,
                    showPlayingBars = isCurrentTrack && playerIsPlaying
                )

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = track.title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (track.isExplicit) {
                            Spacer(Modifier.width(4.dp))
                            ExplicitBadge()
                        }
                    }

                    Spacer(Modifier.height(3.dp))

                    Text(
                        text = track.artist.ifBlank { stringResource(R.string.main_107) },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(8.dp))

                Text(
                    text = formatAudioDuration(track.duration),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
                IconButton(
                    onClick = { onDownloadTrack(track) },
                    enabled = !offlineModeEnabled && track.url != null,
                    modifier = Modifier.size(36.dp)
                ) {
                    val isDownloaded = "${track.ownerId}_${track.id}" in downloadedTrackKeys
                    Icon(
                        if (isDownloaded) Icons.Default.Check else Icons.Default.Download,
                        contentDescription = if (isDownloaded) stringResource(R.string.main_138) else stringResource(R.string.main_139),
                        tint = if (isDownloaded) colors.primary else colors.onSurfaceVariant
                    )
                }
                IconButton(onClick = { onTrackMenu(track) }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.MoreHoriz, contentDescription = stringResource(R.string.main_140), tint = colors.onSurfaceVariant)
                }
            }
        }
    }

    if (showEditAlbumDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isSavingAlbum) showEditAlbumDialog = false
            },
            title = { Text(stringResource(R.string.main_141)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        state = editedTitleFieldState,
                        label = { Text(stringResource(R.string.main_142)) },
                        lineLimits = TextFieldLineLimits.SingleLine,
                        enabled = !isSavingAlbum
                    )
                    OutlinedTextField(
                        state = editedDescriptionFieldState,
                        label = { Text(stringResource(R.string.main_143)) },
                        lineLimits = TextFieldLineLimits.MultiLine(
                            minHeightInLines = 2,
                            maxHeightInLines = 4
                        ),
                        enabled = !isSavingAlbum
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = editedTitleFieldState.text.isNotBlank() && !isSavingAlbum,
                    onClick = {
                        val token = accessToken
                        val host = instanceUrl
                        if (token.isNullOrBlank() || host.isNullOrBlank()) {
                            Toast.makeText(context, context.getString(R.string.main_144), Toast.LENGTH_SHORT).show()
                            return@TextButton
                        }
                        isSavingAlbum = true
                        scope.launch {
                            val result = OpenVkApiClient(host).editAudioAlbum(
                                accessToken = token,
                                albumId = album.id,
                                title = editedTitleFieldState.text.toString().trim(),
                                description = editedDescriptionFieldState.text.toString()
                            )
                            result.onSuccess {
                                shownAlbum = shownAlbum.copy(
                                    title = editedTitleFieldState.text.toString().trim(),
                                    description = editedDescriptionFieldState.text.toString()
                                )
                                onAlbumUpdated(shownAlbum)
                                showEditAlbumDialog = false
                            }.onFailure {
                                Toast.makeText(
                                    context,
                                    it.message ?: context.getString(R.string.main_145),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                            isSavingAlbum = false
                        }
                    }
                ) {
                    if (isSavingAlbum) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text(stringResource(R.string.main_146))
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSavingAlbum,
                    onClick = { showEditAlbumDialog = false }
                ) { Text(stringResource(R.string.main_89)) }
            }
        )
    }

    if (showDeleteAlbumDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAlbumDialog = false },
            title = { Text(stringResource(R.string.main_147)) },
            text = {
                Text(stringResource(R.string.main_delete_playlist_confirmation, shownAlbum.title))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val token = accessToken
                        val host = instanceUrl
                        if (token.isNullOrBlank() || host.isNullOrBlank()) {
                            Toast.makeText(context, context.getString(R.string.main_144), Toast.LENGTH_SHORT).show()
                            return@TextButton
                        }
                        scope.launch {
                            val result = OpenVkApiClient(host).deleteAudioAlbum(
                                accessToken = token,
                                albumId = album.id
                            )
                            result.onSuccess {
                                showDeleteAlbumDialog = false
                                onAlbumDeleted()
                                Toast.makeText(context, context.getString(R.string.main_149), Toast.LENGTH_SHORT).show()
                            }.onFailure {
                                Toast.makeText(
                                    context,
                                    it.message ?: context.getString(R.string.main_150),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                ) { Text(stringResource(R.string.main_126)) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAlbumDialog = false }) {
                    Text(stringResource(R.string.main_89))
                }
            }
        )
    }

    if (showSortSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSortSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = stringResource(R.string.main_151),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )

                val segmentedColors = ListItemDefaults.colors(
                    containerColor = colors.surfaceContainerHigh
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(
                        ListItemDefaults.SegmentedGap
                    )
                ) {
                    PlaylistSortMode.entries.forEachIndexed { index, mode ->
                        SegmentedListItem(
                            selected = sortMode == mode,
                            onClick = {
                                sortMode = mode
                                showSortSheet = false
                            },
                            colors = segmentedColors,
                            shapes = segmentShapes(
                                index,
                                PlaylistSortMode.entries.size
                            ),
                            trailingContent = {
                                if (sortMode == mode) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = stringResource(R.string.main_152),
                                        tint = colors.primary
                                    )
                                }
                            },
                            content = {
                                Text(stringResource(mode.titleRes))
                            }
                        )
                    }
                }
            }
        }
    }
}
