package com.example.ui.screens

import android.media.MediaPlayer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONObject

data class Song(val id: String, val title: String, val rawRes: Int, val asset: String)

object Songs {
    val all = listOf(
        Song("quiet-hours", "All the Quiet Hours", com.example.R.raw.all_the_quiet_hours, "quiet_hours_timings.json"),
        Song("long-way-home", "The Long Way Home", com.example.R.raw.the_long_way_home, "the_long_way_home.json"),
        Song("second-cup", "The Second Cup", com.example.R.raw.the_second_cup, "the_second_cup.json"),
        Song("house-keeps", "What the House Keeps", com.example.R.raw.what_the_house_keeps, "what_the_house_keeps.json")
    )
    fun byId(id: String): Song = all.firstOrNull { it.id == id } ?: all.first()
}

data class SungWord(val text: String, val startMs: Long, val endMs: Long)

data class SungLine(val words: List<SungWord>) {
    val startMs: Long get() = words.firstOrNull()?.startMs ?: 0L
    val endMs: Long get() = words.lastOrNull()?.endMs ?: 0L
    val text: String get() = words.joinToString(" ") { it.text }
}

fun loadSungLines(json: String): List<SungLine> {
    val root = JSONObject(json)
    val arr = root.optJSONArray("lines") ?: return emptyList()
    val out = ArrayList<SungLine>(arr.length())
    for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val words = ArrayList<SungWord>()
        val wa = o.optJSONArray("words")
        if (wa != null) {
            for (j in 0 until wa.length()) {
                val w = wa.optJSONArray(j) ?: continue
                val text = w.optString(0, "")
                if (text.isBlank()) continue
                words.add(
                    SungWord(
                        text = text,
                        startMs = (w.optDouble(1, 0.0) * 1000.0).toLong(),
                        endMs = (w.optDouble(2, 0.0) * 1000.0).toLong()
                    )
                )
            }
        }
        if (words.isNotEmpty()) out.add(SungLine(words))
    }
    return out
}

fun activeLine(lines: List<SungLine>, positionMs: Long): Int {
    if (lines.isEmpty()) return -1
    for (i in lines.indices) {
        if (positionMs >= lines[i].startMs && positionMs < lines[i].endMs) return i
    }
    var last = -1
    for (i in lines.indices) if (positionMs >= lines[i].startMs) last = i
    return last
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SongScreen(onBack: () -> Unit, song: Song = Songs.all.first()) {
    val context = LocalContext.current
    val lines = remember(song.id) {
        val json = runCatching {
            context.assets.open(song.asset).bufferedReader().use { it.readText() }
        }.getOrDefault("")
        loadSungLines(json)
    }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(0L) }
    val listState = rememberLazyListState()
    val active = activeLine(lines, positionMs)

    DisposableEffect(song.id) {
        val mp = MediaPlayer.create(context, song.rawRes)
        player = mp
        mp?.setOnCompletionListener { isPlaying = false }
        onDispose {
            runCatching { mp?.release() }
            player = null
        }
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            positionMs = runCatching { player?.currentPosition?.toLong() ?: 0L }.getOrDefault(0L)
            delay(60)
        }
    }

    LaunchedEffect(active) {
        if (active >= 0) {
            runCatching { listState.animateScrollToItem((active - 1).coerceAtLeast(0)) }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                listOf(Color(0xFF12151C), Color(0xFF0A0C11), Color(0xFF05060A))
            )
        )
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text("Back", color = Color(0xFF9CA3AF), fontSize = 13.sp)
                }
                Text(
                    song.title.uppercase(),
                    color = Color(0xFF5B6472),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(top = 140.dp, bottom = 160.dp)
            ) {
                itemsIndexed(lines) { index, line ->
                    val isActive = index == active
                    if (index < active - 1 || index > active + 1) return@itemsIndexed
                    val lineFade by animateFloatAsState(
                        targetValue = when {
                            isActive -> 1f
                            index == active + 1 -> 0.18f
                            else -> 0f
                        },
                        animationSpec = tween(durationMillis = 200),
                        label = "lineFade"
                    )
                    val drift by animateFloatAsState(
                        targetValue = if (isActive) 0f else -6f,
                        animationSpec = tween(durationMillis = 260),
                        label = "drift"
                    )
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = drift.dp)
                            .padding(vertical = if (isActive) 28.dp else 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(11.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        line.words.forEachIndexed { wi, word ->
                            // the next line previews only its first three words, or not at all
                            if (!isActive && (line.words.size < 3 || wi > 2)) return@forEachIndexed
                            val sung = positionMs >= word.startMs
                            val singing = positionMs >= word.startMs && positionMs < word.endMs
                            val color = when {
                                singing -> Color(0xFF7DD3FC)
                                sung && isActive -> Color(0xFFE8EDF5).copy(alpha = 0.72f)
                                isActive -> Color(0xFFE8EDF5).copy(alpha = 0.38f)
                                else -> Color(0xFFE8EDF5).copy(alpha = 0.13f * lineFade)
                            }
                            val breath by animateFloatAsState(
                                targetValue = if (singing) 1.04f else 1f,
                                animationSpec = tween(durationMillis = 220),
                                label = "breath"
                            )
                            Text(
                                modifier = Modifier.graphicsLayer {
                                    alpha = if (isActive) 1f else lineFade
                                    scaleX = breath
                                    scaleY = breath
                                },
                                text = word.text,
                                color = color,
                                fontSize = if (isActive) 40.sp else 21.sp,
                                lineHeight = if (isActive) 43.sp else 25.sp,
                                fontWeight = when {
                                    singing -> FontWeight.Bold
                                    isActive -> FontWeight.Medium
                                    else -> FontWeight.Normal
                                }
                            )
                        }
                    }
                }
            }
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 30.dp)
                    .size(52.dp)
                    .clip(CircleShape)
                    .semantics { contentDescription = if (isPlaying) "Pause" else "Play" }
                    .background(Color(0xFF7DD3FC).copy(alpha = if (pressed) 0.22f else 0.07f))
                    .clickable(interactionSource = interaction, indication = null) {
                        val mp = player ?: return@clickable
                        if (mp.isPlaying) {
                            mp.pause()
                            isPlaying = false
                        } else {
                            mp.start()
                            isPlaying = true
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (isPlaying) "II" else ">",
                    color = Color(0xFFAAB3C0),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
