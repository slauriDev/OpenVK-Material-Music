package org.slauridev.openvkmaterialmusic.ui.screens

import android.app.Activity
import android.view.View
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.graphicsLayer
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

private enum class MainTab(
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    HOME("Главная", Icons.Default.Home),
    SEARCH("Поиск", Icons.Default.Search),
    LIBRARY("Медиатека", Icons.Default.LibraryMusic)
}

@Composable
fun MainScreen(accessToken: String? = null) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var scrollOffset by remember { mutableFloatStateOf(0f) }

    val currentTab = MainTab.entries[selectedTab]
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current

    val fadeDistance = 160.dp
    val fadeDistancePx = with(androidx.compose.ui.platform.LocalDensity.current) {
        fadeDistance.toPx()
    }

    val progress = FastOutSlowInEasing.transform(
        (scrollOffset / fadeDistancePx).coerceIn(0f, 1f)
    )

    val scrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: androidx.compose.ui.geometry.Offset,
                available: androidx.compose.ui.geometry.Offset,
                source: NestedScrollSource
            ): androidx.compose.ui.geometry.Offset {
                scrollOffset = (scrollOffset - consumed.y).coerceAtLeast(0f)
                return androidx.compose.ui.geometry.Offset.Zero
            }
        }
    }

    SideEffect {
        val window = (context as? Activity)?.window ?: return@SideEffect

        WindowCompat.setDecorFitsSystemWindows(window, false)

        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT

        if (android.os.Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
        }

        val controller = WindowInsetsControllerCompat(
            window,
            window.decorView
        )

        controller.isAppearanceLightStatusBars =
            colors.primary.luminance() > 0.5f

        controller.isAppearanceLightNavigationBars =
            colors.surface.luminance() > 0.5f
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            MainTopBar(
                title = currentTab.title,
                fadeProgress = progress,
                onProfileClick = {
                    // Профиль позже
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = colors.surface,
                contentColor = colors.onSurface
            ) {
                MainTab.entries.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                            scrollOffset = 0f
                        },
                        icon = {
                            Icon(tab.icon, contentDescription = tab.title)
                        },
                        label = {
                            Text(tab.title)
                        },
                        alwaysShowLabel = true
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .nestedScroll(scrollConnection)
        ) {
            when (currentTab) {
                MainTab.HOME -> HomeScreen()
                MainTab.SEARCH -> SearchScreen()
                MainTab.LIBRARY -> LibraryScreen()
            }
        }
    }
}


@Composable
private fun MainTopBar(
    title: String,
    fadeProgress: Float,
    onProfileClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Базовый фон, заполняющий весь хедер
        Box(
            modifier = Modifier.matchParentSize()
                .background(colors.background)
        )

        // Градиент от акцентного цвета к фону
        Box(
            modifier = Modifier.matchParentSize()
                .graphicsLayer {
                    alpha = 1f - fadeProgress
                }
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.primary,
                            colors.primary.copy(alpha = 0.65f),
                            colors.background
                        )
                    )
                )
        )

        // Затемнение при прокрутке: максимум 50%
        Box(
            modifier = Modifier.matchParentSize()
                .graphicsLayer {
                    alpha = fadeProgress * 0.5f
                }
                .background(Color.Black)
        )

        // Сам контент хедера
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(64.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onBackground,
                modifier = Modifier.align(Alignment.Center)
            )

            IconButton(
                onClick = onProfileClick,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
                    .size(48.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(colors.surfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.AccountCircle,
                        contentDescription = "Профиль",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }
    }
}


@Composable
private fun HomeScreen() {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Главная", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(1000.dp))
    }
}

@Composable
private fun SearchScreen() {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Поиск", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(1000.dp))
    }
}

@Composable
private fun LibraryScreen() {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Медиатека", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(1000.dp))
    }
}
