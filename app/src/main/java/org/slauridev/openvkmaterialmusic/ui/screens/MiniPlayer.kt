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
internal fun MiniPlayer(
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
