/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.book

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

/**
 * Identifiers for all book page themes.
 * These style strictly the book/writing page surface without affecting the general application UI.
 */
enum class BookPageThemeId(val key: String, val displayName: String, val category: String) {
    CLASSIC("classic", "Classic White", "Standard"),
    OLD_BOOK("old_book", "Old Book", "Historical"),
    YELLOWED("yellowed", "Yellowed Paper", "Historical"),
    VINTAGE("vintage", "Vintage Antique", "Historical"),
    FEMININE("feminine", "Feminine Blush", "Soft & Elegant"),
    ROMANTIC("romantic", "Romantic Rose", "Soft & Elegant"),
    DARK_BOOK("dark_book", "Dark Book", "Modern & E-Ink"),
    MODERN("modern", "Modern Clean", "Standard"),
    DIGITAL("digital", "Digital E-Reader", "Modern & E-Ink"),
    NOTEBOOK("notebook", "Ruled Notebook", "Everyday"),
    DIARY("diary", "Personal Diary", "Everyday"),
    FANTASY("fantasy", "Fantasy Grimoire", "Atmospheric"),
    ROYAL("royal", "Royal Parchment", "Atmospheric"),
    MINIMAL("minimal", "Pure Minimal", "Standard"),
    PARCHMENT("parchment", "Ancient Parchment", "Atmospheric"),
    MANUSCRIPT("manuscript", "Typeset Manuscript", "Historical"),
    VINTAGE_LINEN("vintage", "Vintage Linen", "Historical"),
    CARTOON_2D("cartoon_2d", "2D Cartoon Paper", "2D Cartoon & Vibes"),
    DARK_WOOD("dark_wood", "DarkWood Forest", "2D Cartoon & Vibes"),
    FIGHTING("fighting", "Fighting Arena", "2D Cartoon & Vibes"),
    CINEMATIC("cinematic", "Cinematic Script", "2D Cartoon & Vibes"),
    GIRL_KAWAII("girl", "Girl Magic & Sparkle", "2D Cartoon & Vibes"),
    COMIC_POP("comic_pop", "2D Comic Book Pop", "2D Cartoon & Vibes");

    companion object {
        fun fromKey(key: String): BookPageThemeId {
            if (key.equals("vintage_linen", ignoreCase = true)) return VINTAGE_LINEN
            return entries.find { it.key.equals(key, ignoreCase = true) } ?: CLASSIC
        }

        /** Themes that stay free in every build; all others sit behind the PAPER_THEMES premium gate. */
        val FREE_THEME_KEYS: Set<String> = setOf(
            "classic", "modern", "minimal", "dark_book", "notebook", "diary", "old_book", "yellowed"
        )

        fun isPremiumTheme(id: BookPageThemeId): Boolean = id.key.lowercase() !in FREE_THEME_KEYS
    }
}

enum class PageBorderStyle {
    NONE,
    SUBTLE_BORDER,
    VINTAGE_DOUBLE_BORDER,
    DECORATIVE_CORNERS,
    ROYAL_FRAME,
    ROMANTIC_VINE,
    NOTEBOOK_MARGIN
}

data class BookPageThemeData(
    val id: BookPageThemeId,
    val name: String,
    val description: String,
    val paperColor: Color,
    val paperGradientEnd: Color? = null,
    val textColor: Color,
    val titleColor: Color,
    val accentColor: Color,
    val fontFamily: FontFamily,
    val borderStyle: PageBorderStyle = PageBorderStyle.NONE,
    val borderColor: Color = Color.Transparent,
    val showRuledLinesDefault: Boolean = false,
    val ruledLineColor: Color = Color.Transparent,
    val defaultFontSize: TextUnit = 16.sp,
    val defaultLineSpacingFactor: Float = 1.6f,
    val defaultMargin: Dp = 22.dp
)

object BookPageThemeRegistry {

    val allThemes: List<BookPageThemeData> = listOf(
        // 1. Classic / New
        BookPageThemeData(
            id = BookPageThemeId.CLASSIC,
            name = "Classic / New",
            description = "Clean modern warm-white paper for focused writing",
            paperColor = Color(0xFFFDFDFD),
            paperGradientEnd = Color(0xFFF7F7F6),
            textColor = Color(0xFF1F2421),
            titleColor = Color(0xFF111413),
            accentColor = Color(0xFF3A6073),
            fontFamily = FontFamily.Serif,
            borderStyle = PageBorderStyle.SUBTLE_BORDER,
            borderColor = Color(0x15000000)
        ),

        // 2. Old Book
        BookPageThemeData(
            id = BookPageThemeId.OLD_BOOK,
            name = "Old Book",
            description = "Aged book leaves with warm antique patina",
            paperColor = Color(0xFFF4ECD8),
            paperGradientEnd = Color(0xFFEADBBE),
            textColor = Color(0xFF332211),
            titleColor = Color(0xFF221105),
            accentColor = Color(0xFF8B5A2B),
            fontFamily = FontFamily.Serif,
            borderStyle = PageBorderStyle.VINTAGE_DOUBLE_BORDER,
            borderColor = Color(0x358B5A2B)
        ),

        // 3. Yellowed Paper
        BookPageThemeData(
            id = BookPageThemeId.YELLOWED,
            name = "Yellowed Paper",
            description = "Warm sun-aged paper with gentle nostalgic warmth",
            paperColor = Color(0xFFFFF7D6),
            paperGradientEnd = Color(0xFFF4E9BA),
            textColor = Color(0xFF2B261D),
            titleColor = Color(0xFF1D1810),
            accentColor = Color(0xFF9E782F),
            fontFamily = FontFamily.Serif,
            borderStyle = PageBorderStyle.SUBTLE_BORDER,
            borderColor = Color(0x209E782F)
        ),

        // 4. Vintage
        BookPageThemeData(
            id = BookPageThemeId.VINTAGE_LINEN,
            name = "Vintage Linen",
            description = "Nostalgic antique paper with decorative corner flourishes",
            paperColor = Color(0xFFEFE6D5),
            paperGradientEnd = Color(0xFFE2D5BE),
            textColor = Color(0xFF2E2219),
            titleColor = Color(0xFF20150D),
            accentColor = Color(0xFF7A431D),
            fontFamily = FontFamily.Serif,
            borderStyle = PageBorderStyle.DECORATIVE_CORNERS,
            borderColor = Color(0x407A431D)
        ),

        // 5. Feminine / Girly
        BookPageThemeData(
            id = BookPageThemeId.FEMININE,
            name = "Feminine & Soft",
            description = "Soft blush rosewater paper with delicate rose borders",
            paperColor = Color(0xFFFFF5F7),
            paperGradientEnd = Color(0xFFFCE9EE),
            textColor = Color(0xFF3D2631),
            titleColor = Color(0xFF5A1E38),
            accentColor = Color(0xFFD4728C),
            fontFamily = FontFamily.Serif,
            borderStyle = PageBorderStyle.ROMANTIC_VINE,
            borderColor = Color(0x35D4728C)
        ),

        // 6. Romantic
        BookPageThemeData(
            id = BookPageThemeId.ROMANTIC,
            name = "Romantic",
            description = "Velvet petal tint with poetic warmth",
            paperColor = Color(0xFFFAF0F2),
            paperGradientEnd = Color(0xFFF3DEE3),
            textColor = Color(0xFF3A1C28),
            titleColor = Color(0xFF4F122B),
            accentColor = Color(0xFFC85A78),
            fontFamily = FontFamily.Serif,
            borderStyle = PageBorderStyle.ROMANTIC_VINE,
            borderColor = Color(0x40C85A78)
        ),

        // 7. Dark Book
        BookPageThemeData(
            id = BookPageThemeId.DARK_BOOK,
            name = "Dark Book",
            description = "Deep charcoal book paper designed for serene night writing",
            paperColor = Color(0xFF1E2124),
            paperGradientEnd = Color(0xFF16181B),
            textColor = Color(0xFFE3E5E8),
            titleColor = Color(0xFFF8F9FA),
            accentColor = Color(0xFF88A0B8),
            fontFamily = FontFamily.Serif,
            borderStyle = PageBorderStyle.SUBTLE_BORDER,
            borderColor = Color(0x25FFFFFF)
        ),

        // 8. Modern
        BookPageThemeData(
            id = BookPageThemeId.MODERN,
            name = "Modern",
            description = "Minimalist architect paper with crisp Swiss typography",
            paperColor = Color(0xFFFAFAFC),
            paperGradientEnd = Color(0xFFF2F3F7),
            textColor = Color(0xFF111827),
            titleColor = Color(0xFF030712),
            accentColor = Color(0xFF2563EB),
            fontFamily = FontFamily.SansSerif,
            borderStyle = PageBorderStyle.NONE
        ),

        // 9. Digital / Electronic
        BookPageThemeData(
            id = BookPageThemeId.DIGITAL,
            name = "Digital E-Reader",
            description = "Crisp e-ink tablet display with high contrast and zero glare",
            paperColor = Color(0xFFEAECE8),
            paperGradientEnd = Color(0xFFE2E4E0),
            textColor = Color(0xFF141716),
            titleColor = Color(0xFF000000),
            accentColor = Color(0xFF3A4B40),
            fontFamily = FontFamily.Serif,
            borderStyle = PageBorderStyle.SUBTLE_BORDER,
            borderColor = Color(0x20000000)
        ),

        // 10. Notebook
        BookPageThemeData(
            id = BookPageThemeId.NOTEBOOK,
            name = "Ruled Notebook",
            description = "School notebook paper with calming horizontal guidelines",
            paperColor = Color(0xFFFCFDFE),
            paperGradientEnd = Color(0xFFF5F8FC),
            textColor = Color(0xFF1E293B),
            titleColor = Color(0xFF0F172A),
            accentColor = Color(0xFF3B82F6),
            fontFamily = FontFamily.SansSerif,
            borderStyle = PageBorderStyle.NOTEBOOK_MARGIN,
            borderColor = Color(0x30E11D48),
            showRuledLinesDefault = true,
            ruledLineColor = Color(0x203B82F6)
        ),

        // 11. Diary
        BookPageThemeData(
            id = BookPageThemeId.DIARY,
            name = "Personal Diary",
            description = "Intimate journal leaf with soft pastel header frame",
            paperColor = Color(0xFFFFFBF5),
            paperGradientEnd = Color(0xFFF9F3E8),
            textColor = Color(0xFF332924),
            titleColor = Color(0xFF241B17),
            accentColor = Color(0xFFB4654A),
            fontFamily = FontFamily.Serif,
            borderStyle = PageBorderStyle.SUBTLE_BORDER,
            borderColor = Color(0x30B4654A),
            showRuledLinesDefault = true,
            ruledLineColor = Color(0x18B4654A)
        ),

        // 12. Fantasy
        BookPageThemeData(
            id = BookPageThemeId.FANTASY,
            name = "Fantasy Grimoire",
            description = "Antique mystic tome page with starry gold accents",
            paperColor = Color(0xFFF7F2E7),
            paperGradientEnd = Color(0xFFEDE4D0),
            textColor = Color(0xFF241B2B),
            titleColor = Color(0xFF160F1E),
            accentColor = Color(0xFF8A5A9E),
            fontFamily = FontFamily.Serif,
            borderStyle = PageBorderStyle.DECORATIVE_CORNERS,
            borderColor = Color(0x458A5A9E)
        ),

        // 13. Royal
        BookPageThemeData(
            id = BookPageThemeId.ROYAL,
            name = "Royal Parchment",
            description = "Regal gilded stationery with refined heraldic border",
            paperColor = Color(0xFFFAF7EE),
            paperGradientEnd = Color(0xFFF0E9D4),
            textColor = Color(0xFF26211A),
            titleColor = Color(0xFF18130E),
            accentColor = Color(0xFFB8860B),
            fontFamily = FontFamily.Serif,
            borderStyle = PageBorderStyle.ROYAL_FRAME,
            borderColor = Color(0x50B8860B)
        ),

        // 14. Minimal
        BookPageThemeData(
            id = BookPageThemeId.MINIMAL,
            name = "Minimal",
            description = "Pure distraction-free canvas without decorations",
            paperColor = Color(0xFFFFFFFF),
            textColor = Color(0xFF111111),
            titleColor = Color(0xFF000000),
            accentColor = Color(0xFF555555),
            fontFamily = FontFamily.SansSerif,
            borderStyle = PageBorderStyle.NONE
        ),

        // 15. Parchment
        BookPageThemeData(
            id = BookPageThemeId.PARCHMENT,
            name = "Parchment Scroll",
            description = "Textured ancient scroll appearance with rich brown ink",
            paperColor = Color(0xFFF3E7CA),
            paperGradientEnd = Color(0xFFE5D4AF),
            textColor = Color(0xFF382312),
            titleColor = Color(0xFF241407),
            accentColor = Color(0xFF7A4A21),
            fontFamily = FontFamily.Serif,
            borderStyle = PageBorderStyle.VINTAGE_DOUBLE_BORDER,
            borderColor = Color(0x407A4A21)
        ),

        // 16. Newspaper / Manuscript
        BookPageThemeData(
            id = BookPageThemeId.MANUSCRIPT,
            name = "Typeset Manuscript",
            description = "Editorial typeset look inspired by literary journals",
            paperColor = Color(0xFFF5F4EE),
            paperGradientEnd = Color(0xFFEBE9E1),
            textColor = Color(0xFF1A1A1A),
            titleColor = Color(0xFF0D0D0D),
            accentColor = Color(0xFF4A5568),
            fontFamily = FontFamily.Serif,
            borderStyle = PageBorderStyle.SUBTLE_BORDER,
            borderColor = Color(0x25000000)
        ),

        // 17. 2D Cartoon Paper
        BookPageThemeData(
            id = BookPageThemeId.CARTOON_2D,
            name = "2D Cartoon World",
            description = "Playful 2D cel-shaded sky-tint paper with bold cartoon outline frame",
            paperColor = Color(0xFFF4FAFF),
            paperGradientEnd = Color(0xFFE6F4FF),
            textColor = Color(0xFF14213D),
            titleColor = Color(0xFF0077B6),
            accentColor = Color(0xFFFF9F1C),
            fontFamily = FontFamily.SansSerif,
            borderStyle = PageBorderStyle.VINTAGE_DOUBLE_BORDER,
            borderColor = Color(0x550096FF)
        ),

        // 18. DarkWood Forest
        BookPageThemeData(
            id = BookPageThemeId.DARK_WOOD,
            name = "DarkWood Forest",
            description = "Deep mystic woodland bark page with glowing amber lantern ink",
            paperColor = Color(0xFF1C130C),
            paperGradientEnd = Color(0xFF120C07),
            textColor = Color(0xFFFEF3C7),
            titleColor = Color(0xFFFBBF24),
            accentColor = Color(0xFF4ADE80),
            fontFamily = FontFamily.Serif,
            borderStyle = PageBorderStyle.DECORATIVE_CORNERS,
            borderColor = Color(0x55D97706)
        ),

        // 19. Fighting Arena
        BookPageThemeData(
            id = BookPageThemeId.FIGHTING,
            name = "Fighting Arena",
            description = "High-energy crimson & ember battle manuscript for action writing",
            paperColor = Color(0xFF21090C),
            paperGradientEnd = Color(0xFF140406),
            textColor = Color(0xFFFFF5F5),
            titleColor = Color(0xFFFFB703),
            accentColor = Color(0xFFFF2A2A),
            fontFamily = FontFamily.SansSerif,
            borderStyle = PageBorderStyle.ROYAL_FRAME,
            borderColor = Color(0x66FF2A2A)
        ),

        // 20. Cinematic Director
        BookPageThemeData(
            id = BookPageThemeId.CINEMATIC,
            name = "Cinematic Script",
            description = "Hollywood widescreen teal-and-amber director's screenplay page",
            paperColor = Color(0xFF0F1722),
            paperGradientEnd = Color(0xFF090E16),
            textColor = Color(0xFFF8FAFC),
            titleColor = Color(0xFFF59E0B),
            accentColor = Color(0xFF38BDF8),
            fontFamily = FontFamily.Monospace,
            borderStyle = PageBorderStyle.SUBTLE_BORDER,
            borderColor = Color(0x4538BDF8)
        ),

        // 21. Girl Magic & Sparkle
        BookPageThemeData(
            id = BookPageThemeId.GIRL_KAWAII,
            name = "Girl Magic & Sparkle",
            description = "Sweet pastel strawberry-blush diary page with cute ribbon borders",
            paperColor = Color(0xFFFFF5FA),
            paperGradientEnd = Color(0xFFFFE8F3),
            textColor = Color(0xFF4A1030),
            titleColor = Color(0xFFFF2E93),
            accentColor = Color(0xFFC026D3),
            fontFamily = FontFamily.Serif,
            borderStyle = PageBorderStyle.ROMANTIC_VINE,
            borderColor = Color(0x55FF2E93),
            showRuledLinesDefault = true,
            ruledLineColor = Color(0x22FF2E93)
        ),

        // 22. 2D Comic Book Pop
        BookPageThemeData(
            id = BookPageThemeId.COMIC_POP,
            name = "2D Comic Book Pop",
            description = "Vibrant comic-strip cream panel with pop-art ink contrast",
            paperColor = Color(0xFFFFFBE6),
            paperGradientEnd = Color(0xFFFFF3BF),
            textColor = Color(0xFF111111),
            titleColor = Color(0xFFFF0055),
            accentColor = Color(0xFF00BBF9),
            fontFamily = FontFamily.SansSerif,
            borderStyle = PageBorderStyle.VINTAGE_DOUBLE_BORDER,
            borderColor = Color(0x661D3557)
        )
    )

    fun getTheme(themeId: BookPageThemeId): BookPageThemeData {
        return allThemes.find { it.id == themeId } ?: allThemes.first()
    }

    fun getTheme(idKey: String): BookPageThemeData {
        val themeId = BookPageThemeId.fromKey(idKey)
        return allThemes.find { it.id == themeId } ?: allThemes.first()
    }
}

/**
 * Fine-grained customization settings for the current book page.
 */
data class PageCustomAppearance(
    val fontType: String = "Serif", // "Serif", "Sans", "Monospace", "Cursive"
    val fontSizeSp: Float = 16f,
    val lineSpacingMultiplier: Float = 1.6f,
    val marginPaddingDp: Int = 22,
    val showRuledLines: Boolean = false,
    val showBorders: Boolean = true,
    val showPageNumber: Boolean = false,
    val showWordCount: Boolean = false
) {
    fun toJson(): String {
        val json = JSONObject()
        json.put("fontType", fontType)
        json.put("fontSizeSp", fontSizeSp.toDouble())
        json.put("lineSpacingMultiplier", lineSpacingMultiplier.toDouble())
        json.put("marginPaddingDp", marginPaddingDp)
        json.put("showRuledLines", showRuledLines)
        json.put("showBorders", showBorders)
        json.put("showPageNumber", showPageNumber)
        json.put("showWordCount", showWordCount)
        return json.toString()
    }

    companion object {
        fun fromJson(jsonStr: String?): PageCustomAppearance {
            if (jsonStr.isNullOrBlank()) return PageCustomAppearance()
            return try {
                val json = JSONObject(jsonStr)
                PageCustomAppearance(
                    fontType = json.optString("fontType", "Serif"),
                    fontSizeSp = json.optDouble("fontSizeSp", 16.0).toFloat(),
                    lineSpacingMultiplier = json.optDouble("lineSpacingMultiplier", 1.6).toFloat(),
                    marginPaddingDp = json.optInt("marginPaddingDp", 22),
                    showRuledLines = json.optBoolean("showRuledLines", false),
                    showBorders = json.optBoolean("showBorders", true),
                    showPageNumber = json.optBoolean("showPageNumber", false),
                    showWordCount = json.optBoolean("showWordCount", false)
                )
            } catch (_: Exception) {
                PageCustomAppearance()
            }
        }
    }
}
