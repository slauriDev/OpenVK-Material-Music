package org.slauridev.openvkmaterialmusic.ui.screens

import org.slauridev.openvkmaterialmusic.R

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.session.MediaController
import kotlinx.coroutines.launch
import org.slauridev.openvkmaterialmusic.data.PlayerSettings
import org.slauridev.openvkmaterialmusic.data.PlayerSettingsManager

@Composable
fun PlayerSettingsScreen(
    controller: MediaController?,
    onBack: () -> Unit,
    onDone: () -> Unit,
    onSettingsChanged: (PlayerSettings) -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var settings by remember { mutableStateOf(PlayerSettings()) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        settings = PlayerSettingsManager.load(context)
        loaded = true
    }
    LaunchedEffect(settings, loaded) {
        if (loaded) {
            PlayerSettingsManager.save(context, settings)
            onSettingsChanged(settings)
        }
    }

    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxSize().background(colors.background)
    ) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().height(60.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
            }
            Text(
                stringResource(R.string.player_view),
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.primary
            )
            TextButton(onClick = {
                settings = PlayerSettings()
                scope.launch { PlayerSettingsManager.reset(context) }
            }) {
                Icon(Icons.Default.Refresh, null, tint = colors.primary)
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.action_reset), color = colors.primary)
            }
            Button(onClick = onDone, shape = RoundedCornerShape(24.dp)) {
                Text(stringResource(R.string.action_done))
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            SettingsSection(stringResource(R.string.player_title)) {
                Text(stringResource(R.string.player_alignment), color = colors.onSurface)
                ChoiceRow(
                    listOf(stringResource(R.string.alignment_left), stringResource(R.string.alignment_center)),
                    if (settings.titleAlignment == "start") stringResource(R.string.alignment_left) else stringResource(R.string.alignment_center)
                ) {
                    settings = settings.copy(titleAlignment = if (it == stringResource(R.string.alignment_left)) "start" else "center")
                }

                Text(stringResource(R.string.player_size), color = colors.onSurface)
                ChoiceRow(
                    listOf(stringResource(R.string.size_small), stringResource(R.string.size_medium), stringResource(R.string.size_large)),
                    mapOf("small" to stringResource(R.string.size_small), "medium" to stringResource(R.string.size_medium), "large" to stringResource(R.string.size_large))[settings.titleSize] ?: stringResource(R.string.size_medium)
                ) {
                    settings = settings.copy(
                        titleSize = mapOf(stringResource(R.string.size_small) to "small", stringResource(R.string.size_medium) to "medium", stringResource(R.string.size_large) to "large")[it] ?: "medium"
                    )
                }
            }

            SettingsSection(stringResource(R.string.player_progress)) {
                SettingSwitch(stringResource(R.string.player_wave_progress), settings.fullscreenWaveEnabled) {
                    settings = settings.copy(fullscreenWaveEnabled = it)
                }
            }

            SettingsSection(stringResource(R.string.player_controls)) {
                ChoiceRow(
                    listOf(stringResource(R.string.controls_compact), stringResource(R.string.controls_normal), stringResource(R.string.controls_large)),
                    mapOf("compact" to stringResource(R.string.controls_compact), "normal" to stringResource(R.string.controls_normal), "large" to stringResource(R.string.controls_large))[settings.controlsSize] ?: stringResource(R.string.controls_normal)
                ) {
                    settings = settings.copy(
                        controlsSize = mapOf(stringResource(R.string.controls_compact) to "compact", stringResource(R.string.controls_normal) to "normal", stringResource(R.string.controls_large) to "large")[it] ?: "normal"
                    )
                }
                SettingSwitch(stringResource(R.string.player_shuffle_repeat), settings.shuffleRepeatVisible) {
                    settings = settings.copy(shuffleRepeatVisible = it)
                }
            }

            SettingsSection(stringResource(R.string.player_cover)) {
                SettingSwitch(stringResource(R.string.player_swipe_cover), settings.swipeCoverToChangeTrack) {
                    settings = settings.copy(swipeCoverToChangeTrack = it)
                }
            }

            SettingsSection(stringResource(R.string.player_mini)) {
                Text(stringResource(R.string.player_progress_display), color = colors.primary)
                ChoiceRow(
                    listOf(stringResource(R.string.progress_wave), stringResource(R.string.progress_bar), stringResource(R.string.progress_outline)),
                    mapOf("wave" to stringResource(R.string.progress_wave), "line" to stringResource(R.string.progress_bar), "outline" to stringResource(R.string.progress_outline))[settings.miniProgress] ?: stringResource(R.string.progress_wave)
                ) {
                    settings = settings.copy(
                        miniProgress = mapOf(
                            stringResource(R.string.progress_wave) to "wave",
                            stringResource(R.string.progress_bar) to "line",
                            stringResource(R.string.progress_outline) to "outline"
                        )[it] ?: "wave"
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(colors.surfaceContainerLow)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.primary
        )
        content()
    }
}

@Composable
private fun SettingSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ChoiceRow(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    MorphingSegmentedRow(
        options = options,
        selected = selected,
        onSelect = onSelect,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun MorphingSegmentedRow(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(
        modifier
            .clip(RoundedCornerShape(24.dp))
            .background(colors.surfaceContainerHighest)
            .padding(3.dp)
    ) {
        val itemWidth = maxWidth / options.size.coerceAtLeast(1)
        val selectedIndex = options.indexOf(selected).coerceAtLeast(0)
        val indicatorOffset by animateDpAsState(
            targetValue = itemWidth * selectedIndex,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
            label = "segmented_indicator_offset"
        )
        val indicatorCorner by animateDpAsState(
            targetValue = if (selectedIndex == 0 || selectedIndex == options.lastIndex) 22.dp else 17.dp,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
            label = "segmented_indicator_corner"
        )

        Surface(
            modifier = Modifier.offset(x = indicatorOffset).width(itemWidth).height(42.dp),
            shape = RoundedCornerShape(indicatorCorner),
            color = colors.secondaryContainer,
            contentColor = colors.primary
        ) {}

        Row(Modifier.fillMaxWidth().height(42.dp)) {
            options.forEach { option ->
                Box(
                    Modifier.width(itemWidth).fillMaxHeight().clickable { onSelect(option) },
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = option == selected,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "segmented_label"
                    ) {
                        Text(
                            option,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurface,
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
