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
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material.icons.filled.Notifications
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
import androidx.compose.ui.draw.alpha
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
import com.example.encourage.Rewards
import com.example.ui.AppLanguage
import com.example.ui.LocalAppLanguage
import com.example.ui.components.Companion
import com.example.ui.components.LampoButterfly
import com.example.ui.components.LampoHomeMascot
import com.example.ui.components.LampoMascot
import com.example.ui.components.RewardHost
import com.example.ui.components.WisdomCard
import com.example.ui.components.companionCurrent
import com.example.ui.components.companionProgress
import com.example.ui.i18n.Counts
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
    val todayLabel: (Int) -> String,
    val caption: String,
    /** The word after the note count, in the form that count takes. */
    val notesLabel: (Int) -> String,
    /** The word after the streak count, in the form that count takes. */
    val streakLabel: (Int) -> String
)

private fun homeCopy(lang: AppLanguage): HomeCopy = when (lang) {
    AppLanguage.ARABIC -> HomeCopy(
        todayLabel = { Counts.notesToday(it) },
        caption = "صفحة واحدة في اليوم",
        notesLabel = { Counts.notes(it) },
        streakLabel = { Counts.streakDays(it) }
    )
    AppLanguage.JAPANESE -> HomeCopy({ "今日のノート" }, "1日1ページ", { "ノート" }, { "$it 日" })
    AppLanguage.GERMAN -> HomeCopy(
        { "Heute" }, "Eine Seite am Tag",
        { if (it == 1) "Notiz" else "Notizen" }, { if (it == 1) "Tag" else "Tage" }
    )
    AppLanguage.SPANISH -> HomeCopy(
        { "hoy" }, "Una página al día",
        { if (it == 1) "nota" else "notas" }, { if (it == 1) "día" else "días" }
    )
    AppLanguage.FRENCH -> HomeCopy(
        { "aujourd'hui" }, "Une page par jour",
        { if (it == 1) "note" else "notes" }, { if (it == 1) "jour" else "jours" }
    )
    else -> HomeCopy(
        { "today" }, "One page a day",
        { if (it == 1) "note" else "notes" }, { if (it == 1) "day" else "days" }
    )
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
    notesToday: Int = 0,
    handTypedNotes: Int,
    rewardCounts: Rewards.Counts,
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
    val arabicUi = lang.code.startsWith("ar")
    val context = LocalContext.current
    LaunchedEffect(Unit) { LampPreferences.init(context) }
    val companionVisible by LampPreferences.isVisible.collectAsState()
    // The companion on the page: the newest arrival, unless the writer picked
    // one of the six from the row underneath.
    var chosen by remember { mutableStateOf<Companion?>(null) }
    val shown = chosen ?: companionCurrent(handTypedNotes)
    val hour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
    val greeting = if (hour in 5..16) S.homeGreetingMorning() else S.homeGreetingEvening()
    val today = remember(lang) {
        val locale = Locale.forLanguageTag(if (lang == AppLanguage.ARABIC) "ar-EG" else lang.code)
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
        // The page scrolls; the way in does not. A note app whose only door sits
        // below the fold asks the writer to hunt for it, so the button and its
        // caption are pinned under the scroll area and stay where they were.
        Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(6.dp))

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

            Spacer(Modifier.height(10.dp))

            // What the app already knows, in the open: a home screen that shows
            // nothing about the writer's own work reads as an empty shell.
            // Three cards that all say nothing is three ways of saying one
            // thing, and they cost the screen a fifth of its height. While the
            // writer has no notes at all they collapse into one quiet line;
            // the moment any number exists they come back exactly as they were.
            val nothingYet = streakDays == 0 && notesCount == 0 && notesToday == 0
            if (nothingYet) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .background(appTheme.cardColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                        .border(1.dp, appTheme.cardBorderColor.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp)
                        .testTag("row_stats_empty"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (arabicUi) "لا توجد ملاحظة بعد — أول ملاحظة تبدأ العدّاد"
                        else "No note yet — the first one starts the count",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = appTheme.textMutedColor,
                        maxLines = 1
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Latin digits everywhere on this page. The Arabic zero ٠ is a
                    // single dot: in a large card it reads as an empty box, and a
                    // number nobody can see is worse than a number in the "wrong"
                    // script. The date line uses the same Latin digits.
                    HomeStat(
                        value = if (streakDays == 0) "\u2014" else Digits.of(streakDays, lang),
                        label = C.streakLabel(streakDays),
                        tint = appTheme.textPrimaryColor,
                        modifier = Modifier.weight(1f)
                    )
                    HomeStat(
                        value = if (notesCount == 0) "\u2014" else Digits.of(notesCount, lang),
                        label = C.notesLabel(notesCount),
                        tint = appTheme.textPrimaryColor,
                        modifier = Modifier.weight(1f)
                    )
                    HomeStat(
                        value = if (notesToday == 0) "\u2014" else Digits.of(notesToday, lang),
                        label = C.todayLabel(notesToday),
                        tint = appTheme.textPrimaryColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Whatever just opened is said on the screen the writer lands on.
            // It draws nothing at all when there is nothing new.
            RewardHost(languageCode = languageCode, counts = rewardCounts)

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
            // The character keeps its size no matter how much text the page
            // carries: the box used to take whatever height was left over, so
            // every line added below it shrank the companion. The page scrolls
            // instead, and the companion stays the size it was drawn.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp),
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
                    if (companionVisible) {
                        LampoHomeMascot(
                            size = 232.dp,
                            kind = shown.kind,
                            description = shown.name(arabicUi)
                        )
                    }
                    val flare by androidx.compose.animation.core.animateFloatAsState(
                        targetValue = if (butterfly == ButterflyState.NONE) 1f else 1.12f,
                        animationSpec = tween(320),
                        label = "butterflyFlare"
                    )
                    // graphicsLayer translation is physical in both languages,
                    // so the butterfly stays over the handle (right) in Arabic
                    // and English alike. Alignment/offset would mirror in RTL
                    // while the lamp art itself does not.
                    // Pinned to the character's own corner rather than moved by
                    // a fixed offset: the offset was measured for the old lamp
                    // and landed on the wisdom card once the companion changed.
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 6.dp, end = 6.dp)
                            .graphicsLayer {
                                scaleX = flare
                                scaleY = flare
                            }
                    ) {
                        // The butterfly is not decoration. It has one job: it
                        // arrives when something happened (the first note of the
                        // day, a streak) and leaves again. An idle butterfly
                        // standing there all day is a picture nobody can name.
                        if (butterfly != ButterflyState.NONE) {
                            LampoButterfly(state = butterfly, size = 76.dp)
                        }
                    }
                }
            }

            // The six companions, all of them on the page: who is here, who is
            // still to come, and whose mission the card below is describing.
            if (companionVisible) {
                CompanionRow(
                    handTypedNotes = handTypedNotes,
                    selected = shown,
                    arabic = arabicUi,
                    onSelect = { chosen = it },
                    modifier = Modifier.padding(top = 4.dp)
                )
                Spacer(Modifier.height(4.dp))
            }

            // The companion's own mission: what it does for the writer, what
            // brings it, and how far that is. Every number here is read from the
            // typing ledger, so the bar only moves for writing done by hand.
            val joined = shown.joined(handTypedNotes)
            val next = com.example.ui.components.companionNext(handTypedNotes)
            MissionCard(
                title = if (arabicUi) "مهمة ${shown.ar}" else "${shown.en}'s mission",
                roleLabel = if (arabicUi) "الدور" else "Role",
                roleText = shown.role(arabicUi),
                missionLabel = if (arabicUi) "ما تفعله" else "To do",
                missionText = shown.mission(arabicUi),
                rewardLabel = if (arabicUi) "ما تحصل عليه" else "You get",
                // Why this one is here, and who is next: the two questions a
                // row of faces raises and never answers on its own.
                rewardText = run {
                    // Written as a sentence, not a number and a dot. A lone zero
                    // or a "·" between two Arabic phrases reads as a full stop in
                    // the middle of the line, so the words carry the meaning and
                    // the numbers only appear where they are part of a phrase.
                    val nextAt = when {
                        next == null -> null
                        next.unlockAt <= 1 -> "أول ملاحظة"
                        else -> "${Digits.of(next.unlockAt, lang)} ملاحظات"
                    }
                    if (joined) {
                        when {
                            next == null -> if (arabicUi) "الستة كلهم معك" else "all six are home"
                            // The label above this line is "what you get", so the
                            // line says the reward and nothing else: how the
                            // companion arrived is already told by the card's
                            // progress and by the row of faces above it.
                            arabicUi -> "${next!!.ar} عند $nextAt"
                            else -> "${next!!.en} at $nextAt"
                        }
                    } else if (arabicUi) {
                        "${shown.ar} يأتي عند $nextAt"
                    } else {
                        "${shown.en} joins at $nextAt"
                    }
                },
                // The bar always points at something not reached yet. For a
                // companion that is already here, that is the next one, not its
                // own finished threshold: a full bar next to a mission nobody
                // has started reads as "done" and says nothing.
                progressText = run {
                    val target = if (joined) next?.unlockAt ?: 0 else shown.unlockAt
                    if (target <= 0) {
                        if (arabicUi) "معك" else "Joined"
                    } else if (handTypedNotes <= 0) {
                        // A lone Arabic-Indic zero at label size reads as a bullet
                        // dot, not a number: at the start the count is said in
                        // words instead, and numbers appear once there is one.
                        if (arabicUi) "لم تبدأ بعد" else "not started"
                    } else {
                        // A slash between two Arabic numbers reads either way
                        // round depending on the bidi run, so the two numbers are
                        // joined with a word: "١ من ٣" can only be read one way.
                        "${Digits.of(handTypedNotes, lang)} من ${Digits.of(target, lang)}"
                    }
                },
                countingNote = if (arabicUi) {
                    "العدّاد يحسب الملاحظات التي كتبتها بيدك فقط"
                } else {
                    "The count is hand-typed notes only"
                },
                statusColor = if (joined) appTheme.primaryColor else appTheme.textMutedColor,
                fraction = when {
                    !joined -> companionProgress(shown, handTypedNotes)
                    next != null && next.unlockAt > 0 ->
                        (handTypedNotes.toFloat() / next.unlockAt.toFloat()).coerceIn(0f, 1f)
                    else -> 1f
                }
            )


        }
        // The page is cut where the pinned button begins. A short fade of the
        // page's own background makes that edge read as "there is more below"
        // instead of a card sliced in half.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
                .background(
                    Brush.verticalGradient(
                        0f to appTheme.backgroundColor.copy(alpha = 0f),
                        1f to appTheme.backgroundColor
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))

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
                Spacer(Modifier.height(8.dp))
                // The way back in for anyone who wants to write tomorrow. It used to be a small
                // coloured line of text, easy to read as a caption and miss as a button; it is a
                // quiet pill now: still understated next to "Start writing", clearly a control.
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, appTheme.primaryColor.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .clickable(onClick = onEnableReminder)
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                        .testTag("btn_enable_reminder"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = appTheme.primaryColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = if (lang == AppLanguage.ARABIC) "فعّل تذكيرًا يوميًا" else "Turn on a daily reminder",
                        style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                        color = appTheme.primaryColor
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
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
    missionLabel: String,
    missionText: String,
    rewardLabel: String,
    rewardText: String,
    progressText: String,
    /** What the progress counts, said in the card so the number cannot be misread. */
    countingNote: String,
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
            .padding(horizontal = 16.dp, vertical = 6.dp)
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
        Spacer(Modifier.height(6.dp))
        MissionLine(label = roleLabel, value = roleText)
        Spacer(Modifier.height(3.dp))
        MissionLine(label = missionLabel, value = missionText)
        Spacer(Modifier.height(3.dp))
        MissionLine(label = rewardLabel, value = rewardText)
        Spacer(Modifier.height(7.dp))
        // Thick enough to read as a progress track, not as a divider line.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(appTheme.textPrimaryColor.copy(alpha = 0.16f), RoundedCornerShape(3.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .height(6.dp)
                    .background(appTheme.primaryColor, RoundedCornerShape(3.dp))
            )
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = countingNote,
            color = appTheme.textMutedColor,
            fontSize = 10.sp,
            modifier = Modifier.testTag("txt_mission_counts")
        )
    }
}

@Composable
private fun MissionLine(label: String, value: String) {
    val appTheme = LocalAppTheme.current
    // A bullet, then the label with a colon, then the value on the same line.
    // Written as one sentence the three labels read as words inside the text and
    // the value they name is lost; stacked, the card grew tall enough to push the
    // write button off the first screen. The bullet keeps the label visibly
    // separate while the line stays one line high, and the value wraps in its own
    // column so a long answer never moves the label.
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "•",
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = appTheme.accentColor
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = "$label:",
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = appTheme.textMutedColor
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = value,
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
            color = appTheme.textPrimaryColor,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * The six, side by side. Whoever has arrived is drawn in full; whoever is still
 * to come is a shadow of itself, so the row shows the collection and the gap in
 * it at the same time. A tap puts that one on the page and its mission in the
 * card below, so every one of the six can be seen and read.
 */
@Composable
private fun CompanionRow(
    handTypedNotes: Int,
    selected: Companion,
    arabic: Boolean,
    onSelect: (Companion) -> Unit,
    modifier: Modifier = Modifier
) {
    val appTheme = LocalAppTheme.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("row_companions"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Companion.values().forEach { companion ->
            val joined = companion.joined(handTypedNotes)
            val isSelected = companion == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSelect(companion) }
                    .testTag("companion_${companion.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            if (isSelected) appTheme.primaryColor.copy(alpha = 0.18f) else Color.Transparent,
                            CircleShape
                        )
                        .border(
                            1.dp,
                            if (isSelected) appTheme.primaryColor.copy(alpha = 0.70f) else Color.Transparent,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    LampoMascot(
                        size = 36.dp,
                        kind = companion.kind,
                        playing = false,
                        description = companion.name(arabic),
                        modifier = Modifier.alpha(if (joined) 1f else 0.30f)
                    )
                }
            }
        }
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
