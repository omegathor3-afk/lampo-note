package com.example.encourage

/**
 * What the writer actually typed by hand.
 *
 * The editor hands every change over as the text before and the text after, and
 * the ledger answers two things: was this change typing, erasing or a paste, and
 * how do the counters move. A paste is never typed, and erasing never adds, so
 * deleting a sentence and typing it again cannot pay twice.
 *
 * No Android here on purpose: the rules are proved by plain Kotlin tests.
 */
object TypingLedger {

    data class Counters(
        val typed: Int = 0,
        val erased: Int = 0,
        val pasted: Int = 0,
        val pasteSeen: Boolean = false
    ) {
        /** Hand typed characters, net of what was erased. Never below zero. */
        val handTyped: Int get() = (typed - erased).coerceAtLeast(0)
    }

    enum class Kind { TYPED, PASTED, ERASED, NONE }

    data class Change(
        val kind: Kind,
        val inserted: Int,
        val removed: Int,
        val counters: Counters
    )

    /** The single span that differs between two texts, found from the shared edges. */
    data class Span(val inserted: String, val removed: Int) {
        val isEmpty: Boolean get() = inserted.isEmpty() && removed == 0
    }

    fun span(old: String, new: String): Span {
        if (old == new) return Span("", 0)
        var p = 0
        val maxP = minOf(old.length, new.length)
        while (p < maxP && old[p] == new[p]) p++
        var s = 0
        val maxS = minOf(old.length - p, new.length - p)
        while (s < maxS && old[old.length - 1 - s] == new[new.length - 1 - s]) s++
        return Span(new.substring(p, new.length - s), old.length - p - s)
    }

    /**
     * Read one change.
     *
     * [composing] is true while an input method is still building a word: that is
     * the writer typing, never a paste. [clipboard] is the current clipboard text
     * when the platform lets us read it, and [pasteAction] is set when the paste
     * command itself was seen, which covers the keyboard shortcut the clipboard
     * check would miss.
     */
    fun record(
        old: String,
        new: String,
        counters: Counters,
        composing: Boolean = false,
        clipboard: String? = null,
        pasteAction: Boolean = false
    ): Change {
        val sp = span(old, new)
        if (sp.isEmpty) return Change(Kind.NONE, 0, 0, counters)
        val erasedNow = counters.copy(erased = counters.erased + sp.removed)
        if (sp.inserted.isEmpty()) return Change(Kind.ERASED, 0, sp.removed, erasedNow)
        if (isPaste(sp.inserted, composing, clipboard, pasteAction)) {
            return Change(
                Kind.PASTED, sp.inserted.length, sp.removed,
                erasedNow.copy(pasted = erasedNow.pasted + sp.inserted.length, pasteSeen = true)
            )
        }
        return Change(
            Kind.TYPED, sp.inserted.length, sp.removed,
            erasedNow.copy(typed = erasedNow.typed + sp.inserted.length)
        )
    }

    fun isPaste(
        inserted: String,
        composing: Boolean,
        clipboard: String?,
        pasteAction: Boolean
    ): Boolean {
        if (pasteAction) return true
        // A word still being built by the keyboard is the writer's own typing.
        if (composing) return false
        // Nothing anyone types lands twenty characters in one change.
        if (inserted.length >= 20) return true
        if (clipboard.isNullOrEmpty()) return false
        // A paste often drags a space or a line break along with it.
        val run = inserted.trim()
        val clip = clipboard.trim()
        if (run.length < 4) return false
        // A short run only counts as a paste when it is the clipboard itself, so
        // typing a word that happens to sit in the clipboard is not punished.
        if (run.length < 8) return run == clip
        return clip.contains(run) || run.contains(clip)
    }
}
