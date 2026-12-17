/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 */

package com.lampo.note.ui.i18n

/**
 * كل رقم في واجهة عربية بيعدّي من هنا.
 * السبب: الأرقام كانت بتطلع لاتينية في بعض الأماكن وعربية-هندية في غيرها، فالشاشة الواحدة
 * كان فيها نظامين (٧ و 7). دالة واحدة بتحوّل، وكل مكان بيستخدمها.
 */
private val ARABIC_INDIC = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

fun String.arabicDigits(): String {
    var hasDigit = false
    for (c in this) if (c in '0'..'9') { hasDigit = true; break }
    if (!hasDigit) return this
    val out = StringBuilder(length)
    for (c in this) out.append(if (c in '0'..'9') ARABIC_INDIC[c - '0'] else c)
    return out.toString()
}

/** الرقم بصيغة اللغة الحالية: عربي-هندي لو الواجهة عربية، لاتيني لو إنجليزي. */
fun num(value: Number, arabic: Boolean): String =
    if (arabic) value.toString().arabicDigits() else value.toString()

/** نص فيه أرقام: بيتحوّل كله لو الواجهة عربية. */
fun digits(text: String, arabic: Boolean): String = if (arabic) text.arabicDigits() else text
