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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.example.ui.strings
import com.example.ui.theme.LocalAppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lang = remember(languageCode) {
        AppLanguage.values().firstOrNull { languageCode.lowercase().startsWith(it.code) } ?: AppLanguage.ENGLISH
    }
    val S = lang.strings()
    val appTheme = LocalAppTheme.current
    val hour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
    val greeting = if (hour in 5..16) S.homeGreetingMorning() else S.homeGreetingEvening()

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(18.dp))
        Text(
            text = greeting,
            color = appTheme.textPrimaryColor,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().testTag("txt_home_greeting")
        )
        Spacer(Modifier.height(14.dp))
        if (com.example.encourage.WisdomStore.supports(languageCode)) {
            WisdomCard(
                languageCode = languageCode,
                onOpenHouse = onOpenHouse,
                compact = true
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            LampoLivingLamp(size = 210.dp)
            androidx.compose.animation.AnimatedVisibility(
                visible = butterfly != ButterflyState.NONE,
                enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.55f, animationSpec = tween(320, easing = FastOutSlowInEasing)),
                exit = fadeOut(tween(320)),
                modifier = Modifier.offset(y = (-58).dp)
            ) {
                LampoButterfly(state = butterfly, size = 96.dp)
            }
        }

        Surface(
            onClick = onStartWriting,
            shape = RoundedCornerShape(20.dp),
            color = appTheme.primaryColor,
            modifier = Modifier
                .fillMaxWidth()
                // The tour addresses the create action by this tag, and this is
                // now the only create action on the screen.
                .testTag("btn_new_note_header")
        ) {
            Row(
                modifier = Modifier.padding(vertical = 15.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = S.startWriting(),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(Modifier.height(20.dp))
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
    size: Dp = 210.dp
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
        // The flame's own light, moving with the flame.
        Canvas(Modifier.size(size)) {
            val cx = this.size.width * 0.5f
            val cy = this.size.height * (0.40f + 0.012f * flame)
            val radius = this.size.width * (0.15f + 0.02f * flame)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFC973).copy(alpha = 0.26f + 0.16f * flame),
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
            painter = painterResource(R.drawable.lampo_lamp_idle),
            contentDescription = if (LocalAppLanguage.current == AppLanguage.ARABIC) {
                "القنديل"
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
        Image(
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
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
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
