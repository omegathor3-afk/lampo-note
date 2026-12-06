package com.example.encourage

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Each distinct day after arrival adds one metre. Missed days never subtract. */
object OceanDepthStore {
    private val value = MutableStateFlow(0)
    val metres = value.asStateFlow()
    fun visit(context: Context) {
        value.value = context.getSharedPreferences("ocean_depth", Context.MODE_PRIVATE).getInt("metres", 0)
    }
    fun recordWriting(context: Context, date: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())) {
        val prefs = context.getSharedPreferences("ocean_depth", Context.MODE_PRIVATE)
        val days = prefs.getStringSet("visited_dates", emptySet()).orEmpty().toMutableSet()
        days.add(date)
        val depth = maxOf(prefs.getInt("metres", 0), days.size)
        prefs.edit().putStringSet("visited_dates", days).putInt("metres", depth).commit()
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
