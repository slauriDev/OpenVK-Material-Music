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

private enum class PlaylistSortMode(val titleRes: Int) {
    ORDER(R.string.main_5),
    DURATION(R.string.main_6),
    TITLE(R.string.main_7)
}

private const val DOWNLOADED_PLAYLIST_ID = -1L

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

@Composable
private fun MainTopBar(
    title: String,
    fadeProgress: Float,
    avatarUrl: String? = null,
    hasDownloads: Boolean = false,
    activeDownloadProgress: Float? = null,
    onDownloadsClick: () -> Unit,
    showAllTracks: Boolean = false,
    backTitle: String = stringResource(R.string.main_18),
    onProfileClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Постоянный фон
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(colors.background)
        )

        // Постоянное градиентное свечение
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.primary,
                            colors.primary.copy(alpha = 0.65f),
                            colors.background
                        )
                    )
                )
            )

        // Затемнение только области системной строки состояния при прокрутке
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(Color.Black.copy(alpha = fadeProgress.coerceIn(0f, 1f) * 0.45f))
        )

        // Контент верхней панели
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(64.dp)
        ) {
            if (showAllTracks) {
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.main_21),
                            tint = colors.onBackground
                        )
                    }

                    Text(
                        text = backTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = 76.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier.align(Alignment.Center),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onBackground
                    )

                    Canvas(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 5.dp, y = (-9).dp)
                            .size(width = 22.dp, height = 17.dp)
                    ) {
                        val hatPath = Path().apply {
                            moveTo(size.width * 0.08f, size.height * 0.88f)
                            quadraticTo(
                                size.width * 0.48f,
                                size.height * 0.96f,
                                size.width * 0.78f,
                                size.height * 0.18f
                            )
                            quadraticTo(
                                size.width * 1.02f,
                                size.height * 0.28f,
                                size.width * 0.88f,
                                size.height * 0.88f
                            )
                            close()
                        }

                        drawPath(hatPath, Color(0xFFD32F2F))
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(size.width * 0.04f, size.height * 0.76f),
                            size = Size(size.width * 0.9f, size.height * 0.2f),
                            cornerRadius = CornerRadius(size.height * 0.1f)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = size.height * 0.13f,
                            center = Offset(size.width * 0.8f, size.height * 0.13f)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onDownloadsClick,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (hasDownloads) {
                            if (activeDownloadProgress != null) {
                                CircularWavyProgressIndicator(
                                    progress = { activeDownloadProgress },
                                    modifier = Modifier.size(38.dp),
                                    color = colors.primary,
                                    trackColor = colors.primary.copy(alpha = 0.16f)
                                )
                            } else {
                                CircularWavyProgressIndicator(
                                    modifier = Modifier.size(38.dp),
                                    color = colors.primary,
                                    trackColor = colors.primary.copy(alpha = 0.16f)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = stringResource(R.string.main_22),
                            tint = if (hasDownloads) colors.primary else colors.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onProfileClick,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(colors.surfaceVariant, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        UserAvatar(
                            imageUrl = avatarUrl,
                            size = 40.dp
                        )
                    }
                }
            }
        }
    }
}

private fun getProfileGreeting(context: android.content.Context): String {
    val hour = LocalTime.now().hour

    val morning = listOf(
        context.getString(R.string.main_23),
        context.getString(R.string.main_24),
        context.getString(R.string.main_25),
        context.getString(R.string.main_26),
        context.getString(R.string.main_27),
        context.getString(R.string.main_28),
        context.getString(R.string.main_29)
    )

    val afternoon = listOf(
        context.getString(R.string.main_30),
        context.getString(R.string.main_31),
        context.getString(R.string.main_32),
        context.getString(R.string.main_33),
        context.getString(R.string.main_34),
        context.getString(R.string.main_35),
        context.getString(R.string.main_36)
    )

    val evening = listOf(
        context.getString(R.string.main_37),
        context.getString(R.string.main_38),
        context.getString(R.string.main_39),
        context.getString(R.string.main_40),
        context.getString(R.string.main_41),
        context.getString(R.string.main_42)
    )

    val night = listOf(
        context.getString(R.string.main_43),
        context.getString(R.string.main_44),
        context.getString(R.string.main_45),
        context.getString(R.string.main_46),
        context.getString(R.string.main_47),
        context.getString(R.string.main_48)
    )

    val generic = listOf(
        context.getString(R.string.main_49),
        context.getString(R.string.main_50),
        context.getString(R.string.main_51),
        context.getString(R.string.main_52),
        context.getString(R.string.main_53),
        context.getString(R.string.main_54),
        context.getString(R.string.main_55),
        context.getString(R.string.main_56),
        context.getString(R.string.main_57),
        context.getString(R.string.main_58),
        context.getString(R.string.main_59),
        context.getString(R.string.main_60),
        context.getString(R.string.main_61),
        context.getString(R.string.main_62),
        context.getString(R.string.main_63),
        context.getString(R.string.main_64),
        context.getString(R.string.main_65),
        context.getString(R.string.main_66),
        context.getString(R.string.main_67),
        context.getString(R.string.main_68),
        context.getString(R.string.main_69),
        context.getString(R.string.main_70),
        context.getString(R.string.main_71),
        context.getString(R.string.main_72)
    )

    val timeBased = when (hour) {
        in 6..10 -> morning
        in 11..16 -> afternoon
        in 17..21 -> evening
        else -> night
    }

    return if ( kotlin.random.Random.nextInt(100) < 30) {
        generic.random()
    } else {
        timeBased.random()
    }
}

@Composable
fun segmentShapes(index: Int, count: Int): ListItemShapes {
    val outerRadius = 32.dp
    val innerRadius = 8.dp

    val shape = when {
        count == 1 -> RoundedCornerShape(outerRadius)

        index == 0 -> RoundedCornerShape(
            topStart = outerRadius,
            topEnd = outerRadius,
            bottomStart = innerRadius,
            bottomEnd = innerRadius
        )

        index == count - 1 -> RoundedCornerShape(
            topStart = innerRadius,
            topEnd = innerRadius,
            bottomStart = outerRadius,
            bottomEnd = outerRadius
        )

        else -> RoundedCornerShape(innerRadius)
    }

    return ListItemDefaults.shapes(shape = shape)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AccountQuickSwitcherMenu(
    expanded: Boolean,
    accounts: List<SavedAccount>,
    accountProfiles: Map<Int, OpenVkUser>,
    activeAccountId: Int,
    onDismiss: () -> Unit,
    onAddAccount: () -> Unit,
    onSwitchAccount: (Int) -> Unit
) {
    DropdownMenuPopup(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.widthIn(min = 260.dp, max = 320.dp),
        popupPositionProvider = MenuDefaults.rememberDropdownMenuPopupPositionProvider(
            MenuAnchorPosition.Above
        )
    ) {
        val groupCount = 2

        DropdownMenuGroup(
            shapes = MenuDefaults.groupShape(0, groupCount)
        ) {
            DropdownMenuItem(
                onClick = onAddAccount,
                text = { Text(stringResource(R.string.main_73)) },
                shape = RoundedCornerShape(12.dp),
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(MaterialShapes.Cookie12Sided.toShape())
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )
        }

        Spacer(Modifier.height(MenuDefaults.GroupSpacing))

        DropdownMenuGroup(
            shapes = MenuDefaults.groupShape(1, groupCount)
        ) {
            accounts.forEachIndexed { index, account ->
                val profile = accountProfiles[account.id]
                val isActive = account.id == activeAccountId
                val name = profile?.let {
                    listOf(it.firstName, it.lastName)
                        .filter(String::isNotBlank)
                        .joinToString(" ")
                        .ifBlank { stringResource(R.string.main_account_fallback, account.id) }
                } ?: stringResource(R.string.main_account_fallback, account.id)

                DropdownMenuItem(
                    onClick = {
                        if (!isActive) onSwitchAccount(account.id)
                    },
                    text = {
                        Text(
                            text = name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        UserAvatar(
                            imageUrl = profile?.avatarUrl,
                            size = 36.dp
                        )
                    },
                    trailingContent = {
                        if (isActive) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = stringResource(R.string.main_75),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )
            }
        }
    }
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class
)
@Composable
private fun ProfileBottomSheet(
    userProfile: OpenVkUser? = null,
    accounts: List<SavedAccount> = emptyList(),
    accountProfiles: Map<Int, OpenVkUser> = emptyMap(),
    activeAccountId: Int = 1,
    onDismiss: () -> Unit,
    onProfile: () -> Unit,
    onPlayerSettings: () -> Unit,
    onAppearanceSettings: () -> Unit,
    onDownloads: () -> Unit,
    onDownloadSettings: () -> Unit,
    onOtherSettings: () -> Unit,
    onLogout: () -> Unit,
    onAddAccount: () -> Unit,
    onSwitchAccount: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = false
    )
    val scope = rememberCoroutineScope()
    var showLogoutDialog by remember {
        mutableStateOf(false)
    }
    var showAccountSwitcher by remember {
        mutableStateOf(false)
    }
    var showAccountSwitcherAfterDismiss by remember {
        mutableStateOf(false)
    }
    var accountSwitcherReady by remember {
        mutableStateOf(false)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.onSurface,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = colors.onSurfaceVariant.copy(alpha = 0.4f)
            )
        }
    ) {

        val segmentedColors = ListItemDefaults.colors(
            containerColor = colors.surfaceContainerHigh
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Profile header
            val greeting = remember(context, LocalConfiguration.current) {
                getProfileGreeting(context)
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                ) {
                    // Close button
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(y = (-12).dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.main_76)
                        )
                    }

                    // Nickname + greeting + avatar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = userProfile?.let {
                                    "${it.firstName} ${it.lastName}"
                                } ?: "OpenVK",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = greeting,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(Modifier.width(16.dp))

                        UserAvatar(
                            imageUrl = userProfile?.avatarUrl,
                            size = 76.dp
                        )
                    }
                }

                HorizontalDivider(
                    color = colors.outlineVariant.copy(alpha = 0.6f),
                    thickness = 1.dp
                )
            }

            // Profile
            SegmentedListItem(
                onClick = onProfile,
                colors = segmentedColors,
                shapes = segmentShapes(0, 1),
                leadingContent = {
                    Icon(
                        Icons.Default.AccountCircle,
                        contentDescription = null
                    )
                },
                content = {
                    Text(stringResource(R.string.main_4))
                }
            )

            // Settings
            SheetSectionTitle(stringResource(R.string.main_77))

            val settingsCount = 3

            Column(
                verticalArrangement = Arrangement.spacedBy(
                    ListItemDefaults.SegmentedGap
                )
            ) {
                SegmentedListItem(
                    onClick = onPlayerSettings,
                    colors = segmentedColors,
                    shapes = segmentShapes(0, 3),
                    leadingContent = {
                        Icon(
                            Icons.Default.PlayCircleOutline,
                            contentDescription = null
                        )
                    },
                    content = {
                        Text(stringResource(R.string.main_78))
                    }
                )

                SegmentedListItem(
                    onClick = onAppearanceSettings,
                    colors = segmentedColors,
                    shapes = segmentShapes(1, 3),
                    leadingContent = {
                        Icon(
                            Icons.Default.Palette,
                            contentDescription = null
                        )
                    },
                    content = {
                        Text(stringResource(R.string.main_79))
                    }
                )

                SegmentedListItem(
                    onClick = {
                        onDismiss()
                        onOtherSettings()
                    },
                    colors = segmentedColors,
                    shapes = segmentShapes(2, 3),
                    leadingContent = {
                        Icon(
                            Icons.Default.MoreHoriz,
                            contentDescription = null
                        )
                    },
                    content = {
                        Text(stringResource(R.string.main_80))
                    }
                )
            }

            // Downloads (M3 Expressive Hybrid Split Button)
            val leadingInteraction = remember { MutableInteractionSource() }
            val trailingInteraction = remember { MutableInteractionSource() }
            val isLeadingPressed by leadingInteraction.collectIsPressedAsState()
            val isTrailingPressed by trailingInteraction.collectIsPressedAsState()

            val springSpec = spring<Dp>(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )

            val leadingInnerCorner by animateDpAsState(
                targetValue = if (isLeadingPressed) 28.dp else 10.dp,
                animationSpec = springSpec,
                label = "leadingCorner"
            )
            val trailingInnerCorner by animateDpAsState(
                targetValue = if (isTrailingPressed) 28.dp else 10.dp,
                animationSpec = springSpec,
                label = "trailingCorner"
            )
            val iconOpticalOffset by animateDpAsState(
                targetValue = if (isTrailingPressed) 0.dp else (-2).dp,
                animationSpec = springSpec,
                label = "iconOffset"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Левая кнопка: Скачивания
                Surface(
                    onClick = onDownloads,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    shape = RoundedCornerShape(
                        topStart = 28.dp, // Совпадает с outerRadius в segmentShapes!
                        bottomStart = 28.dp,
                        topEnd = leadingInnerCorner,
                        bottomEnd = leadingInnerCorner
                    ),
                    color = colors.surfaceContainerHigh,
                    contentColor = colors.onSurface,
                    interactionSource = leadingInteraction
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            tint = colors.onSurface
                        )
                        Text(
                            text = stringResource(R.string.main_22),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                // Правая акцентная кнопка: Настройки скачиваний
                Surface(
                    onClick = onDownloadSettings,
                    modifier = Modifier
                        .width(68.dp)
                        .fillMaxHeight(),
                    shape = RoundedCornerShape(
                        topStart = trailingInnerCorner,
                        bottomStart = trailingInnerCorner,
                        topEnd = 28.dp,
                        bottomEnd = 28.dp
                    ),
                    color = colors.primary, // Яркий акцент (или colors.primaryContainer для мягкого)
                    contentColor = colors.onPrimary,
                    interactionSource = trailingInteraction
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.main_81),
                            modifier = Modifier.offset(x = iconOpticalOffset)
                        )
                    }
                }
            }

            // About
            SheetSectionTitle(stringResource(R.string.main_82))

            Column(
                verticalArrangement = Arrangement.spacedBy(
                    ListItemDefaults.SegmentedGap
                )
            ) {
                SegmentedListItem(
                    onClick = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://github.com/slauriDev/OpenVK-Material-Music")
                        )
                        context.startActivity(intent)
                    },
                    colors = segmentedColors,
                    shapes = segmentShapes(0, 2),
                    leadingContent = {
                        Icon(
                            Icons.Default.Code,
                            contentDescription = null
                        )
                    },
                    content = {
                        Text(stringResource(R.string.main_83))
                    }
                )

                SegmentedListItem(
                    onClick = {
                        context.startActivity(
                            Intent(context, HelpActivity::class.java)
                        )
                    },
                    colors = segmentedColors,
                    shapes = segmentShapes(1, 2),
                    leadingContent = {
                        Icon(
                            Icons.Default.HelpOutline,
                            contentDescription = null
                        )
                    },
                    content = {
                        Text(stringResource(R.string.main_84))
                    }
                )
            }

            // Account group
            Column(
                verticalArrangement = Arrangement.spacedBy(
                    ListItemDefaults.SegmentedGap
                )
            ) {
                SegmentedListItem(
                    onClick = {
                        scope.launch {
                            sheetState.hide()
                            accountSwitcherReady = true
                        }
                    },
                    colors = segmentedColors,
                    shapes = segmentShapes(0, 2),
                    leadingContent = {
                        AccountStack(
                            currentAvatar = userProfile?.avatarUrl,
                            secondAvatar = null
                        )
                    },
                    trailingContent = {
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant
                        )
                    },
                    content = {
                        Text(stringResource(R.string.main_85))
                    }
                )

                SegmentedListItem(
                    onClick = {
                        showLogoutDialog = true
                    },
                    colors = ListItemDefaults.colors(
                        containerColor = colors.error,
                        headlineColor = colors.onError,
                        leadingIconColor = colors.onError
                    ),
                    shapes = segmentShapes(1, 2),
                    leadingContent = {
                        Icon(
                            Icons.Default.Logout,
                            contentDescription = null
                        )
                    },
                    content = {
                        Text(
                            stringResource(R.string.main_86),
                            fontWeight = FontWeight.Medium
                        )
                    }
                )
            }

            // Footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "OpenVK Material Music",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )

                Text(
                    "AGPL-3.0 · © 2026 slauri.dev",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }

    if (accountSwitcherReady) {
        AccountSwitcherBottomSheet(
            accounts = accounts,
            accountProfiles = accountProfiles,
            activeAccountId = activeAccountId,
            onDismiss = {
                accountSwitcherReady = false
                onDismiss()
            },
            onAddAccount = {
                accountSwitcherReady = false
                onDismiss()
                onAddAccount()
            },
            onSwitchAccount = { accountId ->
                accountSwitcherReady = false
                onDismiss()
                onSwitchAccount(accountId)
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            title = {
                Text(stringResource(R.string.main_87))
            },
            text = {
                Text(stringResource(R.string.main_88))
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.error,
                        contentColor = colors.onError
                    )
                ) {
                    Text(stringResource(R.string.main_86))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(R.string.main_89))
                }
            }
        )
    }
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class
)
@Composable
private fun AccountSwitcherBottomSheet(
    accounts: List<SavedAccount>,
    accountProfiles: Map<Int, OpenVkUser>,
    activeAccountId: Int,
    onDismiss: () -> Unit,
    onAddAccount: () -> Unit,
    onSwitchAccount: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.onSurface,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = colors.onSurfaceVariant.copy(alpha = 0.4f)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Заголовок
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = stringResource(R.string.main_76)
                    )
                }

                Text(
                    text = stringResource(R.string.main_90),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Список аккаунтов
            accounts.forEach { account ->
                val isActive = account.id == activeAccountId

                AccountSwitcherItem(
                    account = account,
                    isActive = isActive,
                    profile = accountProfiles[account.id],
                    onClick = {
                        if (!isActive) {
                            onSwitchAccount(account.id)
                        }
                    }
                )
            }

            // Добавление аккаунта
            AccountAddItem(
                onClick = onAddAccount
            )
        }
    }
}

@Composable
private fun AccountSwitcherItem(
    account: SavedAccount,
    isActive: Boolean,
    profile: OpenVkUser?,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember {
        MutableInteractionSource()
    }
    val pressed by interactionSource.collectIsPressedAsState()

    val corner by animateDpAsState(
        targetValue = if (pressed) 20.dp else 28.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "accountCorner"
    )

    val shape = RoundedCornerShape(corner)

    val instance = account.instanceUrl
        .removePrefix("https://")
        .removePrefix("http://")
        .trimEnd('/')

    val accountName = profile?.let {
        listOf(it.firstName, it.lastName)
            .filter { name -> name.isNotBlank() }
            .joinToString(" ")
            .ifBlank { stringResource(R.string.main_account_fallback, account.id) }
    } ?: stringResource(R.string.main_account_fallback, account.id)

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        enabled = !isActive,
        shape = shape,
        color = if (isActive) {
            colors.secondaryContainer
        } else {
            colors.surfaceContainerHigh
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (profile?.avatarUrl != null) {
                UserAvatar(
                    imageUrl = profile.avatarUrl,
                    size = 48.dp
                )
            } else {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = colors.surfaceContainerHighest
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = accountName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface
                )

                Text(
                    text = instance,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1
                )
            }

            if (isActive) {
                Surface(
                    shape = CircleShape,
                    color = colors.primary,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = stringResource(R.string.main_75),
                            tint = colors.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else {
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AddAccountIcon() {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier.size(56.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = colors.tertiary,
            modifier = Modifier.size(44.dp)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(22.dp)
                .clip(MaterialShapes.Cookie12Sided.toShape())
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = colors.onPrimaryContainer,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun AccountAddItem(
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember {
        MutableInteractionSource()
    }
    val pressed by interactionSource.collectIsPressedAsState()

    val corner by animateDpAsState(
        targetValue = if (pressed) 20.dp else 28.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "addAccountCorner"
    )

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(corner),
        color = colors.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(MaterialShapes.Cookie12Sided.toShape())
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text = stringResource(R.string.main_73),
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun AccountStack(
    currentAvatar: String? = null,
    secondAvatar: String? = null
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier.size(
            width = 64.dp,
            height = 44.dp
        )
    ) {
        if (currentAvatar != null) {
            UserAvatar(
                imageUrl = currentAvatar,
                size = 40.dp
            )
        } else {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = colors.surfaceContainerHighest
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(32.dp),
            shape = CircleShape,
            color = colors.surface,
            border = BorderStroke(
                2.dp,
                colors.surface
            )
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                if (secondAvatar != null) {
                    UserAvatar(
                        imageUrl = secondAvatar,
                        size = 28.dp
                    )
                } else {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SheetSectionTitle(
    title: String
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(
            start = 12.dp,
            top = 2.dp,
            bottom = 0.dp
        )
    )
}

@Composable
private fun SheetGroup(
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        content = content
    )
}

@Composable
private fun SheetGroupItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickableNoAction(onClick)
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.width(18.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
private fun SheetItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    title: String,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickableNoAction(onClick)
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when {
            leadingContent != null -> leadingContent()
            icon != null -> Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.width(18.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f)
        )

        trailingContent?.invoke()
    }
}

@Composable
private fun AccountStack() {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier.width(72.dp).height(36.dp)
    ) {
        Box(
            modifier = Modifier
                .offset(x = 0.dp)
                .size(36.dp)
                .background(colors.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.AccountCircle,
                contentDescription = null,
                tint = colors.onPrimaryContainer
            )
        }

        Box(
            modifier = Modifier
                .offset(x = 18.dp)
                .size(36.dp)
                .background(colors.secondaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.AccountCircle,
                contentDescription = null,
                tint = colors.onSecondaryContainer
            )
        }

        Box(
            modifier = Modifier
                .offset(x = 36.dp)
                .size(36.dp)
                .background(colors.tertiaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.SwapHoriz,
                contentDescription = null,
                tint = colors.onTertiaryContainer
            )
        }
    }
}

@Composable
private fun Modifier.clickableNoAction(
    onClick: () -> Unit = {}
): Modifier {
    return this.then(
        Modifier
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
    )
}

private const val PODCASTS_OWNER_ID = -10067L
private const val PODCASTS_PLAYLIST_ID = Long.MIN_VALUE + 1L

private fun isOfficialOpenVkInstance(instanceUrl: String?): Boolean {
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
private fun HomeScreen(
    showAllTracks: Boolean,
    onAllTracksVisibilityChanged: (Boolean) -> Unit,
    selectedAlbum: OpenVkAlbum?,
    onOpenPlaylist: (OpenVkAlbum) -> Unit,
    onAlbumUpdated: (OpenVkAlbum) -> Unit,
    onClosePlaylist: () -> Unit,
    accessToken: String?,
    instanceUrl: String?,
    currentUserId: Long,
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
    var podcastTracks by remember { mutableStateOf<List<OpenVkAudio>>(emptyList()) }
    var podcastGroupAvatar by remember { mutableStateOf<String?>(null) }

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
        if (!isOfficialOpenVkInstance(instanceUrl)) podcastTracks = emptyList()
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
            if (isOfficialOpenVkInstance(instanceUrl)) {
                api.getGroupAvatar(accessToken, -PODCASTS_OWNER_ID)
                    .onSuccess { podcastGroupAvatar = it }
                    .onFailure { podcastGroupAvatar = null }
                api.getRecentAudio(accessToken = accessToken, count = 1, ownerId = PODCASTS_OWNER_ID)
                    .onSuccess { podcastTracks = it.take(1).map { track -> track.copy(coverUrl = podcastGroupAvatar) } }
                    .onFailure { podcastTracks = emptyList() }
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

    LaunchedEffect(accessToken, instanceUrl, offlineModeEnabled) {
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
        if (selectedAlbum != null) {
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

                // Подкасты сообщества OpenVK
                if (isOfficialOpenVkInstance(instanceUrl) && podcastTracks.isNotEmpty() && !offlineModeEnabled) {
                    item {
                        PodcastSection(
                            track = podcastTracks.first(), currentMediaId = currentMediaId,
                            playerIsPlaying = playerIsPlaying,
                            onOpenAll = { onOpenPlaylist(OpenVkAlbum(PODCASTS_PLAYLIST_ID, PODCASTS_OWNER_ID, context.getString(R.string.podcasts_title), context.getString(R.string.podcasts_source), podcastGroupAvatar)) },
                            onTrackClick = { track -> if (!playHomeQueue(listOf(track.copy(coverUrl = podcastGroupAvatar)), track)) Toast.makeText(context, context.getString(R.string.main_20), Toast.LENGTH_SHORT).show() },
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


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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

@Composable
private fun FilterLinesIcon(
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
private fun RecentTracksSection(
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

private fun formatAudioDuration(seconds: Int): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return "%02d:%02d".format(minutes, remainingSeconds)
}

@Composable
private fun PodcastSection(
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
private fun PlaylistsSection(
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
private fun ArtistsSection(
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
private val Cookie8Shape = object : Shape {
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
private fun SearchScreen(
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
private fun LibraryScreen(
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
@Composable
private fun FullScreenPlayer(
    controller: MediaController,
    settings: PlayerSettings = PlayerSettings(),
    savedAudioKeys: Set<String>,
    downloadedAudioKeys: Set<String>,
    downloadHistory: List<DownloadHistoryEntry>,
    favoriteUpdateInProgress: Boolean,
    lyricsCloseRevision: Int,
    onToggleSavedAudio: (OpenVkAudio) -> Unit,
    onTrackMenu: (OpenVkAudio) -> Unit,
    onDownloadTrack: (OpenVkAudio) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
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
        mutableLongStateOf(controller.duration.takeIf { it > 0L } ?: 0L)
    }
    var shuffleEnabled by remember(controller) {
        mutableStateOf(controller.shuffleModeEnabled)
    }
    var repeatMode by remember(controller) {
        mutableIntStateOf(controller.repeatMode)
    }
    var queueCount by remember(controller) {
        mutableIntStateOf(controller.mediaItemCount)
    }
    var currentIndex by remember(controller) {
        mutableIntStateOf(controller.currentMediaItemIndex)
    }
    var isSeeking by remember {
        mutableStateOf(false)
    }
    var showQueueSheet by rememberSaveable {
        mutableStateOf(false)
    }
    var showEffectsSheet by rememberSaveable {
        mutableStateOf(false)
    }
    var showLyricsSheet by rememberSaveable {
        mutableStateOf(false)
    }
    LaunchedEffect(lyricsCloseRevision) {
        if (lyricsCloseRevision > 0) showLyricsSheet = false
    }
    var queueRevision by remember { mutableIntStateOf(0) }
    var draggedQueueMediaId by remember { mutableStateOf<String?>(null) }
    var draggedQueueOffset by remember { mutableFloatStateOf(0f) }
    val queueListState = rememberLazyListState()

    DisposableEffect(controller) {
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                currentMediaItem = player.currentMediaItem
                isPlaying = player.isPlaying
                if (!isSeeking) {
                    currentPosition = player.currentPosition.coerceAtLeast(0L)
                }
                duration = player.duration.takeIf { it > 0L } ?: 0L
                shuffleEnabled = player.shuffleModeEnabled
                repeatMode = player.repeatMode
                queueCount = player.mediaItemCount
                currentIndex = player.currentMediaItemIndex
                if (events.contains(Player.EVENT_TIMELINE_CHANGED)) {
                    queueRevision++
                }
            }
        }

        controller.addListener(listener)
        onDispose {
            controller.removeListener(listener)
        }
    }

    LaunchedEffect(controller, currentMediaItem, showLyricsSheet) {
        while (currentMediaItem != null) {
            if (!isSeeking) {
                currentPosition = controller.currentPosition.coerceAtLeast(0L)
                duration = controller.duration.takeIf { it > 0L } ?: 0L
            }
            delay(if (isPlaying && showLyricsSheet) 50L else if (isPlaying) 300L else 900L)
        }
    }

    val mediaItem = currentMediaItem ?: return
    val metadata = mediaItem.mediaMetadata
    val title = metadata.title?.toString()
        ?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.main_106)
    val artist = metadata.artist?.toString()
        ?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.main_107)
    val mediaKey = mediaItem.mediaId
    val localDownloadKey = mediaKey
        .takeIf { it.startsWith("download_") }
        ?.removePrefix("download_")
    val localDownload = localDownloadKey?.let { key ->
        downloadHistory.firstOrNull { it.key == key }
    }
    val currentAudioParts = mediaKey.split("_")
    val currentOwnerId = localDownload?.ownerId
        ?: currentAudioParts.getOrNull(0)?.toLongOrNull()
    val currentAudioId = localDownload?.audioId
        ?: currentAudioParts.getOrNull(1)?.toLongOrNull()
    val localCoverUri = localDownload?.let { entry ->
        DownloadStorage(context).coverFile(
            entry.instanceKey,
            entry.ownerId,
            entry.audioId
        ).takeIf { it.isFile }?.let { Uri.fromFile(it) }
    }
    val artworkUri = metadata.artworkUri
        ?: localCoverUri
        ?: localDownload?.coverUrl?.let { Uri.parse(it) }
    val currentTrack = if (currentOwnerId != null && currentAudioId != null) {
        OpenVkAudio(
            id = currentAudioId,
            ownerId = currentOwnerId,
            artist = localDownload?.artist ?: artist,
            title = localDownload?.title ?: title,
            duration = localDownload?.duration ?: (duration / 1000L).toInt(),
            url = mediaItem.localConfiguration?.uri?.toString(),
            albumTitle = metadata.albumTitle?.toString(),
            albumId = metadata.extras?.getLong("album_id")?.takeIf { it > 0L },
            coverUrl = artworkUri?.toString()
        )
    } else null
    val currentTrackKey = currentTrack?.let { "${it.ownerId}_${it.id}" }
    val lyricsTrackKey = currentTrackKey ?: mediaKey
    val isSavedAudio = currentTrackKey?.let { it in savedAudioKeys } == true
    val colors = MaterialTheme.colorScheme
    val progressTint = if (settings.progressColor == "theme") colors.secondary else colors.primary
    val waveStroke = Stroke(
        width = with(androidx.compose.ui.platform.LocalDensity.current) { 5.dp.toPx() },
        cap = StrokeCap.Round
    )

    val motionScheme = MaterialTheme.motionScheme
    val spatialFast = motionScheme.fastSpatialSpec<Float>()
    val effectsFast = motionScheme.fastEffectsSpec<Color>()

    val previousInteraction = remember { MutableInteractionSource() }
    val playInteraction = remember { MutableInteractionSource() }
    val nextInteraction = remember { MutableInteractionSource() }

    val previousPressed by previousInteraction.collectIsPressedAsState()
    val playPressed by playInteraction.collectIsPressedAsState()
    val nextPressed by nextInteraction.collectIsPressedAsState()

    val previousMorph by animateFloatAsState(targetValue = if (previousPressed) 1f else 0f, animationSpec = spatialFast, label = "previous_button_morph")
    val playMorph by animateFloatAsState(targetValue = if (playPressed) 1f else 0f, animationSpec = spatialFast, label = "play_button_morph")
    val nextMorph by animateFloatAsState(targetValue = if (nextPressed) 1f else 0f, animationSpec = spatialFast, label = "next_button_morph")
    val playingMorph by animateFloatAsState(targetValue = if (isPlaying) 1f else 0f, animationSpec = motionScheme.defaultSpatialSpec(), label = "play_state_morph")

    val neighborMorph = maxOf(previousMorph, nextMorph)
    val previousScale = (1f + 0.12f * previousMorph - 0.08f * playMorph).coerceIn(0.85f, 1.2f)
    val playScale = (1f + 0.10f * playMorph - 0.06f * neighborMorph).coerceIn(0.88f, 1.18f)
    val nextScale = (1f + 0.12f * nextMorph - 0.08f * playMorph).coerceIn(0.85f, 1.2f)

    val previousCorner = (28.dp - 10.dp * maxOf(previousMorph, playMorph)).coerceAtLeast(12.dp)
    val nextCorner = (28.dp - 10.dp * maxOf(nextMorph, playMorph)).coerceAtLeast(12.dp)
    val playCorner = (44.dp - 18.dp * playingMorph - 6.dp * playMorph).coerceAtLeast(18.dp)

    val playContainerColor by animateColorAsState(
        targetValue = if (isPlaying) colors.primary else colors.primaryContainer,
        animationSpec = effectsFast,
        label = "play_container_color"
    )
    val playContentColor by animateColorAsState(
        targetValue = if (isPlaying) colors.onPrimary else colors.onPrimaryContainer,
        animationSpec = effectsFast,
        label = "play_content_color"
    )
    val progress = if (duration > 0L) {
        (currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 300),
        label = "full_player_wavy_progress"
    )

    val playedIndices = remember(queueCount, currentIndex, shuffleEnabled, queueRevision) {
        if (queueCount <= 1 || currentIndex !in 0 until queueCount) {
            emptyList()
        } else if (!shuffleEnabled) {
            (0 until currentIndex).toList()
        } else {
            val timeline = controller.currentTimeline
            val visited = mutableSetOf(currentIndex)
            val previous = mutableListOf<Int>()
            var previousIndex = timeline.getPreviousWindowIndex(
                currentIndex, Player.REPEAT_MODE_OFF, true
            )
            while (
                previousIndex in 0 until queueCount &&
                visited.add(previousIndex) &&
                previous.size < queueCount - 1
            ) {
                previous.add(previousIndex)
                previousIndex = timeline.getPreviousWindowIndex(
                    previousIndex, Player.REPEAT_MODE_OFF, true
                )
            }
            previous.asReversed()
        }
    }

    val upcomingIndices = remember(queueCount, currentIndex, shuffleEnabled, queueRevision) {
        if (queueCount <= 1 || currentIndex !in 0 until queueCount) {
            emptyList()
        } else if (!shuffleEnabled) {
            (currentIndex + 1 until queueCount).toList()
        } else {
            val timeline = controller.currentTimeline
            val visited = mutableSetOf(currentIndex)
            val result = mutableListOf<Int>()
            var nextIndex = timeline.getNextWindowIndex(
                currentIndex,
                Player.REPEAT_MODE_OFF,
                true
            )
            while (
                nextIndex in 0 until queueCount &&
                visited.add(nextIndex) &&
                result.size < queueCount - 1
            ) {
                result.add(nextIndex)
                nextIndex = timeline.getNextWindowIndex(
                    nextIndex,
                    Player.REPEAT_MODE_OFF,
                    true
                )
            }
            for (index in 0 until queueCount) {
                if (visited.add(index)) result.add(index)
            }
            result
        }
    }

    androidx.activity.compose.BackHandler(onBack = onClose)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.surface,
        contentColor = colors.onSurface
    ) {
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .background(colors.background)
        ) {
            val compactLayout = maxHeight < 680.dp
            val playerSectionSpacing = when {
                maxHeight < 600.dp -> 8.dp
                maxHeight < 720.dp -> 10.dp
                else -> 14.dp
            }
            val coverSize = minOf(
                maxWidth - 24.dp,
                (maxHeight * 0.38f).coerceIn(176.dp, 360.dp)
            )
            val actionButtonHeight = when (settings.controlsSize) {
                "compact" -> 48.dp
                "large" -> 64.dp
                else -> if (compactLayout) 48.dp else 56.dp
            }
            val actionIconSize = when (settings.controlsSize) {
                "compact" -> 18.dp
                "large" -> 26.dp
                else -> if (compactLayout) 18.dp else 20.dp
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(maxHeight * 0.56f)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colors.primary.copy(alpha = 0.28f),
                                colors.primary.copy(alpha = 0.14f),
                                colors.background
                            )
                        )
                    )
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    top = 0.dp,
                    end = 20.dp,
                    bottom = if (compactLayout) 100.dp else 112.dp
                ),
                verticalArrangement = Arrangement.spacedBy(playerSectionSpacing)
            ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (compactLayout) 48.dp else 56.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onClose) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = stringResource(R.string.main_112)
                        )
                    }
                    Text(
                        text = stringResource(R.string.main_189),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    IconButton(onClick = { currentTrack?.let(onTrackMenu) }, enabled = currentTrack != null) {
                        Icon(
                            Icons.Default.MoreHoriz,
                            contentDescription = stringResource(R.string.main_190)
                        )
                    }
                }
            }

            item {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val density = androidx.compose.ui.platform.LocalDensity.current
                    val coverTargetSize = if (showLyricsSheet) 64.dp else coverSize
                    val coverAnimatedSize by animateDpAsState(
                        targetValue = coverTargetSize,
                        animationSpec = motionScheme.defaultSpatialSpec(),
                        label = "player_cover_size"
                    )
                    val coverAnimatedX by animateDpAsState(
                        targetValue = if (showLyricsSheet) 0.dp else (maxWidth - coverSize) / 2,
                        animationSpec = motionScheme.defaultSpatialSpec(),
                        label = "player_cover_x"
                    )
                    val coverAnimatedCorner by animateDpAsState(
                        targetValue = if (showLyricsSheet) 14.dp else 48.dp,
                        animationSpec = motionScheme.defaultSpatialSpec(),
                        label = "player_cover_corner"
                    )
                    val coverAnimatedHeight by animateDpAsState(
                        targetValue = if (showLyricsSheet) 72.dp else coverSize,
                        animationSpec = motionScheme.defaultSpatialSpec(),
                        label = "player_cover_container_height"
                    )
                    val coverSwipeThreshold = with(density) { 56.dp.toPx() }
                    val coverSwipeModifier = if (!showLyricsSheet && settings.swipeCoverToChangeTrack) {
                        Modifier.pointerInput(controller, coverSwipeThreshold) {
                            var dragDistance = 0f
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    dragDistance += dragAmount
                                },
                                onDragEnd = {
                                    if (dragDistance <= -coverSwipeThreshold) controller.seekToNextMediaItem()
                                    if (dragDistance >= coverSwipeThreshold) controller.seekToPreviousMediaItem()
                                    dragDistance = 0f
                                },
                                onDragCancel = { dragDistance = 0f }
                            )
                        }
                    } else Modifier

                    Box(
                        modifier = Modifier.fillMaxWidth().height(coverAnimatedHeight)
                    ) {
                        TrackCover(
                            imageUrl = metadata.artworkUri?.toString(),
                            size = coverAnimatedSize,
                            shape = RoundedCornerShape(coverAnimatedCorner),
                            modifier = Modifier.offset(x = coverAnimatedX).then(coverSwipeModifier)
                        )
                        AnimatedVisibility(
                            visible = showLyricsSheet,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 78.dp, top = 2.dp),
                            enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                                slideInHorizontally(motionScheme.defaultSpatialSpec()) { -it / 6 },
                            exit = fadeOut(motionScheme.fastEffectsSpec()) +
                                slideOutHorizontally(motionScheme.fastSpatialSpec()) { -it / 6 }
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(end = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = artist,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(
                    visible = !showLyricsSheet,
                    enter = expandVertically(animationSpec = tween(380)) + fadeIn(animationSpec = tween(300)),
                    exit = shrinkVertically(animationSpec = tween(280)) + fadeOut(animationSpec = tween(180))
                ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = if (settings.titleAlignment == "center") 56.dp else 0.dp,
                                    end = 56.dp
                                ),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalAlignment = if (settings.titleAlignment == "center") Alignment.CenterHorizontally else Alignment.Start
                        ) {
                            Text(
                                text = title,
                                modifier = Modifier.fillMaxWidth(),
                                style = when (settings.titleSize) {
                                    "small" -> MaterialTheme.typography.titleLarge
                                    "large" -> MaterialTheme.typography.headlineLarge
                                    else -> MaterialTheme.typography.headlineSmall
                                },
                                textAlign = if (settings.titleAlignment == "center") TextAlign.Center else TextAlign.Start,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = artist,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = if (settings.titleAlignment == "center") TextAlign.Center else TextAlign.Start,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        val favoriteShape = RoundedCornerShape(14.dp)
                        Row(
                            modifier = Modifier.align(Alignment.CenterEnd),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val currentTrackDownloaded = currentTrack?.let {
                                "${it.ownerId}_${it.id}" in downloadedAudioKeys
                            } == true
                            Surface(
                                onClick = { currentTrack?.let(onDownloadTrack) },
                                modifier = Modifier.size(44.dp),
                                shape = favoriteShape,
                                color = if (currentTrackDownloaded) colors.errorContainer.copy(alpha = 0.35f) else Color.Transparent,
                                contentColor = if (currentTrackDownloaded) colors.error else colors.onSurfaceVariant,
                                enabled = currentTrack != null
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (currentTrackDownloaded) Icons.Default.DeleteOutline else Icons.Default.Download,
                                        contentDescription = if (currentTrackDownloaded) stringResource(R.string.main_183) else stringResource(R.string.main_139),
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = { currentTrack?.let(onToggleSavedAudio) },
                                modifier = Modifier.size(48.dp),
                                shape = favoriteShape,
                                color = if (isSavedAudio) colors.surfaceVariant else Color.Transparent,
                                contentColor = if (isSavedAudio) colors.primary else colors.onSurfaceVariant,
                                enabled = !favoriteUpdateInProgress && currentOwnerId != null && currentAudioId != null
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isSavedAudio) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = if (isSavedAudio) stringResource(R.string.main_191) else stringResource(R.string.main_192),
                                        modifier = Modifier.size(25.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }

            if (showLyricsSheet) item {
                LyricsSearchPanel(
                    trackTitle = title,
                    artist = artist,
                    trackKey = lyricsTrackKey,
                    album = metadata.albumTitle?.toString(),
                    durationSeconds = (duration / 1000L).toInt(),
                    contentHeight = coverSize,
                    positionMs = currentPosition,
                    onSeekTo = { controller.seekTo(it) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Only the unplayed part keeps the muted track.
                        Box(
                            modifier = Modifier
                                .width(maxWidth * (1f - animatedProgress.coerceIn(0f, 1f)))
                                .height(6.dp)
                                .align(Alignment.CenterEnd)
                                .clip(CircleShape)
                                .background(colors.surfaceVariant)
                        )

                        if (settings.fullscreenWaveEnabled) {
                            LinearWavyProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier.fillMaxWidth().height(16.dp),
                                color = progressTint,
                                trackColor = colors.surfaceVariant,
                                stroke = waveStroke,
                                trackStroke = waveStroke,
                                gapSize = 0.dp,
                                amplitude = { if (isPlaying) 0.62f else 0f },
                                wavelength = 20.dp,
                                waveSpeed = if (isPlaying) 20.dp else 0.dp
                            )
                            Box(
                                modifier = Modifier.width(maxWidth * animatedProgress.coerceIn(0f, 1f))
                                    .fillMaxHeight().align(Alignment.CenterStart),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Box(
                                    modifier = Modifier.width(6.dp).height(36.dp).offset(x = 4.dp)
                                        .clip(RoundedCornerShape(3.dp)).background(progressTint)
                                )
                            }
                        } else {
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier.fillMaxWidth().height(4.dp).align(Alignment.Center),
                                color = progressTint,
                                trackColor = colors.surfaceVariant
                            )
                        }
                        Slider(
                            value = if (duration > 0L) currentPosition.coerceIn(0L, duration).toFloat() else 0f,
                            onValueChange = {
                                isSeeking = true
                                currentPosition = it.toLong()
                            },
                            onValueChangeFinished = {
                                controller.seekTo(currentPosition.coerceIn(0L, duration))
                                isSeeking = false
                            },
                            valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
                            enabled = duration > 0L,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = Color.Transparent,
                                activeTrackColor = Color.Transparent,
                                inactiveTrackColor = Color.Transparent,
                                activeTickColor = Color.Transparent,
                                inactiveTickColor = Color.Transparent
                            )
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            formatPlayerTime(currentPosition),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant
                        )
                        Text(
                            formatPlayerTime(duration),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Fixed edge controls; only the center group changes width.
                        AnimatedVisibility(visible = settings.shuffleRepeatVisible) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    onClick = {
                                        controller.shuffleModeEnabled = !controller.shuffleModeEnabled
                                        shuffleEnabled = controller.shuffleModeEnabled
                                    },
                                    modifier = Modifier.size(48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (shuffleEnabled) colors.secondaryContainer else Color.Transparent,
                                    contentColor = if (shuffleEnabled) colors.onSecondaryContainer else colors.onSurfaceVariant
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Shuffle, contentDescription = if (shuffleEnabled) stringResource(R.string.main_193) else stringResource(R.string.main_194), modifier = Modifier.size(24.dp))
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                            }
                        }
                        Box(
                            modifier = Modifier.weight(1f).height(104.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(104.dp)
                            ) {
                                Surface(
                                    onClick = { controller.seekToPreviousMediaItem() },
                                    interactionSource = previousInteraction,
                                    modifier = Modifier.align(Alignment.CenterStart)
                                        .size(width = 64.dp, height = 56.dp)
                                        .graphicsLayer {
                                            scaleX = previousScale
                                            scaleY = previousScale
                                        },
                                    shape = RoundedCornerShape(previousCorner),
                                    color = colors.secondaryContainer,
                                    contentColor = colors.primary
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.SkipPrevious, contentDescription = stringResource(R.string.main_108), modifier = Modifier.size(34.dp))
                                    }
                                }
                                Surface(
                                    onClick = { controller.seekToNextMediaItem() },
                                    interactionSource = nextInteraction,
                                    modifier = Modifier.align(Alignment.CenterEnd)
                                        .size(width = 64.dp, height = 56.dp)
                                        .graphicsLayer {
                                            scaleX = nextScale
                                            scaleY = nextScale
                                        },
                                    shape = RoundedCornerShape(nextCorner),
                                    color = colors.secondaryContainer,
                                    contentColor = colors.primary
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.SkipNext, contentDescription = stringResource(R.string.main_111), modifier = Modifier.size(34.dp))
                                    }
                                }
                                Surface(
                                    onClick = { if (controller.isPlaying) controller.pause() else controller.play() },
                                    interactionSource = playInteraction,
                                    modifier = Modifier.align(Alignment.Center)
                                        .size(width = 96.dp, height = 88.dp)
                                        .graphicsLayer {
                                            scaleX = playScale
                                            scaleY = playScale
                                        },
                                    shape = RoundedCornerShape(playCorner),
                                    color = playContainerColor,
                                    contentColor = playContentColor
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        AnimatedContent(
                                            targetState = isPlaying,
                                            transitionSpec = {
                                                (scaleIn(motionScheme.fastSpatialSpec()) + fadeIn(motionScheme.fastEffectsSpec()))
                                                    .togetherWith(
                                                        scaleOut(motionScheme.fastSpatialSpec()) + fadeOut(motionScheme.fastEffectsSpec())
                                                    )
                                            },
                                            label = "play_pause_icon"
                                        ) { playing ->
                                            Icon(
                                                imageVector = if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                contentDescription = if (playing) stringResource(R.string.main_109) else stringResource(R.string.main_110),
                                                modifier = Modifier.size(48.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        AnimatedVisibility(visible = settings.shuffleRepeatVisible) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    onClick = {
                                        val nextMode = when (controller.repeatMode) {
                                    Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                                    Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                                    else -> Player.REPEAT_MODE_OFF
                                }
                                controller.repeatMode = nextMode
                                repeatMode = nextMode
                            },
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = if (repeatMode != Player.REPEAT_MODE_OFF) colors.secondaryContainer else Color.Transparent,
                            contentColor = if (repeatMode != Player.REPEAT_MODE_OFF) colors.onSecondaryContainer else colors.onSurfaceVariant
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Repeat, contentDescription = when (repeatMode) {
                                        Player.REPEAT_MODE_ALL -> stringResource(R.string.main_195)
                                        Player.REPEAT_MODE_ONE -> stringResource(R.string.main_196)
                                        else -> stringResource(R.string.main_197)
                                    }, modifier = Modifier.fillMaxSize())
                                    if (repeatMode == Player.REPEAT_MODE_ONE) {
                                        Box(
                                            modifier = Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-4).dp)
                                                .size(15.dp).background(colors.primary, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("1", style = MaterialTheme.typography.labelSmall, color = colors.onPrimary, fontWeight = FontWeight.Bold)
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
            // Floating controls remain anchored to the bottom edge.
            val effectsCorner by animateDpAsState(
                targetValue = if (showEffectsSheet) 50.dp else 26.dp,
                animationSpec = motionScheme.fastSpatialSpec(),
                label = "effects_button_corner"
            )
            val lyricsCorner by animateDpAsState(
                targetValue = if (showLyricsSheet) 50.dp else 8.dp,
                animationSpec = motionScheme.fastSpatialSpec(),
                label = "lyrics_button_corner"
            )
            val queueButtonCorner by animateDpAsState(
                targetValue = if (showQueueSheet) 50.dp else 26.dp,
                animationSpec = motionScheme.fastSpatialSpec(),
                label = "queue_button_corner"
            )
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = if (compactLayout) 8.dp else 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        showEffectsSheet = true
                        showLyricsSheet = false
                        showQueueSheet = false
                    },
                    modifier = Modifier.weight(1f).height(actionButtonHeight),
                    shape = RoundedCornerShape(
                        topStart = effectsCorner,
                        bottomStart = effectsCorner,
                        topEnd = 6.dp,
                        bottomEnd = 6.dp
                    ),
                    color = if (showEffectsSheet) colors.primary else colors.surfaceContainerHigh,
                    contentColor = if (showEffectsSheet) colors.onPrimary else colors.onSurface,
                    shadowElevation = 6.dp
                ) {
                    Row(Modifier.fillMaxSize().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(actionIconSize))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.main_198), style = if (compactLayout) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
                Surface(
                    onClick = {
                        showLyricsSheet = !showLyricsSheet
                        showEffectsSheet = false
                        showQueueSheet = false
                    },
                    modifier = Modifier.weight(1f).height(actionButtonHeight),
                    shape = RoundedCornerShape(lyricsCorner),
                    color = if (showLyricsSheet) colors.primary else colors.surfaceContainerHigh,
                    contentColor = if (showLyricsSheet) colors.onPrimary else colors.onSurface,
                    shadowElevation = 6.dp
                ) {
                    Row(Modifier.fillMaxSize().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Subtitles, contentDescription = null, modifier = Modifier.size(actionIconSize))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.main_199), style = if (compactLayout) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
                Surface(
                    onClick = {
                        showQueueSheet = true
                        showEffectsSheet = false
                        showLyricsSheet = false
                    },
                    modifier = Modifier.weight(1f).height(actionButtonHeight),
                    shape = RoundedCornerShape(
                        topStart = 6.dp,
                        bottomStart = 6.dp,
                        topEnd = queueButtonCorner,
                        bottomEnd = queueButtonCorner
                    ),
                    color = if (showQueueSheet) colors.primary else colors.surfaceContainerHigh,
                    contentColor = if (showQueueSheet) colors.onPrimary else colors.onSurface,
                    shadowElevation = 6.dp
                ) {
                    Row(Modifier.fillMaxSize().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.QueueMusic, contentDescription = null, modifier = Modifier.size(actionIconSize))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.main_200), style = if (compactLayout) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
            }
            if (showEffectsSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showEffectsSheet = false },
                    containerColor = colors.surfaceContainerLow,
                    contentColor = colors.onSurface
                ) {
                    EffectsBottomSheetContent(controller = controller)
                }
            }
            if (showQueueSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showQueueSheet = false },
                    containerColor = colors.surfaceContainerLow,
                    contentColor = colors.onSurface
                ) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.main_200), style = MaterialTheme.typography.titleLarge, color = colors.primary)
                                Text(formatTrackCount(upcomingIndices.size, context), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                            }
                            val shuffleCorner by animateDpAsState(
                                targetValue = if (shuffleEnabled) 12.dp else 16.dp,
                                animationSpec = motionScheme.defaultSpatialSpec(),
                                label = "queue_shuffle_corner"
                            )
                            Surface(
                                onClick = {
                                    controller.shuffleModeEnabled = !controller.shuffleModeEnabled
                                    shuffleEnabled = controller.shuffleModeEnabled
                                },
                                shape = RoundedCornerShape(shuffleCorner),
                                color = if (shuffleEnabled) colors.surfaceVariant else Color.Transparent,
                                contentColor = colors.onSurfaceVariant,
                                border = BorderStroke(1.dp, colors.outlineVariant)
                            ) {
                                Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Text(stringResource(R.string.main_155), style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        val queueIndices = playedIndices + listOf(currentIndex).filter { it in 0 until queueCount } + upcomingIndices
                        if (queueIndices.isEmpty()) {
                            Text(stringResource(R.string.main_201), modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                                style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
                        } else {
                            LazyColumn(
                                state = queueListState,
                                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 20.dp)
                            ) {
                                items(
                                    queueIndices,
                                    key = { queueIndex -> controller.getMediaItemAt(queueIndex).mediaId }
                                ) { index ->
                                    val queueItem = controller.getMediaItemAt(index)
                                    val isAlreadyPlayed = index in playedIndices
                                    val isCurrentlyPlaying = index == currentIndex
                                    val queueMetadata = queueItem.mediaMetadata
                                    val queueTitle = queueMetadata.title?.toString()?.takeIf { it.isNotBlank() } ?: stringResource(R.string.main_106)
                                    val queueArtist = queueMetadata.artist?.toString()?.takeIf { it.isNotBlank() } ?: stringResource(R.string.main_107)
                                    Surface(
                                        onClick = {
                                            controller.seekTo(index, 0L)
                                            controller.play()
                                            showQueueSheet = false
                                        },
                                        modifier = Modifier
                                            .animateItem()
                                            .fillMaxWidth()
                                            .graphicsLayer {
                                                translationY = if (draggedQueueMediaId == queueItem.mediaId) draggedQueueOffset else 0f
                                                alpha = when {
                                                    draggedQueueMediaId == queueItem.mediaId -> 0.88f
                                                    isAlreadyPlayed -> 0.48f
                                                    else -> 1f
                                                }
                                            }
                                            .pointerInput(queueItem.mediaId, shuffleEnabled) {
                                                if (!shuffleEnabled && !isAlreadyPlayed && !isCurrentlyPlaying) {
                                                    detectDragGesturesAfterLongPress(
                                                        onDragStart = {
                                                            draggedQueueMediaId = queueItem.mediaId
                                                            draggedQueueOffset = 0f
                                                        },
                                                        onDragEnd = {
                                                            draggedQueueMediaId = null
                                                            draggedQueueOffset = 0f
                                                        },
                                                        onDragCancel = {
                                                            draggedQueueMediaId = null
                                                            draggedQueueOffset = 0f
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            if (draggedQueueMediaId != queueItem.mediaId) {
                                                                return@detectDragGesturesAfterLongPress
                                                            }
                                                            draggedQueueOffset += dragAmount.y
                                                            val visibleItems = queueListState.layoutInfo.visibleItemsInfo
                                                            val draggedInfo = visibleItems.firstOrNull {
                                                                it.key == draggedQueueMediaId
                                                            } ?: return@detectDragGesturesAfterLongPress
                                                            val draggedCenter = draggedInfo.offset +
                                                                draggedInfo.size / 2f + draggedQueueOffset
                                                            val targetInfo = visibleItems.firstOrNull { info ->
                                                                info.key != draggedQueueMediaId &&
                                                                    draggedCenter >= info.offset &&
                                                                    draggedCenter <= info.offset + info.size
                                                            } ?: return@detectDragGesturesAfterLongPress
                                                            val targetMediaId = targetInfo.key as? String
                                                                ?: return@detectDragGesturesAfterLongPress
                                                            val fromIndex = (0 until controller.mediaItemCount)
                                                                .firstOrNull {
                                                                    controller.getMediaItemAt(it).mediaId == draggedQueueMediaId
                                                                } ?: return@detectDragGesturesAfterLongPress
                                                            val toIndex = (0 until controller.mediaItemCount)
                                                                .firstOrNull {
                                                                    controller.getMediaItemAt(it).mediaId == targetMediaId
                                                                } ?: return@detectDragGesturesAfterLongPress
                                                            if (fromIndex > currentIndex && toIndex > currentIndex && fromIndex != toIndex) {
                                                                controller.moveMediaItem(fromIndex, toIndex)
                                                                queueRevision++
                                                                draggedQueueOffset = 0f
                                                            }
                                                        }
                                                    )
                                                }
                                            },
                                        shape = MaterialTheme.shapes.large,
                                        color = if (isCurrentlyPlaying) {
                                            colors.primaryContainer.copy(alpha = 0.34f)
                                        } else {
                                            colors.surfaceContainer
                                        }
                                    ) {
                                        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                            TrackCover(
                                                imageUrl = queueMetadata.artworkUri?.toString(),
                                                size = 52.dp,
                                                shape = RoundedCornerShape(14.dp),
                                                isCurrentTrack = isCurrentlyPlaying,
                                                showPlayingBars = isCurrentlyPlaying && isPlaying
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(queueTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(queueArtist, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            if (!shuffleEnabled) {
                                                Icon(
                                                    Icons.Default.DragHandle,
                                                    contentDescription = stringResource(R.string.main_202),
                                                    tint = colors.onSurfaceVariant,
                                                    modifier = Modifier.size(22.dp)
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
}

private fun formatPlayerTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds.coerceAtLeast(0L) / 1000L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
}


private fun formatTrackCount(count: Int, context: android.content.Context): String {
    val mod100 = count % 100
    val mod10 = count % 10
    val word = when {
        mod100 in 11..14 -> context.getString(R.string.main_203)
        mod10 == 1 -> context.getString(R.string.main_204)
        mod10 in 2..4 -> context.getString(R.string.main_205)
        else -> context.getString(R.string.main_203)
    }
    return count.toString() + " " + word
}@Composable
internal fun FullScreenPlayer(
    controller: MediaController,
    settings: PlayerSettings = PlayerSettings(),
    savedAudioKeys: Set<String>,
    downloadedAudioKeys: Set<String>,
    downloadHistory: List<DownloadHistoryEntry>,
    favoriteUpdateInProgress: Boolean,
    lyricsCloseRevision: Int,
    onToggleSavedAudio: (OpenVkAudio) -> Unit,
    onTrackMenu: (OpenVkAudio) -> Unit,
    onDownloadTrack: (OpenVkAudio) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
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
        mutableLongStateOf(controller.duration.takeIf { it > 0L } ?: 0L)
    }
    var shuffleEnabled by remember(controller) {
        mutableStateOf(controller.shuffleModeEnabled)
    }
    var repeatMode by remember(controller) {
        mutableIntStateOf(controller.repeatMode)
    }
    var queueCount by remember(controller) {
        mutableIntStateOf(controller.mediaItemCount)
    }
    var currentIndex by remember(controller) {
        mutableIntStateOf(controller.currentMediaItemIndex)
    }
    var isSeeking by remember {
        mutableStateOf(false)
    }
    var showQueueSheet by rememberSaveable {
        mutableStateOf(false)
    }
    var showEffectsSheet by rememberSaveable {
        mutableStateOf(false)
    }
    var showLyricsSheet by rememberSaveable {
        mutableStateOf(false)
    }
    LaunchedEffect(lyricsCloseRevision) {
        if (lyricsCloseRevision > 0) showLyricsSheet = false
    }
    var queueRevision by remember { mutableIntStateOf(0) }
    var draggedQueueMediaId by remember { mutableStateOf<String?>(null) }
    var draggedQueueOffset by remember { mutableFloatStateOf(0f) }
    val queueListState = rememberLazyListState()

    DisposableEffect(controller) {
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                currentMediaItem = player.currentMediaItem
                isPlaying = player.isPlaying
                if (!isSeeking) {
                    currentPosition = player.currentPosition.coerceAtLeast(0L)
                }
                duration = player.duration.takeIf { it > 0L } ?: 0L
                shuffleEnabled = player.shuffleModeEnabled
                repeatMode = player.repeatMode
                queueCount = player.mediaItemCount
                currentIndex = player.currentMediaItemIndex
                if (events.contains(Player.EVENT_TIMELINE_CHANGED)) {
                    queueRevision++
                }
            }
        }

        controller.addListener(listener)
        onDispose {
            controller.removeListener(listener)
        }
    }

    LaunchedEffect(controller, currentMediaItem, showLyricsSheet) {
        while (currentMediaItem != null) {
            if (!isSeeking) {
                currentPosition = controller.currentPosition.coerceAtLeast(0L)
                duration = controller.duration.takeIf { it > 0L } ?: 0L
            }
            delay(if (isPlaying && showLyricsSheet) 50L else if (isPlaying) 300L else 900L)
        }
    }

    val mediaItem = currentMediaItem ?: return
    val metadata = mediaItem.mediaMetadata
    val title = metadata.title?.toString()
        ?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.main_106)
    val artist = metadata.artist?.toString()
        ?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.main_107)
    val mediaKey = mediaItem.mediaId
    val localDownloadKey = mediaKey
        .takeIf { it.startsWith("download_") }
        ?.removePrefix("download_")
    val localDownload = localDownloadKey?.let { key ->
        downloadHistory.firstOrNull { it.key == key }
    }
    val currentAudioParts = mediaKey.split("_")
    val currentOwnerId = localDownload?.ownerId
        ?: currentAudioParts.getOrNull(0)?.toLongOrNull()
    val currentAudioId = localDownload?.audioId
        ?: currentAudioParts.getOrNull(1)?.toLongOrNull()
    val localCoverUri = localDownload?.let { entry ->
        DownloadStorage(context).coverFile(
            entry.instanceKey,
            entry.ownerId,
            entry.audioId
        ).takeIf { it.isFile }?.let { Uri.fromFile(it) }
    }
    val artworkUri = metadata.artworkUri
        ?: localCoverUri
        ?: localDownload?.coverUrl?.let { Uri.parse(it) }
    val currentTrack = if (currentOwnerId != null && currentAudioId != null) {
        OpenVkAudio(
            id = currentAudioId,
            ownerId = currentOwnerId,
            artist = localDownload?.artist ?: artist,
            title = localDownload?.title ?: title,
            duration = localDownload?.duration ?: (duration / 1000L).toInt(),
            url = mediaItem.localConfiguration?.uri?.toString(),
            albumTitle = metadata.albumTitle?.toString(),
            albumId = metadata.extras?.getLong("album_id")?.takeIf { it > 0L },
            coverUrl = artworkUri?.toString()
        )
    } else null
    val currentTrackKey = currentTrack?.let { "${it.ownerId}_${it.id}" }
    val lyricsTrackKey = currentTrackKey ?: mediaKey
    val isSavedAudio = currentTrackKey?.let { it in savedAudioKeys } == true
    val colors = MaterialTheme.colorScheme
    val progressTint = if (settings.progressColor == "theme") colors.secondary else colors.primary
    val waveStroke = Stroke(
        width = with(androidx.compose.ui.platform.LocalDensity.current) { 5.dp.toPx() },
        cap = StrokeCap.Round
    )

    val motionScheme = MaterialTheme.motionScheme
    val spatialFast = motionScheme.fastSpatialSpec<Float>()
    val effectsFast = motionScheme.fastEffectsSpec<Color>()

    val previousInteraction = remember { MutableInteractionSource() }
    val playInteraction = remember { MutableInteractionSource() }
    val nextInteraction = remember { MutableInteractionSource() }

    val previousPressed by previousInteraction.collectIsPressedAsState()
    val playPressed by playInteraction.collectIsPressedAsState()
    val nextPressed by nextInteraction.collectIsPressedAsState()

    val previousMorph by animateFloatAsState(targetValue = if (previousPressed) 1f else 0f, animationSpec = spatialFast, label = "previous_button_morph")
    val playMorph by animateFloatAsState(targetValue = if (playPressed) 1f else 0f, animationSpec = spatialFast, label = "play_button_morph")
    val nextMorph by animateFloatAsState(targetValue = if (nextPressed) 1f else 0f, animationSpec = spatialFast, label = "next_button_morph")
    val playingMorph by animateFloatAsState(targetValue = if (isPlaying) 1f else 0f, animationSpec = motionScheme.defaultSpatialSpec(), label = "play_state_morph")

    val neighborMorph = maxOf(previousMorph, nextMorph)
    val previousScale = (1f + 0.12f * previousMorph - 0.08f * playMorph).coerceIn(0.85f, 1.2f)
    val playScale = (1f + 0.10f * playMorph - 0.06f * neighborMorph).coerceIn(0.88f, 1.18f)
    val nextScale = (1f + 0.12f * nextMorph - 0.08f * playMorph).coerceIn(0.85f, 1.2f)

    val previousCorner = (28.dp - 10.dp * maxOf(previousMorph, playMorph)).coerceAtLeast(12.dp)
    val nextCorner = (28.dp - 10.dp * maxOf(nextMorph, playMorph)).coerceAtLeast(12.dp)
    val playCorner = (44.dp - 18.dp * playingMorph - 6.dp * playMorph).coerceAtLeast(18.dp)

    val playContainerColor by animateColorAsState(
        targetValue = if (isPlaying) colors.primary else colors.primaryContainer,
        animationSpec = effectsFast,
        label = "play_container_color"
    )
    val playContentColor by animateColorAsState(
        targetValue = if (isPlaying) colors.onPrimary else colors.onPrimaryContainer,
        animationSpec = effectsFast,
        label = "play_content_color"
    )
    val progress = if (duration > 0L) {
        (currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 300),
        label = "full_player_wavy_progress"
    )

    val playedIndices = remember(queueCount, currentIndex, shuffleEnabled, queueRevision) {
        if (queueCount <= 1 || currentIndex !in 0 until queueCount) {
            emptyList()
        } else if (!shuffleEnabled) {
            (0 until currentIndex).toList()
        } else {
            val timeline = controller.currentTimeline
            val visited = mutableSetOf(currentIndex)
            val previous = mutableListOf<Int>()
            var previousIndex = timeline.getPreviousWindowIndex(
                currentIndex, Player.REPEAT_MODE_OFF, true
            )
            while (
                previousIndex in 0 until queueCount &&
                visited.add(previousIndex) &&
                previous.size < queueCount - 1
            ) {
                previous.add(previousIndex)
                previousIndex = timeline.getPreviousWindowIndex(
                    previousIndex, Player.REPEAT_MODE_OFF, true
                )
            }
            previous.asReversed()
        }
    }

    val upcomingIndices = remember(queueCount, currentIndex, shuffleEnabled, queueRevision) {
        if (queueCount <= 1 || currentIndex !in 0 until queueCount) {
            emptyList()
        } else if (!shuffleEnabled) {
            (currentIndex + 1 until queueCount).toList()
        } else {
            val timeline = controller.currentTimeline
            val visited = mutableSetOf(currentIndex)
            val result = mutableListOf<Int>()
            var nextIndex = timeline.getNextWindowIndex(
                currentIndex,
                Player.REPEAT_MODE_OFF,
                true
            )
            while (
                nextIndex in 0 until queueCount &&
                visited.add(nextIndex) &&
                result.size < queueCount - 1
            ) {
                result.add(nextIndex)
                nextIndex = timeline.getNextWindowIndex(
                    nextIndex,
                    Player.REPEAT_MODE_OFF,
                    true
                )
            }
            for (index in 0 until queueCount) {
                if (visited.add(index)) result.add(index)
            }
            result
        }
    }

    androidx.activity.compose.BackHandler(onBack = onClose)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.surface,
        contentColor = colors.onSurface
    ) {
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .background(colors.background)
        ) {
            val compactLayout = maxHeight < 680.dp
            val playerSectionSpacing = when {
                maxHeight < 600.dp -> 8.dp
                maxHeight < 720.dp -> 10.dp
                else -> 14.dp
            }
            val coverSize = minOf(
                maxWidth - 24.dp,
                (maxHeight * 0.38f).coerceIn(176.dp, 360.dp)
            )
            val actionButtonHeight = when (settings.controlsSize) {
                "compact" -> 48.dp
                "large" -> 64.dp
                else -> if (compactLayout) 48.dp else 56.dp
            }
            val actionIconSize = when (settings.controlsSize) {
                "compact" -> 18.dp
                "large" -> 26.dp
                else -> if (compactLayout) 18.dp else 20.dp
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(maxHeight * 0.56f)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colors.primary.copy(alpha = 0.28f),
                                colors.primary.copy(alpha = 0.14f),
                                colors.background
                            )
                        )
                    )
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    top = 0.dp,
                    end = 20.dp,
                    bottom = if (compactLayout) 100.dp else 112.dp
                ),
                verticalArrangement = Arrangement.spacedBy(playerSectionSpacing)
            ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (compactLayout) 48.dp else 56.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onClose) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = stringResource(R.string.main_112)
                        )
                    }
                    Text(
                        text = stringResource(R.string.main_189),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    IconButton(onClick = { currentTrack?.let(onTrackMenu) }, enabled = currentTrack != null) {
                        Icon(
                            Icons.Default.MoreHoriz,
                            contentDescription = stringResource(R.string.main_190)
                        )
                    }
                }
            }

            item {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val density = androidx.compose.ui.platform.LocalDensity.current
                    val coverTargetSize = if (showLyricsSheet) 64.dp else coverSize
                    val coverAnimatedSize by animateDpAsState(
                        targetValue = coverTargetSize,
                        animationSpec = motionScheme.defaultSpatialSpec(),
                        label = "player_cover_size"
                    )
                    val coverAnimatedX by animateDpAsState(
                        targetValue = if (showLyricsSheet) 0.dp else (maxWidth - coverSize) / 2,
                        animationSpec = motionScheme.defaultSpatialSpec(),
                        label = "player_cover_x"
                    )
                    val coverAnimatedCorner by animateDpAsState(
                        targetValue = if (showLyricsSheet) 14.dp else 48.dp,
                        animationSpec = motionScheme.defaultSpatialSpec(),
                        label = "player_cover_corner"
                    )
                    val coverAnimatedHeight by animateDpAsState(
                        targetValue = if (showLyricsSheet) 72.dp else coverSize,
                        animationSpec = motionScheme.defaultSpatialSpec(),
                        label = "player_cover_container_height"
                    )
                    val coverSwipeThreshold = with(density) { 56.dp.toPx() }
                    val coverSwipeModifier = if (!showLyricsSheet && settings.swipeCoverToChangeTrack) {
                        Modifier.pointerInput(controller, coverSwipeThreshold) {
                            var dragDistance = 0f
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    dragDistance += dragAmount
                                },
                                onDragEnd = {
                                    if (dragDistance <= -coverSwipeThreshold) controller.seekToNextMediaItem()
                                    if (dragDistance >= coverSwipeThreshold) controller.seekToPreviousMediaItem()
                                    dragDistance = 0f
                                },
                                onDragCancel = { dragDistance = 0f }
                            )
                        }
                    } else Modifier

                    Box(
                        modifier = Modifier.fillMaxWidth().height(coverAnimatedHeight)
                    ) {
                        TrackCover(
                            imageUrl = metadata.artworkUri?.toString(),
                            size = coverAnimatedSize,
                            shape = RoundedCornerShape(coverAnimatedCorner),
                            modifier = Modifier.offset(x = coverAnimatedX).then(coverSwipeModifier)
                        )
                        AnimatedVisibility(
                            visible = showLyricsSheet,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 78.dp, top = 2.dp),
                            enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                                slideInHorizontally(motionScheme.defaultSpatialSpec()) { -it / 6 },
                            exit = fadeOut(motionScheme.fastEffectsSpec()) +
                                slideOutHorizontally(motionScheme.fastSpatialSpec()) { -it / 6 }
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(end = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = artist,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(
                    visible = !showLyricsSheet,
                    enter = expandVertically(animationSpec = tween(380)) + fadeIn(animationSpec = tween(300)),
                    exit = shrinkVertically(animationSpec = tween(280)) + fadeOut(animationSpec = tween(180))
                ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = if (settings.titleAlignment == "center") 56.dp else 0.dp,
                                    end = 56.dp
                                ),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalAlignment = if (settings.titleAlignment == "center") Alignment.CenterHorizontally else Alignment.Start
                        ) {
                            Text(
                                text = title,
                                modifier = Modifier.fillMaxWidth(),
                                style = when (settings.titleSize) {
                                    "small" -> MaterialTheme.typography.titleLarge
                                    "large" -> MaterialTheme.typography.headlineLarge
                                    else -> MaterialTheme.typography.headlineSmall
                                },
                                textAlign = if (settings.titleAlignment == "center") TextAlign.Center else TextAlign.Start,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = artist,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = if (settings.titleAlignment == "center") TextAlign.Center else TextAlign.Start,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        val favoriteShape = RoundedCornerShape(14.dp)
                        Row(
                            modifier = Modifier.align(Alignment.CenterEnd),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val currentTrackDownloaded = currentTrack?.let {
                                "${it.ownerId}_${it.id}" in downloadedAudioKeys
                            } == true
                            Surface(
                                onClick = { currentTrack?.let(onDownloadTrack) },
                                modifier = Modifier.size(44.dp),
                                shape = favoriteShape,
                                color = if (currentTrackDownloaded) colors.errorContainer.copy(alpha = 0.35f) else Color.Transparent,
                                contentColor = if (currentTrackDownloaded) colors.error else colors.onSurfaceVariant,
                                enabled = currentTrack != null
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (currentTrackDownloaded) Icons.Default.DeleteOutline else Icons.Default.Download,
                                        contentDescription = if (currentTrackDownloaded) stringResource(R.string.main_183) else stringResource(R.string.main_139),
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = { currentTrack?.let(onToggleSavedAudio) },
                                modifier = Modifier.size(48.dp),
                                shape = favoriteShape,
                                color = if (isSavedAudio) colors.surfaceVariant else Color.Transparent,
                                contentColor = if (isSavedAudio) colors.primary else colors.onSurfaceVariant,
                                enabled = !favoriteUpdateInProgress && currentOwnerId != null && currentAudioId != null
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isSavedAudio) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = if (isSavedAudio) stringResource(R.string.main_191) else stringResource(R.string.main_192),
                                        modifier = Modifier.size(25.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }

            if (showLyricsSheet) item {
                LyricsSearchPanel(
                    trackTitle = title,
                    artist = artist,
                    trackKey = lyricsTrackKey,
                    album = metadata.albumTitle?.toString(),
                    durationSeconds = (duration / 1000L).toInt(),
                    contentHeight = coverSize,
                    positionMs = currentPosition,
                    onSeekTo = { controller.seekTo(it) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Only the unplayed part keeps the muted track.
                        Box(
                            modifier = Modifier
                                .width(maxWidth * (1f - animatedProgress.coerceIn(0f, 1f)))
                                .height(6.dp)
                                .align(Alignment.CenterEnd)
                                .clip(CircleShape)
                                .background(colors.surfaceVariant)
                        )

                        if (settings.fullscreenWaveEnabled) {
                            LinearWavyProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier.fillMaxWidth().height(16.dp),
                                color = progressTint,
                                trackColor = colors.surfaceVariant,
                                stroke = waveStroke,
                                trackStroke = waveStroke,
                                gapSize = 0.dp,
                                amplitude = { if (isPlaying) 0.62f else 0f },
                                wavelength = 20.dp,
                                waveSpeed = if (isPlaying) 20.dp else 0.dp
                            )
                            Box(
                                modifier = Modifier.width(maxWidth * animatedProgress.coerceIn(0f, 1f))
                                    .fillMaxHeight().align(Alignment.CenterStart),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Box(
                                    modifier = Modifier.width(6.dp).height(36.dp).offset(x = 4.dp)
                                        .clip(RoundedCornerShape(3.dp)).background(progressTint)
                                )
                            }
                        } else {
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier.fillMaxWidth().height(4.dp).align(Alignment.Center),
                                color = progressTint,
                                trackColor = colors.surfaceVariant
                            )
                        }
                        Slider(
                            value = if (duration > 0L) currentPosition.coerceIn(0L, duration).toFloat() else 0f,
                            onValueChange = {
                                isSeeking = true
                                currentPosition = it.toLong()
                            },
                            onValueChangeFinished = {
                                controller.seekTo(currentPosition.coerceIn(0L, duration))
                                isSeeking = false
                            },
                            valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
                            enabled = duration > 0L,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = Color.Transparent,
                                activeTrackColor = Color.Transparent,
                                inactiveTrackColor = Color.Transparent,
                                activeTickColor = Color.Transparent,
                                inactiveTickColor = Color.Transparent
                            )
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            formatPlayerTime(currentPosition),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant
                        )
                        Text(
                            formatPlayerTime(duration),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Fixed edge controls; only the center group changes width.
                        AnimatedVisibility(visible = settings.shuffleRepeatVisible) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    onClick = {
                                        controller.shuffleModeEnabled = !controller.shuffleModeEnabled
                                        shuffleEnabled = controller.shuffleModeEnabled
                                    },
                                    modifier = Modifier.size(48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (shuffleEnabled) colors.secondaryContainer else Color.Transparent,
                                    contentColor = if (shuffleEnabled) colors.onSecondaryContainer else colors.onSurfaceVariant
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Shuffle, contentDescription = if (shuffleEnabled) stringResource(R.string.main_193) else stringResource(R.string.main_194), modifier = Modifier.size(24.dp))
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                            }
                        }
                        Box(
                            modifier = Modifier.weight(1f).height(104.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(104.dp)
                            ) {
                                Surface(
                                    onClick = { controller.seekToPreviousMediaItem() },
                                    interactionSource = previousInteraction,
                                    modifier = Modifier.align(Alignment.CenterStart)
                                        .size(width = 64.dp, height = 56.dp)
                                        .graphicsLayer {
                                            scaleX = previousScale
                                            scaleY = previousScale
                                        },
                                    shape = RoundedCornerShape(previousCorner),
                                    color = colors.secondaryContainer,
                                    contentColor = colors.primary
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.SkipPrevious, contentDescription = stringResource(R.string.main_108), modifier = Modifier.size(34.dp))
                                    }
                                }
                                Surface(
                                    onClick = { controller.seekToNextMediaItem() },
                                    interactionSource = nextInteraction,
                                    modifier = Modifier.align(Alignment.CenterEnd)
                                        .size(width = 64.dp, height = 56.dp)
                                        .graphicsLayer {
                                            scaleX = nextScale
                                            scaleY = nextScale
                                        },
                                    shape = RoundedCornerShape(nextCorner),
                                    color = colors.secondaryContainer,
                                    contentColor = colors.primary
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.SkipNext, contentDescription = stringResource(R.string.main_111), modifier = Modifier.size(34.dp))
                                    }
                                }
                                Surface(
                                    onClick = { if (controller.isPlaying) controller.pause() else controller.play() },
                                    interactionSource = playInteraction,
                                    modifier = Modifier.align(Alignment.Center)
                                        .size(width = 96.dp, height = 88.dp)
                                        .graphicsLayer {
                                            scaleX = playScale
                                            scaleY = playScale
                                        },
                                    shape = RoundedCornerShape(playCorner),
                                    color = playContainerColor,
                                    contentColor = playContentColor
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        AnimatedContent(
                                            targetState = isPlaying,
                                            transitionSpec = {
                                                (scaleIn(motionScheme.fastSpatialSpec()) + fadeIn(motionScheme.fastEffectsSpec()))
                                                    .togetherWith(
                                                        scaleOut(motionScheme.fastSpatialSpec()) + fadeOut(motionScheme.fastEffectsSpec())
                                                    )
                                            },
                                            label = "play_pause_icon"
                                        ) { playing ->
                                            Icon(
                                                imageVector = if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                contentDescription = if (playing) stringResource(R.string.main_109) else stringResource(R.string.main_110),
                                                modifier = Modifier.size(48.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        AnimatedVisibility(visible = settings.shuffleRepeatVisible) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    onClick = {
                                        val nextMode = when (controller.repeatMode) {
                                    Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                                    Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                                    else -> Player.REPEAT_MODE_OFF
                                }
                                controller.repeatMode = nextMode
                                repeatMode = nextMode
                            },
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = if (repeatMode != Player.REPEAT_MODE_OFF) colors.secondaryContainer else Color.Transparent,
                            contentColor = if (repeatMode != Player.REPEAT_MODE_OFF) colors.onSecondaryContainer else colors.onSurfaceVariant
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Repeat, contentDescription = when (repeatMode) {
                                        Player.REPEAT_MODE_ALL -> stringResource(R.string.main_195)
                                        Player.REPEAT_MODE_ONE -> stringResource(R.string.main_196)
                                        else -> stringResource(R.string.main_197)
                                    }, modifier = Modifier.fillMaxSize())
                                    if (repeatMode == Player.REPEAT_MODE_ONE) {
                                        Box(
                                            modifier = Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-4).dp)
                                                .size(15.dp).background(colors.primary, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("1", style = MaterialTheme.typography.labelSmall, color = colors.onPrimary, fontWeight = FontWeight.Bold)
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
            // Floating controls remain anchored to the bottom edge.
            val effectsCorner by animateDpAsState(
                targetValue = if (showEffectsSheet) 50.dp else 26.dp,
                animationSpec = motionScheme.fastSpatialSpec(),
                label = "effects_button_corner"
            )
            val lyricsCorner by animateDpAsState(
                targetValue = if (showLyricsSheet) 50.dp else 8.dp,
                animationSpec = motionScheme.fastSpatialSpec(),
                label = "lyrics_button_corner"
            )
            val queueButtonCorner by animateDpAsState(
                targetValue = if (showQueueSheet) 50.dp else 26.dp,
                animationSpec = motionScheme.fastSpatialSpec(),
                label = "queue_button_corner"
            )
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = if (compactLayout) 8.dp else 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        showEffectsSheet = true
                        showLyricsSheet = false
                        showQueueSheet = false
                    },
                    modifier = Modifier.weight(1f).height(actionButtonHeight),
                    shape = RoundedCornerShape(
                        topStart = effectsCorner,
                        bottomStart = effectsCorner,
                        topEnd = 6.dp,
                        bottomEnd = 6.dp
                    ),
                    color = if (showEffectsSheet) colors.primary else colors.surfaceContainerHigh,
                    contentColor = if (showEffectsSheet) colors.onPrimary else colors.onSurface,
                    shadowElevation = 6.dp
                ) {
                    Row(Modifier.fillMaxSize().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(actionIconSize))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.main_198), style = if (compactLayout) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
                Surface(
                    onClick = {
                        showLyricsSheet = !showLyricsSheet
                        showEffectsSheet = false
                        showQueueSheet = false
                    },
                    modifier = Modifier.weight(1f).height(actionButtonHeight),
                    shape = RoundedCornerShape(lyricsCorner),
                    color = if (showLyricsSheet) colors.primary else colors.surfaceContainerHigh,
                    contentColor = if (showLyricsSheet) colors.onPrimary else colors.onSurface,
                    shadowElevation = 6.dp
                ) {
                    Row(Modifier.fillMaxSize().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Subtitles, contentDescription = null, modifier = Modifier.size(actionIconSize))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.main_199), style = if (compactLayout) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
                Surface(
                    onClick = {
                        showQueueSheet = true
                        showEffectsSheet = false
                        showLyricsSheet = false
                    },
                    modifier = Modifier.weight(1f).height(actionButtonHeight),
                    shape = RoundedCornerShape(
                        topStart = 6.dp,
                        bottomStart = 6.dp,
                        topEnd = queueButtonCorner,
                        bottomEnd = queueButtonCorner
                    ),
                    color = if (showQueueSheet) colors.primary else colors.surfaceContainerHigh,
                    contentColor = if (showQueueSheet) colors.onPrimary else colors.onSurface,
                    shadowElevation = 6.dp
                ) {
                    Row(Modifier.fillMaxSize().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.QueueMusic, contentDescription = null, modifier = Modifier.size(actionIconSize))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.main_200), style = if (compactLayout) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
            }
            if (showEffectsSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showEffectsSheet = false },
                    containerColor = colors.surfaceContainerLow,
                    contentColor = colors.onSurface
                ) {
                    EffectsBottomSheetContent(controller = controller)
                }
            }
            if (showQueueSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showQueueSheet = false },
                    containerColor = colors.surfaceContainerLow,
                    contentColor = colors.onSurface
                ) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.main_200), style = MaterialTheme.typography.titleLarge, color = colors.primary)
                                Text(formatTrackCount(upcomingIndices.size, context), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                            }
                            val shuffleCorner by animateDpAsState(
                                targetValue = if (shuffleEnabled) 12.dp else 16.dp,
                                animationSpec = motionScheme.defaultSpatialSpec(),
                                label = "queue_shuffle_corner"
                            )
                            Surface(
                                onClick = {
                                    controller.shuffleModeEnabled = !controller.shuffleModeEnabled
                                    shuffleEnabled = controller.shuffleModeEnabled
                                },
                                shape = RoundedCornerShape(shuffleCorner),
                                color = if (shuffleEnabled) colors.surfaceVariant else Color.Transparent,
                                contentColor = colors.onSurfaceVariant,
                                border = BorderStroke(1.dp, colors.outlineVariant)
                            ) {
                                Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Text(stringResource(R.string.main_155), style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        val queueIndices = playedIndices + listOf(currentIndex).filter { it in 0 until queueCount } + upcomingIndices
                        if (queueIndices.isEmpty()) {
                            Text(stringResource(R.string.main_201), modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                                style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
                        } else {
                            LazyColumn(
                                state = queueListState,
                                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 20.dp)
                            ) {
                                items(
                                    queueIndices,
                                    key = { queueIndex -> controller.getMediaItemAt(queueIndex).mediaId }
                                ) { index ->
                                    val queueItem = controller.getMediaItemAt(index)
                                    val isAlreadyPlayed = index in playedIndices
                                    val isCurrentlyPlaying = index == currentIndex
                                    val queueMetadata = queueItem.mediaMetadata
                                    val queueTitle = queueMetadata.title?.toString()?.takeIf { it.isNotBlank() } ?: stringResource(R.string.main_106)
                                    val queueArtist = queueMetadata.artist?.toString()?.takeIf { it.isNotBlank() } ?: stringResource(R.string.main_107)
                                    Surface(
                                        onClick = {
                                            controller.seekTo(index, 0L)
                                            controller.play()
                                            showQueueSheet = false
                                        },
                                        modifier = Modifier
                                            .animateItem()
                                            .fillMaxWidth()
                                            .graphicsLayer {
                                                translationY = if (draggedQueueMediaId == queueItem.mediaId) draggedQueueOffset else 0f
                                                alpha = when {
                                                    draggedQueueMediaId == queueItem.mediaId -> 0.88f
                                                    isAlreadyPlayed -> 0.48f
                                                    else -> 1f
                                                }
                                            }
                                            .pointerInput(queueItem.mediaId, shuffleEnabled) {
                                                if (!shuffleEnabled && !isAlreadyPlayed && !isCurrentlyPlaying) {
                                                    detectDragGesturesAfterLongPress(
                                                        onDragStart = {
                                                            draggedQueueMediaId = queueItem.mediaId
                                                            draggedQueueOffset = 0f
                                                        },
                                                        onDragEnd = {
                                                            draggedQueueMediaId = null
                                                            draggedQueueOffset = 0f
                                                        },
                                                        onDragCancel = {
                                                            draggedQueueMediaId = null
                                                            draggedQueueOffset = 0f
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            if (draggedQueueMediaId != queueItem.mediaId) {
                                                                return@detectDragGesturesAfterLongPress
                                                            }
                                                            draggedQueueOffset += dragAmount.y
                                                            val visibleItems = queueListState.layoutInfo.visibleItemsInfo
                                                            val draggedInfo = visibleItems.firstOrNull {
                                                                it.key == draggedQueueMediaId
                                                            } ?: return@detectDragGesturesAfterLongPress
                                                            val draggedCenter = draggedInfo.offset +
                                                                draggedInfo.size / 2f + draggedQueueOffset
                                                            val targetInfo = visibleItems.firstOrNull { info ->
                                                                info.key != draggedQueueMediaId &&
                                                                    draggedCenter >= info.offset &&
                                                                    draggedCenter <= info.offset + info.size
                                                            } ?: return@detectDragGesturesAfterLongPress
                                                            val targetMediaId = targetInfo.key as? String
                                                                ?: return@detectDragGesturesAfterLongPress
                                                            val fromIndex = (0 until controller.mediaItemCount)
                                                                .firstOrNull {
                                                                    controller.getMediaItemAt(it).mediaId == draggedQueueMediaId
                                                                } ?: return@detectDragGesturesAfterLongPress
                                                            val toIndex = (0 until controller.mediaItemCount)
                                                                .firstOrNull {
                                                                    controller.getMediaItemAt(it).mediaId == targetMediaId
                                                                } ?: return@detectDragGesturesAfterLongPress
                                                            if (fromIndex > currentIndex && toIndex > currentIndex && fromIndex != toIndex) {
                                                                controller.moveMediaItem(fromIndex, toIndex)
                                                                queueRevision++
                                                                draggedQueueOffset = 0f
                                                            }
                                                        }
                                                    )
                                                }
                                            },
                                        shape = MaterialTheme.shapes.large,
                                        color = if (isCurrentlyPlaying) {
                                            colors.primaryContainer.copy(alpha = 0.34f)
                                        } else {
                                            colors.surfaceContainer
                                        }
                                    ) {
                                        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                            TrackCover(
                                                imageUrl = queueMetadata.artworkUri?.toString(),
                                                size = 52.dp,
                                                shape = RoundedCornerShape(14.dp),
                                                isCurrentTrack = isCurrentlyPlaying,
                                                showPlayingBars = isCurrentlyPlaying && isPlaying
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(queueTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(queueArtist, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            if (!shuffleEnabled) {
                                                Icon(
                                                    Icons.Default.DragHandle,
                                                    contentDescription = stringResource(R.string.main_202),
                                                    tint = colors.onSurfaceVariant,
                                                    modifier = Modifier.size(22.dp)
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
}

private fun formatPlayerTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds.coerceAtLeast(0L) / 1000L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%d:%02d".format(minutes, seconds)
}


private fun formatTrackCount(count: Int, context: android.content.Context): String {
    val mod100 = count % 100
    val mod10 = count % 10
    val word = when {
        mod100 in 11..14 -> context.getString(R.string.main_203)
        mod10 == 1 -> context.getString(R.string.main_204)
        mod10 in 2..4 -> context.getString(R.string.main_205)
        else -> context.getString(R.string.main_203)
    }
    return count.toString() + " " + word
}
