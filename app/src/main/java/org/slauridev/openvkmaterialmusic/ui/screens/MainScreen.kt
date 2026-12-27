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
private fun TabIndicatorScope.FancySearchTabIndicator(index: Int) {
    val indicatorColors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary
    )
    val indicatorColor by animateColorAsState(
        indicatorColors[index % indicatorColors.size],
        label = "search-tab-indicator"
    )

    Box(
        Modifier.tabIndicatorLayout { measurable, constraints, tabPositions ->
            val indicatorStart = tabPositions[index].left.roundToPx()
            val indicatorEnd = tabPositions[index].right.roundToPx()
            val indicatorWidth = (indicatorEnd - indicatorStart).coerceAtLeast(0)
            val placeable = measurable.measure(
                constraints.copy(maxWidth = indicatorWidth, minWidth = indicatorWidth)
            )
            layout(constraints.maxWidth, constraints.maxHeight) {
                placeable.place(indicatorStart, 0)
            }
        }
            .padding(5.dp)
            .fillMaxSize()
            .drawWithContent {
                drawRoundRect(
                    color = indicatorColor,
                    cornerRadius = CornerRadius(5.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
    )
}

private enum class MainTab(
    val titleRes: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    HOME(R.string.main_1, Icons.Default.Home),
    SEARCH(R.string.main_2, Icons.Default.Search),
    LIBRARY(R.string.main_3, Icons.Default.LibraryMusic),
    PROFILE(R.string.main_4, Icons.Default.Person)
}

internal enum class PlaylistSortMode(val titleRes: Int) {
    ORDER(R.string.main_5),
    DURATION(R.string.main_6),
    TITLE(R.string.main_7)
}

internal const val DOWNLOADED_PLAYLIST_ID = -1L

private fun DownloadHistoryEntry.toDownloadedAudio(context: android.content.Context): OpenVkAudio {
    val localCover = DownloadStorage(context).coverFile(instanceKey, ownerId, audioId)
        .takeIf { it.isFile }?.let { Uri.fromFile(it).toString() }
    return OpenVkAudio(
        id = audioId,
        ownerId = ownerId,
        artist = artist,
        title = title,
        duration = duration,
        date = date ?: downloadedAt / 1000L,
        url = null,
        albumTitle = albumTitle,
        albumId = albumId,
        coverUrl = localCover,
        isExplicit = isExplicit
    )
}

private enum class GlobalSearchType(val titleRes: Int) {
    ARTISTS(R.string.main_8),
    TRACKS(R.string.main_9),
    DOWNLOADS(R.string.main_10),
    PLAYLISTS(R.string.main_11)
}

@Composable
fun MainScreen(
    accessToken: String? = null,
    instanceUrl: String? = null,
    onLogout: () -> Unit,
    onAddAccount: () -> Unit,
    onSwitchAccount: (Int) -> Unit
) {
    var showAllTracks by rememberSaveable {
        mutableStateOf(false)
    }
    var selectedAlbum by remember {
        mutableStateOf<OpenVkAlbum?>(null)
    }
    var nestedPageTitle by remember { mutableStateOf<String?>(null) }
    var nestedPageBack by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showFullPlayer by rememberSaveable {
        mutableStateOf(false)
    }
    var showPlayerSettings by rememberSaveable { mutableStateOf(false) }
    var showAppearanceSettings by rememberSaveable { mutableStateOf(false) }
    var showOfflineSettings by rememberSaveable { mutableStateOf(false) }
    var showOtherSettings by rememberSaveable { mutableStateOf(false) }
    var showLanguageSettings by rememberSaveable { mutableStateOf(false) }
    var showMemorySettings by rememberSaveable { mutableStateOf(false) }
    var showIconSettings by rememberSaveable { mutableStateOf(false) }
    var playerSettings by remember { mutableStateOf(PlayerSettings()) }
    var selectedTrackForActions by remember { mutableStateOf<OpenVkAudio?>(null) }
    var savedAudioKeys by remember(accessToken, instanceUrl) { mutableStateOf<Set<String>>(emptySet()) }
    var favoriteUpdateInProgress by remember { mutableStateOf(false) }
    var artistNavigationRequest by remember { mutableStateOf<OpenVkArtist?>(null) }
    var lyricsCloseRevision by remember { mutableIntStateOf(0) }
    var showAccountSwitcherMenu by remember { mutableStateOf(false) }

    BackHandler(enabled = showAccountSwitcherMenu) {
        showAccountSwitcherMenu = false
    }

    BackHandler(enabled = showFullPlayer) {
        showFullPlayer = false
    }

    BackHandler(enabled = showAllTracks && !showFullPlayer) {
        showAllTracks = false
    }

    BackHandler(enabled = selectedAlbum != null && !showFullPlayer) {
        selectedAlbum = null
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var scrollOffset by remember { mutableFloatStateOf(0f) }
    var showProfileSheet by remember { mutableStateOf(false) }

    val accountMenuBlurRadius by animateFloatAsState(
        targetValue = if (showAccountSwitcherMenu) 22f else 0f,
        animationSpec = tween(if (showAccountSwitcherMenu) 190 else 150),
        label = "account-menu-background-blur"
    )
    var showDownloadCenter by rememberSaveable { mutableStateOf(false) }
    var userProfile by remember {
    mutableStateOf<OpenVkUser?>(null)
}

    val currentTab = MainTab.entries[selectedTab]
    val activeStatsAccount = remember(instanceUrl, userProfile?.id) {
        if (!instanceUrl.isNullOrBlank() && (userProfile?.id ?: 0L) > 0L) {
            runCatching {
                PlaybackStatsAccount.create(instanceUrl, userProfile!!.id)
            }.getOrNull()
        } else {
            null
        }
    }
    val colors = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme
    val context = LocalContext.current

    var miniPlayerDismissed by remember {
        mutableStateOf(PlaybackStateStore.isDismissed(context))
    }

    val mainScope = rememberCoroutineScope()
    val downloadManager = remember(context) { DownloadManager.get(context) }
    val downloadQueue by downloadManager.queue.collectAsState()
    val downloadHistory by downloadManager.history.collectAsState()
    val currentDownloadInstanceKey = remember(instanceUrl) {
        instanceUrl?.takeIf { it.isNotBlank() }?.let {
            DownloadStorage(context).instanceKey(it)
        }
    }
    val downloadedAudioKeys = remember(downloadHistory, currentDownloadInstanceKey) {
        if (currentDownloadInstanceKey == null) emptySet()
        else downloadHistory
            .filter { it.instanceKey == currentDownloadInstanceKey }
            .map { "${it.ownerId}_${it.audioId}" }
            .toSet()
    }
    val appearanceSettings by AppearanceSettingsManager.observe(context)
        .collectAsState(initial = AppearanceSettings())

    LaunchedEffect(context) {
        playerSettings = PlayerSettingsManager.load(context)
    }

    LaunchedEffect(accessToken, instanceUrl) {
        savedAudioKeys = emptySet()
        if (accessToken.isNullOrBlank() || instanceUrl.isNullOrBlank()) return@LaunchedEffect
        val api = OpenVkApiClient(instanceUrl)
        var offset = 0
        val loaded = mutableSetOf<String>()
        while (true) {
            val page = api.getRecentAudio(accessToken, count = 20, offset = offset).getOrNull() ?: break
            if (page.isEmpty()) break
            val before = loaded.size
            page.forEach { loaded.add("${it.ownerId}_${it.id}") }
            savedAudioKeys = loaded.toSet()
            offset += page.size
            if (page.size < 20 || loaded.size == before) break
        }
    }

    fun toggleSavedAudio(track: OpenVkAudio) {
        val token = accessToken
        val host = instanceUrl
        if (token.isNullOrBlank() || host.isNullOrBlank() || favoriteUpdateInProgress) return
        val key = "${track.ownerId}_${track.id}"
        val wasSaved = key in savedAudioKeys
        favoriteUpdateInProgress = true
        mainScope.launch {
            val api = OpenVkApiClient(host)
            val result = if (wasSaved) api.deleteAudio(token, track.ownerId, track.id)
            else api.addAudio(token, track.ownerId, track.id)
            result.onSuccess {
                savedAudioKeys = if (wasSaved) savedAudioKeys - key else savedAudioKeys + key
            }.onFailure {
                Toast.makeText(context, it.message ?: context.getString(R.string.main_12), Toast.LENGTH_SHORT).show()
            }
            favoriteUpdateInProgress = false
        }
    }

    fun enqueueTrackDownload(track: OpenVkAudio) {
        val host = instanceUrl
        if (host.isNullOrBlank()) {
            Toast.makeText(context, context.getString(R.string.main_13), Toast.LENGTH_SHORT).show()
            return
        }
        val added = downloadManager.enqueue(track, host)
        Toast.makeText(
            context,
            if (added) context.getString(R.string.main_14) else context.getString(R.string.main_15),
            Toast.LENGTH_SHORT
        ).show()
    }

    fun deleteTrackDownload(track: OpenVkAudio) {
        val key = downloadedAudioKeys
            .firstOrNull { it == "${track.ownerId}_${track.id}" }
            ?.let { downloadHistory.firstOrNull { entry ->
                entry.instanceKey == currentDownloadInstanceKey &&
                    entry.ownerId == track.ownerId &&
                    entry.audioId == track.id
            }?.key }

        if (key == null) {
            Toast.makeText(context, context.getString(R.string.main_16), Toast.LENGTH_SHORT).show()
            return
        }

        downloadManager.deleteDownloaded(key)
        Toast.makeText(context, context.getString(R.string.main_17), Toast.LENGTH_SHORT).show()
    }

    BackHandler(enabled = showPlayerSettings) { showPlayerSettings = false }
    BackHandler(enabled = showAppearanceSettings) { showAppearanceSettings = false }
    BackHandler(enabled = showOfflineSettings) { showOfflineSettings = false }
    BackHandler(enabled = showOtherSettings) { showOtherSettings = false }
    BackHandler(enabled = showMemorySettings) { showMemorySettings = false }
    BackHandler(enabled = showIconSettings) { showIconSettings = false }
    BackHandler(enabled = showDownloadCenter) { showDownloadCenter = false }

    BackHandler(enabled = selectedTrackForActions != null) { selectedTrackForActions = null }

    var mediaController by remember {
        mutableStateOf<MediaController?>(null)
    }
    var currentMediaId by remember { mutableStateOf<String?>(null) }
    var playerIsPlaying by remember { mutableStateOf(false) }

    DisposableEffect(mediaController) {
        val controller = mediaController
        if (controller == null) {
            currentMediaId = null
            playerIsPlaying = false
            onDispose { }
        } else {
            val listener = object : Player.Listener {
                override fun onEvents(player: Player, events: Player.Events) {
                    currentMediaId = player.currentMediaItem?.mediaId
                    playerIsPlaying = player.isPlaying
                    if (player.mediaItemCount > 0) {
                        miniPlayerDismissed = false
                    }
                }
            }
            currentMediaId = controller.currentMediaItem?.mediaId
            playerIsPlaying = controller.isPlaying
            if (controller.mediaItemCount > 0) {
                miniPlayerDismissed = false
            }
            controller.addListener(listener)
            onDispose { controller.removeListener(listener) }
        }
    }

    val controllerFuture = remember(context) {
        val sessionToken = SessionToken(
            context,
            ComponentName(
                context,
                PlaybackService::class.java
            )
        )

        MediaController.Builder(context, sessionToken)
            .buildAsync()
    }

    DisposableEffect(controllerFuture) {
        var disposed = false

        controllerFuture.addListener(
            {
                if (!disposed) {
                    mediaController = try {
                        controllerFuture.get()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        null
                    }
                }
            },
            ContextCompat.getMainExecutor(context)
        )

        onDispose {
            disposed = true
            MediaController.releaseFuture(controllerFuture)
            mediaController = null
        }
    }

    val fadeDistance = 160.dp
    val fadeDistancePx = with(androidx.compose.ui.platform.LocalDensity.current) {
        fadeDistance.toPx()
    }

    val progress = FastOutSlowInEasing.transform(
        (scrollOffset / fadeDistancePx).coerceIn(0f, 1f)
    )

    val scrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                scrollOffset = (scrollOffset - consumed.y).coerceAtLeast(0f)
                return Offset.Zero
            }
        }
    }

    var savedAccounts by remember {
        mutableStateOf<List<SavedAccount>>(emptyList())
    }

    var activeAccountId by remember {
        mutableIntStateOf(1)
    }

    var accountProfiles by remember {
        mutableStateOf<Map<Int, OpenVkUser>>(emptyMap())
    }

    LaunchedEffect(accessToken, instanceUrl) {
        showAllTracks = false
        selectedAlbum = null
        nestedPageTitle = null
        nestedPageBack = null

        val accounts = SessionManager.getAccounts(context)
        val activeId = SessionManager.getActiveAccountId(context)

        savedAccounts = accounts
        activeAccountId = activeId

        // Сначала отображаем локальный кэш
        // (профили, сохранённые ранее)
        val cachedProfiles = mutableMapOf<Int, OpenVkUser>()

        accounts.forEach { account ->
            if (account.firstName != null || account.lastName != null) {
                cachedProfiles[account.id] = OpenVkUser(
                    id = account.userId ?: 0L,
                    firstName = account.firstName ?: "",
                    lastName = account.lastName ?: "",
                    avatarUrl = account.avatarUrl
                )
            }
        }

        accountProfiles = cachedProfiles

        // Затем обновляем профили через сеть
        accounts.forEach { account ->
            try {
                val api = OpenVkApiClient(account.instanceUrl)
                val result = api.getCurrentUser(account.token)

                result.onSuccess { user ->
                    accountProfiles = accountProfiles + (account.id to user)

                    SessionManager.saveProfile(
                        context = context,
                        accountId = account.id,
                        userId = user.id,
                        firstName = user.firstName,
                        lastName = user.lastName,
                        avatarUrl = user.avatarUrl
                    )
                }.onFailure { error ->
                    error.printStackTrace()
                }
            } catch (error: Exception) {
                error.printStackTrace()
            }
        }
    }

    LaunchedEffect(accessToken, instanceUrl) {
        userProfile = null

        if (!accessToken.isNullOrBlank() && !instanceUrl.isNullOrBlank()) {
            // Загружаем локально сохранённый профиль
            val accounts = SessionManager.getAccounts(context)
            val activeId = SessionManager.getActiveAccountId(context)

            val savedAccount = accounts.find { it.id == activeId }

            if (savedAccount != null &&
                (savedAccount.firstName != null || savedAccount.lastName != null)
            ) {
                userProfile = OpenVkUser(
                    id = savedAccount.userId ?: 0L,
                    firstName = savedAccount.firstName ?: "",
                    lastName = savedAccount.lastName ?: "",
                    avatarUrl = savedAccount.avatarUrl
                )
            }

            // Пробуем обновить профиль через сеть
            try {
                val api = OpenVkApiClient(instanceUrl)
                val result = api.getCurrentUser(accessToken)

                result.onSuccess { user ->
                    userProfile = user

                    accountProfiles = accountProfiles + (activeId to user)

                    SessionManager.saveProfile(
                        context = context,
                        accountId = activeId,
                        userId = user.id,
                        firstName = user.firstName,
                        lastName = user.lastName,
                        avatarUrl = user.avatarUrl
                    )
                }.onFailure { error ->
                    error.printStackTrace()
                }
            } catch (error: Exception) {
                error.printStackTrace()
            }
        }
    }

    LaunchedEffect(activeStatsAccount) {
        PlaybackStatsAccountContext.currentAccount = activeStatsAccount
    }

    LaunchedEffect(userProfile) {
        println("OPENVK PROFILE: $userProfile")
    }

    SideEffect {
        val window = (context as? Activity)?.window ?: return@SideEffect

        WindowCompat.setDecorFitsSystemWindows(window, false)

        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT

        if (android.os.Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
        }

        val controller = WindowInsetsControllerCompat(
            window,
            window.decorView
        )

        controller.isAppearanceLightStatusBars =
            colors.background.luminance() > 0.5f

        controller.isAppearanceLightNavigationBars =
            colors.surface.luminance() > 0.5f
    }

    LaunchedEffect(currentTab) {
        if (currentTab != MainTab.HOME) {
            showAllTracks = false
            selectedAlbum = null
            nestedPageTitle = null
            nestedPageBack = null
        }
    }

    Box(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        accountMenuBlurRadius > 0.1f
                    ) {
                        val blurRadiusPx = accountMenuBlurRadius.dp.toPx()
                        renderEffect = android.graphics.RenderEffect
                            .createBlurEffect(
                                blurRadiusPx,
                                blurRadiusPx,
                                Shader.TileMode.CLAMP
                            )
                            .asComposeRenderEffect()
                    } else {
                        renderEffect = null
                    }
                }
        ) {

        Scaffold(
        containerColor = colors.background,
        topBar = {
            if (
                !showFullPlayer &&
                !showPlayerSettings &&
                !showAppearanceSettings &&
                !showOfflineSettings &&
                !showOtherSettings &&
                !showLanguageSettings &&
                !showMemorySettings &&
                !showIconSettings
            ) MainTopBar(
                title = stringResource(currentTab.titleRes),
                fadeProgress = progress,
                avatarUrl = userProfile?.avatarUrl,
                hasDownloads = downloadQueue.isNotEmpty() || downloadHistory.isNotEmpty(),
                activeDownloadProgress = downloadQueue.firstOrNull {
                    it.status == DownloadStatus.DOWNLOADING
                }?.progress,
                onDownloadsClick = { showDownloadCenter = true },
                showAllTracks = showAllTracks || selectedAlbum != null || nestedPageTitle != null,
                backTitle = nestedPageTitle ?: selectedAlbum?.title ?: stringResource(R.string.main_18),
                onProfileClick = {
                    showProfileSheet = true
                },
                onBackClick = {
                    when {
                        nestedPageBack != null -> nestedPageBack?.invoke()
                        selectedAlbum != null -> selectedAlbum = null
                        else -> showAllTracks = false
                    }
                }
            )
        },
        bottomBar = {
            if (!showFullPlayer) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Column {
                if (!miniPlayerDismissed) {
                    MiniPlayer(
                        controller = mediaController,
                        settings = playerSettings,
                        onOpenFullPlayer = { showFullPlayer = true },
                        onClose = {
                            PlaybackStateStore.clear(context)
                            miniPlayerDismissed = true

                            mediaController?.stop()
                            mediaController?.clearMediaItems()
                        }
                    )
                }

                    ShortNavigationBar(
                        containerColor = Color.Transparent,
                        contentColor = colors.onSurface,
                        arrangement = ShortNavigationBarArrangement.EqualWeight
                    ) {
                        MainTab.entries.forEachIndexed { index, tab ->
                            ShortNavigationBarItem(
                                selected = selectedTab == index,
                                onClick = {
                                    showLanguageSettings = false
                                    selectedTab = index
                                    scrollOffset = 0f
                                },
                                modifier = if (tab == MainTab.PROFILE) {
                                    Modifier.pointerInput(Unit) {
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = false)
                                            val longPress = awaitLongPressOrCancellation(down.id)
                                            if (longPress != null) {
                                                longPress.consume()
                                                showAccountSwitcherMenu = true
                                                do {
                                                    val event = awaitPointerEvent()
                                                    event.changes.forEach { it.consume() }
                                                } while (event.changes.any { it.pressed })
                                            }
                                        }
                                    }
                                } else Modifier,
                                icon = {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(imageVector = tab.icon, contentDescription = null)
                                        if (tab == MainTab.PROFILE) {
                                            AccountQuickSwitcherMenu(
                                                expanded = showAccountSwitcherMenu,
                                                accounts = savedAccounts,
                                                accountProfiles = accountProfiles,
                                                activeAccountId = activeAccountId,
                                                onDismiss = { showAccountSwitcherMenu = false },
                                                onAddAccount = {
                                                    showAccountSwitcherMenu = false
                                                    onAddAccount()
                                                },
                                                onSwitchAccount = { accountId ->
                                                    showAccountSwitcherMenu = false
                                                    onSwitchAccount(accountId)
                                                }
                                            )
                                        }
                                    }
                                },
                                label = { Text(stringResource(tab.titleRes)) },
                                iconPosition = NavigationItemIconPosition.Top,
                                colors = ShortNavigationBarItemDefaults.colors(
                                    selectedIconColor = colors.onSecondaryContainer,
                                    selectedTextColorTopIconPosition = colors.onSecondaryContainer,
                                    selectedTextColorStartIconPosition = colors.onSecondaryContainer,
                                    selectedIndicatorColor = colors.secondaryContainer,
                                    unselectedIconColor = colors.onSurfaceVariant,
                                    unselectedTextColor = colors.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
            }
        },
        ) { innerPadding ->
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .nestedScroll(scrollConnection)
                    ) {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                (fadeIn(animationSpec = tween(100)) +
                                    scaleIn(
                                        animationSpec = tween(140),
                                        initialScale = 0.99f
                                    )) togetherWith
                                    (fadeOut(animationSpec = tween(80)) +
                                        scaleOut(
                                            animationSpec = tween(120),
                                            targetScale = 0.99f
                                        ))
                            },
                            label = "main_tab_transition"
                        ) { tab ->
                            when (tab) {
                            MainTab.HOME -> HomeScreen(
                                showAllTracks = showAllTracks,
                                onAllTracksVisibilityChanged = {
                                    showAllTracks = it
                                },
                                selectedAlbum = selectedAlbum,
                                onOpenPlaylist = {
                                    selectedAlbum = it
                                    showAllTracks = false
                                },
                                onAlbumUpdated = { selectedAlbum = it },
                                onClosePlaylist = { selectedAlbum = null },
                                mediaController = mediaController,
                                accessToken = accessToken,
                                instanceUrl = instanceUrl,
                                currentUserId = userProfile?.id ?: 0L,
                                currentMediaId = currentMediaId,
                                playerIsPlaying = playerIsPlaying,
                                onNestedPageChanged = { title, onBack ->
                                    nestedPageTitle = title
                                    nestedPageBack = onBack
                                },
                                onTrackMenu = { selectedTrackForActions = it },
                                onDownloadTrack = { track ->
                                    if ("${track.ownerId}_${track.id}" in downloadedAudioKeys) deleteTrackDownload(track)
                                    else enqueueTrackDownload(track)
                                },
                                artistNavigationRequest = artistNavigationRequest,
                                onArtistNavigationHandled = { artistNavigationRequest = null }
                            )
                            MainTab.SEARCH -> SearchScreen(
                                accessToken = accessToken,
                                instanceUrl = instanceUrl,
                                currentUserId = userProfile?.id ?: 0L,
                                mediaController = mediaController,
                                currentMediaId = currentMediaId,
                                playerIsPlaying = playerIsPlaying,
                                onNestedPageChanged = { title, onBack ->
                                    nestedPageTitle = title
                                    nestedPageBack = onBack
                                },
                                onTrackMenu = { selectedTrackForActions = it }
                            )
                            MainTab.LIBRARY -> LibraryScreen(
                                accessToken = accessToken,
                                instanceUrl = instanceUrl,
                                userId = userProfile?.id ?: 0L,
                                controller = mediaController,
                                currentMediaId = currentMediaId,
                                playerIsPlaying = playerIsPlaying,
                                onNestedPageChanged = { title, onBack ->
                                    nestedPageTitle = title
                                    nestedPageBack = onBack
                                },
                                onTrackMenu = { selectedTrackForActions = it },
                                onDownloadTrack = { track ->
                                    if ("${track.ownerId}_${track.id}" in downloadedAudioKeys) deleteTrackDownload(track)
                                    else enqueueTrackDownload(track)
                                }
                            )
                            MainTab.PROFILE -> ProfileScreen(
                                user = userProfile,
                                statsAccount = activeStatsAccount,
                                accessToken = accessToken,
                                instanceUrl = instanceUrl,
                                trackCount = savedAudioKeys.size
                            )
                            }
                        }
                    }


                AnimatedVisibility(
                    visible = showFullPlayer && mediaController != null,
                    modifier = Modifier.fillMaxSize(),
                    enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                        slideInVertically(motionScheme.slowSpatialSpec()) { it / 6 },
                    exit = fadeOut(motionScheme.fastEffectsSpec()) +
                        slideOutVertically(motionScheme.fastSpatialSpec()) { it / 6 }
                ) {
                    mediaController?.let { controller ->
                        FullScreenPlayer(
                            controller = controller,
                            settings = playerSettings,
                            savedAudioKeys = savedAudioKeys,
                            downloadedAudioKeys = downloadedAudioKeys,
                            downloadHistory = downloadHistory,
                            favoriteUpdateInProgress = favoriteUpdateInProgress,
                            lyricsCloseRevision = lyricsCloseRevision,
                            onToggleSavedAudio = { track -> toggleSavedAudio(track) },
                            onTrackMenu = { selectedTrackForActions = it },
                            onDownloadTrack = { track ->
                                if ("${track.ownerId}_${track.id}" in downloadedAudioKeys) {
                                    deleteTrackDownload(track)
                                } else {
                                    enqueueTrackDownload(track)
                                }
                            },
                            onClose = {
                                showFullPlayer = false
                            }
                        )
                    }
                }

                selectedTrackForActions?.let { track ->
                    TrackActionsBottomSheet(
                        track = track,
                        isSavedAudio = "${track.ownerId}_${track.id}" in savedAudioKeys,
                        isDownloaded = "${track.ownerId}_${track.id}" in downloadedAudioKeys,
                        favoriteUpdateInProgress = favoriteUpdateInProgress,
                        onDismiss = { selectedTrackForActions = null },
                        onPlay = {
                            val controller = mediaController
                            if (controller == null) {
                                Toast.makeText(context, context.getString(R.string.main_19), Toast.LENGTH_SHORT).show()
                            } else if (!controller.playTracks(listOf(track), track)) {
                                Toast.makeText(context, context.getString(R.string.main_20), Toast.LENGTH_SHORT).show()
                            }
                            selectedTrackForActions = null
                        },
                        onToggleSavedAudio = { toggleSavedAudio(track) },
                        onDownloadTrack = {
                            if ("${track.ownerId}_${track.id}" in downloadedAudioKeys) {
                                deleteTrackDownload(track)
                            } else {
                                enqueueTrackDownload(track)
                            }
                            selectedTrackForActions = null
                        },
                        onOpenAlbum = {
                            val albumId = track.albumId
                            val albumTitle = track.albumTitle?.takeIf { it.isNotBlank() }
                            if (albumId != null && albumTitle != null) {
                                selectedAlbum = OpenVkAlbum(
                                    id = albumId,
                                    ownerId = track.ownerId,
                                    title = albumTitle,
                                    artist = track.artist,
                                    coverUrl = track.coverUrl
                                )
                                selectedTab = 0
                                showAllTracks = false
                                artistNavigationRequest = null
                            }
                            selectedTrackForActions = null
                        },
                        onOpenArtist = {
                            artistNavigationRequest = OpenVkArtist(track.artist, track.coverUrl)
                            selectedAlbum = null
                            selectedTab = 0
                            showAllTracks = false
                            selectedTrackForActions = null
                        },
                        onDeleteLyrics = {
                            context.getSharedPreferences("lyrics_cache", android.content.Context.MODE_PRIVATE)
                                .edit().remove("selected_${track.ownerId}_${track.id}").apply()
                            if (currentMediaId == "${track.ownerId}_${track.id}") lyricsCloseRevision++
                            selectedTrackForActions = null
                        }
                    )
                }

                AnimatedVisibility(
                    visible = showPlayerSettings,
                    modifier = Modifier.fillMaxSize(),
                    enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                        slideInVertically(motionScheme.defaultSpatialSpec()) { it / 6 },
                    exit = fadeOut(motionScheme.fastEffectsSpec()) +
                        slideOutVertically(motionScheme.fastSpatialSpec()) { it / 6 }
                ) {
                    PlayerSettingsScreen(
                        controller = mediaController,
                        onBack = { showPlayerSettings = false },
                        onDone = {
                            showPlayerSettings = false
                            showFullPlayer = true
                        },
                        onSettingsChanged = { playerSettings = it }
                    )
                }

                AnimatedVisibility(
                    visible = showAppearanceSettings,
                    modifier = Modifier.fillMaxSize(),
                    enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                        slideInVertically(motionScheme.defaultSpatialSpec()) { it / 6 },
                    exit = fadeOut(motionScheme.fastEffectsSpec()) +
                        slideOutVertically(motionScheme.fastSpatialSpec()) { it / 6 }
                ) {
                    AppearanceSettingsScreen(
                        onBack = { showAppearanceSettings = false }
                    )
                }

                AnimatedVisibility(
                    visible = showOtherSettings,
                    modifier = Modifier.fillMaxSize(),
                    enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                        slideInVertically(motionScheme.defaultSpatialSpec()) { it / 6 },
                    exit = fadeOut(motionScheme.fastEffectsSpec()) +
                        slideOutVertically(motionScheme.fastSpatialSpec()) { it / 6 }
                ) {
                    OtherSettingsScreen(
                        onBack = { showOtherSettings = false },
                        onLanguageClick = {
                            showOtherSettings = false
                            showLanguageSettings = true
                        },
                        onMemoryClick = {
                            showOtherSettings = false
                            showMemorySettings = true
                        },
                        onIconClick = {
                            showOtherSettings = false
                            showIconSettings = true
                        }
                    )
                }

                AnimatedVisibility(
                    visible = showIconSettings,
                    modifier = Modifier.fillMaxSize(),
                    enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                        slideInVertically(motionScheme.defaultSpatialSpec()) { it / 6 },
                    exit = fadeOut(motionScheme.fastEffectsSpec()) +
                        slideOutVertically(motionScheme.fastSpatialSpec()) { it / 6 }
                ) {
                    AppIconSettingsScreen(
                        onBack = { showIconSettings = false }
                    )
                }

                AnimatedVisibility(
                    visible = showMemorySettings,
                    modifier = Modifier.fillMaxSize(),
                    enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                        slideInVertically(motionScheme.defaultSpatialSpec()) { it / 6 },
                    exit = fadeOut(motionScheme.fastEffectsSpec()) +
                        slideOutVertically(motionScheme.fastSpatialSpec()) { it / 6 }
                ) {
                    MemorySettingsScreen(
                        onBack = { showMemorySettings = false }
                    )
                }

                AnimatedVisibility(
                    visible = showLanguageSettings,
                    modifier = Modifier.fillMaxSize(),
                    enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                        slideInVertically(motionScheme.defaultSpatialSpec()) { it / 6 },
                    exit = fadeOut(motionScheme.fastEffectsSpec()) +
                        slideOutVertically(motionScheme.fastSpatialSpec()) { it / 6 }
                ) {
                    LanguageSettingsScreen(
                        onBack = { showLanguageSettings = false }
                    )
                }

                AnimatedVisibility(
                    visible = showOfflineSettings,
                    modifier = Modifier.fillMaxSize(),
                    enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                        slideInVertically(motionScheme.defaultSpatialSpec()) { it / 6 },
                    exit = fadeOut(motionScheme.fastEffectsSpec()) +
                        slideOutVertically(motionScheme.fastSpatialSpec()) { it / 6 }
                ) {
                    OfflineSettingsScreen(
                        onBack = { showOfflineSettings = false }
                    )
                }

                if (showProfileSheet) {
                    ProfileBottomSheet(
                        userProfile = userProfile,
                        accounts = savedAccounts,
                        accountProfiles = accountProfiles,
                        activeAccountId = activeAccountId,
                        onDismiss = {
                            showProfileSheet = false
                        },
                        onProfile = {
                            showProfileSheet = false
                            selectedTab = MainTab.PROFILE.ordinal
                            scrollOffset = 0f
                        },
                        onPlayerSettings = {
                            showProfileSheet = false
                            showPlayerSettings = true
                        },
                        onAppearanceSettings = {
                            showProfileSheet = false
                            showAppearanceSettings = true
                        },
                        onDownloads = {
                            showProfileSheet = false
                            showDownloadCenter = true
                        },
                        onDownloadSettings = {
                            showProfileSheet = false
                            showOfflineSettings = true
                        },
                        onOtherSettings = {
                            showProfileSheet = false
                            showOtherSettings = true
                        },
                        onLogout = onLogout,
                        onAddAccount = {
                            showProfileSheet = false
                            onAddAccount()
                        },
                        onSwitchAccount = { accountId ->
                            showProfileSheet = false
                            onSwitchAccount(accountId)
                        }
                    )
                }

        AnimatedVisibility(
            visible = showDownloadCenter,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                slideInVertically(motionScheme.defaultSpatialSpec()) { it / 6 },
            exit = fadeOut(motionScheme.fastEffectsSpec()) +
                slideOutVertically(motionScheme.fastSpatialSpec()) { it / 6 }
        ) {
            DownloadCenterScreen(
                onBack = { showDownloadCenter = false },
                controller = mediaController
            )
        }

        // Draw above the Scaffold so snow also crosses the top and bottom bars.
        if (appearanceSettings.snowfallEnabled) {
            SnowfallOverlay(
                flakeCount = appearanceSettings.snowfallCount,
                averageSize = appearanceSettings.snowfallSize,
                intensity = appearanceSettings.snowfallIntensity
            )
        }

        }

        androidx.compose.animation.AnimatedVisibility(
            visible = showAccountSwitcherMenu,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(motionScheme.fastEffectsSpec()),
            exit = fadeOut(motionScheme.fastEffectsSpec())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.scrim.copy(alpha = 0.18f))
                    .clickable { showAccountSwitcherMenu = false }
            )
        }
}
}
}

internal fun isOfficialOpenVkInstance(instanceUrl: String?): Boolean {
    val value = instanceUrl?.trim().orEmpty()
    if (value.isBlank()) return false
    val normalized = if (value.startsWith("http://") || value.startsWith("https://")) value else "https://$value"
    return runCatching { android.net.Uri.parse(normalized).host.equals("openvk.org", ignoreCase = true) }.getOrDefault(false)
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class
)
@Composable
private fun MiniPlayer(
    controller: MediaController?,
    settings: PlayerSettings = PlayerSettings(),
    onOpenFullPlayer: () -> Unit,
    onClose: () -> Unit
) {
    if (controller == null) return

    var currentMediaItem by remember(controller) {
        mutableStateOf(controller.currentMediaItem)
    }

    var isPlaying by remember(controller) {
        mutableStateOf(controller.isPlaying)
    }

    var currentPosition by remember(controller) {
        mutableLongStateOf(controller.currentPosition.coerceAtLeast(0L))
    }

    var duration by remember(controller) {
        mutableLongStateOf(controller.duration.coerceAtLeast(0L))
    }

    DisposableEffect(controller) {
        val listener = object : Player.Listener {
            override fun onEvents(
                player: Player,
                events: Player.Events
            ) {
                currentMediaItem = player.currentMediaItem
                isPlaying = player.isPlaying

                currentPosition =
                    player.currentPosition.coerceAtLeast(0L)

                duration = player.duration
                    .takeIf { it > 0L }
                    ?: 0L
            }
        }

        controller.addListener(listener)

        onDispose {
            controller.removeListener(listener)
        }
    }

    LaunchedEffect(controller, isPlaying, currentMediaItem) {
        while (isPlaying && currentMediaItem != null) {
            currentPosition =
                controller.currentPosition.coerceAtLeast(0L)

            duration = controller.duration
                .takeIf { it > 0L }
                ?: 0L

            delay(400)
        }
    }

    val mediaItem = currentMediaItem ?: return
    val metadata = mediaItem.mediaMetadata

    val title = metadata.title
        ?.toString()
        ?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.main_106)

    val artist = metadata.artist
        ?.toString()
        ?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.main_107)

    val progress = if (duration > 0L) {
        (currentPosition.toFloat() / duration.toFloat())
            .coerceIn(0f, 1f)
    } else {
        0f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 400),
        label = "mini_player_progress"
    )

    val colors = MaterialTheme.colorScheme
    val density = androidx.compose.ui.platform.LocalDensity.current
    val miniCorner = 28.dp
    val miniCoverCorner = 16.dp

    val indicatorStroke = remember(density) {
        with(density) {
            Stroke(
                width = 3.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }

    Surface(
        onClick = onOpenFullPlayer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp),
        shape = RoundedCornerShape(miniCorner),
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        tonalElevation = 0.dp
    ) {
        Box(Modifier.fillMaxWidth().height(72.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrackCover(
                    imageUrl = metadata.artworkUri?.toString(),
                    size = 48.dp,
                    shape = RoundedCornerShape(miniCoverCorner)
                )
            Spacer(Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    color = colors.primary,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(3.dp))

                Text(
                    text = artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onPrimaryContainer.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
            IconButton(
                onClick = {
                    controller.seekToPreviousMediaItem()
                },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Default.SkipPrevious,
                    contentDescription = stringResource(R.string.main_108)
                )
            }

            Box(
                modifier = Modifier.size(50.dp),
                contentAlignment = Alignment.Center
            ) {
                if (settings.miniProgress == "wave") {
                    CircularWavyProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.size(50.dp),
                        color = colors.onPrimaryContainer,
                        trackColor = colors.onPrimaryContainer.copy(alpha = 0.20f),
                        stroke = indicatorStroke,
                        trackStroke = indicatorStroke,
                        amplitude = { if (isPlaying) 0.65f else 0f },
                        wavelength = 8.dp,
                        waveSpeed = 12.dp
                    )
                }

                IconButton(
                    onClick = {
                        if (controller.isPlaying) {
                            controller.pause()
                        } else {
                            controller.play()
                        }
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) {
                            Icons.Default.Pause
                        } else {
                            Icons.Default.PlayArrow
                        },
                        contentDescription = if (isPlaying) {
                            stringResource(R.string.main_109)
                        } else {
                            stringResource(R.string.main_110)
                        },
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            IconButton(
                onClick = {
                    controller.seekToNextMediaItem()
                },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Default.SkipNext,
                    contentDescription = stringResource(R.string.main_111)
                )
            }

            IconButton(
                onClick = onClose,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = stringResource(R.string.main_112)
                )
            }
            }
        }

        when (settings.miniProgress) {
            "line" -> Box(
                Modifier.align(Alignment.BottomStart)
                    .fillMaxWidth(animatedProgress)
                    .height(3.dp)
                    .background(colors.onPrimaryContainer, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            )
            "outline" -> Canvas(Modifier.matchParentSize().padding(1.dp)) {
                val outline = Path().apply {
                    addRoundRect(
                        RoundRect(
                            left = 0f,
                            top = 0f,
                            right = size.width,
                            bottom = size.height,
                            cornerRadius = CornerRadius(miniCorner.toPx())
                        )
                    )
                }
                val measure = PathMeasure().apply { setPath(outline, false) }
                val progressPath = Path()
                measure.getSegment(
                    startDistance = 0f,
                    stopDistance = measure.length * animatedProgress.coerceIn(0f, 1f),
                    destination = progressPath,
                    startWithMoveTo = true
                )
                drawPath(
                    path = progressPath,
                    color = colors.onPrimaryContainer,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FilterLinesIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier.size(24.dp)) {
        val strokeWidth = 2.dp.toPx()
        val left = 2.dp.toPx()
        val centerY = size.height / 2f
        val lineGap = 6.dp.toPx()

        listOf(20.dp, 14.dp, 8.dp).forEachIndexed { index, length ->
            val y = centerY + (index - 1) * lineGap
            drawLine(
                color = color,
                start = Offset(left, y),
                end = Offset(left + length.toPx(), y),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun HomeSectionHeader(
    title: String,
    onOpenAll: () -> Unit,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = colors.onBackground,
            modifier = Modifier.weight(1f)
        )

        trailingContent?.invoke()

        IconButton(
            onClick = onOpenAll,
            modifier = Modifier.size(44.dp)
        ) {
            Icon(
                Icons.Default.ArrowForward,
                contentDescription = stringResource(R.string.main_153),
                tint = colors.onSurface
            )
        }
    }
}


@Composable
internal fun RecentTracksSection(
    tracks: List<OpenVkAudio>,
    isLoading: Boolean,
    currentMediaId: String?,
    playerIsPlaying: Boolean,
    onShuffle: () -> Unit,
    onOpenAll: () -> Unit,
    onTrackClick: (OpenVkAudio) -> Unit,
    onTrackMenu: (OpenVkAudio) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        HomeSectionHeader(
            title = stringResource(R.string.main_154),
            onOpenAll = onOpenAll,
            trailingContent = {
                Surface(
                    onClick = onShuffle,
                    shape = Cookie8Shape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Shuffle,
                            contentDescription = stringResource(R.string.main_155),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        )

        if (isLoading && tracks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (tracks.isNotEmpty()) {
            val groups = tracks.take(15).chunked(3)

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = groups,
                    key = { group -> "${group.first().ownerId}_${group.first().id}" }
                ) { group ->
                    Column(
                        modifier = Modifier
                            .animateItem()
                            .width(244.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        group.forEach { track ->
                            RecentTrackItem(
                                track = track,
                                currentMediaId = currentMediaId,
                                playerIsPlaying = playerIsPlaying,
                                onClick = { onTrackClick(track) },
                                onMenu = { onTrackMenu(track) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun RecentTrackItem(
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
            .background(if (isCurrentTrack) colors.primaryContainer.copy(alpha = 0.34f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TrackCover(
            imageUrl = track.coverUrl,
            size = 60.dp,
            shape = RoundedCornerShape(12.dp),
            isCurrentTrack = isCurrentTrack,
            showPlayingBars = isCurrentTrack && playerIsPlaying
        )

        Spacer(Modifier.width(10.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = track.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )

                if (track.isExplicit) {
                    ExplicitBadge()
                }
            }

            Spacer(Modifier.height(3.dp))

            Text(
                text = buildString {
                    if (track.artist.isNotBlank()) append(track.artist)
                    if (track.duration > 0) {
                        if (isNotEmpty()) append(" • ")
                        append(formatAudioDuration(track.duration))
                    }
                }.ifBlank { stringResource(R.string.main_107) },
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(
            onClick = onMenu,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                Icons.Default.MoreHoriz,
                contentDescription = stringResource(R.string.main_140),
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
internal fun ExplicitBadge() {
    Icon(
        painter = painterResource(R.drawable.ic_explicit),
        contentDescription = stringResource(R.string.explicit_badge_description),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(16.dp)
    )
}

@Composable
internal fun TrackCover(
    imageUrl: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(12.dp),
    fallbackIcon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Default.MusicNote,
    isCurrentTrack: Boolean = false,
    showPlayingBars: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    var imageFailed by remember(imageUrl) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(colors.surfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        if (imageUrl.isNullOrBlank() || imageFailed) {
            Icon(
                imageVector = fallbackIcon,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(size * 0.48f)
            )
        } else {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onError = { imageFailed = true }
            )
        }

        if (isCurrentTrack) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.48f)))
        }
        if (showPlayingBars) {
            val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "track_playing_bars")
            val barOne by transition.animateFloat(
                initialValue = 0.3f, targetValue = 1f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                    animation = androidx.compose.animation.core.tween(420),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
                ), label = "playing_bar_one"
            )
            val barTwo by transition.animateFloat(
                initialValue = 1f, targetValue = 0.35f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                    animation = androidx.compose.animation.core.tween(520),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
                ), label = "playing_bar_two"
            )
            val barThree by transition.animateFloat(
                initialValue = 0.45f, targetValue = 0.95f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                    animation = androidx.compose.animation.core.tween(360),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
                ), label = "playing_bar_three"
            )
            Row(
                modifier = Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(barOne, barTwo, barThree).forEach { level ->
                    Box(
                        Modifier.width(4.dp)
                            .height(10.dp + 20.dp * level)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
        }
    }
}

internal fun formatAudioDuration(seconds: Int): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return "%02d:%02d".format(minutes, remainingSeconds)
}

@Composable
internal fun PodcastSection(
    track: OpenVkAudio, currentMediaId: String?, playerIsPlaying: Boolean,
    onOpenAll: () -> Unit, onTrackClick: (OpenVkAudio) -> Unit, onTrackMenu: (OpenVkAudio) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HomeSectionHeader(stringResource(R.string.podcasts_title), onOpenAll)
        val colors = MaterialTheme.colorScheme
        val current = currentMediaId == "${track.ownerId}_${track.id}"
        Surface(onClick = { onTrackClick(track) }, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            shape = RoundedCornerShape(24.dp), color = colors.primaryContainer, contentColor = colors.onPrimaryContainer, tonalElevation = 0.dp) {
            Row(Modifier.fillMaxWidth().height(88.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                TrackCover(track.coverUrl, 64.dp, shape = RoundedCornerShape(16.dp), isCurrentTrack = current, showPlayingBars = current && playerIsPlaying)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                    Text(track.title, style = MaterialTheme.typography.titleMedium, color = colors.onPrimaryContainer, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(4.dp))
                    Text(track.artist.ifBlank { stringResource(R.string.podcasts_source) }, style = MaterialTheme.typography.bodyMedium, color = colors.onPrimaryContainer.copy(alpha = 0.78f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(formatAudioDuration(track.duration), style = MaterialTheme.typography.bodySmall, color = colors.onPrimaryContainer.copy(alpha = 0.78f))
                IconButton(onClick = { onTrackMenu(track) }, modifier = Modifier.size(40.dp)) { Icon(Icons.Default.MoreHoriz, contentDescription = stringResource(R.string.main_140), tint = colors.onPrimaryContainer) }
            }
        }
    }
}

@Composable
internal fun PlaylistsSection(
    albums: List<OpenVkAlbum>,
    onOpenAll: () -> Unit,
    onAlbumClick: (OpenVkAlbum) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        HomeSectionHeader(
            title = stringResource(R.string.main_11),
            onOpenAll = onOpenAll
        )

        if (albums.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(albums) { album ->
                    Column(
                        modifier = Modifier
                            .width(148.dp)
                            .clickable { onAlbumClick(album) },
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TrackCover(
                            imageUrl = album.coverUrl,
                            size = 148.dp,
                            shape = RoundedCornerShape(16.dp),
                            fallbackIcon = Icons.Default.LibraryMusic
                        )

                        Text(
                            text = album.title.ifBlank { stringResource(R.string.main_114) },
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = album.artist.ifBlank { stringResource(R.string.main_107) },
                            style = MaterialTheme.typography.bodySmall,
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

@Composable
internal fun ArtistsSection(
    artists: List<OpenVkAudio>,
    onOpenAll: () -> Unit,
    onArtistClick: (OpenVkAudio) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        HomeSectionHeader(
            title = stringResource(R.string.main_8),
            onOpenAll = onOpenAll
        )

        if (artists.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(artists) { artist ->
                    Column(
                        modifier = Modifier
                            .width(112.dp)
                            .clickable { onArtistClick(artist) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TrackCover(
                            imageUrl = artist.coverUrl,
                            size = 104.dp,
                            shape = CircleShape,
                            fallbackIcon = Icons.Default.Person
                        )

                        Text(
                            text = artist.artist,
                            style = MaterialTheme.typography.titleSmall,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Eight-lobed cookie shape, used for the Shuffle action.
 * The curve is softened at every vertex so it reads as a cookie,
 * not a sharp star.
 */
internal val Cookie8Shape = object : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: androidx.compose.ui.unit.Density
    ): Outline {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val radius = minOf(size.width, size.height) / 2f
        val points = 16
        val vertices = (0 until points).map { index ->
            val angle = -Math.PI / 2.0 + index * (2.0 * Math.PI / points)
            val r = radius * if (index % 2 == 0) 1f else 0.82f
            androidx.compose.ui.geometry.Offset(
                centerX + (kotlin.math.cos(angle) * r).toFloat(),
                centerY + (kotlin.math.sin(angle) * r).toFloat()
            )
        }

        val path = Path()
        for (index in vertices.indices) {
            val previous = vertices[(index - 1 + vertices.size) % vertices.size]
            val current = vertices[index]
            val next = vertices[(index + 1) % vertices.size]
            val before = androidx.compose.ui.geometry.Offset(
                (previous.x + current.x) / 2f,
                (previous.y + current.y) / 2f
            )
            val after = androidx.compose.ui.geometry.Offset(
                (current.x + next.x) / 2f,
                (current.y + next.y) / 2f
            )

            if (index == 0) path.moveTo(before.x, before.y)
            else path.lineTo(before.x, before.y)

            path.quadraticTo(current.x, current.y, after.x, after.y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SearchCollectionRow(
    title: String,
    subtitle: String,
    coverUrl: String?,
    circular: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TrackCover(
            imageUrl = coverUrl,
            size = 60.dp,
            shape = if (circular) CircleShape else RoundedCornerShape(14.dp),
            fallbackIcon = if (circular) Icons.Default.Person else Icons.Default.LibraryMusic
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TrackActionsBottomSheet(
    track: OpenVkAudio,
    isSavedAudio: Boolean,
    isDownloaded: Boolean,
    favoriteUpdateInProgress: Boolean,
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
    onToggleSavedAudio: () -> Unit,
    onDownloadTrack: () -> Unit,
    onOpenAlbum: () -> Unit,
    onOpenArtist: () -> Unit,
    onDeleteLyrics: () -> Unit
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val trackKey = "${track.ownerId}_${track.id}"
    val lyricsPreferences = remember(context) {
        context.getSharedPreferences("lyrics_cache", android.content.Context.MODE_PRIVATE)
    }
    val hasSelectedLyrics = remember(trackKey) {
        lyricsPreferences.contains("selected_$trackKey")
    }
    val actionShape = RoundedCornerShape(18.dp)
    val scope = rememberCoroutineScope()
    var pendingSaveUrl by remember(trackKey) { mutableStateOf<String?>(null) }
    val saveTrackLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("*/*")
    ) { destination ->
        val sourceUrl = pendingSaveUrl
        pendingSaveUrl = null
        if (destination != null && !sourceUrl.isNullOrBlank()) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val connection = URL(sourceUrl).openConnection().apply {
                            connectTimeout = 20000
                            readTimeout = 60000
                            setRequestProperty("User-Agent", "OpenVK-Material-Music/1.0")
                        }
                        connection.getInputStream().use { input ->
                            context.contentResolver.openOutputStream(destination, "w")?.use { output ->
                                input.copyTo(output)
                            } ?: error(context.getString(R.string.main_176))
                        }
                    }
                }
                result.onSuccess {
                    Toast.makeText(context, context.getString(R.string.main_177), Toast.LENGTH_SHORT).show()
                }.onFailure {
                    Toast.makeText(context, it.message ?: context.getString(R.string.main_178), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    @Composable
    fun TrackAction(
        icon: androidx.compose.ui.graphics.vector.ImageVector,
        label: String,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        onClick: () -> Unit
    ) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier.fillMaxWidth().height(76.dp),
            shape = actionShape,
            color = colors.surfaceContainerHigh,
            contentColor = colors.onSurface
        ) {
            Column(
                Modifier.fillMaxSize().padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(23.dp))
                Spacer(Modifier.height(5.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 2,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceContainerLow,
        contentColor = colors.onSurface
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TrackCover(
                    imageUrl = track.coverUrl,
                    size = 64.dp,
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        track.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        track.artist.ifBlank { stringResource(R.string.main_107) },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    track.albumTitle?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TrackAction(Icons.Default.PlayCircleOutline, stringResource(R.string.main_110), modifier = Modifier.weight(1f), onClick = onPlay)
                TrackAction(
                    if (isSavedAudio) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    if (isSavedAudio) stringResource(R.string.main_179) else stringResource(R.string.main_180),
                    modifier = Modifier.weight(1f),
                    enabled = !favoriteUpdateInProgress
                ) {
                    onToggleSavedAudio()
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TrackAction(
                    Icons.Default.MusicNote,
                    stringResource(R.string.main_181),
                    modifier = Modifier.weight(1f),
                    enabled = track.albumId != null && !track.albumTitle.isNullOrBlank(),
                    onClick = onOpenAlbum
                )
                TrackAction(
                    Icons.Default.Person,
                    stringResource(R.string.main_182),
                    modifier = Modifier.weight(1f),
                    enabled = track.artist.isNotBlank(),
                    onClick = onOpenArtist
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TrackAction(
                    if (isDownloaded) Icons.Default.DeleteOutline else Icons.Default.Download,
                    if (isDownloaded) stringResource(R.string.main_183) else stringResource(R.string.main_139),
                    modifier = Modifier.weight(1f),
                    onClick = onDownloadTrack
                )
                TrackAction(
                    Icons.Default.MusicNote,
                    stringResource(R.string.main_184),
                    modifier = Modifier.weight(1f),
                    enabled = !track.url.isNullOrBlank()
                ) {
                    val sourceUrl = track.url ?: return@TrackAction
                    val suggestedName = runCatching {
                        val pathName = URL(sourceUrl).path.substringAfterLast('/').takeIf { it.isNotBlank() }
                        val decoded = pathName?.let { URLDecoder.decode(it, "UTF-8") }
                        decoded?.replace(Regex("[\\\\/:*?\\\"<>|]"), "_")
                            ?.takeIf { it.isNotBlank() }
                            ?: "${track.artist} - ${track.title}.audio"
                    }.getOrDefault("${track.artist} - ${track.title}.audio")
                    pendingSaveUrl = sourceUrl
                    saveTrackLauncher.launch(suggestedName)
                }
                TrackAction(
                    Icons.Default.MoreHoriz,
                    stringResource(R.string.main_185),
                    modifier = Modifier.weight(1f),
                    enabled = !track.url.isNullOrBlank()
                ) {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "${track.artist} — ${track.title}")
                        putExtra(Intent.EXTRA_TEXT, "${track.artist} — ${track.title}\n${track.url}")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.main_186)))
                }
            }
            if (hasSelectedLyrics) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                Surface(
                    onClick = {
                        onDeleteLyrics()
                        Toast.makeText(context, context.getString(R.string.main_187), Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.errorContainer.copy(alpha = 0.55f),
                    contentColor = colors.onErrorContainer
                ) {
                    Row(
                        Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.main_188))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
