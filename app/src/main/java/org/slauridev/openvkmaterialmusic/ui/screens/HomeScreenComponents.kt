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
