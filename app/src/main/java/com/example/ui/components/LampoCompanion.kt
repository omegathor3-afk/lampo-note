package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import com.example.R
import com.example.encourage.ButterflyState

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
    val transition = rememberInfiniteTransition(label = "lampo_lamp")
    val breathe by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_breathe"
    )
    Box(
        modifier = modifier
            .size(size)
            .testTag("lampo_resting_lamp")
    ) {
        Image(
            painter = painterResource(id = R.drawable.lampo_lamp_idle),
            contentDescription = null,
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = 1f + (breathe - 1f) * 0.35f
                    scaleY = breathe
                }
        )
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
