/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.dialogs

import com.lampo.note.ui.i18n.digits
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lampo.note.data.model.NoteEntity
import com.lampo.note.ui.LocalAppLanguage
import com.lampo.note.ui.theme.LocalAppTheme
import java.util.Calendar

/** What the cabinet counts. Everything comes from the notes the user already has. */
data class CabinetStats(
    val notes: Int,
    val words: Int,
    val streakDays: Int,
    val activeDays: Int,
    val longestNoteWords: Int,
    val nightNotes: Int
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

private fun hourOf(millis: Long): Int {
    val c = Calendar.getInstance()
    c.timeInMillis = millis
    return c.get(Calendar.HOUR_OF_DAY)
}

fun cabinetStats(
    notes: List<NoteEntity>,
    typedWordsOf: (Long) -> Int = { 0 }
): CabinetStats {
    var words = 0
    var longest = 0
    var night = 0
    val days = HashSet<Long>()
    for (n in notes) {
        // الكلمات من العدّاد اللي بيتغذى من الكتابة بالإيد بس — مش من محتوى النص،
        // عشان اللصق مايفتحش إنجازات.
        val wc = typedWordsOf(n.id)
        words += wc
        if (wc > longest) longest = wc
        val h = hourOf(n.createdAt)
        if (h >= 22 || h < 5) night++
        days.add(dayKey(n.updatedAt))
    }
    val today = dayKey(System.currentTimeMillis())
    var cursor = if (days.contains(today)) today else today - 1
    var streak = 0
    while (days.contains(cursor)) {
        streak++
        cursor--
    }
    return CabinetStats(
        notes = notes.size,
        words = words,
        streakDays = streak,
        activeDays = days.size,
        longestNoteWords = longest,
        nightNotes = night
    )
}

private class Badge(
    val id: String,
    val mark: String,
    val target: Int,
    val value: (CabinetStats) -> Int,
    val title: (Boolean) -> String,
    val line: (Boolean) -> String
)

private fun badges(): List<Badge> = listOf(
    Badge(
        id = "first_note", mark = "✍️", target = 1,
        value = { it.notes },
        title = { ar -> if (ar) "أول سطر" else "First line" },
        line = { ar -> if (ar) "اكتب أول ملاحظة" else "Write your first note" }
    ),
    Badge(
        id = "notes_10", mark = "📒", target = 10,
        value = { it.notes },
        title = { ar -> if (ar) "عشرة دفاتر" else "Ten notebooks" },
        line = { ar -> if (ar) "١٠ ملاحظات" else "10 notes" }
    ),
    Badge(
        id = "notes_50", mark = "📚", target = 50,
        value = { it.notes },
        title = { ar -> if (ar) "خمسين" else "Fifty" },
        line = { ar -> if (ar) "٥٠ ملاحظة" else "50 notes" }
    ),
    Badge(
        id = "words_1000", mark = "🪶", target = 1000,
        value = { it.words },
        title = { ar -> if (ar) "ألف كلمة" else "A thousand words" },
        line = { ar -> if (ar) "١٠٠٠ كلمة مكتوبة" else "1000 words written" }
    ),
    Badge(
        id = "words_10000", mark = "🌊", target = 10000,
        value = { it.words },
        title = { ar -> if (ar) "عشرة آلاف" else "Ten thousand" },
        line = { ar -> if (ar) "١٠٠٠٠ كلمة مكتوبة" else "10000 words written" }
    ),
    Badge(
        id = "streak_3", mark = "🔥", target = 3,
        value = { it.streakDays },
        title = { ar -> if (ar) "ثلاثة أيام" else "Three days" },
        line = { ar -> if (ar) "٣ أيام متتالية" else "3 days in a row" }
    ),
    Badge(
        id = "streak_7", mark = "🐋", target = 7,
        value = { it.streakDays },
        title = { ar -> if (ar) "أسبوع كامل" else "A full week" },
        line = { ar -> if (ar) "٧ أيام متتالية" else "7 days in a row" }
    ),
    Badge(
        id = "days_30", mark = "⭐", target = 30,
        value = { it.activeDays },
        title = { ar -> if (ar) "ثلاثين يوم" else "Thirty days" },
        line = { ar -> if (ar) "٣٠ يوم كتابة" else "30 days of writing" }
    ),
    Badge(
        id = "long_note", mark = "📜", target = 500,
        value = { it.longestNoteWords },
        title = { ar -> if (ar) "ملاحظة طويلة" else "A long note" },
        line = { ar -> if (ar) "ملاحظة من ٥٠٠ كلمة" else "One note of 500 words" }
    ),
    Badge(
        id = "night", mark = "🌙", target = 1,
        value = { it.nightNotes },
        title = { ar -> if (ar) "كاتب الليل" else "Night writer" },
        line = { ar -> if (ar) "اكتب بعد العاشرة مساءً" else "Write after 10 pm" }
    )
)

@Composable
fun AchievementCabinet(
    notes: List<NoteEntity>,
    onDismiss: () -> Unit,
    onNewNote: () -> Unit,
    typedWordsOf: (Long) -> Int = { com.lampo.note.encourage.PasteGuard.wordsForNote(it) }
) {
    val theme = LocalAppTheme.current
    val lang = LocalAppLanguage.current
    val ar = lang.code == "ar"
    val stats = remember(notes) { cabinetStats(notes, typedWordsOf) }
    val list = remember { badges() }
    val earned = list.count { it.value(stats) >= it.target }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = theme.backgroundColor,
            modifier = Modifier
                .fillMaxSize()
                .testTag("achievement_cabinet")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (ar) "خزانة الإنجازات" else "Achievements",
                        color = theme.textPrimaryColor,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (ar) "إغلاق" else "Close",
                        color = theme.primaryColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .testTag("btn_achievements_close")
                            .padding(6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(theme.cardColor)
                            .clickable { onDismiss() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (ar) digits("\u200E$earned من ${list.size} إنجازات", true) else "$earned of ${list.size} unlocked",
                    color = theme.textMutedColor,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
                if (earned == 0) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = theme.cardColor,
                        border = BorderStroke(1.dp, theme.primaryColor.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 18.dp, top = 12.dp)
                            .testTag("empty_achievements_hint")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (ar) "أول شارة على بعد ملاحظة واحدة"
                                else "One note away from your first badge",
                                color = theme.textPrimaryColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (ar) "اكتب أول ملاحظة" else "Write your first note",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .testTag("btn_achievements_new_note")
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(theme.primaryColor)
                                    .clickable { onNewNote() }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 22.dp)
                ) {

                val rows = list.chunked(2)
                for (pair in rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (b in pair) {
                            BadgeCard(b, stats, ar, theme, Modifier.weight(1f))
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (ar) "الأرقام دي بتتحسب من ملاحظاتك على الجهاز، ومفيش حاجة بتطلع منه."
                    else "These numbers are counted from your notes on this device. Nothing leaves it.",
                    color = theme.textMutedColor,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                }
            }
        }
    }
}

@Composable
fun AchievementStrip(
    notes: List<NoteEntity>,
    onClick: () -> Unit,
    typedWordsOf: (Long) -> Int = { com.lampo.note.encourage.PasteGuard.wordsForNote(it) }
) {
    val theme = LocalAppTheme.current
    val ar = LocalAppLanguage.current.code == "ar"
    val stats = remember(notes) { cabinetStats(notes, typedWordsOf) }
    val list = remember { badges() }
    val earned = list.count { it.value(stats) >= it.target }
    val next = list.firstOrNull { it.value(stats) < it.target }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = theme.cardColor,
        border = BorderStroke(1.dp, theme.cardBorderColor),
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("strip_achievements")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "🏅", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (ar) "خزانة الإنجازات" else "Achievements",
                    color = theme.textPrimaryColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (next == null) {
                        if (ar) "كل الأوسمة مفتوحة" else "Every badge unlocked"
                    } else {
                        val left = next.target - next.value(stats)
                        if (ar) digits("$earned مفتوح · فاضل $left على «${next.title(true)}»", true)
                        else "$earned unlocked · $left to go for ${next.title(false)}"
                    },
                    color = theme.textMutedColor,
                    fontSize = 11.sp
                )
            }
            Text(
                text = digits("$earned من ${list.size}", ar),
                color = theme.primaryColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun BadgeCard(
    b: Badge,
    stats: CabinetStats,
    ar: Boolean,
    theme: com.lampo.note.ui.theme.AppTheme,
    modifier: Modifier = Modifier
) {
    val got = b.value(stats)
    val done = got >= b.target
    val shown = if (got > b.target) b.target else got
    val fraction = (shown.toFloat() / b.target.toFloat()).coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = theme.cardColor,
        border = BorderStroke(1.dp, if (done) theme.primaryColor else theme.cardBorderColor),
        modifier = modifier.testTag("ach_${b.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = b.mark, fontSize = 20.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = b.title(ar),
                    color = if (done) theme.textPrimaryColor else theme.textMutedColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = b.line(ar),
                color = theme.textMutedColor,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 2,
                softWrap = true,
                overflow = TextOverflow.Clip,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(theme.cardBorderColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (done) theme.primaryColor else theme.textMutedColor)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (done) {
                    if (ar) "خلصت" else "Unlocked"
                } else {
                    digits("$shown من ${b.target}", ar)
                },
                color = if (done) theme.primaryColor else theme.textMutedColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
