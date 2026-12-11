package com.example.ui.components

import android.content.Context
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.R
import kotlinx.coroutines.delay
import java.util.Calendar

/** The companions. Vector animations: they are drawn from keyframes at the display's own refresh rate. */
enum class MascotKind { BOTTLE, MOON, MOON_CALM, STAR, CRAB, OCTOPUS }

enum class MascotMood { IDLE, HAPPY, SAD, THINK }

fun mascotRaw(kind: MascotKind, mood: MascotMood): Int = when (kind to mood) {
        MascotKind.BOTTLE to MascotMood.IDLE -> R.raw.mascot_bottle_idle
        MascotKind.BOTTLE to MascotMood.HAPPY -> R.raw.mascot_bottle_happy
        MascotKind.BOTTLE to MascotMood.SAD -> R.raw.mascot_bottle_sad
        MascotKind.BOTTLE to MascotMood.THINK -> R.raw.mascot_bottle_think
        MascotKind.MOON to MascotMood.IDLE -> R.raw.mascot_moon_idle
        MascotKind.MOON to MascotMood.HAPPY -> R.raw.mascot_moon_happy
        MascotKind.MOON to MascotMood.SAD -> R.raw.mascot_moon_sad
        MascotKind.MOON to MascotMood.THINK -> R.raw.mascot_moon_think
        MascotKind.MOON_CALM to MascotMood.IDLE -> R.raw.mascot_moon_calm_idle
        MascotKind.MOON_CALM to MascotMood.HAPPY -> R.raw.mascot_moon_calm_happy
        MascotKind.MOON_CALM to MascotMood.SAD -> R.raw.mascot_moon_calm_sad
        MascotKind.MOON_CALM to MascotMood.THINK -> R.raw.mascot_moon_calm_think
        MascotKind.STAR to MascotMood.IDLE -> R.raw.mascot_star_idle
        MascotKind.STAR to MascotMood.HAPPY -> R.raw.mascot_star_happy
        MascotKind.STAR to MascotMood.SAD -> R.raw.mascot_star_sad
        MascotKind.STAR to MascotMood.THINK -> R.raw.mascot_star_think
        MascotKind.CRAB to MascotMood.IDLE -> R.raw.mascot_crab_idle
        MascotKind.CRAB to MascotMood.HAPPY -> R.raw.mascot_crab_happy
        MascotKind.CRAB to MascotMood.SAD -> R.raw.mascot_crab_sad
        MascotKind.CRAB to MascotMood.THINK -> R.raw.mascot_crab_think
        MascotKind.OCTOPUS to MascotMood.IDLE -> R.raw.mascot_octopus_idle
        MascotKind.OCTOPUS to MascotMood.HAPPY -> R.raw.mascot_octopus_happy
        MascotKind.OCTOPUS to MascotMood.SAD -> R.raw.mascot_octopus_sad
        MascotKind.OCTOPUS to MascotMood.THINK -> R.raw.mascot_octopus_think
    else -> R.raw.mascot_bottle_idle
}

/** The bottle by day, the moon from eight in the evening to five in the morning. */
fun mascotForNow(hour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): MascotKind =
    if (hour >= 20 || hour < 5) MascotKind.MOON else MascotKind.BOTTLE

/** True when the person turned system animations off: the companion then stands still. */
private fun animationsOff(context: Context): Boolean = try {
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
} catch (_: Exception) {
    false
}

@Composable
fun LampoMascot(
    modifier: Modifier = Modifier,
    size: Dp = 210.dp,
    kind: MascotKind = mascotForNow(),
    mood: MascotMood = MascotMood.IDLE,
    description: String = "Lampo",
    /** False draws the first frame and holds it: a portrait, not an animation. */
    playing: Boolean = true,
    onTap: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val idle by rememberLottieComposition(LottieCompositionSpec.RawRes(mascotRaw(kind, MascotMood.IDLE)))
    val moodComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(mascotRaw(kind, mood)))
    // The mood's own file may still be loading for a moment: show the idle one rather than nothing.
    val composition = moodComposition ?: idle
    val still = remember { animationsOff(context) }
    val progress = animateLottieCompositionAsState(
        composition = composition,
        isPlaying = playing && !still,
        iterations = LottieConstants.IterateForever
    )
    Box(
        modifier = modifier
            .size(size)
            .testTag("lampo_mascot")
            .semantics { contentDescription = description }
            .then(
                if (onTap == null) Modifier else Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onTap() }
            ),
        contentAlignment = Alignment.Center
    ) {
        // Progress is read inside the draw lambda, so a frame does not recompose anything.
        LottieAnimation(
            composition = composition,
            progress = { progress.value },
            modifier = Modifier.size(size)
        )
    }
}

/** The home's companion: follows the preference, answers a tap with a happy moment. */
@Composable
fun LampoHomeMascot(
    modifier: Modifier = Modifier,
    size: Dp = 260.dp,
    kind: MascotKind = mascotForNow(),
    description: String = "Lampo"
) {
    val view = LocalView.current
    var mood by remember { mutableStateOf(MascotMood.IDLE) }
    var taps by remember { mutableStateOf(0) }
    LaunchedEffect(taps) {
        if (taps > 0) {
            mood = MascotMood.HAPPY
            delay(2_000)
            mood = MascotMood.IDLE
        }
    }
    LampoMascot(
        modifier = modifier,
        size = size,
        kind = kind,
        mood = mood,
        description = description,
        onTap = {
            taps++
            view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
        }
    )
}
