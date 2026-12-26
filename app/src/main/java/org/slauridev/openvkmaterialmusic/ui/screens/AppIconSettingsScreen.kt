package org.slauridev.openvkmaterialmusic.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.slauridev.openvkmaterialmusic.R
import org.slauridev.openvkmaterialmusic.data.AppIconManager

private data class AppIconOption(
    val id: String,
    val titleRes: Int,
    val drawableRes: Int
)

private val appIconOptions = listOf(
    AppIconOption("yellow", R.string.app_icon_yellow, R.drawable.ic_app_icon_yellow),
    AppIconOption("orange", R.string.app_icon_orange, R.drawable.ic_app_icon_orange),
    AppIconOption("winter", R.string.app_icon_winter, R.drawable.ic_app_icon_winter),
    AppIconOption("green", R.string.app_icon_green, R.drawable.ic_app_icon_green),
    AppIconOption("blue", R.string.app_icon_blue, R.drawable.ic_app_icon_blue),
    AppIconOption("red", R.string.app_icon_red, R.drawable.ic_app_icon_red),
    AppIconOption("cyan", R.string.app_icon_cyan, R.drawable.ic_app_icon_cyan),
    AppIconOption("winter_monochrome", R.string.app_icon_winter_monochrome, R.drawable.ic_app_icon_winter_monochrome)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppIconSettingsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedIcon by remember {
        mutableStateOf(AppIconManager.getSelectedIcon(context))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_icon_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(appIconOptions, key = { it.id }) { option ->
                val isSelected = selectedIcon == option.id
                val accent = MaterialTheme.colorScheme.primary
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.78f)
                        .clickable {
                            if (isSelected) return@clickable
                            selectedIcon = option.id
                            AppIconManager.selectIcon(context, option.id)
                            context.findActivity()?.finishAffinity()
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            if (isSelected) 2.dp else 1.dp,
                            if (isSelected) accent else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Image(
                            painter = painterResource(option.drawableRes),
                            contentDescription = stringResource(option.titleRes),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(5.dp)
                        )
                    }
                    Text(
                        text = stringResource(option.titleRes),
                        modifier = Modifier.padding(top = 5.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
