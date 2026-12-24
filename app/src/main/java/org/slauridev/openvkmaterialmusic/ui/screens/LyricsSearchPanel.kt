package org.slauridev.openvkmaterialmusic.ui.screens

import org.slauridev.openvkmaterialmusic.R

import android.util.Xml
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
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
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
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
    val uriHandler = LocalUriHandler.current
    val preferences = remember(context) {
        context.getSharedPreferences("lyrics_cache", android.content.Context.MODE_PRIVATE)
    }
    val cacheKey = remember(trackKey) { "selected_$trackKey" }
    val scope = rememberCoroutineScope()
    val repository = remember { LyricsRepository() }
    var query by remember(trackKey) { mutableStateOf("") }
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
                        ttmlLyrics = json.optString("ttmlLyrics").takeIf { it.isNotBlank() },
                        lrcmuxJson = json.optString("lrcmuxJson").takeIf { it.isNotBlank() },
                        syncLevel = json.optString("syncLevel").takeIf { it.isNotBlank() },
                        durationSeconds = json.optInt("durationSeconds").takeIf { it > 0 },
                        submitterName = json.optString("submitterName").takeIf { it.isNotBlank() },
                        submitterKeyId = json.optString("submitterKeyId").takeIf { it.isNotBlank() }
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
                    label = { Text(stringResource(R.string.lyrics_search_placeholder)) }
                )
                IconButton(
                    enabled = query.isNotBlank() && !isLoading,
                    onClick = {
                        isLoading = true
                        error = null
                        results = emptyList()
                        scope.launch {
                            repository.search(query.trim()).onSuccess {
                                results = it
                                if (it.isEmpty()) error = context.getString(R.string.lyrics_not_found)
                            }.onFailure {
                                error = it.message ?: context.getString(R.string.lyrics_search_failed)
                            }
                            isLoading = false
                        }
                    }
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.lyrics_search_action))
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
                        stringResource(R.string.lyrics_search_hint),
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
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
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
                                            put("lrcmuxJson", result.lrcmuxJson)
                                            put("syncLevel", result.syncLevel)
                                            put("durationSeconds", result.durationSeconds)
                                            put("submitterName", result.submitterName)
                                            put("submitterKeyId", result.submitterKeyId)
                                        }
                                        preferences.edit().putString(cacheKey, cached.toString()).apply()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(Modifier.weight(1f)) {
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
                                        when {
                                            result.ttmlLyrics?.let(::parseEnhancedTtml)?.any { line ->
                                                line.words.size > 1 || line.words.any { it.endMs > it.startMs }
                                            } == true -> Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = stringResource(R.string.lyrics_sync_word),
                                                tint = colors.primary,
                                                modifier = Modifier.size(19.dp)
                                            )
                                            result.isSynced -> Icon(
                                                imageVector = Icons.Rounded.Lyrics,
                                                contentDescription = stringResource(R.string.lyrics_sync_line),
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
                                result.durationSeconds?.let { duration ->
                                    Text(
                                        text = formatLyricsDuration(duration),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val current = selected!!
            val muxLines = remember(current.id, current.lrcmuxJson) {
                if (current.syncLevel == "word" || current.syncLevel == "line") {
                    current.lrcmuxJson?.let(::parseLrcMuxLines).orEmpty()
                } else emptyList()
            }
            val enhancedLines = remember(current.id, current.ttmlLyrics) {
                current.ttmlLyrics?.let(::parseEnhancedTtml).orEmpty()
            }
            val lrcLines = remember(current.id, current.syncedLyrics) {
                current.syncedLyrics?.let(::parseLrcLines).orEmpty()
            }
            Column(Modifier.fillMaxSize()) {
                var lyricsViewportHeightPx by remember(current.id) { mutableStateOf(0) }
                Box(
                    Modifier.weight(1f).fillMaxWidth()
                        .onSizeChanged { lyricsViewportHeightPx = it.height }
                ) {
                    when {
                        muxLines.isNotEmpty() -> {
                            val activeIndex = muxLines.indexOfLast { it.startMs <= positionMs }
                            val listState = rememberLazyListState()
                            LaunchedEffect(activeIndex) {
                                if (activeIndex >= 0) listState.animateScrollToItem((activeIndex - 2).coerceAtLeast(0))
                            }
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items(muxLines.size) { index ->
                                    val line = muxLines[index]
                                    val active = index == activeIndex
                                    val textSize by animateFloatAsState(
                                        targetValue = if (active) 30f else 25f,
                                        animationSpec = tween(280),
                                        label = "mux_lyric_size"
                                    )
                                    val content = if (line.words.isNotEmpty()) {
                                        buildMuxWordLine(line, positionMs, colors.primary, colors.onSurface.copy(alpha = 0.62f))
                                    } else {
                                        val nextStart = muxLines.getOrNull(index + 1)?.startMs ?: (line.startMs + 5000L)
                                        val progress = when {
                                            index < activeIndex -> 1f
                                            active && nextStart > line.startMs -> ((positionMs - line.startMs).toFloat() / (nextStart - line.startMs).toFloat()).coerceIn(0f, 1f)
                                            else -> 0f
                                        }
                                        buildVerticalHighlight(line.text, progress, colors.primary, colors.onSurface.copy(alpha = 0.62f))
                                    }
                                    Text(
                                        text = content,
                                        modifier = Modifier.fillMaxWidth().clickable { onSeekTo(line.startMs) }.padding(vertical = 3.dp),
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = textSize.sp,
                                            lineHeight = (textSize * 1.16f).sp
                                        )
                                    )
                                }
                            }
                        }
                        enhancedLines.isNotEmpty() -> {
                            val activeIndex = enhancedLines.indexOfLast { it.startMs <= positionMs }
                            val listState = rememberLazyListState()
                            var activeLineHeightPx by remember(activeIndex) { mutableStateOf(0) }
                            val density = LocalDensity.current
                            val viewportHeightPx = lyricsViewportHeightPx
                            val halfViewportHeight = with(density) { (viewportHeightPx / 2).toDp() }
                            val estimatedLineHeightPx = with(density) { 40.dp.roundToPx() }

                            LaunchedEffect(activeIndex, activeLineHeightPx, viewportHeightPx) {
                                if (activeIndex >= 0 && viewportHeightPx > 0) {
                                    val lineHeight = activeLineHeightPx.takeIf { it > 0 } ?: estimatedLineHeightPx
                                    val centerOffset = ((viewportHeightPx - lineHeight) / 2).coerceAtLeast(0)
                                    listState.animateScrollToItem(
                                        index = activeIndex + 1,
                                        scrollOffset = -centerOffset
                                    )
                                }
                            }

                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                item(key = "ttml_top_space") {
                                    Spacer(Modifier.height(halfViewportHeight))
                                }
                                items(enhancedLines.size, key = { "ttml_line_$it" }) { index ->
                                    val line = enhancedLines[index]
                                    val active = index == activeIndex
                                    val textSize by animateFloatAsState(
                                        targetValue = if (active) 30f else 25f,
                                        animationSpec = tween(280),
                                        label = "enhanced_lyric_size"
                                    )
                                    FlowRow(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSeekTo(line.startMs) }
                                            .padding(vertical = 3.dp)
                                            .onSizeChanged { if (active) activeLineHeightPx = it.height },
                                        horizontalArrangement = Arrangement.Start,
                                        verticalArrangement = Arrangement.Top
                                    ) {
                                        line.words.forEach { word ->
                                            val wordProgress = when {
                                                positionMs <= word.startMs -> 0f
                                                positionMs >= word.endMs -> 1f
                                                word.endMs <= word.startMs -> 1f
                                                else -> ((positionMs - word.startMs).toFloat() /
                                                    (word.endMs - word.startMs).toFloat()).coerceIn(0f, 1f)
                                            }
                                            Text(
                                                text = word.text,
                                                style = MaterialTheme.typography.headlineMedium.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = textSize.sp,
                                                    lineHeight = (textSize * 1.16f).sp,
                                                    brush = horizontalProgressBrush(
                                                        wordProgress,
                                                        colors.primary,
                                                        colors.onSurface.copy(alpha = 0.62f)
                                                    )
                                                )
                                            )
                                        }
                                    }
                                }
                                item(key = "ttml_bottom_space") {
                                    Spacer(Modifier.height(halfViewportHeight))
                                }
                            }
                        }
                        lrcLines.isNotEmpty() -> {
                            val activeIndex = lrcLines.indexOfLast { it.timeMs <= positionMs }
                            val listState = rememberLazyListState()
                            LaunchedEffect(activeIndex) {
                                if (activeIndex >= 0) {
                                    listState.animateScrollToItem((activeIndex - 2).coerceAtLeast(0))
                                }
                            }
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(lrcLines.size) { index ->
                                    val line = lrcLines[index]
                                    val active = index == activeIndex
                                    val nextTime = lrcLines.getOrNull(index + 1)?.timeMs
                                        ?: (line.timeMs + 5000L)
                                    val fill = when {
                                        index < activeIndex -> 1f
                                        active && nextTime > line.timeMs -> (
                                            (positionMs - line.timeMs).toFloat() /
                                                (nextTime - line.timeMs).toFloat()
                                            ).coerceIn(0f, 1f)
                                        else -> 0f
                                    }
                                    val textSize by animateFloatAsState(
                                        targetValue = if (active) 30f else 25f,
                                        animationSpec = tween(280),
                                        label = "lrc_lyric_size"
                                    )
                                    Text(
                                        text = buildVerticalHighlight(
                                            line.text,
                                            fill,
                                            colors.primary,
                                            colors.onSurface.copy(alpha = 0.62f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSeekTo(line.timeMs) }
                                            .padding(vertical = 3.dp),
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = textSize.sp,
                                            lineHeight = (textSize * 1.16f).sp
                                        )
                                    )
                                }
                            }
                        }
                        else -> Text(
                            text = lyricsText(current, context),
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(top = 16.dp),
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
                if (current.source == "Unison") {
                    Text(
                        text = stringResource(R.string.lyrics_from_unison),
                        modifier = Modifier.clickable {
                            uriHandler.openUri("https://unison.betterlyrics.org/song/${current.id}")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primary
                    )
                    current.submitterName?.let { submitter ->
                        Text(
                            text = stringResource(R.string.lyrics_submitted_by, submitter),
                            modifier = Modifier.clickable {
                                current.submitterKeyId?.let { key ->
                                    uriHandler.openUri("https://unison.betterlyrics.org/curator/$key")
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                } else {
                    Text(
                        text = stringResource(R.string.lyrics_source, current.source),
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun lyricsText(result: LyricsSearchResult, context: android.content.Context): String {
    result.syncedLyrics?.takeIf { it.isNotBlank() }?.let { return stripLrcTimestamps(it) }
    result.ttmlLyrics?.takeIf { it.isNotBlank() }?.let { return extractTtmlText(it, context) }
    result.plainLyrics?.takeIf { it.isNotBlank() }?.let { return it }
    return context.getString(R.string.lyrics_unavailable)
}

private fun stripLrcTimestamps(value: String): String =
    value.lineSequence().joinToString("\n") { line ->
        line.replace(Regex("^\\s*\\[(?:\\d{1,2}:)?\\d{1,2}:\\d{2}(?:[.:]\\d{1,3})?\\]"), "").trim()
    }

private fun extractTtmlText(value: String, context: android.content.Context): String {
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
        lines.joinToString("\n").ifBlank { context.getString(R.string.lyrics_unavailable) }
    }.getOrDefault(context.getString(R.string.lyrics_sync_read_failed))
}



private data class TimedLyricLine(val timeMs: Long, val text: String)
private data class EnhancedLyricWord(val text: String, val startMs: Long, val endMs: Long)
private data class EnhancedLyricLine(
    val startMs: Long,
    val endMs: Long,
    val words: List<EnhancedLyricWord>
)

private fun parseLrcLines(value: String): List<TimedLyricLine> {
    val offset = Regex("""(?im)^\[offset:([+-]?\d+)]""")
        .find(value)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 0L
    val timestampRegex = Regex("""\[(\d{1,2}):(\d{2})(?:[.:](\d{1,3}))?]""")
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
                TimedLyricLine(
                    ((minutes * 60 + seconds) * 1000 + fraction + offset).coerceAtLeast(0L),
                    text
                )
            }
        }
    }.sortedBy { it.timeMs }.toList()
}

private fun parseEnhancedTtml(value: String): List<EnhancedLyricLine> = runCatching {
    val parser = Xml.newPullParser()
    parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
    parser.setInput(value.reader())
    val lines = mutableListOf<EnhancedLyricLine>()
    var inLine = false
    var lineStart = 0L
    var lineEnd = 0L
    var lineText = StringBuilder()
    var words = mutableListOf<EnhancedLyricWord>()
    var activeWordStart: Long? = null
    var activeWordEnd = 0L
    var activeWordText = StringBuilder()

    fun attribute(localName: String): String? {
        for (index in 0 until parser.attributeCount) {
            if (parser.getAttributeName(index).substringAfter(':') == localName) {
                return parser.getAttributeValue(index)
            }
        }
        return null
    }

    fun finishWord() {
        val start = activeWordStart
        val text = activeWordText.toString()
        if (start != null && text.isNotBlank()) {
            words += EnhancedLyricWord(text, start, activeWordEnd.coerceAtLeast(start))
        }
        activeWordStart = null
        activeWordText = StringBuilder()
    }

    var event = parser.eventType
    while (event != XmlPullParser.END_DOCUMENT) {
        when (event) {
            XmlPullParser.START_TAG -> when (parser.name.substringAfter(':')) {
                "p" -> {
                    inLine = true
                    lineText = StringBuilder()
                    words = mutableListOf()
                    lineStart = parseTtmlTime(attribute("begin")) ?: 0L
                    val explicitEnd = parseTtmlTime(attribute("end"))
                    val duration = parseTtmlTime(attribute("dur"))
                    lineEnd = explicitEnd ?: if (duration != null) lineStart + duration else lineStart
                }
                "span" -> {
                    val begin = parseTtmlTime(attribute("begin"))
                    if (begin != null) {
                        finishWord()
                        activeWordStart = begin
                        activeWordEnd = parseTtmlTime(attribute("end"))
                            ?: parseTtmlTime(attribute("dur"))?.let { begin + it }
                            ?: begin
                    }
                }
            }
            XmlPullParser.TEXT, XmlPullParser.CDSECT -> if (inLine) {
                lineText.append(parser.text)
                if (activeWordStart != null) activeWordText.append(parser.text)
            }
            XmlPullParser.END_TAG -> when (parser.name.substringAfter(':')) {
                "span" -> finishWord()
                "p" -> {
                    finishWord()
                    val fullText = lineText.toString().replace(Regex("\\s+"), " ").trim()
                    if (fullText.isNotBlank()) {
                        if (words.isEmpty()) {
                            if (lineEnd <= lineStart) {
                                lines += EnhancedLyricLine(lineStart, lineStart, listOf(
                                    EnhancedLyricWord(fullText, lineStart, lineStart)
                                ))
                            } else {
                                lines += EnhancedLyricLine(lineStart, lineEnd, listOf(
                                    EnhancedLyricWord(fullText, lineStart, lineEnd)
                                ))
                            }
                        } else {
                            val timedText = words.joinToString("") { it.text }.replace(Regex("\\s+"), " ").trim()
                            if (timedText.isBlank()) {
                                lines += EnhancedLyricLine(lineStart, lineEnd, listOf(
                                    EnhancedLyricWord(fullText, lineStart, lineEnd)
                                ))
                            } else {
                                lines += EnhancedLyricLine(
                                    if (lineStart > 0L) lineStart else words.first().startMs,
                                    if (lineEnd > lineStart) lineEnd else words.last().endMs,
                                    words.toList()
                                )
                            }
                        }
                    }
                    inLine = false
                }
            }
        }
        event = parser.nextToken()
    }
    lines.sortedBy { it.startMs }
}.getOrDefault(emptyList())

private fun parseTtmlTime(value: String?): Long? {
    if (value.isNullOrBlank()) return null
    val time = value.trim().lowercase()
    val offsetMatch = Regex("^([+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+))(h|m|s|ms)$").matchEntire(time)
    if (offsetMatch != null) {
        val amount = offsetMatch.groupValues[1].toDoubleOrNull() ?: return null
        val multiplier = when (offsetMatch.groupValues[2]) {
            "h" -> 3_600_000.0
            "m" -> 60_000.0
            "s" -> 1_000.0
            "ms" -> 1.0
            else -> return null
        }
        return (amount * multiplier).toLong().coerceAtLeast(0L)
    }
    val parts = time.split(':')
    val values = parts.map { it.toDoubleOrNull() ?: return null }
    val seconds = when (values.size) {
        3 -> values[0] * 3600.0 + values[1] * 60.0 + values[2]
        2 -> values[0] * 60.0 + values[1]
        1 -> values[0]
        else -> return null
    }
    return (seconds * 1000.0).toLong().coerceAtLeast(0L)
}

private data class MuxLyricLine(
    val startMs: Long,
    val endMs: Long,
    val text: String,
    val words: List<EnhancedLyricWord>
)

private fun parseLrcMuxLines(value: String): List<MuxLyricLine> = runCatching {
    val json = JSONObject(value)
    val array = json.optJSONArray("lines") ?: return@runCatching emptyList()
    buildList {
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val text = item.optString("text").trim()
            if (text.isBlank()) continue
            val wordsJson = item.optJSONArray("words")
            val words = buildList {
                if (wordsJson != null) {
                    for (wordIndex in 0 until wordsJson.length()) {
                        val word = wordsJson.optJSONObject(wordIndex) ?: continue
                        val wordText = word.optString("text")
                        if (wordText.isNotBlank()) {
                            add(
                                EnhancedLyricWord(
                                    wordText,
                                    word.optLong("start").coerceAtLeast(0L),
                                    word.optLong("end").coerceAtLeast(word.optLong("start"))
                                )
                            )
                        }
                    }
                }
            }
            add(
                MuxLyricLine(
                    startMs = item.optLong("start").coerceAtLeast(0L),
                    endMs = item.optLong("end").coerceAtLeast(item.optLong("start")),
                    text = text,
                    words = words
                )
            )
        }
    }.sortedBy { it.startMs }
}.getOrDefault(emptyList())

private fun buildMuxWordLine(
    line: MuxLyricLine,
    positionMs: Long,
    activeColor: Color,
    inactiveColor: Color
) = buildAnnotatedString {
    line.words.forEach { word ->
        val progress = when {
            positionMs <= word.startMs -> 0f
            positionMs >= word.endMs -> 1f
            word.endMs <= word.startMs -> 1f
            else -> ((positionMs - word.startMs).toFloat() / (word.endMs - word.startMs).toFloat()).coerceIn(0f, 1f)
        }
        withStyle(SpanStyle(brush = verticalProgressBrush(progress, activeColor, inactiveColor))) {
            append(word.text)
        }
    }
}

private fun buildVerticalHighlight(
    text: String,
    progress: Float,
    activeColor: Color,
    inactiveColor: Color
) = buildAnnotatedString {
    withStyle(SpanStyle(brush = verticalProgressBrush(progress, activeColor, inactiveColor))) {
        append(text)
    }
}

private fun horizontalProgressBrush(progress: Float, activeColor: Color, inactiveColor: Color): Brush {
    val p = progress.coerceIn(0f, 1f)
    if (p <= 0f) return Brush.horizontalGradient(listOf(inactiveColor, inactiveColor))
    if (p >= 1f) return Brush.horizontalGradient(listOf(activeColor, activeColor))
    val edge = (p + 0.10f).coerceAtMost(1f)
    return Brush.horizontalGradient(
        colorStops = arrayOf(
            0f to activeColor,
            p to activeColor,
            edge to inactiveColor,
            1f to inactiveColor
        )
    )
}

private fun verticalProgressBrush(progress: Float, activeColor: Color, inactiveColor: Color): Brush {
    val p = progress.coerceIn(0f, 1f)
    if (p <= 0f) return Brush.verticalGradient(listOf(inactiveColor, inactiveColor))
    if (p >= 1f) return Brush.verticalGradient(listOf(activeColor, activeColor))
    val edge = (p + 0.10f).coerceAtMost(1f)
    return Brush.verticalGradient(
        colorStops = arrayOf(
            0f to activeColor,
            p to activeColor,
            edge to inactiveColor,
            1f to inactiveColor
        )
    )
}


private fun formatLyricsDuration(durationSeconds: Int): String {
    val minutes = durationSeconds / 60
    val seconds = durationSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
