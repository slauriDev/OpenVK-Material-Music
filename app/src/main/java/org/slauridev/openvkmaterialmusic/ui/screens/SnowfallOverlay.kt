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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.PI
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
                    radius = random.nextFloat() * 1.3f + 1.7f,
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
            val radius = with(density) { (flake.radius * sizeScale).dp.toPx() }
            val center = Offset(
                x = flake.x * size.width,
                y = flake.y * size.height
            )
            val snowflakeColor = snowColor.copy(alpha = flake.alpha)
            val strokeWidth = (radius * 0.16f).coerceAtLeast(with(density) { 0.55.dp.toPx() })

            rotate(
                degrees = flake.phase * (180f / PI.toFloat()),
                pivot = center
            ) {
                repeat(6) { arm ->
                    val angle = arm * (PI / 3.0)
                    val armEnd = Offset(
                        center.x + cos(angle).toFloat() * radius,
                        center.y + sin(angle).toFloat() * radius
                    )
                    drawLine(
                        color = snowflakeColor,
                        start = center,
                        end = armEnd,
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )

                    val branchStart = Offset(
                        center.x + cos(angle).toFloat() * radius * 0.58f,
                        center.y + sin(angle).toFloat() * radius * 0.58f
                    )
                    listOf(-1.0, 1.0).forEach { direction ->
                        val branchAngle = angle + direction * PI * 0.72
                        val branchEnd = Offset(
                            branchStart.x + cos(branchAngle).toFloat() * radius * 0.34f,
                            branchStart.y + sin(branchAngle).toFloat() * radius * 0.34f
                        )
                        drawLine(
                            color = snowflakeColor,
                            start = branchStart,
                            end = branchEnd,
                            strokeWidth = strokeWidth * 0.85f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}
