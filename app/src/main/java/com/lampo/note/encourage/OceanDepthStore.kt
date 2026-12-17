/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.encourage

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Arrival starts on land. Later open days earn one step; writing days earn two. */
object OceanDepthStore {
    private val value = MutableStateFlow(0)
    val metres = value.asStateFlow()
    private fun today() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    fun visit(context: Context, date: String = today()) = update(context, date, false)
    fun recordWriting(context: Context, date: String = today()) = update(context, date, true)
    private fun update(context: Context, date: String, writing: Boolean) {
        val prefs = context.getSharedPreferences("ocean_depth", Context.MODE_PRIVATE)
        val arrival = prefs.getString("arrival", null) ?: date
        val opens = prefs.getStringSet("opened_dates", emptySet()).orEmpty().toMutableSet()
        val written = prefs.getStringSet("written_dates", emptySet()).orEmpty().toMutableSet()
        opens.add(date)
        if (writing) written.add(date)
        val calculated = opens.sumOf { if (it in written) 2 else if (it == arrival) 0 else 1 }
        val depth = maxOf(prefs.getInt("metres", 0), calculated)
        prefs.edit().putString("arrival", arrival).putStringSet("opened_dates", opens)
            .putStringSet("written_dates", written).putInt("metres", depth).commit()
        value.value = depth
    }
    fun zone(metres: Int): Int = when {
        metres <= 0 -> 0
        metres < 7 -> 1
        metres < 30 -> 2
        metres < 100 -> 3
        metres < 365 -> 4
        else -> 5
    }
}
