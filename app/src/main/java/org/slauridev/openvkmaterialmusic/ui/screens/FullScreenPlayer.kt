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
