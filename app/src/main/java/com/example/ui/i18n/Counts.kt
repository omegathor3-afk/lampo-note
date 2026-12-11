package com.example.ui.i18n

/**
 * The word after a count, in the form that count takes in Arabic.
 *
 * The number itself is shown separately, in Arabic digits, so these are the
 * words only: zero takes the singular, one the singular with its own word, two
 * the dual form, three to ten the plural, and eleven and above the singular
 * again.
 */
object Counts {

    /** The word under a count of notes. */
    fun notes(count: Int): String = when {
        count == 0 -> "ملاحظة"
        count == 1 -> "ملاحظة واحدة"
        count == 2 -> "ملاحظتان"
        count in 3..10 -> "ملاحظات"
        else -> "ملاحظة"
    }

    /** The word under a count of notes written today. */
    fun notesToday(count: Int): String = when {
        count == 0 -> "نوتة النهاردة"
        count == 1 -> "نوتة النهاردة"
        count == 2 -> "نوتتين النهاردة"
        count in 3..10 -> "نوتات النهاردة"
        else -> "نوتة النهاردة"
    }

    /** The word under a count of days in a row. */
    fun streakDays(days: Int): String = when {
        days == 0 -> "يوم"
        days == 1 -> "يوم واحد"
        days == 2 -> "يومان"
        days in 3..10 -> "أيام متتالية"
        else -> "يوم متتالي"
    }
}
