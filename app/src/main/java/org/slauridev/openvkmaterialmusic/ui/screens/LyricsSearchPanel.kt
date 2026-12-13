package org.slauridev.openvkmaterialmusic.ui.screens

import android.util.Xml
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalContext
import org.json.JSONObject
import org.slauridev.openvkmaterialmusic.lyrics.LyricsRepository
import org.slauridev.openvkmaterialmusic.lyrics.LyricsSearchResult
import org.xmlpull.v1.XmlPullParser
import kotlinx.coroutines.launch

@Composable
internal fun LyricsSearchPanel(
    trackTitle: String,
    artist: String,
    trackKey: String,
    album: String?,
    durationSeconds: Int,
    contentHeight: Dp,
    positionMs: Long,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current.applicationContext
    val preferences = remember(context) {
        context.getSharedPreferences("lyrics_cache", android.content.Context.MODE_PRIVATE)
    }
    val cacheKey = remember(trackKey) { "selected_$trackKey" }
    val scope = rememberCoroutineScope()
    val repository = remember { LyricsRepository() }
    var query by remember(trackTitle, artist) {
        mutableStateOf("$trackTitle — $artist")
    }
    var results by remember(trackTitle, artist) { mutableStateOf<List<LyricsSearchResult>>(emptyList()) }
    var selected by remember(trackKey) {
        mutableStateOf(
            runCatching {
                preferences.getString(cacheKey, null)?.let { raw ->
                    val json = JSONObject(raw)
                    LyricsSearchResult(
                        id = json.getString("id"),
                        title = json.getString("title"),
                        artist = json.getString("artist"),
                        album = json.optString("album").takeIf { it.isNotBlank() },
                        source = json.getString("source"),
                        plainLyrics = json.optString("plainLyrics").takeIf { it.isNotBlank() },
                        syncedLyrics = json.optString("syncedLyrics").takeIf { it.isNotBlank() },
                        ttmlLyrics = json.optString("ttmlLyrics").takeIf { it.isNotBlank() }
                    )
                }
            }.getOrNull()
        )
    }
    var isLoading by remember(trackTitle, artist) { mutableStateOf(false) }
    var error by remember(trackTitle, artist) { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(contentHeight)
            .padding(top = 8.dp)
    ) {
        if (selected == null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    label = { Text("Название — исполнитель") }
                )
                IconButton(
                    enabled = query.isNotBlank() && !isLoading,
                    onClick = {
                        isLoading = true
                        error = null
                        results = emptyList()
                        scope.launch {
                            val queryParts = query.split("—", limit = 2).map { it.trim() }
                            val searchTitle = queryParts.firstOrNull().orEmpty().ifBlank { trackTitle }
                            val searchArtist = queryParts.getOrNull(1).orEmpty().ifBlank { artist }
                            repository.search(
                                query = query.trim(),
                                trackTitle = searchTitle,
                                artist = searchArtist,
                                album = album,
                                durationSeconds = durationSeconds
                            ).onSuccess {
                                results = it
                                if (it.isEmpty()) error = "Тексты не найдены"
                            }.onFailure {
                                error = it.message ?: "Не удалось выполнить поиск"
                            }
                            isLoading = false
                        }
                    }
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = "Найти текст")
                }
            }

            Spacer(Modifier.height(12.dp))

            when {
                isLoading -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
                error != null -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(error.orEmpty(), color = colors.onSurfaceVariant)
                }
                results.isEmpty() -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Найди подходящий текст песни",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(results, key = { "${it.source}_${it.id}" }) { result ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = colors.surfaceContainer
                        ) {
                            Column(
                                modifier = Modifier
                                    .clickable {
                                        selected = result
                                        val cached = JSONObject().apply {
                                            put("id", result.id)
                                            put("title", result.title)
                                            put("artist", result.artist)
                                            put("album", result.album)
                                            put("source", result.source)
                                            put("plainLyrics", result.plainLyrics)
                                            put("syncedLyrics", result.syncedLyrics)
                                            put("ttmlLyrics", result.ttmlLyrics)
                                        }
                                        preferences.edit().putString(cacheKey, cached.toString()).apply()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${result.artist} — ${result.title}",
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (result.isSynced) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lyrics,
                                            contentDescription = "Синхронизированный текст",
                                            tint = colors.primary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = result.source,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val current = selected!!
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    val lrcLines = remember(current.id, current.syncedLyrics) {
                        current.syncedLyrics?.let(::parseLrcLines).orEmpty()
                    }
                    if (lrcLines.isNotEmpty()) {
                        val activeIndex = lrcLines.indexOfLast { it.timeMs <= positionMs }
                            .coerceAtLeast(0)
                        val listState = rememberLazyListState()
                        LaunchedEffect(activeIndex) {
                            if (activeIndex >= 0) {
                                listState.animateScrollToItem((activeIndex - 2).coerceAtLeast(0))
                            }
                        }
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(lrcLines.size) { index ->
                                val line = lrcLines[index]
                                val active = index == activeIndex
                                val lineColor by animateColorAsState(
                                    targetValue = if (active) colors.primary else colors.onSurface.copy(alpha = 0.62f),
                                    animationSpec = tween(350),
                                    label = "lyric_line_color"
                                )
                                val textSize by animateFloatAsState(
                                    targetValue = if (active) 30f else 25f,
                                    animationSpec = tween(350),
                                    label = "lyric_line_size"
                                )
                                Text(
                                    text = line.text,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSeekTo(line.timeMs) }
                                        .padding(vertical = 3.dp),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = textSize.sp,
                                        lineHeight = (textSize * 1.16f).sp
                                    ),
                                    color = lineColor
                                )
                            }
                        }
                    } else {
                        Text(
                            text = lyricsText(current),
                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                            lineHeight = MaterialTheme.typography.headlineMedium.lineHeight * 1.16f
                        )
                    }
                    Box(
                        modifier = Modifier.align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(56.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, colors.background)
                                )
                            )
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Источник текста: ${current.source}",
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

private fun lyricsText(result: LyricsSearchResult): String {
    result.syncedLyrics?.takeIf { it.isNotBlank() }?.let { return stripLrcTimestamps(it) }
    result.ttmlLyrics?.takeIf { it.isNotBlank() }?.let { return extractTtmlText(it) }
    result.plainLyrics?.takeIf { it.isNotBlank() }?.let { return it }
    return "Текст недоступен"
}

private fun stripLrcTimestamps(value: String): String =
    value.lineSequence().joinToString("\n") { line ->
        line.replace(Regex("^\\s*\\[(?:\\d{1,2}:)?\\d{1,2}:\\d{2}(?:[.:]\\d{1,3})?\\]"), "").trim()
    }

private fun extractTtmlText(value: String): String {
    return runCatching {
        val parser = Xml.newPullParser()
        parser.setInput(value.reader())
        val lines = mutableListOf<String>()
        var currentLine = StringBuilder()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> if (parser.name == "p") currentLine = StringBuilder()
                XmlPullParser.TEXT -> if (currentLine.isNotEmpty() || parser.depth > 0) {
                    currentLine.append(parser.text)
                }
                XmlPullParser.END_TAG -> if (parser.name == "p") {
                    val line = currentLine.toString().trim()
                    if (line.isNotEmpty()) lines += line
                    currentLine = StringBuilder()
                }
            }
            event = parser.next()
        }
        lines.joinToString("\n").ifBlank { "Текст недоступен" }
    }.getOrDefault("Не удалось прочитать синхронизированный текст")
}


private data class TimedLyricLine(val timeMs: Long, val text: String)

private fun parseLrcLines(value: String): List<TimedLyricLine> {
    val timestampRegex = Regex("""\\[(\\d{1,2}):(\\d{2})(?:[.:](\\d{1,3}))?]""")
    return value.lineSequence().flatMap { rawLine ->
        val matches = timestampRegex.findAll(rawLine).toList()
        if (matches.isEmpty()) {
            emptyList()
        } else {
            val text = rawLine.substring(matches.last().range.last + 1).trim()
            if (text.isBlank()) emptyList() else matches.map { match ->
                val minutes = match.groupValues[1].toLong()
                val seconds = match.groupValues[2].toLong()
                val fraction = match.groupValues[3].padEnd(3, '0').take(3).toLongOrNull() ?: 0L
                TimedLyricLine((minutes * 60 + seconds) * 1000 + fraction, text)
            }
        }
    }.sortedBy { it.timeMs }.toList()
}
