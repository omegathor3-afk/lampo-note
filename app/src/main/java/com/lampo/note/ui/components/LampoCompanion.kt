/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.animation.core.Animatable
import kotlinx.coroutines.launch
import com.lampo.note.encourage.LampPreferences
import com.lampo.note.ui.AppLanguage
import com.lampo.note.ui.LocalAppLanguage
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import com.lampo.note.R
import com.lampo.note.encourage.ButterflyState

/**
 * The lamp, resting. Flame breathing, a slow blink, nothing written anywhere.
 *
 * This is the state the app is in whenever nothing is happening: the lamp alone,
 * quiet, at the bottom-left. The butterfly is absent until an event calls it.
 */
@Composable
fun LampoRestingLamp(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp
) {
    val context = LocalContext.current
    val view = LocalView.current
    LaunchedEffect(Unit) { LampPreferences.init(context) }
    val visible by LampPreferences.isVisible.collectAsState()
    if (!visible) return
    val scope = rememberCoroutineScope()
    val puff = remember { Animatable(0f) }
    var taps by remember { mutableStateOf(0) }
    val transition = rememberInfiniteTransition(label = "lampo_lamp")
    val breathe by transition.animateFloat(1f, 1.035f,
        infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breathing")
    val sway by transition.animateFloat(-1.2f, 1.2f,
        infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "sway")
    Box(modifier = modifier.size(size).testTag("lampo_resting_lamp")
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
            taps++
            view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
            scope.launch { puff.snapTo(1f); puff.animateTo(0f, tween(850)) }
        }) {
        Image(painterResource(R.drawable.lampo_lamp_idle),
            contentDescription = if (LocalAppLanguage.current == AppLanguage.ARABIC) "القنديل، لمسة ثم اكمل الكتابة" else "Lamp, tap then keep writing",
            modifier = Modifier.size(size).graphicsLayer {
                scaleX = breathe + puff.value * 0.025f
                scaleY = breathe + puff.value * 0.045f
                rotationZ = sway + kotlin.math.sin(puff.value * 12f) * puff.value * (if (taps % 2 == 0) 4f else 2f)
            })
        Canvas(Modifier.size(size)) {
            val canvasWidth = this.size.width
            val canvasHeight = this.size.height
            val p = puff.value
            if (p > 0f) {
                val rise = (1f-p)*canvasHeight*0.45f
                for (i in 0..1) {
                    val x = canvasWidth*(0.43f+i*0.13f)
                    val y = canvasHeight*0.25f-rise
                    val steam = Path().apply {
                        moveTo(x,y+canvasHeight*0.15f)
                        cubicTo(x-canvasWidth*0.1f,y+canvasHeight*0.08f,x+canvasWidth*0.1f,y,x,y-canvasHeight*0.08f)
                    }
                    drawPath(steam,Color(0xFFE1EFF5).copy(alpha=p*0.65f),style=Stroke(width=2.dp.toPx()))
                    drawCircle(Color(0xFFFFD78B).copy(alpha=p),1.6.dp.toPx(),
                        Offset(canvasWidth*(0.36f+i*0.28f),canvasHeight*0.36f-rise*0.65f))
                }
            }
        }
    }
}

/**
 * The butterfly, shown only while an event is playing out. Null state draws nothing.
 */
@Composable
fun LampoButterfly(
    state: ButterflyState,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    if (state == ButterflyState.NONE) return
    val res = when (state) {
        ButterflyState.HAPPY -> R.drawable.lampo_butterfly_happy
        ButterflyState.CELEBRATE -> R.drawable.lampo_butterfly_celebrate
        ButterflyState.WORRIED -> R.drawable.lampo_butterfly_worried
        ButterflyState.NONE -> R.drawable.lampo_butterfly_idle
    }
    Image(
        painter = painterResource(id = res),
        contentDescription = null,
        modifier = modifier
            .size(size)
            .testTag("lampo_butterfly")
    )
}
