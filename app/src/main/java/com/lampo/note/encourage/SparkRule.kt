/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 */

package com.lampo.note.encourage

/**
 * قاعدة «لمعة» وحدها، من غير أندرويد، عشان تتختبر.
 * لمعة بتطلع أول ١٠ كلمات بإيد النهاردة، مرة واحدة في اليوم.
 * الكلمات بتيجي من PasteGuard.typedWordsToday() — يعني اللصق مش بيقربها.
 */
object SparkRule {

    const val TARGET_WORDS = 10
    const val CHARACTER = "لمعة"

    fun shouldUnlock(words: Int, doneDate: String, today: String): Boolean =
        doneDate != today && words >= TARGET_WORDS
}
