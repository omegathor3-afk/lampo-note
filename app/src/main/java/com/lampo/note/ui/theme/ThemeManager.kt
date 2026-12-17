/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.ui.theme

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.lampo.note.data.db.AppDatabase
import com.lampo.note.data.model.AppSettingEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class VibeCategory(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val emoji: String
) {
    ALL("all", "All Vibes", "كل الأجواء", "✨"),
    CARTOON_2D("cartoon_2d", "2D Cartoon", "كرتون 2D", "🎨"),
    DARK_WOOD("dark_wood", "DarkWood & Mystic", "الغابة المظلمة", "🌲"),
    FIGHTING_ACTION("fighting", "Fighting & Action", "قتال وأكشن", "🥊"),
    CINEMATIC_FILM("cinematic", "Cinematic", "سينمائي", "🎬"),
    GIRL_KAWAII("girl", "Girl & Kawaii", "بناتي وكاواي", "🎀"),
    COSMIC_CHILL("cosmic", "Cosmic & Lo-Fi", "فضاء ولو-فاي", "🌌");

    /** Chip label in the app's own language, not the device language. */
    fun titleFor(lang: com.lampo.note.ui.AppLanguage): String = when (lang) {
        com.lampo.note.ui.AppLanguage.ARABIC -> titleAr
        com.lampo.note.ui.AppLanguage.GERMAN -> when (this) {
            ALL -> "Alle Stimmungen"
            CARTOON_2D -> "2D-Cartoon"
            DARK_WOOD -> "Dunkles Holz & Mystik"
            FIGHTING_ACTION -> "Kampf & Action"
            CINEMATIC_FILM -> "Filmisch"
            GIRL_KAWAII -> "Mädchen & Kawaii"
            COSMIC_CHILL -> "Kosmisch & Lo-Fi"
        }
        com.lampo.note.ui.AppLanguage.SPANISH -> when (this) {
            ALL -> "Todas las vibras"
            CARTOON_2D -> "Dibujo 2D"
            DARK_WOOD -> "Madera oscura y mística"
            FIGHTING_ACTION -> "Lucha y acción"
            CINEMATIC_FILM -> "Cinemático"
            GIRL_KAWAII -> "Chicas y kawaii"
            COSMIC_CHILL -> "Cósmico y Lo-Fi"
        }
        com.lampo.note.ui.AppLanguage.FRENCH -> when (this) {
            ALL -> "Toutes les ambiances"
            CARTOON_2D -> "Dessin 2D"
            DARK_WOOD -> "Bois sombre et mysticisme"
            FIGHTING_ACTION -> "Combat et action"
            CINEMATIC_FILM -> "Cinématographique"
            GIRL_KAWAII -> "Filles et kawaii"
            COSMIC_CHILL -> "Cosmique et Lo-Fi"
        }
        com.lampo.note.ui.AppLanguage.JAPANESE -> when (this) {
            ALL -> "すべての雰囲気"
            CARTOON_2D -> "2Dアニメ"
            DARK_WOOD -> "ダークウッドと神秘"
            FIGHTING_ACTION -> "格闘とアクション"
            CINEMATIC_FILM -> "シネマティック"
            GIRL_KAWAII -> "ガーリー＆カワイイ"
            COSMIC_CHILL -> "コズミック＆ローファイ"
        }
        else -> titleEn
    }
}

enum class VibeSceneStyle {
    COSMIC_OCEAN,
    CARTOON_2D,
    DARK_WOOD,
    FIGHTING,
    CINEMATIC,
    GIRL,
    COMIC_POP,
    LOFI_RAIN,
    SAMURAI_MOON,
    VAPORWAVE_GRID
}

enum class AppTheme(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val surfaceColor: Color,
    val cardColor: Color,
    val cardBorderColor: Color,
    val backgroundColor: Color,
    val accentColor: Color,
    val textPrimaryColor: Color,
    val textMutedColor: Color,
    val isLight: Boolean = false,
    val vibeCategory: VibeCategory = VibeCategory.COSMIC_CHILL,
    val sceneStyle: VibeSceneStyle = VibeSceneStyle.COSMIC_OCEAN,
    val vibeEmoji: String = "✨",
    val subtitleEn: String = "Atmospheric writing sanctuary",
    val subtitleAr: String = "بيئة كتابة ملهمة"
) {
    // =========================================================================
    // FEATURED SIGNATURE VIBES (DarkWood, Fighting, Cinematic, Girl, 2D Cartoon)
    // =========================================================================
    DARK_WOOD(
        id = "dark_wood",
        titleEn = "DarkWood Forest",
        titleAr = "الغابة المظلمة (DarkWood)",
        primaryColor = Color(0xFFD97706),
        secondaryColor = Color(0xFF4ADE80),
        surfaceColor = Color(0xFF1A120B),
        cardColor = Color(0xFF261A10),
        cardBorderColor = Color(0xFF452E1C),
        backgroundColor = Color(0xFF0D0805),
        accentColor = Color(0xFFFBBF24),
        textPrimaryColor = Color(0xFFFEF3C7),
        textMutedColor = Color(0xFFB49B7E),
        isLight = false,
        vibeCategory = VibeCategory.DARK_WOOD,
        sceneStyle = VibeSceneStyle.DARK_WOOD,
        vibeEmoji = "🌲",
        subtitleEn = "2D twisted ancient woods, glowing fireflies & amber lantern mist",
        subtitleAr = "أشجار الغابة المظلمة 2D مع اليراعات المضيئة وضباب الفوانيس"
    ),
    FIGHTING(
        id = "fighting",
        titleEn = "Fighting Arena",
        titleAr = "حلبة القتال (Fighting)",
        primaryColor = Color(0xFFFF2A2A),
        secondaryColor = Color(0xFFFFB703),
        surfaceColor = Color(0xFF21090C),
        cardColor = Color(0xFF330E14),
        cardBorderColor = Color(0xFF661A26),
        backgroundColor = Color(0xFF120305),
        accentColor = Color(0xFFFF8800),
        textPrimaryColor = Color(0xFFFFF5F5),
        textMutedColor = Color(0xFFE5A3A3),
        isLight = false,
        vibeCategory = VibeCategory.FIGHTING_ACTION,
        sceneStyle = VibeSceneStyle.FIGHTING,
        vibeEmoji = "🥊",
        subtitleEn = "2D arcade battle aura, rising ki flames, speed lines & ember sparks",
        subtitleAr = "طاقة قتالية مشتعلة 2D وخطوط سرعة وشرر متطاير"
    ),
    CINEMATIC(
        id = "cinematic",
        titleEn = "Cinematic Director",
        titleAr = "سينمائي هوليوود (Cinematic)",
        primaryColor = Color(0xFFF59E0B),
        secondaryColor = Color(0xFF06B6D4),
        surfaceColor = Color(0xFF0F1722),
        cardColor = Color(0xFF172334),
        cardBorderColor = Color(0xFF2B425E),
        backgroundColor = Color(0xFF060A10),
        accentColor = Color(0xFF38BDF8),
        textPrimaryColor = Color(0xFFF8FAFC),
        textMutedColor = Color(0xFF94A3B8),
        isLight = false,
        vibeCategory = VibeCategory.CINEMATIC_FILM,
        sceneStyle = VibeSceneStyle.CINEMATIC,
        vibeEmoji = "🎬",
        subtitleEn = "Anamorphic teal & orange lens flare, spotlight beams & golden bokeh",
        subtitleAr = "إضاءة سينمائية احترافية مع أشعة البروجكتور وتوهج العدسات"
    ),
    GIRL(
        id = "girl",
        titleEn = "Girl Magic & Sparkle",
        titleAr = "عالم البنات السحري (Girl)",
        primaryColor = Color(0xFFFF2E93),
        secondaryColor = Color(0xFFFF9EBB),
        surfaceColor = Color(0xFFFFECF4),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFFFFB8D9),
        backgroundColor = Color(0xFFFFF5FA),
        accentColor = Color(0xFFC026D3),
        textPrimaryColor = Color(0xFF4A1030),
        textMutedColor = Color(0xFF9E507B),
        isLight = true,
        vibeCategory = VibeCategory.GIRL_KAWAII,
        sceneStyle = VibeSceneStyle.GIRL,
        vibeEmoji = "🎀",
        subtitleEn = "Cute 2D floating hearts, ribbons, glossy sparkles & pastel clouds",
        subtitleAr = "قلوب كرتونية 2D، فيونكات، بريق سحري وسحب وردية"
    ),
    CARTOON_2D(
        id = "cartoon_2d",
        titleEn = "2D Cartoon World",
        titleAr = "عالم الكرتون ثنائي الأبعاد 2D",
        primaryColor = Color(0xFF0096FF),
        secondaryColor = Color(0xFFFFB703),
        surfaceColor = Color(0xFFEBF7FF),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFF70C4FF),
        backgroundColor = Color(0xFFF4FAFF),
        accentColor = Color(0xFFFF4D6D),
        textPrimaryColor = Color(0xFF14213D),
        textMutedColor = Color(0xFF526D82),
        isLight = true,
        vibeCategory = VibeCategory.CARTOON_2D,
        sceneStyle = VibeSceneStyle.CARTOON_2D,
        vibeEmoji = "🎨",
        subtitleEn = "Cel-shaded 2D puffy clouds, bold outlines, hills & bouncy stars",
        subtitleAr = "سحب وتلال كرتونية 2D ملونة بخطوط واضحة ونجوم مرحة"
    ),

    // =========================================================================
    // 2D CARTOON & ANIME VIBES
    // =========================================================================
    COMIC_POP_2D(
        id = "comic_pop_2d",
        titleEn = "2D Comic Book Pop",
        titleAr = "كوميكس بوب آرت 2D",
        primaryColor = Color(0xFFFF0055),
        secondaryColor = Color(0xFFFFD60A),
        surfaceColor = Color(0xFFFFFBE6),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFF1D3557),
        backgroundColor = Color(0xFFFFF8D6),
        accentColor = Color(0xFF00BBF9),
        textPrimaryColor = Color(0xFF111111),
        textMutedColor = Color(0xFF4A4E69),
        isLight = true,
        vibeCategory = VibeCategory.CARTOON_2D,
        sceneStyle = VibeSceneStyle.COMIC_POP,
        vibeEmoji = "💥",
        subtitleEn = "Bold comic panels, halftone dots & pop-art action bursts",
        subtitleAr = "قصص مصورة كوميكس 2D مع نقاط الهافتون وألوان البوب"
    ),
    ANIME_SHONEN_2D(
        id = "anime_shonen_2d",
        titleEn = "2D Anime Shonen Spirit",
        titleAr = "أنمي شونين حماسي 2D",
        primaryColor = Color(0xFFFF6D00),
        secondaryColor = Color(0xFF00B4D8),
        surfaceColor = Color(0xFF12182B),
        cardColor = Color(0xFF1C2541),
        cardBorderColor = Color(0xFF3A506B),
        backgroundColor = Color(0xFF0B0E1A),
        accentColor = Color(0xFFFFBE0B),
        textPrimaryColor = Color(0xFFF8F9FA),
        textMutedColor = Color(0xFFA9BCD0),
        isLight = false,
        vibeCategory = VibeCategory.CARTOON_2D,
        sceneStyle = VibeSceneStyle.FIGHTING,
        vibeEmoji = "⚡",
        subtitleEn = "2D cel-shaded anime aura, power lightning & sunset spirit",
        subtitleAr = "هالة أنمي ثنائية الأبعاد مع طاقة البرق والحماس"
    ),
    COZY_TOON_CAFE(
        id = "cozy_toon_cafe",
        titleEn = "2D Cozy Toon Cafe",
        titleAr = "مقهى الكرتون الدافئ 2D",
        primaryColor = Color(0xFFD97706),
        secondaryColor = Color(0xFF10B981),
        surfaceColor = Color(0xFFFFF7ED),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFFFED7AA),
        backgroundColor = Color(0xFFFFFAF3),
        accentColor = Color(0xFFEA580C),
        textPrimaryColor = Color(0xFF431407),
        textMutedColor = Color(0xFF9A6B4C),
        isLight = true,
        vibeCategory = VibeCategory.CARTOON_2D,
        sceneStyle = VibeSceneStyle.CARTOON_2D,
        vibeEmoji = "☕",
        subtitleEn = "Warm illustrated 2D coffee shop with pastel clouds & latte warmth",
        subtitleAr = "مقهى كرتوني دافئ 2D بألوان الكراميل واللاتيه"
    ),
    GHIBLI_MEADOW_2D(
        id = "ghibli_meadow_2d",
        titleEn = "2D Painted Spring Meadow",
        titleAr = "مرج الربيع المرسوم 2D",
        primaryColor = Color(0xFF16A34A),
        secondaryColor = Color(0xFF38BDF8),
        surfaceColor = Color(0xFFF0FDF4),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFFBBF7D0),
        backgroundColor = Color(0xFFF7FEE7),
        accentColor = Color(0xFFF59E0B),
        textPrimaryColor = Color(0xFF14532D),
        textMutedColor = Color(0xFF4D7C5D),
        isLight = true,
        vibeCategory = VibeCategory.CARTOON_2D,
        sceneStyle = VibeSceneStyle.CARTOON_2D,
        vibeEmoji = "🌿",
        subtitleEn = "Lush 2D painted hills, floating dandelion seeds & summer sky",
        subtitleAr = "تلال خضراء مرسومة 2D مع نسيم الربيع والسحب البيضاء"
    ),
    RETRO_TOON_30S(
        id = "retro_toon_30s",
        titleEn = "2D Vintage 1930s Toon",
        titleAr = "كرتون كلاسيكي ثلاثينيات 2D",
        primaryColor = Color(0xFFB45309),
        secondaryColor = Color(0xFF57534E),
        surfaceColor = Color(0xFFF5EFE6),
        cardColor = Color(0xFFFAF6F0),
        cardBorderColor = Color(0xFFD6C7B2),
        backgroundColor = Color(0xFFEDE4D7),
        accentColor = Color(0xFFDC2626),
        textPrimaryColor = Color(0xFF1C1917),
        textMutedColor = Color(0xFF78716C),
        isLight = true,
        vibeCategory = VibeCategory.CARTOON_2D,
        sceneStyle = VibeSceneStyle.COMIC_POP,
        vibeEmoji = "🎞️",
        subtitleEn = "Classic rubber-hose ink animation on antique cream paper",
        subtitleAr = "طابع الكرتون الكلاسيكي القديم بالحبر الأسود والورق العتيق"
    ),
    PIXEL_ARCADE_2D(
        id = "pixel_arcade_2d",
        titleEn = "2D Pixel Arcade Night",
        titleAr = "أركيد بيكسل 2D",
        primaryColor = Color(0xFF00F5D4),
        secondaryColor = Color(0xFFF15BB5),
        surfaceColor = Color(0xFF191233),
        cardColor = Color(0xFF261C4D),
        cardBorderColor = Color(0xFF533A9B),
        backgroundColor = Color(0xFF0F0A21),
        accentColor = Color(0xFFFEE440),
        textPrimaryColor = Color(0xFFFFFFFF),
        textMutedColor = Color(0xFFB8A9E0),
        isLight = false,
        vibeCategory = VibeCategory.CARTOON_2D,
        sceneStyle = VibeSceneStyle.CARTOON_2D,
        vibeEmoji = "👾",
        subtitleEn = "16-bit retro game sky with glowing neon 2D stars & clouds",
        subtitleAr = "أجواء ألعاب الأركيد الثنائية الأبعاد بألوان النيون"
    ),
    STREET_GRAFFITI_2D(
        id = "street_graffiti_2d",
        titleEn = "2D Street Graffiti Art",
        titleAr = "جرافيتي الشارع 2D",
        primaryColor = Color(0xFFA3E635),
        secondaryColor = Color(0xFFFF007F),
        surfaceColor = Color(0xFF18181B),
        cardColor = Color(0xFF27272A),
        cardBorderColor = Color(0xFF52525B),
        backgroundColor = Color(0xFF09090B),
        accentColor = Color(0xFF00F2FE),
        textPrimaryColor = Color(0xFFFAFAFA),
        textMutedColor = Color(0xFFA1A1AA),
        isLight = false,
        vibeCategory = VibeCategory.CARTOON_2D,
        sceneStyle = VibeSceneStyle.COMIC_POP,
        vibeEmoji = "🛹",
        subtitleEn = "Urban 2D spray-paint pop colors on midnight concrete",
        subtitleAr = "رسوم جرافيتي الشارع الكرتونية الجريئة"
    ),
    DREAMY_CLOUD_2D(
        id = "dreamy_cloud_2d",
        titleEn = "2D Cloud Nine Pastel",
        titleAr = "سحاب الأحلام الكرتوني 2D",
        primaryColor = Color(0xFF818CF8),
        secondaryColor = Color(0xFFF472B6),
        surfaceColor = Color(0xFFEEF2FF),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFFC7D2FE),
        backgroundColor = Color(0xFFF5F7FF),
        accentColor = Color(0xFFA855F7),
        textPrimaryColor = Color(0xFF1E1B4B),
        textMutedColor = Color(0xFF6366F1),
        isLight = true,
        vibeCategory = VibeCategory.CARTOON_2D,
        sceneStyle = VibeSceneStyle.CARTOON_2D,
        vibeEmoji = "☁️",
        subtitleEn = "Soft cotton-candy 2D cartoon clouds and sleepy starlight",
        subtitleAr = "سحب كرتونية ناعمة بألوان الباستيل الحالمة"
    ),

    // =========================================================================
    // DARKWOOD & MYSTIC FOREST VIBES
    // =========================================================================
    HAUNTED_HOLLOW(
        id = "haunted_hollow",
        titleEn = "DarkWood Haunted Hollow",
        titleAr = "وادي الغابة المسحور",
        primaryColor = Color(0xFFA855F7),
        secondaryColor = Color(0xFFFB923C),
        surfaceColor = Color(0xFF161021),
        cardColor = Color(0xFF221833),
        cardBorderColor = Color(0xFF443066),
        backgroundColor = Color(0xFF0B0712),
        accentColor = Color(0xFFF59E0B),
        textPrimaryColor = Color(0xFFF3E8FF),
        textMutedColor = Color(0xFFB59CD6),
        isLight = false,
        vibeCategory = VibeCategory.DARK_WOOD,
        sceneStyle = VibeSceneStyle.DARK_WOOD,
        vibeEmoji = "🦉",
        subtitleEn = "Mystic twilight timber, violet mist & glowing owl lanterns",
        subtitleAr = "أخشاب الغسق المسحورة مع ضباب بنفسجي وفوانيس مضيئة"
    ),
    ENCHANTED_ELVEN_WOOD(
        id = "enchanted_elven_wood",
        titleEn = "DarkWood Elven Sanctuary",
        titleAr = "غابة الجان المضيئة",
        primaryColor = Color(0xFF34D399),
        secondaryColor = Color(0xFFFBBF24),
        surfaceColor = Color(0xFF0A1F17),
        cardColor = Color(0xFF113326),
        cardBorderColor = Color(0xFF1E5942),
        backgroundColor = Color(0xFF05120D),
        accentColor = Color(0xFF6EE7B7),
        textPrimaryColor = Color(0xFFECFDF5),
        textMutedColor = Color(0xFF86EFAC),
        isLight = false,
        vibeCategory = VibeCategory.DARK_WOOD,
        sceneStyle = VibeSceneStyle.DARK_WOOD,
        vibeEmoji = "🏮",
        subtitleEn = "Bioluminescent woodland canopy with golden elven fireflies",
        subtitleAr = "أشجار الغابة العميقة مع اليراعات الذهبية والزمردية"
    ),
    SHADOW_PINE_MIST(
        id = "shadow_pine_mist",
        titleEn = "DarkWood Foggy Pines",
        titleAr = "ضباب غابة الصنوبر",
        primaryColor = Color(0xFF94A3B8),
        secondaryColor = Color(0xFF64748B),
        surfaceColor = Color(0xFF11181C),
        cardColor = Color(0xFF1B262C),
        cardBorderColor = Color(0xFF334752),
        backgroundColor = Color(0xFF090D10),
        accentColor = Color(0xFF38BDF8),
        textPrimaryColor = Color(0xFFF1F5F9),
        textMutedColor = Color(0xFF94A3B8),
        isLight = false,
        vibeCategory = VibeCategory.DARK_WOOD,
        sceneStyle = VibeSceneStyle.DARK_WOOD,
        vibeEmoji = "🌫️",
        subtitleEn = "Silent Nordic dark pine silhouettes in silver moonlight fog",
        subtitleAr = "أشجار الصنوبر الصامتة وسط ضباب القمر الفضي"
    ),
    WITCH_CABIN_WOODS(
        id = "witch_cabin_woods",
        titleEn = "DarkWood Candlelit Cabin",
        titleAr = "كوخ الغابة والشموع",
        primaryColor = Color(0xFFF97316),
        secondaryColor = Color(0xFFA855F7),
        surfaceColor = Color(0xFF231510),
        cardColor = Color(0xFF362018),
        cardBorderColor = Color(0xFF5C3729),
        backgroundColor = Color(0xFF140B08),
        accentColor = Color(0xFFFBBF24),
        textPrimaryColor = Color(0xFFFFF7ED),
        textMutedColor = Color(0xFFD6A88F),
        isLight = false,
        vibeCategory = VibeCategory.DARK_WOOD,
        sceneStyle = VibeSceneStyle.DARK_WOOD,
        vibeEmoji = "🕯️",
        subtitleEn = "Warm cedar cabin wood, flickering candle wax & forest herbs",
        subtitleAr = "دفء خشب الكوخ والشموع المتوهجة في قلب الغابة"
    ),
    DARK_ACADEMIA(
        id = "dark_academia",
        titleEn = "Dark Academia Library",
        titleAr = "مكتبة الأكاديمية المظلمة",
        primaryColor = Color(0xFFD4A373),
        secondaryColor = Color(0xFFA98467),
        surfaceColor = Color(0xFF1B1512),
        cardColor = Color(0xFF2B211C),
        cardBorderColor = Color(0xFF4A3931),
        backgroundColor = Color(0xFF100C0A),
        accentColor = Color(0xFFE9C46A),
        textPrimaryColor = Color(0xFFF5EBE6),
        textMutedColor = Color(0xFFB7A196),
        isLight = false,
        vibeCategory = VibeCategory.DARK_WOOD,
        sceneStyle = VibeSceneStyle.CINEMATIC,
        vibeEmoji = "📚",
        subtitleEn = "Mahogany bookshelves, antique brass lamps & poetic solitude",
        subtitleAr = "رفوف خشب الماهوجني العتيقة ومصابيح القراءة الدافئة"
    ),

    // =========================================================================
    // FIGHTING & ACTION VIBES
    // =========================================================================
    MARTIAL_DOJO(
        id = "martial_dojo",
        titleEn = "Fighting Martial Arts Dojo",
        titleAr = "دوجو الفنون القتالية",
        primaryColor = Color(0xFFEF4444),
        secondaryColor = Color(0xFFF59E0B),
        surfaceColor = Color(0xFF1F1410),
        cardColor = Color(0xFF301F19),
        cardBorderColor = Color(0xFF59382C),
        backgroundColor = Color(0xFF120B09),
        accentColor = Color(0xFFFBBF24),
        textPrimaryColor = Color(0xFFFEF2F2),
        textMutedColor = Color(0xFFD1A799),
        isLight = false,
        vibeCategory = VibeCategory.FIGHTING_ACTION,
        sceneStyle = VibeSceneStyle.FIGHTING,
        vibeEmoji = "🥋",
        subtitleEn = "Disciplined temple wood, black-belt focus & rising chi energy",
        subtitleAr = "تركيز المحارب في الدوجو مع طاقة التشي الصاعدة"
    ),
    CYBER_BRAWLER(
        id = "cyber_brawler",
        titleEn = "Fighting Neon Street Arena",
        titleAr = "حلبة قتال الشوارع نيون",
        primaryColor = Color(0xFF00F5D4),
        secondaryColor = Color(0xFFFF0055),
        surfaceColor = Color(0xFF101426),
        cardColor = Color(0xFF19203B),
        cardBorderColor = Color(0xFF324175),
        backgroundColor = Color(0xFF080A14),
        accentColor = Color(0xFFFFBE0B),
        textPrimaryColor = Color(0xFFF8FAFC),
        textMutedColor = Color(0xFF94A3B8),
        isLight = false,
        vibeCategory = VibeCategory.FIGHTING_ACTION,
        sceneStyle = VibeSceneStyle.FIGHTING,
        vibeEmoji = "🦾",
        subtitleEn = "Electric arcade combo sparks, neon fists & high-voltage tempo",
        subtitleAr = "حلبة قتال مستقبلية مع الشرار الكهربائي والنيون"
    ),
    DRAGON_FURY(
        id = "dragon_fury",
        titleEn = "Fighting Dragon Flame",
        titleAr = "لهيب التنين القتالي",
        primaryColor = Color(0xFFFF5400),
        secondaryColor = Color(0xFFFFBD00),
        surfaceColor = Color(0xFF240D05),
        cardColor = Color(0xFF381508),
        cardBorderColor = Color(0xFF6B2810),
        backgroundColor = Color(0xFF140602),
        accentColor = Color(0xFFFF0054),
        textPrimaryColor = Color(0xFFFFF8F0),
        textMutedColor = Color(0xFFE09F87),
        isLight = false,
        vibeCategory = VibeCategory.FIGHTING_ACTION,
        sceneStyle = VibeSceneStyle.FIGHTING,
        vibeEmoji = "🐉",
        subtitleEn = "Blazing dragon fire, volcanic embers & unstoppable willpower",
        subtitleAr = "نيران التنين المتوهجة وعزيمة القتال التي لا تنكسر"
    ),
    SAMURAI_DUEL(
        id = "samurai_duel",
        titleEn = "Fighting Samurai Blood Moon",
        titleAr = "مبارزة الساموراي والقمر الدامي",
        primaryColor = Color(0xFFE11D48),
        secondaryColor = Color(0xFFF43F5E),
        surfaceColor = Color(0xFF180D12),
        cardColor = Color(0xFF29151E),
        cardBorderColor = Color(0xFF54283B),
        backgroundColor = Color(0xFF0D0609),
        accentColor = Color(0xFFFDA4AF),
        textPrimaryColor = Color(0xFFFFF1F2),
        textMutedColor = Color(0xFFC48B97),
        isLight = false,
        vibeCategory = VibeCategory.FIGHTING_ACTION,
        sceneStyle = VibeSceneStyle.SAMURAI_MOON,
        vibeEmoji = "⚔️",
        subtitleEn = "Crimson full moon, katana steel reflections & drifting petals",
        subtitleAr = "القمر القرمزي المكتمل مع بريق السيف وبتلات الساكورا"
    ),
    WARRIOR(
        id = "warrior",
        titleEn = "Warrior Crimson Blade",
        titleAr = "المحارب والدروع القرمزية",
        primaryColor = Color(0xFFE63946),
        secondaryColor = Color(0xFFFFB703),
        surfaceColor = Color(0xFF240E11),
        cardColor = Color(0xFF381418),
        cardBorderColor = Color(0xFF541E24),
        backgroundColor = Color(0xFF140507),
        accentColor = Color(0xFFFF4D6D),
        textPrimaryColor = Color(0xFFFFF0F2),
        textMutedColor = Color(0xFFD69A9E),
        isLight = false,
        vibeCategory = VibeCategory.FIGHTING_ACTION,
        sceneStyle = VibeSceneStyle.FIGHTING,
        vibeEmoji = "🛡️",
        subtitleEn = "Spartan courage, forged steel & battle-ready focus",
        subtitleAr = "شجاعة المحاربين والدروع الفولاذية المشتعلة"
    ),

    // =========================================================================
    // CINEMATIC & FILM VIBES
    // =========================================================================
    NOIR_DETECTIVE(
        id = "noir_detective",
        titleEn = "Cinematic Rainy Film Noir",
        titleAr = "سينما نوار الغامضة",
        primaryColor = Color(0xFFE2E8F0),
        secondaryColor = Color(0xFFF59E0B),
        surfaceColor = Color(0xFF14171A),
        cardColor = Color(0xFF20252B),
        cardBorderColor = Color(0xFF3B444F),
        backgroundColor = Color(0xFF0A0C0E),
        accentColor = Color(0xFFFBBF24),
        textPrimaryColor = Color(0xFFF8FAFC),
        textMutedColor = Color(0xFF94A3B8),
        isLight = false,
        vibeCategory = VibeCategory.CINEMATIC_FILM,
        sceneStyle = VibeSceneStyle.CINEMATIC,
        vibeEmoji = "🕵️",
        subtitleEn = "Classic silver-screen shadows, streetlamp halo & smoky intrigue",
        subtitleAr = "ظلال السينما الكلاسيكية وأضواء الشوارع الليلية الغامضة"
    ),
    GOLDEN_HOUR_FILM(
        id = "golden_hour_film",
        titleEn = "Cinematic Golden Hour 35mm",
        titleAr = "سينما الساعة الذهبية 35mm",
        primaryColor = Color(0xFFF59E0B),
        secondaryColor = Color(0xFFEC4899),
        surfaceColor = Color(0xFF261610),
        cardColor = Color(0xFF3B2219),
        cardBorderColor = Color(0xFF663B2B),
        backgroundColor = Color(0xFF140B08),
        accentColor = Color(0xFFFBBF24),
        textPrimaryColor = Color(0xFFFFFBEB),
        textMutedColor = Color(0xFFD6A88F),
        isLight = false,
        vibeCategory = VibeCategory.CINEMATIC_FILM,
        sceneStyle = VibeSceneStyle.CINEMATIC,
        vibeEmoji = "🌅",
        subtitleEn = "Warm Kodak 35mm sunset flare, nostalgic bokeh & cinema warmth",
        subtitleAr = "دفء غروب الشمس السينمائي بعدسة 35 ملم كلاسيكية"
    ),
    SCI_FI_ODYSSEY(
        id = "sci_fi_odyssey",
        titleEn = "Cinematic Sci-Fi Odyssey",
        titleAr = "سينما الخيال العلمي IMAX",
        primaryColor = Color(0xFF38BDF8),
        secondaryColor = Color(0xFF818CF8),
        surfaceColor = Color(0xFF0B132B),
        cardColor = Color(0xFF162447),
        cardBorderColor = Color(0xFF294380),
        backgroundColor = Color(0xFF050814),
        accentColor = Color(0xFF00F5D4),
        textPrimaryColor = Color(0xFFF0F9FF),
        textMutedColor = Color(0xFF93C5FD),
        isLight = false,
        vibeCategory = VibeCategory.CINEMATIC_FILM,
        sceneStyle = VibeSceneStyle.CINEMATIC,
        vibeEmoji = "🚀",
        subtitleEn = "Epic interstellar horizon, anamorphic blue streaks & starlight",
        subtitleAr = "ملحمة فضائية سينمائية مع توهج العدسات الزرقاء"
    ),
    THRILLER_RAIN(
        id = "thriller_rain",
        titleEn = "Cinematic Cyberpunk Rain",
        titleAr = "سينما المطر الليلي",
        primaryColor = Color(0xFF06B6D4),
        secondaryColor = Color(0xFFF43F5E),
        surfaceColor = Color(0xFF0D1821),
        cardColor = Color(0xFF162836),
        cardBorderColor = Color(0xFF284861),
        backgroundColor = Color(0xFF060C12),
        accentColor = Color(0xFF22D3EE),
        textPrimaryColor = Color(0xFFECFEFF),
        textMutedColor = Color(0xFF7DD3FC),
        isLight = false,
        vibeCategory = VibeCategory.CINEMATIC_FILM,
        sceneStyle = VibeSceneStyle.LOFI_RAIN,
        vibeEmoji = "🌧️",
        subtitleEn = "Neo-noir rain streaks on glass with distant city neon bokeh",
        subtitleAr = "قطرات المطر السينمائية على الزجاج مع أضواء المدينة البعيدة"
    ),
    BLACK_AND_WHITE(
        id = "black_and_white",
        titleEn = "Black & White Cinema Noir",
        titleAr = "أبيض وأسود سينمائي",
        primaryColor = Color(0xFFFFFFFF),
        secondaryColor = Color(0xFFCCCCCC),
        surfaceColor = Color(0xFF141414),
        cardColor = Color(0xFF222222),
        cardBorderColor = Color(0xFF3A3A3A),
        backgroundColor = Color(0xFF000000),
        accentColor = Color(0xFFE0E0E0),
        textPrimaryColor = Color(0xFFFFFFFF),
        textMutedColor = Color(0xFFAAAAAA),
        isLight = false,
        vibeCategory = VibeCategory.CINEMATIC_FILM,
        sceneStyle = VibeSceneStyle.CINEMATIC,
        vibeEmoji = "🎥",
        subtitleEn = "Pure monochrome silver-screen contrast & timeless minimalism",
        subtitleAr = "تباين الأبيض والأسود الكلاسيكي لعشاق السينما"
    ),

    // =========================================================================
    // GIRL, KAWAII & PASTEL VIBES
    // =========================================================================
    MAGICAL_GIRL_STAR(
        id = "magical_girl_star",
        titleEn = "Girl Starlight Wand",
        titleAr = "عصا النجوم السحرية للبنات",
        primaryColor = Color(0xFFEC4899),
        secondaryColor = Color(0xFFA855F7),
        surfaceColor = Color(0xFF2B122E),
        cardColor = Color(0xFF3D1942),
        cardBorderColor = Color(0xFF702D78),
        backgroundColor = Color(0xFF18081A),
        accentColor = Color(0xFFFDE047),
        textPrimaryColor = Color(0xFFFDF2F8),
        textMutedColor = Color(0xFFF4A8D4),
        isLight = false,
        vibeCategory = VibeCategory.GIRL_KAWAII,
        sceneStyle = VibeSceneStyle.GIRL,
        vibeEmoji = "🪄",
        subtitleEn = "2D anime magical girl night sky with golden stars & pink hearts",
        subtitleAr = "سماء الفتاة السحرية 2D مع النجوم الذهبية والقلوب الوردية"
    ),
    STRAWBERRY_MILK(
        id = "strawberry_milk",
        titleEn = "Girl Strawberry Milkshake",
        titleAr = "حليب الفراولة اللطيف",
        primaryColor = Color(0xFFF43F5E),
        secondaryColor = Color(0xFFFB7185),
        surfaceColor = Color(0xFFFFF1F2),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFFFECDD3),
        backgroundColor = Color(0xFFFFF7F8),
        accentColor = Color(0xFFE11D48),
        textPrimaryColor = Color(0xFF4C0519),
        textMutedColor = Color(0xFF9F1239),
        isLight = true,
        vibeCategory = VibeCategory.GIRL_KAWAII,
        sceneStyle = VibeSceneStyle.GIRL,
        vibeEmoji = "🍓",
        subtitleEn = "Sweet berry cream, 2D hearts & cozy kawaii diary charm",
        subtitleAr = "ألوان كريمة الفراولة الحلوة مع قلوب كرتونية لطيفة"
    ),
    BUTTERFLY_GLITTER(
        id = "butterfly_glitter",
        titleEn = "Girl Y2K Butterfly Glitter",
        titleAr = "فراشات الجليتر اللامعة",
        primaryColor = Color(0xFFD946EF),
        secondaryColor = Color(0xFF38BDF8),
        surfaceColor = Color(0xFFFAF0FF),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFFF0ABFC),
        backgroundColor = Color(0xFFFDF7FF),
        accentColor = Color(0xFFEC4899),
        textPrimaryColor = Color(0xFF4A044E),
        textMutedColor = Color(0xFF86198F),
        isLight = true,
        vibeCategory = VibeCategory.GIRL_KAWAII,
        sceneStyle = VibeSceneStyle.GIRL,
        vibeEmoji = "🦋",
        subtitleEn = "Iridescent Y2K lilac gloss, floating sparkles & dreamy vibes",
        subtitleAr = "بريق الفراشات البنفسجي والوردي بلمسة عصرية"
    ),
    BALLERINA_SILK(
        id = "ballerina_silk",
        titleEn = "Girl Ballerina Silk Ribbon",
        titleAr = "حرير الباليه الوردي",
        primaryColor = Color(0xFFDB2777),
        secondaryColor = Color(0xFFF9A8D4),
        surfaceColor = Color(0xFFFDF2F8),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFFFBCFE8),
        backgroundColor = Color(0xFFFFF9FC),
        accentColor = Color(0xFFBE185D),
        textPrimaryColor = Color(0xFF500724),
        textMutedColor = Color(0xFF9D174D),
        isLight = true,
        vibeCategory = VibeCategory.GIRL_KAWAII,
        sceneStyle = VibeSceneStyle.GIRL,
        vibeEmoji = "🩰",
        subtitleEn = "Graceful blush satin, delicate bows & swan-lake elegance",
        subtitleAr = "نعومة الساتان الوردي وفيونكات الباليه الرقيقة"
    ),
    CUTE_PASTEL_PINK(
        id = "cute_pastel_pink",
        titleEn = "Kawaii Pastel Pink",
        titleAr = "زهري كاواي لطيف",
        primaryColor = Color(0xFFFF5277),
        secondaryColor = Color(0xFFFFB6C1),
        surfaceColor = Color(0xFFFFF0F5),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFFFFD1DC),
        backgroundColor = Color(0xFFFFF5F8),
        accentColor = Color(0xFFFF2E63),
        textPrimaryColor = Color(0xFF4A1938),
        textMutedColor = Color(0xFF996185),
        isLight = true,
        vibeCategory = VibeCategory.GIRL_KAWAII,
        sceneStyle = VibeSceneStyle.GIRL,
        vibeEmoji = "🌸",
        subtitleEn = "Soft cotton pink with floating 2D hearts & kawaii sparkles",
        subtitleAr = "وردي باستيل ناعم مع قلوب وبريق كاواي"
    ),
    SAKURA_BLOSSOM(
        id = "sakura_blossom",
        titleEn = "Sakura Cherry Blossom",
        titleAr = "أزهار كرز الساكورا",
        primaryColor = Color(0xFFFF70A6),
        secondaryColor = Color(0xFFFFD1DC),
        surfaceColor = Color(0xFF2E1528),
        cardColor = Color(0xFF3F1D37),
        cardBorderColor = Color(0xFF753465),
        backgroundColor = Color(0xFF1D0B19),
        accentColor = Color(0xFFFF9EBB),
        textPrimaryColor = Color(0xFFFFF0F6),
        textMutedColor = Color(0xFFD8A4C4),
        isLight = false,
        vibeCategory = VibeCategory.GIRL_KAWAII,
        sceneStyle = VibeSceneStyle.GIRL,
        vibeEmoji = "🌺",
        subtitleEn = "Evening cherry blossom petals drifting through rose twilight",
        subtitleAr = "بتلات أزهار الكرز المتطايرة في المساء الوردي"
    ),
    LAVENDER_FAIRY(
        id = "lavender_fairy",
        titleEn = "Lavender Fairy Dream",
        titleAr = "حلم حورية اللافندر",
        primaryColor = Color(0xFF8E24AA),
        secondaryColor = Color(0xFFCE93D8),
        surfaceColor = Color(0xFFF6F0FA),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFFE1BEE7),
        backgroundColor = Color(0xFFFAF7FC),
        accentColor = Color(0xFFAB47BC),
        textPrimaryColor = Color(0xFF3E1949),
        textMutedColor = Color(0xFF896794),
        isLight = true,
        vibeCategory = VibeCategory.GIRL_KAWAII,
        sceneStyle = VibeSceneStyle.GIRL,
        vibeEmoji = "🧚",
        subtitleEn = "Enchanted lilac fairy dust, stars & dreamy lavender mist",
        subtitleAr = "غبار الجنيات البنفسجي وأحلام اللافندر الهادئة"
    ),
    COQUETTE_PEACH(
        id = "coquette_peach",
        titleEn = "Coquette Ribbon & Peach",
        titleAr = "فيونكة وخوخي بناتي",
        primaryColor = Color(0xFFFF6F61),
        secondaryColor = Color(0xFFFFCCBC),
        surfaceColor = Color(0xFFFFF8F5),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFFFFE0D6),
        backgroundColor = Color(0xFFFFF2EC),
        accentColor = Color(0xFFFF5252),
        textPrimaryColor = Color(0xFF4E2C22),
        textMutedColor = Color(0xFF94685A),
        isLight = true,
        vibeCategory = VibeCategory.GIRL_KAWAII,
        sceneStyle = VibeSceneStyle.GIRL,
        vibeEmoji = "🍑",
        subtitleEn = "Warm peach lace, dainty bows & vintage girly romance",
        subtitleAr = "ألوان الخوخ الدافئة مع الفيونكات الرقيقة"
    ),
    PRINCESS_ROSE(
        id = "princess_rose",
        titleEn = "Velvet Princess Rose",
        titleAr = "أميرة الورد المخملي",
        primaryColor = Color(0xFFE91E63),
        secondaryColor = Color(0xFFFF80AB),
        surfaceColor = Color(0xFF280E20),
        cardColor = Color(0xFF3B1530),
        cardBorderColor = Color(0xFF6E2458),
        backgroundColor = Color(0xFF190614),
        accentColor = Color(0xFFFF4081),
        textPrimaryColor = Color(0xFFFFF0F5),
        textMutedColor = Color(0xFFC992B7),
        isLight = false,
        vibeCategory = VibeCategory.GIRL_KAWAII,
        sceneStyle = VibeSceneStyle.GIRL,
        vibeEmoji = "👑",
        subtitleEn = "Royal rose velvet, tiara sparkles & midnight palace glamour",
        subtitleAr = "مخمل الورد الملكي وبريق تاج الأميرات"
    ),
    CUTE_CANDY_MINT(
        id = "cute_candy_mint",
        titleEn = "Sweet Candy & Pastels",
        titleAr = "حلوى ونعناع باستيل",
        primaryColor = Color(0xFF00B4D8),
        secondaryColor = Color(0xFFFF99C8),
        surfaceColor = Color(0xFFF2FBF9),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFFBCE7DF),
        backgroundColor = Color(0xFFF7FCFC),
        accentColor = Color(0xFFFF6584),
        textPrimaryColor = Color(0xFF1D3557),
        textMutedColor = Color(0xFF5A7F8C),
        isLight = true,
        vibeCategory = VibeCategory.GIRL_KAWAII,
        sceneStyle = VibeSceneStyle.CARTOON_2D,
        vibeEmoji = "🍬",
        subtitleEn = "Cotton-candy mint & bubblegum 2D cartoon sweetness",
        subtitleAr = "مزيج غزل البنات والنعناع بأسلوب كرتوني مرح"
    ),

    // =========================================================================
    // COSMIC, LO-FI & ATMOSPHERIC VIBES
    // =========================================================================
    COSMIC_OCEAN(
        id = "cosmic_ocean",
        titleEn = "Deep Space Ocean",
        titleAr = "محيط الفضاء العميق",
        primaryColor = BioluminescentCyan,
        secondaryColor = NebulaViolet,
        surfaceColor = OceanTrenchSurface,
        cardColor = CosmicCardSurface,
        cardBorderColor = CosmicCardBorder,
        backgroundColor = DeepAbyssDark,
        accentColor = SolarGold,
        textPrimaryColor = StarWhite,
        textMutedColor = StardustMuted,
        isLight = false,
        vibeCategory = VibeCategory.COSMIC_CHILL,
        sceneStyle = VibeSceneStyle.COSMIC_OCEAN,
        vibeEmoji = "🌌",
        subtitleEn = "Bioluminescent ocean waves meeting deep nebula starlight",
        subtitleAr = "أمواج المحيط المضيئة تلتقي بنجوم الفضاء العميق"
    ),
    LOFI_RAINY_BEDROOM(
        id = "lofi_rainy_bedroom",
        titleEn = "Lo-Fi Rainy Midnight",
        titleAr = "لو-فاي ليلة ممطرة",
        primaryColor = Color(0xFFA78BFA),
        secondaryColor = Color(0xFF38BDF8),
        surfaceColor = Color(0xFF17152B),
        cardColor = Color(0xFF232042),
        cardBorderColor = Color(0xFF3E3875),
        backgroundColor = Color(0xFF0D0B1A),
        accentColor = Color(0xFFF472B6),
        textPrimaryColor = Color(0xFFF5F3FF),
        textMutedColor = Color(0xFFA5B4FC),
        isLight = false,
        vibeCategory = VibeCategory.COSMIC_CHILL,
        sceneStyle = VibeSceneStyle.LOFI_RAIN,
        vibeEmoji = "🎧",
        subtitleEn = "Cozy window rain streaks, purple chill beats & late-night study",
        subtitleAr = "مطر هادئ على النافذة مع أجواء السهر والكتابة"
    ),
    VAPORWAVE_RETRO(
        id = "vaporwave_retro",
        titleEn = "Vaporwave 80s Sunset",
        titleAr = "فابورويف غروب الثمانينات",
        primaryColor = Color(0xFFFF007F),
        secondaryColor = Color(0xFF00F5D4),
        surfaceColor = Color(0xFF210B2C),
        cardColor = Color(0xFF341247),
        cardBorderColor = Color(0xFF66228C),
        backgroundColor = Color(0xFF110517),
        accentColor = Color(0xFFFFBE0B),
        textPrimaryColor = Color(0xFFFFF0F8),
        textMutedColor = Color(0xFFE0A3FF),
        isLight = false,
        vibeCategory = VibeCategory.COSMIC_CHILL,
        sceneStyle = VibeSceneStyle.VAPORWAVE_GRID,
        vibeEmoji = "🌴",
        subtitleEn = "Retro synthwave neon grid & striped 1980s cyber sunset",
        subtitleAr = "شبكة النيون الكلاسيكية وغروب شمس الثمانينات"
    ),
    MATCHA_ZEN(
        id = "matcha_zen",
        titleEn = "Kyoto Matcha Zen Garden",
        titleAr = "حديقة زن والماتشا",
        primaryColor = Color(0xFF4ADE80),
        secondaryColor = Color(0xFFA3E635),
        surfaceColor = Color(0xFF111C15),
        cardColor = Color(0xFF1A2B20),
        cardBorderColor = Color(0xFF2E4D39),
        backgroundColor = Color(0xFF09100B),
        accentColor = Color(0xFFFDE047),
        textPrimaryColor = Color(0xFFF0FDF4),
        textMutedColor = Color(0xFF86EFAC),
        isLight = false,
        vibeCategory = VibeCategory.COSMIC_CHILL,
        sceneStyle = VibeSceneStyle.COSMIC_OCEAN,
        vibeEmoji = "🍵",
        subtitleEn = "Tranquil bamboo sanctuary, warm green tea & pond ripples",
        subtitleAr = "سكينة البامبو الياباني وهدوء الطبيعة الخضراء"
    ),
    OBSIDIAN_VOID(
        id = "obsidian_void",
        titleEn = "Obsidian Starlight",
        titleAr = "سواد الفضاء والنجوم",
        primaryColor = Color(0xFFE2E8F0),
        secondaryColor = Color(0xFF94A3B8),
        surfaceColor = Color(0xFF0F172A),
        cardColor = Color(0xFF1E293B),
        cardBorderColor = Color(0xFF334155),
        backgroundColor = Color(0xFF020617),
        accentColor = Color(0xFF38BDF8),
        textPrimaryColor = Color(0xFFF8FAFC),
        textMutedColor = Color(0xFF94A3B8),
        isLight = false,
        vibeCategory = VibeCategory.COSMIC_CHILL,
        sceneStyle = VibeSceneStyle.COSMIC_OCEAN,
        vibeEmoji = "🌑",
        subtitleEn = "Deep OLED midnight void with crisp silver constellations",
        subtitleAr = "سماء الليل الحالكة مع بريق النجوم الفضية"
    ),
    SOLAR_NEBULA(
        id = "solar_nebula",
        titleEn = "Solar Gold & Amber",
        titleAr = "الشمس والكهرمان الكوني",
        primaryColor = SolarGold,
        secondaryColor = DeepCoral,
        surfaceColor = Color(0xFF23160B),
        cardColor = Color(0xFF382312),
        cardBorderColor = Color(0xFF54341B),
        backgroundColor = Color(0xFF0F0A04),
        accentColor = Color(0xFFFFB703),
        textPrimaryColor = Color(0xFFFFFBEB),
        textMutedColor = Color(0xFFD4A373),
        isLight = false,
        vibeCategory = VibeCategory.COSMIC_CHILL,
        sceneStyle = VibeSceneStyle.COSMIC_OCEAN,
        vibeEmoji = "☀️",
        subtitleEn = "Radiant golden stardust and warm amber solar flares",
        subtitleAr = "غبار النجوم الذهبي وتوهج الشمس الكونية"
    ),
    EMERALD_ABYSS(
        id = "emerald_abyss",
        titleEn = "Emerald Abyssal Trench",
        titleAr = "الزمرد وأعماق المحيط",
        primaryColor = OceanTeal,
        secondaryColor = Color(0xFF2DD4BF),
        surfaceColor = Color(0xFF062822),
        cardColor = Color(0xFF0D3F37),
        cardBorderColor = Color(0xFF185A4F),
        backgroundColor = Color(0xFF02120F),
        accentColor = Color(0xFF5EEAD4),
        textPrimaryColor = Color(0xFFF0FDF4),
        textMutedColor = Color(0xFF86EFAC),
        isLight = false,
        vibeCategory = VibeCategory.COSMIC_CHILL,
        sceneStyle = VibeSceneStyle.COSMIC_OCEAN,
        vibeEmoji = "🌊",
        subtitleEn = "Bioluminescent deep-sea emerald currents & serene depth",
        subtitleAr = "تيارات الزمرد البحرية المضيئة في أعماق المحيط"
    ),
    NEON_CYBER(
        id = "neon_cyber",
        titleEn = "Cyberpunk Horizon",
        titleAr = "النيون والسايبر الكوني",
        primaryColor = Color(0xFFFF007F),
        secondaryColor = Color(0xFF00F2FE),
        surfaceColor = Color(0xFF1F0C2C),
        cardColor = Color(0xFF331448),
        cardBorderColor = Color(0xFF561A75),
        backgroundColor = Color(0xFF0D0314),
        accentColor = Color(0xFFE040FB),
        textPrimaryColor = Color(0xFFFFFFFF),
        textMutedColor = Color(0xFFD1A3E6),
        isLight = false,
        vibeCategory = VibeCategory.COSMIC_CHILL,
        sceneStyle = VibeSceneStyle.VAPORWAVE_GRID,
        vibeEmoji = "🌆",
        subtitleEn = "Futuristic neon magenta & cyan horizon grid",
        subtitleAr = "أفق السايبر بانك المستقبلي بألوان النيون"
    ),
    CLASSIC(
        id = "classic",
        titleEn = "Classic Parchment",
        titleAr = "كلاسيكي ورق وأصالة",
        primaryColor = Color(0xFFB57C48),
        secondaryColor = Color(0xFF8B6B4D),
        surfaceColor = Color(0xFFF7F3E9),
        cardColor = Color(0xFFFFFFFF),
        cardBorderColor = Color(0xFFE6DBC9),
        backgroundColor = Color(0xFFFAF6EE),
        accentColor = Color(0xFF9C6634),
        textPrimaryColor = Color(0xFF38291A),
        textMutedColor = Color(0xFF7A6856),
        isLight = true,
        vibeCategory = VibeCategory.COSMIC_CHILL,
        sceneStyle = VibeSceneStyle.COSMIC_OCEAN,
        vibeEmoji = "📜",
        subtitleEn = "Timeless warm ivory book paper for daytime clarity",
        subtitleAr = "ورق الكتب الكلاسيكي الدافئ للقراءة والكتابة النهارية"
    ),
    OLD_VINTAGE(
        id = "old_vintage",
        titleEn = "Old Vintage Sepia",
        titleAr = "عتيق قديم وسيبيا",
        primaryColor = Color(0xFFC7925B),
        secondaryColor = Color(0xFF8B5E34),
        surfaceColor = Color(0xFF241A14),
        cardColor = Color(0xFF35271E),
        cardBorderColor = Color(0xFF4D382C),
        backgroundColor = Color(0xFF17100C),
        accentColor = Color(0xFFE6BA82),
        textPrimaryColor = Color(0xFFFAF0E6),
        textMutedColor = Color(0xFFC4A895),
        isLight = false,
        vibeCategory = VibeCategory.DARK_WOOD,
        sceneStyle = VibeSceneStyle.DARK_WOOD,
        vibeEmoji = "🕰️",
        subtitleEn = "Antique leather-bound journal & warm sepia nostalgia",
        subtitleAr = "دفتر المذكرات الجلدي العتيق بلمسة السيبيا الدافئة"
    ),
    RAP_STREET(
        id = "rap_street",
        titleEn = "Rap & Street Heat",
        titleAr = "هيب هوب وراب الشارع",
        primaryColor = Color(0xFF39FF14),
        secondaryColor = Color(0xFFFFE600),
        surfaceColor = Color(0xFF141913),
        cardColor = Color(0xFF1E281C),
        cardBorderColor = Color(0xFF2E3D2A),
        backgroundColor = Color(0xFF0A0E0A),
        accentColor = Color(0xFFFF0055),
        textPrimaryColor = Color(0xFFF2FFF0),
        textMutedColor = Color(0xFFA6C9A2),
        isLight = false,
        vibeCategory = VibeCategory.FIGHTING_ACTION,
        sceneStyle = VibeSceneStyle.COMIC_POP,
        vibeEmoji = "🎤",
        subtitleEn = "Underground studio beats, neon lime & lyricist flow",
        subtitleAr = "إيقاع الهيب هوب والراب مع أضواء النيون الخضراء"
    ),
    DEATH_METAL(
        id = "death_metal",
        titleEn = "Death Abyss & Skull",
        titleAr = "ديث ميتال والظلام الدامس",
        primaryColor = Color(0xFF8A0303),
        secondaryColor = Color(0xFF660000),
        surfaceColor = Color(0xFF110808),
        cardColor = Color(0xFF1E0E0E),
        cardBorderColor = Color(0xFF381414),
        backgroundColor = Color(0xFF070202),
        accentColor = Color(0xFFB30000),
        textPrimaryColor = Color(0xFFFFEAEA),
        textMutedColor = Color(0xFFB88282),
        isLight = false,
        vibeCategory = VibeCategory.DARK_WOOD,
        sceneStyle = VibeSceneStyle.DARK_WOOD,
        vibeEmoji = "🎸",
        subtitleEn = "Heavy gothic crimson shadow & raw underground intensity",
        subtitleAr = "ظلال القرمزي الداكنة وأجواء الروك والميتال"
    )
}

enum class BgAnimationMode(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val descriptionEn: String,
    val descriptionAr: String
) {
    SCENE_VIBE_2D(
        id = "scene_vibe_2d",
        titleEn = "2D Vibe Scene Art (Auto-Match)",
        titleAr = "مشهد الأجواء الكرتوني 2D (تلقائي)",
        descriptionEn = "Draws live 2D Cartoon, DarkWood trees, Fighting aura, Cinema beams, or Girl hearts matching your Vibe",
        descriptionAr = "يرسم مشاهد كرتونية 2D، غابة مظلمة، طاقة قتالية، إضاءة سينمائية أو قلوب حسب الجو المختار"
    ),
    CARTOON_BOUNCE_2D(
        id = "cartoon_bounce_2d",
        titleEn = "2D Cartoon Clouds & Stars",
        titleAr = "سحب ونجوم كرتونية 2D",
        descriptionEn = "Playful cel-shaded 2D puffy clouds, bold outlines & bouncing cartoon stars",
        descriptionAr = "سحب منتفخة ونجوم كرتونية ثنائية الأبعاد بحركة مرحة"
    ),
    FIREFLY_WOODS(
        id = "firefly_woods",
        titleEn = "DarkWood Fireflies & Mist",
        titleAr = "يراعات وضباب الغابة المظلمة",
        descriptionEn = "2D twisted woodland silhouettes with drifting fog & glowing lantern fireflies",
        descriptionAr = "أشجار الغابة المظلمة مع ضباب متحرك ويراعات مضيئة"
    ),
    FIGHTING_KI_AURA(
        id = "fighting_ki_aura",
        titleEn = "Fighting Ki Flames & Speed Lines",
        titleAr = "طاقة القتال وخطوط السرعة",
        descriptionEn = "Rising anime battle energy, blazing ember sparks & action speed lines",
        descriptionAr = "طاقة قتالية صاعدة وخطوط سرعة حماسية وشرر متطاير"
    ),
    CINEMATIC_LENS(
        id = "cinematic_lens",
        titleEn = "Cinematic Projector & Bokeh",
        titleAr = "عدسة سينمائية وإضاءة بوكيه",
        descriptionEn = "Anamorphic widescreen light beams, lens flare & floating film bokeh",
        descriptionAr = "إضاءة سينمائية هوليوودية مع أشعة الضوء وجزيئات البوكيه"
    ),
    GIRL_SPARKLE_HEARTS(
        id = "girl_sparkle_hearts",
        titleEn = "Girl 2D Hearts & Ribbons",
        titleAr = "قلوب وبريق البنات 2D",
        descriptionEn = "Floating 2D cartoon hearts, ribbons, magical wand sparkles & pastel clouds",
        descriptionAr = "قلوب كرتونية طائرة وفيونكات وبريق سحري لطيف"
    ),
    COSMIC_ORBIT(
        id = "cosmic_orbit",
        titleEn = "Cosmic Orbit & Particles",
        titleAr = "مدارات الفضاء والجزيئات",
        descriptionEn = "Twinkling stars, nebulae motes & undulating ocean waves",
        descriptionAr = "نجوم متحركة، سديم نابض وأمواج مائية متهادية"
    ),
    OCEAN_WAVES(
        id = "ocean_waves",
        titleEn = "Deep Ocean Currents",
        titleAr = "تيارات أمواج المحيط",
        descriptionEn = "Rhythmic fluid wave undulations and deep bioluminescent glows",
        descriptionAr = "تموجات مائية هادئة مع تدفقات نورانية عميقة"
    ),
    STARLIGHT_DRIFT(
        id = "starlight_drift",
        titleEn = "Starlight Drift",
        titleAr = "انجراف ضوء النجوم",
        descriptionEn = "Slow serene floating stellar dust without fast motion",
        descriptionAr = "حركة غبار النجوم البطيئة والناعمة لراحة العين"
    ),
    PULSING_AURORA(
        id = "pulsing_aurora",
        titleEn = "Breathing Celestial Aurora",
        titleAr = "الشفق الكوني الهادئ",
        descriptionEn = "Gentle meditative chromatic color breathing",
        descriptionAr = "تدرج لوني ناعم يتنفس بهدوء مع التأمل"
    ),
    STATIC_ZEN(
        id = "static_zen",
        titleEn = "Still Zen (Battery Saver)",
        titleAr = "السكون الخالص (توفير البطارية)",
        descriptionEn = "Stationary smooth gradient canvas for minimum CPU & pure minimalism",
        descriptionAr = "خلفية متدرجة ثابتة بدون حركة لحفظ الطاقة والهدوء التام"
    )
}

object ThemeManager {
    private const val PREFS_NAME = "lampo_theme_prefs"
    private const val KEY_THEME = "app_theme"
    private const val KEY_ANIM = "bg_animation"

    private val ioScope = CoroutineScope(Dispatchers.IO)

    private val _currentTheme = MutableStateFlow(AppTheme.COSMIC_OCEAN)
    val currentTheme: StateFlow<AppTheme> = _currentTheme.asStateFlow()

    private val _currentAnimation = MutableStateFlow(BgAnimationMode.SCENE_VIBE_2D)
    val currentAnimation: StateFlow<BgAnimationMode> = _currentAnimation.asStateFlow()

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val themeId = prefs.getString(KEY_THEME, null)
        val animId = prefs.getString(KEY_ANIM, null)

        themeId?.let { id ->
            AppTheme.values().find { it.id == id }?.let { _currentTheme.value = it }
        }
        animId?.let { id ->
            BgAnimationMode.values().find { it.id == id }?.let { _currentAnimation.value = it }
        }

        // Also sync from Room database if stored there
        ioScope.launch {
            try {
                val dao = AppDatabase.getInstance(context).noteDao()
                val dbTheme = dao.getSetting(KEY_THEME)?.value
                val dbAnim = dao.getSetting(KEY_ANIM)?.value
                if (dbTheme != null) {
                    AppTheme.values().find { it.id == dbTheme }?.let { _currentTheme.value = it }
                }
                if (dbAnim != null) {
                    BgAnimationMode.values().find { it.id == dbAnim }?.let { _currentAnimation.value = it }
                }
            } catch (_: Exception) {
            }
        }
    }

    fun setTheme(theme: AppTheme, context: Context? = null) {
        _currentTheme.value = theme
        context?.let { ctx ->
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putString(KEY_THEME, theme.id).apply()
            ioScope.launch {
                try {
                    AppDatabase.getInstance(ctx).noteDao()
                        .insertSetting(AppSettingEntity(key = KEY_THEME, value = theme.id))
                } catch (_: Exception) {
                }
            }
        }
    }

    fun setAnimation(anim: BgAnimationMode, context: Context? = null) {
        _currentAnimation.value = anim
        context?.let { ctx ->
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putString(KEY_ANIM, anim.id).apply()
            ioScope.launch {
                try {
                    AppDatabase.getInstance(ctx).noteDao()
                        .insertSetting(AppSettingEntity(key = KEY_ANIM, value = anim.id))
                } catch (_: Exception) {
                }
            }
        }
    }
}


// ---------------------------------------------------------------------------
// Background animation names and descriptions in the app's own language.
// English and Arabic come from the enum; the other four are written here so a
// German, Spanish, French or Japanese user never sees a half-translated list.
// ---------------------------------------------------------------------------
fun BgAnimationMode.titleFor(lang: com.lampo.note.ui.AppLanguage): String = when (lang) {
    com.lampo.note.ui.AppLanguage.ARABIC -> titleAr
    com.lampo.note.ui.AppLanguage.GERMAN -> when (this) {
        BgAnimationMode.SCENE_VIBE_2D -> "2D-Stimmungsszene (automatisch)"
        BgAnimationMode.CARTOON_BOUNCE_2D -> "2D-Cartoon-Wolken & Sterne"
        BgAnimationMode.FIREFLY_WOODS -> "DarkWood Glühwürmchen & Nebel"
        BgAnimationMode.FIGHTING_KI_AURA -> "Kampf-Ki-Flammen & Speedlines"
        BgAnimationMode.CINEMATIC_LENS -> "Kinoprojektor & Bokeh"
        BgAnimationMode.GIRL_SPARKLE_HEARTS -> "Mädchen-2D-Herzen & Bänder"
        BgAnimationMode.COSMIC_ORBIT -> "Kosmischer Orbit & Partikel"
        BgAnimationMode.OCEAN_WAVES -> "Tiefsee-Strömungen"
        BgAnimationMode.STARLIGHT_DRIFT -> "Sternenlicht-Drift"
        BgAnimationMode.PULSING_AURORA -> "Atmende Himmels-Aurora"
        BgAnimationMode.STATIC_ZEN -> "Stillstand-Zen (Akkuschoner)"
    }
    com.lampo.note.ui.AppLanguage.SPANISH -> when (this) {
        BgAnimationMode.SCENE_VIBE_2D -> "Escena de ambiente 2D (automática)"
        BgAnimationMode.CARTOON_BOUNCE_2D -> "Nubes y estrellas de dibujo 2D"
        BgAnimationMode.FIREFLY_WOODS -> "Luciérnagas y niebla del bosque oscuro"
        BgAnimationMode.FIGHTING_KI_AURA -> "Llamas de ki y líneas de velocidad"
        BgAnimationMode.CINEMATIC_LENS -> "Proyector de cine y bokeh"
        BgAnimationMode.GIRL_SPARKLE_HEARTS -> "Corazones y cintas 2D"
        BgAnimationMode.COSMIC_ORBIT -> "Órbita cósmica y partículas"
        BgAnimationMode.OCEAN_WAVES -> "Corrientes del océano profundo"
        BgAnimationMode.STARLIGHT_DRIFT -> "Deriva de luz estelar"
        BgAnimationMode.PULSING_AURORA -> "Aurora celestial que respira"
        BgAnimationMode.STATIC_ZEN -> "Zen estático (ahorro de batería)"
    }
    com.lampo.note.ui.AppLanguage.FRENCH -> when (this) {
        BgAnimationMode.SCENE_VIBE_2D -> "Scène d'ambiance 2D (automatique)"
        BgAnimationMode.CARTOON_BOUNCE_2D -> "Nuages et étoiles cartoon 2D"
        BgAnimationMode.FIREFLY_WOODS -> "Lucioles et brume de bois sombre"
        BgAnimationMode.FIGHTING_KI_AURA -> "Flammes de ki et lignes de vitesse"
        BgAnimationMode.CINEMATIC_LENS -> "Projecteur de cinéma et bokeh"
        BgAnimationMode.GIRL_SPARKLE_HEARTS -> "Cœurs et rubans 2D"
        BgAnimationMode.COSMIC_ORBIT -> "Orbite cosmique et particules"
        BgAnimationMode.OCEAN_WAVES -> "Courants des grands fonds"
        BgAnimationMode.STARLIGHT_DRIFT -> "Dérive de lumière stellaire"
        BgAnimationMode.PULSING_AURORA -> "Aurore céleste respirante"
        BgAnimationMode.STATIC_ZEN -> "Zen statique (économie de batterie)"
    }
    com.lampo.note.ui.AppLanguage.JAPANESE -> when (this) {
        BgAnimationMode.SCENE_VIBE_2D -> "2Dムードシーン（自動）"
        BgAnimationMode.CARTOON_BOUNCE_2D -> "2Dアニメの雲と星"
        BgAnimationMode.FIREFLY_WOODS -> "ダークウッドの蛍と霧"
        BgAnimationMode.FIGHTING_KI_AURA -> "闘気の炎とスピード線"
        BgAnimationMode.CINEMATIC_LENS -> "シネマ映写機とボケ"
        BgAnimationMode.GIRL_SPARKLE_HEARTS -> "ガーリーな2Dハートとリボン"
        BgAnimationMode.COSMIC_ORBIT -> "宇宙の軌道と粒子"
        BgAnimationMode.OCEAN_WAVES -> "深海の流れ"
        BgAnimationMode.STARLIGHT_DRIFT -> "星光のドリフト"
        BgAnimationMode.PULSING_AURORA -> "呼吸する天のオーロラ"
        BgAnimationMode.STATIC_ZEN -> "静止の禅（省電力）"
    }
    else -> titleEn
}

fun BgAnimationMode.descriptionFor(lang: com.lampo.note.ui.AppLanguage): String = when (lang) {
    com.lampo.note.ui.AppLanguage.ARABIC -> descriptionAr
    com.lampo.note.ui.AppLanguage.GERMAN -> when (this) {
        BgAnimationMode.SCENE_VIBE_2D -> "Zeichnet live 2D-Cartoon, DarkWood-Bäume, Kampf-Aura, Kinostrahlen oder Mädchen-Herzen passend zu deiner Stimmung"
        BgAnimationMode.CARTOON_BOUNCE_2D -> "Verspielte cel-shadierte 2D-Wölkchen, kräftige Konturen und hüpfende Cartoon-Sterne"
        BgAnimationMode.FIREFLY_WOODS -> "2D-Silhouetten verwunschener Wälder mit ziehendem Nebel und leuchtenden Laternen-Glühwürmchen"
        BgAnimationMode.FIGHTING_KI_AURA -> "Aufsteigende Anime-Kampfenergie, glühende Funken und Speedlines"
        BgAnimationMode.CINEMATIC_LENS -> "Anamorphe Breitbild-Lichtstrahlen, Lens Flare und schwebendes Film-Bokeh"
        BgAnimationMode.GIRL_SPARKLE_HEARTS -> "Schwebende 2D-Cartoon-Herzen, Bänder, magische Zauberstab-Funken und Pastellwolken"
        BgAnimationMode.COSMIC_ORBIT -> "Funkelnde Sterne, Nebelstaub und wogende Ozeanwellen"
        BgAnimationMode.OCEAN_WAVES -> "Rhythmische Wellenbewegungen und tiefe biolumineszente Gluten"
        BgAnimationMode.STARLIGHT_DRIFT -> "Langsam schwebender Sternenstaub ohne schnelle Bewegung"
        BgAnimationMode.PULSING_AURORA -> "Sanftes meditatives Farbatmen"
        BgAnimationMode.STATIC_ZEN -> "Ruhige, gleichmäßige Farbfläche für minimale CPU-Last und reinen Minimalismus"
    }
    com.lampo.note.ui.AppLanguage.SPANISH -> when (this) {
        BgAnimationMode.SCENE_VIBE_2D -> "Dibuja en vivo dibujo 2D, árboles de bosque oscuro, aura de lucha, haces de cine o corazones según tu ambiente"
        BgAnimationMode.CARTOON_BOUNCE_2D -> "Nubes 2D con sombreado cel, contornos marcados y estrellas de dibujo saltarinas"
        BgAnimationMode.FIREFLY_WOODS -> "Siluetas 2D de bosque retorcido con niebla a la deriva y luciérnagas farol"
        BgAnimationMode.FIGHTING_KI_AURA -> "Energía de combate anime ascendente, chispas ardientes y líneas de velocidad"
        BgAnimationMode.CINEMATIC_LENS -> "Haces de luz anamórficos, destellos de lente y bokeh cinematográfico flotante"
        BgAnimationMode.GIRL_SPARKLE_HEARTS -> "Corazones 2D flotantes, cintas, destellos de varita mágica y nubes pastel"
        BgAnimationMode.COSMIC_ORBIT -> "Estrellas titilantes, motas de nebulosa y olas ondulantes"
        BgAnimationMode.OCEAN_WAVES -> "Ondulaciones rítmicas y resplandores bioluminiscentes profundos"
        BgAnimationMode.STARLIGHT_DRIFT -> "Polvo estelar flotando lento y sereno sin movimiento rápido"
        BgAnimationMode.PULSING_AURORA -> "Respiración cromática suave y meditativa"
        BgAnimationMode.STATIC_ZEN -> "Lienzo de degradado suave y fijo para un consumo mínimo de CPU"
    }
    com.lampo.note.ui.AppLanguage.FRENCH -> when (this) {
        BgAnimationMode.SCENE_VIBE_2D -> "Dessine en direct un dessin animé 2D, des arbres de bois sombre, une aura de combat, des faisceaux de cinéma ou des cœurs selon votre ambiance"
        BgAnimationMode.CARTOON_BOUNCE_2D -> "Nuages 2D en cel-shading, contours marqués et étoiles cartoon bondissantes"
        BgAnimationMode.FIREFLY_WOODS -> "Silhouettes 2D de forêt torsadée, brume dérivante et lucioles lanternes"
        BgAnimationMode.FIGHTING_KI_AURA -> "Énergie de combat anime montante, étincelles ardentes et lignes de vitesse"
        BgAnimationMode.CINEMATIC_LENS -> "Faisceaux anamorphiques, reflets d'objectif et bokeh de film flottant"
        BgAnimationMode.GIRL_SPARKLE_HEARTS -> "Cœurs cartoon 2D flottants, rubans, étincelles de baguette magique et nuages pastel"
        BgAnimationMode.COSMIC_ORBIT -> "Étoiles scintillantes, grains de nébuleuse et vagues ondulantes"
        BgAnimationMode.OCEAN_WAVES -> "Ondulations rythmiques et lueurs bioluminescentes profondes"
        BgAnimationMode.STARLIGHT_DRIFT -> "Poussière stellaire flottant lentement, sans mouvement rapide"
        BgAnimationMode.PULSING_AURORA -> "Respiration chromatique douce et méditative"
        BgAnimationMode.STATIC_ZEN -> "Toile en dégradé lisse et fixe pour un minimum de CPU"
    }
    com.lampo.note.ui.AppLanguage.JAPANESE -> when (this) {
        BgAnimationMode.SCENE_VIBE_2D -> "選んだ雰囲気に合わせて、2Dアニメ、ダークウッドの木々、闘気、映画の光、ガーリーなハートを描きます"
        BgAnimationMode.CARTOON_BOUNCE_2D -> "セル調のふわふわ2D雲、太い輪郭、跳ねるアニメの星"
        BgAnimationMode.FIREFLY_WOODS -> "霧が流れる2Dのねじれた森のシルエットと、提灯のように光る蛍"
        BgAnimationMode.FIGHTING_KI_AURA -> "立ち上るアニメの闘気、燃える火花、アクションのスピード線"
        BgAnimationMode.CINEMATIC_LENS -> "アナモルフィックな光の筋、レンズフレア、浮かぶフィルムのボケ"
        BgAnimationMode.GIRL_SPARKLE_HEARTS -> "浮かぶ2Dハート、リボン、魔法の杖のきらめき、パステルの雲"
        BgAnimationMode.COSMIC_ORBIT -> "またたく星、星雲のかけら、うねる海の波"
        BgAnimationMode.OCEAN_WAVES -> "リズミカルな波のうねりと深い生物発光の輝き"
        BgAnimationMode.STARLIGHT_DRIFT -> "速い動きのない、ゆっくり静かに漂う星屑"
        BgAnimationMode.PULSING_AURORA -> "穏やかで瞑想的な色彩の呼吸"
        BgAnimationMode.STATIC_ZEN -> "CPU負荷を最小に抑える、動かない滑らかなグラデーション"
    }
    else -> descriptionEn
}


// ---------------------------------------------------------------------------
// Theme names and one-line descriptions in the app's own language. English and
// Arabic live on the enum; German, Spanish, French and Japanese are here so the
// Themes tab is never half-translated for those users.
// ---------------------------------------------------------------------------
fun AppTheme.titleFor(lang: com.lampo.note.ui.AppLanguage): String = when (lang) {
    com.lampo.note.ui.AppLanguage.ARABIC -> titleAr
    com.lampo.note.ui.AppLanguage.GERMAN -> when (this) {
        AppTheme.DARK_WOOD -> "DarkWood-Wald"
        AppTheme.FIGHTING -> "Kampfarena"
        AppTheme.CINEMATIC -> "Filmregisseur"
        AppTheme.GIRL -> "Mädchenzauber & Glitzer"
        AppTheme.CARTOON_2D -> "2D-Cartoon-Welt"
        AppTheme.COMIC_POP_2D -> "2D-Comic-Pop"
        AppTheme.ANIME_SHONEN_2D -> "2D-Anime-Shonen-Geist"
        AppTheme.COZY_TOON_CAFE -> "2D-Gemütliches Toon-Café"
        AppTheme.GHIBLI_MEADOW_2D -> "2D-Gemalte Frühlingswiese"
        AppTheme.RETRO_TOON_30S -> "2D-Retro-Toon der 1930er"
        AppTheme.PIXEL_ARCADE_2D -> "2D-Pixel-Arcade-Nacht"
        AppTheme.STREET_GRAFFITI_2D -> "2D-Street-Graffiti"
        AppTheme.DREAMY_CLOUD_2D -> "2D-Wolke-sieben-Pastell"
        AppTheme.HAUNTED_HOLLOW -> "DarkWood Spuklichtung"
        AppTheme.ENCHANTED_ELVEN_WOOD -> "DarkWood Elfenheiligtum"
        AppTheme.SHADOW_PINE_MIST -> "DarkWood Nebelkiefern"
        AppTheme.WITCH_CABIN_WOODS -> "DarkWood Kerzenhütte"
        AppTheme.DARK_ACADEMIA -> "Dark-Academia-Bibliothek"
        AppTheme.MARTIAL_DOJO -> "Kampfkunst-Dojo"
        AppTheme.CYBER_BRAWLER -> "Neon-Straßenarena"
        AppTheme.DRAGON_FURY -> "Drachenflamme"
        AppTheme.SAMURAI_DUEL -> "Samurai-Duell unter blutrotem Mond"
        AppTheme.WARRIOR -> "Krieger der roten Klinge"
        AppTheme.NOIR_DETECTIVE -> "Film-Noir im Regen"
        AppTheme.GOLDEN_HOUR_FILM -> "Goldene Stunde 35 mm"
        AppTheme.SCI_FI_ODYSSEY -> "Sci-Fi-Odyssee"
        AppTheme.THRILLER_RAIN -> "Cyberpunk-Regen"
        AppTheme.BLACK_AND_WHITE -> "Schwarzweiß-Kinonoir"
        AppTheme.MAGICAL_GIRL_STAR -> "Sternenlicht-Zauberstab"
        AppTheme.STRAWBERRY_MILK -> "Erdbeer-Milchshake"
        AppTheme.BUTTERFLY_GLITTER -> "Y2K-Schmetterlingsglitzer"
        AppTheme.BALLERINA_SILK -> "Ballerina-Seidenband"
        AppTheme.CUTE_PASTEL_PINK -> "Kawaii Pastellrosa"
        AppTheme.SAKURA_BLOSSOM -> "Sakura-Kirschblüte"
        AppTheme.LAVENDER_FAIRY -> "Lavendel-Feentraum"
        AppTheme.COQUETTE_PEACH -> "Coquette-Band & Pfirsich"
        AppTheme.PRINCESS_ROSE -> "Samtprinzessin Rose"
        AppTheme.CUTE_CANDY_MINT -> "Süße Bonbons & Pastell"
        AppTheme.COSMIC_OCEAN -> "Tiefraum-Ozean"
        AppTheme.LOFI_RAINY_BEDROOM -> "Lo-Fi Regnerische Mitternacht"
        AppTheme.VAPORWAVE_RETRO -> "Vaporwave 80er-Sonnenuntergang"
        AppTheme.MATCHA_ZEN -> "Kyoto Matcha-Zen-Garten"
        AppTheme.OBSIDIAN_VOID -> "Obsidian-Sternenlicht"
        AppTheme.SOLAR_NEBULA -> "Sonnengold & Bernstein"
        AppTheme.EMERALD_ABYSS -> "Smaragd-Graben"
        AppTheme.NEON_CYBER -> "Cyberpunk-Horizont"
        AppTheme.CLASSIC -> "Klassisches Pergament"
        AppTheme.OLD_VINTAGE -> "Alt-Vintage Sepia"
        AppTheme.RAP_STREET -> "Rap & Straßenhitze"
        AppTheme.DEATH_METAL -> "Todesabgrund & Schädel"
    }
    com.lampo.note.ui.AppLanguage.SPANISH -> when (this) {
        AppTheme.DARK_WOOD -> "Bosque DarkWood"
        AppTheme.FIGHTING -> "Arena de combate"
        AppTheme.CINEMATIC -> "Director de cine"
        AppTheme.GIRL -> "Magia y brillo"
        AppTheme.CARTOON_2D -> "Mundo de dibujo 2D"
        AppTheme.COMIC_POP_2D -> "Cómic pop 2D"
        AppTheme.ANIME_SHONEN_2D -> "Espíritu shonen 2D"
        AppTheme.COZY_TOON_CAFE -> "Café toon acogedor 2D"
        AppTheme.GHIBLI_MEADOW_2D -> "Pradera de primavera 2D"
        AppTheme.RETRO_TOON_30S -> "Toon vintage de los 30"
        AppTheme.PIXEL_ARCADE_2D -> "Noche arcade pixel 2D"
        AppTheme.STREET_GRAFFITI_2D -> "Grafiti urbano 2D"
        AppTheme.DREAMY_CLOUD_2D -> "Nube nueve pastel 2D"
        AppTheme.HAUNTED_HOLLOW -> "Claro embrujado DarkWood"
        AppTheme.ENCHANTED_ELVEN_WOOD -> "Santuario élfico DarkWood"
        AppTheme.SHADOW_PINE_MIST -> "Pinos neblinosos DarkWood"
        AppTheme.WITCH_CABIN_WOODS -> "Cabaña con velas DarkWood"
        AppTheme.DARK_ACADEMIA -> "Biblioteca dark academia"
        AppTheme.MARTIAL_DOJO -> "Dojo de artes marciales"
        AppTheme.CYBER_BRAWLER -> "Arena callejera de neón"
        AppTheme.DRAGON_FURY -> "Llama de dragón"
        AppTheme.SAMURAI_DUEL -> "Duelo samurái luna de sangre"
        AppTheme.WARRIOR -> "Guerrero de hoja carmesí"
        AppTheme.NOIR_DETECTIVE -> "Cine negro bajo la lluvia"
        AppTheme.GOLDEN_HOUR_FILM -> "Hora dorada 35 mm"
        AppTheme.SCI_FI_ODYSSEY -> "Odisea sci-fi"
        AppTheme.THRILLER_RAIN -> "Lluvia cyberpunk"
        AppTheme.BLACK_AND_WHITE -> "Cine negro en blanco y negro"
        AppTheme.MAGICAL_GIRL_STAR -> "Varita de luz estelar"
        AppTheme.STRAWBERRY_MILK -> "Batido de fresa"
        AppTheme.BUTTERFLY_GLITTER -> "Brillo mariposa Y2K"
        AppTheme.BALLERINA_SILK -> "Cinta de seda de bailarina"
        AppTheme.CUTE_PASTEL_PINK -> "Rosa pastel kawaii"
        AppTheme.SAKURA_BLOSSOM -> "Flor de cerezo sakura"
        AppTheme.LAVENDER_FAIRY -> "Sueño de hada lavanda"
        AppTheme.COQUETTE_PEACH -> "Lazo coquette y melocotón"
        AppTheme.PRINCESS_ROSE -> "Princesa rosa de terciopelo"
        AppTheme.CUTE_CANDY_MINT -> "Dulces y pasteles"
        AppTheme.COSMIC_OCEAN -> "Océano del espacio profundo"
        AppTheme.LOFI_RAINY_BEDROOM -> "Medianoche lluviosa lo-fi"
        AppTheme.VAPORWAVE_RETRO -> "Atardecer vaporwave de los 80"
        AppTheme.MATCHA_ZEN -> "Jardín zen de matcha en Kioto"
        AppTheme.OBSIDIAN_VOID -> "Luz estelar de obsidiana"
        AppTheme.SOLAR_NEBULA -> "Oro solar y ámbar"
        AppTheme.EMERALD_ABYSS -> "Fosa esmeralda abisal"
        AppTheme.NEON_CYBER -> "Horizonte cyberpunk"
        AppTheme.CLASSIC -> "Pergamino clásico"
        AppTheme.OLD_VINTAGE -> "Sepia vintage antiguo"
        AppTheme.RAP_STREET -> "Rap y calor callejero"
        AppTheme.DEATH_METAL -> "Abismo de muerte y calavera"
    }
    com.lampo.note.ui.AppLanguage.FRENCH -> when (this) {
        AppTheme.DARK_WOOD -> "Forêt DarkWood"
        AppTheme.FIGHTING -> "Arène de combat"
        AppTheme.CINEMATIC -> "Réalisateur de cinéma"
        AppTheme.GIRL -> "Magie et paillettes"
        AppTheme.CARTOON_2D -> "Monde cartoon 2D"
        AppTheme.COMIC_POP_2D -> "Comic pop 2D"
        AppTheme.ANIME_SHONEN_2D -> "Esprit shonen 2D"
        AppTheme.COZY_TOON_CAFE -> "Café toon cosy 2D"
        AppTheme.GHIBLI_MEADOW_2D -> "Prairie de printemps 2D"
        AppTheme.RETRO_TOON_30S -> "Toon vintage des années 30"
        AppTheme.PIXEL_ARCADE_2D -> "Nuit arcade pixel 2D"
        AppTheme.STREET_GRAFFITI_2D -> "Graffiti urbain 2D"
        AppTheme.DREAMY_CLOUD_2D -> "Nuage neuf pastel 2D"
        AppTheme.HAUNTED_HOLLOW -> "Clairière hantée DarkWood"
        AppTheme.ENCHANTED_ELVEN_WOOD -> "Sanctuaire elfique DarkWood"
        AppTheme.SHADOW_PINE_MIST -> "Pins brumeux DarkWood"
        AppTheme.WITCH_CABIN_WOODS -> "Cabane aux bougies DarkWood"
        AppTheme.DARK_ACADEMIA -> "Bibliothèque dark academia"
        AppTheme.MARTIAL_DOJO -> "Dojo d'arts martiaux"
        AppTheme.CYBER_BRAWLER -> "Arène de rue néon"
        AppTheme.DRAGON_FURY -> "Flamme du dragon"
        AppTheme.SAMURAI_DUEL -> "Duel samouraï lune de sang"
        AppTheme.WARRIOR -> "Guerrier à la lame écarlate"
        AppTheme.NOIR_DETECTIVE -> "Film noir sous la pluie"
        AppTheme.GOLDEN_HOUR_FILM -> "Heure dorée 35 mm"
        AppTheme.SCI_FI_ODYSSEY -> "Odyssée sci-fi"
        AppTheme.THRILLER_RAIN -> "Pluie cyberpunk"
        AppTheme.BLACK_AND_WHITE -> "Cinéma noir en noir et blanc"
        AppTheme.MAGICAL_GIRL_STAR -> "Baguette de lumière stellaire"
        AppTheme.STRAWBERRY_MILK -> "Milkshake à la fraise"
        AppTheme.BUTTERFLY_GLITTER -> "Paillettes papillon Y2K"
        AppTheme.BALLERINA_SILK -> "Ruban de soie de ballerine"
        AppTheme.CUTE_PASTEL_PINK -> "Rose pastel kawaii"
        AppTheme.SAKURA_BLOSSOM -> "Fleurs de cerisier sakura"
        AppTheme.LAVENDER_FAIRY -> "Rêve de fée lavande"
        AppTheme.COQUETTE_PEACH -> "Ruban coquette et pêche"
        AppTheme.PRINCESS_ROSE -> "Princesse rose de velours"
        AppTheme.CUTE_CANDY_MINT -> "Bonbons et pastels"
        AppTheme.COSMIC_OCEAN -> "Océan de l'espace profond"
        AppTheme.LOFI_RAINY_BEDROOM -> "Minuit pluvieux lo-fi"
        AppTheme.VAPORWAVE_RETRO -> "Coucher de soleil vaporwave 80s"
        AppTheme.MATCHA_ZEN -> "Jardin zen matcha de Kyoto"
        AppTheme.OBSIDIAN_VOID -> "Lumière stellaire d'obsidienne"
        AppTheme.SOLAR_NEBULA -> "Or solaire et ambre"
        AppTheme.EMERALD_ABYSS -> "Fosse émeraude abyssale"
        AppTheme.NEON_CYBER -> "Horizon cyberpunk"
        AppTheme.CLASSIC -> "Parchemin classique"
        AppTheme.OLD_VINTAGE -> "Vieux vintage sépia"
        AppTheme.RAP_STREET -> "Rap et chaleur de rue"
        AppTheme.DEATH_METAL -> "Abîme de mort et crâne"
    }
    com.lampo.note.ui.AppLanguage.JAPANESE -> when (this) {
        AppTheme.DARK_WOOD -> "ダークウッドの森"
        AppTheme.FIGHTING -> "格闘アリーナ"
        AppTheme.CINEMATIC -> "映画監督"
        AppTheme.GIRL -> "ガーリーな魔法ときらめき"
        AppTheme.CARTOON_2D -> "2Dアニメの世界"
        AppTheme.COMIC_POP_2D -> "2Dコミックポップ"
        AppTheme.ANIME_SHONEN_2D -> "2Dアニメ少年の魂"
        AppTheme.COZY_TOON_CAFE -> "2Dほっこりトゥーンカフェ"
        AppTheme.GHIBLI_MEADOW_2D -> "2D描き込みの春の草原"
        AppTheme.RETRO_TOON_30S -> "2Dヴィンテージ1930年代トゥーン"
        AppTheme.PIXEL_ARCADE_2D -> "2Dピクセルアーケードの夜"
        AppTheme.STREET_GRAFFITI_2D -> "2Dストリートグラフィティ"
        AppTheme.DREAMY_CLOUD_2D -> "2Dふわふわパステルの雲"
        AppTheme.HAUNTED_HOLLOW -> "ダークウッドの呪われた窪地"
        AppTheme.ENCHANTED_ELVEN_WOOD -> "ダークウッドのエルフの聖域"
        AppTheme.SHADOW_PINE_MIST -> "ダークウッドの霧の松林"
        AppTheme.WITCH_CABIN_WOODS -> "ダークウッドの蝋燭の小屋"
        AppTheme.DARK_ACADEMIA -> "ダークアカデミアの図書館"
        AppTheme.MARTIAL_DOJO -> "格闘武術道場"
        AppTheme.CYBER_BRAWLER -> "ネオン街の格闘アリーナ"
        AppTheme.DRAGON_FURY -> "闘う竜の炎"
        AppTheme.SAMURAI_DUEL -> "侍の決闘・血月"
        AppTheme.WARRIOR -> "戦士の紅い刃"
        AppTheme.NOIR_DETECTIVE -> "雨のフィルム・ノワール"
        AppTheme.GOLDEN_HOUR_FILM -> "シネマのゴールデンアワー 35mm"
        AppTheme.SCI_FI_ODYSSEY -> "SFオデッセイ"
        AppTheme.THRILLER_RAIN -> "サイバーパンクの雨"
        AppTheme.BLACK_AND_WHITE -> "モノクロ・シネマノワール"
        AppTheme.MAGICAL_GIRL_STAR -> "星光の魔法の杖"
        AppTheme.STRAWBERRY_MILK -> "いちごミルクシェイク"
        AppTheme.BUTTERFLY_GLITTER -> "Y2Kちょうちょのきらめき"
        AppTheme.BALLERINA_SILK -> "バレリーナのシルクリボン"
        AppTheme.CUTE_PASTEL_PINK -> "かわいいパステルピンク"
        AppTheme.SAKURA_BLOSSOM -> "桜の花びら"
        AppTheme.LAVENDER_FAIRY -> "ラベンダーの妖精の夢"
        AppTheme.COQUETTE_PEACH -> "コケットなリボンとピーチ"
        AppTheme.PRINCESS_ROSE -> "ベルベットのローズ姫"
        AppTheme.CUTE_CANDY_MINT -> "甘いキャンディとパステル"
        AppTheme.COSMIC_OCEAN -> "深宇宙の海"
        AppTheme.LOFI_RAINY_BEDROOM -> "Lo-Fi 雨の真夜中"
        AppTheme.VAPORWAVE_RETRO -> "ヴェイパーウェイブ80年代の夕日"
        AppTheme.MATCHA_ZEN -> "京都の抹茶禅庭園"
        AppTheme.OBSIDIAN_VOID -> "黒曜石の星明かり"
        AppTheme.SOLAR_NEBULA -> "太陽の金と琥珀"
        AppTheme.EMERALD_ABYSS -> "エメラルドの深海溝"
        AppTheme.NEON_CYBER -> "サイバーパンクの地平"
        AppTheme.CLASSIC -> "クラシックな羊皮紙"
        AppTheme.OLD_VINTAGE -> "古びたヴィンテージのセピア"
        AppTheme.RAP_STREET -> "ラップとストリートの熱"
        AppTheme.DEATH_METAL -> "死の深淵と髑髏"
    }
    else -> titleEn
}

fun AppTheme.subtitleFor(lang: com.lampo.note.ui.AppLanguage): String = when (lang) {
    com.lampo.note.ui.AppLanguage.ARABIC -> subtitleAr
    com.lampo.note.ui.AppLanguage.GERMAN -> when (this) {
        AppTheme.DARK_WOOD -> "2D verschlungene uralte Wälder, leuchtende Glühwürmchen und bernsteinfarbener Laternendunst"
        AppTheme.FIGHTING -> "2D-Arcade-Kampfaura, aufsteigende Ki-Flammen, Speedlines und glühende Funken"
        AppTheme.CINEMATIC -> "Anamorphe türkis-orange Lens Flares, Scheinwerferstrahlen und goldenes Bokeh"
        AppTheme.GIRL -> "Süße schwebende 2D-Herzen, Bänder, glänzender Glitzer und Pastellwolken"
        AppTheme.CARTOON_2D -> "Cel-shadierte 2D-Wölkchen, kräftige Konturen, Hügel und hüpfende Sterne"
        AppTheme.COMIC_POP_2D -> "Kräftige Comic-Panels, Rasterpunkte und Pop-Art-Aktionsausbrüche"
        AppTheme.ANIME_SHONEN_2D -> "Cel-shadierte 2D-Anime-Aura, Kraftblitze und Sonnenuntergangsgeist"
        AppTheme.COZY_TOON_CAFE -> "Warm illustriertes 2D-Café mit Pastellwolken und Latte-Wärme"
        AppTheme.GHIBLI_MEADOW_2D -> "Üppige 2D-Hügel, schwebende Löwenzahnsamen und Sommerhimmel"
        AppTheme.RETRO_TOON_30S -> "Klassische Rubber-Hose-Tuscheanimation auf antikem Cremepapier"
        AppTheme.PIXEL_ARCADE_2D -> "16-Bit-Retro-Game-Himmel mit leuchtenden Neon-2D-Sternen und Wolken"
        AppTheme.STREET_GRAFFITI_2D -> "Urbane 2D-Sprühfarben-Popkolorit auf mitternächtlichem Beton"
        AppTheme.DREAMY_CLOUD_2D -> "Weiche 2D-Zuckerwatten-Wolken und schläfriges Sternenlicht"
        AppTheme.HAUNTED_HOLLOW -> "Mystisches Dämmerungsholz, violetter Nebel und leuchtende Eulenlaternen"
        AppTheme.ENCHANTED_ELVEN_WOOD -> "Biolumineszentes Waldlaub mit goldenen Elfen-Glühwürmchen"
        AppTheme.SHADOW_PINE_MIST -> "Stille nordische Kiefernsilhouetten im silbernen Mondlichtnebel"
        AppTheme.WITCH_CABIN_WOODS -> "Warmes Zedernholz, flackerndes Kerzenwachs und Waldkräuter"
        AppTheme.DARK_ACADEMIA -> "Mahagoni-Regale, antike Messinglampen und poetische Einsamkeit"
        AppTheme.MARTIAL_DOJO -> "Diszipliniertes Tempelholz, Schwarzgurt-Fokus und aufsteigende Chi-Energie"
        AppTheme.CYBER_BRAWLER -> "Elektrische Arcade-Combo-Funken, Neonfäuste und Hochspannungstempo"
        AppTheme.DRAGON_FURY -> "Loderndes Drachenfeuer, vulkanische Glut und unaufhaltsame Willenskraft"
        AppTheme.SAMURAI_DUEL -> "Blutroter Vollmond, Reflexe auf Katanastahl und treibende Blütenblätter"
        AppTheme.WARRIOR -> "Spartanischer Mut, geschmiedeter Stahl und kampfbereiter Fokus"
        AppTheme.NOIR_DETECTIVE -> "Klassische Leinwandschatten, Straßenlaternen-Halo und rauchige Intrige"
        AppTheme.GOLDEN_HOUR_FILM -> "Warmes Kodak-35-mm-Sonnenuntergangsflare, nostalgisches Bokeh und Kinowärme"
        AppTheme.SCI_FI_ODYSSEY -> "Epischer interstellarer Horizont, anamorphe blaue Streifen und Sternenlicht"
        AppTheme.THRILLER_RAIN -> "Neo-Noir-Regenschlieren auf Glas mit fernem Neon-Bokeh der Stadt"
        AppTheme.BLACK_AND_WHITE -> "Reiner monochromer Leinwandkontrast und zeitloser Minimalismus"
        AppTheme.MAGICAL_GIRL_STAR -> "2D-Anime-Magical-Girl-Nachthimmel mit goldenen Sternen und rosa Herzen"
        AppTheme.STRAWBERRY_MILK -> "Süße Beerencreme, 2D-Herzen und gemütlicher Kawaii-Tagebuchzauber"
        AppTheme.BUTTERFLY_GLITTER -> "Irisierender Y2K-Flieder-Glanz, schwebender Glitzer und verträumte Stimmung"
        AppTheme.BALLERINA_SILK -> "Anmutiger Rosé-Satin, zarte Schleifen und Schwanensee-Eleganz"
        AppTheme.CUTE_PASTEL_PINK -> "Weiches Baumwollrosa mit schwebenden 2D-Herzen und Kawaii-Glitzer"
        AppTheme.SAKURA_BLOSSOM -> "Abendliche Kirschblütenblätter treiben durch rosiges Zwielicht"
        AppTheme.LAVENDER_FAIRY -> "Verzauberter Flieder-Feenstaub, Sterne und verträumter Lavendelnebel"
        AppTheme.COQUETTE_PEACH -> "Warme Pfirsichspitze, zierliche Schleifen und altmodische Mädchenromantik"
        AppTheme.PRINCESS_ROSE -> "Königlicher Rosen-Samt, Tiara-Glitzer und mitternächtlicher Palastglanz"
        AppTheme.CUTE_CANDY_MINT -> "Zuckerwatten-Minze und Bubblegum-2D-Cartoon-Süße"
        AppTheme.COSMIC_OCEAN -> "Biolumineszente Ozeanwellen treffen auf tiefes Nebelsternlicht"
        AppTheme.LOFI_RAINY_BEDROOM -> "Gemütliche Regenschlieren am Fenster, violette Chill-Beats und nächtliches Lernen"
        AppTheme.VAPORWAVE_RETRO -> "Retro-Synthwave-Neonraster und gestreifter Cyber-Sonnenuntergang der 80er"
        AppTheme.MATCHA_ZEN -> "Ruhiges Bambusheiligtum, warmer grüner Tee und Teichkräuseln"
        AppTheme.OBSIDIAN_VOID -> "Tiefe OLED-Mitternachtsleere mit klaren silbernen Sternbildern"
        AppTheme.SOLAR_NEBULA -> "Strahlender goldener Sternenstaub und warme bernsteinfarbene Sonneneruptionen"
        AppTheme.EMERALD_ABYSS -> "Biolumineszente smaragdgrüne Tiefseeströmungen und stille Tiefe"
        AppTheme.NEON_CYBER -> "Futuristisches Neonraster in Magenta und Cyan"
        AppTheme.CLASSIC -> "Zeitloses warmes Elfenbein-Buchpapier für Klarheit am Tag"
        AppTheme.OLD_VINTAGE -> "Antikes in Leder gebundenes Tagebuch und warme Sepia-Nostalgie"
        AppTheme.RAP_STREET -> "Untergrund-Studio-Beats, Neon-Limette und Lyricist-Flow"
        AppTheme.DEATH_METAL -> "Schwerer gotischer Schatten in Karmesin und rohe Untergrund-Intensität"
    }
    com.lampo.note.ui.AppLanguage.SPANISH -> when (this) {
        AppTheme.DARK_WOOD -> "Bosques antiguos y retorcidos en 2D, luciérnagas brillantes y niebla de faroles ámbar"
        AppTheme.FIGHTING -> "Aura de batalla arcade 2D, llamas de ki ascendentes, líneas de velocidad y chispas"
        AppTheme.CINEMATIC -> "Destellos anamórficos turquesa y naranja, haces de foco y bokeh dorado"
        AppTheme.GIRL -> "Corazones 2D flotantes, cintas, destellos brillantes y nubes pastel"
        AppTheme.CARTOON_2D -> "Nubes 2D con sombreado cel, contornos marcados, colinas y estrellas saltarinas"
        AppTheme.COMIC_POP_2D -> "Viñetas de cómic marcadas, puntos de semitono y estallidos pop-art"
        AppTheme.ANIME_SHONEN_2D -> "Aura anime 2D con sombreado cel, rayos de poder y espíritu de atardecer"
        AppTheme.COZY_TOON_CAFE -> "Cafetería 2D ilustrada y cálida con nubes pastel y calidez de latte"
        AppTheme.GHIBLI_MEADOW_2D -> "Colinas 2D pintadas y frondosas, semillas de diente de león flotando y cielo de verano"
        AppTheme.RETRO_TOON_30S -> "Animación clásica de tinta rubber-hose sobre papel crema antiguo"
        AppTheme.PIXEL_ARCADE_2D -> "Cielo de videojuego retro de 16 bits con estrellas y nubes 2D de neón"
        AppTheme.STREET_GRAFFITI_2D -> "Colores pop de aerosol 2D sobre hormigón de medianoche"
        AppTheme.DREAMY_CLOUD_2D -> "Suaves nubes 2D de algodón de azúcar y luz estelar soñolienta"
        AppTheme.HAUNTED_HOLLOW -> "Madera mística del crepúsculo, niebla violeta y faroles de búho brillantes"
        AppTheme.ENCHANTED_ELVEN_WOOD -> "Copa forestal bioluminiscente con luciérnagas élficas doradas"
        AppTheme.SHADOW_PINE_MIST -> "Siluetas silenciosas de pinos nórdicos en niebla de luz de luna plateada"
        AppTheme.WITCH_CABIN_WOODS -> "Madera cálida de cedro, cera de vela parpadeante y hierbas del bosque"
        AppTheme.DARK_ACADEMIA -> "Estanterías de caoba, lámparas de latón antiguas y soledad poética"
        AppTheme.MARTIAL_DOJO -> "Madera de templo disciplinada, concentración de cinturón negro y energía chi ascendente"
        AppTheme.CYBER_BRAWLER -> "Chispas eléctricas de combos arcade, puños de neón y ritmo de alto voltaje"
        AppTheme.DRAGON_FURY -> "Fuego de dragón ardiente, brasas volcánicas y fuerza de voluntad imparable"
        AppTheme.SAMURAI_DUEL -> "Luna llena carmesí, reflejos de acero de katana y pétalos flotantes"
        AppTheme.WARRIOR -> "Coraje espartano, acero forjado y concentración lista para la batalla"
        AppTheme.NOIR_DETECTIVE -> "Sombras clásicas de la pantalla plateada, halo de farola e intriga ahumada"
        AppTheme.GOLDEN_HOUR_FILM -> "Destello cálido de atardecer Kodak 35 mm, bokeh nostálgico y calidez de cine"
        AppTheme.SCI_FI_ODYSSEY -> "Horizonte interestelar épico, estelas azules anamórficas y luz estelar"
        AppTheme.THRILLER_RAIN -> "Estelas de lluvia neo-noir en el cristal con bokeh de neón lejano"
        AppTheme.BLACK_AND_WHITE -> "Contraste monocromo puro de pantalla plateada y minimalismo atemporal"
        AppTheme.MAGICAL_GIRL_STAR -> "Cielo nocturno de chica mágica anime 2D con estrellas doradas y corazones rosas"
        AppTheme.STRAWBERRY_MILK -> "Crema dulce de frutos rojos, corazones 2D y encanto kawaii de diario"
        AppTheme.BUTTERFLY_GLITTER -> "Brillo lila iridiscente Y2K, destellos flotantes y ambiente de ensueño"
        AppTheme.BALLERINA_SILK -> "Satén sonrosado elegante, lazos delicados y elegancia de lago de los cisnes"
        AppTheme.CUTE_PASTEL_PINK -> "Rosa algodón suave con corazones 2D flotantes y destellos kawaii"
        AppTheme.SAKURA_BLOSSOM -> "Pétalos de cerezo al atardecer flotando en un crepúsculo rosado"
        AppTheme.LAVENDER_FAIRY -> "Polvo de hada lila encantado, estrellas y niebla de lavanda"
        AppTheme.COQUETTE_PEACH -> "Encaje melocotón cálido, lazos delicados y romance vintage"
        AppTheme.PRINCESS_ROSE -> "Terciopelo rosa real, destellos de tiara y glamour de palacio a medianoche"
        AppTheme.CUTE_CANDY_MINT -> "Menta de algodón de azúcar y dulzura cartoon 2D de chicle"
        AppTheme.COSMIC_OCEAN -> "Olas bioluminiscentes que se encuentran con la luz estelar de nebulosa"
        AppTheme.LOFI_RAINY_BEDROOM -> "Estelas de lluvia en la ventana, ritmos chill morados y estudio nocturno"
        AppTheme.VAPORWAVE_RETRO -> "Rejilla de neón synthwave retro y atardecer ciber de los 80 a rayas"
        AppTheme.MATCHA_ZEN -> "Santuario tranquilo de bambú, té verde cálido y ondas en el estanque"
        AppTheme.OBSIDIAN_VOID -> "Vacío de medianoche OLED profundo con constelaciones plateadas nítidas"
        AppTheme.SOLAR_NEBULA -> "Polvo estelar dorado radiante y erupciones solares ámbar cálidas"
        AppTheme.EMERALD_ABYSS -> "Corrientes esmeralda bioluminiscentes de aguas profundas y profundidad serena"
        AppTheme.NEON_CYBER -> "Rejilla de horizonte futurista en neón magenta y cian"
        AppTheme.CLASSIC -> "Papel de libro marfil cálido y atemporal para claridad diurna"
        AppTheme.OLD_VINTAGE -> "Diario antiguo encuadernado en cuero y nostalgia sepia cálida"
        AppTheme.RAP_STREET -> "Beats de estudio underground, lima neón y flow de letrista"
        AppTheme.DEATH_METAL -> "Sombra gótica carmesí pesada e intensidad underground cruda"
    }
    com.lampo.note.ui.AppLanguage.FRENCH -> when (this) {
        AppTheme.DARK_WOOD -> "Bois anciens et torsadés en 2D, lucioles lumineuses et brume de lanternes ambrées"
        AppTheme.FIGHTING -> "Aura de combat arcade 2D, flammes de ki montantes, lignes de vitesse et étincelles"
        AppTheme.CINEMATIC -> "Reflets anamorphiques turquoise et orange, faisceaux de projecteurs et bokeh doré"
        AppTheme.GIRL -> "Cœurs 2D flottants, rubans, paillettes brillantes et nuages pastel"
        AppTheme.CARTOON_2D -> "Nuages 2D en cel-shading, contours marqués, collines et étoiles bondissantes"
        AppTheme.COMIC_POP_2D -> "Cases de BD marquées, points de trame et éclats pop-art"
        AppTheme.ANIME_SHONEN_2D -> "Aura anime 2D en cel-shading, éclairs de puissance et esprit de coucher de soleil"
        AppTheme.COZY_TOON_CAFE -> "Café 2D illustré et chaleureux, nuages pastel et chaleur de latte"
        AppTheme.GHIBLI_MEADOW_2D -> "Collines 2D peintes et luxuriantes, graines de pissenlit flottantes et ciel d'été"
        AppTheme.RETRO_TOON_30S -> "Animation à l'encre rubber-hose classique sur papier crème ancien"
        AppTheme.PIXEL_ARCADE_2D -> "Ciel de jeu rétro 16 bits avec étoiles et nuages 2D néon"
        AppTheme.STREET_GRAFFITI_2D -> "Couleurs pop à la bombe 2D sur béton de minuit"
        AppTheme.DREAMY_CLOUD_2D -> "Nuages 2D en barbe à papa et lumière stellaire assoupie"
        AppTheme.HAUNTED_HOLLOW -> "Bois mystique du crépuscule, brume violette et lanternes chouettes lumineuses"
        AppTheme.ENCHANTED_ELVEN_WOOD -> "Canopée bioluminescente avec lucioles elfiques dorées"
        AppTheme.SHADOW_PINE_MIST -> "Silhouettes silencieuses de pins nordiques dans une brume d'argent lunaire"
        AppTheme.WITCH_CABIN_WOODS -> "Bois de cèdre chaleureux, cire de bougie vacillante et herbes des bois"
        AppTheme.DARK_ACADEMIA -> "Étagères en acajou, lampes en laiton anciennes et solitude poétique"
        AppTheme.MARTIAL_DOJO -> "Bois de temple discipliné, concentration de ceinture noire et énergie chi montante"
        AppTheme.CYBER_BRAWLER -> "Étincelles électriques de combos arcade, poings néon et tempo haute tension"
        AppTheme.DRAGON_FURY -> "Feu de dragon ardent, braises volcaniques et volonté inarrêtable"
        AppTheme.SAMURAI_DUEL -> "Pleine lune écarlate, reflets d'acier de katana et pétales flottants"
        AppTheme.WARRIOR -> "Courage spartiate, acier forgé et concentration prête au combat"
        AppTheme.NOIR_DETECTIVE -> "Ombres classiques du grand écran, halo de réverbère et intrigue enfumée"
        AppTheme.GOLDEN_HOUR_FILM -> "Reflet chaud de coucher de soleil Kodak 35 mm, bokeh nostalgique et chaleur de cinéma"
        AppTheme.SCI_FI_ODYSSEY -> "Horizon interstellaire épique, traînées bleues anamorphiques et lumière stellaire"
        AppTheme.THRILLER_RAIN -> "Traînées de pluie néo-noir sur verre et bokeh néon lointain de la ville"
        AppTheme.BLACK_AND_WHITE -> "Contraste monochrome pur du grand écran et minimalisme intemporel"
        AppTheme.MAGICAL_GIRL_STAR -> "Ciel nocturne de magical girl anime 2D avec étoiles dorées et cœurs roses"
        AppTheme.STRAWBERRY_MILK -> "Crème sucrée aux fruits rouges, cœurs 2D et charme kawaii de journal intime"
        AppTheme.BUTTERFLY_GLITTER -> "Brillance lilas iridescente Y2K, paillettes flottantes et ambiance rêveuse"
        AppTheme.BALLERINA_SILK -> "Satin rosé gracieux, nœuds délicats et élégance de lac des cygnes"
        AppTheme.CUTE_PASTEL_PINK -> "Rose coton doux avec cœurs 2D flottants et paillettes kawaii"
        AppTheme.SAKURA_BLOSSOM -> "Pétales de cerisier du soir dérivant dans un crépuscule rosé"
        AppTheme.LAVENDER_FAIRY -> "Poussière de fée lilas enchantée, étoiles et brume de lavande"
        AppTheme.COQUETTE_PEACH -> "Dentelle pêche chaleureuse, nœuds délicats et romance rétro"
        AppTheme.PRINCESS_ROSE -> "Velours rose royal, éclats de tiare et glamour de palais à minuit"
        AppTheme.CUTE_CANDY_MINT -> "Menthe barbe à papa et douceur cartoon 2D de chewing-gum"
        AppTheme.COSMIC_OCEAN -> "Vagues bioluminescentes rencontrant la lumière stellaire des nébuleuses"
        AppTheme.LOFI_RAINY_BEDROOM -> "Traînées de pluie à la fenêtre, beats chill violets et étude nocturne"
        AppTheme.VAPORWAVE_RETRO -> "Grille néon synthwave rétro et coucher de soleil cyber rayé des années 80"
        AppTheme.MATCHA_ZEN -> "Sanctuaire paisible de bambous, thé vert chaud et ondulations de l'étang"
        AppTheme.OBSIDIAN_VOID -> "Vide de minuit OLED profond avec constellations argentées nettes"
        AppTheme.SOLAR_NEBULA -> "Poussière stellaire dorée rayonnante et éruptions solaires ambrées"
        AppTheme.EMERALD_ABYSS -> "Courants émeraude bioluminescents des grands fonds et profondeur sereine"
        AppTheme.NEON_CYBER -> "Grille d'horizon futuriste néon magenta et cyan"
        AppTheme.CLASSIC -> "Papier de livre ivoire chaleureux et intemporel pour la clarté du jour"
        AppTheme.OLD_VINTAGE -> "Journal ancien relié de cuir et nostalgie sépia chaleureuse"
        AppTheme.RAP_STREET -> "Beats de studio underground, lime néon et flow de parolier"
        AppTheme.DEATH_METAL -> "Ombre gothique écarlate pesante et intensité underground brute"
    }
    com.lampo.note.ui.AppLanguage.JAPANESE -> when (this) {
        AppTheme.DARK_WOOD -> "2Dのねじれた古い森、光る蛍、琥珀色のランタンの霧"
        AppTheme.FIGHTING -> "2Dアーケードの闘気、立ち上る気の炎、スピード線、燃える火花"
        AppTheme.CINEMATIC -> "アナモルフィックな青緑と橙のフレア、スポットライトの光、金色のボケ"
        AppTheme.GIRL -> "浮かぶ2Dハート、リボン、つややかなきらめき、パステルの雲"
        AppTheme.CARTOON_2D -> "セル調の2D雲、太い輪郭、丘、跳ねる星"
        AppTheme.COMIC_POP_2D -> "大胆なコマ割り、網点、ポップアートの爆発"
        AppTheme.ANIME_SHONEN_2D -> "セル調の2Dアニメのオーラ、力の稲妻、夕暮れの魂"
        AppTheme.COZY_TOON_CAFE -> "パステルの雲とラテの温もりがある、温かい2Dカフェ"
        AppTheme.GHIBLI_MEADOW_2D -> "豊かな2Dの丘、漂うタンポポの綿毛、夏の空"
        AppTheme.RETRO_TOON_30S -> "アンティークなクリーム色の紙に描く、クラシックなラバーホース調インクアニメ"
        AppTheme.PIXEL_ARCADE_2D -> "光るネオンの2D星と雲がある16ビットレトロゲームの空"
        AppTheme.STREET_GRAFFITI_2D -> "真夜中のコンクリートに描く、都会的な2Dスプレーアート"
        AppTheme.DREAMY_CLOUD_2D -> "やわらかな綿あめのような2D雲と、眠たげな星の光"
        AppTheme.HAUNTED_HOLLOW -> "神秘的な夕暮れの木々、紫の霧、光るフクロウのランタン"
        AppTheme.ENCHANTED_ELVEN_WOOD -> "金色のエルフの蛍が舞う、生物発光の森の天蓋"
        AppTheme.SHADOW_PINE_MIST -> "銀色の月光の霧に浮かぶ、静かな北欧の松のシルエット"
        AppTheme.WITCH_CABIN_WOODS -> "温かな杉の木、揺れる蝋燭の灯、森のハーブ"
        AppTheme.DARK_ACADEMIA -> "マホガニーの本棚、真鍮のアンティークランプ、詩的な静寂"
        AppTheme.MARTIAL_DOJO -> "規律ある寺院の木、黒帯の集中、立ち上る気のエネルギー"
        AppTheme.CYBER_BRAWLER -> "電光のアーケードコンボ、ネオンの拳、高圧のテンポ"
        AppTheme.DRAGON_FURY -> "燃えさかる竜の炎、火山の残り火、止まらない意志"
        AppTheme.SAMURAI_DUEL -> "深紅の満月、刀身の反射、舞い散る花びら"
        AppTheme.WARRIOR -> "スパルタの勇気、鍛えられた鋼、戦いに備えた集中"
        AppTheme.NOIR_DETECTIVE -> "銀幕の影、街灯の光輪、煙る陰謀"
        AppTheme.GOLDEN_HOUR_FILM -> "暖かなコダック35mmの夕景フレア、郷愁のボケ、映画の温もり"
        AppTheme.SCI_FI_ODYSSEY -> "壮大な星間の地平線、アナモルフィックな青い光の筋、星の光"
        AppTheme.THRILLER_RAIN -> "ガラスを伝うネオノワールの雨筋と、遠くの街のネオンのボケ"
        AppTheme.BLACK_AND_WHITE -> "純粋なモノクロの銀幕コントラストと、時を超えたミニマリズム"
        AppTheme.MAGICAL_GIRL_STAR -> "金色の星とピンクのハートが輝く、2Dアニメ魔法少女の夜空"
        AppTheme.STRAWBERRY_MILK -> "甘いベリークリーム、2Dハート、かわいい日記の魅力"
        AppTheme.BUTTERFLY_GLITTER -> "虹色に光るY2Kライラック、浮かぶきらめき、夢見る雰囲気"
        AppTheme.BALLERINA_SILK -> "優雅なローズサテン、繊細なリボン、白鳥の湖の気品"
        AppTheme.CUTE_PASTEL_PINK -> "やわらかな綿のようなピンクに、浮かぶ2Dハートときらめき"
        AppTheme.SAKURA_BLOSSOM -> "夕暮れの桜の花びらが、バラ色の薄明を漂う"
        AppTheme.LAVENDER_FAIRY -> "魔法のライラック色の妖精の粉、星、夢見るようなラベンダーの霧"
        AppTheme.COQUETTE_PEACH -> "温かなピーチのレース、繊細なリボン、ヴィンテージの乙女なロマンス"
        AppTheme.PRINCESS_ROSE -> "王家のローズベルベット、ティアラの輝き、真夜中の宮殿の華やぎ"
        AppTheme.CUTE_CANDY_MINT -> "綿あめミントと風船ガムの2Dアニメの甘さ"
        AppTheme.COSMIC_OCEAN -> "生物発光の波と、深い星雲の星明かりが出会う"
        AppTheme.LOFI_RAINY_BEDROOM -> "窓を伝う雨、紫のチルビート、夜更けの勉強"
        AppTheme.VAPORWAVE_RETRO -> "レトロなシンセウェイブのネオングリッドと、縞模様の80年代サイバー夕景"
        AppTheme.MATCHA_ZEN -> "静かな竹林、温かな緑茶、池の波紋"
        AppTheme.OBSIDIAN_VOID -> "深いOLEDの真夜中の闇と、くっきりした銀の星座"
        AppTheme.SOLAR_NEBULA -> "輝く金色の星屑と、温かな琥珀色の太陽フレア"
        AppTheme.EMERALD_ABYSS -> "生物発光のエメラルドの深海流と、静かな深み"
        AppTheme.NEON_CYBER -> "未来的なマゼンタとシアンのネオングリッド"
        AppTheme.CLASSIC -> "昼間の見やすさのための、時を超えた温かなアイボリーの紙"
        AppTheme.OLD_VINTAGE -> "革装のアンティーク日記と、温かなセピアの郷愁"
        AppTheme.RAP_STREET -> "アンダーグラウンドのスタジオビート、ネオンライム、リリシストのフロウ"
        AppTheme.DEATH_METAL -> "重厚なゴシックの深紅の影と、生々しいアンダーグラウンドの激しさ"
    }
    else -> subtitleEn
}
