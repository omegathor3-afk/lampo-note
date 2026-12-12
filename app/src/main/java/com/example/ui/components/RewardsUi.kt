package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.encourage.Achievement
import com.example.encourage.Reward
import com.example.encourage.Rewards
import com.example.encourage.TypingStore
import com.example.ui.theme.LocalAppTheme
import kotlinx.coroutines.delay

/**
 * The part of the reward feature the reader actually meets.
 *
 * Three things, in the order they happen: a card when something opens (naming
 * it, saying it is free for a day, and how much of the day is left), a quiet
 * countdown while it is open, and one notice when it closes that names the
 * prize and the exact way back. Nothing here decides anything; the ledger in
 * Rewards does, and this only says what it said.
 */
@Composable
fun RewardHost(
    languageCode: String,
    counts: Rewards.Counts,
    modifier: Modifier = Modifier
) {
    val arabic = languageCode.lowercase().startsWith("ar")
    val context = LocalContext.current
    val appTheme = LocalAppTheme.current

    var announced by remember { mutableStateOf<Achievement?>(null) }
    var closedText by remember { mutableStateOf<String?>(null) }
    var adFreeLeft by remember { mutableLongStateOf(0L) }
    var aiLeft by remember { mutableLongStateOf(0L) }

    // Awarding runs once per change in the counts, never on every recomposition.
    LaunchedEffect(counts) {
        val fresh = Rewards.evaluate(context, counts)
        if (fresh.isNotEmpty()) announced = fresh.last()
        // A timed prize was just handed over, so it is spent from today's budget.
        val timedPaid = fresh.count { it.reward.timed }
        if (timedPaid > 0) {
            TypingStore.addGrants(context, System.currentTimeMillis() / 86_400_000L, timedPaid)
        }
        val state = Rewards.read(context)
        closedText = Rewards.closingNotice(state, arabic)
        adFreeLeft = Rewards.remaining(state.adFreeUntil)
        aiLeft = Rewards.remaining(state.aiUntil)
    }

    // The countdown has to move on its own, so it re-reads the ledger each minute.
    LaunchedEffect(adFreeLeft > 0L, aiLeft > 0L) {
        while (adFreeLeft > 0L || aiLeft > 0L) {
            delay(60_000L)
            val state = Rewards.read(context)
            adFreeLeft = Rewards.remaining(state.adFreeUntil)
            aiLeft = Rewards.remaining(state.aiUntil)
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        announced?.let { achievement ->
            val reward = achievement.reward
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(appTheme.primaryColor.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
                    .border(1.dp, appTheme.primaryColor.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = if (arabic) "إنجاز: ${achievement.arabic}" else "Achievement: ${achievement.english}",
                    color = appTheme.accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (reward.timed) {
                        if (arabic) {
                            "فتحنا لك ${reward.arabic} مجانًا ٢٤ ساعة. المتبقي ${hoursText(adFreeLeft, aiLeft, reward, arabic)}."
                        } else {
                            "${reward.name(false)} is free for 24 hours. ${hoursText(adFreeLeft, aiLeft, reward, arabic)} left."
                        }
                    } else {
                        if (arabic) "فتحنا لك ${reward.arabic}." else "${reward.name(false)} is unlocked."
                    },
                    color = appTheme.textPrimaryColor,
                    fontSize = 15.sp,
                    lineHeight = 23.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (arabic) "حسنًا" else "Got it",
                    color = appTheme.textMutedColor,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { announced = null }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        closedText?.let { text ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(appTheme.cardColor.copy(alpha = 0.92f), RoundedCornerShape(18.dp))
                    .border(1.dp, appTheme.cardBorderColor, RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = text,
                    color = appTheme.textPrimaryColor,
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (arabic) "حسنًا" else "Got it",
                    color = appTheme.textMutedColor,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable {
                        Rewards.acknowledgeClosed(context)
                        closedText = null
                    }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (adFreeLeft > 0L || aiLeft > 0L) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(appTheme.cardColor.copy(alpha = 0.80f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val parts = ArrayList<String>()
                if (adFreeLeft > 0L) {
                    parts.add(
                        if (arabic) "من غير إعلانات: ${clock(adFreeLeft, arabic)}"
                        else "No ads: ${clock(adFreeLeft, arabic)}"
                    )
                }
                if (aiLeft > 0L) {
                    parts.add(
                        if (arabic) "المساعد: ${clock(aiLeft, arabic)}"
                        else "Assistant: ${clock(aiLeft, arabic)}"
                    )
                }
                Text(
                    text = parts.joinToString("   "),
                    color = appTheme.textMutedColor,
                    fontSize = 11.sp
                )
            }
        }
    }
}

/** "23h 05m" / "٢٣ ساعة و٥ دقائق" without inventing precision it does not have. */
private fun clock(millis: Long, arabic: Boolean): String {
    val minutes = millis / 60_000L
    val hours = minutes / 60L
    val rest = minutes % 60L
    return if (arabic) {
        if (hours > 0L) "$hours ساعة و$rest دقيقة" else "$rest دقيقة"
    } else {
        if (hours > 0L) String.format("%dh %02dm", hours, rest) else String.format("%dm", rest)
    }
}

private fun hoursText(adFreeLeft: Long, aiLeft: Long, reward: Reward, arabic: Boolean): String {
    val left = if (reward == Reward.AI) aiLeft else adFreeLeft
    return clock(left, arabic)
}
