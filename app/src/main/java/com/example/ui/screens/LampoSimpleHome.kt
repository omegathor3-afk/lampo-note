package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.encourage.ButterflyState
import com.example.encourage.EncourageEngine
import com.example.encourage.EncourageEvent
import com.example.encourage.LampPreferences
import com.example.ui.AppLanguage
import com.example.ui.LocalAppLanguage
import com.example.ui.components.LampoButterfly
import com.example.ui.components.WisdomCard
import com.example.ui.i18n.Digits
import com.example.ui.strings
import com.example.ui.theme.LocalAppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

/**
 * The words the home screen says that no other screen says. Kept here rather
 * than in the seven-file string table because they are this screen's own copy.
 */
private data class HomeCopy(
    val notesLabel: String,
    val writtenToday: String,
    val notYetToday: String,
    val caption: String
)

private fun homeCopy(lang: AppLanguage): HomeCopy = when (lang) {
    AppLanguage.ARABIC -> HomeCopy("نوتة", "كتبت النهاردة", "لسه مكتبتش", "صفحة واحدة في اليوم")
    AppLanguage.JAPANESE -> HomeCopy("ノート", "今日は書いた", "今日はまだ", "1日1ページ")
    AppLanguage.GERMAN -> HomeCopy("Notizen", "Heute geschrieben", "Heute noch nicht", "Eine Seite am Tag")
    AppLanguage.SPANISH -> HomeCopy("notas", "Escrito hoy", "Aún no hoy", "Una página al día")
    AppLanguage.FRENCH -> HomeCopy("notes", "Écrit aujourd'hui", "Pas encore", "Une page par jour")
    else -> HomeCopy("notes", "Written today", "Not yet today", "One page a day")
}

/**
 * The home screen, reduced to the thing it is for.
 *
 * A greeting, the line of the day, the lamp in the middle, and one way to start
 * writing. The lists, the filters, the depth card and the rest are one tap away
 * in the menu; nothing was deleted, only moved out of the first screen.
 *
 * The lamp is not a picture standing on a page. It breathes, it blinks, its
 * flame moves, and it answers a touch. A still character on the home screen is
 * furniture, and furniture does not bring anyone back.
 */
@Composable
fun LampoSimpleHome(
    languageCode: String,
    wroteToday: Boolean,
    streakDays: Int,
    notesCount: Int,
    onStartWriting: () -> Unit,
    onOpenHouse: () -> Unit,
    onEnableReminder: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val lang = remember(languageCode) {
        AppLanguage.values().firstOrNull { languageCode.lowercase().startsWith(it.code) } ?: AppLanguage.ENGLISH
    }
    val S = lang.strings()
    val C = homeCopy(lang)
    val appTheme = LocalAppTheme.current
    val hour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
    val greeting = if (hour in 5..16) S.homeGreetingMorning() else S.homeGreetingEvening()
    val today = remember(lang) {
        val locale = Locale.forLanguageTag(if (lang == AppLanguage.ARABIC) "ar-EG-u-nu-latn" else lang.code)
        SimpleDateFormat("EEEE d MMMM", locale).format(Date())
    }

    // The butterfly is not a fixture in a corner: it arrives for a moment when
    // something happened, plays, and leaves. One event per session, so the
    // reward keeps meaning something.
    var butterfly by remember { mutableStateOf(ButterflyState.NONE) }
    LaunchedEffect(notesCount, wroteToday, streakDays) {
        val event = when {
            wroteToday -> EncourageEvent.FIRST_NOTE_OF_DAY
            streakDays >= 2 -> EncourageEvent.STREAK_DAY
            else -> null
        } ?: return@LaunchedEffect
        if (EncourageEngine.hasSpoken(event)) return@LaunchedEffect
        EncourageEngine.markSpoken(event)
        val cue = EncourageEngine.butterfly(event)
        if (cue.state == ButterflyState.NONE) return@LaunchedEffect
        butterfly = cue.state
        // If the screen recomposes its way out of this effect mid-flight the
        // cancellation has to put the butterfly away too, or it stays there
        // forever with nothing left to dismiss it.
        try {
            delay(cue.holdMs.coerceAtLeast(1_400L))
        } finally {
            butterfly = ButterflyState.NONE
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to appTheme.backgroundColor,
                    0.55f to appTheme.surfaceColor,
                    1f to appTheme.backgroundColor
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))

            // Where the reader is: the day, then the greeting, and the way out
            // to everything else kept quiet at the edge of the row.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = today,
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = appTheme.textMutedColor,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = greeting,
                        style = androidx.compose.material3.MaterialTheme.typography.displaySmall,
                        color = appTheme.textPrimaryColor,
                        modifier = Modifier.testTag("txt_home_greeting")
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // What the app already knows, in the open: a home screen that shows
            // nothing about the writer's own work reads as an empty shell.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeStat(
                    value = Digits.of(streakDays, lang),
                    label = S.pulseStreak(),
                    tint = appTheme.accentColor,
                    modifier = Modifier.weight(1f)
                )
                HomeStat(
                    value = Digits.of(notesCount, lang),
                    label = C.notesLabel,
                    tint = appTheme.textPrimaryColor,
                    modifier = Modifier.weight(1f)
                )
                HomeStat(
                    value = if (wroteToday) "✓" else "—",
                    label = if (wroteToday) C.writtenToday else C.notYetToday,
                    tint = if (wroteToday) appTheme.primaryColor else appTheme.textMutedColor,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(16.dp))

            if (com.example.encourage.WisdomStore.supports(languageCode)) {
                WisdomCard(
                    languageCode = languageCode,
                    onOpenHouse = onOpenHouse,
                    compact = true
                )
            }

            // The character and its butterfly are one group, centred in the
            // space the page has left, so the air above and below it is the
            // same and the eye lands on the pair, not on a hole.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                // A pool of light under the character so it stands on the page
                // instead of floating in the middle of it.
                Canvas(Modifier.fillMaxSize()) {
                    val c = Offset(size.width * 0.5f, size.height * 0.46f)
                    val r = size.minDimension * 0.52f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                appTheme.primaryColor.copy(alpha = 0.10f),
                                Color.Transparent
                            ),
                            center = c,
                            radius = r
                        ),
                        radius = r,
                        center = c
                    )
                }
                // Pulled up and a size larger: the gap above the character was
                // reading as a hole rather than as air.
                // The art carries its own empty margins (the flame's air), so
                // the group is lifted to sit centred on what the eye sees.
                // The lamp and its butterfly are one scene: the butterfly
                // sits over the handle corner, not stacked above the art with
                // empty air between them.
                Box(
                    modifier = Modifier.offset(y = (-4).dp),
                    contentAlignment = Alignment.Center
                ) {
                    LampoLivingLamp(
                        size = 300.dp,
                        lit = true
                    )
                    val flare by androidx.compose.animation.core.animateFloatAsState(
                        targetValue = if (butterfly == ButterflyState.NONE) 1f else 1.12f,
                        animationSpec = tween(320),
                        label = "butterflyFlare"
                    )
                    // graphicsLayer translation is physical in both languages,
                    // so the butterfly stays over the handle (right) in Arabic
                    // and English alike. Alignment/offset would mirror in RTL
                    // while the lamp art itself does not.
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .graphicsLayer {
                                translationX = 86.dp.toPx()
                                translationY = (-58).dp.toPx()
                                scaleX = flare
                                scaleY = flare
                            }
                    ) {
                        if (butterfly == ButterflyState.NONE) {
                            Image(
                                painter = painterResource(id = R.drawable.lampo_butterfly_idle),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(76.dp)
                                    .testTag("lampo_butterfly")
                            )
                        } else {
                            LampoButterfly(state = butterfly, size = 76.dp)
                        }
                    }
                }
            }

            // The character's own mission, with what it is for and what it
            // hands over. It sits where the page was empty before, so the
            // space under the character carries something the writer can act on.
            // The mission is the day, not a lifetime counter: the butterfly
            // opens one note a day, so the bar closes today or not at all.
            // The lifetime total is already reported in the stat row above.
            val arabicUi = lang.code.startsWith("ar")
            MissionCard(
                title = if (arabicUi) "مهمة الفراشة" else "The butterfly's mission",
                roleLabel = if (arabicUi) "الدور" else "Role",
                roleText = if (arabicUi) "اكتب نوتة النهاردة وافتح الفراشة"
                else "Write today's note and open the butterfly",
                rewardLabel = if (arabicUi) "المكافأة" else "Reward",
                rewardText = if (arabicUi) "من غير إعلانات ٢٤ ساعة" else "24 hours ad-free",
                // A lone Arabic zero reads as a dot, so the state is a word.
                progressText = if (wroteToday) {
                    if (arabicUi) "النهاردة: ✓" else "Today: ✓"
                } else {
                    if (arabicUi) "النهاردة: لسه" else "Today: not yet"
                },
                statusColor = if (wroteToday) appTheme.primaryColor else appTheme.textMutedColor,
                fraction = if (wroteToday) 1f else 0f
            )

            Spacer(Modifier.height(14.dp))

            Surface(
                onClick = onStartWriting,
                shape = RoundedCornerShape(18.dp),
                color = appTheme.primaryColor,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_new_note_header")
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 15.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(com.example.ui.theme.InkOnAccent.copy(alpha = 0.14f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = com.example.ui.theme.InkOnAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = S.startWriting(),
                        style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
                        color = com.example.ui.theme.InkOnAccent
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = C.caption,
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                color = appTheme.textMutedColor.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            // A quiet way in for the one thing that brings anyone back
            // tomorrow: gone the moment it is switched on.
            val reminderOn by com.example.reminder.DailyReminder.enabled.collectAsState()
            if (!reminderOn) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (lang == AppLanguage.ARABIC) "فعّل تذكير يومي" else "Turn on a daily reminder",
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    color = appTheme.primaryColor.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onEnableReminder)
                        .testTag("btn_enable_reminder")
                )
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

/**
 * The mission of the character on screen: what it does for the writer and what
 * reaching the next milestone hands over. Two labelled lines and a bar, no
 * second screen to open.
 */
@Composable
private fun MissionCard(
    title: String,
    roleLabel: String,
    roleText: String,
    rewardLabel: String,
    rewardText: String,
    progressText: String,
    fraction: Float,
    statusColor: Color = Color.Unspecified,
    modifier: Modifier = Modifier
) {
    val appTheme = LocalAppTheme.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(appTheme.cardColor, RoundedCornerShape(18.dp))
            .border(1.dp, appTheme.cardBorderColor, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 13.dp)
            .testTag("card_mission")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(appTheme.accentColor, CircleShape)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                style = androidx.compose.material3.MaterialTheme.typography.titleSmall,
                color = appTheme.textPrimaryColor
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = progressText,
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                color = if (statusColor == Color.Unspecified) appTheme.accentColor else statusColor
            )
        }
        Spacer(Modifier.height(7.dp))
        MissionLine(label = roleLabel, value = roleText)
        Spacer(Modifier.height(4.dp))
        MissionLine(label = rewardLabel, value = rewardText)
        Spacer(Modifier.height(9.dp))
        // Thick enough to read as a progress track, not as a divider line.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(appTheme.cardBorderColor.copy(alpha = 0.30f), RoundedCornerShape(3.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .height(6.dp)
                    .background(appTheme.primaryColor, RoundedCornerShape(3.dp))
            )
        }
    }
}

@Composable
private fun MissionLine(label: String, value: String) {
    val appTheme = LocalAppTheme.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = appTheme.textMutedColor
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
            color = appTheme.textPrimaryColor,
            maxLines = 1
        )
    }
}

/** One fact about the writer's own work, held in its own quiet box. */
@Composable
private fun HomeStat(
    value: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val appTheme = LocalAppTheme.current
    Column(
        modifier = modifier
            .background(appTheme.cardColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .border(1.dp, appTheme.cardBorderColor.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = value,
            style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
            color = tint,
            maxLines = 1
        )
        Spacer(Modifier.height(1.dp))
        Text(
            text = label,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = appTheme.textMutedColor,
            maxLines = 1
        )
    }
}

/**
 * The lamp, alive: breathing, blinking every few seconds, a flame that moves,
 * and a touch that answers. Drawn from the two states of the same picture, so a
 * blink is the same face with its eyes closed, not a different drawing.
 */
@Composable
fun LampoLivingLamp(
    modifier: Modifier = Modifier,
    size: Dp = 210.dp,
    lit: Boolean = true
) {
    val context = LocalContext.current
    val view = LocalView.current
    LaunchedEffect(Unit) { LampPreferences.init(context) }
    val visible by LampPreferences.isVisible.collectAsState()
    if (!visible) return

    val scope = rememberCoroutineScope()
    val touch = remember { Animatable(0f) }
    var taps by remember { mutableStateOf(0) }

    val transition = rememberInfiniteTransition(label = "living_lamp")
    val breathe by transition.animateFloat(
        1f, 1.03f,
        infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathe"
    )
    val flame by transition.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(760, easing = LinearEasing), RepeatMode.Reverse),
        label = "flame"
    )
    val blink = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        // Three to four seconds, unevenly: an even rhythm reads as a metronome.
        while (true) {
            delay(Random.nextLong(2_900L, 4_200L))
            blink.animateTo(1f, tween(70))
            delay(60)
            blink.animateTo(0f, tween(130))
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .testTag("lampo_living_lamp")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                taps++
                view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
                scope.launch {
                    touch.snapTo(1f)
                    touch.animateTo(0f, tween(700, easing = FastOutSlowInEasing))
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // The flame's own light, moving with the flame. An unlit lamp has none:
        // the light is the reward, so it cannot be there before the writing is.
        if (lit) Canvas(Modifier.size(size)) {
            // The flame burns at the spout on the left of the art, so its
            // light belongs there too, not in the middle of the lid.
            val cx = this.size.width * (0.105f + 0.003f * flame)
            val cy = this.size.height * (0.55f - 0.008f * flame)
            val radius = this.size.width * (0.085f + 0.008f * flame)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFC973).copy(alpha = 0.20f + 0.12f * flame),
                        Color(0x00FFC973)
                    ),
                    center = Offset(cx, cy),
                    radius = radius
                ),
                radius = radius,
                center = Offset(cx, cy)
            )
        }
        Image(
            painter = painterResource(if (lit) R.drawable.lampo_lamp_happy else R.drawable.lampo_lamp_unlit),
            contentDescription = if (LocalAppLanguage.current == AppLanguage.ARABIC) {
                "الفانوس"
            } else {
                "The lamp"
            },
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = breathe + touch.value * 0.02f
                    scaleY = breathe + touch.value * 0.035f
                    rotationZ = kotlin.math.sin(touch.value * 9f) * touch.value * 3f
                }
        )
        if (lit) Image(
            painter = painterResource(R.drawable.lampo_lamp_blink),
            contentDescription = null,
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    alpha = blink.value
                    scaleX = breathe + touch.value * 0.02f
                    scaleY = breathe + touch.value * 0.035f
                    rotationZ = kotlin.math.sin(touch.value * 9f) * touch.value * 3f
                }
        )
    }
}

/** The one control the reduced home keeps: the menu, where everything else went. */
@Composable
fun SimpleHomeHeader(
    title: String,
    onOpenMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalAppTheme.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = theme.textPrimaryColor,
            style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onOpenMore,
            modifier = Modifier.testTag("btn_more")
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More",
                tint = theme.textMutedColor,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
