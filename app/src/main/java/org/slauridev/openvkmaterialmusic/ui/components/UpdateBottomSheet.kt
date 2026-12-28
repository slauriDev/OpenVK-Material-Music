package org.slauridev.openvkmaterialmusic.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.slauridev.openvkmaterialmusic.data.UpdateInfo
import org.slauridev.openvkmaterialmusic.data.UpdateManager
import org.slauridev.openvkmaterialmusic.data.UpdateSources

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class
)
@Composable
fun UpdateBottomSheet(
    update: UpdateInfo,
    onDismiss: () -> Unit,
    onSkipVersion: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var menuExpanded by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    val buttonCorner by animateDpAsState(
        targetValue = if (isDownloading) 16.dp else 28.dp,
        animationSpec = tween(350),
        label = "downloadButtonShape"
    )

    val arrowCorner by animateDpAsState(
        targetValue = if (menuExpanded) 16.dp else 28.dp,
        animationSpec = tween(350),
        label = "sourceButtonShape"
    )

    fun openExternal(url: String) {
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
            )
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "Не удалось открыть ссылку",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun downloadUpdate() {
        if (isDownloading) return

        scope.launch {
            isDownloading = true

            try {
                UpdateManager.downloadAndInstall(context, update)
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    e.message ?: "Не удалось скачать обновление",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                isDownloading = false
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Доступно обновление",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "${update.versionName} · (${update.commitSha})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Что нового",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                MarkdownText(
                    markdown = update.changelog.ifBlank {
                        "Описание изменений отсутствует."
                    }
                )
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { downloadUpdate() },
                    enabled = !isDownloading,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(buttonCorner),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.primary,
                        disabledContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    if (isDownloading) {
                        // Индикатор находится в фиксированном контейнере.
                        // Его анимация не сдвигает содержимое кнопки.
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            ContainedLoadingIndicator(
                                modifier = Modifier.size(40.dp),
                                containerColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    } else {
                        Text(
                            text = "Скачать",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Отдельная область-якорь для меню.
                Box {
                    IconButton(
                        onClick = {
                            menuExpanded = true
                        },
                        enabled = !isDownloading,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(arrowCorner))
                            .background(MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Другие источники",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = {
                            menuExpanded = false
                        }
                    ) {
                        DropdownMenuItem(
                            text = { Text("GitHub Releases") },
                            onClick = {
                                menuExpanded = false
                                downloadUpdate()
                            }
                        )

                        HorizontalDivider()

                        DropdownMenuItem(
                            text = { Text("Telegram") },
                            onClick = {
                                menuExpanded = false
                                openExternal(UpdateSources.TELEGRAM)
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("4PDA") },
                            onClick = {
                                menuExpanded = false
                                openExternal(UpdateSources.FOUR_PDA)
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Appteka") },
                            onClick = {
                                menuExpanded = false
                                openExternal(UpdateSources.APPTEKA)
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onSkipVersion,
                    enabled = !isDownloading
                ) {
                    Text("Пропустить эту версию")
                }

                TextButton(
                    onClick = onDismiss
                ) {
                    Text("Позже")
                }
            }
        }
    }
}


@Composable
private fun MarkdownText(
    markdown: String
) {
    val uriHandler = LocalUriHandler.current
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    var textLayoutResult by remember {
        mutableStateOf<TextLayoutResult?>(null)
    }

    val annotatedText = remember(
        markdown,
        colors.primary,
        colors.surfaceVariant,
        colors.onSurfaceVariant,
        typography.titleLarge.fontSize,
        typography.titleMedium.fontSize,
        typography.titleSmall.fontSize
    ) {
        parseMarkdown(
            markdown = markdown,
            primaryColor = colors.primary,
            codeBackground = colors.surfaceVariant,
            codeColor = colors.onSurfaceVariant,
            titleLargeSize = typography.titleLarge.fontSize,
            titleMediumSize = typography.titleMedium.fontSize,
            titleSmallSize = typography.titleSmall.fontSize
        )
    }

    Text(
        text = annotatedText,
        style = typography.bodyMedium,
        onTextLayout = {
            textLayoutResult = it
        },
        modifier = Modifier.pointerInput(
            annotatedText,
            textLayoutResult
        ) {
            detectTapGestures { position ->
                val layout = textLayoutResult ?: return@detectTapGestures
                val offset = layout.getOffsetForPosition(position)

                annotatedText
                    .getStringAnnotations(
                        tag = "URL",
                        start = offset,
                        end = offset
                    )
                    .firstOrNull()
                    ?.let { annotation ->
                        try {
                            uriHandler.openUri(annotation.item)
                        } catch (_: Exception) {
                            // Недоступная ссылка.
                        }
                    }
            }
        }
    )
}

private fun parseMarkdown(
    markdown: String,
    primaryColor: Color,
    codeBackground: Color,
    codeColor: Color,
    titleLargeSize: TextUnit,
    titleMediumSize: TextUnit,
    titleSmallSize: TextUnit
): AnnotatedString {
    return buildAnnotatedString {
        val lines = markdown.lines()

        lines.forEachIndexed { index, originalLine ->
            val trimmed = originalLine.trimEnd().trimStart()

            when {
                trimmed.isBlank() -> {
                    if (index != lines.lastIndex) {
                        append("\n")
                    }
                }

                trimmed.startsWith("### ") -> {
                    appendMarkdownInline(
                        trimmed.removePrefix("### "),
                        3,
                        primaryColor,
                        codeBackground,
                        codeColor,
                        titleLargeSize,
                        titleMediumSize,
                        titleSmallSize
                    )
                    append("\n")
                }

                trimmed.startsWith("## ") -> {
                    appendMarkdownInline(
                        trimmed.removePrefix("## "),
                        2,
                        primaryColor,
                        codeBackground,
                        codeColor,
                        titleLargeSize,
                        titleMediumSize,
                        titleSmallSize
                    )
                    append("\n")
                }

                trimmed.startsWith("# ") -> {
                    appendMarkdownInline(
                        trimmed.removePrefix("# "),
                        1,
                        primaryColor,
                        codeBackground,
                        codeColor,
                        titleLargeSize,
                        titleMediumSize,
                        titleSmallSize
                    )
                    append("\n")
                }

                trimmed.startsWith("- ") ||
                    trimmed.startsWith("* ") -> {
                    append("  •  ")
                    appendMarkdownInline(
                        trimmed.drop(2),
                        0,
                        primaryColor,
                        codeBackground,
                        codeColor,
                        titleLargeSize,
                        titleMediumSize,
                        titleSmallSize
                    )
                    append("\n")
                }

                Regex("""^\d+\.\s+""").containsMatchIn(trimmed) -> {
                    val match = Regex("""^(\d+)\.\s+(.*)$""")
                        .find(trimmed)

                    if (match != null) {
                        append("${match.groupValues[1]}.  ")
                        appendMarkdownInline(
                            match.groupValues[2],
                            0,
                            primaryColor,
                            codeBackground,
                            codeColor,
                            titleLargeSize,
                            titleMediumSize,
                            titleSmallSize
                        )
                    }
                    append("\n")
                }

                else -> {
                    appendMarkdownInline(
                        trimmed,
                        0,
                        primaryColor,
                        codeBackground,
                        codeColor,
                        titleLargeSize,
                        titleMediumSize,
                        titleSmallSize
                    )

                    if (index != lines.lastIndex) {
                        append("\n")
                    }
                }
            }
        }
    }
}

private fun AnnotatedString.Builder.appendMarkdownInline(
    source: String,
    headingLevel: Int,
    primaryColor: Color,
    codeBackground: Color,
    codeColor: Color,
    titleLargeSize: TextUnit,
    titleMediumSize: TextUnit,
    titleSmallSize: TextUnit
) {
    val headingStyle = when (headingLevel) {
        1 -> SpanStyle(
            fontWeight = FontWeight.Bold,
            fontSize = titleLargeSize
        )
        2 -> SpanStyle(
            fontWeight = FontWeight.Bold,
            fontSize = titleMediumSize
        )
        3 -> SpanStyle(
            fontWeight = FontWeight.SemiBold,
            fontSize = titleSmallSize
        )
        else -> null
    }

    if (headingStyle != null) {
        val start = length
        append(source)
        addStyle(headingStyle, start, length)
        return
    }

    val tokenRegex = Regex(
        """\[([^\]]+)]\((https?://[^)\s]+)\)|\*\*(.+?)\*\*|~~(.+?)~~|(?<!\*)\*([^*]+?)\*(?!\*)|`([^`]+)`"""
    )

    var currentIndex = 0

    tokenRegex.findAll(source).forEach { match ->
        if (match.range.first > currentIndex) {
            append(source.substring(currentIndex, match.range.first))
        }

        when {
            match.groups[1] != null && match.groups[2] != null -> {
                val start = length
                append(match.groupValues[1])

                addStyle(
                    SpanStyle(
                        color = primaryColor,
                        textDecoration = TextDecoration.Underline
                    ),
                    start,
                    length
                )

                addStringAnnotation(
                    tag = "URL",
                    annotation = match.groupValues[2],
                    start = start,
                    end = length
                )
            }

            match.groups[3] != null -> {
                val start = length
                append(match.groupValues[3])
                addStyle(
                    SpanStyle(fontWeight = FontWeight.Bold),
                    start,
                    length
                )
            }

            match.groups[4] != null -> {
                val start = length
                append(match.groupValues[4])
                addStyle(
                    SpanStyle(
                        textDecoration = TextDecoration.LineThrough
                    ),
                    start,
                    length
                )
            }

            match.groups[5] != null -> {
                val start = length
                append(match.groupValues[5])
                addStyle(
                    SpanStyle(
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    ),
                    start,
                    length
                )
            }

            match.groups[6] != null -> {
                val start = length
                append(match.groupValues[6])
                addStyle(
                    SpanStyle(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        background = codeBackground,
                        color = codeColor
                    ),
                    start,
                    length
                )
            }
        }

        currentIndex = match.range.last + 1
    }

    if (currentIndex < source.length) {
        append(source.substring(currentIndex))
    }
}
