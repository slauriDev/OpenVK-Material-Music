
package org.slauridev.openvkmaterialmusic.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    AMOLED
}

private val LightColors = lightColorScheme(
    primary = Color(0xFF5265C5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF101D65),

    secondary = Color(0xFF596078),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E3F3),
    onSecondaryContainer = Color(0xFF171B32),

    tertiary = Color(0xFF795A8C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF0DFFF),
    onTertiaryContainer = Color(0xFF2D163F),

    background = Color(0xFFF7F7FC),
    onBackground = Color(0xFF191A20),

    surface = Color(0xFFF7F7FC),
    onSurface = Color(0xFF191A20),

    surfaceVariant = Color(0xFFE7E8F0),
    onSurfaceVariant = Color(0xFF454652),

    outline = Color(0xFF777986),
    outlineVariant = Color(0xFFC7C8D2)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB8C2FF),
    onPrimary = Color(0xFF202D79),
    primaryContainer = Color(0xFF38469A),
    onPrimaryContainer = Color(0xFFE0E4FF),

    secondary = Color(0xFFC1C5DF),
    onSecondary = Color(0xFF292D43),
    secondaryContainer = Color(0xFF41465D),
    onSecondaryContainer = Color(0xFFE0E3FF),

    tertiary = Color(0xFFDDBCEB),
    onTertiary = Color(0xFF40234F),
    tertiaryContainer = Color(0xFF593A68),
    onTertiaryContainer = Color(0xFFF5DFFF),

    background = Color(0xFF121319),
    onBackground = Color(0xFFE3E2EA),

    surface = Color(0xFF121319),
    onSurface = Color(0xFFE3E2EA),

    surfaceVariant = Color(0xFF444550),
    onSurfaceVariant = Color(0xFFC5C5D0),

    outline = Color(0xFF90919D),
    outlineVariant = Color(0xFF444550)
)

private val AmoledColors = DarkColors.copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceVariant = Color(0xFF171717),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0A0A0A),
    surfaceContainer = Color(0xFF111111),
    surfaceContainerHigh = Color(0xFF1A1A1A),
    surfaceContainerHighest = Color(0xFF222222)
)

@Composable
fun OpenVKTheme(
    mode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isSystemDark = androidx.compose.foundation.isSystemInDarkTheme()

    val colorScheme = when (mode) {
        AppThemeMode.LIGHT -> LightColors
        AppThemeMode.DARK -> DarkColors
        AppThemeMode.AMOLED -> AmoledColors
        AppThemeMode.SYSTEM -> if (isSystemDark) DarkColors else LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
