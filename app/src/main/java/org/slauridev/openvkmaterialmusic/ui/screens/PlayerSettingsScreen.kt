package org.slauridev.openvkmaterialmusic.ui.screens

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
                "Вид плеера",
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
                Text("Сбросить", color = colors.primary)
            }
            Button(onClick = onDone, shape = RoundedCornerShape(24.dp)) {
                Text("Готово")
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
            SettingsSection("Название") {
                Text("Выравнивание", color = colors.onSurface)
                ChoiceRow(
                    listOf("Слева", "По центру"),
                    if (settings.titleAlignment == "start") "Слева" else "По центру"
                ) {
                    settings = settings.copy(titleAlignment = if (it == "Слева") "start" else "center")
                }

                Text("Размер", color = colors.onSurface)
                ChoiceRow(
                    listOf("Мелкое", "Среднее", "Крупное"),
                    mapOf("small" to "Мелкое", "medium" to "Среднее", "large" to "Крупное")[settings.titleSize] ?: "Среднее"
                ) {
                    settings = settings.copy(
                        titleSize = mapOf("Мелкое" to "small", "Среднее" to "medium", "Крупное" to "large")[it] ?: "medium"
                    )
                }
            }

            SettingsSection("Прогресс") {
                SettingSwitch("Волновой прогресс", settings.fullscreenWaveEnabled) {
                    settings = settings.copy(fullscreenWaveEnabled = it)
                }
            }

            SettingsSection("Кнопки управления") {
                ChoiceRow(
                    listOf("Компактные", "Обычные", "Крупные"),
                    mapOf("compact" to "Компактные", "normal" to "Обычные", "large" to "Крупные")[settings.controlsSize] ?: "Обычные"
                ) {
                    settings = settings.copy(
                        controlsSize = mapOf("Компактные" to "compact", "Обычные" to "normal", "Крупные" to "large")[it] ?: "normal"
                    )
                }
                SettingSwitch("Перемешивание и повтор", settings.shuffleRepeatVisible) {
                    settings = settings.copy(shuffleRepeatVisible = it)
                }
            }

            SettingsSection("Обложка") {
                SettingSwitch("Листать треки обложкой", settings.swipeCoverToChangeTrack) {
                    settings = settings.copy(swipeCoverToChangeTrack = it)
                }
            }

            SettingsSection("Мини-плеер") {
                Text("Отображение прогресса", color = colors.primary)
                ChoiceRow(
                    listOf("Волна", "Полоса", "Контур"),
                    mapOf("wave" to "Волна", "line" to "Полоса", "outline" to "Контур")[settings.miniProgress] ?: "Волна"
                ) {
                    settings = settings.copy(
                        miniProgress = mapOf(
                            "Волна" to "wave",
                            "Полоса" to "line",
                            "Контур" to "outline"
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
