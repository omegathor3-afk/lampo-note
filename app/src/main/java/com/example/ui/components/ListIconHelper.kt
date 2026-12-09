package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.AppLanguage

data class ListIconOption(val key: String, val label: String, val icon: ImageVector)

object ListIconHelper {
    val availableIcons = listOf(
        ListIconOption("AutoStories", "Stories", Icons.Default.AutoStories),
        ListIconOption("Work", "Work", Icons.Default.Work),
        ListIconOption("Lightbulb", "Ideas", Icons.Default.Lightbulb),
        ListIconOption("Waves", "Ocean", Icons.Default.Waves),
        ListIconOption("Star", "Cosmic", Icons.Default.Star),
        ListIconOption("RocketLaunch", "Future", Icons.Default.RocketLaunch),
        ListIconOption("Psychology", "Thoughts", Icons.Default.Psychology),
        ListIconOption("Favorite", "Personal", Icons.Default.Favorite),
        ListIconOption("Diamond", "Treasures", Icons.Default.Diamond),
        ListIconOption("Palette", "Creative", Icons.Default.Palette)
    )

    fun getLocalizedIconLabel(key: String, lang: AppLanguage): String {
        if (lang != AppLanguage.ARABIC) {
            return availableIcons.find { it.key == key }?.label ?: key
        }
        return when (key) {
            "AutoStories" -> "قصص"
            "Work" -> "عمل"
            "Lightbulb" -> "أفكار"
            "Waves" -> "محيط"
            "Star" -> "كوني"
            "RocketLaunch" -> "مستقبل"
            "Psychology" -> "خواطر"
            "Favorite" -> "شخصي"
            "Diamond" -> "كنوز"
            "Palette" -> "إبداعي"
            else -> key
        }
    }

    fun getLocalizedListName(name: String, lang: AppLanguage): String {
        if (lang != AppLanguage.ARABIC) return name
        val trimmed = name.trim()
        return when {
            trimmed.equals("Stories List", ignoreCase = true) -> "قائمة القصص"
            trimmed.equals("Stories", ignoreCase = true) -> "قصص"
            trimmed.equals("Notes", ignoreCase = true) -> "ملاحظات"
            trimmed.equals("Work", ignoreCase = true) -> "عمل"
            trimmed.equals("Ideas", ignoreCase = true) -> "أفكار"
            trimmed.equals("Personal", ignoreCase = true) -> "شخصي"
            trimmed.equals("Journal", ignoreCase = true) -> "يوميات"
            trimmed.equals("Books", ignoreCase = true) -> "كتب"
            trimmed.equals("Thoughts", ignoreCase = true) -> "خواطر"
            trimmed.equals("Reading", ignoreCase = true) -> "قراءة"
            trimmed.equals("Work List", ignoreCase = true) -> "قائمة العمل"
            trimmed.equals("Ideas List", ignoreCase = true) -> "قائمة الأفكار"
            trimmed.equals("Ocean Musings", ignoreCase = true) -> "تأملات المحيط"
            trimmed.equals("General", ignoreCase = true) -> "عام"
            trimmed.equals("Deep Stories List", ignoreCase = true) -> "قائمة القصص العميقة"
            trimmed.endsWith(" List", ignoreCase = true) -> {
                val prefix = trimmed.substring(0, trimmed.length - 5).trim()
                "قائمة " + when (prefix.lowercase()) {
                    "stories" -> "القصص"
                    "work" -> "العمل"
                    "ideas" -> "الأفكار"
                    "notes" -> "الملاحظات"
                    "books" -> "الكتب"
                    "personal" -> "الشخصية"
                    "thoughts" -> "الخواطر"
                    "reading" -> "القراءة"
                    else -> prefix
                }
            }
            else -> trimmed
        }
    }

    val availableColors = listOf(
        "#00F2FE", // Cyan
        "#9D4EDD", // Violet
        "#FFD166", // Gold
        "#4CC9F0", // Azure
        "#FF758F", // Coral
        "#06D6A0"  // Emerald
    )

    fun getIcon(key: String): ImageVector {
        return availableIcons.find { it.key == key }?.icon ?: Icons.Default.Star
    }

    fun parseColor(hex: String): Color {
        return try {
            Color(android.graphics.Color.parseColor(hex))
        } catch (e: Exception) {
            Color(0xFF00F2FE)
        }
    }
}
