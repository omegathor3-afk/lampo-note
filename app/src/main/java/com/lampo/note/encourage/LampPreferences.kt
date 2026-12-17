/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.encourage

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object LampPreferences {
    private val visible = MutableStateFlow(true)
    val isVisible = visible.asStateFlow()
    fun init(context: Context) {
        visible.value = context.getSharedPreferences("writing_companion", Context.MODE_PRIVATE).getBoolean("lamp_visible", true)
    }
    fun setVisible(context: Context, value: Boolean) {
        context.getSharedPreferences("writing_companion", Context.MODE_PRIVATE).edit().putBoolean("lamp_visible", value).apply()
        visible.value = value
    }
}
