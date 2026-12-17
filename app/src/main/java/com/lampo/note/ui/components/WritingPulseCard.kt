/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.lampo.note.encourage.GoalStore
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.ui.platform.testTag
import com.lampo.note.data.model.NoteEntity
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.strings
import com.lampo.note.ui.theme.LocalAppTheme
import java.util.Calendar

private data class PulseStats(
    val totalWords: Int,
    val streakDays: Int,
    val todayWords: Int,
    val last7: List<Int>
)

private fun dayKey(millis: Long): Long {
    val c = Calendar.getInstance()
    c.timeInMillis = millis
    c.set(Calendar.HOUR_OF_DAY, 0)
    c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    return c.timeInMillis / 86_400_000L
}

private fun computePulse(notes: List<NoteEntity>): PulseStats {
    var words = 0
    var todayWords = 0
    val todayKey = dayKey(System.currentTimeMillis())
    val activeDays = HashSet<Long>()
    val perDay = HashMap<Long, Int>()
    for (n in notes) {
        val text = n.content.trim()
        val wc = if (text.isNotEmpty()) text.split(Regex("\\s+")).size else 0
        words += wc
        if (dayKey(n.updatedAt) == todayKey) todayWords += wc
        val d = dayKey(n.updatedAt)
        activeDays.add(d)
        perDay[d] = (perDay[d] ?: 0) + 1
    }
    val today = dayKey(System.currentTimeMillis())
    var cursor = if (activeDays.contains(today)) today else today - 1
    var streak = 0
    while (activeDays.contains(cursor)) {
        streak++
        cursor--
    }
    val last7 = (6 downTo 0).map { perDay[today - it] ?: 0 }
    return PulseStats(words, streak, todayWords, last7)
}

@Composable
fun WritingPulseCard(notes: List<NoteEntity>, modifier: Modifier = Modifier) {
    val theme = LocalAppTheme.current
    val s = LocalAppLanguage.current.strings()
    val stats = remember(notes) { computePulse(notes) }
    val maxBar = (stats.last7.maxOrNull() ?: 0).coerceAtLeast(1)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = theme.cardColor),
        border = BorderStroke(1.dp, theme.cardBorderColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = s.pulseTitle(),
                color = theme.textPrimaryColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PulseStat(stats.streakDays.toString(), s.pulseStreak())
                PulseStat(stats.totalWords.toString(), s.pulseWords())
                PulseStat(notes.size.toString(), s.pulseNotes())
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    stats.last7.forEachIndexed { index, count ->
                        val fraction = if (count == 0) 0.12f else 0.25f + 0.75f * (count.toFloat() / maxBar)
                        Box(
                            modifier = Modifier
                                .width(7.dp)
                                .height((34f * fraction).dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (count == 0) theme.cardBorderColor
                                    else if (index == 6) theme.primaryColor
                                    else theme.primaryColor.copy(alpha = 0.55f)
                                )
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            val goal by GoalStore.goal.collectAsState()
            val progress = (stats.todayWords.toFloat() / goal).coerceIn(0f, 1f)
            Text(
                text = s.pulseGoalLabel(stats.todayWords, goal),
                color = theme.textMutedColor,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(theme.cardBorderColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(theme.primaryColor)
                )
            }
        }
    }
}

@Composable
private fun PulseStat(value: String, label: String) {
    val theme = LocalAppTheme.current
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = value,
            color = theme.primaryColor,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = theme.textMutedColor,
            fontSize = 10.sp
        )
    }
}

@Composable
fun RevisitNoteCard(notes: List<NoteEntity>, onOpen: (NoteEntity) -> Unit, modifier: Modifier = Modifier) {
    val theme = LocalAppTheme.current
    val s = LocalAppLanguage.current.strings()
    val cutoff = System.currentTimeMillis() - 7L * 86_400_000L
    val candidate = remember(notes) {
        notes.filter { !it.isLocked && it.content.isNotBlank() && it.updatedAt < cutoff }
            .minByOrNull { it.updatedAt }
    } ?: return
    val days = ((System.currentTimeMillis() - candidate.updatedAt) / 86_400_000L).toInt()
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = theme.cardColor),
        border = BorderStroke(1.dp, theme.cardBorderColor),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpen(candidate) }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = s.revisitTitle(days),
                color = theme.textMutedColor,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = candidate.title.ifBlank { candidate.content.trim().take(40) },
                color = theme.primaryColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Compact, playful version of the pulse card for the top of the home list:
 * the streak is the fun element and the daily goal reads as a small quest.
 * The full dashboard (total words, notes, last-7-days bars) stays one tap away.
 */
@Composable
fun QuestStreakCard(
    notes: List<NoteEntity>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalAppTheme.current
    val s = LocalAppLanguage.current.strings()
    val stats = remember(notes) { computePulse(notes) }
    val goal by GoalStore.goal.collectAsState()
    val progress = (stats.todayWords.toFloat() / goal).coerceIn(0f, 1f)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = theme.cardColor),
        border = BorderStroke(1.dp, theme.cardBorderColor),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("card_streak_quest")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.LocalFireDepartment,
                contentDescription = null,
                tint = theme.primaryColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${stats.streakDays} ${s.pulseStreak()}",
                    color = theme.textPrimaryColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(5.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(theme.cardBorderColor)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(theme.primaryColor)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = s.pulseGoalLabel(stats.todayWords, goal),
                    color = theme.textMutedColor,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = theme.textMutedColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
