package com.example.ui.i18n

import com.example.ui.AppLanguage

/**
 * The digits a screen shows, in the digits its language reads.
 *
 * Arabic is read with ٠١٢٣٤٥٦٧٨٩. A counter printed as "0 كلمة" inside an Arabic
 * sentence is a small thing that makes the whole screen feel half-translated, so
 * numbers a person reads go through here.
 */
object Digits {
    private val ARABIC = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun of(value: String, language: AppLanguage): String {
        if (language != AppLanguage.ARABIC) return value
        val out = StringBuilder(value.length)
        for (ch in value) {
            out.append(if (ch in '0'..'9') ARABIC[ch - '0'] else ch)
        }
        return out.toString()
    }

    fun of(value: Int, language: AppLanguage): String = of(value.toString(), language)

    /**
     * A version number in the digits its language reads: "1.0.21" becomes "١٫٠٫٢١" in Arabic,
     * with the Arabic decimal separator, and stays as it is in every other language.
     */
    fun version(value: String, language: AppLanguage): String {
        if (language != AppLanguage.ARABIC) return value
        return of(value, language).replace('.', '\u066B')
    }

    /** The same text with any Latin digits written in Arabic. */
    fun arText(value: String): String = of(value, AppLanguage.ARABIC)

    /** The Arabic form, for the Arabic string table, where the language is fixed. */
    fun ar(value: Int): String = of(value.toString(), AppLanguage.ARABIC)
}
