package org.slauridev.openvkmaterialmusic.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.slauridev.openvkmaterialmusic.BuildConfig
import org.slauridev.openvkmaterialmusic.R
import org.slauridev.openvkmaterialmusic.data.SessionManager
import org.slauridev.openvkmaterialmusic.ui.theme.OpenVKTheme

class HelpActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            OpenVKTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AboutScreen()
                }
            }
        }
    }
}

@Composable
private fun AboutScreen() {
    val context = LocalContext.current
    var instanceUrl by remember { mutableStateOf<String?>(null) }
    var developerDialogVisible by remember { mutableStateOf(false) }
    val appIcon = remember(context) {
        context.packageManager.getApplicationIcon(context.packageName).toBitmap().asImageBitmap()
    }

    LaunchedEffect(Unit) {
        instanceUrl = withContext(Dispatchers.IO) {
            SessionManager.getInstanceUrl(context)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            bitmap = appIcon,
            contentDescription = "Иконка OpenVK Material Music",
            modifier = Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(14.dp))
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "OpenVK Material Music",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Версия ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Сборка ${BuildConfig.GIT_COMMIT}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(16.dp))

        FilledTonalButton(
            onClick = {},
            enabled = false,
            colors = surfaceButtonColors()
        ) {
            BrandIcon(R.drawable.ic_brand_github)
            Spacer(Modifier.size(8.dp))
            Text("Проверить обновления")
        }

        Spacer(Modifier.height(28.dp))
        SectionHeading("Разработчик")

        Card(
            onClick = { developerDialogVisible = true },
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AsyncImage(
                    model = "https://github.com/slauriDev.png",
                    contentDescription = "Аватар GitHub slauriDev",
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "slauri.dev",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "Основатель и разработчик",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    Icons.Default.OpenInNew,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilledTonalButton(
                onClick = {},
                enabled = false,
                modifier = Modifier.weight(1f),
                colors = surfaceButtonColors()
            ) {
                BrandIcon(R.drawable.ic_brand_telegram)
                Spacer(Modifier.size(8.dp))
                Text("Telegram", maxLines = 1)
            }
            FilledTonalButton(
                onClick = {},
                enabled = false,
                modifier = Modifier.weight(1f),
                colors = surfaceButtonColors()
            ) {
                BrandIcon(R.drawable.ic_brand_4pda)
                Spacer(Modifier.size(8.dp))
                Text("4PDA", maxLines = 1)
            }
        }

        Spacer(Modifier.height(24.dp))
        InfoCard(
            title = "Что такое OpenVK Material Music",
            body = "OpenVK Material Music — независимый Android-клиент для прослушивания музыки через OpenVK. Приложение подключается к выбранному пользователем инстансу и использует его API. Это не официальный клиент команды OpenVK."
        )

        Spacer(Modifier.height(12.dp))
        InfoCard(
            title = "Серверная часть",
            body = buildString {
                append("Платформа: OpenVK — любительская CMS для создания социальной сети в стиле старого ВКонтакте. ")
                append("Проект не связан с ООО «ВК».\n\n")
                append("Текущий инстанс: ")
                append(instanceUrl?.takeIf { it.isNotBlank() } ?: "не выбран или не удалось определить")
                append("\nОператор: приложение не получает подтверждённые сведения о владельце этого сервера.\n")
                append("Лицензия движка OpenVK: GNU LGPL 2.1.")
            },
            footer = "Официальный исходный код и сведения о проекте — github.com/OpenVK/openvk"
        )

        Spacer(Modifier.height(24.dp))
    }

    if (developerDialogVisible) {
        DeveloperLinksDialog(
            onDismiss = { developerDialogVisible = false },
            onOpenLink = { url ->
                developerDialogVisible = false
                openExternalUrl(context, url)
            }
        )
    }
}

@Composable
private fun BrandIcon(drawableRes: Int) {
    Icon(
        painter = painterResource(drawableRes),
        contentDescription = null,
        modifier = Modifier.size(20.dp)
    )
}

@Composable
private fun surfaceButtonColors() = ButtonDefaults.filledTonalButtonColors(
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    contentColor = MaterialTheme.colorScheme.onSurface,
    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
)

@Composable
private fun SectionHeading(title: String) {
    Text(
        text = title,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun InfoCard(
    title: String,
    body: String,
    footer: String? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (footer != null) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(10.dp))
                Text(
                    footer,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun DeveloperLinksDialog(
    onDismiss: () -> Unit,
    onOpenLink: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Страницы разработчика") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = { onOpenLink("https://t.me/slauriDev") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = surfaceButtonColors()
                ) {
                    BrandIcon(R.drawable.ic_brand_telegram)
                    Spacer(Modifier.size(10.dp))
                    Text("Telegram")
                }
                FilledTonalButton(
                    onClick = { onOpenLink("https://github.com/slauriDev") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = surfaceButtonColors()
                ) {
                    BrandIcon(R.drawable.ic_brand_github)
                    Spacer(Modifier.size(10.dp))
                    Text("GitHub")
                }
                FilledTonalButton(
                    onClick = { onOpenLink("https://4pda.to/forum/index.php?showuser=11776669") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = surfaceButtonColors()
                ) {
                    BrandIcon(R.drawable.ic_brand_4pda)
                    Spacer(Modifier.size(10.dp))
                    Text("4PDA")
                }
                FilledTonalButton(
                    onClick = { onOpenLink("https://openvk.org/slauri") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = surfaceButtonColors()
                ) {
                    BrandIcon(R.drawable.ic_brand_vk)
                    Spacer(Modifier.size(10.dp))
                    Text("OpenVK")
                }
            }
        },
        confirmButton = {
            FilledTonalButton(
                onClick = onDismiss,
                colors = surfaceButtonColors()
            ) {
                Text("Закрыть")
            }
        }
    )
}

private fun openExternalUrl(context: android.content.Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // No browser or compatible app is installed.
    }
}
