package com.example.encourage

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
