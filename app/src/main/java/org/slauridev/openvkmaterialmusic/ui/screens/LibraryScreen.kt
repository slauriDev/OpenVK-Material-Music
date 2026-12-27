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
internal fun LibraryScreen(
    accessToken: String?,
    instanceUrl: String?,
    userId: Long,
    controller: MediaController?,
    currentMediaId: String?,
    playerIsPlaying: Boolean,
    onNestedPageChanged: (String?, (() -> Unit)?) -> Unit,
    onTrackMenu: (OpenVkAudio) -> Unit,
    onDownloadTrack: (OpenVkAudio) -> Unit
) {
    val context = LocalContext.current
    val downloadManager = remember(context) { DownloadManager.get(context) }
    val downloadHistory by downloadManager.history.collectAsState()
    val localDownloads = remember(downloadHistory, instanceUrl) {
        val key = instanceUrl?.takeIf { it.isNotBlank() }?.let { DownloadStorage(context).instanceKey(it) }
        if (key == null) emptyList() else downloadHistory.filter { it.instanceKey == key }
    }
    val localPlaylists by downloadManager.playlists.collectAsState()
    val localDownloadedTracks = remember(localDownloads, context, LocalConfiguration.current) {
        localDownloads.map { it.toDownloadedAudio(context) }
    }
    val localDownloadedAlbum = remember(localDownloads, context, LocalConfiguration.current) {
        OpenVkAlbum(
            id = DOWNLOADED_PLAYLIST_ID,
            ownerId = Long.MIN_VALUE,
            title = context.getString(R.string.main_91),
            artist = context.getString(R.string.main_offline_tracks_count, localDownloads.size),
            coverUrl = localDownloads.firstOrNull()?.let { entry ->
                DownloadStorage(context).coverFile(entry.instanceKey, entry.ownerId, entry.audioId)
                    .takeIf { it.isFile }?.let { Uri.fromFile(it).toString() }
            }
        )
    }
    val localPlaylistEntries = remember(localPlaylists, localDownloads, context, instanceUrl) {
        val instanceKey = instanceUrl?.takeIf { it.isNotBlank() }?.let {
            DownloadStorage(context).instanceKey(it)
        }
        val downloadedByKey = localDownloads.associateBy { "${it.ownerId}_${it.audioId}" }
        if (instanceKey == null) emptyList() else {
            localPlaylists
                .filter { it.instanceKey == instanceKey }
                .mapNotNull { playlist ->
                    val entries = playlist.tracks.mapNotNull { track ->
                        downloadedByKey["${track.ownerId}_${track.audioId}"]
                    }
                    if (entries.isEmpty() || entries.size != playlist.tracks.size) {
                        null
                    } else {
                        val cover = entries.firstNotNullOfOrNull { entry ->
                            DownloadStorage(context).coverFile(entry.instanceKey, entry.ownerId, entry.audioId)
                                .takeIf { it.isFile }?.let { Uri.fromFile(it).toString() }
                        }
                        OpenVkAlbum(
                            id = -playlist.albumId - 1L,
                            ownerId = playlist.ownerId,
                            title = playlist.title,
                            artist = playlist.artist.ifBlank { context.getString(R.string.main_tracks_count, entries.size) },
                            coverUrl = cover ?: playlist.coverUrl,
                            description = playlist.description
                        ) to entries
                    }
                }
        }
    }
    val localPlaylistAlbums = remember(localPlaylistEntries, LocalConfiguration.current) {
        localPlaylistEntries.map { it.first }
    }
    val offlineModeEnabled by OfflineModeManager.enabled.collectAsState()
    var savedTracks by remember(accessToken, instanceUrl, userId) {
        mutableStateOf<List<OpenVkAudio>>(emptyList())
    }
    var albums by remember(accessToken, instanceUrl, userId) {
        mutableStateOf<List<OpenVkAlbum>>(emptyList())
    }
    val libraryAlbums = remember(albums, localDownloads, localDownloadedAlbum, localPlaylistAlbums, offlineModeEnabled) {
        when {
            offlineModeEnabled -> if (localDownloads.isNotEmpty()) {
                listOf(localDownloadedAlbum) + localPlaylistAlbums
            } else emptyList()
            localDownloads.isNotEmpty() -> listOf(localDownloadedAlbum) + albums
            else -> albums
        }
    }
    var selectedAlbum by remember { mutableStateOf<OpenVkAlbum?>(null) }
    var selectedLibraryPage by remember { mutableStateOf<String?>(null) }
    var showLibraryFabMenu by remember { mutableStateOf(false) }
    val fabRotation by animateFloatAsState(
        targetValue = if (showLibraryFabMenu) 45f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "library_fab_rotation"
    )
    var playlistTracks by remember { mutableStateOf<List<OpenVkAudio>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var isLoadingPlaylist by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var playlistError by remember { mutableStateOf<String?>(null) }
    var refreshRevision by remember { mutableIntStateOf(0) }
    val coverSearchManager = remember(context) { CoverSearchManager(context) }
    val resolvedLibraryCoverUrls = remember { mutableStateMapOf<String, String>() }
    val libraryCoverResolutionStarted = remember { mutableSetOf<String>() }

    suspend fun resolveLibraryTrackCovers(source: List<OpenVkAudio>, useAsAlbumCover: Boolean = false) {
        source.forEach { track ->
            val mediaId = "${track.ownerId}_${track.id}"
            val accountKey = "${instanceUrl.orEmpty()}|${userId}"
            val resolutionKey = "${accountKey}|${mediaId}"
            if (!libraryCoverResolutionStarted.add(resolutionKey)) return@forEach

            val cover = runCatching { coverSearchManager.findCover(track) }.getOrNull()
            if (!cover.isNullOrBlank()) {
                resolvedLibraryCoverUrls["${accountKey}|${mediaId}"] = cover
                savedTracks = savedTracks.map {
                    if (it.ownerId == track.ownerId && it.id == track.id) it.copy(coverUrl = cover) else it
                }
                playlistTracks = playlistTracks.map {
                    if (it.ownerId == track.ownerId && it.id == track.id) it.copy(coverUrl = cover) else it
                }
                val currentAlbum = selectedAlbum
                if (useAsAlbumCover && currentAlbum != null && currentAlbum.coverUrl.isNullOrBlank()) {
                    selectedAlbum = currentAlbum.copy(coverUrl = cover)
                    albums = albums.map {
                        if (it.id == currentAlbum.id && it.ownerId == currentAlbum.ownerId) it.copy(coverUrl = cover) else it
                    }
                }
            }
        }
    }

    LaunchedEffect(savedTracks.map { it.ownerId to it.id }, instanceUrl, userId) {
        resolveLibraryTrackCovers(savedTracks)
    }
    LaunchedEffect(playlistTracks.map { it.ownerId to it.id }, selectedAlbum) {
        resolveLibraryTrackCovers(playlistTracks, useAsAlbumCover = true)
        val currentAlbum = selectedAlbum
        val firstCover = playlistTracks.firstNotNullOfOrNull { track ->
            track.coverUrl ?: resolvedLibraryCoverUrls["${instanceUrl.orEmpty()}|${userId}|${track.ownerId}_${track.id}"]
        }
        if (currentAlbum != null && currentAlbum.coverUrl.isNullOrBlank() && !firstCover.isNullOrBlank()) {
            selectedAlbum = currentAlbum.copy(coverUrl = firstCover)
            albums = albums.map {
                if (it.id == currentAlbum.id && it.ownerId == currentAlbum.ownerId) {
                    it.copy(coverUrl = firstCover)
                } else it
            }
        }
    }

    val nestedBack = remember(selectedAlbum, selectedLibraryPage) {
        when {
            selectedAlbum != null -> ({ selectedAlbum = null })
            selectedLibraryPage != null -> ({ selectedLibraryPage = null })
            else -> null
        }
    }
    SideEffect {
        val pageTitle = when (selectedLibraryPage) {
            "create_playlist" -> context.getString(R.string.main_164)
            "upload_audio" -> context.getString(R.string.main_165)
            else -> selectedAlbum?.title
        }
        onNestedPageChanged(pageTitle, nestedBack)
    }
    BackHandler(enabled = selectedAlbum != null || selectedLibraryPage != null) {
        selectedAlbum = null
        selectedLibraryPage = null
    }

    LaunchedEffect(accessToken, instanceUrl, userId, offlineModeEnabled, refreshRevision) {
        savedTracks = emptyList()
        albums = emptyList()
        loadError = null
        if (offlineModeEnabled) {
            savedTracks = localDownloadedTracks
            albums = localPlaylistAlbums
            isLoading = false
            return@LaunchedEffect
        }
        if (accessToken.isNullOrBlank() || instanceUrl.isNullOrBlank() || userId <= 0L) {
            loadError = context.getString(R.string.main_166)
            return@LaunchedEffect
        }

        isLoading = true
        try {
            val api = OpenVkApiClient(instanceUrl)
            val loadedTracks = mutableListOf<OpenVkAudio>()
            var trackOffset = 0
            while (true) {
                val result = api.getRecentAudio(
                    accessToken = accessToken,
                    count = 100,
                    offset = trackOffset
                )
                if (result.isFailure) {
                    loadError = result.exceptionOrNull()?.message ?: context.getString(R.string.main_167)
                    break
                }
                val page = result.getOrNull().orEmpty()
                if (page.isEmpty()) break
                loadedTracks += page
                trackOffset += page.size
                if (page.size < 100) break
            }
            savedTracks = loadedTracks.distinctBy { it.ownerId to it.id }.map { track ->
                val resolved = resolvedLibraryCoverUrls["${instanceUrl.orEmpty()}|${userId}|${track.ownerId}_${track.id}"]
                if (resolved != null) track.copy(coverUrl = resolved) else track
            }

            val loadedAlbums = mutableListOf<OpenVkAlbum>()
            var albumOffset = 0
            while (true) {
                val result = api.getAlbums(
                    accessToken = accessToken,
                    count = 50,
                    offset = albumOffset
                )
                if (result.isFailure) {
                    if (loadError == null) {
                        loadError = result.exceptionOrNull()?.message ?: context.getString(R.string.main_94)
                    }
                    break
                }
                val page = result.getOrNull().orEmpty()
                if (page.isEmpty()) break
                loadedAlbums += page
                albumOffset += page.size
                if (page.size < 50) break
            }
            albums = loadedAlbums.distinctBy { it.ownerId to it.id }
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(selectedAlbum, savedTracks, accessToken, instanceUrl, offlineModeEnabled, refreshRevision) {
        val album = selectedAlbum ?: return@LaunchedEffect
        if (album.id == DOWNLOADED_PLAYLIST_ID) {
            playlistTracks = localDownloadedTracks
            playlistError = null
            isLoadingPlaylist = false
            return@LaunchedEffect
        }
        val localPlaylist = localPlaylistEntries.firstOrNull {
            it.first.id == album.id && it.first.ownerId == album.ownerId
        }
        if (localPlaylist != null) {
            playlistTracks = localPlaylist.second.map { it.toDownloadedAudio(context) }
            playlistError = null
            isLoadingPlaylist = false
            return@LaunchedEffect
        }
        if (offlineModeEnabled) {
            playlistTracks = emptyList()
            playlistError = context.getString(R.string.main_95)
            isLoadingPlaylist = false
            return@LaunchedEffect
        }
        if (album.id == 0L) {
            playlistTracks = savedTracks
            playlistError = null
            return@LaunchedEffect
        }
        if (accessToken.isNullOrBlank() || instanceUrl.isNullOrBlank()) {
            playlistError = context.getString(R.string.main_144)
            return@LaunchedEffect
        }

        isLoadingPlaylist = true
        playlistTracks = emptyList()
        playlistError = null
        try {
            val api = OpenVkApiClient(instanceUrl)
            val loaded = mutableListOf<OpenVkAudio>()
            var offset = 0
            while (true) {
                val result = api.getRecentAudio(
                    accessToken = accessToken,
                    count = 100,
                    offset = offset,
                    ownerId = album.ownerId,
                    albumId = album.id
                )
                if (result.isFailure) {
                    playlistError = result.exceptionOrNull()?.message ?: context.getString(R.string.main_96)
                    break
                }
                val page = result.getOrNull().orEmpty()
                if (page.isEmpty()) break
                loaded += page
                offset += page.size
                if (page.size < 100) break
            }
            playlistTracks = loaded.distinctBy { it.ownerId to it.id }.map { track ->
                val resolved = resolvedLibraryCoverUrls["${track.ownerId}_${track.id}"]
                if (resolved != null) track.copy(coverUrl = resolved) else track
            }
        } finally {
            isLoadingPlaylist = false
        }
    }

    LaunchedEffect(selectedAlbum, localDownloadedTracks, localPlaylistEntries) {
        val album = selectedAlbum ?: return@LaunchedEffect
        if (album.id == DOWNLOADED_PLAYLIST_ID) {
            playlistTracks = localDownloadedTracks
            playlistError = null
            isLoadingPlaylist = false
            return@LaunchedEffect
        }
        val localPlaylist = localPlaylistEntries.firstOrNull {
            it.first.id == album.id && it.first.ownerId == album.ownerId
        }
        if (localPlaylist != null) {
            playlistTracks = localPlaylist.second.map { it.toDownloadedAudio(context) }
            playlistError = null
            isLoadingPlaylist = false
        }
    }

    val activeAlbum = selectedAlbum
    val activeAlbumIsLocal = activeAlbum?.let { album ->
        localPlaylistEntries.any { it.first.id == album.id && it.first.ownerId == album.ownerId }
    } == true
    if (selectedLibraryPage != null) {
        if (selectedLibraryPage == "upload_audio") {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    context.getString(R.string.main_165),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
                if (instanceUrl.isNullOrBlank()) {
                    Text(
                        stringResource(R.string.main_168),
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    OpenVkAudioUploadScreen(
                        instanceUrl = instanceUrl,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
            }
        } else {
            CreatePlaylistScreen(
                tracks = savedTracks,
                isLoadingTracks = isLoading,
                tracksError = loadError,
                accessToken = accessToken,
                instanceUrl = instanceUrl,
                userId = userId,
                onCreated = { album ->
                    albums = (albums + album).distinctBy { it.ownerId to it.id }
                    selectedLibraryPage = null
                    selectedAlbum = album
                }
            )
        }
        return
    }
    if (activeAlbum != null) {
        val playlistRefreshState = rememberPullToRefreshState()
        PullToRefreshBox(
            modifier = Modifier.fillMaxSize(),
            state = playlistRefreshState,
            isRefreshing = isLoadingPlaylist,
            onRefresh = { refreshRevision++ },
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    state = playlistRefreshState,
                    isRefreshing = isLoadingPlaylist,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        ) {
        PlaylistScreen(
            album = activeAlbum,
            accessToken = accessToken,
            instanceUrl = instanceUrl,
            currentUserId = userId,
            onAlbumUpdated = { selectedAlbum = it },
            onAlbumDeleted = { selectedAlbum = null },
            tracks = playlistTracks,
            isLoading = isLoadingPlaylist,
            error = playlistError,
            currentMediaId = currentMediaId,
            playerIsPlaying = playerIsPlaying,
            controller = controller,
            onPlay = { queue ->
                val first = queue.firstOrNull()
                val started = if (offlineModeEnabled || activeAlbum.id == DOWNLOADED_PLAYLIST_ID || activeAlbumIsLocal) {
                    val selected = first?.let { selectedTrack ->
                        localDownloads.firstOrNull { it.ownerId == selectedTrack.ownerId && it.audioId == selectedTrack.id }
                    }
                    val orderedEntries = queue.mapNotNull { track -> localDownloads.firstOrNull { it.ownerId == track.ownerId && it.audioId == track.id } }
                    selected != null && controller?.playDownloadedTracks(context, orderedEntries, selected) == true
                } else {
                    first != null && controller?.playTracks(queue, first) == true
                }
                if (!started) {
                    Toast.makeText(context, context.getString(R.string.main_100), Toast.LENGTH_SHORT).show()
                }
            },
            onShuffle = { queue ->
                val first = queue.firstOrNull()
                val shuffledQueue = queue.shuffled()
                val shuffledDownloads = shuffledQueue.mapNotNull { track -> localDownloads.firstOrNull { it.ownerId == track.ownerId && it.audioId == track.id } }
                val started = if (offlineModeEnabled || activeAlbum.id == DOWNLOADED_PLAYLIST_ID || activeAlbumIsLocal) {
                    shuffledDownloads.firstOrNull()?.let { controller?.playDownloadedTracks(context, shuffledDownloads, it) } == true
                } else {
                    first != null && controller?.playTracks(queue, first, shuffle = true) == true
                }
                if (!started) {
                    Toast.makeText(context, context.getString(R.string.main_101), Toast.LENGTH_SHORT).show()
                }
            },
            onDisableShuffle = { controller?.shuffleModeEnabled = false },
            onTrackClick = { queue, track ->
                val started = if (offlineModeEnabled || activeAlbum.id == DOWNLOADED_PLAYLIST_ID) {
                    val selected = localDownloads.firstOrNull { it.ownerId == track.ownerId && it.audioId == track.id }
                    val orderedEntries = queue.mapNotNull { item -> localDownloads.firstOrNull { it.ownerId == item.ownerId && it.audioId == item.id } }
                    selected != null && controller?.playDownloadedTracks(context, orderedEntries, selected) == true
                } else {
                    controller?.playTracks(queue, track) == true
                }
                if (!started) {
                    Toast.makeText(context, context.getString(R.string.main_100), Toast.LENGTH_SHORT).show()
                }
            },
            onTrackMenu = onTrackMenu,
            onDownloadTrack = onDownloadTrack
        )
        }
        return
    }

    val libraryRefreshState = rememberPullToRefreshState()
    PullToRefreshBox(
        modifier = Modifier.fillMaxSize(),
        state = libraryRefreshState,
        isRefreshing = isLoading,
        onRefresh = { if (!offlineModeEnabled) refreshRevision++ },
        indicator = {
            PullToRefreshDefaults.LoadingIndicator(
                state = libraryRefreshState,
                isRefreshing = isLoading,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    ) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                context.getString(R.string.main_169),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        if (isLoading) {
            item {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        }

        if (loadError != null) {
            item {
                Text(
                    loadError.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }

        item {
            Surface(
                onClick = {
                    selectedAlbum = OpenVkAlbum(
                        id = 0L,
                        ownerId = userId,
                        title = context.getString(R.string.main_170),
                        artist = context.getString(R.string.main_169),
                        coverUrl = null
                    )
                },
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (offlineModeEnabled) context.getString(R.string.main_91) else context.getString(R.string.main_170),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            if (offlineModeEnabled) context.getString(R.string.main_tracks_available_offline, localDownloads.size)
                            else if (isLoading) stringResource(R.string.main_172) else context.getString(R.string.main_tracks_count, savedTracks.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                        )
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                }
            }
        }

        item {
            Text(
                stringResource(R.string.main_11),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
            )
        }

        if (libraryAlbums.isEmpty() && isLoading) {
            item {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        } else if (libraryAlbums.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.main_113),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        }

        items(libraryAlbums, key = { "${it.ownerId}_${it.id}" }) { album ->
            Box(Modifier.animateItem()) {
                SearchCollectionRow(
                    title = album.title.ifBlank { stringResource(R.string.main_114) },
                    subtitle = album.artist.ifBlank { stringResource(R.string.main_115) },
                    coverUrl = album.coverUrl,
                    circular = false,
                    onClick = { selectedAlbum = album }
                )
            }
        }
    }
    }

    if (!offlineModeEnabled) {
    Box(modifier = Modifier.fillMaxSize()) {
        FloatingActionButtonMenu(
            expanded = showLibraryFabMenu,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp),
            button = {
                ToggleFloatingActionButton(
                    checked = showLibraryFabMenu,
                    onCheckedChange = { showLibraryFabMenu = it }
                ) {
                    Icon(
                        imageVector = if (showLibraryFabMenu) Icons.Default.Close else Icons.Default.Add,
                        contentDescription = if (showLibraryFabMenu) stringResource(R.string.main_174) else stringResource(R.string.main_175),
                        modifier = Modifier.graphicsLayer { rotationZ = fabRotation }
                    )
                }
            }
        ) {
            FloatingActionButtonMenuItem(
                onClick = {
                    showLibraryFabMenu = false
                    selectedLibraryPage = "create_playlist"
                },
                text = { Text(context.getString(R.string.main_164)) },
                icon = { Icon(Icons.Default.QueueMusic, contentDescription = null) }
            )
            FloatingActionButtonMenuItem(
                onClick = {
                    showLibraryFabMenu = false
                    selectedLibraryPage = "upload_audio"
                },
                text = { Text(context.getString(R.string.main_165)) },
                icon = { Icon(Icons.Default.MusicNote, contentDescription = null) }
            )
        }
    }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
