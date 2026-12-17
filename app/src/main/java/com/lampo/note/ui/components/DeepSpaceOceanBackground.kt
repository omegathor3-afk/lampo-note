/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.lampo.note.ui.theme.AppTheme
import com.lampo.note.ui.theme.BgAnimationMode
import com.lampo.note.ui.theme.ThemeManager
import com.lampo.note.ui.theme.VibeSceneStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class CosmicParticle(
    val initialX: Float,
    val initialY: Float,
    val size: Float,
    val speed: Float,
    val color: Color,
    val phaseOffset: Float,
    val kind: Int = 0
)

@Composable
fun DeepSpaceOceanBackground(
    modifier: Modifier = Modifier,
    lowPowerMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val activeTheme by ThemeManager.currentTheme.collectAsState()
    val activeAnim by ThemeManager.currentAnimation.collectAsState()

    val isStatic = activeAnim == BgAnimationMode.STATIC_ZEN

    val infiniteTransition = rememberInfiniteTransition(label = "CosmicOceanMotion")

    val animationProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when {
                    isStatic -> 100000
                    lowPowerMode || activeAnim == BgAnimationMode.STARLIGHT_DRIFT -> 16000
                    activeAnim == BgAnimationMode.FIGHTING_KI_AURA -> 4500
                    activeAnim == BgAnimationMode.OCEAN_WAVES -> 9000
                    else -> 8000
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "CosmicOceanLoop"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (activeAnim == BgAnimationMode.PULSING_AURORA) 3000 else 4200,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "NebulaPulse"
    )

    val reusablePath = remember { Path() }

    val particleCount = when {
        isStatic -> 10
        lowPowerMode -> 14
        activeAnim == BgAnimationMode.STARLIGHT_DRIFT -> 35
        else -> 28
    }

    val particles = remember(particleCount, activeTheme) {
        val themeColors = listOf(
            activeTheme.primaryColor.copy(alpha = 0.75f),
            activeTheme.secondaryColor.copy(alpha = 0.65f),
            activeTheme.accentColor.copy(alpha = 0.7f),
            Color.White.copy(alpha = 0.8f)
        )
        List(particleCount) { idx ->
            CosmicParticle(
                initialX = Random.nextFloat(),
                initialY = Random.nextFloat(),
                size = Random.nextFloat() * 3.0f + 1.4f,
                speed = Random.nextFloat() * 0.25f + 0.06f,
                color = themeColors[idx % themeColors.size],
                phaseOffset = Random.nextFloat() * (2f * PI.toFloat()),
                kind = idx % 3
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawThemedVibeCanvas(
                theme = activeTheme,
                animMode = activeAnim,
                progress = if (isStatic) 0f else animationProgress,
                pulse = if (isStatic) 1f else pulseScale,
                particles = particles,
                lowPower = lowPowerMode,
                reusablePath = reusablePath
            )
        }
        content()
    }
}

private fun resolveEffectiveScene(theme: AppTheme, animMode: BgAnimationMode): VibeSceneStyle {
    return when (animMode) {
        BgAnimationMode.SCENE_VIBE_2D -> theme.sceneStyle
        BgAnimationMode.CARTOON_BOUNCE_2D -> VibeSceneStyle.CARTOON_2D
        BgAnimationMode.FIREFLY_WOODS -> VibeSceneStyle.DARK_WOOD
        BgAnimationMode.FIGHTING_KI_AURA -> VibeSceneStyle.FIGHTING
        BgAnimationMode.CINEMATIC_LENS -> VibeSceneStyle.CINEMATIC
        BgAnimationMode.GIRL_SPARKLE_HEARTS -> VibeSceneStyle.GIRL
        else -> theme.sceneStyle
    }
}

private fun DrawScope.drawThemedVibeCanvas(
    theme: AppTheme,
    animMode: BgAnimationMode,
    progress: Float,
    pulse: Float,
    particles: List<CosmicParticle>,
    lowPower: Boolean,
    reusablePath: Path
) {
    val width = size.width
    val height = size.height

    // 1. Dynamic Gradient Base
    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            theme.backgroundColor,
            theme.surfaceColor,
            theme.cardColor.copy(alpha = 0.85f),
            theme.backgroundColor
        ),
        startY = 0f,
        endY = height
    )
    drawRect(brush = bgBrush)

    val scene = resolveEffectiveScene(theme, animMode)

    // 2. Scene-Specific 2D Cartoon & Vibe Art
    if (!lowPower) {
        when (scene) {
            VibeSceneStyle.CARTOON_2D -> draw2DCartoonScene(theme, progress, pulse, reusablePath)
            VibeSceneStyle.DARK_WOOD -> drawDarkWoodForestScene(theme, progress, pulse, particles, reusablePath)
            VibeSceneStyle.FIGHTING -> drawFightingArenaScene(theme, progress, pulse, particles, reusablePath)
            VibeSceneStyle.CINEMATIC -> drawCinematicDirectorScene(theme, progress, pulse, particles, reusablePath)
            VibeSceneStyle.GIRL -> drawGirlMagicScene(theme, progress, pulse, particles, reusablePath)
            VibeSceneStyle.COMIC_POP -> drawComicPop2DScene(theme, progress, pulse, reusablePath)
            VibeSceneStyle.LOFI_RAIN -> drawLofiRainScene(theme, progress, pulse, particles)
            VibeSceneStyle.SAMURAI_MOON -> drawSamuraiMoonScene(theme, progress, pulse, particles, reusablePath)
            VibeSceneStyle.VAPORWAVE_GRID -> drawVaporwaveGridScene(theme, progress, pulse)
            VibeSceneStyle.COSMIC_OCEAN -> drawCosmicOceanScene(theme, animMode, progress, pulse, particles, reusablePath)
        }
    } else {
        drawCosmicOceanScene(theme, animMode, progress, pulse, particles, reusablePath)
    }
}

// =========================================================================
// 1. 2D CARTOON SCENE (Cel-Shaded Clouds, Rolling Hills, Bouncy 2D Stars)
// =========================================================================
private fun DrawScope.draw2DCartoonScene(
    theme: AppTheme,
    progress: Float,
    pulse: Float,
    path: Path
) {
    val w = size.width
    val h = size.height
    val outlineColor = if (theme.isLight) Color(0xFF1E293B).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.22f)

    // Cel-shaded 2D Sun / Moon in top-right corner
    val sunCenter = Offset(w * 0.82f, h * 0.14f)
    val sunRadius = w * 0.11f * (0.96f + 0.04f * pulse)
    drawCircle(
        color = theme.secondaryColor.copy(alpha = 0.22f),
        radius = sunRadius * 1.35f,
        center = sunCenter
    )
    drawCircle(
        color = theme.secondaryColor.copy(alpha = 0.45f),
        radius = sunRadius,
        center = sunCenter
    )
    drawCircle(
        color = outlineColor,
        radius = sunRadius,
        center = sunCenter,
        style = Stroke(width = 4f)
    )

    // Puffy 2D Cartoon Clouds
    val cloudPositions = listOf(
        Triple(0.18f, 0.16f, 1.0f),
        Triple(0.58f, 0.24f, 0.8f),
        Triple(0.32f, 0.36f, 0.7f)
    )
    cloudPositions.forEachIndexed { idx, (baseX, baseY, scale) ->
        val xDrift = (baseX + progress * (0.12f + idx * 0.04f)) % 1.25f - 0.12f
        val cx = xDrift * w
        val cy = baseY * h + sin(progress * 2f * PI.toFloat() + idx) * 8f
        val r = w * 0.065f * scale
        val cloudFill = if (theme.isLight) Color.White.copy(alpha = 0.75f) else theme.cardColor.copy(alpha = 0.55f)

        // Draw 3 overlapping puffs for 2D cartoon cloud
        drawCircle(color = cloudFill, radius = r * 0.85f, center = Offset(cx - r * 0.75f, cy + r * 0.1f))
        drawCircle(color = cloudFill, radius = r * 0.85f, center = Offset(cx + r * 0.75f, cy + r * 0.1f))
        drawCircle(color = cloudFill, radius = r * 1.1f, center = Offset(cx, cy - r * 0.15f))

        // Bold 2D cartoon outline arc
        drawCircle(
            color = outlineColor,
            radius = r * 1.1f,
            center = Offset(cx, cy - r * 0.15f),
            style = Stroke(width = 3.5f)
        )
    }

    // Bouncy 2D Cartoon 4-point Stars
    for (i in 0..6) {
        val sx = ((i * 0.17f + 0.08f) % 0.92f) * w
        val sy = ((i * 0.13f + 0.11f) % 0.65f) * h + sin(progress * 2f * PI.toFloat() + i) * 10f
        val starSize = (10f + (i % 3) * 4f) * pulse
        draw2DStarSparkle(
            center = Offset(sx, sy),
            radius = starSize,
            color = if (i % 2 == 0) theme.accentColor.copy(alpha = 0.55f) else theme.primaryColor.copy(alpha = 0.5f),
            path = path
        )
    }

    // 2D Cel-Shaded Rolling Hills at Bottom
    path.reset()
    val hillY = h * 0.87f
    path.moveTo(0f, h)
    path.lineTo(0f, hillY)
    path.quadraticBezierTo(w * 0.28f, hillY - 45f, w * 0.55f, hillY + 10f)
    path.quadraticBezierTo(w * 0.8f, hillY + 45f, w, hillY - 15f)
    path.lineTo(w, h)
    path.close()
    drawPath(
        path = path,
        color = theme.primaryColor.copy(alpha = 0.16f)
    )
    drawPath(
        path = path,
        color = outlineColor,
        style = Stroke(width = 4f)
    )
}

// =========================================================================
// 2. DARKWOOD FOREST SCENE (2D Twisted Trees, Lantern Glow & Fireflies)
// =========================================================================
private fun DrawScope.drawDarkWoodForestScene(
    theme: AppTheme,
    progress: Float,
    pulse: Float,
    particles: List<CosmicParticle>,
    path: Path
) {
    val w = size.width
    val h = size.height

    // Eerie Moon / Lantern Halo in upper sky
    val moonCenter = Offset(w * 0.76f, h * 0.18f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                theme.accentColor.copy(alpha = 0.22f * pulse),
                theme.primaryColor.copy(alpha = 0.08f),
                Color.Transparent
            ),
            center = moonCenter,
            radius = w * 0.48f
        ),
        center = moonCenter,
        radius = w * 0.48f
    )
    drawCircle(
        color = theme.accentColor.copy(alpha = 0.28f),
        radius = w * 0.09f,
        center = moonCenter
    )

    // 2D Twisted DarkWood Tree Trunks & Silhouettes on left and right edges
    val treeColor = Color(0xFF060403).copy(alpha = 0.55f)
    val treePositions = listOf(0.05f, 0.16f, 0.85f, 0.95f)
    treePositions.forEachIndexed { idx, xPos ->
        val tx = w * xPos
        val trunkWidth = if (idx % 2 == 0) w * 0.055f else w * 0.038f
        path.reset()
        path.moveTo(tx - trunkWidth, h)
        path.quadraticBezierTo(
            tx - trunkWidth * 0.4f + sin(idx.toFloat()) * 14f,
            h * 0.5f,
            tx - trunkWidth * 0.25f,
            0f
        )
        path.lineTo(tx + trunkWidth * 0.25f, 0f)
        path.quadraticBezierTo(
            tx + trunkWidth * 0.4f - sin(idx.toFloat()) * 14f,
            h * 0.5f,
            tx + trunkWidth,
            h
        )
        path.close()
        drawPath(path = path, color = treeColor)
    }

    // Drifting DarkWood Ground Mist Ribbons
    for (m in 0..2) {
        val mistY = h * (0.72f + m * 0.09f)
        val mistOffset = sin(progress * 2f * PI.toFloat() + m * 1.4f) * 35f
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    theme.primaryColor.copy(alpha = 0.09f),
                    theme.secondaryColor.copy(alpha = 0.07f),
                    Color.Transparent
                )
            ),
            topLeft = Offset(mistOffset - 40f, mistY),
            size = Size(w + 80f, 38f),
            cornerRadius = CornerRadius(20f, 20f)
        )
    }

    // Glowing Forest Fireflies
    particles.forEach { p ->
        val fx = ((p.initialX + 0.05f * sin(progress * 2f * PI.toFloat() + p.phaseOffset)).coerceIn(0.02f, 0.98f)) * w
        val fy = ((p.initialY - progress * p.speed * 0.6f).let { if (it < 0f) it + 1f else it }) * h
        val glowAlpha = (0.3f + 0.7f * sin(progress * 4f * PI.toFloat() + p.phaseOffset)).coerceIn(0.1f, 1f)

        // Outer firefly lantern halo
        drawCircle(
            color = theme.accentColor.copy(alpha = 0.22f * glowAlpha),
            radius = p.size * 4.2f,
            center = Offset(fx, fy)
        )
        // Bright firefly core
        drawCircle(
            color = theme.accentColor.copy(alpha = 0.9f * glowAlpha),
            radius = p.size * 1.2f,
            center = Offset(fx, fy)
        )
    }
}

// =========================================================================
// 3. FIGHTING ARENA SCENE (Rising Ki Energy Aura, Speed Lines & Battle Sparks)
// =========================================================================
private fun DrawScope.drawFightingArenaScene(
    theme: AppTheme,
    progress: Float,
    pulse: Float,
    particles: List<CosmicParticle>,
    path: Path
) {
    val w = size.width
    val h = size.height

    // Rising Ki Flame Waves from Bottom
    for (layer in 0..2) {
        path.reset()
        val baseY = h * (0.85f + layer * 0.04f)
        path.moveTo(0f, h)
        path.lineTo(0f, baseY)
        val spikes = 10
        for (i in 0..spikes) {
            val x = (i.toFloat() / spikes) * w
            val flameOffset = sin(progress * 2f * PI.toFloat() * 2f + i * 0.9f + layer) * (28f * pulse)
            val y = baseY - kotlin.math.abs(flameOffset) - (if (i % 2 == 0) 22f else 5f)
            path.lineTo(x, y)
        }
        path.lineTo(w, h)
        path.close()

        val auraColor = if (layer % 2 == 0) theme.primaryColor else theme.secondaryColor
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(
                    auraColor.copy(alpha = 0.22f - layer * 0.05f),
                    auraColor.copy(alpha = 0.05f),
                    Color.Transparent
                ),
                startY = baseY - 60f,
                endY = h
            )
        )
    }

    // 2D Anime Action Speed Lines along edges
    for (i in 0..11) {
        val isLeft = i % 2 == 0
        val xPos = if (isLeft) w * (0.02f + (i % 4) * 0.03f) else w * (0.98f - (i % 4) * 0.03f)
        val yStart = ((i * 0.14f + progress * 1.8f) % 1.0f) * h
        val lineLen = 55f + (i % 3) * 35f
        drawLine(
            color = theme.secondaryColor.copy(alpha = 0.18f),
            start = Offset(xPos, yStart),
            end = Offset(xPos, (yStart - lineLen).coerceAtLeast(0f)),
            strokeWidth = 2.5f
        )
    }

    // Rising Battle Sparks & Embers
    particles.forEach { p ->
        val sy = ((p.initialY - progress * (p.speed * 2.2f)) % 1.0f).let { if (it < 0f) it + 1f else it } * h
        val sx = (p.initialX + 0.03f * sin(progress * 4f * PI.toFloat() + p.phaseOffset)).coerceIn(0.02f, 0.98f) * w
        drawCircle(
            color = if (p.kind == 0) theme.secondaryColor.copy(alpha = 0.8f) else theme.primaryColor.copy(alpha = 0.75f),
            radius = p.size * 1.3f,
            center = Offset(sx, sy)
        )
    }
}

// =========================================================================
// 4. CINEMATIC DIRECTOR SCENE (Projector Beams, Anamorphic Flare & Golden Bokeh)
// =========================================================================
private fun DrawScope.drawCinematicDirectorScene(
    theme: AppTheme,
    progress: Float,
    pulse: Float,
    particles: List<CosmicParticle>,
    path: Path
) {
    val w = size.width
    val h = size.height

    // Spotlight Projector Beam from Top Left
    path.reset()
    val sway = sin(progress * 2f * PI.toFloat()) * (w * 0.08f)
    path.moveTo(0f, 0f)
    path.lineTo(w * 0.35f + sway, h)
    path.lineTo(w * 0.78f + sway, h)
    path.lineTo(w * 0.18f, 0f)
    path.close()
    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(
                theme.primaryColor.copy(alpha = 0.12f * pulse),
                theme.secondaryColor.copy(alpha = 0.04f),
                Color.Transparent
            )
        )
    )

    // Anamorphic Horizontal Lens Flare Streak
    val flareY = h * 0.26f
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                theme.secondaryColor.copy(alpha = 0.22f * pulse),
                theme.primaryColor.copy(alpha = 0.35f * pulse),
                theme.secondaryColor.copy(alpha = 0.22f * pulse),
                Color.Transparent
            )
        ),
        topLeft = Offset(w * 0.08f, flareY),
        size = Size(w * 0.84f, 3.5f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Out-of-Focus Golden Cinema Bokeh Orbs
    particles.forEachIndexed { idx, p ->
        val bx = (p.initialX + 0.02f * cos(progress * 2f * PI.toFloat() + p.phaseOffset)) * w
        val by = ((p.initialY - progress * p.speed * 0.4f).let { if (it < 0f) it + 1f else it }) * h
        val bokehRadius = if (idx % 4 == 0) p.size * 7f else p.size * 3.2f
        val bokehColor = if (idx % 2 == 0) theme.primaryColor else theme.secondaryColor

        drawCircle(
            color = bokehColor.copy(alpha = if (idx % 4 == 0) 0.11f else 0.22f),
            radius = bokehRadius,
            center = Offset(bx, by)
        )
    }
}

// =========================================================================
// 5. GIRL MAGIC SCENE (2D Hearts, 4-Point Sparkles, Pastel Clouds)
// =========================================================================
private fun DrawScope.drawGirlMagicScene(
    theme: AppTheme,
    progress: Float,
    pulse: Float,
    particles: List<CosmicParticle>,
    path: Path
) {
    val w = size.width
    val h = size.height

    // Soft Pastel Magical Halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                theme.primaryColor.copy(alpha = 0.16f * pulse),
                theme.secondaryColor.copy(alpha = 0.06f),
                Color.Transparent
            ),
            center = Offset(w * 0.5f, h * 0.3f),
            radius = w * 0.65f
        ),
        center = Offset(w * 0.5f, h * 0.3f),
        radius = w * 0.65f
    )

    // Floating 2D Hearts & Magical Sparkles
    particles.forEachIndexed { idx, p ->
        val px = (p.initialX + 0.03f * sin(progress * 2f * PI.toFloat() + p.phaseOffset)).coerceIn(0.04f, 0.96f) * w
        val py = ((p.initialY - progress * p.speed * 0.7f).let { if (it < 0f) it + 1f else it }) * h

        if (idx % 2 == 0) {
            // Draw 2D Cartoon Heart
            draw2DHeart(
                center = Offset(px, py),
                size = (p.size * 3.8f) * (0.9f + 0.1f * pulse),
                color = theme.primaryColor.copy(alpha = 0.38f),
                path = path
            )
        } else {
            // Draw 4-Point Magical Girl Sparkle
            draw2DStarSparkle(
                center = Offset(px, py),
                radius = (p.size * 3.4f) * pulse,
                color = theme.accentColor.copy(alpha = 0.5f),
                path = path
            )
        }
    }
}

// =========================================================================
// 6. 2D COMIC POP SCENE (Halftone Dots & Pop-Art Rays)
// =========================================================================
private fun DrawScope.drawComicPop2DScene(
    theme: AppTheme,
    progress: Float,
    pulse: Float,
    path: Path
) {
    val w = size.width
    val h = size.height

    // Comic Halftone Dot Matrix Pattern in top-right and bottom-left
    val dotColor = theme.primaryColor.copy(alpha = 0.16f)
    val spacing = 26f
    for (row in 0..8) {
        for (col in 0..8) {
            val dx = w - (col * spacing) - 20f
            val dy = (row * spacing) + 24f
            val r = ((9 - (row + col) / 2).coerceAtLeast(1)) * 1.1f * pulse
            drawCircle(color = dotColor, radius = r, center = Offset(dx, dy))

            val bx = (col * spacing) + 20f
            val by = h - (row * spacing) - 24f
            drawCircle(color = theme.secondaryColor.copy(alpha = 0.16f), radius = r, center = Offset(bx, by))
        }
    }

    // Bouncy 2D Comic Starbursts
    for (i in 0..4) {
        val cx = ((i * 0.22f + 0.12f) % 0.9f) * w
        val cy = ((i * 0.19f + 0.15f) % 0.75f) * h + sin(progress * 2f * PI.toFloat() + i) * 12f
        draw2DStarSparkle(
            center = Offset(cx, cy),
            radius = 14f * pulse,
            color = theme.accentColor.copy(alpha = 0.45f),
            path = path
        )
    }
}

// =========================================================================
// 7. LO-FI RAIN SCENE
// =========================================================================
private fun DrawScope.drawLofiRainScene(
    theme: AppTheme,
    progress: Float,
    pulse: Float,
    particles: List<CosmicParticle>
) {
    val w = size.width
    val h = size.height

    // Diagonal Rain Streaks
    particles.forEachIndexed { idx, p ->
        val ry = ((p.initialY + progress * (p.speed * 3.5f)) % 1.0f) * h
        val rx = ((p.initialX + progress * 0.15f) % 1.0f) * w
        val len = 24f + (idx % 3) * 14f
        drawLine(
            color = theme.secondaryColor.copy(alpha = 0.25f),
            start = Offset(rx, ry),
            end = Offset(rx - 8f, ry + len),
            strokeWidth = 2f
        )
    }

    // Warm Window Bokeh
    for (i in 0..5) {
        val bx = ((i * 0.18f + 0.1f) % 0.9f) * w
        val by = (0.25f + (i % 3) * 0.22f) * h
        drawCircle(
            color = if (i % 2 == 0) theme.primaryColor.copy(alpha = 0.14f * pulse) else theme.accentColor.copy(alpha = 0.12f * pulse),
            radius = 36f + (i % 3) * 18f,
            center = Offset(bx, by)
        )
    }
}

// =========================================================================
// 8. SAMURAI BLOOD MOON SCENE
// =========================================================================
private fun DrawScope.drawSamuraiMoonScene(
    theme: AppTheme,
    progress: Float,
    pulse: Float,
    particles: List<CosmicParticle>,
    path: Path
) {
    val w = size.width
    val h = size.height

    // Giant Crimson Full Moon
    val moonCenter = Offset(w * 0.5f, h * 0.24f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                theme.primaryColor.copy(alpha = 0.32f * pulse),
                theme.primaryColor.copy(alpha = 0.1f),
                Color.Transparent
            ),
            center = moonCenter,
            radius = w * 0.45f
        ),
        center = moonCenter,
        radius = w * 0.45f
    )
    drawCircle(
        color = theme.primaryColor.copy(alpha = 0.28f),
        radius = w * 0.18f,
        center = moonCenter
    )

    // Drifting Sakura Petals
    particles.forEach { p ->
        val px = ((p.initialX + progress * 0.2f + 0.04f * sin(progress * 2f * PI.toFloat() + p.phaseOffset)) % 1.0f) * w
        val py = ((p.initialY + progress * p.speed) % 1.0f) * h
        drawOval(
            color = theme.accentColor.copy(alpha = 0.55f),
            topLeft = Offset(px, py),
            size = Size(p.size * 3.2f, p.size * 1.8f)
        )
    }
}

// =========================================================================
// 9. VAPORWAVE 80S GRID SCENE
// =========================================================================
private fun DrawScope.drawVaporwaveGridScene(
    theme: AppTheme,
    progress: Float,
    pulse: Float
) {
    val w = size.width
    val h = size.height
    val horizonY = h * 0.72f

    // Retro Sunset Sun
    val sunCenter = Offset(w * 0.5f, horizonY - w * 0.12f)
    drawCircle(
        brush = Brush.verticalGradient(
            colors = listOf(
                theme.accentColor.copy(alpha = 0.35f * pulse),
                theme.primaryColor.copy(alpha = 0.35f * pulse)
            ),
            startY = sunCenter.y - w * 0.18f,
            endY = sunCenter.y + w * 0.18f
        ),
        radius = w * 0.18f,
        center = sunCenter
    )

    // Perspective Horizon Grid
    val gridColor = theme.secondaryColor.copy(alpha = 0.22f)
    for (i in 0..8) {
        val ratio = i.toFloat() / 8f
        val xBottom = ratio * w
        val xTop = w * 0.5f + (ratio - 0.5f) * (w * 0.3f)
        drawLine(
            color = gridColor,
            start = Offset(xTop, horizonY),
            end = Offset(xBottom, h),
            strokeWidth = 1.8f
        )
    }
    for (j in 0..5) {
        val yOffset = ((j.toFloat() / 5f + progress * 0.2f) % 1.0f)
        val y = horizonY + (h - horizonY) * (yOffset * yOffset)
        drawLine(
            color = theme.primaryColor.copy(alpha = 0.22f),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1.8f
        )
    }
}

// =========================================================================
// 10. DEFAULT COSMIC OCEAN SCENE
// =========================================================================
private fun DrawScope.drawCosmicOceanScene(
    theme: AppTheme,
    animMode: BgAnimationMode,
    progress: Float,
    pulse: Float,
    particles: List<CosmicParticle>,
    reusablePath: Path
) {
    val width = size.width
    val height = size.height

    if (animMode != BgAnimationMode.STATIC_ZEN) {
        val orbMultiplier = if (animMode == BgAnimationMode.PULSING_AURORA) 1.4f else 1.0f

        val orb1Center = Offset(
            x = width * (0.25f + 0.05f * sin(progress * 2 * PI.toFloat())),
            y = height * (0.32f + 0.04f * sin(progress * 2 * PI.toFloat() + 1.2f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    theme.secondaryColor.copy(alpha = 0.14f * pulse * orbMultiplier),
                    theme.secondaryColor.copy(alpha = 0.03f),
                    Color.Transparent
                ),
                center = orb1Center,
                radius = width * 0.65f
            ),
            center = orb1Center,
            radius = width * 0.65f
        )

        val orb2Center = Offset(
            x = width * (0.75f - 0.06f * sin(progress * 2 * PI.toFloat() + 0.5f)),
            y = height * (0.68f + 0.05f * sin(progress * 2 * PI.toFloat() + 2.0f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    theme.primaryColor.copy(alpha = 0.12f * pulse * orbMultiplier),
                    theme.primaryColor.copy(alpha = 0.02f),
                    Color.Transparent
                ),
                center = orb2Center,
                radius = width * 0.6f
            ),
            center = orb2Center,
            radius = width * 0.6f
        )
    }

    for (p in particles) {
        val driftY = if (animMode == BgAnimationMode.STATIC_ZEN) {
            p.initialY
        } else {
            (p.initialY - progress * p.speed).let { if (it < 0f) it + 1f else it }
        }
        val wobbleX = if (animMode == BgAnimationMode.STATIC_ZEN) {
            p.initialX
        } else {
            (p.initialX + 0.02f * sin(progress * 2 * PI.toFloat() + p.phaseOffset)).coerceIn(0.01f, 0.99f)
        }

        val px = wobbleX * width
        val py = driftY * height
        val alphaMultiplier = if (animMode == BgAnimationMode.STATIC_ZEN) {
            0.6f
        } else {
            (0.35f + 0.65f * sin(progress * 4 * PI.toFloat() + p.phaseOffset)).coerceIn(0f, 1f)
        }

        drawCircle(
            color = p.color.copy(alpha = (p.color.alpha * alphaMultiplier).coerceIn(0.05f, 0.95f)),
            radius = p.size,
            center = Offset(px, py)
        )
    }

    if (animMode == BgAnimationMode.COSMIC_ORBIT || animMode == BgAnimationMode.OCEAN_WAVES || animMode == BgAnimationMode.SCENE_VIBE_2D) {
        reusablePath.reset()
        val waveY = height * (if (animMode == BgAnimationMode.OCEAN_WAVES) 0.82f else 0.88f)
        val waveHeight = (if (animMode == BgAnimationMode.OCEAN_WAVES) 30f else 20f) * pulse
        reusablePath.moveTo(0f, height)
        reusablePath.lineTo(0f, waveY)

        val segments = 12
        for (i in 0..segments) {
            val x = (i.toFloat() / segments) * width
            val phase = (i.toFloat() / segments) * 2 * PI.toFloat() + progress * 2 * PI.toFloat()
            val y = waveY + sin(phase) * waveHeight
            reusablePath.lineTo(x, y)
        }
        reusablePath.lineTo(width, height)
        reusablePath.close()

        drawPath(
            path = reusablePath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    theme.primaryColor.copy(alpha = 0.14f),
                    theme.secondaryColor.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                startY = waveY - waveHeight,
                endY = height
            )
        )
    }
}

// =========================================================================
// 2D SHAPE HELPERS (2D Heart & 4-Point Cartoon Star Sparkle)
// =========================================================================
private fun DrawScope.draw2DHeart(
    center: Offset,
    size: Float,
    color: Color,
    path: Path
) {
    path.reset()
    val x = center.x
    val y = center.y
    path.moveTo(x, y + size * 0.65f)
    path.cubicTo(
        x - size * 1.1f, y + size * 0.1f,
        x - size * 0.8f, y - size * 0.75f,
        x, y - size * 0.25f
    )
    path.cubicTo(
        x + size * 0.8f, y - size * 0.75f,
        x + size * 1.1f, y + size * 0.1f,
        x, y + size * 0.65f
    )
    path.close()
    drawPath(path = path, color = color)
}

private fun DrawScope.draw2DStarSparkle(
    center: Offset,
    radius: Float,
    color: Color,
    path: Path
) {
    path.reset()
    val cx = center.x
    val cy = center.y
    val inner = radius * 0.28f
    path.moveTo(cx, cy - radius)
    path.quadraticBezierTo(cx + inner, cy - inner, cx + radius, cy)
    path.quadraticBezierTo(cx + inner, cy + inner, cx, cy + radius)
    path.quadraticBezierTo(cx - inner, cy + inner, cx - radius, cy)
    path.quadraticBezierTo(cx - inner, cy - inner, cx, cy - radius)
    path.close()
    drawPath(path = path, color = color)
}
