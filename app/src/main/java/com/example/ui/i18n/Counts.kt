package com.example.ui.i18n

/**
 * A count and the word that follows it, worded the way Arabic words numbers.
 *
 * Arabic does not put a number next to a fixed noun. Zero takes the plural with
 * a negation, one the singular, two the dual form, three to ten the plural, and
 * eleven and above the singular again. "3 نوتة" and "1 أيام متتالية" are the
 * kind of thing that tells a reader the app was not written for them.
 */
object Counts {

    /** How many notes are in the notebook. */
    fun notes(count: Int): String = when {
        count == 0 -> "مفيش ملاحظات"
        count == 1 -> "ملاحظة واحدة"
        count == 2 -> "ملاحظتين"
        count in 3..10 -> "$count ملاحظات"
        else -> "$count ملاحظة"
    }

    /** How many days in a row the writer has written. */
    fun streakDays(days: Int): String = when {
        days == 0 -> "مفيش أيام"
        days == 1 -> "يوم واحد"
        days == 2 -> "يومين"
        days in 3..10 -> "$days أيام متتالية"
        else -> "$days يومًا متتاليًا"
    }
}
