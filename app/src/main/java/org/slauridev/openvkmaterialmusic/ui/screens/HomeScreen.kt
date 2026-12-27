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
import org.slauridev.openvkmaterialmusic.data.PodcastSettingsManager
import org.slauridev.openvkmaterialmusic.data.PodcastSourceType
import org.slauridev.openvkmaterialmusic.data.instanceHost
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
internal fun HomeScreen(
    showAllTracks: Boolean,
    onAllTracksVisibilityChanged: (Boolean) -> Unit,
    selectedAlbum: OpenVkAlbum?,
    onOpenPlaylist: (OpenVkAlbum) -> Unit,
    onAlbumUpdated: (OpenVkAlbum) -> Unit,
    onClosePlaylist: () -> Unit,
    accessToken: String?,
    instanceUrl: String?,
    currentUserId: Long,
    podcastSettingsRevision: Int,
    mediaController: MediaController?,
    currentMediaId: String?,
    playerIsPlaying: Boolean,
    onNestedPageChanged: (String?, (() -> Unit)?) -> Unit,
    onTrackMenu: (OpenVkAudio) -> Unit,
    onDownloadTrack: (OpenVkAudio) -> Unit,
    artistNavigationRequest: OpenVkArtist?,
    onArtistNavigationHandled: () -> Unit
) {
    val context = LocalContext.current
    val downloadManager = remember(context) { DownloadManager.get(context) }
    val downloadHistory by downloadManager.history.collectAsState()
    val localDownloads = remember(downloadHistory, instanceUrl) {
        val key = instanceUrl?.takeIf { it.isNotBlank() }?.let { DownloadStorage(context).instanceKey(it) }
        if (key == null) emptyList() else downloadHistory.filter { it.instanceKey == key }
            .sortedByDescending { it.downloadedAt }
    }
    val localPlaylists by downloadManager.playlists.collectAsState()
    val localDownloadedTracks = remember(localDownloads, context, LocalConfiguration.current) {
        localDownloads.map { it.toDownloadedAudio(context) }
    }
    val localPlaylistAlbums = remember(localPlaylists, instanceUrl) {
        val key = instanceUrl?.takeIf { it.isNotBlank() }?.let { DownloadStorage(context).instanceKey(it) }
        if (key == null) emptyList() else localPlaylists.filter { it.instanceKey == key }.map { playlist ->
            OpenVkAlbum(
                id = -playlist.albumId - 1L,
                ownerId = playlist.ownerId,
                title = playlist.title,
                artist = playlist.artist,
                coverUrl = playlist.coverUrl,
                description = playlist.description
            )
        }
    }
    val offlineModeEnabled by OfflineModeManager.enabled.collectAsState()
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
    val coverSearchManager = remember(context) {
        CoverSearchManager(context)
    }
    val coverResolutionStarted = remember {
        mutableSetOf<String>()
    }
    var resolvedCoverUrls by remember {
        mutableStateOf<Map<String, String>>(emptyMap())
    }
    val requestedCoverAccountKey = "$accessToken|$instanceUrl"
    var activeCoverAccountKey by remember {
        mutableStateOf(requestedCoverAccountKey)
    }

    var allTracks by remember {
        mutableStateOf<List<OpenVkAudio>>(emptyList())
    }

    var allTracksOffset by remember {
        mutableStateOf(0)
    }

    var isLoadingAllTracks by remember {
        mutableStateOf(false)
    }

    var hasMoreAllTracks by remember {
        mutableStateOf(true)
    }

    var allTracksError by remember {
        mutableStateOf<String?>(null)
    }

    var showAllPlaylists by rememberSaveable { mutableStateOf(false) }
    var showAllArtists by rememberSaveable { mutableStateOf(false) }
    var selectedArtist by remember { mutableStateOf<OpenVkArtist?>(null) }
    LaunchedEffect(artistNavigationRequest) {
        artistNavigationRequest?.let {
            selectedArtist = it
            onArtistNavigationHandled()
        }
    }
    var allAlbums by remember { mutableStateOf<List<OpenVkAlbum>>(emptyList()) }
    var isLoadingAllAlbums by remember { mutableStateOf(false) }
    var allAlbumsError by remember { mutableStateOf<String?>(null) }
    var hasMoreAllAlbums by remember { mutableStateOf(true) }


    var playlistTracks by remember {
        mutableStateOf<List<OpenVkAudio>>(emptyList())
    }
    var isLoadingPlaylist by remember {
        mutableStateOf(false)
    }
    var playlistError by remember {
        mutableStateOf<String?>(null)
    }

    val coroutineScope = rememberCoroutineScope()
    val refreshState = rememberPullToRefreshState()

    var tracks by remember {
        mutableStateOf<List<OpenVkAudio>>(emptyList())
    }
    var podcastTracks by remember {
        mutableStateOf<List<OpenVkAudio>>(emptyList())
    }
    var podcastLoading by remember {
        mutableStateOf(false)
    }
    var podcastError by remember {
        mutableStateOf<String?>(null)
    }
    var showAllPodcasts by rememberSaveable {
        mutableStateOf(false)
    }

    var albums by remember {
        mutableStateOf<List<OpenVkAlbum>>(emptyList())
    }

    val homeAlbums = remember(albums, localDownloads, localDownloadedAlbum, localPlaylistAlbums, offlineModeEnabled) {
        if (offlineModeEnabled) (if (localDownloads.isNotEmpty()) listOf(localDownloadedAlbum) else emptyList()) + localPlaylistAlbums
        else if (localDownloads.isNotEmpty()) listOf(localDownloadedAlbum) + albums else albums
    }
    val allPlaylistAlbums = remember(allAlbums, localDownloads, localDownloadedAlbum, localPlaylistAlbums, offlineModeEnabled) {
        if (offlineModeEnabled) (if (localDownloads.isNotEmpty()) listOf(localDownloadedAlbum) else emptyList()) + localPlaylistAlbums
        else if (localDownloads.isNotEmpty()) listOf(localDownloadedAlbum) + allAlbums else allAlbums
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    var isRefreshing by remember {
        mutableStateOf(false)
    }

    var loadError by remember {
        mutableStateOf<String?>(null)
    }

    suspend fun resolveTrackCovers(
        source: List<OpenVkAudio>,
        accountKey: String
    ) {
        source.forEach { track ->
            val mediaId = "${track.ownerId}_${track.id}"
            val resolutionKey = "$accountKey|$mediaId"

            if (
                activeCoverAccountKey != accountKey ||
                !coverResolutionStarted.add(resolutionKey)
            ) {
                return@forEach
            }

            try {
                val webCover = coverSearchManager.findCover(track)
                if (activeCoverAccountKey != accountKey) {
                    coverResolutionStarted.remove(resolutionKey)
                    return@forEach
                }

                val resolvedCover = webCover ?: track.coverUrl

                if (resolvedCover != null && resolvedCover != track.coverUrl) {
                    val updatedTrack = track.copy(coverUrl = resolvedCover)
                    resolvedCoverUrls = resolvedCoverUrls + (mediaId to resolvedCover)

                    tracks = tracks.map {
                        if (it.ownerId == track.ownerId && it.id == track.id) {
                            updatedTrack
                        } else {
                            it
                        }
                    }
                    podcastTracks = podcastTracks.map {
                        if (it.ownerId == track.ownerId && it.id == track.id) {
                            updatedTrack
                        } else {
                            it
                        }
                    }
                    allTracks = allTracks.map {
                        if (it.ownerId == track.ownerId && it.id == track.id) {
                            updatedTrack
                        } else {
                            it
                        }
                    }
                    playlistTracks = playlistTracks.map {
                        if (it.ownerId == track.ownerId && it.id == track.id) {
                            updatedTrack
                        } else {
                            it
                        }
                    }

                    // If playback started before the web lookup finished, update
                    // the queued MediaItem without restarting the current track.
                    mediaController?.let { controller ->
                        for (index in 0 until controller.mediaItemCount) {
                            val existingItem = controller.getMediaItemAt(index)
                            if (existingItem.mediaId == mediaId) {
                                updatedTrack.toMediaItem(
                                    existingItem.mediaMetadata.extras
                                )?.let { updatedMediaItem ->
                                    controller.replaceMediaItem(index, updatedMediaItem)
                                }
                            }
                        }
                    }
                }
            } catch (error: kotlinx.coroutines.CancellationException) {
                coverResolutionStarted.remove(resolutionKey)
                throw error
            } catch (_: Exception) {
                // A failed artwork lookup must never affect track loading or playback.
            }
        }
    }

    suspend fun refreshHome() {
        if (offlineModeEnabled) {
            podcastTracks = emptyList()
            podcastError = null
            podcastLoading = false
            tracks = localDownloadedTracks.take(20)
            allTracks = localDownloadedTracks
            albums = localPlaylistAlbums
            allAlbums = localPlaylistAlbums
            allTracksOffset = allTracks.size
            hasMoreAllTracks = false
            hasMoreAllAlbums = false
            isLoading = false
            isLoadingAllTracks = false
            isLoadingAllAlbums = false
            loadError = null
            allTracksError = null
            allAlbumsError = null
            return
        }
        if (
            accessToken.isNullOrBlank() ||
            instanceUrl.isNullOrBlank()
        ) {
            podcastTracks = emptyList()
            return
        }
        isLoading = tracks.isEmpty() && albums.isEmpty()
        loadError = null

        try {
            val api = OpenVkApiClient(instanceUrl)

            val audioResult = api.getRecentAudio(
                accessToken = accessToken,
                count = 20
            )

            audioResult.onSuccess { loadedTracks ->
                tracks = loadedTracks
                coroutineScope.launch {
                    resolveTrackCovers(loadedTracks, requestedCoverAccountKey)
                }
            }.onFailure {
                loadError = it.message
            }

            val albumResult = api.getAlbums(
                accessToken = accessToken,
                count = 10
            )

            albumResult.onSuccess {
                albums = it
            }.onFailure {
                if (loadError == null) loadError = it.message
            }
            
            podcastLoading = true

            try {
                val podcastSettings = PodcastSettingsManager.load(
                    context = context,
                    instanceUrl = instanceUrl,
                    userId = currentUserId
                )
            
                if (!podcastSettings.enabled) {
                    podcastTracks = emptyList()
                    podcastError = null
                } else {
                    val loadedPodcastTracks = mutableListOf<OpenVkAudio>()
                    val sourceErrors = mutableListOf<String>()
            
                    val enabledSources = podcastSettings.sources.filter {
                        it.enabled &&
                            instanceHost(it.instanceUrl) == instanceHost(instanceUrl)
                    }
            
                    for (source in enabledSources) {
                        val result = api.getRecentAudio(
                            accessToken = accessToken,
                            count = 20,
                            ownerId = source.ownerId,
                            albumId = source.albumId
                        )
            
                        result.onSuccess { sourceTracks ->
                            val sourceCover = if (
                                source.type == PodcastSourceType.COMMUNITY
                            ) {
                                api.getGroupAvatar(
                                    accessToken = accessToken,
                                    groupId = -source.ownerId
                                ).getOrNull()
                            } else {
                                null
                            }
            
                            loadedPodcastTracks += sourceTracks.map { track ->
                                if (track.coverUrl.isNullOrBlank() && sourceCover != null) {
                                    track.copy(coverUrl = sourceCover)
                                } else {
                                    track
                                }
                            }
                        }.onFailure { error ->
                            sourceErrors += error.message
                                ?: context.getString(R.string.podcasts_load_error)
                        }
                    }
            
                    podcastTracks = loadedPodcastTracks
                        .distinctBy { it.ownerId to it.id }
                        .sortedByDescending { it.date ?: Long.MIN_VALUE }
            
                    podcastError = sourceErrors
                        .takeIf { it.isNotEmpty() }
                        ?.distinct()
                        ?.joinToString("\n")
            
                    if (podcastTracks.isNotEmpty()) {
                        coroutineScope.launch {
                            resolveTrackCovers(
                                podcastTracks,
                                requestedCoverAccountKey
                            )
                        }
                    }
                }
            } catch (error: kotlinx.coroutines.CancellationException) {
                throw error
            } catch (error: Exception) {
                podcastTracks = emptyList()
                podcastError = error.localizedMessage
                    ?: context.getString(R.string.podcasts_load_error)
            } finally {
                podcastLoading = false
            } else {
                podcastTracks = emptyList()
                podcastGroupAvatar = null
            }
        } finally {
            isLoading = false
        }
    }

    suspend fun loadAllTracks(reset: Boolean = false) {
        if (offlineModeEnabled) {
            allTracks = localDownloadedTracks
            allTracksOffset = allTracks.size
            hasMoreAllTracks = false
            allTracksError = null
            isLoadingAllTracks = false
            return
        }
        if (
            accessToken.isNullOrBlank() ||
            instanceUrl.isNullOrBlank() ||
            isLoadingAllTracks
        ) {
            return
        }

        if (!reset && !hasMoreAllTracks) return

        if (reset) {
            allTracks = emptyList()
            allTracksOffset = 0
            hasMoreAllTracks = true
            allTracksError = null
        }

        isLoadingAllTracks = true

        try {
            val api = OpenVkApiClient(instanceUrl)
            var requestOffset = if (reset) 0 else allTracksOffset

            while (hasMoreAllTracks) {
                val result = api.getRecentAudio(
                    accessToken = accessToken,
                    count = 20,
                    offset = requestOffset
                )

                if (result.isFailure) {
                    allTracksError = result.exceptionOrNull()?.message
                        ?: context.getString(R.string.main_93)
                    break
                }

                val page = result.getOrNull().orEmpty()
                val previousSize = allTracks.size
                val pageWithResolvedCovers = page.map { track ->
                    val mediaId = "${track.ownerId}_${track.id}"
                    val resolvedCover = resolvedCoverUrls[mediaId]
                    if (resolvedCover != null) {
                        track.copy(coverUrl = resolvedCover)
                    } else {
                        track
                    }
                }

                if (pageWithResolvedCovers.isNotEmpty()) {
                    coroutineScope.launch {
                        resolveTrackCovers(pageWithResolvedCovers, requestedCoverAccountKey)
                    }
                }

                val unique = (allTracks + pageWithResolvedCovers).distinctBy {
                    it.ownerId to it.id
                }

                allTracks = if (unique.any { it.date != null }) {
                    unique.sortedByDescending {
                        it.date ?: Long.MIN_VALUE
                    }
                } else {
                    unique
                }

                requestOffset += page.size
                allTracksOffset = requestOffset
                allTracksError = null

                if (page.size < 20 || allTracks.size == previousSize) {
                    hasMoreAllTracks = false
                    break
                }
            }
        } finally {
            isLoadingAllTracks = false
        }
    }

    suspend fun loadAllAlbums(reset: Boolean = false) {
        if (offlineModeEnabled) {
            allAlbums = localPlaylistAlbums
            hasMoreAllAlbums = false
            allAlbumsError = null
            isLoadingAllAlbums = false
            return
        }
        if (
            accessToken.isNullOrBlank() ||
            instanceUrl.isNullOrBlank() ||
            isLoadingAllAlbums
        ) {
            return
        }

        if (!reset && !hasMoreAllAlbums) return

        if (reset) {
            allAlbums = emptyList()
            hasMoreAllAlbums = true
            allAlbumsError = null
        }

        isLoadingAllAlbums = true

        try {
            val api = OpenVkApiClient(instanceUrl)
            var offset = if (reset) 0 else allAlbums.size

            while (hasMoreAllAlbums) {
                val result = api.getAlbums(
                    accessToken = accessToken,
                    count = 50,
                    offset = offset
                )

                if (result.isFailure) {
                    allAlbumsError = result.exceptionOrNull()?.message
                        ?: context.getString(R.string.main_94)
                    break
                }

                val page = result.getOrNull().orEmpty()
                if (page.isEmpty()) {
                    hasMoreAllAlbums = false
                    break
                }

                val previousSize = allAlbums.size
                allAlbums = (allAlbums + page).distinctBy { it.ownerId to it.id }
                offset += page.size
                allAlbumsError = null

                if (page.size < 50 || allAlbums.size == previousSize) {
                    hasMoreAllAlbums = false
                    break
                }
            }
        } finally {
            isLoadingAllAlbums = false
        }
    }

    suspend fun loadPlaylistTracks(reset: Boolean = false) {
        val album = selectedAlbum ?: return
        if (album.id == DOWNLOADED_PLAYLIST_ID) {
            playlistTracks = localDownloadedTracks
            playlistError = null
            isLoadingPlaylist = false
            return
        }
        if (offlineModeEnabled) {
            val instanceKey = instanceUrl?.takeIf { it.isNotBlank() }?.let { DownloadStorage(context).instanceKey(it) }
            val snapshot = localPlaylists.firstOrNull {
                it.instanceKey == instanceKey && -it.albumId - 1L == album.id && it.ownerId == album.ownerId
            }
            val entries = snapshot?.tracks.orEmpty().mapNotNull { saved ->
                localDownloads.firstOrNull { it.ownerId == saved.ownerId && it.audioId == saved.audioId }
            }
            playlistTracks = entries.map { it.toDownloadedAudio(context) }
            playlistError = if (entries.isEmpty()) context.getString(R.string.main_95) else null
            isLoadingPlaylist = false
            return
        }
        if (
            accessToken.isNullOrBlank() ||
            instanceUrl.isNullOrBlank() ||
            isLoadingPlaylist
        ) {
            return
        }

        if (reset) {
            playlistTracks = emptyList()
            playlistError = null
        }

        isLoadingPlaylist = true

        try {
            val api = OpenVkApiClient(instanceUrl)
            var requestOffset = 0

            while (true) {
                val result = api.getRecentAudio(
                    accessToken = accessToken,
                    count = 20,
                    offset = requestOffset,
                    ownerId = album.ownerId,
                    albumId = album.id.takeUnless { album.id == PODCASTS_PLAYLIST_ID }
                )

                if (result.isFailure) {
                    playlistError = result.exceptionOrNull()?.message
                        ?: context.getString(R.string.main_96)
                    break
                }

                val page = result.getOrNull().orEmpty()
                if (page.isEmpty()) break

                val previousSize = playlistTracks.size
                val pageWithResolvedCovers = page.map { track ->
                    if (album.id == PODCASTS_PLAYLIST_ID) {
                        track.copy(coverUrl = podcastGroupAvatar)
                    } else {
                        val mediaId = "${track.ownerId}_${track.id}"
                        val resolvedCover = resolvedCoverUrls[mediaId]
                        if (resolvedCover != null) track.copy(coverUrl = resolvedCover) else track
                    }
                }

                playlistTracks = (playlistTracks + pageWithResolvedCovers)
                    .distinctBy { it.ownerId to it.id }

                if (album.id != PODCASTS_PLAYLIST_ID) {
                    coroutineScope.launch {
                        resolveTrackCovers(pageWithResolvedCovers, requestedCoverAccountKey)
                    }
                }

                requestOffset += page.size
                if (page.size < 20 || playlistTracks.size == previousSize) break
            }
        } finally {
            isLoadingPlaylist = false
        }
    }

    LaunchedEffect(
        accessToken,
        instanceUrl,
        currentUserId,
        offlineModeEnabled,
        podcastSettingsRevision
    ) {
        activeCoverAccountKey = requestedCoverAccountKey
        coverResolutionStarted.clear()
        resolvedCoverUrls = emptyMap()
        tracks = emptyList()
        albums = emptyList()
        allAlbums = emptyList()
        hasMoreAllAlbums = true
        allAlbumsError = null
        showAllPlaylists = false
        showAllArtists = false
        selectedArtist = null
        loadError = null

        allTracks = emptyList()
        allTracksOffset = 0
        hasMoreAllTracks = true
        allTracksError = null

        podcastTracks = emptyList()
        podcastError = null
        podcastLoading = false
        showAllPodcasts = false
        
        refreshHome()
    }

    LaunchedEffect(offlineModeEnabled, localDownloadedTracks, localPlaylistAlbums) {
        if (offlineModeEnabled) {
            tracks = localDownloadedTracks.take(20)
            allTracks = localDownloadedTracks
            albums = localPlaylistAlbums
            allAlbums = localPlaylistAlbums
            allTracksOffset = allTracks.size
            hasMoreAllTracks = false
            hasMoreAllAlbums = false
            isLoading = false
            isLoadingAllTracks = false
            isLoadingAllAlbums = false
            loadError = null
            allTracksError = null
            allAlbumsError = null
        }
    }

    LaunchedEffect(showAllTracks, showAllArtists, selectedArtist, accessToken, instanceUrl) {
        val needsFullLibrary = showAllTracks || showAllArtists || selectedArtist != null
        if (needsFullLibrary && allTracks.isEmpty() && allTracksError == null) {
            loadAllTracks(reset = true)
        } else if (needsFullLibrary && hasMoreAllTracks) {
            loadAllTracks(reset = false)
        }
    }

    LaunchedEffect(showAllPlaylists, accessToken, instanceUrl) {
        if (showAllPlaylists && allAlbums.isEmpty() && allAlbumsError == null) {
            loadAllAlbums(reset = true)
        } else if (showAllPlaylists && hasMoreAllAlbums) {
            loadAllAlbums(reset = false)
        }
    }

    LaunchedEffect(selectedAlbum, accessToken, instanceUrl) {
        if (selectedAlbum?.id == DOWNLOADED_PLAYLIST_ID) {
            return@LaunchedEffect
        }
        if (selectedAlbum != null) {
            loadPlaylistTracks(reset = true)
        } else {
            playlistTracks = emptyList()
            playlistError = null
        }
    }

    LaunchedEffect(selectedAlbum?.id == DOWNLOADED_PLAYLIST_ID, localDownloadedTracks) {
        if (selectedAlbum?.id == DOWNLOADED_PLAYLIST_ID) {
            playlistTracks = localDownloadedTracks
            playlistError = null
            isLoadingPlaylist = false
        }
    }

    fun playHomeQueue(queue: List<OpenVkAudio>, selected: OpenVkAudio, shuffle: Boolean = false): Boolean {
        val controller = mediaController ?: return false
        if (offlineModeEnabled) {
            val orderedTracks = if (shuffle) queue.shuffled() else queue
            val selectedTrack = if (shuffle) orderedTracks.firstOrNull() ?: selected else selected
            val entries = orderedTracks.mapNotNull { track ->
                localDownloads.firstOrNull { it.ownerId == track.ownerId && it.audioId == track.id }
            }
            val selectedEntry = entries.firstOrNull {
                it.ownerId == selectedTrack.ownerId && it.audioId == selectedTrack.id
            } ?: return false
            return controller.playDownloadedTracks(context, entries, selectedEntry)
        }
        return controller.playTracks(queue, selected, shuffle = shuffle)
    }

    val artists = remember(tracks) {
        tracks
            .filter { it.artist.isNotBlank() }
            .distinctBy { it.artist.lowercase() }
            .take(10)
    }
    val allArtists = remember(allTracks) {
        allTracks
            .filter { it.artist.isNotBlank() }
            .groupBy { it.artist.trim() }
            .map { (name, artistTracks) ->
                OpenVkArtist(
                    name = name,
                    coverUrl = artistTracks.firstNotNullOfOrNull { it.coverUrl }
                )
            }
            .sortedBy { it.name.lowercase() }
    }
    val selectedArtistTracks = remember(allTracks, selectedArtist) {
        val name = selectedArtist?.name
        if (name.isNullOrBlank()) emptyList()
        else allTracks.filter { it.artist.contains(name, ignoreCase = true) }
    }
    val homeNestedTitle = when {
        selectedArtist != null -> selectedArtist?.name
        showAllPlaylists -> stringResource(R.string.main_97)
        showAllArtists -> stringResource(R.string.main_98)
        else -> null
    }
    val homeNestedBack = remember(homeNestedTitle, selectedArtist) {
        if (homeNestedTitle == null) {
            null
        } else {
            {
                when {
                    selectedArtist != null -> selectedArtist = null
                    showAllPlaylists -> showAllPlaylists = false
                    showAllArtists -> showAllArtists = false
                }
            }
        }
    }
    SideEffect {
        onNestedPageChanged(homeNestedTitle, homeNestedBack)
    }
    BackHandler(enabled = homeNestedTitle != null) {
        homeNestedBack?.invoke()
    }

    PullToRefreshBox(
        modifier = Modifier.fillMaxSize(),
        state = refreshState,
        isRefreshing = isRefreshing,
        onRefresh = {
            if (
                !isLoading &&
                !isLoadingAllTracks &&
                !isLoadingAllAlbums &&
                !isLoadingPlaylist &&
                !isRefreshing
            ) {
                isRefreshing = true

                coroutineScope.launch {
                    try {
                        when {
                            selectedAlbum != null -> loadPlaylistTracks(reset = true)
                            showAllTracks || showAllArtists || selectedArtist != null -> loadAllTracks(reset = true)
                            showAllPlaylists -> loadAllAlbums(reset = true)
                            else -> refreshHome()
                        }
                    } finally {
                        isRefreshing = false
                    }
                }
            }
        },
        indicator = {
            PullToRefreshDefaults.LoadingIndicator(
                state = refreshState,
                isRefreshing = isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    ) {
        if (showAllPodcasts) {
            AllTracksScreen(
                tracks = podcastTracks,
                isLoading = podcastLoading,
                hasMore = false,
                error = podcastError,
                currentMediaId = currentMediaId,
                playerIsPlaying = playerIsPlaying,
                onBack = {
                    showAllPodcasts = false
                    onNestedPageChanged(null, null)
                },
                onTrackClick = { selectedTrack ->
                    if (!playHomeQueue(podcastTracks, selectedTrack)) {
                        Toast.makeText(
                            context,
                            context.getString(R.string.main_20),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onTrackMenu = onTrackMenu
            )
        } else if (selectedAlbum != null) {
            PlaylistScreen(
                album = selectedAlbum,
                accessToken = accessToken,
                instanceUrl = instanceUrl,
                currentUserId = currentUserId,
                onAlbumUpdated = { updated -> onAlbumUpdated(updated) },
                onAlbumDeleted = { onClosePlaylist() },
                tracks = playlistTracks,
                isLoading = isLoadingPlaylist,
                error = playlistError,
                currentMediaId = currentMediaId,
                playerIsPlaying = playerIsPlaying,
                controller = mediaController,
                onPlay = { sortedTracks ->
                    val first = sortedTracks.firstOrNull()
                    when {
                        first == null -> Toast.makeText(context, context.getString(R.string.main_99), Toast.LENGTH_SHORT).show()
                        mediaController == null -> Toast.makeText(context, context.getString(R.string.main_19), Toast.LENGTH_SHORT).show()
                        !playHomeQueue(sortedTracks, first) -> Toast.makeText(context, context.getString(R.string.main_100), Toast.LENGTH_SHORT).show()
                    }
                },
                onShuffle = { sortedTracks ->
                    val shuffledTracks = sortedTracks.shuffled()
                    val first = shuffledTracks.firstOrNull()
                    when {
                        first == null -> Toast.makeText(context, context.getString(R.string.main_99), Toast.LENGTH_SHORT).show()
                        mediaController == null -> Toast.makeText(context, context.getString(R.string.main_19), Toast.LENGTH_SHORT).show()
                        !playHomeQueue(shuffledTracks, first) -> Toast.makeText(context, context.getString(R.string.main_101), Toast.LENGTH_SHORT).show()
                    }
                },
                onDisableShuffle = {
                    mediaController?.shuffleModeEnabled = false
                },
                onTrackClick = { sortedTracks, selectedTrack ->
                    val controller = mediaController
                    if (controller == null) {
                        Toast.makeText(
                            context,
                            context.getString(R.string.main_19),
                            Toast.LENGTH_SHORT
                        ).show()
                    } else if (offlineModeEnabled || selectedAlbum?.id == DOWNLOADED_PLAYLIST_ID) {
                        val orderedEntries = sortedTracks.mapNotNull { track ->
                            localDownloads.firstOrNull { it.ownerId == track.ownerId && it.audioId == track.id }
                        }
                        val selectedEntry = orderedEntries.firstOrNull { it.ownerId == selectedTrack.ownerId && it.audioId == selectedTrack.id }
                        if (selectedEntry == null || !controller.playDownloadedTracks(context, orderedEntries, selectedEntry)) {
                            Toast.makeText(context, context.getString(R.string.main_102), Toast.LENGTH_SHORT).show()
                        }
                    } else if (!playHomeQueue(sortedTracks, selectedTrack)) {
                        Toast.makeText(
                            context,
                            context.getString(R.string.main_20),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onTrackMenu = onTrackMenu,
                onDownloadTrack = onDownloadTrack
            )
        } else if (selectedArtist != null) {
            PlaylistScreen(
                album = OpenVkAlbum(
                    id = 0L,
                    ownerId = 0L,
                    title = selectedArtist!!.name,
                    artist = "",
                    coverUrl = selectedArtist!!.coverUrl
                ),
                accessToken = accessToken,
                instanceUrl = instanceUrl,
                tracks = selectedArtistTracks,
                isLoading = isLoadingAllTracks,
                error = allTracksError,
                currentMediaId = currentMediaId,
                playerIsPlaying = playerIsPlaying,
                controller = mediaController,
                onPlay = { queue ->
                    queue.firstOrNull()?.let { selected ->
                        if (!playHomeQueue(queue, selected)) {
                            Toast.makeText(context, context.getString(R.string.main_100), Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onShuffle = { queue ->
                    queue.firstOrNull()?.let { selected ->
                        if (!playHomeQueue(queue, selected, shuffle = true)) {
                            Toast.makeText(context, context.getString(R.string.main_103), Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onDisableShuffle = { mediaController?.shuffleModeEnabled = false },
                onTrackClick = { queue, selected ->
                    if (!playHomeQueue(queue, selected)) {
                        Toast.makeText(context, context.getString(R.string.main_100), Toast.LENGTH_SHORT).show()
                    }
                },
                onTrackMenu = onTrackMenu,
                onDownloadTrack = onDownloadTrack,
                isArtist = true
            )
        } else if (showAllPlaylists) {
            AllPlaylistsScreen(
                albums = allPlaylistAlbums,
                isLoading = isLoadingAllAlbums,
                hasMore = hasMoreAllAlbums,
                error = allAlbumsError,
                onAlbumClick = { album ->
                    showAllPlaylists = false
                    onOpenPlaylist(album)
                }
            )
        } else if (showAllArtists) {
            AllArtistsScreen(
                artists = allArtists,
                isLoading = isLoadingAllTracks,
                hasMore = hasMoreAllTracks,
                error = allTracksError,
                onArtistClick = { selectedArtist = it }
            )
        } else if (showAllTracks) {
            AllTracksScreen(
                tracks = allTracks,
                isLoading = isLoadingAllTracks,
                hasMore = hasMoreAllTracks,
                error = allTracksError,
                currentMediaId = currentMediaId,
                playerIsPlaying = playerIsPlaying,
                onBack = {
                    onAllTracksVisibilityChanged(false)
                },
                onTrackClick = { selectedTrack ->
                    val controller = mediaController

                    if (controller == null) {
                        Toast.makeText(
                            context,
                            context.getString(R.string.main_19),
                            Toast.LENGTH_SHORT
                        ).show()
                    } else if (!playHomeQueue(allTracks, selectedTrack)) {
                        Toast.makeText(
                            context,
                            context.getString(R.string.main_20),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onTrackMenu = onTrackMenu
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = 12.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(32.dp)
            ) {

                // Недавно добавленные
                item {
                    RecentTracksSection(
                        tracks = tracks,
                        isLoading = isLoading,
                        currentMediaId = currentMediaId,
                        playerIsPlaying = playerIsPlaying,
                        onShuffle = {
                            val shuffledTracks = tracks.shuffled()
                            val controller = mediaController

                            when {
                                shuffledTracks.isEmpty() -> {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.main_104),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                controller == null -> {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.main_19),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                !playHomeQueue(shuffledTracks, shuffledTracks.first()) -> {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.main_20),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        onOpenAll = {
                            onAllTracksVisibilityChanged(true)
                        },
                        onTrackClick = { selectedTrack ->
                            val controller = mediaController

                            if (controller == null) {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.main_19),
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else if (!playHomeQueue(tracks, selectedTrack)) {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.main_20),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        onTrackMenu = onTrackMenu
                    )
                }

                // Подкасты активного аккаунта
                if (podcastTracks.isNotEmpty() && !offlineModeEnabled) {
                    item {
                        PodcastSection(
                            track = podcastTracks.first(),
                            currentMediaId = currentMediaId,
                            playerIsPlaying = playerIsPlaying,
                            onOpenAll = {
                                showAllPodcasts = true
                
                                onNestedPageChanged(
                                    context.getString(R.string.podcasts_title)
                                ) {
                                    showAllPodcasts = false
                                    onNestedPageChanged(null, null)
                                }
                            },
                            onTrackClick = { track ->
                                if (!playHomeQueue(podcastTracks, track)) {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.main_20),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            onTrackMenu = onTrackMenu
                        )
                    }
                }

                // Плейлисты
                item {
                    PlaylistsSection(
                        albums = homeAlbums,
                        onOpenAll = {
                            showAllPlaylists = true
                            showAllArtists = false
                            selectedArtist = null
                        },
                        onAlbumClick = onOpenPlaylist
                    )
                }

                // Исполнители
                item {
                    ArtistsSection(
                        artists = artists,
                        onOpenAll = {
                            showAllArtists = true
                            showAllPlaylists = false
                            selectedArtist = null
                        },
                        onArtistClick = {
                            selectedArtist = OpenVkArtist(
                                name = it.artist,
                                coverUrl = it.coverUrl
                            )
                        }
                    )
                }


                if (
                    !isLoading &&
                    tracks.isEmpty() &&
                    homeAlbums.isEmpty()
                ) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.MusicNote,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = loadError
                                    ?: stringResource(R.string.main_105),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
