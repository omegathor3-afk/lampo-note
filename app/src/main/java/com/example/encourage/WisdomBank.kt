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
        WisdomLine("اكتب عن حاجة صغيرة جداً، التفاصيل هي اللي بتخليها حقيقية.", "Write about something very small. The details are what make it real."),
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
        WisdomLine("اكتب عن الحاجة اللي بتفكر فيها وانت بتنام.", "Write about the thing you think about when you go to sleep."),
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
        WisdomLine("اكتب عن حاجة بتحبها، ولو مش عارف ليه.", "Write about something you love, even if you do not know why."),
        WisdomLine("لو خلصت النهاردة بسطر، يبقى خلصت.", "If today ends with one line, today is done."),
        WisdomLine("الكتابة بتخلي الحاجة اللي في دماغك قابلة للتصليح.", "Writing makes the thing in your head something you can fix."),
        WisdomLine("مفيش فكرة غبية، فيه فكرة مش مكتوبة.", "There are no stupid ideas, only unwritten ones."),
        WisdomLine("اكتب كأنك بتحكي لحبيب، مش كأنك بتقدم عرض.", "Write as if telling a friend, not pitching a room."),
        WisdomLine("لو محتاج تفتكر حاجة، اكتبها بخطك.", "If you need to remember something, write it in your own hand."),
        WisdomLine("اكتب عن المكان اللي انت فيه دلوقتي.", "Write about the place you are in right now."),
        WisdomLine("الوقت اللي بتقضيه في التخطيط للكتابة بيقل لما تبدأ.", "The time you spend planning to write shrinks once you start."),
        WisdomLine("اكتب الحاجة اللي بتحس إنها واضحة جداً، هي أول حاجة بتتنسي.", "Write the thing that feels obvious. It is the first thing to be forgotten."),
        WisdomLine("خلي الدفتر يجمع الحاجات الصغيرة، هي اللي بتعمل الحكاية.", "Let the notebook collect small things. They make the story."),
        WisdomLine("اكتب وانت زهقان، الزهق بيطلع كلام مش متوقع.", "Write while bored. Boredom produces unexpected words."),
        WisdomLine("لو حد قالك حاجة وحشة، اكتبها واكتب ردك، وبعدين سيبها.", "If someone said something harsh, write it and your answer, then leave it."),
        WisdomLine("اكتب عن أول مرة عملت فيها حاجة لوحدك.", "Write about the first time you did something alone."),
        WisdomLine("الملاحظة الصغيرة النهاردة بتبقى ذكرى بعد سنين.", "A small note today becomes a memory in years."),
        WisdomLine("اكتب كل حاجة، وبعدين اختار.", "Write everything, then choose."),
        WisdomLine("لو مش عارف توقف، اكتب لحد ما تلاقي وقفة.", "If you cannot stop, write until you find a stopping point."),
        WisdomLine("اكتب الجملة اللي بتحاول تقولها من ساعة.", "Write the sentence you have been trying to say for an hour."),
        WisdomLine("الدفتر مش لازم يكون جميل، لازم يكون صادق.", "The notebook does not need to be pretty. It needs to be honest."),
        WisdomLine("اكتب عن حاجة بتحصل كل يوم ومحدش بيلاحظها.", "Write about something that happens daily and nobody notices."),
        WisdomLine("لو حسّيت إنك بتكتب لنفسك، يبقى انت صح.", "If it feels like you are writing for yourself, you are doing it right."),
        WisdomLine("اكتب الحاجة اللي بتخاف تنساها.", "Write the thing you are afraid to forget."),
        WisdomLine("خلي كل ملاحظة ليها عنوان صغير، هيساعدك ترجع لها.", "Give each note a small title. It helps you find it again."),
        WisdomLine("اكتب عن يوم عادي جداً، هتلاقي فيه حاجة مش عادية.", "Write about a completely ordinary day. You will find something in it."),
        WisdomLine("مش محتاج تشرح كل حاجة، سيب بعض الحاجات زي ما هي.", "You do not have to explain everything. Leave some of it alone."),
        WisdomLine("اكتب وانت في الطريق، الأفكار بتيجي وانت بتتحرك.", "Write on the way. Ideas arrive when you are moving."),
        WisdomLine("لو كتبت حاجة وحسّيت إنها غلط، سيبها واكتب غيرها.", "If you wrote something wrong, leave it and write the other thing."),
        WisdomLine("اكتب عن الشخص اللي بتحبه، تفصيلة واحدة بس.", "Write about someone you love. One detail is enough."),
        WisdomLine("الصفحة اللي بتحاول تنساها هي اللي هتفيدك.", "The page you try to forget is the one that will help you."),
        WisdomLine("اكتب عشان تفهم، مش عشان تفهمك الناس.", "Write to understand, not to be understood."),
        WisdomLine("لو مش عارف تكمل، ارجع لآخر جملة عجبتك.", "If you cannot continue, go back to the last sentence you liked."),
        WisdomLine("اكتب عن حاجة كنت خايف منها وحصلت.", "Write about something you feared that happened."),
        WisdomLine("كل مرة تكتب فيها بتدرب دماغك على الترتيب.", "Every time you write, you train your mind to make order."),
        WisdomLine("اكتب الحاجة اللي بتعملها وانت مش واخد بالك.", "Write about what you do without noticing."),
        WisdomLine("لو خلصت صفحة ومش عارف هي حلوة ولا لأ، سيبها لبكرة.", "If you cannot tell whether the page is good, leave it for tomorrow."),
        WisdomLine("اكتب عن الحاجة اللي بتحبها في البيت.", "Write about the thing you love in your home."),
        WisdomLine("الكتابة بتخلي الوقت يبان كأنه أطول.", "Writing makes the time feel longer."),
        WisdomLine("اكتب عن شخص مش هتشوفه تاني.", "Write about someone you will not see again."),
        WisdomLine("لو مش عارف تبدأ، اكتب عنوان وخلاص.", "If you cannot start, just write a title."),
        WisdomLine("اكتب كل حاجة بتحس بيها، وبعدين اختار أحسن جملة.", "Write everything you feel, then keep the best sentence."),
        WisdomLine("الصفحة اللي كتبتها بسرعة بتبان أصدق.", "The page you wrote fast often reads truest."),
        WisdomLine("اكتب عن حاجة صغيرة عملتها وساعدت حد.", "Write about a small thing you did that helped someone."),
        WisdomLine("لو حسّيت إنك تايه، اكتب اللي انت متأكد منه.", "If you feel lost, write what you are sure of."),
        WisdomLine("اكتب الحاجة اللي عايز تعملها الشهر الجاي.", "Write the thing you want to do next month."),
        WisdomLine("مش لازم تكون في مزاج الكتابة عشان تكتب، الكتابة بتيجي بالمزاج.", "You do not need the mood to write. The writing brings the mood."),
        WisdomLine("اكتب عن صوت بتحبه.", "Write about a sound you love."),
        WisdomLine("لو عندك فكرة وعايز تنساها، اكتبها في الدفتر وارتاح.", "If an idea keeps you up, put it in the notebook and rest."),
        WisdomLine("اكتب عن الحاجة اللي خايف تقولها لحد.", "Write the thing you are afraid to tell anyone."),
        WisdomLine("الكتابة بتخلي الحاجة اللي مكسورة قابلة للإصلاح.", "Writing makes a broken thing something you can repair."),
        WisdomLine("اكتب آخر مرة حسّيت فيها بالفخر.", "Write about the last time you felt proud."),
        WisdomLine("لو الدفتر بقى تقيل، خد صفحة واحدة بس.", "If the notebook feels heavy, take one page only."),
        WisdomLine("اكتب عن المكان اللي بتحس فيه بالأمان.", "Write about the place where you feel safe."),
        WisdomLine("اكتب الجملة اللي نفسك تسمعها من نفسك.", "Write the sentence you want to hear from yourself."),
        WisdomLine("كل صفحة بتكتبها بتفتح صفحة تانية.", "Every page you write opens another."),
        WisdomLine("اكتب عن حاجة كنت فاكرها مستحيلة.", "Write about something you thought was impossible."),
        WisdomLine("لو مش عارف تفتكر التفاصيل، اكتب اللي فاكره وكمّل.", "If the details will not come, write what you have and keep going."),
        WisdomLine("اكتب عن يوم تعبان، يمكن تلاقي فيه حاجة حلوة.", "Write about a hard day. You may find something good in it."),
        WisdomLine("اكتب الحاجة اللي بتفكر فيها وانت شايف الشارع.", "Write the thing you think about while watching the street."),
        WisdomLine("من حقك تكتب غلط، المكان ده للتجربة.", "You have the right to get it wrong. This place is for trying."),
        WisdomLine("اكتب عن حاجة عايز تنسى إنها وجعاك.", "Write about something you want to stop hurting."),
        WisdomLine("اكتب ببطء، الحاجة اللي بتتكتب ببطء بتفضل.", "Write slowly. What gets written slowly stays."),
        WisdomLine("اكتب عن الحاجة اللي بتعملك أمل.", "Write about the thing that gives you hope."),
        WisdomLine("لو حسّيت إنك مش عارف تكتب، اكتب سطر عن ده.", "If you feel unable to write, write a line about that."),
        WisdomLine("اكتب كل يوم حاجة واحدة صغيرة، ده كفاية.", "One small thing a day is enough."),
        WisdomLine("اكتب عن حاجة شفتها النهاردة ومحدش شافها.", "Write about something you saw today that nobody else did."),
        WisdomLine("لو خدت قرار صعب، اكتب ليه.", "If you made a hard decision, write down why."),
        WisdomLine("اكتب عن الشخص اللي نفسك تبقى زيه.", "Write about the person you want to be like."),
        WisdomLine("الكتابة بتخلي الحاجة اللي بتخاف منها أصغر.", "Writing makes the thing you fear smaller."),
        WisdomLine("اكتب عن أول مرة كتبت فيها حاجة حبيتها.", "Write about the first time you wrote something you loved."),
        WisdomLine("لو حسّيت إنك بتكتب حاجة مش مهمة، كمّلها.", "If it feels unimportant, finish it anyway."),
        WisdomLine("اكتب عن الحاجة اللي بتخليك ترجع للدفتر.", "Write about what keeps bringing you back to the notebook."),
        WisdomLine("كل مرة تقرا فيها لنفسك بتبان زي حد تاني.", "Every time you read yourself back, you sound like someone else."),
        WisdomLine("اكتب عن الحاجة اللي بتحصل كل صبح.", "Write about the thing that happens every morning."),
        WisdomLine("مش محتاج تبقى مبدع كل يوم، محتاج تبقى موجود.", "You do not have to be brilliant daily. You have to be present."),
        WisdomLine("اكتب عن حاجة صغيرة بتخليك مبسوط.", "Write about a small thing that makes you happy."),
        WisdomLine("لو مش عارف تبدأ الصفحة، اكتب التاريخ وخلاص.", "If you cannot start the page, write the date and nothing else."),
        WisdomLine("اكتب عن الحاجة اللي بتخاف منها في نفسك.", "Write about what you fear in yourself."),
        WisdomLine("اكتب عن يوم من السنة اللي فاتت بالتفصيل.", "Write about one day last year in detail."),
        WisdomLine("لو حسّيت إنك لوحدك، اكتب لحد.", "If you feel alone, write to someone."),
        WisdomLine("اكتب عن الحاجة اللي بتخليك تكمل.", "Write about what keeps you going."),
        WisdomLine("اكتب كل حاجة في صفحة واحدة، وبعدين رتّبها.", "Put everything on one page, then sort it."),
        WisdomLine("اكتب عن حاجة كنت عايز تقولها ومسكت نفسك.", "Write what you held back from saying."),
        WisdomLine("الكتابة مساحة بتتكلم فيها من غير ما حد يقاطعك.", "Writing is a space where nobody interrupts you."),
        WisdomLine("اكتب عن آخر حاجة عملتها بإيدك.", "Write about the last thing you made with your hands."),
        WisdomLine("لو حسّيت إنك مش ملاحق، اكتب اللي قدامك بس.", "If it feels like too much, write only what is in front of you."),
        WisdomLine("اكتب عن حاجة صغيرة بتخاف منها بلا سبب.", "Write about a small fear you have for no reason."),
        WisdomLine("اكتب الجملة اللي بتحس إنها هتتقال في يوم.", "Write the sentence you feel will be said one day."),
        WisdomLine("لو مش عارف تفتكر حاجة حلوة، اكتب حاجة عادية.", "If you cannot remember anything good, write something ordinary."),
        WisdomLine("اكتب عن الشخص اللي علمك حاجة من غير ما يقصد.", "Write about the person who taught you something by accident."),
        WisdomLine("كل صفحة هي نسخة منك في يوم معين.", "Every page is a version of you on one day."),
        WisdomLine("اكتب عن حاجة بتحصل مرة في السنة.", "Write about something that happens once a year."),
        WisdomLine("مش مهم تعرف النهاية وانت بتكتب.", "You do not need to know the ending while you write."),
        WisdomLine("اكتب عن الحاجة اللي بتحبها في الصبح.", "Write about what you love about mornings."),
        WisdomLine("اكتب عن حاجة صغيرة عملتها النهاردة.", "Write about one small thing you did today."),
        WisdomLine("لو حسّيت إنك بتكتب كلام فاضي، ده جزء من الشغل.", "If it feels like nonsense, that is part of the work."),
        WisdomLine("اكتب عن الحاجة اللي بتخليك تفتكر بيتك.", "Write about what makes you think of home."),
        WisdomLine("اكتب كل حاجة على مزاجك، الدفتر مش هيشتكي.", "Write however you like. The notebook will not complain."),
        WisdomLine("اكتب عن حاجة نفسك تعملها ومش لاقي وقت.", "Write about something you want to do and cannot find time for."),
        WisdomLine("لو خلصت سطر، يبقى انت أحسن من امبارح.", "One line means you are further than yesterday."),
        WisdomLine("اكتب عن الحاجة اللي بتخليك تبتسم لوحدك.", "Write about what makes you smile on your own."),
        WisdomLine("اكتب عن حاجة صغيرة خايف تخسرها.", "Write about a small thing you are afraid to lose."),
        WisdomLine("اكتب عن يوم مش هتنساه.", "Write about a day you will not forget."),
        WisdomLine("اكتب عن حاجة صغيرة بتخليك تفتكر إنك بخير.", "Write about a small thing that reminds you that you are fine."),
        WisdomLine("اكتب الحاجة اللي نفسك تقولها لأول مرة.", "Write the thing you want to say for the first time."),
        WisdomLine("لو حسّيت إنك مش قادر تكمل، اكتب سطر واقف.", "If you cannot carry on, write a line and stop there."),
        WisdomLine("اكتب عن حاجة بتحبها في نفسك.", "Write about something you like in yourself."),
        WisdomLine("اكتب عن يوم هيفضل في دماغك.", "Write about a day that will stay in your head."),
        WisdomLine("اكتب عن الحاجة اللي بتخليك تبدأ من جديد.", "Write about what makes you start again.")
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

    /** Version 0: the first released kit. */
    val kitV0 = WisdomKit(0, curatedV0, openersV0, framesV0)

    /** Every released version, oldest first. A new kit is appended here. */
    val kits: List<WisdomKit> = listOf(kitV0)

    val latest: WisdomKit get() = kits.last()

    /** Every distinct line the released bank can produce right now. */
    val capacity: Long get() = kits.sumOf { it.capacity }
}
