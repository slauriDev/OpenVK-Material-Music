package org.slauridev.openvkmaterialmusic.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

private data class Snowflake(
    val x: Float,
    val y: Float,
    val speed: Float,
    val drift: Float,
    val phase: Float,
    val radius: Float,
    val alpha: Float
)

@Composable
fun SnowfallOverlay(
    modifier: Modifier = Modifier,
    flakeCount: Int = 26,
    averageSize: Float = 2.35f,
    intensity: Float = 1f
) {
    val random = remember { Random(20261211) }
    val safeIntensity = intensity.coerceIn(1f, 3f)
    val sizeScale = averageSize.coerceIn(2.35f, 8f) / 2.35f
    val density = LocalDensity.current
    val snowColor = MaterialTheme.colorScheme.onBackground

    var flakes by remember(flakeCount) {
        mutableStateOf(
            List(flakeCount) {
                Snowflake(
                    x = random.nextFloat(),
                    y = random.nextFloat(),
                    speed = random.nextFloat() * 0.0009f + 0.00065f,
                    drift = random.nextFloat() * 0.00045f + 0.00015f,
                    phase = random.nextFloat() * 6.28f,
                    radius = (random.nextFloat() * 1.3f + 1.7f) * sizeScale,
                    alpha = random.nextFloat() * 0.18f + 0.20f
                )
            }
        )
    }

    LaunchedEffect(flakeCount, safeIntensity) {
        while (true) {
            delay(33L)
            flakes = flakes.map { flake ->
                val nextY = flake.y + flake.speed * safeIntensity
                if (nextY > 1.02f) {
                    flake.copy(
                        x = random.nextFloat(),
                        y = -0.02f,
                        phase = random.nextFloat() * 6.28f
                    )
                } else {
                    flake.copy(
                        x = (flake.x + sin(flake.phase) * flake.drift * safeIntensity).coerceIn(0f, 1f),
                        y = nextY,
                        phase = flake.phase + 0.045f
                    )
                }
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        flakes.forEach { flake ->
            drawCircle(
                color = snowColor.copy(alpha = flake.alpha),
                radius = with(density) { (flake.radius * sizeScale).dp.toPx() },
                center = Offset(
                    x = flake.x * size.width,
                    y = flake.y * size.height
                )
            )
        }
    }
}
