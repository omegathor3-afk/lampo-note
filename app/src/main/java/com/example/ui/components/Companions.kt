package com.example.ui.components

/**
 * The six companions, and what brings each of them.
 *
 * They are not decoration standing in a corner. Each one has a name, a role in
 * the writing, and a mission of its own: a number of notes typed by hand. They
 * join one at a time, so the home has something new to show for weeks instead of
 * handing over six faces on the first day and having nothing left.
 *
 * The names and the pairing with the drawings are the owner's own: مراسل is the
 * bottle, سهران the moon, سكون the closed moon, لمعة the star, قبضة the crab,
 * حكيم the octopus.
 */
enum class Companion(
    val kind: MascotKind,
    val ar: String,
    val en: String,
    val roleAr: String,
    val roleEn: String,
    val missionAr: String,
    val missionEn: String,
    /** Notes typed by hand before this one joins. Zero means it is there from the start. */
    val unlockAt: Int
) {
    MESSENGER(
        MascotKind.BOTTLE, "مراسل", "Messenger",
        "شايل نوتتك وموصّلها لبكرة",
        "Carries your note through to tomorrow",
        "أول نوتة تكتبها بإيدك",
        "Your first note, typed by hand",
        0
    ),
    SPARK(
        MascotKind.STAR, "لمعة", "Sparkle",
        "بتلقط أحسن كلمة في السطر",
        "Picks the best word out of the line",
        "نوتة كاملة بإيدك",
        "One whole note, typed by hand",
        1
    ),
    GRIP(
        MascotKind.CRAB, "قبضة", "Grip",
        "بيمسّك عليك لما اليوم يزنق",
        "Holds on for you when the day gets tight",
        "٣ نوتات بإيدك",
        "3 notes, typed by hand",
        3
    ),
    WISE(
        MascotKind.OCTOPUS, "حكيم", "Wise",
        "بيقرا اللي كتبته ويسألك سؤال",
        "Reads what you wrote and asks you a question",
        "٥ نوتات بإيدك",
        "5 notes, typed by hand",
        5
    ),
    NIGHT(
        MascotKind.MOON, "سهران", "Night owl",
        "بيسهر معاك لو كتبت بعد نص الليل",
        "Stays up with you when you write late",
        "٧ نوتات بإيدك",
        "7 notes, typed by hand",
        7
    ),
    STILL(
        MascotKind.MOON_CALM, "سكون", "Stillness",
        "بيسكت معاك من غير ما يستعجلك",
        "Sits quiet with you and never hurries you",
        "١٠ نوتات بإيدك",
        "10 notes, typed by hand",
        10
    );

    fun name(arabic: Boolean): String = if (arabic) ar else en

    fun role(arabic: Boolean): String = if (arabic) roleAr else roleEn

    fun mission(arabic: Boolean): String = if (arabic) missionAr else missionEn

    fun joined(handTypedNotes: Int): Boolean = handTypedNotes >= unlockAt
}

/** Who has arrived. Always at least the messenger. */
fun companionsJoined(handTypedNotes: Int): List<Companion> =
    Companion.values().filter { it.joined(handTypedNotes) }

/** The newest arrival: the one that stands on the home screen. */
fun companionCurrent(handTypedNotes: Int): Companion =
    companionsJoined(handTypedNotes).lastOrNull() ?: Companion.MESSENGER

/** The next one to work for, or null once all six are home. */
fun companionNext(handTypedNotes: Int): Companion? =
    Companion.values().firstOrNull { !it.joined(handTypedNotes) }

/** How far the writing has carried the next mission, from nothing to done. */
fun companionProgress(companion: Companion, handTypedNotes: Int): Float {
    if (companion.unlockAt <= 0) return 1f
    return (handTypedNotes.toFloat() / companion.unlockAt.toFloat()).coerceIn(0f, 1f)
}
