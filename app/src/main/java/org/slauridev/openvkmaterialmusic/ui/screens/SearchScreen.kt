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
internal fun SearchScreen(
    accessToken: String?,
    instanceUrl: String?,
    currentUserId: Long,
    mediaController: MediaController?,
    currentMediaId: String?,
    playerIsPlaying: Boolean,
    onNestedPageChanged: (String?, (() -> Unit)?) -> Unit,
    onTrackMenu: (OpenVkAudio) -> Unit
) {
    val context = LocalContext.current
    val downloadManager = remember(context) { DownloadManager.get(context) }
    val downloadHistory by downloadManager.history.collectAsState()
    val localSearchEntries = remember(downloadHistory, instanceUrl) {
        val key = instanceUrl?.takeIf { it.isNotBlank() }?.let {
            DownloadStorage(context).instanceKey(it)
        }
        if (key == null) emptyList() else downloadHistory.filter { it.instanceKey == key }
    }
    val localSearchTracks = remember(localSearchEntries, context) {
        localSearchEntries.map { it.toDownloadedAudio(context) }
    }
    var query by rememberSaveable { mutableStateOf("") }
    var selectedTypeIndex by rememberSaveable { mutableIntStateOf(1) }
    var hideExplicit by rememberSaveable { mutableStateOf(false) }
    var searchResults by remember { mutableStateOf<List<OpenVkAudio>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }
    var selectedAlbum by remember { mutableStateOf<OpenVkAlbum?>(null) }
    var selectedArtist by remember { mutableStateOf<OpenVkArtist?>(null) }
    var collectionTracks by remember { mutableStateOf<List<OpenVkAudio>>(emptyList()) }
    var isLoadingCollection by remember { mutableStateOf(false) }
    var collectionError by remember { mutableStateOf<String?>(null) }
    var refreshRevision by remember { mutableIntStateOf(0) }
    val selectedType = GlobalSearchType.entries[selectedTypeIndex]
    val motionScheme = MaterialTheme.motionScheme
    val visibleTracks = remember(searchResults, hideExplicit) {
        if (hideExplicit) searchResults.filterNot { it.isExplicit } else searchResults
    }
    val visibleLocalTracks = remember(localSearchTracks, query, hideExplicit) {
        localSearchTracks.filter { track ->
            val matchesQuery = query.isBlank() ||
                track.title.contains(query, ignoreCase = true) ||
                track.artist.contains(query, ignoreCase = true) ||
                track.albumTitle.orEmpty().contains(query, ignoreCase = true)
            matchesQuery && (!hideExplicit || !track.isExplicit)
        }
    }
    val visibleLocalEntries = remember(localSearchEntries, visibleLocalTracks) {
        visibleLocalTracks.mapNotNull { track ->
            localSearchEntries.firstOrNull {
                it.ownerId == track.ownerId && it.audioId == track.id
            }
        }
    }
    val visibleCollectionTracks = remember(collectionTracks, hideExplicit) {
        if (hideExplicit) collectionTracks.filterNot { it.isExplicit } else collectionTracks
    }
    val foundPlaylists = remember(searchResults) {
        searchResults.mapNotNull { track ->
            val albumId = track.albumId ?: return@mapNotNull null
            val albumTitle = track.albumTitle?.takeIf { it.isNotBlank() }
                ?: return@mapNotNull null
            OpenVkAlbum(
                id = albumId,
                ownerId = track.ownerId,
                title = albumTitle,
                artist = track.artist,
                coverUrl = track.coverUrl
            )
        }.distinctBy { it.ownerId to it.id }
    }
    val foundArtists = remember(searchResults) {
        searchResults
            .filter { it.artist.isNotBlank() }
            .groupBy { it.artist.trim() }
            .map { (name, tracks) ->
                OpenVkArtist(
                    name = name,
                    coverUrl = tracks.firstNotNullOfOrNull { it.coverUrl }
                )
            }
            .sortedBy { it.name.lowercase() }
    }

    val nestedPageBack = remember(selectedAlbum, selectedArtist) {
        if (selectedAlbum != null || selectedArtist != null) {
            {
                selectedAlbum = null
                selectedArtist = null
            }
        } else {
            null
        }
    }

    SideEffect {
        val title = selectedAlbum?.title ?: selectedArtist?.name
        onNestedPageChanged(title, nestedPageBack)
    }

    BackHandler(enabled = selectedAlbum != null || selectedArtist != null) {
        selectedAlbum = null
        selectedArtist = null
    }

    LaunchedEffect(query, selectedType, accessToken, instanceUrl, selectedAlbum, selectedArtist, refreshRevision) {
        if (selectedAlbum != null || selectedArtist != null) return@LaunchedEffect
        if (selectedType == GlobalSearchType.DOWNLOADS) {
            searchResults = emptyList()
            searchError = null
            isSearching = false
            return@LaunchedEffect
        }

        if (
            query.isBlank() ||
            accessToken.isNullOrBlank() ||
            instanceUrl.isNullOrBlank()
        ) {
            searchResults = emptyList()
            searchError = null
            isSearching = false
            return@LaunchedEffect
        }

        delay(400)
        isSearching = true
        searchError = null

        val result = OpenVkApiClient(instanceUrl).searchAudio(
            accessToken = accessToken,
            query = query.trim(),
            count = 50,
            performerOnly = selectedType == GlobalSearchType.ARTISTS
        )

        result.onSuccess {
            searchResults = it
        }.onFailure {
            searchResults = emptyList()
            searchError = it.message ?: context.getString(R.string.main_156)
        }

        isSearching = false
    }

    LaunchedEffect(selectedAlbum, selectedArtist, accessToken, instanceUrl, refreshRevision) {
        val album = selectedAlbum
        val artist = selectedArtist

        if (album == null && artist == null) {
            collectionTracks = emptyList()
            collectionError = null
            isLoadingCollection = false
            return@LaunchedEffect
        }

        if (accessToken.isNullOrBlank() || instanceUrl.isNullOrBlank()) {
            collectionError = context.getString(R.string.main_144)
            return@LaunchedEffect
        }

        isLoadingCollection = true
        collectionTracks = emptyList()
        collectionError = null

        val api = OpenVkApiClient(instanceUrl)
        if (artist != null) {
            val result = api.searchAudio(
                accessToken = accessToken,
                query = artist.name,
                count = 100,
                performerOnly = true
            )
            result.onSuccess { tracks ->
                collectionTracks = tracks.filter { track ->
                    track.artist.contains(artist.name, ignoreCase = true)
                }
            }.onFailure {
                collectionError = it.message ?: context.getString(R.string.main_157)
            }
        } else {
            val targetAlbum = album!!
            val loadedTracks = mutableListOf<OpenVkAudio>()
            var offset = 0
            while (true) {
                val result = api.getRecentAudio(
                    accessToken = accessToken,
                    count = 100,
                    offset = offset,
                    ownerId = targetAlbum.ownerId,
                    albumId = targetAlbum.id
                )
                if (result.isFailure) {
                    collectionError = result.exceptionOrNull()?.message
                        ?: context.getString(R.string.main_157)
                    break
                }
                val page = result.getOrNull().orEmpty()
                if (page.isEmpty()) break
                loadedTracks += page
                offset += page.size
                if (page.size < 100) break
            }
            collectionTracks = loadedTracks.distinctBy { it.ownerId to it.id }
        }

        isLoadingCollection = false
    }

    fun startPlayback(
        queue: List<OpenVkAudio>,
        selectedTrack: OpenVkAudio,
        shuffle: Boolean = false
    ) {
        when {
            queue.isEmpty() -> Toast.makeText(
                context,
                context.getString(R.string.main_104),
                Toast.LENGTH_SHORT
            ).show()
            mediaController == null -> Toast.makeText(
                context,
                context.getString(R.string.main_19),
                Toast.LENGTH_SHORT
            ).show()
            mediaController?.playTracks(queue, selectedTrack, shuffle) != true -> Toast.makeText(
                context,
                context.getString(R.string.main_20),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val activeCollection = selectedAlbum
    val activeArtist = selectedArtist

    if (activeCollection != null || activeArtist != null) {
        val artist = activeArtist
        val album = activeCollection ?: OpenVkAlbum(
            id = 0L,
            ownerId = 0L,
            title = artist!!.name,
            artist = "",
            coverUrl = artist.coverUrl
        )

        val collectionRefreshState = rememberPullToRefreshState()
        PullToRefreshBox(
            modifier = Modifier.fillMaxSize(),
            state = collectionRefreshState,
            isRefreshing = isLoadingCollection,
            onRefresh = { refreshRevision++ },
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    state = collectionRefreshState,
                    isRefreshing = isLoadingCollection,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        ) {
        PlaylistScreen(
            album = album,
            accessToken = accessToken,
            instanceUrl = instanceUrl,
            currentUserId = currentUserId,
            onAlbumUpdated = { updated -> selectedAlbum = updated },
            onAlbumDeleted = { selectedAlbum = null },
            tracks = visibleCollectionTracks,
            isLoading = isLoadingCollection,
            error = collectionError,
            currentMediaId = currentMediaId,
            playerIsPlaying = playerIsPlaying,
            controller = mediaController,
            onPlay = { tracks ->
                tracks.firstOrNull()?.let { startPlayback(tracks, it) }
            },
            onShuffle = { tracks ->
                tracks.firstOrNull()?.let { startPlayback(tracks, it, shuffle = true) }
            },
            onDisableShuffle = {
                mediaController?.shuffleModeEnabled = false
            },
            onTrackClick = { tracks, track ->
                startPlayback(tracks, track)
            },
            onTrackMenu = onTrackMenu,
            isArtist = artist != null,
            onBack = null,
            downloadSnapshotTracks = collectionTracks
        )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp)
    ) {
        DockedSearchBar(
            query = query,
            onQueryChange = { query = it },
            onSearch = {},
            active = false,
            onActiveChange = {},
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.main_158)) },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = stringResource(R.string.main_2))
            },
            trailingIcon = {
                val explicitIconTint = if (hideExplicit) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.primary
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { hideExplicit = !hideExplicit }) {
                        Box(
                            modifier = Modifier.size(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_explicit),
                                contentDescription = if (hideExplicit) {
                                    stringResource(R.string.main_159)
                                } else {
                                    stringResource(R.string.main_160)
                                },
                                tint = explicitIconTint,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (hideExplicit) {
                                Canvas(Modifier.fillMaxSize()) {
                                    drawLine(
                                        color = explicitIconTint,
                                        start = Offset(size.width * 0.12f, size.height * 0.88f),
                                        end = Offset(size.width * 0.88f, size.height * 0.12f),
                                        strokeWidth = 2.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    }
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.main_161))
                        }
                    }
                }
            },
            content = {}
        )

        Spacer(Modifier.height(12.dp))

        PrimaryScrollableTabRow(
            selectedTabIndex = selectedTypeIndex,
            edgePadding = 0.dp
        ) {
            GlobalSearchType.entries.forEachIndexed { index, type ->
                Tab(
                    selected = selectedTypeIndex == index,
                    onClick = { selectedTypeIndex = index },
                    text = {
                        Text(
                            text = stringResource(type.titleRes),
                            maxLines = 1,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        when {
            query.isBlank() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        stringResource(R.string.main_162),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            isSearching && searchResults.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            searchError != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        searchError.orEmpty(),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            else -> {
                val resultCount = when (selectedType) {
                    GlobalSearchType.TRACKS -> visibleTracks.size
                    GlobalSearchType.DOWNLOADS -> visibleLocalTracks.size
                    GlobalSearchType.PLAYLISTS -> foundPlaylists.size
                    GlobalSearchType.ARTISTS -> foundArtists.size
                }

                if (resultCount == 0 && !isSearching) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            stringResource(R.string.main_121),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    val searchRefreshState = rememberPullToRefreshState()
                    PullToRefreshBox(
                        modifier = Modifier.fillMaxSize(),
                        state = searchRefreshState,
                        isRefreshing = isSearching,
                        onRefresh = {
                            if (query.isNotBlank() && selectedType != GlobalSearchType.DOWNLOADS) refreshRevision++
                        },
                        indicator = {
                            PullToRefreshDefaults.LoadingIndicator(
                                state = searchRefreshState,
                                isRefreshing = isSearching,
                                modifier = Modifier.align(Alignment.TopCenter)
                            )
                        }
                    ) {
                    AnimatedContent(
                        targetState = selectedType,
                        transitionSpec = {
                            (fadeIn(motionScheme.fastEffectsSpec()) +
                                scaleIn(
                                    animationSpec = motionScheme.fastSpatialSpec(),
                                    initialScale = 0.99f
                                )) togetherWith
                                (fadeOut(motionScheme.fastEffectsSpec()) +
                                    scaleOut(
                                        animationSpec = motionScheme.fastSpatialSpec(),
                                        targetScale = 0.99f
                                    ))
                        },
                        label = "search_type_content"
                    ) { searchType ->
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            when (searchType) {
                            GlobalSearchType.TRACKS -> {
                                items(
                                    items = visibleTracks,
                                    key = { "${it.ownerId}_${it.id}" }
                                ) { track ->
                                    Box(Modifier.animateItem()) {
                                        SearchTrackRow(
                                            track = track,
                                            currentMediaId = currentMediaId,
                                            playerIsPlaying = playerIsPlaying,
                                            onClick = { startPlayback(visibleTracks, track) },
                                            onMenu = { onTrackMenu(track) }
                                        )
                                    }
                                }
                            }

                            GlobalSearchType.DOWNLOADS -> {
                                items(
                                    items = visibleLocalTracks,
                                    key = { "local_${it.ownerId}_${it.id}" }
                                ) { track ->
                                    Box(Modifier.animateItem()) {
                                        SearchTrackRow(
                                            track = track,
                                            currentMediaId = currentMediaId,
                                            playerIsPlaying = playerIsPlaying,
                                            onClick = {
                                                val selectedEntry = visibleLocalEntries.firstOrNull {
                                                    it.ownerId == track.ownerId && it.audioId == track.id
                                                }
                                                if (selectedEntry == null ||
                                                    mediaController?.playDownloadedTracks(
                                                        context,
                                                        visibleLocalEntries,
                                                        selectedEntry
                                                    ) != true
                                                ) {
                                                    Toast.makeText(context, context.getString(R.string.main_102), Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            onMenu = { onTrackMenu(track) }
                                        )
                                    }
                                }
                            }

                            GlobalSearchType.PLAYLISTS -> {
                                items(
                                    items = foundPlaylists,
                                    key = { "${it.ownerId}_${it.id}" }
                                ) { album ->
                                    Box(Modifier.animateItem()) {
                                        SearchCollectionRow(
                                            title = album.title,
                                            subtitle = album.artist,
                                            coverUrl = album.coverUrl,
                                            circular = false,
                                            onClick = { selectedAlbum = album }
                                        )
                                    }
                                }
                            }

                            GlobalSearchType.ARTISTS -> {
                                items(
                                    items = foundArtists,
                                    key = { it.name }
                                ) { artist ->
                                    Box(Modifier.animateItem()) {
                                        SearchCollectionRow(
                                            title = artist.name,
                                            subtitle = stringResource(R.string.main_118),
                                            coverUrl = artist.coverUrl,
                                            circular = true,
                                            onClick = { selectedArtist = artist }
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
        }
    }
}

@Composable
private fun SearchTrackRow(
    track: OpenVkAudio,
    currentMediaId: String?,
    playerIsPlaying: Boolean,
    onClick: () -> Unit,
    onMenu: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val isCurrentTrack = currentMediaId == "${track.ownerId}_${track.id}"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isCurrentTrack) colors.primaryContainer.copy(alpha = 0.34f)
                else Color.Transparent
            )
            .clickable(onClick = onClick)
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
                text = track.artist,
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
        IconButton(onClick = onMenu, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.MoreHoriz, contentDescription = stringResource(R.string.main_140), tint = colors.onSurfaceVariant)
        }
    }
}
