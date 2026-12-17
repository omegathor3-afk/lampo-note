/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.monetization

import android.content.Context

/** FOSS build: no ad network. */
object BannerAdDisplayManager {
    fun initialize(context: Context, onComplete: (() -> Unit)? = null) { onComplete?.invoke() }
}
