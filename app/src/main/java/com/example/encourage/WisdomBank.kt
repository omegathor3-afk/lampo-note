package com.example.encourage

/** One word or short phrase in both languages the bank ships today. */
data class WisdomWord(val ar: String, val en: String)

/** A sentence frame: {0}, {1}, {2} are filled from [slots], in order. */
data class WisdomFrame(val ar: String, val en: String, val slots: List<List<WisdomWord>>)

/** A finished line, written and reviewed by hand. */
data class WisdomLine(val ar: String, val en: String)

/**
 * One released version of the bank.
 *
 * Once a version ships, its material is frozen: its capacity and the line behind
 * every id are facts of that version, so a later version can never change what
 * an id already meant. New material ships as a new version with its own seed,
 * and the store's issued set is what keeps the boundary from repeating a line.
 */
class WisdomKit(
    val version: Int,
    val curated: List<WisdomLine>,
    val openers: List<WisdomWord>,
    val frames: List<WisdomFrame>
) {
    private val combos: LongArray = LongArray(frames.size) { index ->
        frames[index].slots.fold(1L) { acc, list -> acc * list.size }
    }

    /** Combinations inside the frames, before the openers multiply them. */
    val frameTotal: Long = combos.sum()

    /** Every distinct line this version can produce. */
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
        for (i in frames.indices) {
            val size = combos[i]
            if (rest < seen + size) return compose(frames[i], opener, rest - seen, arabic)
            seen += size
        }
        return if (arabic) curated.first().ar else curated.first().en
    }

    /**
     * A version-independent identity for the line at [id].
     *
     * The curated core is append-only and the openers and frames are shared by
     * every version, so one line keeps one key in every later kit. That is what
     * lets the store's issued set survive a content update: keyed by version:id,
     * a line that came up under version 2 and again under version 3 looked new
     * and was shown twice, which is exactly what the growth test caught.
     */
    fun contentKey(id: Long): String {
        val index = id.mod(capacity)
        if (index < curated.size) return "c$index"
        var rest = index - curated.size
        val openerIndex = rest / frameTotal
        rest %= frameTotal
        var seen = 0L
        for (i in frames.indices) {
            val size = combos[i]
            if (rest < seen + size) return "g$openerIndex.$i.${rest - seen}"
            seen += size
        }
        return "c0"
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

/**
 * The wisdom bank: a hand-written core first, then generated lines.
 *
 * Capacity is a fact of the kit, not a promise: curated lines plus openers times
 * every frame's slot combinations. The permutation walks exactly that range, so
 * within a version no line can repeat. Growing the kit ships a new version; the
 * store moves to it immediately and skips anything it has already shown, so a
 * content update can never repeat a line either.
 *
 * Frames are written so the slots cannot break Arabic agreement: each slot list
 * belongs to one frame only, and the words in it agree with the fixed noun or
 * verb form the frame already has. A test enforces the first half of that rule.
 */
object WisdomBank {

    private fun w(ar: String, en: String) = WisdomWord(ar, en)

    private val curatedV0: List<WisdomLine> = listOf(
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
        WisdomLine("كل صفحة بتكتبها بتخلي الصفحة اللي بعدها أسهل.", "Every page you write makes the next one easier."),
        WisdomLine("اكتب الحاجة الوحشة بدري، عشان تعدل فيها وانت لسه فاكر.", "Write the bad version early, while you still remember what you meant."),
        WisdomLine("مش محتاج تخلص الفكرة النهاردة، محتاج تبدأها بس.", "You do not have to finish the idea today. You only have to start it."),
        WisdomLine("اللي بتكتبه لنفسك مش أقل من اللي بتكتبه للناس.", "What you write for yourself is not worth less than what you write for others."),
        WisdomLine("لو قعدت تفكر في العنوان ساعة، اكتب سطر وخلاص، والعنوان هييجي.", "If the title takes an hour, write the line instead. The title will follow."),
        WisdomLine("الملاحظة اللي بتخاف ترجع لها هي اللي محتاجة ترجع لها.", "The note you are afraid to reopen is the one that needs reopening."),
        WisdomLine("مش كل فكرة محتاجة تكمل. بعضها محتاج يتكتب وخلاص.", "Not every idea needs to grow up. Some just need to be written down."),
        WisdomLine("سيب اللي بتكتبه شوية وارجع له، هتشوفه أحسن مما كنت فاكر.", "Leave it a while and come back. You will see it is better than you thought."),
        WisdomLine("الكتابة مش موهبة بتتولد، هي عادة بتتكرر.", "Writing is not a talent you are born with. It is a habit you repeat."),
        WisdomLine("اكتب وانت تعبان، أحسن من إنك تستنى يوم تكون فاضي.", "Write while tired. It beats waiting for a day that never empties."),
        WisdomLine("مش مهم تفتكر كل حاجة، المهم تكتب اللي فاكره دلوقتي.", "You do not need to remember everything. Write what you remember now."),
        WisdomLine("اللي بتحاول تنظمه في دماغك بيتنظم أول لما يتكتب.", "What you keep sorting in your head settles the moment it is on paper."),
        WisdomLine("خلي أول سطر بسيط، عشان تقدر تكمل.", "Keep the first line simple, so you can keep going."),
        WisdomLine("مفيش حد هيقرأ ده غيرك، فاكتب الحقيقة.", "Nobody reads this but you. Write the true version."),
        WisdomLine("لو حسّيت إنك بتكرر نفسك، يمكن ده اللي محتاج تسمعه.", "If it feels repetitive, maybe it is what you need to hear again."),
        WisdomLine("الجملة اللي بتتكسف منها غالباً هي الجملة الصح.", "The sentence you are embarrassed by is usually the honest one."),
        WisdomLine("الورق مش بيتعب من شكوتك.", "Paper does not get tired of your complaining."),
        WisdomLine("كل مرة ترجع للدفتر بعد غياب، ده رجوع، مش بداية من الصفر.", "Every return to the notebook after a gap is a return, not a start from zero."),
        WisdomLine("اكتب قبل ما تفكر لو ممكن تكتب.", "Write before you decide whether you can."),
        WisdomLine("مش لازم تفهم اللي بتكتبه وانت بتكتبه.", "You do not have to understand it while you write it."),
        WisdomLine("الصفحة اللي مش عاجباك لسه بتعدّ، متشيلهاش.", "A page you do not like still counts. Do not delete it."),
        WisdomLine("لو خلصت سطر واحد، يبقى النهاردة مش يوم ضايع.", "One line is enough to keep the day from being lost."),
        WisdomLine("مش محتاج تكون في مكان هادي، محتاج تقرر إنك بتكتب دلوقتي.", "You do not need a quiet place. You need to decide you are writing now."),
        WisdomLine("الفكرة اللي بتلف في دماغك مش هتسيبك غير لما تكتبها.", "The idea circling in your head will not leave until you write it."),
        WisdomLine("اكتب زي ما بتتكلم، وبعدين شوف محتاج تغير إيه.", "Write the way you talk, then see what needs changing."),
        WisdomLine("المراجعة أسهل من الكتابة، فاكتب الأول ومتراجعش دلوقتي.", "Editing is easier than writing. Write first, edit later."),
        WisdomLine("مش كل صفحة محتاجة تبقى حلوة، بعضها محتاج تبقى موجودة.", "Not every page has to be good. Some just have to exist."),
        WisdomLine("لو الكلام كتير في دماغك، اكتب نقطة واحدة بس.", "If there is too much in your head, write one point."),
        WisdomLine("خد نفس، واكتب الجملة اللي بعدها.", "Take a breath, then write the next sentence."),
        WisdomLine("المسافة بينك وبين اللي عايز تكتبه هي سطر واحد.", "The distance between you and what you want to write is one line."),
        WisdomLine("الدفتر ده مش للنتايج، هو للطريق.", "This notebook is not for results. It is for the road."),
        WisdomLine("اللي كتبته وانتَ زعلان لسه بيفيدك وانت مبسوط.", "What you wrote while upset still helps you when you are fine."),
        WisdomLine("متستناش الفكرة تبقى كاملة عشان تبدأ تكتبها.", "Do not wait for the idea to be complete before you start."),
        WisdomLine("اكتب كل يوم سطر، والسطور بتجمع لوحدها.", "Write a line a day. The lines add up on their own."),
        WisdomLine("لو نسيت الفكرة، اكتب إنك نسيتها، يمكن ترجع.", "If you forgot the idea, write that you forgot it. It may come back."),
        WisdomLine("مش عيب تقرأ اللي كتبته وتغيره. ده شغل، مش ضعف.", "Rereading and changing your work is the job, not a weakness."),
        WisdomLine("الصفحة اللي فيها شخبطة لسه صفحة اتكتبت.", "A page with scribbles on it is still a page you wrote."),
        WisdomLine("ابدأ من النص، مش لازم من الأول.", "Start in the middle. You do not have to begin at the beginning."),
        WisdomLine("مفيش حد بيتابعك، فخد راحتك في أول نسخة.", "Nobody is watching. Take your time on the first version."),
        WisdomLine("اكتب الحاجة اللي مش عايز تقولها لحد، ده اللي بيتقال في الدفتر.", "Write the thing you would not say out loud. That is what the notebook is for."),
        WisdomLine("كل فكرة بتحاول تمسكها بتفلت، إلا اللي بتكتبها.", "Every idea you try to hold slips, except the one you write."),
        WisdomLine("النهاردة سطر، بكرة سطرين، والشغل بيمشي.", "One line today, two tomorrow. That is how it moves."),
        WisdomLine("لو مش عارف تبدأ، اكتب عن إنك مش عارف تبدأ.", "If you cannot start, write about not being able to start."),
        WisdomLine("متقارنش صفحتك بصفحة حد تاني، انت مش شايف وراه.", "Do not compare your page to someone else's. You cannot see behind theirs."),
        WisdomLine("اللي بيوقفك غالباً مش الكتابة، ده اللي بتقوله لنفسك قبلها.", "What stops you is rarely the writing. It is what you tell yourself first."),
        WisdomLine("اكتب الأول، وقرر بعدين لو ده يستاهل حد يقراه.", "Write first. Decide later whether anyone should read it."),
        WisdomLine("لو حسّيت إنك مش بتتقدم، بص على اللي كتبته الشهر اللي فات.", "If you feel stuck, read what you wrote last month."),
        WisdomLine("الكتابة بتوضح الحاجة وانت بتكتبها، مش قبلها.", "Writing clarifies the thing while you do it, not before."),
        WisdomLine("مش محتاج تلاقي الكلمة الصح، محتاج تكتب أي كلمة وتكمل.", "You do not need the right word. You need any word, and to keep going."),
        WisdomLine("الملاحظة اللي كتبتها في دقيقة ممكن تفتح لك شغل يوم كامل.", "A note written in a minute can open a full day of work."),
        WisdomLine("الصفحة الفاضية مش عدوك، هي المكان اللي هتحط فيه شغلك.", "The empty page is not your enemy. It is where the work goes."),
        WisdomLine("متستناش الإلهام، هو بييجي وانت شغال.", "Do not wait for inspiration. It shows up while you work."),
        WisdomLine("كل حاجة كتبتها بتبني على اللي قبلها، حتى لو مش شايف ده دلوقتي.", "Everything you wrote builds on what came before, even if you cannot see it yet."),
        WisdomLine("اكتب الجملة اللي بتخاف منها، وبعدين كمل عادي.", "Write the sentence you are scared of, then carry on as normal."),
        WisdomLine("الترتيب بييجي بعد الكتابة، مش قبلها.", "Order comes after writing, not before it."),
        WisdomLine("لو مش عارف تحكي الحكاية، احكيها لنفسك الأول.", "If you cannot tell the story, tell it to yourself first."),
        WisdomLine("السطر اللي بتشيله من غير سبب هو غالباً اللي محتاج تسيبه.", "The line you cut for no reason is often the one to keep."),
        WisdomLine("مش كل يوم لازم تكتب حاجة مهمة، بس لازم تكتب.", "Not every day needs something important. Every day needs something."),
        WisdomLine("الوقت اللي بتقضيه في التفكير في الكتابة مش وقت كتابة، بس هو بداية.", "Time spent thinking about writing is not writing, but it is a start."),
        WisdomLine("لو حسّيت إنك بتخبط، ده معناه إنك بتحاول.", "If it feels like you are flailing, that means you are trying."),
        WisdomLine("خلي الدفتر مكان آمن، مش مكان للحكم.", "Keep the notebook a safe place, not a courtroom."),
        WisdomLine("اكتب الحاجة قبل ما تنساها، مش قبل ما تفهمها.", "Write it down before you forget it, not before you understand it."),
        WisdomLine("أي حاجة بتفكر فيها كتير بتحتاج تتكتب عشان ترتاح.", "Anything you think about too much needs to be written down so you can rest."),
        WisdomLine("اللي بتحاول تنساه هو اللي بيرجع في أول سطر.", "What you try to forget is what comes back in the first line."),
        WisdomLine("اكتب وانت مش متأكد، ده أنضف من إنك متكتبش خالص.", "Write while unsure. That is cleaner than not writing at all."),
        WisdomLine("لو خلصت الصفحة ومش عاجباك، يبقى عملت حاجة النهاردة.", "If the page is done and you do not like it, you still did something today."),
        WisdomLine("كل مرة تكتب فيها بتعرف نفسك أحسن.", "Every time you write, you know yourself a little better."),
        WisdomLine("مش لازم تشرح، سيب الحاجة زي ما هي وامشي.", "You do not have to explain. Leave it as it is and move on."),
        WisdomLine("الصبر على صفحة وحشة هو اللي بيجيب صفحة حلوة.", "Putting up with a bad page is what brings a good one."),
        WisdomLine("اكتب على مزاجك، بس اكتب.", "Write however you feel like writing, but write."),
        WisdomLine("اللي بتحبه في الكتابة بيبان لما تكتب حاجة مش مهمة.", "What you love about writing shows up when you write something that does not matter."),
        WisdomLine("متستناش حد يقولك اكتب، الدفتر مش محتاج إذن.", "Do not wait for permission to write. The notebook does not need any."),
        WisdomLine("لو الحكاية طويلة، اكتب الجزء اللي فاكره منها.", "If the story is long, write the part you remember."),
        WisdomLine("سيب مسافة بين السطور، عشان تقدر ترجع تعدل.", "Leave space between the lines so you can come back and change them."),
        WisdomLine("مش لازم كل ملاحظة تبقى كاملة، بعضها يبقى بداية.", "Not every note has to be complete. Some are just beginnings."),
        WisdomLine("اكتب باللي عندك، مش باللي نفسك فيه.", "Write with what you have, not with what you wish you had."),
        WisdomLine("لو حسّيت إنك بتكتب كتير ومفيش نتيجة، بص على أول صفحة.", "If it feels like a lot of writing with no result, look at the first page."),
        WisdomLine("كل مرة تقرا فيها شغلك القديم، هتلاقي حاجة جديدة.", "Every time you read old work, you find something new."),
        WisdomLine("اكتب عشان تفتكر، مش عشان حد يفتكرك.", "Write so you remember, not so someone remembers you."),
        WisdomLine("الدفتر بيشيل اللي مش عارف تشيله.", "The notebook carries what you cannot."),
        WisdomLine("لو مش عارف تختار بين فكرتين، اكتب الاتنين وامشي.", "If you cannot choose between two ideas, write both and move on."),
        WisdomLine("الجملة القصيرة بتوصل أسرع من الطويلة.", "A short sentence lands faster than a long one."),
        WisdomLine("متحاولش تكتب زي حد تاني، انت مش هتعرف.", "Do not try to write like someone else. You will not manage it, and it is not the job."),
        WisdomLine("اكتب الحاجة اللي بتعملها كل يوم، هتلاقي فيها حكاية.", "Write the thing you do every day. There is a story in it."),
        WisdomLine("سيب الفكرة تبرد شوية قبل ما تحكم عليها.", "Let the idea cool before you judge it."),
        WisdomLine("لو نسيت تكتب يوم، النهاردة يوم جديد.", "If you missed a day, today is a new day."),
        WisdomLine("الحاجة الصغيرة هي اللي فيها التفاصيل، وهي اللي بتفضل.", "The small thing is the one with details in it, and the one that stays."),
        WisdomLine("مش محتاج تبقى في حالة مزاجية معينة، محتاج تبدأ.", "You do not need a particular mood. You need to begin."),
        WisdomLine("اللي بتكتبه في الدفتر بيبقى أصدق من اللي بتقوله.", "What goes in the notebook is more honest than what you say out loud."),
        WisdomLine("خلي الكتابة عادة قبل ما تخليها مشروع.", "Make writing a habit before you make it a project."),
        WisdomLine("الصفحة اللي بتخاف تبدأها هي اللي فيها الشغل.", "The page you are afraid to start is the one with the work in it."),
        WisdomLine("اكتب وانت ماشي، وانت في المواصلات، وانت مستني.", "Write while walking, on the bus, while you wait."),
        WisdomLine("لو مش لاقي وقت، خد دقيقتين من وقت حاجة تانية.", "If there is no time, take two minutes from something else."),
        WisdomLine("مفيش حاجة بتضيع منك لما تكتبها.", "Nothing gets lost once you write it down."),
        WisdomLine("اكتب السؤال بدل ما تدور على الجواب.", "Write the question instead of hunting for the answer."),
        WisdomLine("الملاحظة اللي مش مفهومة النهاردة هتوضح بعد شهر.", "A note that makes no sense today will make sense in a month."),
        WisdomLine("لو حسّيت إنك بتلف في نفس المكان، اكتب اللي بتلف حواليه.", "If you feel like you are going in circles, write what you are circling."),
        WisdomLine("اكتب الأول لنفسك، وبعدين فكر لو حد تاني محتاج يقراه.", "Write for yourself first. Then think about whether anyone else needs it."),
        WisdomLine("الكتابة بتوريك اللي انت مش عايز تشوفه، وده اللي بيخليها مفيدة.", "Writing shows you what you do not want to see, which is what makes it useful."),
        WisdomLine("مش كل يوم هتحس إنك بتتقدم، بس كل يوم بتكتب فيه بيفرق.", "Not every day will feel like progress, but every day you write counts."),
        WisdomLine("لو حسّيت إن الكلام مش طالع، اكتب حاجة عادية جداً وكمّل.", "If the words will not come, write something ordinary and keep going."),
        WisdomLine("خلي الدفتر معاك دايماً، الفكرة مش بتستنى.", "Keep the notebook with you. Ideas do not wait."),
        WisdomLine("اكتب الجملة زي ما جت في دماغك، متصلحهاش وانت بتكتب.", "Write the sentence as it came. Do not fix it while you write."),
        WisdomLine("اللي بتعمله كل يوم أهم من اللي بتعمله مرة.", "What you do daily matters more than what you do once."),
        WisdomLine("لو خدت وقت طويل في حاجة صغيرة، يمكن الحاجة مش صغيرة.", "If something small is taking a long time, maybe it is not small."),
        WisdomLine("اكتب كأنك بتشرح لحد بتحبه.", "Write as if you are explaining it to someone you like."),
        WisdomLine("كل صفحة بتعلمك حاجة عن طريقة تفكيرك.", "Every page teaches you something about how you think."),
        WisdomLine("مش لازم تبدأ من الحكاية، ابدأ من الحاجة اللي مش قادر تنساها.", "You do not have to start with the story. Start with the thing you cannot forget."),
        WisdomLine("اكتب اللي حصل بالظبط، التفاصيل هتحمي الذكرى.", "Write exactly what happened. The details protect the memory."),
        WisdomLine("لو عايز تكتب حاجة جديدة، اقرا آخر حاجة كتبتها.", "If you want to write something new, read the last thing you wrote."),
        WisdomLine("الدفتر مش محتاج يبقى مرتب عشان يبقى مفيد.", "The notebook does not have to be tidy to be useful."),
        WisdomLine("اكتب اللي بتحس بيه قبل ما تحاول تفهمه.", "Write what you feel before you try to understand it."),
        WisdomLine("لو الكلمة مش موجودة، سيب مكانها وكمّل.", "If the word is not there, leave a gap and keep going."),
        WisdomLine("الفكرة اللي بتستناك وانت بتنام، هي اللي محتاجة سطر.", "The thought that waits for you at bedtime is the one that needs a line."),
        WisdomLine("مش مهم تكتب حلو، مهم تكتب صح.", "It does not matter if it is beautiful. It matters if it is true."),
        WisdomLine("كل مرة تحاول فيها، حتى لو مش كملت، بتتعلم حاجة.", "Every attempt teaches you something, even the ones you did not finish."),
        WisdomLine("اكتب لنفسك اللي نفسك تسمعه من حد تاني.", "Write yourself what you wish someone else would say."),
        WisdomLine("الصفحة اللي كتبتها في يوم صعب بتفضل أهم صفحة.", "The page you wrote on a hard day stays the most important one."),
        WisdomLine("لو مش عارف تبدأ منين، ابدأ من آخر حاجة حصلت.", "If you do not know where to start, start from the last thing that happened."),
        WisdomLine("اكتب الحاجة اللي بتخليك توقف، يمكن تلاقي حل وسطها.", "Write the thing that stops you. The way through is often inside it."),
        WisdomLine("مفيش حد بيتابع عدد الصفحات، بس انت بتتابع الإحساس.", "Nobody counts your pages, but you notice how it feels."),
        WisdomLine("اكتب وانت مبسوط، عشان تفتكر إنك كنت مبسوط.", "Write when you are happy, so you remember you were."),
        WisdomLine("كل فكرة ليها وقت، والوقت بيبان لما تكتبها.", "Every idea has its time, and the time shows when you write it."),
        WisdomLine("خلي الكتابة حاجة بتعملها لما تحتاجها، مش حاجة بتستنّاها.", "Make writing something you reach for when you need it, not something you wait for."),
        WisdomLine("اكتب الجملة اللي بتقولها لنفسك في السر.", "Write the sentence you only say to yourself."),
        WisdomLine("لو حسّيت إن شغلك مش كفاية، اكتب ليه.", "If your work feels like not enough, write about why."),
        WisdomLine("الدفتر ده مساحة ليك، مش تقرير لحد.", "This notebook is space for you, not a report to anyone."),
        WisdomLine("اكتب تفصيلة واحدة بتفتكرها من النهاردة.", "Write one detail from today that you will remember."),
        WisdomLine("اكتب آخر حاجة ضحكت عليها، هتحتاجها في يوم تقيل.", "Write down the last thing that made you laugh. You will need it on a heavy day."),
        WisdomLine("لو حسّيت إنك مش عارف تختار كلمة، الكلمة البسيطة أحسن.", "If you cannot pick a word, the plain one wins."),
        WisdomLine("اكتب اللي نفسك تقوله من غير ما تخاف من رد الفعل.", "Write what you want to say without bracing for a reaction."),
        WisdomLine("الصفحة اللي فيها غلطات لسه أحسن من الصفحة الفاضية.", "A page with mistakes beats an empty page."),
        WisdomLine("حاجة بتحبها ومش عارف ليه، سيبها مكتوبة من غير سبب.", "Something you love for no reason. Leave it written with no reason."),
        WisdomLine("لو خلصت النهاردة بسطر، يبقى خلصت.", "If today ends with one line, today is done."),
        WisdomLine("مفيش فكرة غبية، فيه فكرة مش مكتوبة.", "There are no stupid ideas, only unwritten ones."),
        WisdomLine("اكتب كأنك بتحكي لحبيب، مش كأنك بتقدم عرض.", "Write as if telling a friend, not pitching a room."),
        WisdomLine("لو محتاج تفتكر حاجة، اكتبها بخطك.", "If you need to remember something, write it in your own hand."),
        WisdomLine("المكان اللي انت فيه دلوقتي، فيه تفصيلة واحدة تستاهل.", "The place you are in right now has one detail worth keeping."),
        WisdomLine("الوقت اللي بتقضيه في التخطيط للكتابة بيقل لما تبدأ.", "The time you spend planning to write shrinks once you start."),
        WisdomLine("اكتب الحاجة اللي بتحس إنها واضحة جداً، هي أول حاجة بتتنسي.", "Write the thing that feels obvious. It is the first thing to be forgotten."),
        WisdomLine("خلي الدفتر يجمع الحاجات الصغيرة، هي اللي بتعمل الحكاية.", "Let the notebook collect small things. They make the story."),
        WisdomLine("اكتب وانت زهقان، الزهق بيطلع كلام مش متوقع.", "Write while bored. Boredom produces unexpected words."),
        WisdomLine("لو حد قالك حاجة وحشة، اكتبها واكتب ردك، وبعدين سيبها.", "If someone said something harsh, write it and your answer, then leave it."),
        WisdomLine("الملاحظة الصغيرة النهاردة بتبقى ذكرى بعد سنين.", "A small note today becomes a memory in years."),
        WisdomLine("اكتب كل حاجة، وبعدين اختار.", "Write everything, then choose."),
        WisdomLine("لو مش عارف توقف، اكتب لحد ما تلاقي وقفة.", "If you cannot stop, write until you find a stopping point."),
        WisdomLine("اكتب الجملة اللي بتحاول تقولها من ساعة.", "Write the sentence you have been trying to say for an hour."),
        WisdomLine("الدفتر مش لازم يكون جميل، لازم يكون صادق.", "The notebook does not need to be pretty. It needs to be honest."),
        WisdomLine("كل يوم بيحصل حاجة ومحدش بيلاحظها، غير اللي بيكتب.", "Something happens every day and nobody notices, except whoever writes."),
        WisdomLine("لو حسّيت إنك بتكتب لنفسك، يبقى انت صح.", "If it feels like you are writing for yourself, you are doing it right."),
        WisdomLine("اكتب الحاجة اللي بتخاف تنساها.", "Write the thing you are afraid to forget."),
        WisdomLine("خلي كل ملاحظة ليها عنوان صغير، هيساعدك ترجع لها.", "Give each note a small title. It helps you find it again."),
        WisdomLine("يوم عادي جداً، فيه حاجة مش عادية مستخبية.", "A completely ordinary day has something unordinary hiding in it."),
        WisdomLine("مش محتاج تشرح كل حاجة، سيب بعض الحاجات زي ما هي.", "You do not have to explain everything. Leave some of it alone."),
        WisdomLine("اكتب وانت في الطريق، الأفكار بتيجي وانت بتتحرك.", "Write on the way. Ideas arrive when you are moving."),
        WisdomLine("لو كتبت حاجة وحسّيت إنها غلط، سيبها واكتب غيرها.", "If you wrote something wrong, leave it and write the other thing."),
        WisdomLine("تفصيلة واحدة عن حد بتحبه، مش أكتر.", "One detail about someone you love. No more than one."),
        WisdomLine("الصفحة اللي بتحاول تنساها هي اللي هتفيدك.", "The page you try to forget is the one that will help you."),
        WisdomLine("اكتب عشان تفهم، مش عشان تفهمك الناس.", "Write to understand, not to be understood."),
        WisdomLine("لو مش عارف تكمل، ارجع لآخر جملة عجبتك.", "If you cannot continue, go back to the last sentence you liked."),
        WisdomLine("الحاجة اللي كنت خايف منها حصلت، وانت لسه هنا.", "The thing you feared happened, and you are still here."),
        WisdomLine("كل مرة تكتب فيها بتدرب دماغك على الترتيب.", "Every time you write, you train your mind to make order."),
        WisdomLine("اكتب الحاجة اللي بتعملها وانت مش واخد بالك.", "Write about what you do without noticing."),
        WisdomLine("لو خلصت صفحة ومش عارف هي حلوة ولا لأ، سيبها لبكرة.", "If you cannot tell whether the page is good, leave it for tomorrow."),
        WisdomLine("الكتابة بتخلي الوقت يبان كأنه أطول.", "Writing makes the time feel longer."),
        WisdomLine("حد مش هتشوفه تاني، لسه شايله في دماغك.", "Someone you will not see again is still carried in your head."),
        WisdomLine("اكتب كل حاجة بتحس بيها، وبعدين اختار أحسن جملة.", "Write everything you feel, then keep the best sentence."),
        WisdomLine("الصفحة اللي كتبتها بسرعة بتبان أصدق.", "The page you wrote fast often reads truest."),
        WisdomLine("لو حسّيت إنك تايه، اكتب اللي انت متأكد منه.", "If you feel lost, write what you are sure of."),
        WisdomLine("اكتب الحاجة اللي عايز تعملها الشهر الجاي.", "Write the thing you want to do next month."),
        WisdomLine("مش لازم تكون في مزاج الكتابة عشان تكتب، الكتابة بتيجي بالمزاج.", "You do not need the mood to write. The writing brings the mood."),
        WisdomLine("صوت بتحبه، من غير ما تقول اسمه لحد.", "A sound you love, without telling anyone its name."),
        WisdomLine("لو عندك فكرة وعايز تنساها، اكتبها في الدفتر وارتاح.", "If an idea keeps you up, put it in the notebook and rest."),
        WisdomLine("الحاجة اللي خايف تقولها، الدفتر بيسمعها من غير حكم.", "The thing you are afraid to say. The notebook hears it without judging."),
        WisdomLine("الكتابة بتخلي الحاجة اللي مكسورة قابلة للإصلاح.", "Writing makes a broken thing something you can repair."),
        WisdomLine("اكتب آخر مرة حسّيت فيها بالفخر.", "Write about the last time you felt proud."),
        WisdomLine("لو الدفتر بقى تقيل، خد صفحة واحدة بس.", "If the notebook feels heavy, take one page only."),
        WisdomLine("المكان اللي بتحس فيه بالأمان، ارسمه بكلامك.", "The place where you feel safe. Draw it in words."),
        WisdomLine("اكتب الجملة اللي نفسك تسمعها من نفسك.", "Write the sentence you want to hear from yourself."),
        WisdomLine("كل صفحة بتكتبها بتفتح صفحة تانية.", "Every page you write opens another."),
        WisdomLine("حاجة كنت فاكرها مستحيلة، بقت عادية جداً.", "Something you thought was impossible is now very ordinary."),
        WisdomLine("لو مش عارف تفتكر التفاصيل، اكتب اللي فاكره وكمّل.", "If the details will not come, write what you have and keep going."),
        WisdomLine("اليوم التعبان فيه حاجة حلوة، لو دوّرت عليها.", "A hard day has something good in it, if you look."),
        WisdomLine("اكتب الحاجة اللي بتفكر فيها وانت شايف الشارع.", "Write the thing you think about while watching the street."),
        WisdomLine("من حقك تكتب غلط، المكان ده للتجربة.", "You have the right to get it wrong. This place is for trying."),
        WisdomLine("الحاجة اللي وجعاك وانت عايز تنساها، سيبهالك هنا.", "The thing that hurts and you want to forget. Leave it here."),
        WisdomLine("اكتب ببطء، الحاجة اللي بتتكتب ببطء بتفضل.", "Write slowly. What gets written slowly stays."),
        WisdomLine("الحاجة اللي بتعملك أمل، صغيرة أكتر مما تتخيل.", "The thing that gives you hope is smaller than you think."),
        WisdomLine("لو حسّيت إنك مش عارف تكتب، اكتب سطر عن ده.", "If you feel unable to write, write a line about that."),
        WisdomLine("حاجة واحدة صغيرة في اليوم كفاية، والباقي بييجي لوحده.", "One small thing a day is enough, the rest comes on its own."),
        WisdomLine("النهاردة شفت حاجة محدش شافها، اكتبها قبل ما تنسى.", "Today you saw something nobody else did. Write it before you forget."),
        WisdomLine("لو خدت قرار صعب، اكتب ليه.", "If you made a hard decision, write down why."),
        WisdomLine("الشخص اللي نفسك تبقى زيه، فيه حاجة واحدة انت بتقدر عليها.", "The person you want to be like has one thing you already can do."),
        WisdomLine("الكتابة بتخلي الحاجة اللي بتخاف منها أصغر.", "Writing makes the thing you fear smaller."),
        WisdomLine("لو حسّيت إنك بتكتب حاجة مش مهمة، كمّلها.", "If it feels unimportant, finish it anyway."),
        WisdomLine("الحاجة اللي بترجعك للدفتر، هي نفسها اللي بتكتبها.", "The thing that brings you back to the notebook is the thing you write."),
        WisdomLine("كل مرة تقرا فيها لنفسك بتبان زي حد تاني.", "Every time you read yourself back, you sound like someone else."),
        WisdomLine("الصبح بيبدأ بنفس الحاجة كل يوم، وانت بتبدأ معاها.", "Morning starts the same way every day, and you start with it."),
        WisdomLine("مش محتاج تبقى مبدع كل يوم، محتاج تبقى موجود.", "You do not have to be brilliant daily. You have to be present."),
        WisdomLine("حاجة صغيرة بتخليك مبسوط، سيبها مكتوبة عشان ترجعلها.", "A small thing makes you happy. Leave it written so you can return to it."),
        WisdomLine("لو مش عارف تبدأ الصفحة، اكتب التاريخ وخلاص.", "If you cannot start the page, write the date and nothing else."),
        WisdomLine("الحاجة اللي بتخاف منها في نفسك، اكتبها بخط صغير.", "The thing you fear in yourself. Write it in small letters."),
        WisdomLine("يوم واحد من السنة اللي فاتت، استنى لحد ما تفاصيله ترجع.", "One day from last year. Wait until its details come back."),
        WisdomLine("لو حسّيت إنك لوحدك، اكتب لحد.", "If you feel alone, write to someone."),
        WisdomLine("الحاجة اللي بتخليك تكمل، يمكن تكون بسيطة لدرجة إنك مش شايفها.", "What keeps you going may be so plain you do not see it."),
        WisdomLine("اكتب كل حاجة في صفحة واحدة، وبعدين رتّبها.", "Put everything on one page, then sort it."),
        WisdomLine("الكلمة اللي مسكت نفسك عنها، لسه في زورك.", "The word you held back is still in your throat."),
        WisdomLine("الكتابة مساحة بتتكلم فيها من غير ما حد يقاطعك.", "Writing is a space where nobody interrupts you."),
        WisdomLine("آخر حاجة عملتها بإيدك، مش هتطلع في أي مكان تاني.", "The last thing you made with your hands will not show up anywhere else."),
        WisdomLine("لو حسّيت إنك مش ملاحق، اكتب اللي قدامك بس.", "If it feels like too much, write only what is in front of you."),
        WisdomLine("خوف صغير ومفيش له سبب، وموجود برضه.", "A small fear with no reason, and it is there anyway."),
        WisdomLine("اكتب الجملة اللي بتحس إنها هتتقال في يوم.", "Write the sentence you feel will be said one day."),
        WisdomLine("لو مش عارف تفتكر حاجة حلوة، اكتب حاجة عادية.", "If you cannot remember anything good, write something ordinary."),
        WisdomLine("حد علمك حاجة وهو مش قاصد، ومش عارف إنه علمك.", "Someone taught you something by accident and does not know it."),
        WisdomLine("كل صفحة هي نسخة منك في يوم معين.", "Every page is a version of you on one day."),
        WisdomLine("حاجة بتحصل مرة في السنة، وبتفضل في دماغك طول السنة.", "Something happens once a year and stays in your head all year."),
        WisdomLine("مش مهم تعرف النهاية وانت بتكتب.", "You do not need to know the ending while you write."),
        WisdomLine("الصبح فيه حاجة بتحبها، حتى لو مش قادر تصحى.", "Morning has something you love, even if you cannot wake up."),
        WisdomLine("حاجة صغيرة عملتها النهاردة، ومحدش شافها غيرك.", "A small thing you did today that nobody saw but you."),
        WisdomLine("لو حسّيت إنك بتكتب كلام فاضي، ده جزء من الشغل.", "If it feels like nonsense, that is part of the work."),
        WisdomLine("الحاجة اللي بتفكرك بالبيت، غالباً صوت مش منظر.", "What reminds you of home is usually a sound, not a view."),
        WisdomLine("اكتب كل حاجة على مزاجك، الدفتر مش هيشتكي.", "Write however you like. The notebook will not complain."),
        WisdomLine("حاجة نفسك تعملها ومش لاقي وقت، خد لها دقيقتين النهاردة.", "Something you want to do and cannot find time for. Take two minutes today."),
        WisdomLine("لو خلصت سطر، يبقى انت أحسن من امبارح.", "One line means you are further than yesterday."),
        WisdomLine("الحاجة اللي بتخليك تبتسم لوحدك، محدش هيفهمها لو حكيتها.", "What makes you smile alone would not survive being explained."),
        WisdomLine("حاجة صغيرة خايف تخسرها، وانت مش قادر تحميها كلها.", "A small thing you are afraid to lose, and you cannot guard all of it."),
        WisdomLine("يوم مش هتنساه، وانت مش متأكد إنك فاكره صح.", "A day you will not forget, and you are not sure you remember it right."),
        WisdomLine("اكتب الحاجة اللي نفسك تقولها لأول مرة.", "Write the thing you want to say for the first time."),
        WisdomLine("لو حسّيت إنك مش قادر تكمل، اكتب سطر واقف.", "If you cannot carry on, write a line and stop there."),
        WisdomLine("حاجة بتحبها في نفسك، قولها بصوت عالي مرة.", "Something you like in yourself. Say it out loud once."),
        WisdomLine("يوم هيفضل في دماغك، حتى لو محصلش فيه حاجة كبيرة.", "A day that will stay in your head, even with nothing big in it.")
    )

private val openersV0: List<WisdomWord> = listOf(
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

private val framesV0: List<WisdomFrame> = listOf(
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

    /** Batch 2 of the curated core: the material version 1 adds. */
        private val curatedV1Extra: List<WisdomLine> = listOf(
        WisdomLine("مش كل حاجة محتاجة تتكتب، بس الحاجة اللي بترجعلك لازم.", "Not everything needs writing. The thing that keeps coming back does."),
        WisdomLine("إيه أول حاجة فكرت فيها الصبح؟ اكتبها قبل ما تنساها.", "What was your first thought this morning? Write it before it goes."),
        WisdomLine("صوت الكوباية على الترابيزة يستاهل سطر.", "The sound of the cup on the table is worth a line."),
        WisdomLine("الدفتر ده مش هيقول لحد.", "This notebook will not tell anyone."),
        WisdomLine("لو حد شاف صفحتك دي مش هيفهمها، وده عادي.", "If someone saw this page they would not understand it, and that is fine."),
        WisdomLine("بداية صغيرة كفاية.", "A small start is enough."),
        WisdomLine("اكتب اللي انت شايفه دلوقتي، مش اللي المفروض تشوفه.", "Write what you actually see, not what you are supposed to see."),
        WisdomLine("الصفحة اللي بتفتحها ومش عارف تكتب فيها، اقعد معاها شوية.", "If you open the page and cannot write, sit with it a while."),
        WisdomLine("الملاحظة اللي كتبتها وانت مستعجل بتبان أصدق.", "The note you wrote in a hurry often reads truer."),
        WisdomLine("لو حسّيت إنك بتكرر نفسك، يمكن محتاج تقراها لنفسك.", "If it feels like a repeat, maybe you need to read it to yourself."),
        WisdomLine("اكتب الحاجة اللي بتحصل في البيت ومحدش بيكتبها.", "Write the thing that happens at home that nobody writes down."),
        WisdomLine("متحاولش تختصر نفسك عشان توصل بسرعة.", "Do not cut yourself short to get there faster."),
        WisdomLine("لو مش فاكر صح، اكتب اللي فاكره غلط.", "If you cannot remember right, write it wrong."),
        WisdomLine("الطريق اللي بتمشيه كل يوم فيه حاجة جديدة لو بصيت.", "The road you walk daily has something new if you look."),
        WisdomLine("مش محتاج سبب تكتب عشانه، الكتابة سبب لوحدها.", "You do not need a reason to write. Writing is one."),
        WisdomLine("اكتب حاجة واحدة النهاردة وسيب الباقي لبكرة.", "Write one thing today and leave the rest for tomorrow."),
        WisdomLine("لو الكلام كتير، اكتب أول جملة واقف.", "If there is too much, write the first sentence and stop."),
        WisdomLine("الدفتر بيستحمل اللي انت مش عارف تقوله لحد.", "The notebook holds what you cannot say out loud."),
        WisdomLine("لو اليوم فاضي، اكتب إنه فاضي، ده حاجة برضه.", "If the day was empty, write that it was empty. That counts too."),
        WisdomLine("حد بتحبه وبقالك فترة مشوفتوش، اسمه بييجي في دماغك من غير مناسبة.", "Someone you love and have not seen in a while turns up in your head uninvited."),
        WisdomLine("اكتب الحاجة اللي بتخليك تفضل صاحي.", "Write the thing that keeps you awake."),
        WisdomLine("مش لازم حاجة جديدة، ممكن تكتب نفس الحاجة بشكل تاني.", "You do not have to write something new. Write the same thing differently."),
        WisdomLine("مش كل سطر لازم يطلع حلو، بعض السطور بتشتغل وهي وحشة.", "Not every line has to come out nice. Some lines work while they are ugly."),
        WisdomLine("المكان اللي نفسك تروحه، فيه حاجة واحدة عايز تشوفها.", "The place you want to go has one thing you want to see."),
        WisdomLine("كل صفحة بتبقى ذكرى حتى لو مش مهمة.", "Every page becomes a memory, even the unimportant ones."),
        WisdomLine("اكتب اللي بيحصل في دماغك قبل ما تنام.", "Write what happens in your head before you sleep."),
        WisdomLine("مش مهم حاجة عظيمة، مهم حاجة حقيقية.", "It does not have to be great. It has to be real."),
        WisdomLine("حاجة عن حد بتحبه وخايف تنساها، التفصيلة الصغيرة هي اللي هتفضل.", "Something about someone you love that you are afraid to forget. The small detail is what stays."),
        WisdomLine("لو مش عارف تختار، اكتب الاختيارين.", "If you cannot choose, write both choices down."),
        WisdomLine("الجمعة فيها حاجة صغيرة بتحصل كل مرة، ونفس الإحساس.", "Friday has a small thing that happens every time, with the same feeling."),
        WisdomLine("يوم نفسك تعيشه تاني، وانت عارف إنه مش هيبقى زي ما كان.", "A day you want to live again, knowing it will not be the same."),
        WisdomLine("لو بتكتب ببطء، البطء ده جزء من الشغل.", "If it is slow, the slowness is part of the work."),
        WisdomLine("وانت راكب المواصلات شفت حاجة، ومحدش غيرك كان بص.", "On the bus you saw something, and nobody else was looking."),
        WisdomLine("كل حاجة بتفكر فيها محتاجة مكان تحطها فيه.", "Everything you think about needs somewhere to go."),
        WisdomLine("لو مش عارف تبدأ، ابدأ بوصف اللي قدامك.", "If you cannot start, describe what is in front of you."),
        WisdomLine("مش كل فكرة محتاجة حد يقراها.", "Not every idea needs a reader."),
        WisdomLine("لو تعبان، اكتب سطر واحد وارتاح.", "If you are tired, write one line and rest."),
        WisdomLine("كل مرة تكتب فيها بتبني حاجة مش بتتشال.", "Every time you write, you build something that does not get taken away."),
        WisdomLine("من الشباك بتشوف حاجة كل يوم، ومع ذلك مش متعوّد عليها.", "From the window you see something daily and still are not used to it."),
        WisdomLine("أول مرة سافرت، كانت الحاجة اللي مش متوقعها هي اللي فضلت.", "The first time you travelled, the unexpected thing is what stayed."),
        WisdomLine("لو تايه، اكتب اسم المكان اللي انت فيه.", "If you feel lost, write the name of the place you are in."),
        WisdomLine("حد بيتكلم كتير وانت بتحبه، وبتسمعه لنفس السبب.", "Someone talks too much and you love them, and you listen for that reason."),
        WisdomLine("مش كل حاجة تبقى مفهومة من أول مرة.", "Not everything has to make sense the first time."),
        WisdomLine("لو مش عارف تكتب عن نفسك، اكتب عن حاجة حواليك.", "If you cannot write about yourself, write about what is around you."),
        WisdomLine("كل صفحة بتعلمك تقرا نفسك.", "Every page teaches you to read yourself."),
        WisdomLine("حد علمك حاجة مهمة، وممكن ميكونش عارف قيمتها.", "Someone taught you something important, maybe without knowing its worth."),
        WisdomLine("لو بتكتب كتير ومش عارف ليه، ده سبب كفاية.", "If you are writing a lot and do not know why, that is reason enough."),
        WisdomLine("لو مش قادر تكمل، سيب الصفحة مفتوحة.", "If you cannot continue, leave the page open."),
        WisdomLine("مكان بتحبه ومش بتروحه كتير، وبتحس إنه لسه مستنيك.", "A place you love and rarely visit, and it feels like it is still waiting."),
        WisdomLine("مش مهم عدد السطور، مهم إنك رجعت.", "The number of lines does not matter. Coming back does."),
        WisdomLine("يوم كنت مبسوط فيه من غير سبب، ومحاولتش تسأل ليه.", "A day you were happy for no reason and did not ask why."),
        WisdomLine("لو مش عارف تعبر، اكتب إحساسك بس.", "If you cannot put it into words, write only how it felt."),
        WisdomLine("وانت مبسوط بتعمل حاجة معينة، وانت مش واخد بالك.", "When you are happy you do a particular thing without noticing."),
        WisdomLine("كل مرة ترجع للدفتر، الدفتر بيرحب بيك.", "Every time you come back, the notebook welcomes you."),
        WisdomLine("حاجة شفتها في التليفزيون وافتكرتها لسنين، ومش عارف ليه.", "Something you saw on TV and remembered for years, with no idea why."),
        WisdomLine("لو مش عارف تكتب، اكتب اسم اليوم.", "If you cannot write, write the name of the day."),
        WisdomLine("ريحة أو صوت بيفكرك بحد مش موجود، وده كفاية.", "A smell or a sound reminds you of someone who is gone. That is enough."),
        WisdomLine("حد بيضحكك دايماً، ومش مضطر يعمل حاجة أكتر من كده.", "Someone always makes you laugh, and does not have to do more than that."),
        WisdomLine("مش لازم تعرف السبب عشان تكتب، اكتب وبعدين شوف.", "You do not need to know why. Write, then look."),
        WisdomLine("الحاجة اللي بتخليك تحس إنك كبرت، صغيرة جداً غالباً.", "What makes you feel grown up is usually something small."),
        WisdomLine("لو مش قادر تكمل، اكتب إنك وصلت هنا.", "If you cannot continue, write that you got this far."),
        WisdomLine("حد بتحبه ومش بتقوله، والكلمة قاعدة مستنية.", "Someone you love and never say it to, and the word sits waiting."),
        WisdomLine("خوف من غير سبب واضح، وهو أصدق من اللي له سبب.", "A fear with no clear reason, and it is truer than the ones with reasons."),
        WisdomLine("كل صفحة بتبقى دليل إنك كنت هنا.", "Every page is proof that you were here."),
        WisdomLine("حاجة بتخليك تضحك لوحدك، ومش هتعرف تشرحها.", "Something makes you laugh alone, and you will not be able to explain it."),
        WisdomLine("يوم بتحب تفتكره، وبتفتكره بشكل أحسن من اللي كان.", "A day you like to remember, and you remember it better than it was."),
        WisdomLine("الحاجة اللي بتخليك تفتح الدفتر، هي اللي المفروض تكتبها.", "What makes you open the notebook is what you should be writing."),
        WisdomLine("حد نفسك تقابله، ولو حصل مش هتعرف تبدأ منين.", "Someone you want to meet, and if it happened you would not know where to start."),
        WisdomLine("حاجة بتعملها كل يوم ومحدش شايفها، وهي جزء منك.", "Something you do every day that nobody sees, and it is part of you."),
        WisdomLine("الحاجة اللي بتخليك لسه بتحب الكتابة، مش النتيجة.", "What keeps you loving writing is not the result."),
        WisdomLine("حد بيسمعك من غير ما يقاطع، وده نادر أكتر مما تتخيل.", "Someone listens without interrupting, rarer than you think."),
        WisdomLine("حاجة بتخليك تحس إن الوقت بيمشي، ومش بالضرورة ساعة.", "Something makes you feel time moving, and it is not necessarily a clock."),
        WisdomLine("حاجة بتعملها عشان ترتاح، ومحدش يعرف إنها علاج.", "Something you do to feel better that nobody knows is medicine."),
        WisdomLine("يوم كان تعبان وعدّى، وانت لسه بتفتكره بوضوح.", "A hard day passed and you still remember it clearly."),
        WisdomLine("الحاجة اللي بتخليك تكتب دلوقتي، مش هتفضل بنفس القوة بكرة.", "What makes you write right now will not be as strong tomorrow."),
        WisdomLine("وانت مش مركز بتعمل حاجة بترجّعك لنفسك.", "When you are not concentrating you do something that brings you back."),
        WisdomLine("يوم ممطر بتحبه، وانت فاكره أحسن من أي يوم مشمس.", "A rainy day you love, remembered better than any sunny one."),
        WisdomLine("أول يوم في المدرسة، وانت لسه فاكر ريحة المكان.", "Your first day at school, and you still remember how the place smelled."),
        WisdomLine("حد بتحبه وبيخاف عليك، وخوفه بيطلع في شكل كلام وحش ساعات.", "Someone loves you and worries, and it comes out as harsh words sometimes."),
        WisdomLine("يوم كنت فيه في مكان جديد، وكل حاجة كانت بتبان أكبر.", "A day in a new place, when everything looked bigger."),
        WisdomLine("يوم كنت فيه في مكان بتحبه، والوقت كان بيمشي ببطء.", "A day in a place you love, when time moved slowly."),
        WisdomLine("يوم كنت وسط أصحابك، ومحستش إنك محتاج تقول حاجة.", "A day among your friends when you did not feel you had to say anything."),
        WisdomLine("إيه الحاجة اللي مضايقاك من الصبح؟", "What has been bothering you since morning?"),
        WisdomLine("مين آخر حد ضحكت معاه؟", "Who was the last person you laughed with?"),
        WisdomLine("إيه أول حاجة نفسك تعملها بكرة؟", "What is the first thing you want to do tomorrow?"),
        WisdomLine("لو الدفتر ده كان بيتكلم، كان هيقول إيه؟", "If this notebook could talk, what would it say?"),
        WisdomLine("إيه اللي بيمنعك تكتب السطر ده؟", "What is stopping you from writing this line?"),
        WisdomLine("سطر واحد النهاردة. خلاص.", "One line today. That is all."),
        WisdomLine("مفيش حد مستعجل عليك.", "Nobody is rushing you."),
        WisdomLine("الدفتر ده مش هيخلص.", "This notebook does not run out."),
        WisdomLine("الكلام بيطلع أحسن لما تسيبه شوية.", "Words come out better when you leave them a while."),
        WisdomLine("الملاحظة الطويلة مش أقوى من القصيرة.", "A long note is not stronger than a short one."),
        WisdomLine("الهدوء مش شرط للكتابة، بس بيساعد.", "Quiet is not required to write, but it helps."),
        WisdomLine("مش لازم تفهم عشان تكتب، اكتب عشان تفهم.", "You do not write because you understand. You write to."),
        WisdomLine("ريحة المطر على التراب حكاية لوحدها.", "The smell of rain on dust is a story by itself."),
        WisdomLine("صوت المفتاح في الباب آخر اليوم.", "The sound of the key in the door at the end of the day."),
        WisdomLine("الضوء اللي بيدخل من الشباك الصبح بيفتح الصفحة.", "The morning light through the window opens the page."),
        WisdomLine("من حقك تكتب حاجة مش هتوريه لحد.", "You have the right to write something you will show no one."),
        WisdomLine("من حقك تمسح سطر كتبته.", "You have the right to delete a line you wrote."),
        WisdomLine("من حقك متكتبش النهاردة وتكتب بكرة.", "You have the right to skip today and write tomorrow."),
        WisdomLine("الصفحة اللي بتحبها مش شرط تكون الأولى.", "The page you love is not always the first one."),
        WisdomLine("لو قعدت ساكت دقيقة وكتبت سطر، الدقيقة دي شغل.", "A minute of silence and one line is work."),
        WisdomLine("اللي بيتكتب بسرعة بيتقري بسرعة، وده مطلوب ساعات.", "What is written fast reads fast, and sometimes that is what you need."),
        WisdomLine("مش كل سطر لازم يبقى له معنى كبير.", "Not every line needs a big meaning."),
        WisdomLine("في حاجات بتتكتب عشان تتحط، مش عشان تتقرا.", "Some things are written to be put down, not read."),
        WisdomLine("الدفتر مش بيتضايق من الشخبطة.", "The notebook does not mind scribbles."),
        WisdomLine("الصفحة الجديدة مش بتحكم على اللي قبلها.", "A new page does not judge the one before it."),
        WisdomLine("لو نسيت حاجة مهمة، اكتب إنك نسيتها.", "If you forgot something important, write that you forgot it."),
        WisdomLine("اكتب اللي انت فيه، مش اللي نفسك تكون فيه.", "Write where you are, not where you want to be."),
        WisdomLine("الحكاية بتبدأ من تفصيلة صغيرة.", "A story starts from one small detail."),
        WisdomLine("تفصيلة واحدة كفاية عشان الصفحة تبقى حقيقية.", "One detail is enough to make a page real."),
        WisdomLine("سيب سطر فاضي بين الحاجات، عشان تقدر ترجع.", "Leave a blank line between things so you can come back."),
        WisdomLine("لو مش لاقي بداية، اكتب النهاية وشوف.", "If you cannot find a beginning, write the end and see."),
        WisdomLine("الحاجة اللي بتحاول تخبيها هي اللي بتستاهل تتكتب.", "The thing you are hiding is the thing worth writing."),
        WisdomLine("مفيش حد هيزعل من صفحة مش عاجباك.", "Nobody will be upset about a page you do not like."),
        WisdomLine("الصوت اللي في دماغك بيخف لما يتكتب.", "The voice in your head quiets once it is on the page."),
        WisdomLine("الصفحة القصيرة لسه صفحة.", "A short page is still a page."),
        WisdomLine("الدفتر مش محتاج تبرير.", "The notebook needs no justification."),
        WisdomLine("لو حسّيت إنك بتكتب حاجة تافهة، اكتبها، التفاهة بتفتح حاجات.", "If it feels trivial, write it. Trivial things open doors."),
        WisdomLine("اكتب اسم الشخص اللي بتحبه وخلاص.", "Just write the name of someone you love."),
        WisdomLine("لو مش عارف تبدأ من فين، ابدأ من النهاردة.", "If you do not know where to start, start from today."),
        WisdomLine("الحاجة اللي بتضحكك في السر تستاهل سطر.", "What makes you laugh in private is worth a line."),
        WisdomLine("حد بيحس بيك من غير كلام، وده مش بيتقال له.", "Someone feels you without words, and it does not get said to them."),
        WisdomLine("في وش حد شفت حاجة، وانت مش هتقولها له.", "In someone's face you saw something you will not tell them."),
        WisdomLine("حاجة نفسك تقولها وانت ماشي، وبتقولها لنفسك بدل كده.", "Something you want to say while walking, and you say it to yourself instead."),
        WisdomLine("حاجة كنت فاكرها صعبة وبقت سهلة، من غير ما تلاحظ.", "Something you thought was hard became easy without you noticing."),
        WisdomLine("النهاردة مش محتاج غير إنك تفتح الدفتر.", "Today you need nothing more than opening the notebook."),
        WisdomLine("لو مسحت السطر ده، إيه اللي هيفضل؟", "If you deleted this line, what would be left?"),
        WisdomLine("اكتب جملة واحدة بتفتكرها من امبارح.", "Write one sentence you remember from yesterday."),
        WisdomLine("الشخبطة على الورق شكل من أشكال التفكير.", "Scribbling is one way of thinking."),
        WisdomLine("لو الكلام مش طالع، اكتب السؤال.", "If the words will not come, write the question."),
        WisdomLine("افتح الصفحة واكتب اسم الحاجة اللي مضايقاك.", "Open the page and write the name of what is bothering you."),
        WisdomLine("الحاجة اللي بتقولها لنفسك في المواصلات.", "The thing you tell yourself on the way."),
        WisdomLine("أول حاجة ضحكت عليها النهاردة، كانت صغيرة جداً.", "The first thing that made you laugh today was very small."),
        WisdomLine("لو يومك اتسرق منك، اكتب اللي فاضل منه.", "If the day was taken from you, write what is left of it."),
        WisdomLine("الصفحة المكتوبة بإيد مش مرتبة بتبان أصدق.", "A page written by an untidy hand reads truer."),
        WisdomLine("حاجة حصلت وانت مش مستعد، وانت تصرفت أحسن من توقعاتك.", "Something happened while you were unprepared, and you handled it better than you expected."),
        WisdomLine("الدفتر بيشيل الوقت اللي مش عارف تحطه فين.", "The notebook takes the time you have nowhere to put."),
        WisdomLine("حاجة واحدة فهمتها النهاردة، ومش هتفهمها تاني بنفس الطريقة.", "One thing you understood today, and will not understand the same way again."),
        WisdomLine("حاجة واحدة لسه مش فاهمها، وهي محتاجة تقعد معاها.", "One thing you still do not understand, and it needs sitting with."),
        WisdomLine("مش كل حاجة محتاجة جواب، بعضها محتاج يتكتب بس.", "Not everything needs an answer. Some things need writing down."),
        WisdomLine("لو نسيت إيه اللي كنت هتقوله، اكتب إنك نسيت.", "If you forgot what you were going to say, write that you forgot."),
        WisdomLine("الكلام اللي بتقوله لنفسك بالليل بيفضل محتاج صفحة.", "What you tell yourself at night still needs a page."),
        WisdomLine("حاجة عملتها النهاردة وانت مش طايقها، ومحدش هيشوف التعب ده.", "Something you did today that you could not stand, and nobody will see that effort."),
        WisdomLine("الصفحة اللي مش عارف تبدأها هي اللي فيها السؤال.", "The page you cannot start is the one holding the question."),
        WisdomLine("اكتب اسم الحاجة اللي بتخاف منها، وبعدين سيبها.", "Write the name of what scares you, then leave it."),
        WisdomLine("لو حد وحش قابلك النهاردة، اكتب اللي كنت عايز ترد بيه.", "If someone was awful to you today, write what you wanted to answer."),
        WisdomLine("حاجة كانت مهمة وبقت عادية، ومحدش لاحظ الوقت اللي خدته.", "Something was important and became ordinary, and nobody noticed what it took."),
        WisdomLine("الدفتر مش محتاج يبقى فيه كلام حلو عشان يبقى مفيد.", "The notebook needs nothing pretty to be useful."),
        WisdomLine("الصبح كان شبه امبارح، وبعدين حاجة صغيرة غيّرت النهاردة.", "The morning was like yesterday, then one small thing changed today."),
        WisdomLine("لو قعدت تحكي لحد الحكاية، هيقول إيه؟ اكتبه.", "If you told someone the story, what would you say? Write that."),
        WisdomLine("حاجة نفسك تفتكرها وانت كبير، اكتبها وهي صغيرة.", "Something you want to remember when you are old. Write it while it is small."),
        WisdomLine("الصفحة اللي بتتكسف منها هي اللي فيها الشغل الحقيقي.", "The page you are shy about holds the real work."),
        WisdomLine("لو الكلام مفيش، اكتب وصف اللي حواليك.", "If there are no words, describe what is around you."),
        WisdomLine("حاجة حد قالها وانت لسه فاكرها، يمكن قالها وهو مش قاصد.", "Something someone said that you still remember, maybe without meaning to."),
        WisdomLine("الحاجة اللي بتتكتب بالليل بتقراها بالصبح غير.", "What you write at night reads differently in the morning."),
        WisdomLine("حاجة خدت منك وقت أكتر مما تستاهل، وانت عارف ده وانت بتعملها.", "Something took more time than it deserved, and you knew it while doing it."),
        WisdomLine("لو الدفتر ده كان حد، كان هيسألك إيه؟", "If this notebook were a person, what would it ask you?"),
        WisdomLine("حاجة نفسك تشرحها لحد، وبتشرحها لنفسك في دماغك كل يوم.", "Something you want to explain to someone, and you explain it to yourself daily."),
        WisdomLine("مفيش صفحة بتتكتب لوحدها، كل واحدة بتحضّر اللي بعدها.", "No page writes itself. Each one sets up the next."),
        WisdomLine("حاجة بتخليك تحس إنك جزء من حاجة أكبر، ومش محتاجة كلام كتير.", "Something makes you feel part of something bigger, and it does not need many words."),
        WisdomLine("لو مش عارف تفتكر حاجة، افتح صفحة واقعد.", "If you cannot remember anything, open a page and sit."),
        WisdomLine("حاجة غريبة شفتها في الطريق، وانت الوحيد اللي وقفت عليها.", "Something strange you saw on the road, and you were the only one who stopped for it."),
        WisdomLine("حاجة بسيطة بتخليك تفتكر إن الدنيا فيها كرم، اكتبها قبل ما تنساها.", "A simple thing reminds you the world has generosity in it. Write it before you forget."),
        WisdomLine("حاجة نفسك متفتحهاش تاني، وسايبة مكانها مقفول.", "Something you do not want to open again, left closed where it is."),
        WisdomLine("الدفتر مش بيسألك إنت مين.", "The notebook does not ask who you are."),
        WisdomLine("حاجة حسّيت بيها النهاردة ومحصلتش، والإحساس كان حقيقي.", "Something you felt today that did not happen, and the feeling was real."),
        WisdomLine("باب الأوضة اللي بيزيط، اكتبه قبل ما تنساه.", "The door that creaks, write it down before you forget."),
        WisdomLine("الكوباية الفاضية على الترابيزة آخر اليوم.", "The empty cup on the table at the end of the day."),
        WisdomLine("شبعت؟ اكتب إيه اللي شبعك.", "Full? Write what filled you."),
        WisdomLine("الجزمة اللي بتحبها بقالها سنين، دي حكاية.", "The shoes you have loved for years are a story."),
        WisdomLine("صوت التليفون وهو بيرن وانت مش عايز ترد.", "The phone ringing when you do not want to answer."),
        WisdomLine("الكرسي اللي بتقعد عليه كل يوم، اكتب عنه سطر.", "The chair you sit on daily deserves a line."),
        WisdomLine("مفتاح البيت في جيبك بيفضل يفتكرك.", "The house key in your pocket keeps remembering you."),
        WisdomLine("الشمس النهاردة كانت لون تاني. اكتبه.", "The sun was a different colour today. Write it."),
        WisdomLine("المطر اللي بيبدأ وانت ماشي مش زي اللي بيبدأ وانت في البيت.", "Rain that starts while you walk is not the rain that starts while you are home."),
        WisdomLine("الريحة اللي في الشارع بعد المطر.", "The smell in the street after the rain."),
        WisdomLine("اكتب الساعة اللي حسّيت فيها إن اليوم بدأ.", "Write the hour you felt the day begin."),
        WisdomLine("في نص اليوم فيه وقت محدش بيلاحظه، اكتبه.", "There is a stretch mid-day nobody notices. Write it."),
        WisdomLine("جمعة الصبح ليها طعم مختلف، لو حسّيت بيه اكتبه.", "Friday morning tastes different. If you felt it, write it."),
        WisdomLine("أول يوم في الشهر إحساس لوحده.", "The first day of the month is its own feeling."),
        WisdomLine("آخر يوم في الشهر كمان.", "The last day of the month too."),
        WisdomLine("النهاردة عملت حاجة وانت مش عايز تعملها، وخلصت.", "Today you did something you did not want to do, and it is done."),
        WisdomLine("حاجة عملتها النهاردة وانت مبسوط إنك عملتها، خد بالك منها.", "Something you did today that you are glad you did. Notice it."),
        WisdomLine("حاجة قلتها النهاردة وندمان عليها، لسه بتلف في دماغك.", "Something you said today and regret is still circling your head."),
        WisdomLine("حاجة سمعتها النهاردة ومش هتنساها، حتى لو مكانش حد بيتكلم معاك.", "Something you heard today that you will not forget, even if nobody was talking to you."),
        WisdomLine("اكتب حاجة شفتها النهاردة ومش هتقدر توصفها.", "Write something you saw today that you cannot describe."),
        WisdomLine("إيدك عملت حاجات النهاردة، ومحدش شكرها.", "Your hands did things today and nobody thanked them."),
        WisdomLine("رجلك ودتك لمكان النهاردة، يمكن مكانش في الخطة.", "Your feet took you somewhere today, maybe not in the plan."),
        WisdomLine("أول حد كلمته النهاردة، وممكن يكون نسي إنه كلمك.", "The first person you spoke to today may have already forgotten it."),
        WisdomLine("حد فكرت فيه النهاردة ومكلمتوش، والرقم موجود.", "Someone you thought of today and did not call, and the number is there."),
        WisdomLine("حد كان لازم تكلمه النهاردة، واليوم خلص.", "Someone you should have called today, and the day is over."),
        WisdomLine("حاجة كنت هتقولها وانت في المواصلات، وقعدت ساكت.", "Something you were going to say on the bus, and you stayed quiet."),
        WisdomLine("حاجة فكرت فيها وانت بتستحمى، وطلعت منها أحسن.", "Something you thought of in the shower, and came out better for it."),
        WisdomLine("وانت بتاكل كان في دماغك حاجة، ومحدش عرف بيها.", "While you ate, something was on your mind and nobody knew."),
        WisdomLine("قبل ما تنام امبارح كان في دماغك حاجة، وانت لسه فاكرها.", "Before you slept last night something was on your mind, and you still remember it."),
        WisdomLine("أول حاجة فتحتها على التليفون الصبح، مش هي اللي كنت محتاجها.", "The first thing you opened on your phone this morning was not what you needed."),
        WisdomLine("آخر حاجة قريتها قبل ما تنام، لسه معاك.", "The last thing you read before sleeping is still with you."),
        WisdomLine("اكتب حاجة قريتها ومش فاهمها.", "Write something you read and did not understand."),
        WisdomLine("اكتب حاجة قريتها وفهمتها بعدين.", "Write something you read and understood later."),
        WisdomLine("اكتب حاجة كتبتها ومش فاكرها.", "Write something you wrote and do not remember."),
        WisdomLine("اكتب حاجة كتبتها وانت صغير.", "Write something you wrote when you were small."),
        WisdomLine("اكتب حاجة نفسك تكتبها زي ما حد تاني كتبها.", "Write something you wish you had written the way someone else did."),
        WisdomLine("اكتب حاجة قريتها وقلت لنفسك: ده أنا.", "Write something you read and thought: that is me."),
        WisdomLine("اكتب حاجة نفسك حد يقراها منك.", "Write something you want someone to read from you."),
        WisdomLine("اكتب حاجة مش هتوريهالنا.", "Write something you will not show us."),
        WisdomLine("اكتب حاجة لو حد قراها هيفهمك غلط.", "Write something that would make someone misread you."),
        WisdomLine("الصفحة دي مش محتاجة عنوان.", "This page needs no title."),
        WisdomLine("لو حطيت عنوان، حطّه بعدين.", "If you put a title, put it later."),
        WisdomLine("اكتب في النص، الأول مش شرط.", "Write in the middle. The beginning is not required."),
        WisdomLine("ابدأ من الحاجة اللي بقالها أسبوع في دماغك.", "Start with the thing that has been in your head for a week."),
        WisdomLine("اكتب الحاجة اللي مش عارف تسميها.", "Write the thing you cannot name."),
        WisdomLine("اكتب الحاجة اللي عندها اسم ومش عايز تقوله.", "Write the thing that has a name and you do not want to say it."),
        WisdomLine("اكتب الحاجة اللي حصلت امبارح ولسه بتفكر فيها.", "Write the thing that happened yesterday and you are still thinking about."),
        WisdomLine("اكتب حاجة نفسك تفهمها أحسن.", "Write something you want to understand better."),
        WisdomLine("اكتب حاجة فهمتها غلط فترة طويلة.", "Write something you understood wrong for a long time."),
        WisdomLine("اكتب حاجة كنت متأكد منها وبقيت مش متأكد.", "Write something you were sure of and now are not."),
        WisdomLine("اكتب حاجة نفسك تتأكد منها.", "Write something you want to check."),
        WisdomLine("اكتب حاجة نفسك تسيبها من غير تأكيد.", "Write something you want to leave unchecked."),
        WisdomLine("اكتب حاجة عايز تسأل عنها حد.", "Write something you want to ask someone about."),
        WisdomLine("اكتب السؤال اللي بقالك فترة بتحاول تجاوبه.", "Write the question you have been trying to answer for a while."),
        WisdomLine("اكتب جواب كنت خايف منه وطلع صح.", "Write an answer you feared that turned out right."),
        WisdomLine("اكتب حاجة اكتشفتها عن مكان بتحبه.", "Write something you discovered about a place you love."),
        WisdomLine("اكتب حاجة كنت فاكرها عيب فيك وبقت ميزة.", "Write something you thought was a flaw and became a strength."),
        WisdomLine("اكتب حاجة نفسك تبطّل تقولها لنفسك.", "Write something you want to stop telling yourself."),
        WisdomLine("اكتب حاجة بتقولها لنفسك وانت خايف.", "Write something you tell yourself when you are afraid."),
        WisdomLine("اكتب حاجة سمعتها وصدقتها على طول.", "Write something you heard and believed at once."),
        WisdomLine("اكتب حاجة نفسك تروحها تاني.", "Write somewhere you want to go again."),
        WisdomLine("اكتب حاجة نفسك تعملها قبل ما تنام.", "Write something you want to do before you sleep."),
        WisdomLine("اكتب حاجة كنت ناوي تعملها ومسكت نفسك.", "Write something you planned to do and stopped yourself."),
        WisdomLine("اكتب حاجة كنت ناوي متعملهاش وعملتها.", "Write something you planned not to do and did."),
        WisdomLine("اكتب حاجة عملتها عشان حد طلبها.", "Write something you did because someone asked."),
        WisdomLine("اكتب حاجة رفضتها وانت مرتاح.", "Write something you refused and feel fine about."),
        WisdomLine("اكتب حاجة وافقت عليها ومش عارف ليه.", "Write something you agreed to and do not know why."),
        WisdomLine("اكتب حاجة نفسك توافق عليها ومش قادر.", "Write something you want to agree to and cannot."),
        WisdomLine("اكتب أول مرة حسّيت إنك صغير.", "Write the first time you felt small."),
        WisdomLine("اكتب أول مرة عملت حاجة عجبتك.", "Write the first time you made something you liked."),
        WisdomLine("اكتب أول مرة حد قالك إنك كويس في حاجة.", "Write the first time someone told you that you were good at something."),
        WisdomLine("اكتب آخر مرة ضحكت من قلبك.", "Write the last time you laughed from your chest."),
        WisdomLine("اكتب آخر مرة قلت لحد إنك بتحبه.", "Write the last time you told someone you love them."),
        WisdomLine("اكتب آخر مرة عملت حاجة لوحدك وانت مبسوط.", "Write the last time you did something alone and were glad."),
        WisdomLine("اكتب آخر مرة طلعت من البيت ومش عايز ترجع.", "Write the last time you left home and did not want to return."),
        WisdomLine("اكتب آخر مرة رجعت البيت وانت مرتاح.", "Write the last time you came home and felt relief."),
        WisdomLine("اكتب آخر مرة قعدت لوحدك ومبسوط.", "Write the last time you sat alone and were happy."),
        WisdomLine("اكتب آخر مرة مسكت نفسك عن الكلام.", "Write the last time you stopped yourself from speaking."),
        WisdomLine("اكتب آخر مرة قلت الحقيقة وانت خايف.", "Write the last time you told the truth while afraid."),
        WisdomLine("اكتب آخر مرة كدبت ومحدش عرف.", "Write the last time you lied and nobody knew.")
    )

    /** Version 2 material: batch 3, the lines that survived the both-language check. */
        private val curatedV2Extra: List<WisdomLine> = listOf(
        WisdomLine("اللمبة اللي بترعش في المطبخ، اكتبها قبل ما تتغير.", "The bulb that flickers in the kitchen. Write it before it gets changed."),
        WisdomLine("حاجة واحدة النهاردة كانت أحسن من امبارح، مهما كانت صغيرة.", "One thing today was better than yesterday, however small."),
        WisdomLine("الكلام اللي قلته في التليفون وندمت عليه، سيبه على الورق واقفله.", "The thing you said on the phone and regretted. Put it on paper and close it."),
        WisdomLine("العربية اللي عدت جنبك وانت مستني، محدش هيفتكرها غيرك.", "The car that passed while you waited. Nobody will remember it but you."),
        WisdomLine("اكتب الاسم اللي لسه بتفتكره من المدرسة.", "Write the name you still remember from school."),
        WisdomLine("لما حد يسألك عامل إيه، اكتب الإجابة الحقيقية هنا الأول.", "When someone asks how you are, write the real answer here first."),
        WisdomLine("الحاجة اللي ضحكت عليها وانت لوحدك، دي تستاهل سطر.", "The thing you laughed at alone is worth a line."),
        WisdomLine("اكتب إيه اللي كان في دماغك وانت واقف في الطابور.", "Write what was in your head while you stood in the queue."),
        WisdomLine("البلكونة بتشوف حاجات البيت مش بتشوفها من جوه.", "The balcony sees things about the flat that you cannot see from inside."),
        WisdomLine("مرة سكتّ وانت عارف إنك صح، والسكوت كان أهدى.", "Once you stayed quiet knowing you were right, and the quiet was calmer."),
        WisdomLine("المرتب خلص بدري الشهر ده. اكتب إيه اللي اتغير.", "The money ran out early this month. Write what changed."),
        WisdomLine("الشارع اللي بتمشي فيه كل يوم، فيه تفصيلة لسه مشفتهاش.", "The street you walk every day has a detail you have not seen yet."),
        WisdomLine("حد افتكرك من غير مناسبة، اكتب ده.", "Someone remembered you for no occasion. Write that down."),
        WisdomLine("الليل بيبقى هادي أكتر بعد ما الناس تنام، والكلام بيطلع أحسن.", "The night gets quieter after everyone sleeps, and the words come out better."),
        WisdomLine("حاجة كنت شايفها عادية، وطلعت هي اللي فرقت.", "Something you thought was ordinary turned out to be the thing that mattered."),
        WisdomLine("الأكل اللي عملته لوحدك أول مرة، اكتب طعمه.", "The food you cooked alone for the first time. Write how it tasted."),
        WisdomLine("في ناس بتفضل معاك من غير ما تقول حاجة، اكتب اسم واحد منهم.", "Some people stay with you without saying anything. Write one of their names."),
        WisdomLine("اكتب المكان اللي بتحس فيه إن الوقت بيمشي أسرع.", "Write the place where time moves faster for you."),
        WisdomLine("الرسالة اللي كتبتها ومسحتها، اكتبها هنا بدلها.", "The message you typed and deleted. Write it here instead."),
        WisdomLine("الأوضة بتبان مختلفة لما ترتبها، والنفس بيبقى مختلف.", "A room looks different when you tidy it, and your breathing changes with it."),
        WisdomLine("حاجة صغيرة عملتها وانت متضايق، وهي اللي عدّت اليوم.", "A small thing you did while upset is what got the day through."),
        WisdomLine("صوت المفتاح في الباب لما حد يرجع البيت. اكتبه.", "The sound of the key when someone comes home. Write it."),
        WisdomLine("مرة حسّيت فيها إنك كبير بجد، ومحستش إنك جاهز.", "Once you felt properly grown up and did not feel ready."),
        WisdomLine("الحاجة اللي بتأجلها من أسبوع، اكتب إيه اللي مخليها تقيلة.", "The thing you have put off for a week. Write what makes it heavy."),
        WisdomLine("في يوم من الأيام هتفتقد المشوار الطويل ده. اكتبه دلوقتي.", "One day you will miss this long commute. Write it now."),
        WisdomLine("مرة كنت السبب في إن حد ضحك، ومحصلش حاجة تانية النهاردة.", "Once you were the reason someone laughed, and nothing else happened that day."),
        WisdomLine("الغرفة اللي فيها الكتب اللي مش قريتها، اكتب كتاب واحد هتبدأه.", "The room with the books you have not read. Write one you will start."),
        WisdomLine("القهوة اللي شربتها بسرعة وانت خارج، اكتبها.", "The coffee you drank too fast on the way out. Write it."),
        WisdomLine("وانت صغير كان حد بيحكيلك حكاية، وانت لسه فاكر الصوت.", "As a child someone told you a story, and you still remember the voice."),
        WisdomLine("الموبايل بيفصل والإحساس اللي بعده، اكتبه.", "The phone dies and the feeling after. Write it."),
        WisdomLine("حاجة في البيت مكسورة من شهور ومحدش صلّحها. اكتبها.", "Something in the flat has been broken for months and nobody fixed it. Write it."),
        WisdomLine("اكتب الجملة اللي بتقولها وانت بتواسي حد، وانت نفسك تسمعها.", "Write the sentence you use to comfort someone, the one you wish you heard."),
        WisdomLine("الشمس لما تدخل من الشباك على الأرض، اكتب الساعة كام.", "When the sun comes in through the window onto the floor, write the hour."),
        WisdomLine("حد ساب مكانه وانت لسه فاكره، والمكان مش فاكره.", "Someone left their place and you still remember them, and the place does not."),
        WisdomLine("الهدوم اللي بتحبها بتبان عليها الأيام، وده مش عيب.", "The clothes you love show the years on them, and that is not a flaw."),
        WisdomLine("اكتب إيه اللي كان نفسك تعمله النهاردة ومحصلش.", "Write what you wanted to do today that did not happen."),
        WisdomLine("لما تيجي تكتب ومفيش حاجة، اكتب إن النهاردة كان عادي.", "When there is nothing to write, write that today was ordinary."),
        WisdomLine("مرة اعتذرت وانت مش مقتنع، وعملت ده عشان تخلص.", "Once you apologised without meaning it, to end it."),
        WisdomLine("الصوت اللي بيصحّيك الصبح، اكتبه بالتفصيل.", "The sound that wakes you in the morning. Write it in detail."),
        WisdomLine("حاجة كنت بتحبها وسبتها، ولسه بتفتكرها بحنية.", "Something you used to love and left, and you still remember it warmly."),
        WisdomLine("في كلام بيتقال في المواصلات ومحدش بيسمعه. اكتبه.", "There are words said on public transport that nobody hears. Write them."),
        WisdomLine("مرة حسّيت إنك في المكان الصح، ومحاولتش تفسر ليه.", "Once you felt you were in the right place, and did not try to explain it."),
        WisdomLine("الحاجة اللي بتعملها عشان ترضي حد، اكتبها.", "The thing you do to please someone. Write it."),
        WisdomLine("أصغر حاجة في أوضتك هي اللي بتحبها أكتر من الكل.", "The smallest thing in your room is the one you love most."),
        WisdomLine("الطبق اللي بتعمله لما تكون زهقان. اكتبه.", "The dish you make when you are fed up. Write it."),
        WisdomLine("اكتب إيه اللي كان نفسك تقوله في المقابلة ومقلتوش.", "Write what you wanted to say in the interview and did not."),
        WisdomLine("حاجة صغيرة عملتها النهاردة وخلّت حد يرتاح. اكتبها.", "Something small you did today that made someone else easier. Write it."),
        WisdomLine("حاجة بتخاف تبدأها لأنها ممكن تنجح، والخوف من النجاح مش عيب.", "Something you are afraid to start because it might work, and that fear is not a flaw."),
        WisdomLine("الريحة اللي بتفكرك بحد. اكتبها.", "The smell that reminds you of someone. Write it."),
        WisdomLine("يوم قعدت فيه لوحدك ومحستش بالوحدة، ومحدش كان محتاج يعرف.", "A day alone that did not feel lonely, and nobody needed to know."),
        WisdomLine("الحاجة اللي بتحس إنك المفروض تعرفها ومش عارفها، اكتبها.", "The thing you feel you should know and do not. Write it."),
        WisdomLine("الشباك اللي بتقعد جنبه كل يوم، اكتب اللي بيبان منه.", "The window you sit by every day. Write what shows through it."),
        WisdomLine("مرة نجحت فيها ومحستش بحاجة، وده مش غريب زي ما بتحس.", "Once you succeeded and felt nothing, and that is not as strange as it feels."),
        WisdomLine("الحاجة اللي بتحصل كل جمعة في بيتكم. اكتبها.", "The thing that happens every Friday at your place. Write it."),
        WisdomLine("اكتب إيه اللي نفسك تغيره في طريقة كلامك.", "Write what you want to change about the way you talk."),
        WisdomLine("الولد اللي بيلعب في الشارع تحت، اكتب الصوت.", "The kid playing in the street below. Write the sound."),
        WisdomLine("حاجة استنيت عليها كتير وطلعت مش زي ما فكرت، وخدت وقت لحد ما فهمت.", "Something you waited a long time for came out different, and it took a while to see."),
        WisdomLine("الكرسي اللي في البلكونة اللي محدش بيقعد عليه. اكتبه.", "The chair on the balcony nobody sits on. Write it."),
        WisdomLine("حاجة بتحس بيها ومش عارف تسميها. اكتب شكلها.", "Something you feel and cannot name. Write what it looks like."),
        WisdomLine("طريق بتحب تمشيه من غير سبب، وهو أقصر طريق مش مهم.", "A road you like walking for no reason, and it is not the short way."),
        WisdomLine("الساعة اللي بتبان فيها الأوضة أوسع. اكتبها.", "The hour when the room looks bigger. Write it."),
        WisdomLine("اكتب إيه اللي كنت خايف تقوله في الأول ومقلتوش لحد.", "Write what you were afraid to say at first and never told anyone."),
        WisdomLine("الأب اللي بيفضل ساكت في العزايم، اكتبه.", "The father who stays quiet at family gatherings. Write him."),
        WisdomLine("مرة عيطت من الضحك، ومحدش فهم ليه.", "Once you cried from laughing, and nobody understood why."),
        WisdomLine("الحاجة اللي بتحس إنها هتخلص قريب، اكتبها وانت لسه فيها.", "The thing you feel is about to end. Write it while it lasts."),
        WisdomLine("حد بيشتغل معاك وبتحبه، ومش هتقوله في الشغل.", "Someone you work with that you like, and you will not say it at work."),
        WisdomLine("السلم اللي بتطلع منه كل يوم، اكتب الدرجة اللي بتتعب عندها.", "The stairs you climb daily. Write the step where you get tired."),
        WisdomLine("مرة قلت لأ ومحستش بذنب، وخدت وقتك بعدها.", "Once you said no and felt no guilt, and it took you a while after."),
        WisdomLine("الحاجة اللي بتحبها في الصيف. اكتبها.", "The thing you love about summer. Write it."),
        WisdomLine("حد بتحبه وبينكم مسافة، والمسافة بقت جزء من العلاقة.", "Someone you love across a distance, and the distance became part of it."),
        WisdomLine("الفلوس اللي صرفتها على حاجة مش مهمة ومبسوط. اكتبها.", "The money you spent on something pointless and were glad about. Write it."),
        WisdomLine("مرة كنت صريح زيادة، وكنت محتاج تكون كده برضه.", "Once you were too blunt, and you needed to be."),
        WisdomLine("حاجة صغيرة بتعملها كل يوم ومحدش شايفها. اكتبها.", "A small thing you do daily that nobody sees. Write it."),
        WisdomLine("اكتب الجملة اللي بتفتكرها من حد مش موجود.", "Write the sentence you remember from someone who is gone."),
        WisdomLine("اللحظة اللي بتحس فيها إن اليوم خلص. اكتبها.", "The moment you feel the day is over. Write it."),
        WisdomLine("الملابس اللي في الدولاب ومش لابسها، اكتب واحدة منها وليه.", "The clothes in the wardrobe you never wear. Write one and why."),
        WisdomLine("حد قالك حاجة غيّرت رأيك، ومش فاكره هو مين.", "Someone said something that changed your mind, and you do not remember who."),
        WisdomLine("الحاجة اللي بتخاف تقولها لحد بتحبه. اكتبها.", "The thing you are afraid to tell someone you love. Write it."),
        WisdomLine("وانت داخل من بره، صوت البيت بيفتح حاجة في صدرك.", "Coming in from outside, the sound of home opens something in your chest."),
        WisdomLine("اكتب إيه اللي كان نفسك حد يعمله لك ومحدش عمله.", "Write what you wish someone had done for you and nobody did."),
        WisdomLine("حاجة كنت فاكرها هتفرق وطلعت مش فارقة. اكتبها.", "Something you thought would matter and did not. Write it."),
        WisdomLine("مرة قعدت مع حد ساكتين ومكانش مكسوف، والسكوت كان مريح.", "Once you sat in silence with someone and it was not awkward, it was restful."),
        WisdomLine("وانت راجع متأخر شفت حاجة في الشارع، والشارع كان فاضي.", "Coming home late you saw something on the street, and the street was empty."),
        WisdomLine("مرة خسرت حد ومحاولتش ترجعه، وده كان قرار وانت مش واخد بالك.", "Once you lost someone and did not try to get them back, and that was a decision you did not notice making."),
        WisdomLine("الحاجة اللي بتحس إنها هتفضل معاك طول العمر. اكتبها.", "The thing you feel will stay with you for life. Write it."),
        WisdomLine("الكلام اللي بتحفظه من غير ما تحاول. اكتبه.", "The words you know by heart without trying. Write them."),
        WisdomLine("مرة حسّيت إنك مش محتاج حد، وده كان إحساس مؤقت.", "Once you felt you needed nobody, and it was temporary."),
        WisdomLine("الأوضة اللي بتحس فيها إنك هادي. اكتبها.", "The room where you feel calm. Write it."),
        WisdomLine("حاجة عملتها وانت خايف، ومحصلش أي حاجة بعدها.", "Something you did scared, and nothing happened after."),
        WisdomLine("حاجة في شكلك بتكسف منها، اكتبها.", "Something about how you look you are embarrassed by. Write it."),
        WisdomLine("مرة كنت لوحدك في مكان مزدحم، والزحمة كانت مريحة.", "Once you were alone in a crowded place, and the crowd was a comfort."),
        WisdomLine("الحاجة اللي بتحس إنها بتاخد منك وقت ومش عارف تسيبها. اكتبها.", "The thing taking your time that you cannot leave. Write it."),
        WisdomLine("حد كان بيخاف عليك من غير ما يقول، وانت عرفت بعدين.", "Someone worried about you without saying, and you found out later."),
        WisdomLine("يوم مكنش فيه حاجة خالص، وانت مبسوط بيه لسبب مش واضح.", "A day with nothing in it, and you were happy with it for an unclear reason."),
        WisdomLine("حاجة بتعملها وانت ماشي في الشارع ومحدش بيلاحظها. اكتبها.", "Something you do while walking that nobody notices. Write it."),
        WisdomLine("مرة قلت الحقيقة وندمت شوية، ولو رجعت هتقولها تاني.", "Once you told the truth and regretted it a little, and you would say it again."),
        WisdomLine("الحاجة اللي بتخليك ترجع البيت بدري. اكتبها.", "The thing that makes you go home early. Write it."),
        WisdomLine("في طريقة كلام الناس عندكم حاجة بتحبها، ومش هتعرف تشرحها لحد من بره.", "There is something you love in how people around you talk, and you cannot explain it to an outsider."),
        WisdomLine("اكتب إيه اللي كان نفسك تعمله قبل ما تكبر.", "Write what you wanted to do before you grew up."),
        WisdomLine("حاجة كنت بتحبها وانت صغير ونسيتها. اكتبها.", "Something you loved as a kid that you forgot. Write it."),
        WisdomLine("حد سندك ومقلتوش شكراً، وهو مش مستني.", "Someone backed you and you never thanked them, and they are not waiting for it."),
        WisdomLine("الحاجة اللي بتخليك تفتكر إن النهاردة مش زي امبارح. اكتبها.", "The thing that makes today unlike yesterday. Write it."),
        WisdomLine("مرة عرفت فيها إنك اتغيرت، ومحصلش حاجة عشان تعرف.", "Once you realised you had changed, and nothing happened to make you realise."),
        WisdomLine("الحاجة اللي بتخاف تفقدها في البيت. اكتبها.", "The thing at home you are afraid to lose. Write it."),
        WisdomLine("حد بيسألك أسئلة بتحب تجاوب عليها، وبتستنى السؤال الجاي.", "Someone asks questions you like answering, and you wait for the next one."),
        WisdomLine("مرة كنت محتاج حد يسمعك ومحدش سمع، وده علّمك تسمع نفسك.", "Once you needed to be heard and nobody listened, and it taught you to listen to yourself."),
        WisdomLine("الحاجة اللي بتعملها وانت مستني. اكتبها.", "The thing you do while waiting. Write it."),
        WisdomLine("مرة حسّيت إنك رجعت طفل، ومحستش بالخجل.", "Once you felt like a child again, and felt no shame."),
        WisdomLine("في العيلة حاجة بتحصل ومحدش بيتكلم عنها، وكلهم عارفينها.", "Something in the family happens and nobody talks about it, and everyone knows."),
        WisdomLine("النهاردة الصبح، مكنسة الجيران كانت بداية يوم حد.", "This morning the neighbour's vacuum was the start of someone's day."),
        WisdomLine("في الطابور في الفرن، حد حكى حكاية وانت سمعتها كلها.", "In the bakery queue someone told a story and you heard all of it."),
        WisdomLine("آخر الشهر دفعت الفاتورة، وانت عارف إن حاجة اتغيرت فيك.", "At the end of the month you paid the bill, knowing something in you had changed."),
        WisdomLine("وشوش كتير شافتها مراية الأسانسير النهاردة، ومنهم وشك.", "A lot of faces in the lift mirror today, yours among them."),
        WisdomLine("حد سلم عليك وانت مش فاكره، وابتسمت له برضه.", "Someone greeted you and you did not remember them, and you smiled anyway."),
        WisdomLine("بقالك فترة بتحمل شنطة تقيلة من غير سبب واضح.", "For a while now you carry a heavy bag for no clear reason."),
        WisdomLine("في الأوتوبيس حد نايم وانت حاسس إنك مسؤول عنه.", "On the bus someone sleeps and you feel responsible for them."),
        WisdomLine("شربت الشاي في كوباية بلاستيك وانت واقف، وده كان كفاية.", "You drank tea from a plastic cup standing up, and that was enough."),
        WisdomLine("الشغل النهاردة كان كتير ومحدش شاف. اكتبه.", "Today's work was a lot and nobody saw it. Write it."),
        WisdomLine("أول لقب اتقالك في الشغل، افتكره.", "Your first title at work. Remember it."),
        WisdomLine("سألوك سؤال في العيلة، وانت غيّرت الموضوع بسرعة.", "They asked you a question at the family gathering and you changed the subject fast."),
        WisdomLine("الغدا كان حلو النهاردة ومحدش قال حاجة.", "Lunch was good today and nobody said anything."),
        WisdomLine("حد وعدك بحاجة ونسي، وانت لسه مستني.", "Someone promised you something and forgot, and you are still waiting."),
        WisdomLine("فلوس كنت هتصرفها وحوشتها، اكتب إحساسك.", "Money you were about to spend and saved instead. Write the feeling."),
        WisdomLine("في العزايم بتقعد في مكان واحد وبتبص على الباب.", "At family gatherings you sit in one spot and watch the door."),
        WisdomLine("حد ضحك على نكتة قديمة وانت ضحكت عشانه.", "Someone laughed at an old joke and you laughed for them."),
        WisdomLine("أغنية سمعتها في التاكسي ومش عارف اسمها.", "A song you heard in a taxi and cannot name."),
        WisdomLine("شبشب بتحبه وبيتكسر شوية كل سنة.", "Slippers you love, falling apart a little every year."),
        WisdomLine("أول مرة تلاحظ المطر على التكييف، سجلها.", "Rain on the air conditioner, noticed for the first time. Note it."),
        WisdomLine("بينك وبين حد حاجة اتغيرت من غير كلام.", "Between you and someone, something changed without words."),
        WisdomLine("مشوار بتروحه مشي وانت بتحسب حاجة.", "A walk you take while calculating something."),
        WisdomLine("في الشغل حد أخد الفضل، وانت سكتت.", "At work someone took the credit and you stayed quiet."),
        WisdomLine("تالت قهوة النهاردة، اكتب ليه.", "Third coffee today. Write why."),
        WisdomLine("بياع الخضار عارف اسمك من زمان.", "Your vegetable seller has known your name for years."),
        WisdomLine("الواتس اب فيه رسالة قديمة لسه مفتوحاها.", "In WhatsApp there is an old message you still keep open."),
        WisdomLine("حد من العيلة بيسأل عليك كل عيد، ومبتعرفش ترد.", "A relative asks about you every holiday and you never know what to say."),
        WisdomLine("صورة في تليفونك ومحدش شافها.", "A photo on your phone nobody has seen."),
        WisdomLine("أول مرة عملت حاجة لوحدك من غير مساعدة، افتكرها.", "Your first time doing something alone with no help. Remember it."),
        WisdomLine("كلام قلته في العيد وانت مش قصده.", "Words you said at the holiday without meaning them."),
        WisdomLine("حد قالك إنك اتغيرت، وانت مش متأكد.", "Someone said you had changed, and you are not sure."),
        WisdomLine("هدية اشتريتها ومحدش استلمها.", "A gift you bought and nobody received."),
        WisdomLine("بلكونة بتحط فيها حاجات ومش بتقعد فيها.", "A balcony where you store things and never sit."),
        WisdomLine("حد بيسلم عليك من بعيد ومش بتعرف تكمل.", "Someone waves from a distance and you do not know how to continue."),
        WisdomLine("يوم مكنش فيه نت، وانت ارتحت.", "A day with no internet, and you felt relief."),
        WisdomLine("الكلب اللي بينبح كل ليلة في نفس الوقت.", "Every night a dog barks at the same time."),
        WisdomLine("في المستشفى بتشوف وشوش وتخاف تسأل.", "In a hospital you see faces and are afraid to ask."),
        WisdomLine("فرح اتعزمت عليه ومروحتش.", "A wedding you were invited to and did not attend."),
        WisdomLine("كلام بيتقال في التليفون بعد السلام.", "Words said on the phone after the greeting."),
        WisdomLine("حد كان بيصعب عليك وبقى سهل.", "Something used to be hard on you and became easy."),
        WisdomLine("حد شكرك على حاجة نسيتها.", "Someone thanked you for something you forgot."),
        WisdomLine("شغل بتعمله بسرعة وبتخاف يبان.", "Work you do fast and are afraid will show."),
        WisdomLine("عدة في المطبخ ومحدش بيستخدمها.", "A kitchen tool nobody uses."),
        WisdomLine("أول مرتب خدته، اكتب أول حاجة اشتريتها.", "Your first salary. Write the first thing you bought."),
        WisdomLine("حد بيبعت لك رسايل طويلة ومبتقراهاش.", "Someone sends you long messages and you do not read them."),
        WisdomLine("القعدة على السطوح آخر النهار.", "Sitting on the roof at the end of the day."),
        WisdomLine("كلام بتحضّره في دماغك للمقابلة.", "Words you rehearse for the interview."),
        WisdomLine("حد نسيك في وسط الزحمة وانت كنت واقف.", "Someone forgot you in the crowd while you were standing there."),
        WisdomLine("الشتا اللي بيخلي الناس تقرب من بعض.", "Winter that makes people move closer together."),
        WisdomLine("غلط عملته وعرفته بعدين.", "A mistake you made and only learned about later."),
        WisdomLine("حد بيسألك نصيحة ومش بياخدها.", "Someone asks your advice and does not take it."),
        WisdomLine("الساعة اللي بتبص فيها على التليفون من غير سبب.", "The hour you check your phone for no reason."),
        WisdomLine("الكرسي اللي في المستشفى اللي بتبقى قاعدة عليه ساعات.", "The hospital chair you sit in for hours."),
        WisdomLine("حد قال عليك كلمة حلوة وانت مش مصدق.", "Someone said something kind and you did not believe it."),
        WisdomLine("الأوضة اللي بتقفل بابها عشان تتنفس.", "The room you close the door on to breathe."),
        WisdomLine("الكلام اللي بيتقال في التاكسي ومبيتكررش.", "What is said in a taxi and never repeated."),
        WisdomLine("حد من زمان لسه فاكر تفصيلة عنك.", "Someone from long ago still remembers a detail about you."),
        WisdomLine("الحاجة اللي بتشتريها كل أسبوع من نفس المكان.", "The thing you buy every week from the same place."),
        WisdomLine("أول يوم في شغل جديد، اكتب اللي محتاجه في المرة الجاية.", "A first day at a new job. Write what you need next time."),
        WisdomLine("حد بيسألك عن أخبارك وانت بتحكي نصها.", "Someone asks your news and you tell half of it."),
        WisdomLine("الحاجة اللي بتفكر فيها وانت في الحمام.", "The thing you think about in the bathroom."),
        WisdomLine("الكلمة اللي قلتها لأخوك وسكت عليها.", "The word you said to your sibling that they let pass."),
        WisdomLine("الفلوس اللي مش عارف بتتصرف فين.", "The money you cannot account for."),
        WisdomLine("حد بيزعق في الشارع وانت مش عارف ليه.", "Someone shouts in the street and you do not know why."),
        WisdomLine("طلب حاجة لسه بيخضك، ومش عارف تطلبها إزاي.", "Asking for something still scares you, and you do not know how to ask."),
        WisdomLine("الولد اللي بيبيع المناديل في الإشارة.", "The kid selling tissues at the traffic light."),
        WisdomLine("الحاجة اللي بتعملها وانت بتفكر في حاجة تانية.", "The thing you do while thinking about something else."),
        WisdomLine("حد قالك \"انا فاهمك\" وانت عارف إنه مش فاهم.", "Someone said they understand and you know they do not."),
        WisdomLine("فخور بحاجة ومحدش عارف بيها.", "Proud of something and nobody knows about it."),
        WisdomLine("الحد اللي بين الشغل والبيت في الطريق.", "The border between work and home, on the road."),
        WisdomLine("حاجة كنت متأكد إنها هتحصل ومحصلتش.", "Something you were certain would happen and did not."),
        WisdomLine("حد بيسأل عليك وانت مش عايز ترد.", "Someone checks on you and you do not want to answer."),
        WisdomLine("الحاجة اللي بتعملها لما تكون لوحدك في البيت.", "The thing you do when you are alone at home."),
        WisdomLine("الكلام اللي بتحتاجه من نفسك ومش بتقوله.", "The words you need from yourself and do not say."),
        WisdomLine("حد بيسيب لك مكان في القعدة.", "Someone saves you a seat."),
        WisdomLine("حاجة بتخليك تسكت في وسط كلامك.", "Something makes you go quiet mid-sentence."),
        WisdomLine("الهدوم اللي بتحطها في شنطة ومبتلبسهاش.", "The clothes you pack and never wear."),
        WisdomLine("حد بيتصل بيك وانت بتشوف الرنة ومبتردش.", "Someone calls and you watch it ring without answering."),
        WisdomLine("باب بيفتح بسرعة، وإيدك بتبقى أسرع.", "A door that opens fast, and your hand gets there first."),
        WisdomLine("الشغل اللي بتعمله وانت مش مقتنع بيه.", "The work you do without believing in it."),
        WisdomLine("حد بيسألك \"انتَ مين؟\" وانت بتحاول تشرح.", "Someone asks who you are and you try to explain."),
        WisdomLine("طريق بتلفه وتيجي من ناحية تانية من غير سبب.", "A road you go around and come from the other side for no reason."),
        WisdomLine("الكلام اللي بتحفظه عشان تقوله في يوم.", "The words you keep memorised for one day."),
        WisdomLine("حد بياخد رأيك وبيعمله.", "Someone takes your opinion and acts on it."),
        WisdomLine("حاجة المفروض تكون مبسوط بيها وانت مش مبسوط.", "Something you should be happy about and are not."),
        WisdomLine("المكالمة اللي قفلتها بسرعة وندمت.", "The call you ended quickly and regretted."),
        WisdomLine("حاجة بتخليك تحس إن البيت كبير.", "Something makes the flat feel big."),
        WisdomLine("حد بيقولك \"خد وقتك\" وانت واخد وقت أكتر من اللازم.", "Someone says take your time and you take too much of it."),
        WisdomLine("الكلام اللي بيتقال وانت بتستنى الأسانسير.", "What is said while waiting for the lift."),
        WisdomLine("الحاجة اللي بتعملها عشان متبانش وحش.", "The thing you do so you do not look bad."),
        WisdomLine("حد بيسألك عن حاجة وانت بتكذب نص كذبة.", "Someone asks and you tell half a lie."),
        WisdomLine("حاجة بتفكر فيها وانت بتصلي.", "Something you think about while praying."),
        WisdomLine("الشغل اللي بتحبه ومحدش عارف إنك بتحبه.", "The work you love and nobody knows you love it."),
        WisdomLine("رسالة بتوصل ومحدش بيرجع بعدها.", "A message arrives and nobody comes back after it."),
        WisdomLine("حاجة بتخليك تبص على الساعة كل شوية.", "Something makes you check the clock every few minutes."),
        WisdomLine("الكلام اللي بتقوله لولدك أو لأخوك الصغير.", "The words you say to your kid or younger sibling."),
        WisdomLine("حد بيسألك عن ماضيك وانت بتختصر.", "Someone asks about your past and you summarise."),
        WisdomLine("حاجة بتخليك تفتح النور وانت داخل.", "Something makes you turn the light on as you enter."),
        WisdomLine("شغل بتعمله وانت بتفكر تسيبه.", "Work you do while thinking of leaving it."),
        WisdomLine("حد بيقولك \"انتَ زي أبوك\" وانت مش عارف تزعل ولا تفرح.", "Someone says you are like your father and you cannot tell if it is a compliment."),
        WisdomLine("حاجة بتخليك تقفل التليفون في وش حد.", "Something makes you end a call on someone."),
        WisdomLine("الكلام اللي بيتقال في العيلة بعد ما حد يمشي.", "What the family says after someone leaves."),
        WisdomLine("سؤال عن الفلوس، وانت بتغير الموضوع.", "A question about money, and you change the subject."),
        WisdomLine("حاجة بتعملها كل خميس.", "The thing you do every Thursday."),
        WisdomLine("حد بيفتكر تفاصيلك وانت بتفتكر اسمه بالعافية.", "Someone remembers your details and you barely remember their name."),
        WisdomLine("الكلام اللي بتحتاجه وانت راجع من الشغل.", "The words you need on the way home from work."),
        WisdomLine("حاجة بتخليك تحس إنك مش هنا.", "Something makes you feel you are not here."),
        WisdomLine("حد بيسألك \"بتعمل إيه في حياتك؟\" وانت بتفكر.", "Someone asks what you do with your life and you think about it."),
        WisdomLine("الشغل اللي بتعمله وانت بتستنى رد حد.", "The work you do while waiting for someone's answer."),
        WisdomLine("دلوقتي، وانت بتفتح الدفتر، فيه حاجة جابتك.", "Right now, opening the notebook, something brought you here."),
        WisdomLine("حد بيقولك سر ومبيطلبش منك تحفظه.", "Someone tells you a secret and does not ask you to keep it."),
        WisdomLine("الكلام اللي بيتقال في المشاجرة ومبيتنسيش.", "What is said in a fight and does not get forgotten."),
        WisdomLine("الحاجة اللي بتعملها عشان تخبي تعبك.", "The thing you do to hide how tired you are."),
        WisdomLine("حد بيسلم عليك بالسلام اللي بتحبه.", "Someone greets you the way you like to be greeted."),
        WisdomLine("حاجة بتخليك تخرج من البيت بدري.", "Something makes you leave home early."),
        WisdomLine("الشغل اللي بتعمله ومحدش شايفه غيرك.", "The work only you can see."),
        WisdomLine("حد بيسألك \"لسه فاكر؟\" وانت فاكر أكتر منه.", "Someone asks if you still remember, and you remember more than they do."),
        WisdomLine("الكلام اللي بتقوله وانت بتشكر حد.", "The words you use when you thank someone."),
        WisdomLine("بعد ما الكل يمشي، بتفضل قاعد.", "After everyone leaves, you stay sitting."),
        WisdomLine("حد بيسيب الباب مفتوح وراك.", "Someone leaves the door open behind you."),
        WisdomLine("الحاجة اللي بتعملها لما تحس إنك اتأخرت.", "The thing you do when you feel you are late."),
    )

    /** Version 0: the first released kit. Its material is frozen. */
    val kitV0 = WisdomKit(0, curatedV0, openersV0, framesV0)

    /** Version 1: version 0 plus batch 2 of the curated core. */
    val kitV1 = WisdomKit(1, curatedV0 + curatedV1Extra, openersV0, framesV0)

    /** Version 2: version 1 plus batches 3 and 4 of the curated core. */
    val kitV2 = WisdomKit(2, curatedV0 + curatedV1Extra + curatedV2Extra, openersV0, framesV0)

    /** Every released version, oldest first. A new kit is appended here. */
    val kits: List<WisdomKit> = listOf(kitV0, kitV1, kitV2)

    val latest: WisdomKit get() = kits.last()

    /** Every distinct line the latest released bank can produce. */
    val capacity: Long get() = latest.capacity
}
