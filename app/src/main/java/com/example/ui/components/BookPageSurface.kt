package com.example.ui.components

import com.example.ui.AppStrings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.book.BookPageThemeData
import com.example.book.BookSticker
import com.example.book.PageBorderStyle
import com.example.book.PageCustomAppearance
import com.example.book.StickerLibrary
import java.util.UUID
import kotlin.math.roundToInt
import com.example.ui.LocalAppLanguage

@Composable
fun BookPageSurface(
    theme: BookPageThemeData,
    customAppearance: PageCustomAppearance,
    stickers: List<BookSticker>,
    selectedStickerId: String?,
    onSelectSticker: (String?) -> Unit,
    onUpdateSticker: (BookSticker) -> Unit,
    onStickerGestureEnd: () -> Unit = {},
    onDeleteSticker: (String) -> Unit,
    onDuplicateSticker: (BookSticker) -> Unit,
    modifier: Modifier = Modifier,
    isEditable: Boolean = true,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    // Resolve font family
    val resolvedFontFamily = when (customAppearance.fontType) {
        "Serif" -> FontFamily.Serif
        "Sans" -> FontFamily.SansSerif
        "Monospace" -> FontFamily.Monospace
        "Cursive" -> FontFamily.Cursive
        else -> theme.fontFamily
    }

    // Outer wrapper centering the book page on wide screens/tablets
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                // Tapping outside deselects any selected sticker
                onSelectSticker(null)
            },
        contentAlignment = Alignment.TopCenter
    ) {
        // Physical book page container with responsive width constraint
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .shadow(
                    elevation = 6.dp,
                    shape = RoundedCornerShape(10.dp),
                    ambientColor = Color.Black.copy(alpha = 0.25f),
                    spotColor = Color.Black.copy(alpha = 0.35f)
                )
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (theme.paperGradientEnd != null) {
                        Brush.verticalGradient(
                            listOf(theme.paperColor, theme.paperGradientEnd)
                        )
                    } else {
                        Brush.linearGradient(listOf(theme.paperColor, theme.paperColor))
                    }
                )
                .testTag("book_page_surface")
        ) {
            val pageWidthPx = constraints.maxWidth.toFloat()
            val pageHeightPx = constraints.maxHeight.toFloat()

            // 1. Canvas layer for book paper decorations (spine depth, ruled lines, vintage borders)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Left book gutter / spine shadow (gives depth like a bound book)
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.09f),
                            Color.Black.copy(alpha = 0.03f),
                            Color.Transparent
                        ),
                        startX = 0f,
                        endX = 28f
                    ),
                    topLeft = Offset.Zero,
                    size = androidx.compose.ui.geometry.Size(28f, h)
                )

                // Optional notebook ruled lines
                val showLines = customAppearance.showRuledLines || theme.showRuledLinesDefault
                if (showLines) {
                    val lineSpacing = 32.dp.toPx()
                    val lineColor = if (theme.ruledLineColor != Color.Transparent) {
                        theme.ruledLineColor
                    } else {
                        theme.textColor.copy(alpha = 0.08f)
                    }

                    var y = 140.dp.toPx()
                    while (y < h - 40.dp.toPx()) {
                        drawLine(
                            color = lineColor,
                            start = Offset(24.dp.toPx(), y),
                            end = Offset(w - 24.dp.toPx(), y),
                            strokeWidth = 1.dp.toPx()
                        )
                        y += lineSpacing
                    }

                    // Notebook vertical margin line
                    if (theme.borderStyle == PageBorderStyle.NOTEBOOK_MARGIN) {
                        drawLine(
                            color = theme.borderColor.copy(alpha = 0.4f),
                            start = Offset(52.dp.toPx(), 40.dp.toPx()),
                            end = Offset(52.dp.toPx(), h - 40.dp.toPx()),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                }

                // Decorative page borders
                if (customAppearance.showBorders) {
                    when (theme.borderStyle) {
                        PageBorderStyle.SUBTLE_BORDER -> {
                            val bColor = if (theme.borderColor != Color.Transparent) theme.borderColor else theme.textColor.copy(alpha = 0.12f)
                            drawRect(
                                color = bColor,
                                topLeft = Offset(14.dp.toPx(), 14.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(w - 28.dp.toPx(), h - 28.dp.toPx()),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }

                        PageBorderStyle.VINTAGE_DOUBLE_BORDER -> {
                            val bColor = if (theme.borderColor != Color.Transparent) theme.borderColor else theme.textColor.copy(alpha = 0.25f)
                            // Outer
                            drawRect(
                                color = bColor,
                                topLeft = Offset(12.dp.toPx(), 12.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(w - 24.dp.toPx(), h - 24.dp.toPx()),
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                            // Inner
                            drawRect(
                                color = bColor.copy(alpha = 0.6f),
                                topLeft = Offset(16.dp.toPx(), 16.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(w - 32.dp.toPx(), h - 32.dp.toPx()),
                                style = Stroke(width = 0.8.dp.toPx())
                            )
                        }

                        PageBorderStyle.DECORATIVE_CORNERS -> {
                            val cColor = if (theme.borderColor != Color.Transparent) theme.borderColor else theme.accentColor.copy(alpha = 0.6f)
                            val cornerSize = 24.dp.toPx()
                            val inset = 16.dp.toPx()

                            // Top-Left
                            val pathTL = Path().apply {
                                moveTo(inset, inset + cornerSize)
                                lineTo(inset, inset)
                                lineTo(inset + cornerSize, inset)
                            }
                            drawPath(pathTL, color = cColor, style = Stroke(width = 2.dp.toPx()))

                            // Top-Right
                            val pathTR = Path().apply {
                                moveTo(w - inset - cornerSize, inset)
                                lineTo(w - inset, inset)
                                lineTo(w - inset, inset + cornerSize)
                            }
                            drawPath(pathTR, color = cColor, style = Stroke(width = 2.dp.toPx()))

                            // Bottom-Left
                            val pathBL = Path().apply {
                                moveTo(inset, h - inset - cornerSize)
                                lineTo(inset, h - inset)
                                lineTo(inset + cornerSize, h - inset)
                            }
                            drawPath(pathBL, color = cColor, style = Stroke(width = 2.dp.toPx()))

                            // Bottom-Right
                            val pathBR = Path().apply {
                                moveTo(w - inset - cornerSize, h - inset)
                                lineTo(w - inset, h - inset)
                                lineTo(w - inset, h - inset - cornerSize)
                            }
                            drawPath(pathBR, color = cColor, style = Stroke(width = 2.dp.toPx()))
                        }

                        PageBorderStyle.ROYAL_FRAME -> {
                            val rColor = if (theme.borderColor != Color.Transparent) theme.borderColor else Color(0xFFB8860B).copy(alpha = 0.5f)
                            drawRect(
                                color = rColor,
                                topLeft = Offset(14.dp.toPx(), 14.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(w - 28.dp.toPx(), h - 28.dp.toPx()),
                                style = Stroke(width = 1.8.dp.toPx())
                            )
                            drawCircle(
                                color = rColor,
                                radius = 4.dp.toPx(),
                                center = Offset(14.dp.toPx(), 14.dp.toPx())
                            )
                            drawCircle(
                                color = rColor,
                                radius = 4.dp.toPx(),
                                center = Offset(w - 14.dp.toPx(), 14.dp.toPx())
                            )
                            drawCircle(
                                color = rColor,
                                radius = 4.dp.toPx(),
                                center = Offset(14.dp.toPx(), h - 14.dp.toPx())
                            )
                            drawCircle(
                                color = rColor,
                                radius = 4.dp.toPx(),
                                center = Offset(w - 14.dp.toPx(), h - 14.dp.toPx())
                            )
                        }

                        PageBorderStyle.ROMANTIC_VINE -> {
                            val vColor = if (theme.borderColor != Color.Transparent) theme.borderColor else theme.accentColor.copy(alpha = 0.5f)
                            drawRect(
                                color = vColor,
                                topLeft = Offset(12.dp.toPx(), 12.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(w - 24.dp.toPx(), h - 24.dp.toPx()),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }

                        else -> {
                            // None or custom
                        }
                    }
                }
            }

            // 2. Main text content layer (Title & Content)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = customAppearance.marginPaddingDp.dp, vertical = 18.dp)
            ) {
                content()
            }

            // 3. Interactive Stickers layer
            stickers.forEach { sticker ->
                val isSelected = selectedStickerId == sticker.id
                val def = StickerLibrary.findDefinition(sticker.stickerId)

                // The sticker anchor (xPos/yPos) is the CENTER of its box, in page px.
                // One consistent clamp (0.02..0.98 of the page) for render and gesture,
                // so where the sticker is drawn is exactly where it is touched.
                val latestSticker by androidx.compose.runtime.rememberUpdatedState(sticker)
                val latestSave by androidx.compose.runtime.rememberUpdatedState(onStickerGestureEnd)
                val latestUpdate by androidx.compose.runtime.rememberUpdatedState(onUpdateSticker)
                val latestPageW by androidx.compose.runtime.rememberUpdatedState(pageWidthPx)
                val latestPageH by androidx.compose.runtime.rememberUpdatedState(pageHeightPx)
                val stickerBoxSizePx = with(androidx.compose.ui.platform.LocalDensity.current) { 72.dp.toPx() }
                val xPos = sticker.xPercent.coerceIn(0.02f, 0.98f) * pageWidthPx
                val yPos = sticker.yPercent.coerceIn(0.02f, 0.98f) * pageHeightPx

                Box(
                    modifier = Modifier
                        .offset { IntOffset((xPos - stickerBoxSizePx / 2f).roundToInt(), (yPos - stickerBoxSizePx / 2f).roundToInt()) }
                        .size(72.dp)
                        .pointerInput(sticker.id, isEditable) {
                            if (!isEditable) return@pointerInput
                            // Gesture loop: live values follow the finger with a stable
                            // grab offset; keys stay constant so the page resizing (IME,
                            // toolbar) can never restart a drag mid-flight. Persist once
                            // per gesture, not per move event.
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                onSelectSticker(sticker.id)
                                val w = latestPageW.coerceAtLeast(1f)
                                val h = latestPageH.coerceAtLeast(1f)
                                var live = latestSticker
                                do {
                                    val event = awaitPointerEvent()
                                    val pan = event.calculatePan()
                                    val zoom = event.calculateZoom()
                                    val rotation = event.calculateRotation()
                                    if (pan != Offset.Zero || zoom != 1f || rotation != 0f) {
                                        live = live.copy(
                                            xPercent = (live.xPercent + pan.x / w).coerceIn(0.02f, 0.98f),
                                            yPercent = (live.yPercent + pan.y / h).coerceIn(0.02f, 0.98f),
                                            scale = (live.scale * zoom).coerceIn(0.4f, 3f),
                                            rotation = (live.rotation + rotation) % 360f
                                        )
                                        latestUpdate(live)
                                        event.changes.forEach { it.consume() }
                                    }
                                } while (event.changes.any { it.pressed })
                                latestSave()
                            }
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (isEditable) {
                                onSelectSticker(if (isSelected) null else sticker.id)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (def.imagePath != null) {
                        // Sticker the user made from a photo or a drawing.
                        StickerArt(
                            def = def,
                            sizeDp = (44 * sticker.scale).dp,
                            modifier = Modifier
                                .rotate(sticker.rotation)
                                .alpha(sticker.opacity)
                                .testTag("sticker_${sticker.id}")
                        )
                    } else {
                    // Real physical sticker look:
                    // 1. Drop shadow (if enabled)
                    if (sticker.hasShadow) {
                        Text(
                            text = def.glyph,
                            fontSize = (32 * sticker.scale).sp,
                            color = Color.Black.copy(alpha = 0.22f),
                            modifier = Modifier
                                .offset(x = 1.8.dp, y = 2.4.dp)
                                .rotate(sticker.rotation)
                        )
                    }

                    // 2. White die-cut outline following the transparent shape (if enabled)
                    if (sticker.hasWhiteOutline) {
                        val d = sticker.outlineThickness.dp
                        // Multi-angle silhouette passes to wrap contours perfectly without rectangular box
                        listOf(
                            -d to -d, d to -d, -d to d, d to d,
                            0.dp to -d, 0.dp to d, -d to 0.dp, d to 0.dp
                        ).forEach { (ox, oy) ->
                            Text(
                                text = def.glyph,
                                fontSize = (32 * sticker.scale).sp,
                                color = Color.White,
                                modifier = Modifier
                                    .offset(x = ox, y = oy)
                                    .rotate(sticker.rotation)
                            )
                        }
                    }

                    // 3. Main sticker glyph with custom opacity
                    Text(
                        text = def.glyph,
                        fontSize = (32 * sticker.scale).sp,
                        modifier = Modifier
                            .rotate(sticker.rotation)
                            .alpha(sticker.opacity)
                            .testTag("sticker_${sticker.id}")
                    )
                    }

                    // Selection box & quick edit affordance
                    if (isSelected && isEditable) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .border(
                                    1.5.dp,
                                    theme.accentColor,
                                    RoundedCornerShape(8.dp)
                                )
                        )
                    }
                }

                // If selected, display a neat floating action capsule right above/below it
                if (isSelected && isEditable) {
                    // The capsule is placed from its OWN measured size. The old
                    // numbers (132 / 120 / 260) were guesses at that size, so it
                    // sat a different distance from the sticker on every device
                    // and jumped once it had been measured.
                    val capsuleHalf = stickerBoxSizePx / 2f
                    val gap = with(androidx.compose.ui.platform.LocalDensity.current) { 8.dp.toPx() }
                    var capsuleWidthPx by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0) }
                    var capsuleHeightPx by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(0) }
                    val measured = capsuleWidthPx > 0 && capsuleHeightPx > 0
                    val capsuleYOffset = if (!measured) {
                        -10_000f
                    } else if (yPos - capsuleHalf - gap - capsuleHeightPx >= 8f) {
                        yPos - capsuleHalf - gap - capsuleHeightPx
                    } else {
                        yPos + capsuleHalf + gap
                    }
                    val capsuleXOffset = if (measured) {
                        (xPos - capsuleWidthPx / 2f)
                            .coerceIn(8f, (pageWidthPx - capsuleWidthPx - 8f).coerceAtLeast(8f))
                    } else {
                        0f
                    }

                    Surface(
                        modifier = Modifier
                            .offset { IntOffset(capsuleXOffset.roundToInt(), capsuleYOffset.roundToInt()) }
                            .shadow(8.dp, RoundedCornerShape(20.dp))
                            .onSizeChanged { capsuleWidthPx = it.width; capsuleHeightPx = it.height }
                            .testTag("sticker_action_capsule"),
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF1E2124),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            // White Outline Toggle (ON/OFF)
                            Surface(
                                onClick = {
                                    onUpdateSticker(sticker.copy(hasWhiteOutline = !sticker.hasWhiteOutline))
                                    onStickerGestureEnd()
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (sticker.hasWhiteOutline) Color.White.copy(alpha = 0.25f) else Color.Transparent,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = AppStrings.stickerOutlineLabel(LocalAppLanguage.current),
                                        color = if (sticker.hasWhiteOutline) Color.White else Color.Gray,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Rotate +30°
                            IconButton(
                                onClick = {
                                    val newRot = (sticker.rotation + 30f) % 360f
                                    onUpdateSticker(sticker.copy(rotation = newRot))
                                    onStickerGestureEnd()
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.RotateRight,
                                    contentDescription = AppStrings.cdRotateSticker(),
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // Scale Up
                            IconButton(
                                onClick = {
                                    val newScale = (sticker.scale + 0.2f).coerceAtMost(2.5f)
                                    onUpdateSticker(sticker.copy(scale = newScale))
                                    onStickerGestureEnd()
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = AppStrings.cdEnlargeSticker(),
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // Scale Down
                            IconButton(
                                onClick = {
                                    val newScale = (sticker.scale - 0.2f).coerceAtLeast(0.5f)
                                    onUpdateSticker(sticker.copy(scale = newScale))
                                    onStickerGestureEnd()
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = AppStrings.cdShrinkSticker(),
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            if (!def.isCustom) {
                            // Duplicate
                            IconButton(
                                onClick = {
                                    val duplicated = sticker.copy(
                                        id = UUID.randomUUID().toString(),
                                        xPercent = (sticker.xPercent + 0.05f).coerceAtMost(0.9f),
                                        yPercent = (sticker.yPercent + 0.05f).coerceAtMost(0.9f)
                                    )
                                    onDuplicateSticker(duplicated)
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = AppStrings.cdDuplicateSticker(),
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }

                            }

                            // Delete
                            IconButton(
                                onClick = { onDeleteSticker(sticker.id) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = AppStrings.cdDeleteSticker(),
                                    tint = Color(0xFFFF6B6B),
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // Close / Done
                            IconButton(
                                onClick = { onSelectSticker(null) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = AppStrings.cdDoneEditingSticker(),
                                    tint = Color.LightGray,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Optional subtle footer: Page number / Word count
            if (customAppearance.showPageNumber) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "— 1 —",
                        color = theme.textColor.copy(alpha = 0.45f),
                        fontSize = 11.sp,
                        fontFamily = resolvedFontFamily
                    )
                }
            }
        }
    }
}
