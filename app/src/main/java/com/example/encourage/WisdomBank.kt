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
        WisdomLine("مفيش فكرة غبية، فيه فكرة مش مكتوبة.", "There are no stupid ideas, only unwritten ones."),
        WisdomLine("اكتب كأنك بتحكي لحبيب، مش كأنك بتقدم عرض.", "Write as if telling a friend, not pitching a room."),
        WisdomLine("لو محتاج تفتكر حاجة، اكتبها بخطك.", "If you need to remember something, write it in your own hand."),
        WisdomLine("اكتب عن المكان اللي انت فيه دلوقتي.", "Write about the place you are in right now."),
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
        WisdomLine("الكتابة بتخلي الوقت يبان كأنه أطول.", "Writing makes the time feel longer."),
        WisdomLine("اكتب عن شخص مش هتشوفه تاني.", "Write about someone you will not see again."),
        WisdomLine("اكتب كل حاجة بتحس بيها، وبعدين اختار أحسن جملة.", "Write everything you feel, then keep the best sentence."),
        WisdomLine("الصفحة اللي كتبتها بسرعة بتبان أصدق.", "The page you wrote fast often reads truest."),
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
        WisdomLine("اكتب الحاجة اللي نفسك تقولها لأول مرة.", "Write the thing you want to say for the first time."),
        WisdomLine("لو حسّيت إنك مش قادر تكمل، اكتب سطر واقف.", "If you cannot carry on, write a line and stop there."),
        WisdomLine("اكتب عن حاجة بتحبها في نفسك.", "Write about something you like in yourself."),
        WisdomLine("اكتب عن يوم هيفضل في دماغك.", "Write about a day that will stay in your head.")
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
        WisdomLine("اكتب عن حد بتحبه وبقالك فترة مشوفتوش.", "Write about someone you love and have not seen in a while."),
        WisdomLine("اكتب الحاجة اللي بتخليك تفضل صاحي.", "Write the thing that keeps you awake."),
        WisdomLine("مش لازم حاجة جديدة، ممكن تكتب نفس الحاجة بشكل تاني.", "You do not have to write something new. Write the same thing differently."),
        WisdomLine("لو حسّيت إنك بتكتب عشان حد، اكتب لنفسك.", "If it feels like you are writing for someone, write for yourself."),
        WisdomLine("اكتب عن المكان اللي نفسك تروحه.", "Write about the place you want to go."),
        WisdomLine("كل صفحة بتبقى ذكرى حتى لو مش مهمة.", "Every page becomes a memory, even the unimportant ones."),
        WisdomLine("اكتب اللي بيحصل في دماغك قبل ما تنام.", "Write what happens in your head before you sleep."),
        WisdomLine("مش مهم حاجة عظيمة، مهم حاجة حقيقية.", "It does not have to be great. It has to be real."),
        WisdomLine("اكتب عن حاجة بتخاف تنساها عن حد بتحبه.", "Write something you are afraid to forget about someone you love."),
        WisdomLine("لو مش عارف تختار، اكتب الاختيارين.", "If you cannot choose, write both choices down."),
        WisdomLine("اكتب عن حاجة صغيرة بتحصل كل جمعة.", "Write about something small that happens every Friday."),
        WisdomLine("اكتب عن يوم نفسك تعيشه تاني.", "Write about a day you want to live again."),
        WisdomLine("لو بتكتب ببطء، البطء ده جزء من الشغل.", "If it is slow, the slowness is part of the work."),
        WisdomLine("اكتب عن حاجة شفتها وانت راكب مواصلات.", "Write about something you saw on the way."),
        WisdomLine("كل حاجة بتفكر فيها محتاجة مكان تحطها فيه.", "Everything you think about needs somewhere to go."),
        WisdomLine("لو مش عارف تبدأ، ابدأ بوصف اللي قدامك.", "If you cannot start, describe what is in front of you."),
        WisdomLine("مش كل فكرة محتاجة حد يقراها.", "Not every idea needs a reader."),
        WisdomLine("لو تعبان، اكتب سطر واحد وارتاح.", "If you are tired, write one line and rest."),
        WisdomLine("كل مرة تكتب فيها بتبني حاجة مش بتتشال.", "Every time you write, you build something that does not get taken away."),
        WisdomLine("اكتب عن حاجة بتشوفها من الشباك.", "Write about something you see from your window."),
        WisdomLine("اكتب عن أول مرة سافرت.", "Write about the first time you travelled."),
        WisdomLine("لو تايه، اكتب اسم المكان اللي انت فيه.", "If you feel lost, write the name of the place you are in."),
        WisdomLine("اكتب عن حد بيتكلم كتير وبتحبه.", "Write about someone who talks a lot and you love them."),
        WisdomLine("مش كل حاجة تبقى مفهومة من أول مرة.", "Not everything has to make sense the first time."),
        WisdomLine("لو مش عارف تكتب عن نفسك، اكتب عن حاجة حواليك.", "If you cannot write about yourself, write about what is around you."),
        WisdomLine("كل صفحة بتعلمك تقرا نفسك.", "Every page teaches you to read yourself."),
        WisdomLine("اكتب عن حد علمك حاجة مهمة.", "Write about someone who taught you something important."),
        WisdomLine("لو بتكتب كتير ومش عارف ليه، ده سبب كفاية.", "If you are writing a lot and do not know why, that is reason enough."),
        WisdomLine("لو مش قادر تكمل، سيب الصفحة مفتوحة.", "If you cannot continue, leave the page open."),
        WisdomLine("اكتب عن مكان بتحبه ومش بتروحه كتير.", "Write about a place you love and rarely visit."),
        WisdomLine("مش مهم عدد السطور، مهم إنك رجعت.", "The number of lines does not matter. Coming back does."),
        WisdomLine("اكتب عن يوم كنت مبسوط من غير سبب.", "Write about a day you were happy for no reason."),
        WisdomLine("لو مش عارف تعبر، اكتب إحساسك بس.", "If you cannot put it into words, write only how it felt."),
        WisdomLine("اكتب عن حاجة بتعملها وانت مبسوط.", "Write about something you do when you are happy."),
        WisdomLine("كل مرة ترجع للدفتر، الدفتر بيرحب بيك.", "Every time you come back, the notebook welcomes you."),
        WisdomLine("اكتب عن حاجة شفتها في التليفزيون وافتكرتها.", "Write about something you saw on TV and remembered."),
        WisdomLine("لو مش عارف تكتب، اكتب اسم اليوم.", "If you cannot write, write the name of the day."),
        WisdomLine("اكتب عن حاجة بتخليك تفتكر حد مش موجود.", "Write about a small thing that reminds you of someone who is gone."),
        WisdomLine("اكتب عن حد بيضحكك دايماً.", "Write about someone who always makes you laugh."),
        WisdomLine("مش لازم تعرف السبب عشان تكتب، اكتب وبعدين شوف.", "You do not need to know why. Write, then look."),
        WisdomLine("اكتب عن الحاجة اللي بتخليك تفتكر إنك كبرت.", "Write what makes you realize you have grown."),
        WisdomLine("لو مش قادر تكمل، اكتب إنك وصلت هنا.", "If you cannot continue, write that you got this far."),
        WisdomLine("اكتب عن حد بتحبه ومش بتقوله.", "Write about someone you love and never say it to."),
        WisdomLine("اكتب عن حاجة بتخاف منها ومش عارف ليه.", "Write about something you fear and cannot explain."),
        WisdomLine("كل صفحة بتبقى دليل إنك كنت هنا.", "Every page is proof that you were here."),
        WisdomLine("اكتب عن حاجة بتخليك تضحك لوحدك.", "Write about something that makes you laugh alone."),
        WisdomLine("اكتب عن يوم بتحب تفتكره.", "Write about a day you like to remember."),
        WisdomLine("اكتب عن الحاجة اللي بتخليك تفتح الدفتر.", "Write what makes you open the notebook."),
        WisdomLine("اكتب عن حد نفسك تقابله.", "Write about someone you want to meet."),
        WisdomLine("اكتب عن حاجة بتعملها كل يوم ومحدش شايفها.", "Write about something you do every day that nobody sees."),
        WisdomLine("اكتب عن الحاجة اللي بتخليك تفضل بتحب الكتابة.", "Write what keeps you loving writing."),
        WisdomLine("اكتب عن حد بيسمعك.", "Write about someone who listens to you."),
        WisdomLine("اكتب عن حاجة بتخليك تحس إن الوقت بيمشي.", "Write about something that makes you feel time moving."),
        WisdomLine("اكتب عن حاجة بتعملها عشان ترتاح.", "Write about something you do to feel better."),
        WisdomLine("اكتب عن يوم كان تعبان وعدّى.", "Write about a hard day that passed."),
        WisdomLine("اكتب عن الحاجة اللي بتخليك تكتب دلوقتي.", "Write what makes you write right now."),
        WisdomLine("اكتب عن حاجة بتعملها وانت مش مركز.", "Write about something you do without concentrating."),
        WisdomLine("اكتب عن يوم ممطر بتحبه.", "Write about a rainy day you like."),
        WisdomLine("اكتب عن أول يوم ليك في المدرسة.", "Write about your first day at school."),
        WisdomLine("اكتب عن حد بتحبه وبيخاف عليك.", "Write about someone who loves you and worries about you."),
        WisdomLine("اكتب عن يوم كنت فيه في مكان جديد.", "Write about a day you were somewhere new."),
        WisdomLine("اكتب عن يوم كنت فيه في مكان بتحبه.", "Write about a day you were in a place you love."),
        WisdomLine("اكتب عن يوم كنت فيه وسط أصحابك.", "Write about a day you were with your friends."),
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
        WisdomLine("اكتب عن حد بيحس بيك من غير ما تتكلم.", "Write about someone who understands you without words."),
        WisdomLine("اكتب عن حاجة شفتها في وش حد.", "Write about something you saw in someone's face."),
        WisdomLine("اكتب عن حاجة نفسك تقولها وانت ماشي.", "Write something you want to say while walking."),
        WisdomLine("اكتب عن حاجة كنت فاكرها صعبة وبقت سهلة.", "Write about something that used to be hard and now is easy."),
        WisdomLine("النهاردة مش محتاج غير إنك تفتح الدفتر.", "Today you need nothing more than opening the notebook."),
        WisdomLine("لو مسحت السطر ده، إيه اللي هيفضل؟", "If you deleted this line, what would be left?"),
        WisdomLine("اكتب جملة واحدة بتفتكرها من امبارح.", "Write one sentence you remember from yesterday."),
        WisdomLine("الشخبطة على الورق شكل من أشكال التفكير.", "Scribbling is one way of thinking."),
        WisdomLine("لو الكلام مش طالع، اكتب السؤال.", "If the words will not come, write the question."),
        WisdomLine("افتح الصفحة واكتب اسم الحاجة اللي مضايقاك.", "Open the page and write the name of what is bothering you."),
        WisdomLine("الحاجة اللي بتقولها لنفسك في المواصلات.", "The thing you tell yourself on the way."),
        WisdomLine("اكتب عن أول حاجة ضحكت عليها النهاردة.", "Write about the first thing that made you laugh today."),
        WisdomLine("لو يومك اتسرق منك، اكتب اللي فاضل منه.", "If the day was taken from you, write what is left of it."),
        WisdomLine("الصفحة المكتوبة بإيد مش مرتبة بتبان أصدق.", "A page written by an untidy hand reads truer."),
        WisdomLine("اكتب عن حاجة حصلت وانت مش مستعد.", "Write about something that happened while you were unprepared."),
        WisdomLine("الدفتر بيشيل الوقت اللي مش عارف تحطه فين.", "The notebook takes the time you have nowhere to put."),
        WisdomLine("اكتب عن حاجة واحدة فهمتها النهاردة.", "Write about one thing you understood today."),
        WisdomLine("اكتب عن حاجة واحدة لسه مش فاهمها.", "Write about one thing you still do not understand."),
        WisdomLine("مش كل حاجة محتاجة جواب، بعضها محتاج يتكتب بس.", "Not everything needs an answer. Some things need writing down."),
        WisdomLine("لو نسيت إيه اللي كنت هتقوله، اكتب إنك نسيت.", "If you forgot what you were going to say, write that you forgot."),
        WisdomLine("الكلام اللي بتقوله لنفسك بالليل بيفضل محتاج صفحة.", "What you tell yourself at night still needs a page."),
        WisdomLine("اكتب عن حاجة عملتها النهاردة وانت مش طايقها.", "Write about something you did today and could not stand."),
        WisdomLine("الصفحة اللي مش عارف تبدأها هي اللي فيها السؤال.", "The page you cannot start is the one holding the question."),
        WisdomLine("اكتب اسم الحاجة اللي بتخاف منها، وبعدين سيبها.", "Write the name of what scares you, then leave it."),
        WisdomLine("لو حد وحش قابلك النهاردة، اكتب اللي كنت عايز ترد بيه.", "If someone was awful to you today, write what you wanted to answer."),
        WisdomLine("اكتب عن حاجة كانت مهمة وبقت عادية.", "Write about something that was important and became ordinary."),
        WisdomLine("الدفتر مش محتاج يبقى فيه كلام حلو عشان يبقى مفيد.", "The notebook needs nothing pretty to be useful."),
        WisdomLine("اكتب عن حاجة بتخليك تفتكر إن النهاردة مختلف.", "Write about what makes today different."),
        WisdomLine("لو قعدت تحكي لحد الحكاية، هيقول إيه؟ اكتبه.", "If you told someone the story, what would you say? Write that."),
        WisdomLine("اكتب عن حاجة نفسك تفتكرها وانت كبير.", "Write something you want to remember when you are old."),
        WisdomLine("الصفحة اللي بتتكسف منها هي اللي فيها الشغل الحقيقي.", "The page you are shy about holds the real work."),
        WisdomLine("لو الكلام مفيش، اكتب وصف اللي حواليك.", "If there are no words, describe what is around you."),
        WisdomLine("اكتب عن حاجة حد قالها وانت لسه فاكرها.", "Write about something someone said that you still remember."),
        WisdomLine("الحاجة اللي بتتكتب بالليل بتقراها بالصبح غير.", "What you write at night reads differently in the morning."),
        WisdomLine("اكتب عن حاجة خدت منك وقت أكتر مما تستاهل.", "Write about something that took more of your time than it deserved."),
        WisdomLine("لو الدفتر ده كان حد، كان هيسألك إيه؟", "If this notebook were a person, what would it ask you?"),
        WisdomLine("اكتب عن حاجة نفسك تشرحها لحد.", "Write something you want to explain to someone."),
        WisdomLine("مفيش صفحة بتتكتب لوحدها، كل واحدة بتحضّر اللي بعدها.", "No page writes itself. Each one sets up the next."),
        WisdomLine("اكتب عن حاجة بتخليك تحس إنك في وسط حاجة أكبر.", "Write about something that makes you feel part of something bigger."),
        WisdomLine("لو مش عارف تفتكر حاجة، افتح صفحة واقعد.", "If you cannot remember anything, open a page and sit."),
        WisdomLine("اكتب عن حاجة شفتها في الطريق وكانت غريبة.", "Write about something you saw on the road that was strange."),
        WisdomLine("اكتب عن حاجة بتخليك تفتكر إن الدنيا فيها كرم.", "Write about something that reminds you the world has generosity in it."),
        WisdomLine("اكتب عن حاجة نفسك متفتحهاش تاني.", "Write something you do not want to open again."),
        WisdomLine("الدفتر مش بيسألك إنت مين.", "The notebook does not ask who you are."),
        WisdomLine("اكتب عن حاجة حسّيت بيها النهاردة ومحصلتش.", "Write about something you felt today that did not happen."),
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
        WisdomLine("اكتب إيه اللي عملته وإنت مش عايز تعمله النهاردة.", "Write what you did today that you did not want to do."),
        WisdomLine("اكتب إيه اللي عملته وإنت مبسوط إنك عملته.", "Write what you did today that you are glad you did."),
        WisdomLine("اكتب حاجة قلتلها النهاردة وندمان عليها.", "Write something you said today that you regret."),
        WisdomLine("اكتب حاجة سمعتها النهاردة ومش هتنساها.", "Write something you heard today that you will not forget."),
        WisdomLine("اكتب حاجة شفتها النهاردة ومش هتقدر توصفها.", "Write something you saw today that you cannot describe."),
        WisdomLine("اكتب إيدك عملت إيه النهاردة.", "Write what your hands did today."),
        WisdomLine("اكتب رجلك ودتك فين النهاردة.", "Write where your feet took you today."),
        WisdomLine("اكتب أول حد كلمته النهاردة.", "Write the first person you spoke to today."),
        WisdomLine("اكتب حد فكرت فيه النهاردة ومكلمتوش.", "Write about someone you thought of today and did not call."),
        WisdomLine("اكتب حد كان لازم تكلمه النهاردة.", "Write about someone you should have called today."),
        WisdomLine("اكتب حاجة كنت هتقولها وانت في المواصلات.", "Write something you were going to say on the way."),
        WisdomLine("اكتب حاجة فكرت فيها وانت بتستحمى.", "Write something you thought of in the shower."),
        WisdomLine("اكتب إيه اللي كان في دماغك وانت بتاكل.", "Write what was on your mind while you ate."),
        WisdomLine("اكتب إيه اللي كان في دماغك قبل ما تنام امبارح.", "Write what was on your mind before you slept last night."),
        WisdomLine("اكتب أول حاجة فتحتها على التليفون الصبح.", "Write the first thing you opened on your phone this morning."),
        WisdomLine("اكتب آخر حاجة قريتها قبل ما تنام.", "Write the last thing you read before sleeping."),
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
        WisdomLine("اكتب عن مرة سكتّ فيها وانت عارف إنك صح.", "Write about a time you stayed quiet knowing you were right."),
        WisdomLine("المرتب خلص بدري الشهر ده. اكتب إيه اللي اتغير.", "The money ran out early this month. Write what changed."),
        WisdomLine("الشارع اللي بتمشي فيه كل يوم، فيه تفصيلة لسه مشفتهاش.", "The street you walk every day has a detail you have not seen yet."),
        WisdomLine("حد افتكرك من غير مناسبة، اكتب ده.", "Someone remembered you for no occasion. Write that down."),
        WisdomLine("الليل بيبقى هادي أكتر بعد ما الناس تنام، والكلام بيطلع أحسن.", "The night gets quieter after everyone sleeps, and the words come out better."),
        WisdomLine("اكتب عن حاجة كنت شايفها عادية وطلعت مهمة.", "Write about something that looked ordinary and turned out to matter."),
        WisdomLine("الأكل اللي عملته لوحدك أول مرة، اكتب طعمه.", "The food you cooked alone for the first time. Write how it tasted."),
        WisdomLine("في ناس بتفضل معاك من غير ما تقول حاجة، اكتب اسم واحد منهم.", "Some people stay with you without saying anything. Write one of their names."),
        WisdomLine("اكتب المكان اللي بتحس فيه إن الوقت بيمشي أسرع.", "Write the place where time moves faster for you."),
        WisdomLine("الرسالة اللي كتبتها ومسحتها، اكتبها هنا بدلها.", "The message you typed and deleted. Write it here instead."),
        WisdomLine("الأوضة بتبان مختلفة لما ترتبها، والنفس بيبقى مختلف.", "A room looks different when you tidy it, and your breathing changes with it."),
        WisdomLine("اكتب عن حاجة صغيرة عملتها وانت متضايق وعدّت اليوم.", "Write about something small you did while upset that got you through the day."),
        WisdomLine("صوت المفتاح في الباب لما حد يرجع البيت. اكتبه.", "The sound of the key when someone comes home. Write it."),
        WisdomLine("اكتب عن مرة حسّيت فيها إنك كبير بجد.", "Write about a time you felt properly grown up."),
        WisdomLine("الحاجة اللي بتأجلها من أسبوع، اكتب إيه اللي مخليها تقيلة.", "The thing you have put off for a week. Write what makes it heavy."),
        WisdomLine("في يوم من الأيام هتفتقد المشوار الطويل ده. اكتبه دلوقتي.", "One day you will miss this long commute. Write it now."),
        WisdomLine("اكتب عن مرة كنت فيها السبب في حد ضحك.", "Write about a time you were the reason someone laughed."),
        WisdomLine("الغرفة اللي فيها الكتب اللي مش قريتها، اكتب كتاب واحد هتبدأه.", "The room with the books you have not read. Write one you will start."),
        WisdomLine("القهوة اللي شربتها بسرعة وانت خارج، اكتبها.", "The coffee you drank too fast on the way out. Write it."),
        WisdomLine("اكتب عن حد كان بيحكي لك حكاية وانت صغير.", "Write about someone who told you stories when you were small."),
        WisdomLine("الموبايل بيفصل والإحساس اللي بعده، اكتبه.", "The phone dies and the feeling after. Write it."),
        WisdomLine("حاجة في البيت مكسورة من شهور ومحدش صلّحها. اكتبها.", "Something in the flat has been broken for months and nobody fixed it. Write it."),
        WisdomLine("اكتب الجملة اللي بتقولها وانت بتواسي حد، وانت نفسك تسمعها.", "Write the sentence you use to comfort someone, the one you wish you heard."),
        WisdomLine("الشمس لما تدخل من الشباك على الأرض، اكتب الساعة كام.", "When the sun comes in through the window onto the floor, write the hour."),
        WisdomLine("اكتب عن حد ساب مكانه وانت لسه فاكره.", "Write about someone who left their place and you still remember them."),
        WisdomLine("الهدوم اللي بتحبها بتبان عليها الأيام، وده مش عيب.", "The clothes you love show the years on them, and that is not a flaw."),
        WisdomLine("اكتب إيه اللي كان نفسك تعمله النهاردة ومحصلش.", "Write what you wanted to do today that did not happen."),
        WisdomLine("لما تيجي تكتب ومفيش حاجة، اكتب إن النهاردة كان عادي.", "When there is nothing to write, write that today was ordinary."),
        WisdomLine("اكتب عن مرة اعتذرت وانت مش مقتنع.", "Write about a time you apologised without meaning it."),
        WisdomLine("الصوت اللي بيصحّيك الصبح، اكتبه بالتفصيل.", "The sound that wakes you in the morning. Write it in detail."),
        WisdomLine("اكتب عن حاجة كنت بتحبها وسبتها.", "Write about something you used to love and left behind."),
        WisdomLine("في كلام بيتقال في المواصلات ومحدش بيسمعه. اكتبه.", "There are words said on public transport that nobody hears. Write them."),
        WisdomLine("اكتب عن مرة حسّيت فيها إنك في المكان الصح.", "Write about a time you felt you were in the right place."),
        WisdomLine("الحاجة اللي بتعملها عشان ترضي حد، اكتبها.", "The thing you do to please someone. Write it."),
        WisdomLine("اكتب عن أصغر حاجة في أوضتك وانت بتحبها.", "Write about the smallest thing in your room that you love."),
        WisdomLine("الطبق اللي بتعمله لما تكون زهقان. اكتبه.", "The dish you make when you are fed up. Write it."),
        WisdomLine("اكتب إيه اللي كان نفسك تقوله في المقابلة ومقلتوش.", "Write what you wanted to say in the interview and did not."),
        WisdomLine("حاجة صغيرة عملتها النهاردة وخلّت حد يرتاح. اكتبها.", "Something small you did today that made someone else easier. Write it."),
        WisdomLine("اكتب عن حاجة بتخاف تبدأها لأنها ممكن تنجح.", "Write about something you are afraid to start because it might work."),
        WisdomLine("الريحة اللي بتفكرك بحد. اكتبها.", "The smell that reminds you of someone. Write it."),
        WisdomLine("اكتب عن يوم قعدت فيه لوحدك ومحستش بالوحدة.", "Write about a day alone that did not feel lonely."),
        WisdomLine("الحاجة اللي بتحس إنك المفروض تعرفها ومش عارفها، اكتبها.", "The thing you feel you should know and do not. Write it."),
        WisdomLine("الشباك اللي بتقعد جنبه كل يوم، اكتب اللي بيبان منه.", "The window you sit by every day. Write what shows through it."),
        WisdomLine("اكتب عن مرة نجحت فيها ومحستش بحاجة.", "Write about a time you succeeded and felt nothing."),
        WisdomLine("الحاجة اللي بتحصل كل جمعة في بيتكم. اكتبها.", "The thing that happens every Friday at your place. Write it."),
        WisdomLine("اكتب إيه اللي نفسك تغيره في طريقة كلامك.", "Write what you want to change about the way you talk."),
        WisdomLine("الولد اللي بيلعب في الشارع تحت، اكتب الصوت.", "The kid playing in the street below. Write the sound."),
        WisdomLine("اكتب عن حاجة استنيت عليها كتير وطلعت مش زي ما فكرت.", "Write about something you waited a long time for that was not what you expected."),
        WisdomLine("الكرسي اللي في البلكونة اللي محدش بيقعد عليه. اكتبه.", "The chair on the balcony nobody sits on. Write it."),
        WisdomLine("حاجة بتحس بيها ومش عارف تسميها. اكتب شكلها.", "Something you feel and cannot name. Write what it looks like."),
        WisdomLine("اكتب عن الطريق اللي بتحب تمشيه من غير سبب.", "Write about the road you like walking for no reason."),
        WisdomLine("الساعة اللي بتبان فيها الأوضة أوسع. اكتبها.", "The hour when the room looks bigger. Write it."),
        WisdomLine("اكتب إيه اللي كنت خايف تقوله في الأول ومقلتوش لحد.", "Write what you were afraid to say at first and never told anyone."),
        WisdomLine("الأب اللي بيفضل ساكت في العزايم، اكتبه.", "The father who stays quiet at family gatherings. Write him."),
        WisdomLine("اكتب عن مرة عيطت من الضحك.", "Write about a time you cried from laughing."),
        WisdomLine("الحاجة اللي بتحس إنها هتخلص قريب، اكتبها وانت لسه فيها.", "The thing you feel is about to end. Write it while it lasts."),
        WisdomLine("اكتب عن حد بيشتغل معاك وبتحبه من غير ما تقوله.", "Write about someone you work with that you like without saying it."),
        WisdomLine("السلم اللي بتطلع منه كل يوم، اكتب الدرجة اللي بتتعب عندها.", "The stairs you climb daily. Write the step where you get tired."),
        WisdomLine("اكتب عن مرة قلت لأ ومحستش بذنب.", "Write about a time you said no and felt no guilt."),
        WisdomLine("الحاجة اللي بتحبها في الصيف. اكتبها.", "The thing you love about summer. Write it."),
        WisdomLine("اكتب عن حد بتحبه وبينكم مسافة.", "Write about someone you love across a distance."),
        WisdomLine("الفلوس اللي صرفتها على حاجة مش مهمة ومبسوط. اكتبها.", "The money you spent on something pointless and were glad about. Write it."),
        WisdomLine("اكتب عن مرة كنت فيها صريح زيادة.", "Write about a time you were too blunt."),
        WisdomLine("حاجة صغيرة بتعملها كل يوم ومحدش شايفها. اكتبها.", "A small thing you do daily that nobody sees. Write it."),
        WisdomLine("اكتب الجملة اللي بتفتكرها من حد مش موجود.", "Write the sentence you remember from someone who is gone."),
        WisdomLine("اللحظة اللي بتحس فيها إن اليوم خلص. اكتبها.", "The moment you feel the day is over. Write it."),
        WisdomLine("الملابس اللي في الدولاب ومش لابسها، اكتب واحدة منها وليه.", "The clothes in the wardrobe you never wear. Write one and why."),
        WisdomLine("اكتب عن مرة حد قالك حاجة غيّرت رأيك.", "Write about a time someone said something that changed your mind."),
        WisdomLine("الحاجة اللي بتخاف تقولها لحد بتحبه. اكتبها.", "The thing you are afraid to tell someone you love. Write it."),
        WisdomLine("اكتب عن صوت البيت وانت داخل من بره.", "Write the sound of home as you come in from outside."),
        WisdomLine("اكتب إيه اللي كان نفسك حد يعمله لك ومحدش عمله.", "Write what you wish someone had done for you and nobody did."),
        WisdomLine("حاجة كنت فاكرها هتفرق وطلعت مش فارقة. اكتبها.", "Something you thought would matter and did not. Write it."),
        WisdomLine("اكتب عن مرة قعدت مع حد ساكتين ومكانش مكسوف.", "Write about a time you sat in silence with someone and it was not awkward."),
        WisdomLine("اكتب عن حاجة شفتها في الشارع وانت راجع متأخر.", "Write about something you saw on the street coming home late."),
        WisdomLine("اكتب عن مرة خسرت حد ومحاولتش ترجعه.", "Write about a time you lost someone and did not try to get them back."),
        WisdomLine("الحاجة اللي بتحس إنها هتفضل معاك طول العمر. اكتبها.", "The thing you feel will stay with you for life. Write it."),
        WisdomLine("الكلام اللي بتحفظه من غير ما تحاول. اكتبه.", "The words you know by heart without trying. Write them."),
        WisdomLine("اكتب عن مرة حسّيت فيها إنك مش محتاج حد.", "Write about a time you felt you needed nobody."),
        WisdomLine("الأوضة اللي بتحس فيها إنك هادي. اكتبها.", "The room where you feel calm. Write it."),
        WisdomLine("اكتب عن حاجة عملتها وانت خايف ومحصلش حاجة.", "Write about something you did scared where nothing bad happened."),
        WisdomLine("حاجة في شكلك بتكسف منها، اكتبها.", "Something about how you look you are embarrassed by. Write it."),
        WisdomLine("اكتب عن مرة كنت فيها لوحدك في مكان مزدحم.", "Write about a time you were alone in a crowded place."),
        WisdomLine("الحاجة اللي بتحس إنها بتاخد منك وقت ومش عارف تسيبها. اكتبها.", "The thing taking your time that you cannot leave. Write it."),
        WisdomLine("اكتب عن حد كان بيخاف عليك من غير ما يقول.", "Write about someone who worried about you without saying it."),
        WisdomLine("اكتب عن يوم مكنش فيه حاجة ومبسوط بيه.", "Write about a day with nothing in it that you were happy with."),
        WisdomLine("حاجة بتعملها وانت ماشي في الشارع ومحدش بيلاحظها. اكتبها.", "Something you do while walking that nobody notices. Write it."),
        WisdomLine("اكتب عن مرة قلت الحقيقة وندمت شوية.", "Write about a time you told the truth and regretted it a little."),
        WisdomLine("الحاجة اللي بتخليك ترجع البيت بدري. اكتبها.", "The thing that makes you go home early. Write it."),
        WisdomLine("اكتب عن حاجة بتحبها في طريقة كلام الناس عندكم.", "Write about something you love in how people around you talk."),
        WisdomLine("اكتب إيه اللي كان نفسك تعمله قبل ما تكبر.", "Write what you wanted to do before you grew up."),
        WisdomLine("حاجة كنت بتحبها وانت صغير ونسيتها. اكتبها.", "Something you loved as a kid that you forgot. Write it."),
        WisdomLine("اكتب عن مرة حد سندك ومقلتوش شكراً.", "Write about a time someone backed you and you never thanked them."),
        WisdomLine("الحاجة اللي بتخليك تفتكر إن النهاردة مش زي امبارح. اكتبها.", "The thing that makes today unlike yesterday. Write it."),
        WisdomLine("اكتب عن مرة عرفت فيها إنك اتغيرت.", "Write about a time you realised you had changed."),
        WisdomLine("الحاجة اللي بتخاف تفقدها في البيت. اكتبها.", "The thing at home you are afraid to lose. Write it."),
        WisdomLine("اكتب عن حد بيسألك أسئلة بتحب تجاوب عليها.", "Write about someone whose questions you like answering."),
        WisdomLine("اكتب عن مرة كنت محتاج حد يسمعك ومحدش سمع.", "Write about a time you needed to be heard and nobody listened."),
        WisdomLine("الحاجة اللي بتعملها وانت مستني. اكتبها.", "The thing you do while waiting. Write it."),
        WisdomLine("اكتب عن مرة حسّيت فيها إنك رجعت طفل.", "Write about a time you felt like a child again."),
        WisdomLine("اكتب عن حاجة بتحصل في العيلة ومحدش بيتكلم عنها.", "Write about something in the family nobody talks about.")
    )

    /** Version 0: the first released kit. Its material is frozen. */
    val kitV0 = WisdomKit(0, curatedV0, openersV0, framesV0)

    /** Version 1: version 0 plus batch 2 of the curated core. */
    val kitV1 = WisdomKit(1, curatedV0 + curatedV1Extra, openersV0, framesV0)

    /** Version 2: version 1 plus batch 3 of the curated core. */
    val kitV2 = WisdomKit(2, curatedV0 + curatedV1Extra + curatedV2Extra, openersV0, framesV0)

    /** Every released version, oldest first. A new kit is appended here. */
    val kits: List<WisdomKit> = listOf(kitV0, kitV1, kitV2)

    val latest: WisdomKit get() = kits.last()

    /** Every distinct line the latest released bank can produce. */
    val capacity: Long get() = latest.capacity
}
