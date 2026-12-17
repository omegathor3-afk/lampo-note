/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.encourage

/**
 * The encouragement engine: what fires, what the lamp says, what the butterfly does.
 *
 * Pure Kotlin, no Compose, so the rules can be reasoned about and changed without
 * touching the screen. The UI only asks this object what to show.
 *
 * Rules that keep it from being annoying, from the approved design:
 *  - nothing speaks while the user is mid-word (the caller waits until typing has
 *    been still for [TYPING_SETTLE_MS])
 *  - one line at a time, [LINE_MS] each, and each trigger speaks once per session
 *  - when two events land together the stronger one wins and the other is dropped,
 *    not queued
 */

enum class EncourageEvent(val priority: Int) {
    GOAL_HIT(90),
    STREAK_MILESTONE(85),
    FREEZE_SAVED(80),
    CAME_BACK(70),
    FIRST_NOTE_OF_DAY(60),
    STREAK_DAY(55),
    WORD_RECOVERED(40),
    WORD_FINISHED(20),
    FIRST_EVER_NOTE(75),
    DAY_UNDER_GOAL(30),
    LONG_PAUSE(10)
}

enum class ButterflyState { NONE, HAPPY, CELEBRATE, WORRIED }

/**
 * How the butterfly behaves for an event: whether it stays or passes through.
 * STAY means it settles on the lamp handle until the next event.
 */
data class ButterflyCue(val state: ButterflyState, val stay: Boolean, val holdMs: Long)

object EncourageEngine {

    const val TYPING_SETTLE_MS = 1_200L
    const val LINE_MS = 6_000L
    const val CELEBRATE_PASS_MS = 1_600L
    const val WORRIED_HOLD_MS = 4_000L

    /** Every trigger that can speak, once per session each. */
    private val spoken = HashSet<EncourageEvent>()

    fun resetSession() {
        spoken.clear()
    }

    fun hasSpoken(event: EncourageEvent): Boolean = event in spoken

    fun markSpoken(event: EncourageEvent) {
        spoken.add(event)
    }

    /**
     * Pick the line for an event. Null means the lamp stays quiet and the butterfly
     * carries the moment on its own.
     */
    fun line(event: EncourageEvent, n: Int = 0): String? = when (event) {
        EncourageEvent.FIRST_NOTE_OF_DAY -> pick(
            "أول سطر النهارده. كمّل.",
            "بدأت. ده أهم سطر في اليوم.",
            "أهو بدأنا. كمّل على راحتك."
        )
        EncourageEvent.GOAL_HIT -> pick(
            "الهدف خلص. مش قلتلك؟",
            "هدف النهارده تم. حلو أوي.",
            "خلصت الهدف. ارتاح بقى."
        )
        EncourageEvent.STREAK_DAY -> "يوم $n. السلسلة شغالة."
        EncourageEvent.STREAK_MILESTONE -> pick(
            "$n يوم ورا بعض. ده مش صدفة.",
            "$n يوم. إنت ثابت والله.",
            "$n يوم على التوالي. أنا فخور بيك."
        )
        EncourageEvent.CAME_BACK -> pick(
            "وحشتني. ابدأ بسطر واحد بس.",
            "رجعت. ده اللي يهم.",
            "غبت شوية. مفيش مشكلة، ابدأ من هنا."
        )
        EncourageEvent.FREEZE_SAVED -> pick(
            "أنا حافظتلك على السلسلة. متقلقش.",
            "النهارده كان محفوظ. كمّل عادي.",
            "متقلقش، السلسلة زي ما هي."
        )
        EncourageEvent.WORD_RECOVERED -> "رجّعتها صح. كده."
        EncourageEvent.WORD_FINISHED -> null
        EncourageEvent.FIRST_EVER_NOTE -> pick(
            "دي أول صفحة. حلو.",
            "أول صفحة خلصت. حلو.",
            "أهي أول صفحة. مبروك عليك."
        )
        EncourageEvent.DAY_UNDER_GOAL -> pick(
            "النهارده عدّى. بكرة يوم جديد.",
            "معلش. النهارده مش كل حاجة.",
            "خلاص، النهارده خلص. بكرة أحسن."
        )
        EncourageEvent.LONG_PAUSE -> pick(
            "خد نفسك. أنا هنا.",
            "براحتك. أنا مستنيك.",
            "خد وقتك."
        )
    }

    fun butterfly(event: EncourageEvent): ButterflyCue = when (event) {
        EncourageEvent.GOAL_HIT,
        EncourageEvent.STREAK_MILESTONE ->
            ButterflyCue(ButterflyState.CELEBRATE, stay = false, holdMs = CELEBRATE_PASS_MS)

        EncourageEvent.DAY_UNDER_GOAL ->
            ButterflyCue(ButterflyState.WORRIED, stay = true, holdMs = WORRIED_HOLD_MS)

        EncourageEvent.WORD_FINISHED,
        EncourageEvent.WORD_RECOVERED,
        EncourageEvent.FIRST_NOTE_OF_DAY,
        EncourageEvent.FIRST_EVER_NOTE,
        EncourageEvent.FREEZE_SAVED,
        EncourageEvent.CAME_BACK,
        EncourageEvent.STREAK_DAY ->
            ButterflyCue(ButterflyState.HAPPY, stay = true, holdMs = LINE_MS)

        EncourageEvent.LONG_PAUSE ->
            ButterflyCue(ButterflyState.NONE, stay = false, holdMs = 0L)
    }

    /**
     * Resolve a batch of events that arrived together into the single moment to show.
     * Returns null when everything in the batch was already spoken this session.
     */
    fun resolve(events: List<EncourageEvent>): EncourageEvent? =
        events.filter { it !in spoken }.maxByOrNull { it.priority }

    private fun pick(vararg options: String): String = options.random()
}
