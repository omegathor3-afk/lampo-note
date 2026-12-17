/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ai

import com.lampo.note.BuildConfig

/**
 * Whether a real Gemini model is wired into this build.
 *
 * The key is injected at build time. Without it, the writing assistant returns
 * local canned text, so the UI must not claim a model it does not have.
 */
object AiAvailability {
    val hasModel: Boolean =
        BuildConfig.GEMINI_API_KEY.isNotBlank() && BuildConfig.GEMINI_API_KEY != "MY_GEMINI_API_KEY"
}
