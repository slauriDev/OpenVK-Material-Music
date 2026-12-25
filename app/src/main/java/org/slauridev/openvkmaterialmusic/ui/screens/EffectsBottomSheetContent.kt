package org.slauridev.openvkmaterialmusic.ui.screens

import org.slauridev.openvkmaterialmusic.R

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalSlider
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.media3.common.PlaybackParameters
import androidx.media3.session.MediaController
import kotlinx.coroutines.delay
import org.slauridev.openvkmaterialmusic.data.AudioEffectsSettings
import org.slauridev.openvkmaterialmusic.data.AudioEffectsSettingsManager
import org.slauridev.openvkmaterialmusic.player.AudioEffectsRuntime

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun EffectsBottomSheetContent(controller: MediaController?) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var settings by remember { mutableStateOf(AudioEffectsSettings()) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(context) {
        settings = AudioEffectsSettingsManager.load(context)
        loaded = true
    }

    LaunchedEffect(settings, loaded, controller) {
        if (!loaded) return@LaunchedEffect
        AudioEffectsRuntime.apply(settings)
        controller?.setPlaybackParameters(PlaybackParameters(settings.playbackSpeed))
        delay(220)
        AudioEffectsSettingsManager.save(context, settings)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            stringResource(R.string.effects_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.effects_playback_speed), style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(0.8f to "Slowed", 1f to stringResource(R.string.effects_normal), 1.2f to "Speed up").forEach { (speed, label) ->
                    FilterChip(
                        selected = settings.playbackSpeed == speed,
                        onClick = { settings = settings.copy(playbackSpeed = speed) },
                        label = {
                            Box(
                                modifier = Modifier.widthIn(min = 76.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, textAlign = TextAlign.Center, maxLines = 1)
                            }
                        }
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.effects_bass_boost), style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(stringResource(R.string.state_off), stringResource(R.string.intensity_low), stringResource(R.string.intensity_medium), stringResource(R.string.intensity_high)).forEachIndexed { index, label ->
                    FilterChip(
                        selected = settings.bassLevel == index,
                        onClick = { settings = settings.copy(bassLevel = index) },
                        label = {
                            Box(
                                modifier = Modifier.widthIn(min = 76.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, textAlign = TextAlign.Center, maxLines = 1)
                            }
                        }
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.effects_equalizer), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(R.string.effects_equalizer_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = settings.equalizerEnabled,
                    onCheckedChange = { settings = settings.copy(equalizerEnabled = it) }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AudioEffectsSettings.presets.forEach { (key, preset) ->
                    FilterChip(
                        selected = settings.equalizerPreset == key,
                        onClick = {
                            settings = settings.copy(
                                equalizerEnabled = true,
                                equalizerPreset = key,
                                equalizerBandsDb = preset.second
                            )
                        },
                        label = { Text(preset.first) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().height(174.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AudioEffectsSettings.bandFrequenciesHz.forEachIndexed { index, frequency ->
                    val value = settings.equalizerBandsDb[index]
                    val sliderState = rememberSliderState(
                        value = value,
                        trackRange = -12f..12f
                    )
                    sliderState.value = value

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "${value.toInt()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        VerticalSlider(
                            state = sliderState,
                            enabled = settings.equalizerEnabled,
                            onValueChange = { next ->
                                val bands = settings.equalizerBandsDb.toMutableList()
                                bands[index] = next
                                settings = settings.copy(
                                    equalizerEnabled = true,
                                    equalizerPreset = "custom",
                                    equalizerBandsDb = bands
                                )
                            },
                            modifier = Modifier.height(116.dp).width(36.dp),
                            topToBottom = false,
                            track = { state ->
                                SliderDefaults.CenteredTrack(
                                    sliderState = state,
                                    modifier = Modifier.fillMaxHeight()
                                )
                            }
                        )
                        Text(
                            when {
                                frequency >= 1000 -> if (frequency % 1000 == 0) "${frequency / 1000}k" else "${frequency / 1000f}k"
                                else -> frequency.toString()
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.effects_preamp), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(
                    "%+.1f дБ".format(settings.preampDb),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            val preampState = rememberSliderState(
                value = settings.preampDb,
                trackRange = -12f..12f
            )
            preampState.value = settings.preampDb
            Slider(
                state = preampState,
                onValueChange = { settings = settings.copy(preampDb = it) },
                modifier = Modifier.fillMaxWidth(),
                track = { state ->
                    SliderDefaults.CenteredTrack(sliderState = state)
                }
            )
            Text(
                stringResource(R.string.effects_preamp_warning),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
