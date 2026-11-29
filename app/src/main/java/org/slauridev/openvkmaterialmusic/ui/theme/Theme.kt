package org.slauridev.openvkmaterialmusic.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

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

@Composable
fun OpenVKTheme(
    mode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()

    val useDark = when (mode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK,
        AppThemeMode.AMOLED -> true
    }

    val dynamicAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val baseScheme = when {
        dynamicAvailable && useDark ->
            dynamicDarkColorScheme(context)

        dynamicAvailable && !useDark ->
            dynamicLightColorScheme(context)

        useDark ->
            DarkColors

        else ->
            LightColors
    }

    val colorScheme = when (mode) {
        AppThemeMode.AMOLED -> baseScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceVariant = Color(0xFF171717),
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF0A0A0A),
            surfaceContainer = Color(0xFF111111),
            surfaceContainerHigh = Color(0xFF1A1A1A),
            surfaceContainerHighest = Color(0xFF222222)
        )

        else -> baseScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
