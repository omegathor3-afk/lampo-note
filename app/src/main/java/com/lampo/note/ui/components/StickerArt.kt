/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.lampo.note.book.StickerDefinition

/**
 * Draws a sticker: a glyph for the built-in library, or the saved image for a
 * sticker the user made from a photo or a drawing.
 */
@Composable
fun StickerArt(def: StickerDefinition, sizeDp: Dp, modifier: Modifier = Modifier) {
    val path = def.imagePath
    if (path != null) {
        val bitmap = remember(path) { BitmapFactory.decodeFile(path)?.asImageBitmap() }
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = def.name,
                modifier = modifier.size(sizeDp)
            )
            return
        }
    }
    Text(text = def.glyph, fontSize = (sizeDp.value * 0.78f).sp, modifier = modifier)
}
