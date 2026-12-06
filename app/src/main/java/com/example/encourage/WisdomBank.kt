package com.example.encourage

/** One word or short phrase in both languages the bank ships today. */
data class WisdomWord(val ar: String, val en: String)

/** A sentence frame: {0}, {1}, {2} are filled from [slots], in order. */
data class WisdomFrame(val ar: String, val en: String, val slots: List<List<WisdomWord>>)

/** A finished line, written and reviewed by hand. */
data class WisdomLine(val ar: String, val en: String)

/**
 * The wisdom bank: a hand-written core first, then generated lines.
 *
 * Capacity is a fact of the kit, not a promise: curated.size plus openers times
 * every frame's slot combinations. The permutation walks exactly that range, so
 * no line can repeat until the whole bank has been used. Growing the kit grows
 * the range; the test pins the current number so a change is always visible.
 *
 * Frames are written so the slots cannot break Arabic agreement: each slot list
 * belongs to one frame only, and the words in it agree with the fixed noun or
 * verb form the frame already has. A test enforces the first half of that rule.
 */
object WisdomBank {

    val curated: List<WisdomLine> = listOf(
        WisdomLine("الصفحة الفاضية مش حكم عليك، هي بس مستنية أول سطر.", "An empty page is not a verdict on you. It is just waiting for the first line."),
        WisdomLine("مش لازم تبدأ من الأول كل يوم. كمل من اللي وقفت عنده.", "You do not have to start over every day. Pick up where you stopped."),
        WisdomLine("اللي كتبته امبارح لسه موجود، حتى لو حسّيت إنه قليل.", "What you wrote yesterday is still here, even if it felt small."),
        WisdomLine("خمس دقايق كتابة أحسن من ساعة تفكير في الكتابة.", "Five minutes of writing beats an hour of thinking about writing."),
        WisdomLine("الكلام اللي في دماغك مش هيتنظم غير لما تكتبه.", "What is in your head will not settle until you put it down."),
        WisdomLine("لو مش لاقي الكلام، اكتب إنك مش لاقيه. ده بداية برضه.", "If you cannot find the words, write that you cannot. That is a start too."),
        WisdomLine("مفيش صفحة بتطلع صح من أول مرة. بتطلع، وبعدين تتظبط.", "No page comes out right the first time. It comes out, then it gets fixed."),
        WisdomLine("أصعب سطر هو الأول، والباقي بيمشي لوحده.", "The first line is the hard one. The rest finds its own way."),
        WisdomLine("مش كل يوم هتبقى في مزاج. اكتب برضه، المزاج بييجي وهو ماشي.", "Not every day will feel right. Write anyway; the mood catches up while you move."),
        WisdomLine("الدفتر ده مش امتحان، ومحدش هيديك درجة.", "This notebook is not an exam. Nobody is grading it."),
        WisdomLine("لو عايز تسيب يوم، سيبه من غير ذنب، وارجع لما تحب.", "If you want to skip a day, skip it without guilt. Come back when you want to."),
        WisdomLine("كل صفحة بتكتبها بتخلي الصفحة اللي بعدها أسهل.", "Every page you write makes the next one easier.")
    )

    /** Short lead-ins; each one reads as a sentence opener in front of any frame. */
    val openers: List<WisdomWord> = listOf(
        WisdomWord("تذكّر:", "Remember:"),
        WisdomWord("النهاردة:", "Today:"),
        WisdomWord("بهدوء:", "Gently:"),
        WisdomWord("سطر واحد:", "One line:"),
        WisdomWord("من غير ضغط:", "No pressure:"),
        WisdomWord("بينك وبين الدفتر:", "Just between you and the page:"),
        WisdomWord("وقت ما تكون جاهز:", "Whenever you are ready:"),
        WisdomWord("قبل ما تقفل الدفتر:", "Before you close the notebook:"),
        WisdomWord("حاجة صغيرة:", "Something small:"),
        WisdomWord("لو مش عارف تبدأ:", "If you cannot start:")
    )

    private fun w(ar: String, en: String) = WisdomWord(ar, en)

    val frames: List<WisdomFrame> = listOf(
        WisdomFrame(
            "سطر واحد {0} النهاردة أفضل من صفحة كاملة بكرة.",
            "One {0} line today beats a whole page tomorrow.",
            listOf(listOf(
                w("مكتوب", "written"), w("صادق", "honest"), w("واضح", "clear"),
                w("هادي", "calm"), w("بسيط", "simple"), w("حقيقي", "real"),
                w("مرتب", "tidy"), w("مختلف", "different"), w("صغير", "small")
            ))
        ),
        WisdomFrame(
            "مش محتاج {0}، محتاج {1} بس.",
            "You do not need {0}. You only need {1}.",
            listOf(
                listOf(
                    w("وقت طويل", "a long stretch of time"), w("مزاج مثالي", "the perfect mood"),
                    w("فكرة كاملة", "a complete idea"), w("مكتب مرتب", "a tidy desk"),
                    w("يوم فاضي", "an empty day"), w("إلهام", "inspiration"),
                    w("خطة كبيرة", "a big plan"), w("هدوء تام", "total quiet")
                ),
                listOf(
                    w("سطر واحد", "one line"), w("بداية صغيرة", "a small start"),
                    w("خمس دقايق", "five minutes"), w("صفحة واحدة", "one page"),
                    w("كلمة واحدة", "one word"), w("فكرة واحدة", "one idea")
                )
            )
        ),
        WisdomFrame(
            "كل حاجة كتبتها {0} لسه موجودة، وبتعدّ.",
            "Everything you wrote {0} is still here, and it counts.",
            listOf(listOf(
                w("النهاردة", "today"), w("امبارح", "yesterday"), w("الأسبوع ده", "this week"),
                w("الشهر ده", "this month"), w("السنة دي", "this year"), w("من أول ما بدأت", "since you began")
            ))
        ),
        WisdomFrame(
            "{0} مش عيب، العيب إن الدفتر يفضل مقفول.",
            "{0} is not a flaw. Leaving the notebook shut is.",
            listOf(listOf(
                w("التوقف", "Stopping"), w("البطء", "Going slowly"), w("التردد", "Hesitating"),
                w("النسيان", "Forgetting"), w("الإرهاق", "Being tired"), w("الانشغال", "Being busy")
            ))
        ),
        WisdomFrame(
            "اكتب {0} وسيبها شوية، وارجع {1}.",
            "Write {0} and leave it a while. Come back {1}.",
            listOf(
                listOf(
                    w("كلمة", "a word"), w("سطر", "a line"), w("جملة", "a sentence"),
                    w("فكرة", "an idea"), w("فقرة", "a paragraph")
                ),
                listOf(
                    w("بعد ساعة", "in an hour"), w("بعد يوم", "a day later"), w("بكرة", "tomorrow"),
                    w("بعد ما ترتاح", "after a rest"), w("وقت ما تحب", "whenever you like")
                )
            )
        ),
        WisdomFrame(
            "لو الدفتر ده بقى {0}، يبقى محتاج {1} مش أكتر.",
            "If this notebook feels {0}, it needs {1} and nothing more.",
            listOf(
                listOf(
                    w("تقيل", "heavy"), w("مزدحم", "crowded"), w("كبير", "too big"),
                    w("مخربط", "messy"), w("بعيد", "far away")
                ),
                listOf(
                    w("سطر واحد", "one line"), w("صفحة صغيرة", "a small page"),
                    w("دقيقتين", "two minutes"), w("بداية جديدة", "a fresh start"),
                    w("فكرة واحدة", "one idea")
                )
            )
        ),
        WisdomFrame(
            "أحسن وقت تكتب فيه هو {0}، مش {1}.",
            "The best time to write is {0}, not {1}.",
            listOf(
                listOf(
                    w("دلوقتي", "now"), w("بعد شوية صغيرة", "in a little while"),
                    w("أول ما تفتكر", "the moment you remember"), w("قبل ما تنام", "before you sleep"),
                    w("أول الصبح", "first thing in the morning")
                ),
                listOf(
                    w("لما تبقى جاهز تماماً", "when you are completely ready"),
                    w("لما يبقى عندك وقت فاضي", "when you have free time"),
                    w("لما تخلص كل حاجة", "when everything else is done"),
                    w("بكرة", "tomorrow"), w("الشهر الجاي", "next month")
                )
            )
        ),
        WisdomFrame(
            "مش المهم {0}، المهم {1}.",
            "What matters is not {0}. What matters is {1}.",
            listOf(
                listOf(
                    w("السرعة", "speed"), w("الطول", "length"), w("الشكل", "how it looks"),
                    w("عدد الصفحات", "the page count"), w("الترتيب", "the order")
                ),
                listOf(
                    w("إنك كتبت", "that you wrote"), w("إنك رجعت", "that you came back"),
                    w("إنك كملت", "that you kept going"), w("إنك حاولت", "that you tried"),
                    w("إنك سبت حاجة على الورق", "that you left something on the page")
                )
            )
        )
    )

    private fun combos(frame: WisdomFrame): Long =
        frame.slots.fold(1L) { acc, list -> acc * list.size }

    /** Combinations inside the frames, before the openers multiply them. */
    val frameTotal: Long = frames.sumOf { combos(it) }

    /** Every distinct line the bank can produce right now. */
    val capacity: Long = curated.size + openers.size * frameTotal

    fun line(id: Long, arabic: Boolean = true): String {
        val index = id.mod(capacity)
        if (index < curated.size) {
            val fixed = curated[index.toInt()]
            return if (arabic) fixed.ar else fixed.en
        }
        var rest = index - curated.size
        val opener = openers[(rest / frameTotal).toInt()]
        rest %= frameTotal
        var seen = 0L
        for (frame in frames) {
            val size = combos(frame)
            if (rest < seen + size) {
                return compose(frame, opener, rest - seen, arabic)
            }
            seen += size
        }
        return if (arabic) curated.first().ar else curated.first().en
    }

    private fun compose(frame: WisdomFrame, opener: WisdomWord, local: Long, arabic: Boolean): String {
        var rest = local
        val picks = ArrayList<WisdomWord>(frame.slots.size)
        for (i in frame.slots.indices) picks.add(frame.slots[i].first())
        for (i in frame.slots.indices.reversed()) {
            val list = frame.slots[i]
            picks[i] = list[(rest % list.size).toInt()]
            rest /= list.size
        }
        var text = if (arabic) frame.ar else frame.en
        picks.forEachIndexed { i, word ->
            text = text.replace("{" + i + "}", if (arabic) word.ar else word.en)
        }
        val lead = if (arabic) opener.ar else opener.en
        return "$lead $text"
    }
}
