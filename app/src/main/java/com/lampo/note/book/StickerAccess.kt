/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.book

import android.content.Context

/** Permanent, per-sticker rewards. Starter pack is the first catalogue category. */
object StickerAccess {
    fun isFree(id: String): Boolean = StickerLibrary.allStickers.any { it.id == id && it.category == "Cute" }
    fun isUnlocked(context: Context, id: String): Boolean = isFree(id) ||
        context.getSharedPreferences("sticker_rewards", Context.MODE_PRIVATE).getBoolean(id, false)
    fun grant(context: Context, id: String) {
        context.getSharedPreferences("sticker_rewards", Context.MODE_PRIVATE).edit().putBoolean(id, true).apply()
    }
}
