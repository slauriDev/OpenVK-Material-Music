package org.slauridev.openvkmaterialmusic.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import coil3.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.slauridev.openvkmaterialmusic.data.PlayerSettings
import org.slauridev.openvkmaterialmusic.data.PlayerSettingsManager

private enum class PlayerSettingsTab(val title: String) {
    COVER("Обложка"), ELEMENTS("Элементы"), MINI("Мини-плеер")
}

@OptIn(ExperimentalMaterial3Api::class)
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
    var selectedTab by remember { mutableStateOf(PlayerSettingsTab.COVER) }
    var loaded by remember { mutableStateOf(false) }
    var expandedSection by remember { mutableStateOf("Название") }
    var currentPosition by remember { mutableLongStateOf(controller?.currentPosition ?: 0L) }
    var duration by remember { mutableLongStateOf(controller?.duration?.coerceAtLeast(0L) ?: 0L) }
    var isPlaying by remember { mutableStateOf(controller?.isPlaying == true) }
    var trackTitle by remember { mutableStateOf("Название трека") }
    var trackArtist by remember { mutableStateOf("Исполнитель") }
    var artwork by remember { mutableStateOf<String?>(null) }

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
    DisposableEffect(controller) {
        if (controller == null) return@DisposableEffect onDispose { }
        fun updatePreview() {
            val metadata = controller.currentMediaItem?.mediaMetadata
            trackTitle = metadata?.title?.toString()?.takeIf { it.isNotBlank() } ?: "Название трека"
            trackArtist = metadata?.artist?.toString()?.takeIf { it.isNotBlank() } ?: "Исполнитель"
            artwork = metadata?.artworkUri?.toString()
            isPlaying = controller.isPlaying
            duration = controller.duration.coerceAtLeast(0L)
            currentPosition = controller.currentPosition.coerceAtLeast(0L)
        }
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) = updatePreview()
        }
        updatePreview()
        controller.addListener(listener)
        onDispose { controller.removeListener(listener) }
    }
    LaunchedEffect(controller, isPlaying) {
        while (controller != null) {
            currentPosition = controller.currentPosition.coerceAtLeast(0L)
            duration = controller.duration.coerceAtLeast(0L)
            isPlaying = controller.isPlaying
            delay(if (isPlaying) 350L else 900L)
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
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Назад") }
            Text("Вид плеера", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            TextButton(onClick = {
                settings = PlayerSettings()
                scope.launch { PlayerSettingsManager.reset(context) }
            }) { Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(4.dp)); Text("Сбросить") }
            Button(onClick = onDone, shape = RoundedCornerShape(24.dp)) {
                Text("Готово")
            }
        }

        PlayerPreview(
            title = trackTitle,
            artist = trackArtist,
            artwork = artwork,
            progress = if (duration > 0L) currentPosition.toFloat() / duration else 0f,
            isPlaying = isPlaying,
            settings = settings
        )

        MorphingSegmentedRow(
            options = PlayerSettingsTab.entries.map { it.title },
            selected = selectedTab.title,
            onSelect = { value -> selectedTab = PlayerSettingsTab.entries.first { it.title == value } },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)
        )

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "player_settings_tab"
        ) { tab ->
            Column(
                Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                when (tab) {
                    PlayerSettingsTab.COVER -> {
                        SettingsSection("Обложка") {
                            Text("Карточка", color = colors.onSurfaceVariant)
                            Text("Размер 100%  ·  Скругление 48 dp", style = MaterialTheme.typography.titleMedium)
                            SettingSwitch("Листать треки обложкой", settings.swipeCoverToChangeTrack) {
                                settings = settings.copy(swipeCoverToChangeTrack = it)
                            }
                        }
                        SettingsSection("Цвета") {
                            ChoiceRow(listOf("Из обложки", "Из темы"), if (settings.progressColor == "cover") "Из обложки" else "Из темы") {
                                settings = settings.copy(progressColor = if (it == "Из обложки") "cover" else "theme")
                            }
                            Text("Фон всегда использует градиент", color = colors.onSurfaceVariant)
                        }
                    }
                    PlayerSettingsTab.ELEMENTS -> {
                        SettingsSection("Название", expanded = expandedSection == "Название", onExpand = {
                            expandedSection = if (expandedSection == "Название") "" else "Название"
                        }) {
                            if (expandedSection == "Название") {
                                Text("Выравнивание")
                                ChoiceRow(listOf("Слева", "По центру"), if (settings.titleAlignment == "start") "Слева" else "По центру") {
                                    settings = settings.copy(titleAlignment = if (it == "Слева") "start" else "center")
                                }
                                Text("Размер")
                                ChoiceRow(listOf("Мелкое", "Среднее", "Крупное"), mapOf("small" to "Мелкое", "medium" to "Среднее", "large" to "Крупное")[settings.titleSize] ?: "Среднее") {
                                    settings = settings.copy(titleSize = mapOf("Мелкое" to "small", "Среднее" to "medium", "Крупное" to "large")[it] ?: "medium")
                                }
                            }
                        }
                        SettingsSection("Прогресс", expanded = expandedSection == "Прогресс", onExpand = {
                            expandedSection = if (expandedSection == "Прогресс") "" else "Прогресс"
                        }) {
                            if (expandedSection == "Прогресс") {
                                ChoiceRow(listOf("Кольцо", "Полоса", "Контур", "Нет"), mapOf("ring" to "Кольцо", "line" to "Полоса", "outline" to "Контур", "none" to "Нет")[settings.fullscreenProgress] ?: "Кольцо") {
                                    settings = settings.copy(fullscreenProgress = mapOf("Кольцо" to "ring", "Полоса" to "line", "Контур" to "outline", "Нет" to "none")[it] ?: "ring")
                                }
                                ChoiceRow(listOf("Из обложки", "Из темы"), if (settings.progressColor == "cover") "Из обложки" else "Из темы") {
                                    settings = settings.copy(progressColor = if (it == "Из обложки") "cover" else "theme")
                                }
                            }
                        }
                        SettingsSection("Кнопки управления", expanded = expandedSection == "Кнопки управления", onExpand = {
                            expandedSection = if (expandedSection == "Кнопки управления") "" else "Кнопки управления"
                        }) {
                            if (expandedSection == "Кнопки управления") {
                                ChoiceRow(listOf("Компактные", "Обычные", "Крупные"), mapOf("compact" to "Компактные", "normal" to "Обычные", "large" to "Крупные")[settings.controlsSize] ?: "Обычные") {
                                    settings = settings.copy(controlsSize = mapOf("Компактные" to "compact", "Обычные" to "normal", "Крупные" to "large")[it] ?: "normal")
                                }
                                SettingSwitch("Перемешивание и повтор", settings.shuffleRepeatVisible) {
                                    settings = settings.copy(shuffleRepeatVisible = it)
                                }
                            }
                        }
                    }
                    PlayerSettingsTab.MINI -> {
                        SettingsSection("Обложка") {
                            ChoiceRow(listOf("Скруглённая", "Круглая", "Скрыта"), mapOf("rounded" to "Скруглённая", "circle" to "Круглая", "hidden" to "Скрыта")[settings.miniCoverStyle] ?: "Скруглённая") {
                                settings = settings.copy(miniCoverStyle = mapOf("Скруглённая" to "rounded", "Круглая" to "circle", "Скрыта" to "hidden")[it] ?: "rounded")
                            }
                        }
                        SettingsSection("Форма") {
                            ChoiceRow(listOf("Скруглённая", "Пилюля", "Строгая"), mapOf("rounded" to "Скруглённая", "pill" to "Пилюля", "square" to "Строгая")[settings.miniShape] ?: "Скруглённая") {
                                settings = settings.copy(miniShape = mapOf("Скруглённая" to "rounded", "Пилюля" to "Пилюля", "Строгая" to "Строгая")[it] ?: "rounded")
                            }
                        }
                        SettingsSection("Прогресс") {
                            ChoiceRow(listOf("Волна", "Полоса", "Контур"), mapOf("wave" to "Волна", "line" to "Полоса", "outline" to "Контур")[settings.miniProgress] ?: "Волна") {
                                settings = settings.copy(miniProgress = mapOf("Волна" to "wave", "Полоса" to "line", "Контур" to "outline")[it] ?: "wave")
                            }
                        }
                        SettingsSection("Действия") {
                            SettingSwitch("Показывать действия", settings.miniActionsVisible) {
                                settings = settings.copy(miniActionsVisible = it)
                            }
                            ChoiceRow(listOf("Кнопки", "Островок"), if (settings.miniActionsStyle == "island") "Островок" else "Кнопки") {
                                settings = settings.copy(miniActionsStyle = if (it == "Островок") "island" else "buttons")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerPreview(
    title: String,
    artist: String,
    artwork: String?,
    progress: Float,
    isPlaying: Boolean,
    settings: PlayerSettings
) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 22.dp).heightIn(min = 260.dp, max = 330.dp)) {
        val coverSize = minOf(maxWidth * 0.52f, 170.dp)
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp))
                .background(Brush.verticalGradient(listOf(colors.primary.copy(alpha = 0.22f), colors.surfaceContainer, colors.surface)))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ExpandMore, null)
                Spacer(Modifier.weight(1f))
                Text("Сейчас играет", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.size(24.dp))
            }
            Box(
                Modifier.size(coverSize).clip(RoundedCornerShape(48.dp)).background(colors.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (artwork != null) AsyncImage(model = artwork, contentDescription = null, modifier = Modifier.fillMaxSize())
                else Icon(Icons.Default.MusicNote, null, modifier = Modifier.size(52.dp), tint = colors.primary)
            }
            Text(
                title,
                style = when (settings.titleSize) {
                    "small" -> MaterialTheme.typography.titleSmall
                    "large" -> MaterialTheme.typography.headlineSmall
                    else -> MaterialTheme.typography.titleMedium
                },
                textAlign = if (settings.titleAlignment == "center") TextAlign.Center else TextAlign.Start,
                modifier = Modifier.fillMaxWidth(),
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                artist,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = if (settings.titleAlignment == "center") TextAlign.Center else TextAlign.Start,
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1
            )
            when (settings.fullscreenProgress) {
                "ring" -> Box(Modifier.fillMaxWidth().height(36.dp)) {
                    CircularProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.size(32.dp).align(Alignment.CenterStart), color = if (settings.progressColor == "theme") colors.secondary else colors.primary)
                }
                "none" -> Spacer(Modifier.height(8.dp))
                "outline" -> LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape), color = colors.outline)
                else -> LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape), color = if (settings.progressColor == "theme") colors.secondary else colors.primary)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                Text("‹", fontSize = 26.sp)
                Surface(shape = RoundedCornerShape(24.dp), color = colors.primary, modifier = Modifier.size(52.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(if (isPlaying) "Ⅱ" else "▶", color = colors.onPrimary, fontSize = 22.sp)
                    }
                }
                Text("›", fontSize = 26.sp)
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    expanded: Boolean? = null,
    onExpand: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(colors.surfaceContainerLow)
            .animateContentSize(spring()).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().then(if (onExpand != null) Modifier.clickable { onExpand() } else Modifier),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            if (expanded != null) Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null)
        }
        content()
    }
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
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
        modifier.clip(RoundedCornerShape(24.dp))
            .background(colors.surfaceContainerHighest).padding(3.dp)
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
            contentColor = colors.onSecondaryContainer
        ) {}
        Row(Modifier.fillMaxWidth().height(42.dp)) {
            options.forEach { option ->
                Box(
                    Modifier.width(itemWidth).fillMaxHeight().clickable { onSelect(option) },
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.animation.AnimatedContent(
                        targetState = option == selected,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "segmented_label"
                    ) { isSelected ->
                        Text(
                            option,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) colors.onSecondaryContainer else colors.onSurfaceVariant,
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
