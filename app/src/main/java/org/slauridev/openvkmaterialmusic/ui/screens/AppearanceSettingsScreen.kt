package org.slauridev.openvkmaterialmusic.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import org.slauridev.openvkmaterialmusic.R
import org.slauridev.openvkmaterialmusic.data.AppearanceSettings
import org.slauridev.openvkmaterialmusic.data.AppearanceSettingsManager
import kotlin.math.atan2
import kotlin.math.min
import kotlin.math.roundToInt

private data class AccentPreset(
    val hex: String,
    val iconRes: Int,
    val name: String
)

private val accentPresets = listOf(
    AccentPreset("#1DB954", R.drawable.spotify, "Spotify"),
    AccentPreset("#FFEE00", R.drawable.yandex_music, "Яндекс Музыка"),
    AccentPreset("#FF0033", R.drawable.youtube_music, "YouTube Music"),
    AccentPreset("#FA2D48", R.drawable.apple_music, "Apple Music"),
    AccentPreset("#FF5500", R.drawable.soundcloud, "SoundCloud"),
    AccentPreset("#A238FF", R.drawable.deezer, "Deezer"),
    AccentPreset("#0077FF", R.drawable.vk_music, "VK Музыка")
)

@Composable
fun AppearanceSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by AppearanceSettingsManager.observe(context)
        .collectAsState(initial = AppearanceSettings())
    var showColorPicker by remember { mutableStateOf(false) }
    var snowfallCountSlider by remember(settings.snowfallCount) {
        mutableFloatStateOf(((settings.snowfallCount - 26) / 134f * 10f).coerceIn(0f, 10f))
    }
    var snowfallSizeSlider by remember(settings.snowfallSize) {
        mutableFloatStateOf(settings.snowfallSize.coerceIn(2.35f, 8f))
    }
    var snowfallIntensitySlider by remember(settings.snowfallIntensity) {
        mutableFloatStateOf(settings.snowfallIntensity.coerceIn(1f, 3f))
    }
    val colors = MaterialTheme.colorScheme
    val lightThemeLabel = stringResource(R.string.theme_light)
    val darkThemeLabel = stringResource(R.string.theme_dark)
    val darkMode = when (settings.themeMode) {
        "dark" -> true
        "light" -> false
        else -> androidx.compose.foundation.isSystemInDarkTheme()
    }

    fun update(value: AppearanceSettings) {
        scope.launch { AppearanceSettingsManager.update(context, value) }
    }

    Column(Modifier.fillMaxSize().background(colors.background)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().height(60.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.action_back))
            }
            Text(
                stringResource(R.string.appearance_title),
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.primary
            )
        }

        Column(
            Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            AppearanceGroup(stringResource(R.string.appearance_theme)) {
                Text(stringResource(R.string.appearance_style), color = colors.onSurface, style = MaterialTheme.typography.bodyLarge)
                AppearanceSegmentedRow(
                    options = listOf(stringResource(R.string.theme_system), stringResource(R.string.theme_light), stringResource(R.string.theme_dark)),
                    selected = when (settings.themeMode) {
                        "light" -> stringResource(R.string.theme_light)
                        "dark" -> stringResource(R.string.theme_dark)
                        else -> stringResource(R.string.theme_system)
                    },
                    onSelect = {
                        update(settings.copy(themeMode = when (it) {
                            lightThemeLabel -> "light"
                            darkThemeLabel -> "dark"
                            else -> "system"
                        }))
                    }
                )
                androidx.compose.animation.AnimatedVisibility(visible = darkMode) {
                    Column {
                        AppearanceSwitch(
                            title = stringResource(R.string.appearance_amoled),
                            subtitle = stringResource(R.string.appearance_amoled_description),
                            checked = settings.amoledBlack,
                            onCheckedChange = { update(settings.copy(amoledBlack = it)) }
                        )
                    }
                }
            }

            AppearanceGroup(stringResource(R.string.appearance_color)) {
                Text(
                    stringResource(R.string.appearance_accent),
                    color = colors.onSurface,
                    style = MaterialTheme.typography.bodyLarge
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(accentPresets) { preset ->
                        AccentCircle(
                            color = Color(android.graphics.Color.parseColor(preset.hex)),
                            iconRes = preset.iconRes,
                            description = preset.name,
                            selected = settings.accentHex.equals(preset.hex, true),
                            enabled = !settings.materialYou,
                            onClick = { update(settings.copy(accentHex = preset.hex)) }
                        )
                    }
                    item {
                        Box(
                            Modifier.size(48.dp).clip(CircleShape)
                                .background(colors.surfaceContainerHighest)
                                .clickable(enabled = !settings.materialYou) { showColorPicker = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.appearance_custom_color), tint = colors.onSurface.copy(alpha = if (settings.materialYou) 0.38f else 1f))
                        }
                    }
                }
                AppearanceSwitch(
                    title = stringResource(R.string.appearance_material_you),
                    subtitle = stringResource(R.string.appearance_dynamic_color),
                    checked = settings.materialYou,
                    onCheckedChange = { update(settings.copy(materialYou = it)) }
                )
            }

            AppearanceGroup(stringResource(R.string.appearance_particles)) {
                AppearanceSwitch(
                    title = stringResource(R.string.appearance_snowflakes),
                    subtitle = stringResource(R.string.appearance_snowflakes_description),
                    checked = settings.snowfallEnabled,
                    onCheckedChange = { update(settings.copy(snowfallEnabled = it)) }
                )
                androidx.compose.animation.AnimatedVisibility(visible = settings.snowfallEnabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(R.string.appearance_snowflake_count), Modifier.weight(1f), color = colors.onSurface, style = MaterialTheme.typography.bodyLarge)
                                Text("${(26f + snowfallCountSlider / 10f * 134f).roundToInt()}", color = colors.primary, style = MaterialTheme.typography.labelLarge)
                            }
                            Slider(
                                value = snowfallCountSlider,
                                onValueChange = { snowfallCountSlider = it },
                                onValueChangeFinished = {
                                    update(settings.copy(snowfallCount = (26f + snowfallCountSlider / 10f * 134f).roundToInt()))
                                },
                                valueRange = 0f..10f,
                                steps = 9,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(R.string.appearance_snowflake_size), Modifier.weight(1f), color = colors.onSurface, style = MaterialTheme.typography.bodyLarge)
                                Text("${"%.1f".format(java.util.Locale.getDefault(), snowfallSizeSlider)} dp", color = colors.primary, style = MaterialTheme.typography.labelLarge)
                            }
                            Slider(
                                value = snowfallSizeSlider,
                                onValueChange = { snowfallSizeSlider = it },
                                onValueChangeFinished = { update(settings.copy(snowfallSize = snowfallSizeSlider)) },
                                valueRange = 2.35f..8f,
                                steps = 9,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(R.string.appearance_intensity), Modifier.weight(1f), color = colors.onSurface, style = MaterialTheme.typography.bodyLarge)
                                Text("${"%.1f".format(java.util.Locale.getDefault(), snowfallIntensitySlider)}×", color = colors.primary, style = MaterialTheme.typography.labelLarge)
                            }
                            Slider(
                                value = snowfallIntensitySlider,
                                onValueChange = { snowfallIntensitySlider = it },
                                onValueChangeFinished = { update(settings.copy(snowfallIntensity = snowfallIntensitySlider)) },
                                valueRange = 1f..3f,
                                steps = 9,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }

    if (showColorPicker) {
        ColorPickerDialog(
            initialHex = settings.accentHex,
            onDismiss = { showColorPicker = false },
            onApply = { hex ->
                update(settings.copy(accentHex = hex))
                showColorPicker = false
            }
        )
    }
}

@Composable
private fun AppearanceGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(colors.surfaceContainerLow).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = colors.primary)
        content()
    }
}

@Composable
private fun AppearanceSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = colors.onSurface, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun AppearanceSegmentedRow(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(colors.surfaceContainerHighest).padding(3.dp)
    ) {
        options.forEach { option ->
            Box(
                Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(19.dp))
                    .background(if (option == selected) colors.secondaryContainer else Color.Transparent)
                    .clickable { onSelect(option) },
                contentAlignment = Alignment.Center
            ) {
                Text(option, color = colors.onSurface, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun AccentCircle(
    color: Color,
    iconRes: Int,
    description: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        Modifier.size(48.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = description,
            modifier = Modifier
                .size(27.dp)
                .graphicsLayer {
                    alpha = if (enabled) 1f else 0.45f
                }
        )

        if (selected) {
            Box(
                Modifier.align(Alignment.TopEnd)
                    .padding(2.dp)
                    .size(15.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = stringResource(R.string.appearance_selected_description, description),
                    tint = Color.Black,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}

@Composable
private fun ColorPickerDialog(initialHex: String, onDismiss: () -> Unit, onApply: (String) -> Unit) {
    var selected by remember(initialHex) {
        mutableStateOf(runCatching { Color(android.graphics.Color.parseColor(initialHex)) }.getOrDefault(Color(0xFF1DB954)))
    }
    val colors = MaterialTheme.colorScheme
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxWidth(0.9f).clip(RoundedCornerShape(28.dp))
                .background(colors.surfaceContainer).padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(stringResource(R.string.appearance_custom_accent), style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
            Canvas(
                Modifier.size(248.dp).pointerInput(Unit) {
                    detectTapGestures { point ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val angle = Math.toDegrees(atan2((point.y - center.y).toDouble(), (point.x - center.x).toDouble())).toFloat()
                        val hue = (angle + 360f + 90f) % 360f
                        selected = Color.hsv(hue, 0.86f, 0.96f)
                    }
                }
            ) {
                val stroke = min(size.width, size.height) * 0.12f
                for (degree in 0 until 360) {
                    drawArc(
                        color = Color.hsv(degree.toFloat(), 0.9f, 0.95f),
                        startAngle = degree.toFloat() - 90f,
                        sweepAngle = 1.4f,
                        useCenter = false,
                        style = Stroke(width = stroke)
                    )
                }
                drawCircle(selected, radius = size.minDimension * 0.27f)
                drawCircle(colors.outline, radius = size.minDimension * 0.27f, style = Stroke(width = 2.dp.toPx()))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(30.dp).clip(CircleShape).background(selected))
                Text("#%02X%02X%02X".format(
                    (selected.red * 255).toInt(),
                    (selected.green * 255).toInt(),
                    (selected.blue * 255).toInt()
                ), color = colors.onSurface, style = MaterialTheme.typography.titleMedium)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
                shapes = ButtonDefaults.shapes()
                ) { Text(stringResource(R.string.action_cancel)) }
                Button(
                    onClick = {
                        val hex = "#%02X%02X%02X".format((selected.red * 255).toInt(), (selected.green * 255).toInt(), (selected.blue * 255).toInt())
                    onApply(hex)},
                    modifier = Modifier.weight(1f),
                    shapes = ButtonDefaults.shapes()
                ) { Text(stringResource(R.string.action_apply)) }
            }
        }
    }
}
