/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.book

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * An individual sticker placed on a book page.
 * Coordinates are stored as relative percentages (0.0f..1.0f) so placement scales
 * accurately across phones, foldables, and tablets.
 */
data class BookSticker(
    val id: String = UUID.randomUUID().toString(),
    val stickerId: String,
    val category: String = "Cute",
    val xPercent: Float = 0.5f,
    val yPercent: Float = 0.5f,
    val scale: Float = 1.0f,
    val rotation: Float = 0f,
    val zIndex: Int = 0,
    val hasWhiteOutline: Boolean = true,
    val outlineThickness: Float = 2.5f,
    val hasShadow: Boolean = true,
    val opacity: Float = 1.0f
) {
    val normalizedX: Float get() = xPercent
    val normalizedY: Float get() = yPercent

    constructor(
        id: String = UUID.randomUUID().toString(),
        stickerId: String,
        category: String = "Cute",
        normalizedX: Float,
        normalizedY: Float
    ) : this(
        id = id,
        stickerId = stickerId,
        category = category,
        xPercent = normalizedX,
        yPercent = normalizedY,
        scale = 1.0f,
        rotation = 0f,
        zIndex = 0,
        hasWhiteOutline = true,
        outlineThickness = 2.5f,
        hasShadow = true,
        opacity = 1.0f
    )

    fun toJson(): JSONObject {
        val obj = JSONObject()
        obj.put("id", id)
        obj.put("stickerId", stickerId)
        obj.put("category", category)
        obj.put("xPercent", xPercent.toDouble())
        obj.put("yPercent", yPercent.toDouble())
        obj.put("scale", scale.toDouble())
        obj.put("rotation", rotation.toDouble())
        obj.put("zIndex", zIndex)
        obj.put("hasWhiteOutline", hasWhiteOutline)
        obj.put("outlineThickness", outlineThickness.toDouble())
        obj.put("hasShadow", hasShadow)
        obj.put("opacity", opacity.toDouble())
        return obj
    }

    companion object {
        fun fromJson(obj: JSONObject): BookSticker {
            return BookSticker(
                id = obj.optString("id", UUID.randomUUID().toString()),
                stickerId = obj.optString("stickerId", "flower_rose"),
                category = obj.optString("category", "Feminine"),
                xPercent = obj.optDouble("xPercent", 0.5).toFloat(),
                yPercent = obj.optDouble("yPercent", 0.5).toFloat(),
                scale = obj.optDouble("scale", 1.0).toFloat().coerceIn(0.4f, 3.0f),
                rotation = obj.optDouble("rotation", 0.0).toFloat(),
                zIndex = obj.optInt("zIndex", 0),
                hasWhiteOutline = obj.optBoolean("hasWhiteOutline", true),
                outlineThickness = obj.optDouble("outlineThickness", 2.5).toFloat(),
                hasShadow = obj.optBoolean("hasShadow", true),
                opacity = obj.optDouble("opacity", 1.0).toFloat().coerceIn(0.2f, 1.0f)
            )
        }

        fun parseList(jsonStr: String?): List<BookSticker> {
            if (jsonStr.isNullOrBlank()) return emptyList()
            val list = mutableListOf<BookSticker>()
            try {
                val array = JSONArray(jsonStr)
                for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    list.add(fromJson(item))
                }
            } catch (_: Exception) {
                // Return whatever parsed so far or empty
            }
            return list
        }

        fun serializeList(stickers: List<BookSticker>): String {
            val array = JSONArray()
            stickers.forEach { array.put(it.toJson()) }
            return array.toString()
        }

        fun toJson(stickers: List<BookSticker>): String = serializeList(stickers)
    }
}

/**
 * Definition of a sticker available in the library picker.
 */
data class StickerDefinition(
    val id: String,
    val name: String,
    val category: String,
    val glyph: String,
    val description: String = "",
    /** Set for stickers the user made from a photo or a drawing. */
    val imagePath: String? = null,
    val isCustom: Boolean = false
)

object StickerLibrary {

    val categories = listOf(
        "Cute",
        "Feminine",
        "Vintage",
        "Fantasy",
        "Nature",
        "Study",
        "Minimal",
        "Space",
        "Ocean",
        "Music",
        "Food",
        "Travel",
        "Celebration",
        "Weather",
        "Symbols",
        "Arabic"
    )

    val allStickers: List<StickerDefinition> = listOf(
        // === CUTE ===
        StickerDefinition("cute_teddy", "Teddy Bear", "Cute", "🧸"),
        StickerDefinition("cute_ribbon_bow", "Pink Ribbon", "Cute", "🎀"),
        StickerDefinition("cute_bunny", "Little Bunny", "Cute", "🐰"),
        StickerDefinition("cute_kitten", "White Kitten", "Cute", "🐱"),
        StickerDefinition("cute_sparkle_star", "Sweet Sparkle", "Cute", "✨"),
        StickerDefinition("cute_strawberry", "Wild Berry", "Cute", "🍓"),
        StickerDefinition("cute_fluffy_cloud", "Dream Cloud", "Cute", "☁️"),
        StickerDefinition("cute_cupcake", "Sweet Pastry", "Cute", "🧁"),
        StickerDefinition("cute_boba", "Milk Tea", "Cute", "🧋"),
        StickerDefinition("cute_star_candy", "Star Confetti", "Cute", "⭐"),
        StickerDefinition("cute_heart_sparkle", "Glow Heart", "Cute", "💖"),

        // === FEMININE ===
        StickerDefinition("fem_rose_bloom", "Blush Rose", "Feminine", "🌹"),
        StickerDefinition("fem_cherry_blossom", "Sakura Blossom", "Feminine", "🌸"),
        StickerDefinition("fem_butterfly", "Silk Butterfly", "Feminine", "🦋"),
        StickerDefinition("fem_tulip", "Pink Tulip", "Feminine", "🌷"),
        StickerDefinition("fem_perfume", "Perfume Bottle", "Feminine", "🧴"),
        StickerDefinition("fem_coquette_bow", "Coquette Bow", "Feminine", "🎀"),
        StickerDefinition("fem_heart_ribbon", "Ribbon Heart", "Feminine", "💝"),
        StickerDefinition("fem_pearl_necklace", "Pearl Gem", "Feminine", "🦪"),
        StickerDefinition("fem_swan", "Graceful Swan", "Feminine", "🦢"),
        StickerDefinition("fem_hydrangea", "Bouquet", "Feminine", "💐"),

        // === VINTAGE ===
        StickerDefinition("vin_wax_seal", "Crimson Wax Seal", "Vintage", "🏷️"),
        StickerDefinition("vin_quill", "Feather Quill", "Vintage", "🪶"),
        StickerDefinition("vin_pocket_watch", "Pocket Watch", "Vintage", "🕰️"),
        StickerDefinition("vin_old_key", "Antique Key", "Vintage", "🗝️"),
        StickerDefinition("vin_compass", "Brass Compass", "Vintage", "🧭"),
        StickerDefinition("vin_scroll", "Ancient Scroll", "Vintage", "📜"),
        StickerDefinition("vin_hourglass", "Sand Hourglass", "Vintage", "⏳"),
        StickerDefinition("vin_postage", "Postage Stamp", "Vintage", "📮"),
        StickerDefinition("vin_candle", "Wax Candle", "Vintage", "🕯️"),
        StickerDefinition("vin_cameo", "Victorian Cameo", "Vintage", "🪙"),

        // === FANTASY ===
        StickerDefinition("fan_crystal_ball", "Crystal Sphere", "Fantasy", "🔮"),
        StickerDefinition("fan_crescent_moon", "Crescent Moon", "Fantasy", "🌙"),
        StickerDefinition("fan_magic_wand", "Star Wand", "Fantasy", "🪄"),
        StickerDefinition("fan_constellation", "Milky Way", "Fantasy", "🌌"),
        StickerDefinition("fan_potion", "Elixir Vial", "Fantasy", "🧪"),
        StickerDefinition("fan_crown", "Golden Tiara", "Fantasy", "👑"),
        StickerDefinition("fan_mystic_eye", "Amulet", "Fantasy", "🧿"),
        StickerDefinition("fan_shooting_star", "Shooting Comet", "Fantasy", "🌠"),
        StickerDefinition("fan_dragon", "Mythic Dragon", "Fantasy", "🐉"),

        // === NATURE ===
        StickerDefinition("nat_monstera", "Monstera Frond", "Nature", "🌿"),
        StickerDefinition("nat_sunflower", "Warm Sunflower", "Nature", "🌻"),
        StickerDefinition("nat_autumn_leaf", "Maple Leaf", "Nature", "🍁"),
        StickerDefinition("nat_lavender", "Lavender Sprig", "Nature", "🪻"),
        StickerDefinition("nat_shamrock", "Clover Leaf", "Nature", "☘️"),
        StickerDefinition("nat_pinecone", "Forest Pine", "Nature", "🌲"),
        StickerDefinition("nat_seashell", "Ocean Shell", "Nature", "🐚"),
        StickerDefinition("nat_seedling", "Green Sprout", "Nature", "🌱"),
        StickerDefinition("nat_daisy", "White Daisy", "Nature", "🌼"),

        // === STUDY ===
        StickerDefinition("stu_books_stack", "Antique Books", "Study", "📚"),
        StickerDefinition("stu_fountain_pen", "Fountain Pen", "Study", "🖋️"),
        StickerDefinition("stu_glasses", "Spectacles", "Study", "👓"),
        StickerDefinition("stu_coffee_cup", "Steaming Roast", "Study", "☕"),
        StickerDefinition("stu_lightbulb", "Epiphany Bulb", "Study", "💡"),
        StickerDefinition("stu_bookmark", "Bookmark Ribbon", "Study", "📑"),
        StickerDefinition("stu_notebook", "Pocket Journal", "Study", "📓"),
        StickerDefinition("stu_magnifier", "Reading Glass", "Study", "🔍"),

        // === MINIMAL ===
        StickerDefinition("min_diamond", "Clean Diamond", "Minimal", "◈"),
        StickerDefinition("min_sparkle_cross", "Minimal Sparkle", "Minimal", "✧"),
        StickerDefinition("min_outline_heart", "Hollow Heart", "Minimal", "♡"),
        StickerDefinition("min_asterisk", "Typographic Star", "Minimal", "✳"),
        StickerDefinition("min_bullet", "Ornamental Dot", "Minimal", "•"),
        StickerDefinition("min_flourish", "Page Divider", "Minimal", "⸻"),
        StickerDefinition("min_sun_burst", "Sun Ray", "Minimal", "☼"),
        StickerDefinition("min_branch", "Laurel Branch", "Minimal", "⸙"),

        // === SPACE ===
        StickerDefinition("spc_rocket", "Rocket", "Space", "🚀"),
        StickerDefinition("spc_satellite", "Satellite", "Space", "🛰️"),
        StickerDefinition("spc_planet", "Ringed Planet", "Space", "🪐"),
        StickerDefinition("spc_telescope", "Telescope", "Space", "🔭"),
        StickerDefinition("spc_comet", "Comet", "Space", "☄️"),
        StickerDefinition("spc_ufo", "Flying Saucer", "Space", "🛸"),
        StickerDefinition("spc_galaxy", "Spiral Galaxy", "Space", "🌠"),
        StickerDefinition("spc_moon_face", "Moon Face", "Space", "🌜"),
        StickerDefinition("spc_sun", "Bright Sun", "Space", "☀️"),
        StickerDefinition("spc_earth", "Blue Earth", "Space", "🌍"),

        // === OCEAN ===
        StickerDefinition("oce_wave", "Rolling Wave", "Ocean", "🌊"),
        StickerDefinition("oce_shell", "Spiral Shell", "Ocean", "🐚"),
        StickerDefinition("oce_fish", "Little Fish", "Ocean", "🐠"),
        StickerDefinition("oce_whale", "Whale", "Ocean", "🐋"),
        StickerDefinition("oce_dolphin", "Dolphin", "Ocean", "🐬"),
        StickerDefinition("oce_octopus", "Octopus", "Ocean", "🐙"),
        StickerDefinition("oce_coral", "Coral", "Ocean", "🪸"),
        StickerDefinition("oce_anchor", "Anchor", "Ocean", "⚓"),
        StickerDefinition("oce_sailboat", "Sailboat", "Ocean", "⛵"),
        StickerDefinition("oce_bubbles", "Bubbles", "Ocean", "🫧"),

        // === MUSIC ===
        StickerDefinition("mus_note", "Music Note", "Music", "🎵"),
        StickerDefinition("mus_notes", "Double Note", "Music", "🎶"),
        StickerDefinition("mus_guitar", "Guitar", "Music", "🎸"),
        StickerDefinition("mus_piano", "Piano", "Music", "🎹"),
        StickerDefinition("mus_violin", "Violin", "Music", "🎻"),
        StickerDefinition("mus_mic", "Microphone", "Music", "🎤"),
        StickerDefinition("mus_headphones", "Headphones", "Music", "🎧"),
        StickerDefinition("mus_drum", "Drum", "Music", "🥁"),
        StickerDefinition("mus_sax", "Saxophone", "Music", "🎷"),
        StickerDefinition("mus_vinyl", "Vinyl Record", "Music", "💿"),

        // === FOOD ===
        StickerDefinition("food_coffee", "Coffee Cup", "Food", "☕"),
        StickerDefinition("food_tea", "Tea Cup", "Food", "🍵"),
        StickerDefinition("food_croissant", "Croissant", "Food", "🥐"),
        StickerDefinition("food_cake", "Slice of Cake", "Food", "🍰"),
        StickerDefinition("food_donut", "Donut", "Food", "🍩"),
        StickerDefinition("food_pizza", "Pizza", "Food", "🍕"),
        StickerDefinition("food_ice_cream", "Ice Cream", "Food", "🍦"),
        StickerDefinition("food_honey", "Honey Pot", "Food", "🍯"),
        StickerDefinition("food_grapes", "Grapes", "Food", "🍇"),
        StickerDefinition("food_avocado", "Avocado", "Food", "🥑"),

        // === TRAVEL ===
        StickerDefinition("trv_plane", "Paper Plane", "Travel", "✈️"),
        StickerDefinition("trv_map", "Map", "Travel", "🗺️"),
        StickerDefinition("trv_suitcase", "Suitcase", "Travel", "🧳"),
        StickerDefinition("trv_camera", "Camera", "Travel", "📷"),
        StickerDefinition("trv_globe", "Globe", "Travel", "🌐"),
        StickerDefinition("trv_tent", "Tent", "Travel", "⛺"),
        StickerDefinition("trv_mountain", "Mountain", "Travel", "🏔️"),
        StickerDefinition("trv_palm", "Palm Tree", "Travel", "🌴"),
        StickerDefinition("trv_passport", "Passport", "Travel", "🛂"),
        StickerDefinition("trv_compass", "Compass", "Travel", "🧭"),

        // === CELEBRATION ===
        StickerDefinition("cel_party", "Party Popper", "Celebration", "🎉"),
        StickerDefinition("cel_balloon", "Balloon", "Celebration", "🎈"),
        StickerDefinition("cel_gift", "Gift Box", "Celebration", "🎁"),
        StickerDefinition("cel_cake", "Birthday Cake", "Celebration", "🎂"),
        StickerDefinition("cel_confetti", "Confetti Ball", "Celebration", "🎊"),
        StickerDefinition("cel_trophy", "Trophy", "Celebration", "🏆"),
        StickerDefinition("cel_medal", "Medal", "Celebration", "🏅"),
        StickerDefinition("cel_sparkler", "Sparkler", "Celebration", "🎇"),

        // === WEATHER ===
        StickerDefinition("wea_rain", "Rain Cloud", "Weather", "🌧️"),
        StickerDefinition("wea_snow", "Snowflake", "Weather", "❄️"),
        StickerDefinition("wea_rainbow", "Rainbow", "Weather", "🌈"),
        StickerDefinition("wea_lightning", "Lightning", "Weather", "⚡"),
        StickerDefinition("wea_fog", "Fog", "Weather", "🌫️"),
        StickerDefinition("wea_wind", "Wind", "Weather", "🌬️"),
        StickerDefinition("wea_umbrella", "Umbrella", "Weather", "☂️"),
        StickerDefinition("wea_sunrise", "Sunrise", "Weather", "🌅"),

        // === SYMBOLS ===
        StickerDefinition("sym_heart", "Heart", "Symbols", "❤️"),
        StickerDefinition("sym_sparkles", "Sparkles", "Symbols", "✨"),
        StickerDefinition("sym_infinity", "Infinity", "Symbols", "♾️"),
        StickerDefinition("sym_check", "Check", "Symbols", "✅"),
        StickerDefinition("sym_star_outline", "Star Outline", "Symbols", "☆"),
        StickerDefinition("sym_flower_dot", "Flower Dot", "Symbols", "❀"),
        StickerDefinition("sym_arrow", "Arrow", "Symbols", "➳"),
        StickerDefinition("sym_quote", "Quote Mark", "Symbols", "❝"),
        StickerDefinition("sym_diamond_small", "Small Diamond", "Symbols", "❖"),
        StickerDefinition("sym_peace", "Peace", "Symbols", "☮️"),

        // === ARABIC ===
        StickerDefinition("ar_bism", "Bismillah Mark", "Arabic", "﷽"),
        StickerDefinition("ar_moon", "Ramadan Crescent", "Arabic", "🌙"),
        StickerDefinition("ar_lantern", "Fanous Lantern", "Arabic", "🏮"),
        StickerDefinition("ar_coffee", "Arabic Coffee", "Arabic", "☕"),
        StickerDefinition("ar_henna", "Henna Flower", "Arabic", "🌺"),
        StickerDefinition("ar_oud", "Oud", "Arabic", "🎻"),
        StickerDefinition("ar_camel", "Camel", "Arabic", "🐪"),
        StickerDefinition("ar_palm_date", "Dates", "Arabic", "🌴"),
        StickerDefinition("ar_star", "Eight Point Star", "Arabic", "✴️"),
        StickerDefinition("ar_pen", "Calligraphy Pen", "Arabic", "🖊️")
    )

    fun getByCategory(category: String): List<StickerDefinition> {
        if (category.equals(CustomStickerStore.CATEGORY, ignoreCase = true)) {
            return CustomStickerStore.current()
        }
        return allStickers.filter { it.category.equals(category, ignoreCase = true) }
    }

    /** Categories shown in the picker: the user's own stickers first. */
    fun categoriesWithCustom(): List<String> = listOf(CustomStickerStore.CATEGORY) + categories

    /** Categories that stay free in every build; all others sit behind the STICKER_PACKS premium gate. */
    val FREE_CATEGORIES: Set<String> = setOf("Cute", "Study", "Minimal", "Nature", "Symbols", "Arabic")

    fun isPremiumCategory(category: String): Boolean =
        category != CustomStickerStore.CATEGORY && category !in FREE_CATEGORIES

    fun findDefinition(id: String): StickerDefinition {
        CustomStickerStore.current().find { it.id == id }?.let { return it }
        return allStickers.find { it.id == id } ?: allStickers.first()
    }
}
