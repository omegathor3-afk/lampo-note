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
        WisdomLine("الصفحة الفارغة ليست حكمًا عليك، هي فقط تنتظر أول سطر.", "An empty page is not a verdict on you. It is just waiting for the first line."),
        WisdomLine("لا يلزم أن تبدأ من جديد كل يوم. أكمل من حيث توقفت.", "You do not have to start over every day. Pick up where you stopped."),
        WisdomLine("ما كتبته أمس ما زال موجودًا، حتى لو شعرت أنه قليل.", "What you wrote yesterday is still here, even if it felt small."),
        WisdomLine("خمس دقايق كتابة أحسن من ساعة تفكير في الكتابة.", "Five minutes of writing beats an hour of thinking about writing."),
        WisdomLine("الكلام الذي في ذهنك لا ينتظم إلا عندما تكتبه.", "What is in your head will not settle until you put it down."),
        WisdomLine("إن لم تجد الكلام، فاكتب أنك لا تجده. هذه بداية أيضًا.", "If you cannot find the words, write that you cannot. That is a start too."),
        WisdomLine("لا توجد صفحة تخرج صحيحة من أول مرة. تخرج، ثم تُضبط.", "No page comes out right the first time. It comes out, then it gets fixed."),
        WisdomLine("أصعب سطر هو الأول، والباقي يمشي وحده.", "The first line is the hard one. The rest finds its own way."),
        WisdomLine("ليس كل يوم ستكون في مزاج. اكتب على أي حال، فالمزاج يأتي أثناء العمل.", "Not every day will feel right. Write anyway; the mood catches up while you move."),
        WisdomLine("هذا الدفتر ليس امتحانًا، ولن يمنحك أحد درجة.", "This notebook is not an exam. Nobody is grading it."),
        WisdomLine("إن أردت أن تترك يومًا، فاتركه بلا ذنب، وعد متى شئت.", "If you want to skip a day, skip it without guilt. Come back when you want to."),
        WisdomLine("كل صفحة تكتبها تجعل الصفحة التالية أسهل.", "Every page you write makes the next one easier."),
        WisdomLine("اكتب الشيء السيئ مبكرًا، لتعدّله وأنت ما زلت تتذكره.", "Write the bad version early, while you still remember what you meant."),
        WisdomLine("لا تحتاج أن تنهي الفكرة اليوم، تحتاج فقط أن تبدأها.", "You do not have to finish the idea today. You only have to start it."),
        WisdomLine("ما تكتبه لنفسك ليس أقل من ما تكتبه للناس.", "What you write for yourself is not worth less than what you write for others."),
        WisdomLine("لو قعدت تفكر في العنوان ساعة، اكتب سطر وخلاص، والعنوان هييجي.", "If the title takes an hour, write the line instead. The title will follow."),
        WisdomLine("الملاحظة التي تخاف أن تعود إليها هي التي تحتاج أن تعود إليها.", "The note you are afraid to reopen is the one that needs reopening."),
        WisdomLine("ليست كل فكرة بحاجة أن تكتمل. بعضها يحتاج فقط أن يُكتب.", "Not every idea needs to grow up. Some just need to be written down."),
        WisdomLine("اترك ما تكتبه قليلًا ثم عد إليه، ستراه أفضل مما كنت تظن.", "Leave it a while and come back. You will see it is better than you thought."),
        WisdomLine("الكتابة ليست موهبة تُولد، بل عادة تتكرر.", "Writing is not a talent you are born with. It is a habit you repeat."),
        WisdomLine("اكتب وانت تعبان، أحسن من إنك تستنى يوم تكون فاضي.", "Write while tired. It beats waiting for a day that never empties."),
        WisdomLine("لا يهم أن تتذكر كل شيء، المهم أن تكتب ما تتذكره الآن.", "You do not need to remember everything. Write what you remember now."),
        WisdomLine("ما تحاول تنظيمه في ذهنك ينتظم أول ما يُكتب.", "What you keep sorting in your head settles the moment it is on paper."),
        WisdomLine("اجعل أول سطر بسيطًا، لتقدر أن تكمل.", "Keep the first line simple, so you can keep going."),
        WisdomLine("لن يقرأ هذا أحد غيرك، فاكتب الحقيقة.", "Nobody reads this but you. Write the true version."),
        WisdomLine("إن شعرت أنك تكرر نفسك، فلعل هذا ما تحتاج أن تسمعه.", "If it feels repetitive, maybe it is what you need to hear again."),
        WisdomLine("الجملة التي تخجل منها غالبًا هي الجملة الصحيحة.", "The sentence you are embarrassed by is usually the honest one."),
        WisdomLine("الورق لا يتعب من شكواك.", "Paper does not get tired of your complaining."),
        WisdomLine("كل مرة تعود إلى الدفتر بعد غياب هي عودة، لا بداية من الصفر.", "Every return to the notebook after a gap is a return, not a start from zero."),
        WisdomLine("اكتب قبل أن تفكر إن كان ممكنًا أن تكتب.", "Write before you decide whether you can."),
        WisdomLine("لا يلزم أن تفهم ما تكتبه وأنت تكتبه.", "You do not have to understand it while you write it."),
        WisdomLine("الصفحة التي لا تعجبك تُحسب أيضًا، لا تحذفها.", "A page you do not like still counts. Do not delete it."),
        WisdomLine("إن أنهيت سطرًا واحدًا، فاليوم ليس يومًا ضائعًا.", "One line is enough to keep the day from being lost."),
        WisdomLine("لا تحتاج أن تكون في مكان هادئ، تحتاج أن تقرر أنك تكتب الآن.", "You do not need a quiet place. You need to decide you are writing now."),
        WisdomLine("الفكرة التي تدور في ذهنك لن تتركك حتى تكتبها.", "The idea circling in your head will not leave until you write it."),
        WisdomLine("اكتب كما تتكلم، ثم انظر ما يحتاج إلى تغيير.", "Write the way you talk, then see what needs changing."),
        WisdomLine("المراجعة أسهل من الكتابة، فاكتب أولًا ولا تراجع الآن.", "Editing is easier than writing. Write first, edit later."),
        WisdomLine("ليست كل صفحة بحاجة أن تكون جميلة، بعضها يحتاج فقط أن تكون موجودة.", "Not every page has to be good. Some just have to exist."),
        WisdomLine("لو الكلام كتير في دماغك، اكتب نقطة واحدة بس.", "If there is too much in your head, write one point."),
        WisdomLine("خذ نفسًا، واكتب الجملة التالية.", "Take a breath, then write the next sentence."),
        WisdomLine("المسافة بينك وبين ما تريد كتابته هي سطر واحد.", "The distance between you and what you want to write is one line."),
        WisdomLine("هذا الدفتر ليس للنتائج، بل للطريق.", "This notebook is not for results. It is for the road."),
        WisdomLine("ما كتبته وأنت حزين ما زال يفيدك وأنت سعيد.", "What you wrote while upset still helps you when you are fine."),
        WisdomLine("لا تنتظر أن تكتمل الفكرة لتبدأ كتابتها.", "Do not wait for the idea to be complete before you start."),
        WisdomLine("اكتب كل يوم سطر، والسطور بتجمع لوحدها.", "Write a line a day. The lines add up on their own."),
        WisdomLine("لو نسيت الفكرة، اكتب إنك نسيتها، يمكن ترجع.", "If you forgot the idea, write that you forgot it. It may come back."),
        WisdomLine("ليس عيبًا أن تقرأ ما كتبته وتغيّره. هذا عمل، لا ضعف.", "Rereading and changing your work is the job, not a weakness."),
        WisdomLine("الصفحة التي فيها شخبطة ما زالت صفحة كُتبت.", "A page with scribbles on it is still a page you wrote."),
        WisdomLine("ابدأ من المنتصف، لا يلزم من البداية.", "Start in the middle. You do not have to begin at the beginning."),
        WisdomLine("لا أحد يتابعك، فخذ راحتك في أول نسخة.", "Nobody is watching. Take your time on the first version."),
        WisdomLine("اكتب الشيء الذي لا تريد أن تقوله لأحد، هذا ما يُقال في الدفتر.", "Write the thing you would not say out loud. That is what the notebook is for."),
        WisdomLine("كل فكرة تحاول أن تمسكها تفلت، إلا التي تكتبها.", "Every idea you try to hold slips, except the one you write."),
        WisdomLine("اليوم سطر، وغدًا سطران، والعمل يمضي.", "One line today, two tomorrow. That is how it moves."),
        WisdomLine("إن لم تعرف كيف تبدأ، فاكتب عن أنك لا تعرف كيف تبدأ.", "If you cannot start, write about not being able to start."),
        WisdomLine("لا تقارن صفحتك بصفحة غيرك، فأنت لا ترى ما وراءها.", "Do not compare your page to someone else's. You cannot see behind theirs."),
        WisdomLine("ما يوقفك غالبًا ليس الكتابة، بل ما تقوله لنفسك قبلها.", "What stops you is rarely the writing. It is what you tell yourself first."),
        WisdomLine("اكتب أولًا، ثم قرر إن كان هذا يستحق أن يقرأه أحد.", "Write first. Decide later whether anyone should read it."),
        WisdomLine("إن شعرت أنك لا تتقدم، فانظر إلى ما كتبته الشهر الماضي.", "If you feel stuck, read what you wrote last month."),
        WisdomLine("الكتابة توضح الشيء وأنت تكتبه، لا قبله.", "Writing clarifies the thing while you do it, not before."),
        WisdomLine("لا تحتاج أن تجد الكلمة الصحيحة، تحتاج أن تكتب أي كلمة وتكمل.", "You do not need the right word. You need any word, and to keep going."),
        WisdomLine("الملاحظة التي كتبتها في دقيقة قد تفتح لك عمل يوم كامل.", "A note written in a minute can open a full day of work."),
        WisdomLine("الصفحة الفارغة ليست عدوك، هي المكان الذي ستضع فيه عملك.", "The empty page is not your enemy. It is where the work goes."),
        WisdomLine("لا تنتظر الإلهام، فهو يأتي وأنت تعمل.", "Do not wait for inspiration. It shows up while you work."),
        WisdomLine("كل ما كتبته يبني على ما قبله، حتى لو لم ترَ ذلك الآن.", "Everything you wrote builds on what came before, even if you cannot see it yet."),
        WisdomLine("اكتب الجملة التي تخاف منها، ثم أكمل عاديًا.", "Write the sentence you are scared of, then carry on as normal."),
        WisdomLine("الترتيب يأتي بعد الكتابة، لا قبلها.", "Order comes after writing, not before it."),
        WisdomLine("إن لم تعرف كيف تحكي الحكاية، فاحكها لنفسك أولًا.", "If you cannot tell the story, tell it to yourself first."),
        WisdomLine("السطر الذي تحذفه بلا سبب هو غالبًا ما يحتاج أن تتركه.", "The line you cut for no reason is often the one to keep."),
        WisdomLine("ليس كل يوم يجب أن تكتب شيئًا مهمًا، لكن يجب أن تكتب.", "Not every day needs something important. Every day needs something."),
        WisdomLine("الوقت الذي تقضيه في التفكير في الكتابة ليس وقت كتابة، لكنه بداية.", "Time spent thinking about writing is not writing, but it is a start."),
        WisdomLine("إن شعرت أنك تتعثر، فمعناه أنك تحاول.", "If it feels like you are flailing, that means you are trying."),
        WisdomLine("اجعل الدفتر مكانًا آمنًا، لا مكانًا للحكم.", "Keep the notebook a safe place, not a courtroom."),
        WisdomLine("اكتب الشيء قبل أن تنساه، لا قبل أن تفهمه.", "Write it down before you forget it, not before you understand it."),
        WisdomLine("أي شيء تفكر فيه كثيرًا يحتاج أن يُكتب لترتاح.", "Anything you think about too much needs to be written down so you can rest."),
        WisdomLine("ما تحاول أن تنساه هو ما يعود في أول سطر.", "What you try to forget is what comes back in the first line."),
        WisdomLine("اكتب وأنت غير متأكد، فهذا أنقى من ألا تكتب أبدًا.", "Write while unsure. That is cleaner than not writing at all."),
        WisdomLine("إن أنهيت الصفحة ولم تعجبك، فقد فعلت شيئًا اليوم.", "If the page is done and you do not like it, you still did something today."),
        WisdomLine("كل مرة تكتب فيها بتعرف نفسك أحسن.", "Every time you write, you know yourself a little better."),
        WisdomLine("لا يلزم أن تشرح، اترك الشيء كما هو وامضِ.", "You do not have to explain. Leave it as it is and move on."),
        WisdomLine("الصبر على صفحة سيئة هو ما يأتي بصفحة جميلة.", "Putting up with a bad page is what brings a good one."),
        WisdomLine("اكتب على مزاجك، بس اكتب.", "Write however you feel like writing, but write."),
        WisdomLine("ما تحبه في الكتابة يظهر حين تكتب شيئًا غير مهم.", "What you love about writing shows up when you write something that does not matter."),
        WisdomLine("لا تنتظر أن يقول لك أحد اكتب، فالدفتر لا يحتاج إذنًا.", "Do not wait for permission to write. The notebook does not need any."),
        WisdomLine("إن كانت الحكاية طويلة، فاكتب الجزء الذي تتذكره منها.", "If the story is long, write the part you remember."),
        WisdomLine("اترك مسافة بين السطور، لتقدر أن تعود وتعدّل.", "Leave space between the lines so you can come back and change them."),
        WisdomLine("ليست كل ملاحظة بحاجة أن تكتمل، بعضها يكون بداية.", "Not every note has to be complete. Some are just beginnings."),
        WisdomLine("اكتب بما لديك، لا بما تتمناه.", "Write with what you have, not with what you wish you had."),
        WisdomLine("إن شعرت أنك تكتب كثيرًا ولا نتيجة، فانظر إلى أول صفحة.", "If it feels like a lot of writing with no result, look at the first page."),
        WisdomLine("كل مرة تقرأ فيها عملك القديم، ستجد شيئًا جديدًا.", "Every time you read old work, you find something new."),
        WisdomLine("اكتب لتتذكر، لا لكي يتذكرك أحد.", "Write so you remember, not so someone remembers you."),
        WisdomLine("الدفتر يحمل ما لا تعرف كيف تحمله.", "The notebook carries what you cannot."),
        WisdomLine("إن لم تعرف كيف تختار بين فكرتين، فاكتبهما معًا وامضِ.", "If you cannot choose between two ideas, write both and move on."),
        WisdomLine("الجملة القصيرة بتوصل أسرع من الطويلة.", "A short sentence lands faster than a long one."),
        WisdomLine("لا تحاول أن تكتب مثل غيرك، فلن تعرف.", "Do not try to write like someone else. You will not manage it, and it is not the job."),
        WisdomLine("اكتب الشيء الذي تفعله كل يوم، ستجد فيه حكاية.", "Write the thing you do every day. There is a story in it."),
        WisdomLine("اترك الفكرة تبرد قليلًا قبل أن تحكم عليها.", "Let the idea cool before you judge it."),
        WisdomLine("إن نسيت أن تكتب يومًا، فاليوم يوم جديد.", "If you missed a day, today is a new day."),
        WisdomLine("الشيء الصغير هو الذي فيه التفاصيل، وهو الذي يبقى.", "The small thing is the one with details in it, and the one that stays."),
        WisdomLine("لا تحتاج أن تكون في حالة مزاجية معينة، تحتاج أن تبدأ.", "You do not need a particular mood. You need to begin."),
        WisdomLine("ما تكتبه في الدفتر أصدق مما تقوله.", "What goes in the notebook is more honest than what you say out loud."),
        WisdomLine("اجعل الكتابة عادة قبل أن تجعلها مشروعًا.", "Make writing a habit before you make it a project."),
        WisdomLine("الصفحة التي تخاف أن تبدأها هي التي فيها العمل.", "The page you are afraid to start is the one with the work in it."),
        WisdomLine("اكتب وانت ماشي، وانت في المواصلات، وانت مستني.", "Write while walking, on the bus, while you wait."),
        WisdomLine("إن لم تجد وقتًا، فخذ دقيقتين من وقت شيء آخر.", "If there is no time, take two minutes from something else."),
        WisdomLine("لا يضيع منك شيء حين تكتبه.", "Nothing gets lost once you write it down."),
        WisdomLine("اكتب السؤال بدل ما تدور على الجواب.", "Write the question instead of hunting for the answer."),
        WisdomLine("الملاحظة التي ليست مفهومة اليوم ستتضح بعد شهر.", "A note that makes no sense today will make sense in a month."),
        WisdomLine("إن شعرت أنك تدور في المكان نفسه، فاكتب ما تدور حوله.", "If you feel like you are going in circles, write what you are circling."),
        WisdomLine("اكتب أولًا لنفسك، ثم فكر إن كان غيرك يحتاج أن يقرأه.", "Write for yourself first. Then think about whether anyone else needs it."),
        WisdomLine("الكتابة تُريك ما لا تريد أن تراه، وهذا ما يجعلها مفيدة.", "Writing shows you what you do not want to see, which is what makes it useful."),
        WisdomLine("ليس كل يوم ستشعر أنك تتقدم، لكن كل يوم تكتب فيه يفرق.", "Not every day will feel like progress, but every day you write counts."),
        WisdomLine("إن شعرت أن الكلام لا يخرج، فاكتب شيئًا عاديًا جدًا وأكمل.", "If the words will not come, write something ordinary and keep going."),
        WisdomLine("اجعل الدفتر معك دائمًا، فالفكرة لا تنتظر.", "Keep the notebook with you. Ideas do not wait."),
        WisdomLine("اكتب الجملة كما جاءت في ذهنك، لا تصلحها وأنت تكتب.", "Write the sentence as it came. Do not fix it while you write."),
        WisdomLine("ما تفعله كل يوم أهم مما تفعله مرة.", "What you do daily matters more than what you do once."),
        WisdomLine("إن أخذت وقتًا طويلًا في شيء صغير، فلعل الشيء ليس صغيرًا.", "If something small is taking a long time, maybe it is not small."),
        WisdomLine("اكتب كأنك تشرح لشخص تحبه.", "Write as if you are explaining it to someone you like."),
        WisdomLine("كل صفحة تعلمك شيئًا عن طريقة تفكيرك.", "Every page teaches you something about how you think."),
        WisdomLine("لا يلزم أن تبدأ من أول الحكاية، ابدأ من الشيء الذي لا تقدر أن تنساه.", "You do not have to start with the story. Start with the thing you cannot forget."),
        WisdomLine("اكتب ما حدث بالضبط، فالتفاصيل تحمي الذكرى.", "Write exactly what happened. The details protect the memory."),
        WisdomLine("إن أردت أن تكتب شيئًا جديدًا، فاقرأ آخر شيء كتبته.", "If you want to write something new, read the last thing you wrote."),
        WisdomLine("الدفتر لا يحتاج أن يكون مرتبًا ليكون مفيدًا.", "The notebook does not have to be tidy to be useful."),
        WisdomLine("اكتب ما تشعر به قبل أن تحاول أن تفهمه.", "Write what you feel before you try to understand it."),
        WisdomLine("إن لم تكن الكلمة موجودة، فاترك مكانها وأكمل.", "If the word is not there, leave a gap and keep going."),
        WisdomLine("الفكرة التي تنتظرك وأنت تنام هي التي تحتاج سطرًا.", "The thought that waits for you at bedtime is the one that needs a line."),
        WisdomLine("لا يهم أن تكتب جميلًا، المهم أن تكتب صحيحًا.", "It does not matter if it is beautiful. It matters if it is true."),
        WisdomLine("كل مرة تحاول فيها، حتى لو لم تكمل، تتعلم شيئًا.", "Every attempt teaches you something, even the ones you did not finish."),
        WisdomLine("اكتب لنفسك ما تتمنى أن تسمعه من غيرك.", "Write yourself what you wish someone else would say."),
        WisdomLine("الصفحة التي كتبتها في يوم صعب تبقى أهم صفحة.", "The page you wrote on a hard day stays the most important one."),
        WisdomLine("إن لم تعرف من أين تبدأ، فابدأ من آخر شيء حدث.", "If you do not know where to start, start from the last thing that happened."),
        WisdomLine("اكتب الشيء الذي يوقفك، فقد تجد الحل في وسطه.", "Write the thing that stops you. The way through is often inside it."),
        WisdomLine("لا أحد يتابع عدد الصفحات، لكنك أنت تتابع الإحساس.", "Nobody counts your pages, but you notice how it feels."),
        WisdomLine("اكتب وأنت سعيد، لتتذكر أنك كنت سعيدًا.", "Write when you are happy, so you remember you were."),
        WisdomLine("كل فكرة لها وقت، والوقت يظهر حين تكتبها.", "Every idea has its time, and the time shows when you write it."),
        WisdomLine("اجعل الكتابة شيئًا تفعله حين تحتاجه، لا شيئًا تنتظره.", "Make writing something you reach for when you need it, not something you wait for."),
        WisdomLine("اكتب الجملة التي تقولها لنفسك في السر.", "Write the sentence you only say to yourself."),
        WisdomLine("إن شعرت أن عملك ليس كافيًا، فاكتب لماذا.", "If your work feels like not enough, write about why."),
        WisdomLine("هذا الدفتر مساحة لك، لا تقرير لأحد.", "This notebook is space for you, not a report to anyone."),
        WisdomLine("اكتب تفصيلة واحدة تتذكرها من اليوم.", "Write one detail from today that you will remember."),
        WisdomLine("اكتب آخر شيء ضحكت عليه، ستحتاجه في يوم ثقيل.", "Write down the last thing that made you laugh. You will need it on a heavy day."),
        WisdomLine("إن لم تعرف أي كلمة تختار، فالكلمة البسيطة أفضل.", "If you cannot pick a word, the plain one wins."),
        WisdomLine("اكتب ما تتمنى أن تقوله دون أن تخاف من رد الفعل.", "Write what you want to say without bracing for a reaction."),
        WisdomLine("الصفحة التي فيها أخطاء أفضل من الصفحة الفارغة.", "A page with mistakes beats an empty page."),
        WisdomLine("شيء تحبه ولا تعرف لماذا، اتركه مكتوبًا بلا سبب.", "Something you love for no reason. Leave it written with no reason."),
        WisdomLine("إن أنهيت اليوم بسطر، فقد أنجزت.", "If today ends with one line, today is done."),
        WisdomLine("لا توجد فكرة غبية، توجد فكرة غير مكتوبة.", "There are no stupid ideas, only unwritten ones."),
        WisdomLine("اكتب كأنك تحكي لمن تحب، لا كأنك تقدم عرضًا.", "Write as if telling a friend, not pitching a room."),
        WisdomLine("إن احتجت أن تتذكر شيئًا، فاكتبه بخطك.", "If you need to remember something, write it in your own hand."),
        WisdomLine("المكان الذي أنت فيه الآن فيه تفصيلة واحدة تستحق.", "The place you are in right now has one detail worth keeping."),
        WisdomLine("الوقت الذي تقضيه في التخطيط للكتابة يقل حين تبدأ.", "The time you spend planning to write shrinks once you start."),
        WisdomLine("اكتب الشيء الذي تشعر أنه واضح جدًا، فهو أول ما يُنسى.", "Write the thing that feels obvious. It is the first thing to be forgotten."),
        WisdomLine("اجعل الدفتر يجمع الأشياء الصغيرة، فهي التي تصنع الحكاية.", "Let the notebook collect small things. They make the story."),
        WisdomLine("اكتب وأنت ضجر، فالضجر يُخرج كلامًا غير متوقع.", "Write while bored. Boredom produces unexpected words."),
        WisdomLine("إن قال لك أحد شيئًا سيئًا، فاكتبه واكتب ردك، ثم اتركه.", "If someone said something harsh, write it and your answer, then leave it."),
        WisdomLine("الملاحظة الصغيرة اليوم تصبح ذكرى بعد سنوات.", "A small note today becomes a memory in years."),
        WisdomLine("اكتب كل شيء، ثم اختر.", "Write everything, then choose."),
        WisdomLine("إن لم تعرف كيف تتوقف، فاكتب حتى تجد وقفة.", "If you cannot stop, write until you find a stopping point."),
        WisdomLine("اكتب الجملة التي تحاول أن تقولها منذ ساعة.", "Write the sentence you have been trying to say for an hour."),
        WisdomLine("لا يلزم أن يكون الدفتر جميلًا، يلزم أن يكون صادقًا.", "The notebook does not need to be pretty. It needs to be honest."),
        WisdomLine("كل يوم يحدث شيء ولا يلاحظه أحد، إلا الذي يكتب.", "Something happens every day and nobody notices, except whoever writes."),
        WisdomLine("إن شعرت أنك تكتب لنفسك، فأنت على الصواب.", "If it feels like you are writing for yourself, you are doing it right."),
        WisdomLine("اكتب الشيء الذي تخاف أن تنساه.", "Write the thing you are afraid to forget."),
        WisdomLine("اجعل لكل ملاحظة عنوانًا صغيرًا، سيساعدك أن تعود إليها.", "Give each note a small title. It helps you find it again."),
        WisdomLine("يوم عادي جدًا، فيه شيء غير عادي مختبئ.", "A completely ordinary day has something unordinary hiding in it."),
        WisdomLine("لا تحتاج أن تشرح كل شيء، اترك بعض الأشياء كما هي.", "You do not have to explain everything. Leave some of it alone."),
        WisdomLine("اكتب وانت في الطريق، الأفكار بتيجي وانت بتتحرك.", "Write on the way. Ideas arrive when you are moving."),
        WisdomLine("إن كتبت شيئًا وشعرت أنه خطأ، فاتركه واكتب غيره.", "If you wrote something wrong, leave it and write the other thing."),
        WisdomLine("تفصيلة واحدة عن شخص تحبه، لا أكثر.", "One detail about someone you love. No more than one."),
        WisdomLine("الصفحة التي تحاول أن تنساها هي التي ستفيدك.", "The page you try to forget is the one that will help you."),
        WisdomLine("اكتب لتفهم، لا لكي يفهمك الناس.", "Write to understand, not to be understood."),
        WisdomLine("إن لم تعرف كيف تكمل، فارجع إلى آخر جملة أعجبتك.", "If you cannot continue, go back to the last sentence you liked."),
        WisdomLine("الشيء الذي كنت تخاف منه حدث، وأنت ما زلت هنا.", "The thing you feared happened, and you are still here."),
        WisdomLine("كل مرة تكتب فيها بتدرب دماغك على الترتيب.", "Every time you write, you train your mind to make order."),
        WisdomLine("اكتب الشيء الذي تفعله دون أن تنتبه.", "Write about what you do without noticing."),
        WisdomLine("إن أنهيت صفحة ولا تعرف أهي جميلة أم لا، فاتركها إلى الغد.", "If you cannot tell whether the page is good, leave it for tomorrow."),
        WisdomLine("الكتابة بتخلي الوقت يبان كأنه أطول.", "Writing makes the time feel longer."),
        WisdomLine("شخص لن تراه ثانية، ما زال في ذهنك.", "Someone you will not see again is still carried in your head."),
        WisdomLine("اكتب كل ما تشعر به، ثم اختر أفضل جملة.", "Write everything you feel, then keep the best sentence."),
        WisdomLine("الصفحة التي كتبتها بسرعة تبدو أصدق.", "The page you wrote fast often reads truest."),
        WisdomLine("إن شعرت أنك تائه، فاكتب ما أنت متأكد منه.", "If you feel lost, write what you are sure of."),
        WisdomLine("اكتب الشيء الذي تريد أن تفعله الشهر القادم.", "Write the thing you want to do next month."),
        WisdomLine("لا يلزم أن تكون في مزاج الكتابة لتكتب، فالكتابة تأتي بالمزاج.", "You do not need the mood to write. The writing brings the mood."),
        WisdomLine("صوت تحبه، دون أن تقول اسمه لأحد.", "A sound you love, without telling anyone its name."),
        WisdomLine("إن كانت عندك فكرة وتريد أن تنساها، فاكتبها في الدفتر واسترح.", "If an idea keeps you up, put it in the notebook and rest."),
        WisdomLine("الشيء الذي تخاف أن تقوله، يسمعه الدفتر دون حكم.", "The thing you are afraid to say. The notebook hears it without judging."),
        WisdomLine("الكتابة تجعل الشيء المكسور قابلًا للإصلاح.", "Writing makes a broken thing something you can repair."),
        WisdomLine("اكتب آخر مرة حسّيت فيها بالفخر.", "Write about the last time you felt proud."),
        WisdomLine("إن صار الدفتر ثقيلًا، فخذ صفحة واحدة فقط.", "If the notebook feels heavy, take one page only."),
        WisdomLine("المكان الذي تشعر فيه بالأمان، ارسمه بكلامك.", "The place where you feel safe. Draw it in words."),
        WisdomLine("اكتب الجملة التي تتمنى أن تسمعها من نفسك.", "Write the sentence you want to hear from yourself."),
        WisdomLine("كل صفحة تكتبها تفتح صفحة أخرى.", "Every page you write opens another."),
        WisdomLine("شيء كنت تظنه مستحيلًا صار عاديًا جدًا.", "Something you thought was impossible is now very ordinary."),
        WisdomLine("إن لم تتذكر التفاصيل، فاكتب ما تتذكره وأكمل.", "If the details will not come, write what you have and keep going."),
        WisdomLine("في اليوم المتعب شيء جميل، إن بحثت عنه.", "A hard day has something good in it, if you look."),
        WisdomLine("اكتب الشيء الذي تفكر فيه وأنت ترى الشارع.", "Write the thing you think about while watching the street."),
        WisdomLine("من حقك أن تكتب خطأً، فهذا المكان للتجربة.", "You have the right to get it wrong. This place is for trying."),
        WisdomLine("الشيء الذي يؤلمك وتريد أن تنساه، اتركه هنا.", "The thing that hurts and you want to forget. Leave it here."),
        WisdomLine("اكتب ببطء، فالشيء الذي يُكتب ببطء يبقى.", "Write slowly. What gets written slowly stays."),
        WisdomLine("الشيء الذي يمنحك أملًا أصغر مما تتخيل.", "The thing that gives you hope is smaller than you think."),
        WisdomLine("إن شعرت أنك لا تعرف كيف تكتب، فاكتب سطرًا عن ذلك.", "If you feel unable to write, write a line about that."),
        WisdomLine("شيء واحد صغير في اليوم يكفي، والباقي يأتي وحده.", "One small thing a day is enough, the rest comes on its own."),
        WisdomLine("اليوم رأيت شيئًا لم يره أحد، اكتبه قبل أن تنسى.", "Today you saw something nobody else did. Write it before you forget."),
        WisdomLine("إن اتخذت قرارًا صعبًا، فاكتب لماذا.", "If you made a hard decision, write down why."),
        WisdomLine("الشخص الذي تتمنى أن تكون مثله، فيه شيء واحد أنت قادر عليه.", "The person you want to be like has one thing you already can do."),
        WisdomLine("الكتابة تجعل الشيء الذي تخاف منه أصغر.", "Writing makes the thing you fear smaller."),
        WisdomLine("إن شعرت أنك تكتب شيئًا غير مهم، فأكمله.", "If it feels unimportant, finish it anyway."),
        WisdomLine("الشيء الذي يعيدك إلى الدفتر هو نفسه الذي تكتبه.", "The thing that brings you back to the notebook is the thing you write."),
        WisdomLine("كل مرة تقرأ فيها لنفسك تبدو مثل شخص آخر.", "Every time you read yourself back, you sound like someone else."),
        WisdomLine("الصباح يبدأ بالشيء نفسه كل يوم، وأنت تبدأ معه.", "Morning starts the same way every day, and you start with it."),
        WisdomLine("لا تحتاج أن تكون مبدعًا كل يوم، تحتاج أن تكون موجودًا.", "You do not have to be brilliant daily. You have to be present."),
        WisdomLine("شيء صغير يسعدك، اتركه مكتوبًا لتعود إليه.", "A small thing makes you happy. Leave it written so you can return to it."),
        WisdomLine("إن لم تعرف كيف تبدأ الصفحة، فاكتب التاريخ وحسب.", "If you cannot start the page, write the date and nothing else."),
        WisdomLine("الشيء الذي تخاف منه في نفسك، اكتبه بخط صغير.", "The thing you fear in yourself. Write it in small letters."),
        WisdomLine("يوم واحد من السنة الماضية، انتظر حتى تعود تفاصيله.", "One day from last year. Wait until its details come back."),
        WisdomLine("لو حسّيت إنك لوحدك، اكتب لحد.", "If you feel alone, write to someone."),
        WisdomLine("الشيء الذي يجعلك تكمل قد يكون بسيطًا لدرجة أنك لا تراه.", "What keeps you going may be so plain you do not see it."),
        WisdomLine("اكتب كل شيء في صفحة واحدة، ثم رتّبه.", "Put everything on one page, then sort it."),
        WisdomLine("الكلمة التي منعت نفسك عنها ما زالت في حلقك.", "The word you held back is still in your throat."),
        WisdomLine("الكتابة مساحة تتكلم فيها دون أن يقاطعك أحد.", "Writing is a space where nobody interrupts you."),
        WisdomLine("آخر شيء عملته بيدك لن يظهر في أي مكان آخر.", "The last thing you made with your hands will not show up anywhere else."),
        WisdomLine("إن شعرت أنك لا تلحق، فاكتب ما أمامك فقط.", "If it feels like too much, write only what is in front of you."),
        WisdomLine("خوف صغير بلا سبب، وهو موجود على أي حال.", "A small fear with no reason, and it is there anyway."),
        WisdomLine("اكتب الجملة التي تشعر أنها ستُقال يومًا.", "Write the sentence you feel will be said one day."),
        WisdomLine("إن لم تتذكر شيئًا جميلًا، فاكتب شيئًا عاديًا.", "If you cannot remember anything good, write something ordinary."),
        WisdomLine("شخص علّمك شيئًا دون أن يقصد، ولا يعرف أنه علّمك.", "Someone taught you something by accident and does not know it."),
        WisdomLine("كل صفحة هي نسخة منك في يوم معين.", "Every page is a version of you on one day."),
        WisdomLine("شيء يحدث مرة في السنة، ويبقى في ذهنك طول السنة.", "Something happens once a year and stays in your head all year."),
        WisdomLine("لا يهم أن تعرف النهاية وأنت تكتب.", "You do not need to know the ending while you write."),
        WisdomLine("في الصباح شيء تحبه، حتى لو لم تقدر أن تصحو.", "Morning has something you love, even if you cannot wake up."),
        WisdomLine("شيء صغير فعلته اليوم، ولم يره أحد غيرك.", "A small thing you did today that nobody saw but you."),
        WisdomLine("إن شعرت أنك تكتب كلامًا فارغًا، فهذا جزء من العمل.", "If it feels like nonsense, that is part of the work."),
        WisdomLine("الشيء الذي يذكّرك بالبيت غالبًا صوت، لا منظر.", "What reminds you of home is usually a sound, not a view."),
        WisdomLine("اكتب كل شيء على هواك، فالدفتر لن يشتكي.", "Write however you like. The notebook will not complain."),
        WisdomLine("شيء تتمنى أن تفعله ولا تجد له وقتًا، خذ له دقيقتين اليوم.", "Something you want to do and cannot find time for. Take two minutes today."),
        WisdomLine("إن أنهيت سطرًا، فأنت أفضل من الأمس.", "One line means you are further than yesterday."),
        WisdomLine("الشيء الذي يجعلك تبتسم وحدك، لن يفهمه أحد إن حكيته.", "What makes you smile alone would not survive being explained."),
        WisdomLine("شيء صغير تخاف أن تخسره، ولا تقدر أن تحميه كله.", "A small thing you are afraid to lose, and you cannot guard all of it."),
        WisdomLine("يوم لن تنساه، وأنت غير متأكد أنك تتذكره صحيحًا.", "A day you will not forget, and you are not sure you remember it right."),
        WisdomLine("اكتب الشيء الذي تتمنى أن تقوله لأول مرة.", "Write the thing you want to say for the first time."),
        WisdomLine("إن شعرت أنك لا تقدر أن تكمل، فاكتب سطرًا واقفًا.", "If you cannot carry on, write a line and stop there."),
        WisdomLine("شيء تحبه في نفسك، قله بصوت عالٍ مرة.", "Something you like in yourself. Say it out loud once."),
        WisdomLine("يوم سيبقى في ذهنك، حتى لو لم يحدث فيه شيء كبير.", "A day that will stay in your head, even with nothing big in it.")
    )

private val openersV0: List<WisdomWord> = listOf(
        WisdomWord("تذكّر:", "Remember:"),
        WisdomWord("اليوم:", "Today:"),
        WisdomWord("بهدوء:", "Gently:"),
        WisdomWord("سطر واحد:", "One line:"),
        WisdomWord("من غير ضغط:", "No pressure:"),
        WisdomWord("بينك وبين الدفتر:", "Just between you and the page:"),
        WisdomWord("حين تكون جاهزًا:", "Whenever you are ready:"),
        WisdomWord("قبل أن تغلق الدفتر:", "Before you close the notebook:"),
        WisdomWord("شيء صغير:", "Something small:"),
        WisdomWord("إن لم تعرف كيف تبدأ:", "If you cannot start:")
    )

private val framesV0: List<WisdomFrame> = listOf(
        WisdomFrame(
            "سطر واحد {0} اليوم أفضل من صفحة كاملة غدًا.",
            "One {0} line today beats a whole page tomorrow.",
            listOf(listOf(
                w("مكتوب", "written"), w("صادق", "honest"), w("واضح", "clear"),
                w("هادي", "calm"), w("بسيط", "simple"), w("حقيقي", "real"),
                w("مرتب", "tidy"), w("مختلف", "different"), w("صغير", "small")
            ))
        ),
        WisdomFrame(
            "لا تحتاج {0}، تحتاج {1} فقط.",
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
            "كل ما كتبته {0} ما زال موجودًا، ويُحسب.",
            "Everything you wrote {0} is still here, and it counts.",
            listOf(listOf(
                w("اليوم", "today"), w("أمس", "yesterday"), w("الأسبوع ده", "this week"),
                w("الشهر ده", "this month"), w("السنة دي", "this year"), w("منذ أن بدأت", "since you began")
            ))
        ),
        WisdomFrame(
            "{0} ليس عيبًا، العيب أن يبقى الدفتر مغلقًا.",
            "{0} is not a flaw. Leaving the notebook shut is.",
            listOf(listOf(
                w("التوقف", "Stopping"), w("البطء", "Going slowly"), w("التردد", "Hesitating"),
                w("النسيان", "Forgetting"), w("الإرهاق", "Being tired"), w("الانشغال", "Being busy")
            ))
        ),
        WisdomFrame(
            "اكتب {0} واتركه قليلًا، ثم عد {1}.",
            "Write {0} and leave it a while. Come back {1}.",
            listOf(
                listOf(
                    w("كلمة", "a word"), w("سطر", "a line"), w("جملة", "a sentence"),
                    w("فكرة", "an idea"), w("فقرة", "a paragraph")
                ),
                listOf(
                    w("بعد ساعة", "in an hour"), w("بعد يوم", "a day later"), w("غدًا", "tomorrow"),
                    w("بعد أن ترتاح", "after a rest"), w("حين تشاء", "whenever you like")
                )
            )
        ),
        WisdomFrame(
            "إن صار هذا الدفتر {0}، فهو يحتاج {1} لا أكثر.",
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
            "أفضل وقت تكتب فيه هو {0}، لا {1}.",
            "The best time to write is {0}, not {1}.",
            listOf(
                listOf(
                    w("الآن", "now"), w("بعد قليل", "in a little while"),
                    w("حين تتذكر", "the moment you remember"), w("قبل أن تنام", "before you sleep"),
                    w("أول الصبح", "first thing in the morning")
                ),
                listOf(
                    w("حين تكون جاهزًا تمامًا", "when you are completely ready"),
                    w("حين يكون عندك وقت فارغ", "when you have free time"),
                    w("حين تنتهي من كل شيء", "when everything else is done"),
                    w("غدًا", "tomorrow"), w("الشهر الجاي", "next month")
                )
            )
        ),
        WisdomFrame(
            "لا يهم {0}، المهم {1}.",
            "What matters is not {0}. What matters is {1}.",
            listOf(
                listOf(
                    w("السرعة", "speed"), w("الطول", "length"), w("الشكل", "how it looks"),
                    w("عدد الصفحات", "the page count"), w("الترتيب", "the order")
                ),
                listOf(
                    w("إنك كتبت", "that you wrote"), w("إنك رجعت", "that you came back"),
                    w("إنك كملت", "that you kept going"), w("إنك حاولت", "that you tried"),
                    w("أنك تركت شيئًا على الورق", "that you left something on the page")
                )
            )
        )
    )

    /** Batch 2 of the curated core: the material version 1 adds. */
        private val curatedV1Extra: List<WisdomLine> = listOf(
        WisdomLine("ليست كل الأشياء بحاجة أن تُكتب، لكن الشيء الذي يعود إليك يجب أن يُكتب.", "Not everything needs writing. The thing that keeps coming back does."),
        WisdomLine("ما أول شيء فكرت فيه صباحًا؟ اكتبه قبل أن تنساه.", "What was your first thought this morning? Write it before it goes."),
        WisdomLine("صوت الكوباية على الترابيزة يستاهل سطر.", "The sound of the cup on the table is worth a line."),
        WisdomLine("هذا الدفتر لن يقول لأحد.", "This notebook will not tell anyone."),
        WisdomLine("إن رآها أحد فلن يفهمها، وهذا عادي.", "If someone saw this page they would not understand it, and that is fine."),
        WisdomLine("بداية صغيرة كفاية.", "A small start is enough."),
        WisdomLine("اكتب ما تراه الآن، لا ما يُفترض أن تراه.", "Write what you actually see, not what you are supposed to see."),
        WisdomLine("الصفحة التي تفتحها ولا تعرف كيف تكتب فيها، اجلس معها قليلًا.", "If you open the page and cannot write, sit with it a while."),
        WisdomLine("الملاحظة التي كتبتها وأنت مستعجل تبدو أصدق.", "The note you wrote in a hurry often reads truer."),
        WisdomLine("لو حسّيت إنك بتكرر نفسك، يمكن محتاج تقراها لنفسك.", "If it feels like a repeat, maybe you need to read it to yourself."),
        WisdomLine("اكتب الشيء الذي يحدث في البيت ولا يكتبه أحد.", "Write the thing that happens at home that nobody writes down."),
        WisdomLine("لا تحاول أن تختصر نفسك لتصل بسرعة.", "Do not cut yourself short to get there faster."),
        WisdomLine("إن لم تتذكر صحيحًا، فاكتب ما تتذكره خطأً.", "If you cannot remember right, write it wrong."),
        WisdomLine("الطريق الذي تمشيه كل يوم فيه شيء جديد إن نظرت.", "The road you walk daily has something new if you look."),
        WisdomLine("لا تحتاج سببًا لتكتب من أجله، فالكتابة سبب وحدها.", "You do not need a reason to write. Writing is one."),
        WisdomLine("اكتب شيئًا واحدًا اليوم واترك الباقي للغد.", "Write one thing today and leave the rest for tomorrow."),
        WisdomLine("لو الكلام كتير، اكتب أول جملة واقف.", "If there is too much, write the first sentence and stop."),
        WisdomLine("الدفتر يتحمل ما لا تعرف كيف تقوله لأحد.", "The notebook holds what you cannot say out loud."),
        WisdomLine("إن كان اليوم فارغًا، فاكتب أنه فارغ، فهذا شيء أيضًا.", "If the day was empty, write that it was empty. That counts too."),
        WisdomLine("شخص تحبه ولم تره مدة، يأتي اسمه في ذهنك بلا مناسبة.", "Someone you love and have not seen in a while turns up in your head uninvited."),
        WisdomLine("اكتب الشيء الذي يبقيك مستيقظًا.", "Write the thing that keeps you awake."),
        WisdomLine("لا يلزم شيء جديد، يمكنك أن تكتب الشيء نفسه بشكل آخر.", "You do not have to write something new. Write the same thing differently."),
        WisdomLine("ليس كل سطر يجب أن يخرج جميلًا، بعض السطور تعمل وهي قبيحة.", "Not every line has to come out nice. Some lines work while they are ugly."),
        WisdomLine("المكان الذي تتمنى أن تذهب إليه، فيه شيء واحد تريد أن تراه.", "The place you want to go has one thing you want to see."),
        WisdomLine("كل صفحة تصبح ذكرى، حتى لو لم تكن مهمة.", "Every page becomes a memory, even the unimportant ones."),
        WisdomLine("اكتب ما يحدث في ذهنك قبل أن تنام.", "Write what happens in your head before you sleep."),
        WisdomLine("لا يهم شيء عظيم، المهم شيء حقيقي.", "It does not have to be great. It has to be real."),
        WisdomLine("شيء عن شخص تحبه وتخاف أن تنساه، فالتفصيلة الصغيرة هي التي تبقى.", "Something about someone you love that you are afraid to forget. The small detail is what stays."),
        WisdomLine("إن لم تعرف كيف تختار، فاكتب الاختيارين.", "If you cannot choose, write both choices down."),
        WisdomLine("في الجمعة شيء صغير يحدث كل مرة، والإحساس نفسه.", "Friday has a small thing that happens every time, with the same feeling."),
        WisdomLine("يوم تتمنى أن تعيشه ثانية، وأنت تعرف أنه لن يكون كما كان.", "A day you want to live again, knowing it will not be the same."),
        WisdomLine("إن كنت تكتب ببطء، فالبطء جزء من العمل.", "If it is slow, the slowness is part of the work."),
        WisdomLine("وأنت في المواصلات رأيت شيئًا، ولم يكن أحد غيرك ينظر.", "On the bus you saw something, and nobody else was looking."),
        WisdomLine("كل شيء تفكر فيه يحتاج مكانًا تضعه فيه.", "Everything you think about needs somewhere to go."),
        WisdomLine("إن لم تعرف كيف تبدأ، فابدأ بوصف ما أمامك.", "If you cannot start, describe what is in front of you."),
        WisdomLine("ليست كل فكرة بحاجة أن يقرأها أحد.", "Not every idea needs a reader."),
        WisdomLine("لو تعبان، اكتب سطر واحد وارتاح.", "If you are tired, write one line and rest."),
        WisdomLine("كل مرة تكتب فيها تبني شيئًا لا يمكن نزعه.", "Every time you write, you build something that does not get taken away."),
        WisdomLine("من النافذة ترى شيئًا كل يوم، ومع ذلك لم تعتد عليه.", "From the window you see something daily and still are not used to it."),
        WisdomLine("أول مرة سافرت، كان الشيء غير المتوقع هو الذي بقي.", "The first time you travelled, the unexpected thing is what stayed."),
        WisdomLine("إن كنت تائهًا، فاكتب اسم المكان الذي أنت فيه.", "If you feel lost, write the name of the place you are in."),
        WisdomLine("شخص يتكلم كثيرًا وأنت تحبه، وتسمعه للسبب نفسه.", "Someone talks too much and you love them, and you listen for that reason."),
        WisdomLine("ليس كل شيء يكون مفهومًا من أول مرة.", "Not everything has to make sense the first time."),
        WisdomLine("إن لم تعرف كيف تكتب عن نفسك، فاكتب عن شيء حولك.", "If you cannot write about yourself, write about what is around you."),
        WisdomLine("كل صفحة بتعلمك تقرا نفسك.", "Every page teaches you to read yourself."),
        WisdomLine("شخص علّمك شيئًا مهمًا، وربما لا يعرف قيمته.", "Someone taught you something important, maybe without knowing its worth."),
        WisdomLine("إن كنت تكتب كثيرًا ولا تعرف لماذا، فهذا سبب كافٍ.", "If you are writing a lot and do not know why, that is reason enough."),
        WisdomLine("إن لم تقدر أن تكمل، فاترك الصفحة مفتوحة.", "If you cannot continue, leave the page open."),
        WisdomLine("مكان تحبه ولا تذهب إليه كثيرًا، وتشعر أنه ما زال ينتظرك.", "A place you love and rarely visit, and it feels like it is still waiting."),
        WisdomLine("لا يهم عدد السطور، المهم أنك عدت.", "The number of lines does not matter. Coming back does."),
        WisdomLine("يوم كنت سعيدًا فيه بلا سبب، ولم تحاول أن تسأل لماذا.", "A day you were happy for no reason and did not ask why."),
        WisdomLine("إن لم تعرف كيف تعبّر، فاكتب إحساسك فقط.", "If you cannot put it into words, write only how it felt."),
        WisdomLine("أنت سعيد وأنت تفعل شيئًا معينًا، دون أن تنتبه.", "When you are happy you do a particular thing without noticing."),
        WisdomLine("كل مرة ترجع للدفتر، الدفتر بيرحب بيك.", "Every time you come back, the notebook welcomes you."),
        WisdomLine("شيء رأيته في التلفاز وتذكرته لسنوات، ولا تعرف لماذا.", "Something you saw on TV and remembered for years, with no idea why."),
        WisdomLine("إن لم تعرف ماذا تكتب، فاكتب اسم اليوم.", "If you cannot write, write the name of the day."),
        WisdomLine("رائحة أو صوت يذكّرك بشخص غير موجود، وهذا كافٍ.", "A smell or a sound reminds you of someone who is gone. That is enough."),
        WisdomLine("شخص يضحكك دائمًا، ولا يحتاج أن يفعل أكثر من ذلك.", "Someone always makes you laugh, and does not have to do more than that."),
        WisdomLine("لا يلزم أن تعرف السبب لتكتب، اكتب ثم انظر.", "You do not need to know why. Write, then look."),
        WisdomLine("الشيء الذي يجعلك تشعر أنك كبرت صغير جدًا غالبًا.", "What makes you feel grown up is usually something small."),
        WisdomLine("إن لم تقدر أن تكمل، فاكتب أنك وصلت إلى هنا.", "If you cannot continue, write that you got this far."),
        WisdomLine("شخص تحبه ولا تقول له، والكلمة ما زالت تنتظر.", "Someone you love and never say it to, and the word sits waiting."),
        WisdomLine("خوف بلا سبب واضح، وهو أصدق من الذي له سبب.", "A fear with no clear reason, and it is truer than the ones with reasons."),
        WisdomLine("كل صفحة تصبح دليلًا على أنك كنت هنا.", "Every page is proof that you were here."),
        WisdomLine("شيء يجعلك تضحك وحدك، ولن تعرف كيف تشرحه.", "Something makes you laugh alone, and you will not be able to explain it."),
        WisdomLine("يوم تحب أن تتذكره، وتتذكره أفضل مما كان.", "A day you like to remember, and you remember it better than it was."),
        WisdomLine("الشيء الذي يجعلك تفتح الدفتر هو ما يجب أن تكتبه.", "What makes you open the notebook is what you should be writing."),
        WisdomLine("شخص تتمنى أن تقابله، ولو حدث لن تعرف من أين تبدأ.", "Someone you want to meet, and if it happened you would not know where to start."),
        WisdomLine("شيء تفعله كل يوم ولا يراه أحد، وهو جزء منك.", "Something you do every day that nobody sees, and it is part of you."),
        WisdomLine("الشيء الذي يجعلك ما زلت تحب الكتابة، لا النتيجة.", "What keeps you loving writing is not the result."),
        WisdomLine("شخص يسمعك دون أن يقاطع، وهذا أندر مما تتخيل.", "Someone listens without interrupting, rarer than you think."),
        WisdomLine("شيء يجعلك تشعر أن الوقت يمضي، وليس بالضرورة ساعة.", "Something makes you feel time moving, and it is not necessarily a clock."),
        WisdomLine("شيء تفعله لترتاح، ولا يعرف أحد أنه علاج.", "Something you do to feel better that nobody knows is medicine."),
        WisdomLine("يوم كان متعبًا ومضى، وأنت ما زلت تتذكره بوضوح.", "A hard day passed and you still remember it clearly."),
        WisdomLine("الشيء الذي يجعلك تكتب الآن لن يبقى بالقوة نفسها غدًا.", "What makes you write right now will not be as strong tomorrow."),
        WisdomLine("وأنت غير مركز تفعل شيئًا يعيدك إلى نفسك.", "When you are not concentrating you do something that brings you back."),
        WisdomLine("يوم ممطر تحبه، وأنت تتذكره أفضل من أي يوم مشمس.", "A rainy day you love, remembered better than any sunny one."),
        WisdomLine("أول يوم في المدرسة، وأنت ما زلت تتذكر رائحة المكان.", "Your first day at school, and you still remember how the place smelled."),
        WisdomLine("شخص تحبه ويخاف عليك، وخوفه يخرج أحيانًا في كلام قاسٍ.", "Someone loves you and worries, and it comes out as harsh words sometimes."),
        WisdomLine("يوم كنت في مكان جديد، وكل شيء كان يبدو أكبر.", "A day in a new place, when everything looked bigger."),
        WisdomLine("يوم كنت في مكان تحبه، والوقت كان يمشي ببطء.", "A day in a place you love, when time moved slowly."),
        WisdomLine("يوم كنت بين أصحابك، ولم تشعر أنك تحتاج أن تقول شيئًا.", "A day among your friends when you did not feel you had to say anything."),
        WisdomLine("ما الشيء الذي يضايقك منذ الصباح؟", "What has been bothering you since morning?"),
        WisdomLine("من آخر شخص ضحكت معه؟", "Who was the last person you laughed with?"),
        WisdomLine("ما أول شيء تتمنى أن تفعله غدًا؟", "What is the first thing you want to do tomorrow?"),
        WisdomLine("لو كان هذا الدفتر يتكلم، فماذا كان سيقول؟", "If this notebook could talk, what would it say?"),
        WisdomLine("ما الذي يمنعك أن تكتب هذا السطر؟", "What is stopping you from writing this line?"),
        WisdomLine("سطر واحد اليوم. وانتهى.", "One line today. That is all."),
        WisdomLine("لا أحد يستعجلك.", "Nobody is rushing you."),
        WisdomLine("هذا الدفتر لن ينتهي.", "This notebook does not run out."),
        WisdomLine("الكلام يخرج أفضل حين تتركه قليلًا.", "Words come out better when you leave them a while."),
        WisdomLine("الملاحظة الطويلة ليست أقوى من القصيرة.", "A long note is not stronger than a short one."),
        WisdomLine("الهدوء ليس شرطًا للكتابة، لكنه يساعد.", "Quiet is not required to write, but it helps."),
        WisdomLine("لا يلزم أن تفهم لتكتب، اكتب لتفهم.", "You do not write because you understand. You write to."),
        WisdomLine("ريحة المطر على التراب حكاية لوحدها.", "The smell of rain on dust is a story by itself."),
        WisdomLine("صوت المفتاح في الباب آخر اليوم.", "The sound of the key in the door at the end of the day."),
        WisdomLine("الضوء الذي يدخل من النافذة صباحًا يفتح الصفحة.", "The morning light through the window opens the page."),
        WisdomLine("من حقك أن تكتب شيئًا لن تُريه لأحد.", "You have the right to write something you will show no one."),
        WisdomLine("من حقك تمسح سطر كتبته.", "You have the right to delete a line you wrote."),
        WisdomLine("من حقك ألا تكتب اليوم وأن تكتب غدًا.", "You have the right to skip today and write tomorrow."),
        WisdomLine("الصفحة التي تحبها ليست بالضرورة الأولى.", "The page you love is not always the first one."),
        WisdomLine("إن جلست صامتًا دقيقة وكتبت سطرًا، فهذه الدقيقة عمل.", "A minute of silence and one line is work."),
        WisdomLine("ما يُكتب بسرعة يُقرأ بسرعة، وهذا مطلوب أحيانًا.", "What is written fast reads fast, and sometimes that is what you need."),
        WisdomLine("ليس كل سطر يجب أن يكون له معنى كبير.", "Not every line needs a big meaning."),
        WisdomLine("هناك أشياء تُكتب لتوضع، لا لتُقرأ.", "Some things are written to be put down, not read."),
        WisdomLine("الدفتر لا يضيق بالشخبطة.", "The notebook does not mind scribbles."),
        WisdomLine("الصفحة الجديدة لا تحكم على ما قبلها.", "A new page does not judge the one before it."),
        WisdomLine("إن نسيت شيئًا مهمًا، فاكتب أنك نسيته.", "If you forgot something important, write that you forgot it."),
        WisdomLine("اكتب ما أنت فيه، لا ما تتمنى أن تكون فيه.", "Write where you are, not where you want to be."),
        WisdomLine("الحكاية بتبدأ من تفصيلة صغيرة.", "A story starts from one small detail."),
        WisdomLine("تفصيلة واحدة تكفي لتكون الصفحة حقيقية.", "One detail is enough to make a page real."),
        WisdomLine("اترك سطرًا فارغًا بين الأشياء، لتقدر أن تعود.", "Leave a blank line between things so you can come back."),
        WisdomLine("إن لم تجد بداية، فاكتب النهاية وانظر.", "If you cannot find a beginning, write the end and see."),
        WisdomLine("الشيء الذي تحاول أن تخفيه هو الذي يستحق أن يُكتب.", "The thing you are hiding is the thing worth writing."),
        WisdomLine("لن يحزن أحد على صفحة لا تعجبك.", "Nobody will be upset about a page you do not like."),
        WisdomLine("الصوت الذي في ذهنك يخف حين يُكتب.", "The voice in your head quiets once it is on the page."),
        WisdomLine("الصفحة القصيرة ما زالت صفحة.", "A short page is still a page."),
        WisdomLine("الدفتر لا يحتاج تبريرًا.", "The notebook needs no justification."),
        WisdomLine("إن شعرت أنك تكتب شيئًا تافهًا، فاكتبه، فالتفاهة تفتح أشياء.", "If it feels trivial, write it. Trivial things open doors."),
        WisdomLine("اكتب اسم الشخص الذي تحبه وحسب.", "Just write the name of someone you love."),
        WisdomLine("إن لم تعرف من أين تبدأ، فابدأ من اليوم.", "If you do not know where to start, start from today."),
        WisdomLine("الشيء الذي يضحكك في السر يستحق سطرًا.", "What makes you laugh in private is worth a line."),
        WisdomLine("شخص يشعر بك دون كلام، وهذا لا يُقال له.", "Someone feels you without words, and it does not get said to them."),
        WisdomLine("في وجه أحد رأيت شيئًا، وأنت لن تقوله له.", "In someone's face you saw something you will not tell them."),
        WisdomLine("شيء تتمنى أن تقوله وأنت تمشي، فتقوله لنفسك بدلًا من ذلك.", "Something you want to say while walking, and you say it to yourself instead."),
        WisdomLine("شيء كنت تظنه صعبًا صار سهلًا، دون أن تلاحظ.", "Something you thought was hard became easy without you noticing."),
        WisdomLine("اليوم لا تحتاج إلا أن تفتح الدفتر.", "Today you need nothing more than opening the notebook."),
        WisdomLine("إن مسحت هذا السطر، فما الذي سيبقى؟", "If you deleted this line, what would be left?"),
        WisdomLine("اكتب جملة واحدة بتفتكرها من أمس.", "Write one sentence you remember from yesterday."),
        WisdomLine("الشخبطة على الورق شكل من أشكال التفكير.", "Scribbling is one way of thinking."),
        WisdomLine("إن لم يخرج الكلام، فاكتب السؤال.", "If the words will not come, write the question."),
        WisdomLine("افتح الصفحة واكتب اسم الشيء الذي يضايقك.", "Open the page and write the name of what is bothering you."),
        WisdomLine("الشيء الذي تقوله لنفسك في المواصلات.", "The thing you tell yourself on the way."),
        WisdomLine("أول شيء ضحكت عليه اليوم كان صغيرًا جدًا.", "The first thing that made you laugh today was very small."),
        WisdomLine("إن سُرق يومك منك، فاكتب ما بقي منه.", "If the day was taken from you, write what is left of it."),
        WisdomLine("الصفحة المكتوبة بيد غير مرتبة تبدو أصدق.", "A page written by an untidy hand reads truer."),
        WisdomLine("شيء حدث وأنت غير مستعد، وتصرفت أفضل من توقعاتك.", "Something happened while you were unprepared, and you handled it better than you expected."),
        WisdomLine("الدفتر يحمل الوقت الذي لا تعرف أين تضعه.", "The notebook takes the time you have nowhere to put."),
        WisdomLine("شيء واحد فهمته اليوم، ولن تفهمه ثانية بالطريقة نفسها.", "One thing you understood today, and will not understand the same way again."),
        WisdomLine("شيء واحد لم تفهمه بعد، وهو يحتاج أن تجلس معه.", "One thing you still do not understand, and it needs sitting with."),
        WisdomLine("ليس كل شيء بحاجة إلى جواب، بعضه يحتاج فقط أن يُكتب.", "Not everything needs an answer. Some things need writing down."),
        WisdomLine("إن نسيت ما كنت ستقوله، فاكتب أنك نسيت.", "If you forgot what you were going to say, write that you forgot."),
        WisdomLine("الكلام الذي تقوله لنفسك في الليل يبقى محتاجًا إلى صفحة.", "What you tell yourself at night still needs a page."),
        WisdomLine("شيء فعلته اليوم وأنت لا تطيقه، ولن يرى أحد هذا التعب.", "Something you did today that you could not stand, and nobody will see that effort."),
        WisdomLine("الصفحة التي لا تعرف كيف تبدأها هي التي فيها السؤال.", "The page you cannot start is the one holding the question."),
        WisdomLine("اكتب اسم الشيء الذي تخاف منه، ثم اتركه.", "Write the name of what scares you, then leave it."),
        WisdomLine("إن قابلك اليوم شخص سيئ، فاكتب ما كنت تريد أن ترد به.", "If someone was awful to you today, write what you wanted to answer."),
        WisdomLine("شيء كان مهمًا صار عاديًا، ولم يلاحظ أحد الوقت الذي أخذه.", "Something was important and became ordinary, and nobody noticed what it took."),
        WisdomLine("الدفتر لا يحتاج كلامًا جميلًا ليكون مفيدًا.", "The notebook needs nothing pretty to be useful."),
        WisdomLine("الصباح كان مثل الأمس، ثم غيّر شيء صغير اليوم.", "The morning was like yesterday, then one small thing changed today."),
        WisdomLine("إن حكيت الحكاية لأحد، فماذا سيقول؟ اكتبه.", "If you told someone the story, what would you say? Write that."),
        WisdomLine("شيء تتمنى أن تتذكره وأنت كبير، اكتبه وهو صغير.", "Something you want to remember when you are old. Write it while it is small."),
        WisdomLine("الصفحة التي تخجل منها هي التي فيها العمل الحقيقي.", "The page you are shy about holds the real work."),
        WisdomLine("إن لم يكن هناك كلام، فاكتب وصف ما حولك.", "If there are no words, describe what is around you."),
        WisdomLine("شيء قاله أحد وما زلت تتذكره، ربما قاله دون أن يقصد.", "Something someone said that you still remember, maybe without meaning to."),
        WisdomLine("الشيء الذي يُكتب في الليل تقرأه في الصباح مختلفًا.", "What you write at night reads differently in the morning."),
        WisdomLine("شيء أخذ منك وقتًا أكثر مما يستحق، وأنت تعرف ذلك وأنت تفعله.", "Something took more time than it deserved, and you knew it while doing it."),
        WisdomLine("لو كان هذا الدفتر شخصًا، فماذا كان سيسألك؟", "If this notebook were a person, what would it ask you?"),
        WisdomLine("شيء تتمنى أن تشرحه لأحد، وتشرحه لنفسك في ذهنك كل يوم.", "Something you want to explain to someone, and you explain it to yourself daily."),
        WisdomLine("لا توجد صفحة تُكتب وحدها، كل واحدة تُحضّر التي بعدها.", "No page writes itself. Each one sets up the next."),
        WisdomLine("شيء يجعلك تشعر أنك جزء من شيء أكبر، ولا يحتاج كلامًا كثيرًا.", "Something makes you feel part of something bigger, and it does not need many words."),
        WisdomLine("إن لم تتذكر شيئًا، فافتح صفحة واجلس.", "If you cannot remember anything, open a page and sit."),
        WisdomLine("شيء غريب رأيته في الطريق، وأنت الوحيد الذي وقف عليه.", "Something strange you saw on the road, and you were the only one who stopped for it."),
        WisdomLine("شيء بسيط يذكّرك أن في الدنيا كرمًا، اكتبه قبل أن تنساه.", "A simple thing reminds you the world has generosity in it. Write it before you forget."),
        WisdomLine("شيء تتمنى ألا تفتحه ثانية، وتاركه في مكانه مغلقًا.", "Something you do not want to open again, left closed where it is."),
        WisdomLine("الدفتر لا يسألك من أنت.", "The notebook does not ask who you are."),
        WisdomLine("شيء شعرت به اليوم ولم يحدث، والإحساس كان حقيقيًا.", "Something you felt today that did not happen, and the feeling was real."),
        WisdomLine("باب الغرفة الذي يصرّ، اكتبه قبل أن تنساه.", "The door that creaks, write it down before you forget."),
        WisdomLine("الكوباية الفاضية على الترابيزة آخر اليوم.", "The empty cup on the table at the end of the day."),
        WisdomLine("شبعت؟ اكتب ما أشبعك.", "Full? Write what filled you."),
        WisdomLine("الحذاء الذي تحبه منذ سنوات، هذا حكاية.", "The shoes you have loved for years are a story."),
        WisdomLine("صوت الهاتف يرن وأنت لا تريد أن تجيب.", "The phone ringing when you do not want to answer."),
        WisdomLine("الكرسي الذي تجلس عليه كل يوم، اكتب عنه سطرًا.", "The chair you sit on daily deserves a line."),
        WisdomLine("مفتاح البيت في جيبك بيفضل يفتكرك.", "The house key in your pocket keeps remembering you."),
        WisdomLine("الشمس اليوم كانت بلون آخر. اكتبه.", "The sun was a different colour today. Write it."),
        WisdomLine("المطر الذي يبدأ وأنت تمشي ليس مثل الذي يبدأ وأنت في البيت.", "Rain that starts while you walk is not the rain that starts while you are home."),
        WisdomLine("الرائحة التي في الشارع بعد المطر.", "The smell in the street after the rain."),
        WisdomLine("اكتب الساعة التي شعرت فيها أن اليوم بدأ.", "Write the hour you felt the day begin."),
        WisdomLine("في نص اليوم فيه وقت محدش بيلاحظه، اكتبه.", "There is a stretch mid-day nobody notices. Write it."),
        WisdomLine("لصباح الجمعة طعم مختلف، إن شعرت به فاكتبه.", "Friday morning tastes different. If you felt it, write it."),
        WisdomLine("أول يوم في الشهر إحساس لوحده.", "The first day of the month is its own feeling."),
        WisdomLine("آخر يوم في الشهر أيضًا.", "The last day of the month too."),
        WisdomLine("اليوم فعلت شيئًا لا تريد أن تفعله، وأنهيته.", "Today you did something you did not want to do, and it is done."),
        WisdomLine("شيء فعلته اليوم وأنت سعيد أنك فعلته، انتبه إليه.", "Something you did today that you are glad you did. Notice it."),
        WisdomLine("شيء قلته اليوم وتندم عليه، ما زال يدور في ذهنك.", "Something you said today and regret is still circling your head."),
        WisdomLine("شيء سمعته اليوم ولن تنساه، حتى لو لم يكن أحد يتحدث معك.", "Something you heard today that you will not forget, even if nobody was talking to you."),
        WisdomLine("اكتب شيئًا رأيته اليوم ولن تقدر أن تصفه.", "Write something you saw today that you cannot describe."),
        WisdomLine("يدك فعلت أشياء اليوم، ولم يشكرها أحد.", "Your hands did things today and nobody thanked them."),
        WisdomLine("رجلك أخذتك إلى مكان اليوم، ربما لم يكن في الخطة.", "Your feet took you somewhere today, maybe not in the plan."),
        WisdomLine("أول شخص كلمته اليوم، وربما نسي أنه كلمك.", "The first person you spoke to today may have already forgotten it."),
        WisdomLine("شخص فكرت فيه اليوم ولم تكلمه، والرقم موجود.", "Someone you thought of today and did not call, and the number is there."),
        WisdomLine("شخص كان يجب أن تكلمه اليوم، واليوم انتهى.", "Someone you should have called today, and the day is over."),
        WisdomLine("شيء كنت ستقوله وأنت في المواصلات، وجلست صامتًا.", "Something you were going to say on the bus, and you stayed quiet."),
        WisdomLine("شيء فكرت فيه وأنت تستحم، وخرجت منه أفضل.", "Something you thought of in the shower, and came out better for it."),
        WisdomLine("وأنت تأكل كان في ذهنك شيء، ولم يعرف به أحد.", "While you ate, something was on your mind and nobody knew."),
        WisdomLine("قبل أن تنام أمس كان في ذهنك شيء، وأنت ما زلت تتذكره.", "Before you slept last night something was on your mind, and you still remember it."),
        WisdomLine("أول شيء فتحته على الهاتف صباحًا لم يكن ما تحتاجه.", "The first thing you opened on your phone this morning was not what you needed."),
        WisdomLine("آخر شيء قرأته قبل أن تنام، ما زال معك.", "The last thing you read before sleeping is still with you."),
        WisdomLine("اكتب شيئًا قرأته ولم تفهمه.", "Write something you read and did not understand."),
        WisdomLine("اكتب شيئًا قرأته وفهمته بعد ذلك.", "Write something you read and understood later."),
        WisdomLine("اكتب شيئًا كتبته ولا تتذكره.", "Write something you wrote and do not remember."),
        WisdomLine("اكتب شيئًا كتبته وأنت صغير.", "Write something you wrote when you were small."),
        WisdomLine("اكتب شيئًا تتمنى أن تكتبه كما كتبه غيرك.", "Write something you wish you had written the way someone else did."),
        WisdomLine("اكتب شيئًا قرأته وقلت لنفسك: هذا أنا.", "Write something you read and thought: that is me."),
        WisdomLine("اكتب شيئًا تتمنى أن يقرأه أحد منك.", "Write something you want someone to read from you."),
        WisdomLine("اكتب شيئًا لن تُريه لنا.", "Write something you will not show us."),
        WisdomLine("اكتب شيئًا إن قرأه أحد فسيفهمك خطأً.", "Write something that would make someone misread you."),
        WisdomLine("هذه الصفحة لا تحتاج عنوانًا.", "This page needs no title."),
        WisdomLine("إن وضعت عنوانًا، فضعه لاحقًا.", "If you put a title, put it later."),
        WisdomLine("اكتب في المنتصف، البداية ليست شرطًا.", "Write in the middle. The beginning is not required."),
        WisdomLine("ابدأ من الشيء الذي له أسبوع في ذهنك.", "Start with the thing that has been in your head for a week."),
        WisdomLine("اكتب الشيء الذي لا تعرف كيف تسميه.", "Write the thing you cannot name."),
        WisdomLine("اكتب الشيء الذي له اسم ولا تريد أن تقوله.", "Write the thing that has a name and you do not want to say it."),
        WisdomLine("اكتب الشيء الذي حدث أمس وما زلت تفكر فيه.", "Write the thing that happened yesterday and you are still thinking about."),
        WisdomLine("اكتب شيئًا تتمنى أن تفهمه أفضل.", "Write something you want to understand better."),
        WisdomLine("اكتب شيئًا فهمته خطأً مدة طويلة.", "Write something you understood wrong for a long time."),
        WisdomLine("اكتب شيئًا كنت متأكدًا منه ثم لم تعد متأكدًا.", "Write something you were sure of and now are not."),
        WisdomLine("اكتب شيئًا تتمنى أن تتأكد منه.", "Write something you want to check."),
        WisdomLine("اكتب شيئًا تتمنى أن تتركه دون تأكيد.", "Write something you want to leave unchecked."),
        WisdomLine("اكتب شيئًا تريد أن تسأل عنه أحدًا.", "Write something you want to ask someone about."),
        WisdomLine("اكتب السؤال الذي تحاول أن تجيب عنه منذ مدة.", "Write the question you have been trying to answer for a while."),
        WisdomLine("اكتب جواب كنت خايف منه وطلع صح.", "Write an answer you feared that turned out right."),
        WisdomLine("اكتب شيئًا اكتشفته عن مكان تحبه.", "Write something you discovered about a place you love."),
        WisdomLine("اكتب شيئًا كنت تظنه عيبًا فيك وصار ميزة.", "Write something you thought was a flaw and became a strength."),
        WisdomLine("اكتب شيئًا تتمنى أن تكف عن قوله لنفسك.", "Write something you want to stop telling yourself."),
        WisdomLine("اكتب شيئًا تقوله لنفسك وأنت خائف.", "Write something you tell yourself when you are afraid."),
        WisdomLine("اكتب شيئًا سمعته وصدقته فورًا.", "Write something you heard and believed at once."),
        WisdomLine("اكتب شيئًا تتمنى أن تذهب إليه ثانية.", "Write somewhere you want to go again."),
        WisdomLine("اكتب شيئًا تتمنى أن تفعله قبل أن تنام.", "Write something you want to do before you sleep."),
        WisdomLine("اكتب شيئًا كنت تنوي فعله ومنعت نفسك عنه.", "Write something you planned to do and stopped yourself."),
        WisdomLine("اكتب شيئًا كنت تنوي ألا تفعله وفعلته.", "Write something you planned not to do and did."),
        WisdomLine("اكتب شيئًا فعلته لأن أحدًا طلبه.", "Write something you did because someone asked."),
        WisdomLine("اكتب شيئًا رفضته وأنت مرتاح.", "Write something you refused and feel fine about."),
        WisdomLine("اكتب شيئًا وافقت عليه ولا تعرف لماذا.", "Write something you agreed to and do not know why."),
        WisdomLine("اكتب شيئًا تتمنى أن توافق عليه ولا تقدر.", "Write something you want to agree to and cannot."),
        WisdomLine("اكتب أول مرة حسّيت إنك صغير.", "Write the first time you felt small."),
        WisdomLine("اكتب أول مرة فعلت شيئًا أعجبك.", "Write the first time you made something you liked."),
        WisdomLine("اكتب أول مرة قال لك أحد إنك جيد في شيء.", "Write the first time someone told you that you were good at something."),
        WisdomLine("اكتب آخر مرة ضحكت من قلبك.", "Write the last time you laughed from your chest."),
        WisdomLine("اكتب آخر مرة قلت لأحد إنك تحبه.", "Write the last time you told someone you love them."),
        WisdomLine("اكتب آخر مرة فعلت شيئًا وحدك وأنت سعيد.", "Write the last time you did something alone and were glad."),
        WisdomLine("اكتب آخر مرة خرجت من البيت ولم ترد أن تعود.", "Write the last time you left home and did not want to return."),
        WisdomLine("اكتب آخر مرة رجعت البيت وانت مرتاح.", "Write the last time you came home and felt relief."),
        WisdomLine("اكتب آخر مرة قعدت لوحدك ومبسوط.", "Write the last time you sat alone and were happy."),
        WisdomLine("اكتب آخر مرة مسكت نفسك عن الكلام.", "Write the last time you stopped yourself from speaking."),
        WisdomLine("اكتب آخر مرة قلت الحقيقة وانت خايف.", "Write the last time you told the truth while afraid."),
        WisdomLine("اكتب آخر مرة كدبت ومحدش عرف.", "Write the last time you lied and nobody knew.")
    )

    /** Version 2 material: batch 3, the lines that survived the both-language check. */
        private val curatedV2Extra: List<WisdomLine> = listOf(
        WisdomLine("المصباح الذي يرتعش في المطبخ، اكتبه قبل أن يتغير.", "The bulb that flickers in the kitchen. Write it before it gets changed."),
        WisdomLine("شيء واحد اليوم كان أفضل من الأمس، مهما كان صغيرًا.", "One thing today was better than yesterday, however small."),
        WisdomLine("الكلام الذي قلته في الهاتف وندمت عليه، اتركه على الورق وأغلقه.", "The thing you said on the phone and regretted. Put it on paper and close it."),
        WisdomLine("السيارة التي مرت بجانبك وأنت تنتظر، لن يتذكرها أحد غيرك.", "The car that passed while you waited. Nobody will remember it but you."),
        WisdomLine("اكتب الاسم الذي ما زلت تتذكره من المدرسة.", "Write the name you still remember from school."),
        WisdomLine("حين يسألك أحد كيف حالك، فاكتب الإجابة الحقيقية هنا أولًا.", "When someone asks how you are, write the real answer here first."),
        WisdomLine("الشيء الذي ضحكت عليه وحدك، هذا يستحق سطرًا.", "The thing you laughed at alone is worth a line."),
        WisdomLine("اكتب ما كان في ذهنك وأنت واقف في الصف.", "Write what was in your head while you stood in the queue."),
        WisdomLine("الشرفة تُريك أشياء في البيت لا تراها من الداخل.", "The balcony sees things about the flat that you cannot see from inside."),
        WisdomLine("مرة سكتّ وانت عارف إنك صح، والسكوت كان أهدى.", "Once you stayed quiet knowing you were right, and the quiet was calmer."),
        WisdomLine("الراتب انتهى مبكرًا هذا الشهر. اكتب ما تغيّر.", "The money ran out early this month. Write what changed."),
        WisdomLine("الشارع الذي تمشي فيه كل يوم، فيه تفصيلة لم ترها بعد.", "The street you walk every day has a detail you have not seen yet."),
        WisdomLine("شخص تذكرك بلا مناسبة، اكتب هذا.", "Someone remembered you for no occasion. Write that down."),
        WisdomLine("الليل يكون أهدأ بعد أن ينام الناس، والكلام يخرج أفضل.", "The night gets quieter after everyone sleeps, and the words come out better."),
        WisdomLine("شيء كنت تراه عاديًا، وتبيّن أنه هو الذي فرق.", "Something you thought was ordinary turned out to be the thing that mattered."),
        WisdomLine("الطعام الذي صنعته وحدك أول مرة، اكتب طعمه.", "The food you cooked alone for the first time. Write how it tasted."),
        WisdomLine("هناك من يبقى معك دون أن تقول شيئًا، اكتب اسم واحد منهم.", "Some people stay with you without saying anything. Write one of their names."),
        WisdomLine("اكتب المكان الذي تشعر فيه أن الوقت يمشي أسرع.", "Write the place where time moves faster for you."),
        WisdomLine("الرسالة التي كتبتها ومسحتها، اكتبها هنا بدلًا منها.", "The message you typed and deleted. Write it here instead."),
        WisdomLine("الغرفة تبدو مختلفة حين ترتبها، والنفس يكون مختلفًا.", "A room looks different when you tidy it, and your breathing changes with it."),
        WisdomLine("شيء صغير فعلته وأنت متضايق، وهو الذي جعل اليوم يمضي.", "A small thing you did while upset is what got the day through."),
        WisdomLine("صوت المفتاح في الباب حين يعود أحد إلى البيت. اكتبه.", "The sound of the key when someone comes home. Write it."),
        WisdomLine("مرة حسّيت فيها إنك كبير بجد، ومحستش إنك جاهز.", "Once you felt properly grown up and did not feel ready."),
        WisdomLine("الشيء الذي تؤجله منذ أسبوع، اكتب ما يجعله ثقيلًا.", "The thing you have put off for a week. Write what makes it heavy."),
        WisdomLine("في يوم من الأيام ستفتقد هذا المشوار الطويل. اكتبه الآن.", "One day you will miss this long commute. Write it now."),
        WisdomLine("مرة كنت سببًا في أن يضحك أحد، ولم يحدث شيء آخر اليوم.", "Once you were the reason someone laughed, and nothing else happened that day."),
        WisdomLine("الغرفة التي فيها الكتب التي لم تقرأها، اكتب كتابًا واحدًا ستبدأه.", "The room with the books you have not read. Write one you will start."),
        WisdomLine("القهوة التي شربتها بسرعة وأنت خارج، اكتبها.", "The coffee you drank too fast on the way out. Write it."),
        WisdomLine("وأنت صغير كان أحد يحكي لك حكاية، وأنت ما زلت تتذكر الصوت.", "As a child someone told you a story, and you still remember the voice."),
        WisdomLine("الهاتف ينقطع والإحساس الذي بعده، اكتبه.", "The phone dies and the feeling after. Write it."),
        WisdomLine("شيء في البيت مكسور منذ شهور ولم يصلحه أحد. اكتبه.", "Something in the flat has been broken for months and nobody fixed it. Write it."),
        WisdomLine("اكتب الجملة التي تقولها وأنت تواسي أحدًا، وأنت نفسك تتمنى أن تسمعها.", "Write the sentence you use to comfort someone, the one you wish you heard."),
        WisdomLine("الشمس حين تدخل من النافذة على الأرض، اكتب الساعة كم.", "When the sun comes in through the window onto the floor, write the hour."),
        WisdomLine("شخص ترك مكانه وما زلت تتذكره، والمكان لا يتذكره.", "Someone left their place and you still remember them, and the place does not."),
        WisdomLine("الملابس التي تحبها تظهر عليها الأيام، وهذا ليس عيبًا.", "The clothes you love show the years on them, and that is not a flaw."),
        WisdomLine("اكتب ما كنت تتمنى أن تفعله اليوم ولم يحدث.", "Write what you wanted to do today that did not happen."),
        WisdomLine("حين تجيء لتكتب ولا تجد شيئًا، فاكتب أن اليوم كان عاديًا.", "When there is nothing to write, write that today was ordinary."),
        WisdomLine("مرة اعتذرت وأنت غير مقتنع، وفعلت ذلك لتنتهي.", "Once you apologised without meaning it, to end it."),
        WisdomLine("الصوت الذي يوقظك صباحًا، اكتبه بالتفصيل.", "The sound that wakes you in the morning. Write it in detail."),
        WisdomLine("شيء كنت تحبه وتركته، وما زلت تتذكره بحنان.", "Something you used to love and left, and you still remember it warmly."),
        WisdomLine("في كلام بيتقال في المواصلات ومحدش بيسمعه. اكتبه.", "There are words said on public transport that nobody hears. Write them."),
        WisdomLine("مرة شعرت أنك في المكان الصحيح، ولم تحاول أن تفسر لماذا.", "Once you felt you were in the right place, and did not try to explain it."),
        WisdomLine("الشيء الذي تفعله لإرضاء أحد، اكتبه.", "The thing you do to please someone. Write it."),
        WisdomLine("أصغر شيء في غرفتك هو الذي تحبه أكثر من الجميع.", "The smallest thing in your room is the one you love most."),
        WisdomLine("الطبق الذي تصنعه حين تكون ضجرًا. اكتبه.", "The dish you make when you are fed up. Write it."),
        WisdomLine("اكتب ما كنت تتمنى أن تقوله في المقابلة ولم تقله.", "Write what you wanted to say in the interview and did not."),
        WisdomLine("شيء صغير فعلته اليوم وجعل أحدًا يرتاح. اكتبه.", "Something small you did today that made someone else easier. Write it."),
        WisdomLine("شيء تخاف أن تبدأه لأنه قد ينجح، والخوف من النجاح ليس عيبًا.", "Something you are afraid to start because it might work, and that fear is not a flaw."),
        WisdomLine("الرائحة التي تذكّرك بشخص. اكتبها.", "The smell that reminds you of someone. Write it."),
        WisdomLine("يوم قعدت فيه لوحدك ومحستش بالوحدة، ومحدش كان محتاج يعرف.", "A day alone that did not feel lonely, and nobody needed to know."),
        WisdomLine("الشيء الذي تشعر أنك يجب أن تعرفه ولا تعرفه، اكتبه.", "The thing you feel you should know and do not. Write it."),
        WisdomLine("النافذة التي تجلس بجانبها كل يوم، اكتب ما يظهر منها.", "The window you sit by every day. Write what shows through it."),
        WisdomLine("مرة نجحت فيها ولم تشعر بشيء، وهذا ليس غريبًا كما تشعر.", "Once you succeeded and felt nothing, and that is not as strange as it feels."),
        WisdomLine("الشيء الذي يحدث كل جمعة في بيتكم. اكتبه.", "The thing that happens every Friday at your place. Write it."),
        WisdomLine("اكتب ما تتمنى أن تغيّره في طريقة كلامك.", "Write what you want to change about the way you talk."),
        WisdomLine("الولد الذي يلعب في الشارع تحت، اكتب الصوت.", "The kid playing in the street below. Write the sound."),
        WisdomLine("شيء انتظرته كثيرًا وخرج على غير ما فكرت، وأخذ وقتًا حتى فهمت.", "Something you waited a long time for came out different, and it took a while to see."),
        WisdomLine("الكرسي في الشرفة الذي لا يجلس عليه أحد. اكتبه.", "The chair on the balcony nobody sits on. Write it."),
        WisdomLine("شيء تشعر به ولا تعرف كيف تسميه. اكتب شكله.", "Something you feel and cannot name. Write what it looks like."),
        WisdomLine("طريق تحب أن تمشيه بلا سبب، وأقصر طريق ليس مهمًا.", "A road you like walking for no reason, and it is not the short way."),
        WisdomLine("الساعة التي تبدو فيها الغرفة أوسع. اكتبها.", "The hour when the room looks bigger. Write it."),
        WisdomLine("اكتب ما كنت تخاف أن تقوله في البداية ولم تقله لأحد.", "Write what you were afraid to say at first and never told anyone."),
        WisdomLine("الأب الذي يبقى صامتًا في العزائم، اكتبه.", "The father who stays quiet at family gatherings. Write him."),
        WisdomLine("مرة بكيت من الضحك، ولم يفهم أحد لماذا.", "Once you cried from laughing, and nobody understood why."),
        WisdomLine("الشيء الذي تشعر أنه سينتهي قريبًا، اكتبه وأنت ما زلت فيه.", "The thing you feel is about to end. Write it while it lasts."),
        WisdomLine("شخص يعمل معك وتحبه، ولن تقول له في العمل.", "Someone you work with that you like, and you will not say it at work."),
        WisdomLine("السلم الذي تصعده كل يوم، اكتب الدرجة التي تتعب عندها.", "The stairs you climb daily. Write the step where you get tired."),
        WisdomLine("مرة قلت لأ ومحستش بذنب، وخدت وقتك بعدها.", "Once you said no and felt no guilt, and it took you a while after."),
        WisdomLine("الشيء الذي تحبه في الصيف. اكتبه.", "The thing you love about summer. Write it."),
        WisdomLine("شخص تحبه وبينكما مسافة، والمسافة صارت جزءًا من العلاقة.", "Someone you love across a distance, and the distance became part of it."),
        WisdomLine("المال الذي صرفته على شيء غير مهم وأنت سعيد. اكتبه.", "The money you spent on something pointless and were glad about. Write it."),
        WisdomLine("مرة كنت صريحًا أكثر من اللازم، وكنت تحتاج أن تكون كذلك.", "Once you were too blunt, and you needed to be."),
        WisdomLine("شيء صغير تفعله كل يوم ولا يراه أحد. اكتبه.", "A small thing you do daily that nobody sees. Write it."),
        WisdomLine("اكتب الجملة التي تتذكرها من شخص غير موجود.", "Write the sentence you remember from someone who is gone."),
        WisdomLine("اللحظة التي تشعر فيها أن اليوم انتهى. اكتبها.", "The moment you feel the day is over. Write it."),
        WisdomLine("الملابس التي في الخزانة ولا تلبسها، اكتب واحدة منها ولماذا.", "The clothes in the wardrobe you never wear. Write one and why."),
        WisdomLine("شخص قال لك شيئًا غيّر رأيك، ولا تتذكر من هو.", "Someone said something that changed your mind, and you do not remember who."),
        WisdomLine("الشيء الذي تخاف أن تقوله لمن تحبه. اكتبه.", "The thing you are afraid to tell someone you love. Write it."),
        WisdomLine("وأنت داخل من الخارج، صوت البيت يفتح شيئًا في صدرك.", "Coming in from outside, the sound of home opens something in your chest."),
        WisdomLine("اكتب ما كنت تتمنى أن يفعله لك أحد ولم يفعله.", "Write what you wish someone had done for you and nobody did."),
        WisdomLine("شيء كنت تظن أنه سيفرق وخرج غير فارق. اكتبه.", "Something you thought would matter and did not. Write it."),
        WisdomLine("مرة جلست مع أحد صامتين ولم يكن محرجًا، وكان الصمت مريحًا.", "Once you sat in silence with someone and it was not awkward, it was restful."),
        WisdomLine("وأنت راجع متأخرًا رأيت شيئًا في الشارع، والشارع كان فارغًا.", "Coming home late you saw something on the street, and the street was empty."),
        WisdomLine("مرة خسرت شخصًا ولم تحاول أن تعيده، وكان ذلك قرارًا دون أن تنتبه.", "Once you lost someone and did not try to get them back, and that was a decision you did not notice making."),
        WisdomLine("الشيء الذي تشعر أنه سيبقى معك طول العمر. اكتبه.", "The thing you feel will stay with you for life. Write it."),
        WisdomLine("الكلام الذي تحفظه دون أن تحاول. اكتبه.", "The words you know by heart without trying. Write them."),
        WisdomLine("مرة شعرت أنك لا تحتاج أحدًا، وكان ذلك إحساسًا مؤقتًا.", "Once you felt you needed nobody, and it was temporary."),
        WisdomLine("الغرفة التي تشعر فيها أنك هادئ. اكتبها.", "The room where you feel calm. Write it."),
        WisdomLine("شيء فعلته وأنت خائف، ولم يحدث شيء بعده.", "Something you did scared, and nothing happened after."),
        WisdomLine("شيء في شكلك تخجل منه، اكتبه.", "Something about how you look you are embarrassed by. Write it."),
        WisdomLine("مرة كنت لوحدك في مكان مزدحم، والزحمة كانت مريحة.", "Once you were alone in a crowded place, and the crowd was a comfort."),
        WisdomLine("الشيء الذي تشعر أنه يأخذ منك وقتًا ولا تعرف كيف تتركه. اكتبه.", "The thing taking your time that you cannot leave. Write it."),
        WisdomLine("شخص كان يخاف عليك دون أن يقول، وعرفت بعد ذلك.", "Someone worried about you without saying, and you found out later."),
        WisdomLine("يوم لم يكن فيه شيء على الإطلاق، وأنت سعيد به لسبب غير واضح.", "A day with nothing in it, and you were happy with it for an unclear reason."),
        WisdomLine("شيء تفعله وأنت تمشي في الشارع ولا يلاحظه أحد. اكتبه.", "Something you do while walking that nobody notices. Write it."),
        WisdomLine("مرة قلت الحقيقة وندمت قليلًا، ولو عدت لقلتها ثانية.", "Once you told the truth and regretted it a little, and you would say it again."),
        WisdomLine("الشيء الذي يجعلك تعود إلى البيت مبكرًا. اكتبه.", "The thing that makes you go home early. Write it."),
        WisdomLine("في طريقة كلام الناس عندكم شيء تحبه، ولن تعرف كيف تشرحه لأحد من خارجها.", "There is something you love in how people around you talk, and you cannot explain it to an outsider."),
        WisdomLine("اكتب ما كنت تتمنى أن تفعله قبل أن تكبر.", "Write what you wanted to do before you grew up."),
        WisdomLine("شيء كنت تحبه وأنت صغير ونسيته. اكتبه.", "Something you loved as a kid that you forgot. Write it."),
        WisdomLine("شخص ساندك ولم تقل له شكرًا، وهو لا ينتظر.", "Someone backed you and you never thanked them, and they are not waiting for it."),
        WisdomLine("الشيء الذي يجعلك تدرك أن اليوم ليس مثل الأمس. اكتبه.", "The thing that makes today unlike yesterday. Write it."),
        WisdomLine("مرة عرفت فيها أنك تغيّرت، ولم يحدث شيء لتعرف.", "Once you realised you had changed, and nothing happened to make you realise."),
        WisdomLine("الشيء الذي تخاف أن تفقده في البيت. اكتبه.", "The thing at home you are afraid to lose. Write it."),
        WisdomLine("شخص يسألك أسئلة تحب أن تجيب عنها، وتنتظر السؤال التالي.", "Someone asks questions you like answering, and you wait for the next one."),
        WisdomLine("مرة كنت تحتاج من يسمعك ولم يسمع أحد، وهذا علّمك أن تسمع نفسك.", "Once you needed to be heard and nobody listened, and it taught you to listen to yourself."),
        WisdomLine("الشيء الذي تفعله وأنت منتظر. اكتبه.", "The thing you do while waiting. Write it."),
        WisdomLine("مرة حسّيت إنك رجعت طفل، ومحستش بالخجل.", "Once you felt like a child again, and felt no shame."),
        WisdomLine("في العائلة شيء يحدث ولا يتكلم عنه أحد، وكلهم يعرفونه.", "Something in the family happens and nobody talks about it, and everyone knows."),
        WisdomLine("اليوم في الصباح، كانت مكنسة الجيران بداية يوم أحد.", "This morning the neighbour's vacuum was the start of someone's day."),
        WisdomLine("في الصف عند الفرن، حكى أحد حكاية وسمعتها كلها.", "In the bakery queue someone told a story and you heard all of it."),
        WisdomLine("آخر الشهر دفعت الفاتورة، وأنت تعرف أن شيئًا تغيّر فيك.", "At the end of the month you paid the bill, knowing something in you had changed."),
        WisdomLine("وجوه كثيرة رأتها مرآة المصعد اليوم، ومنها وجهك.", "A lot of faces in the lift mirror today, yours among them."),
        WisdomLine("شخص سلّم عليك وأنت لا تتذكره، وابتسمت له على أي حال.", "Someone greeted you and you did not remember them, and you smiled anyway."),
        WisdomLine("بقالك فترة بتحمل شنطة تقيلة من غير سبب واضح.", "For a while now you carry a heavy bag for no clear reason."),
        WisdomLine("في الأتوبيس أحد نائم وأنت تشعر أنك مسؤول عنه.", "On the bus someone sleeps and you feel responsible for them."),
        WisdomLine("شربت الشاي في كوباية بلاستيك وانت واقف، وده كان كفاية.", "You drank tea from a plastic cup standing up, and that was enough."),
        WisdomLine("العمل اليوم كان كثيرًا ولم يره أحد. اكتبه.", "Today's work was a lot and nobody saw it. Write it."),
        WisdomLine("أول لقب اتقالك في الشغل، افتكره.", "Your first title at work. Remember it."),
        WisdomLine("سألوك سؤال في العيلة، وانت غيّرت الموضوع بسرعة.", "They asked you a question at the family gathering and you changed the subject fast."),
        WisdomLine("الغداء كان جيدًا اليوم ولم يقل أحد شيئًا.", "Lunch was good today and nobody said anything."),
        WisdomLine("شخص وعدك بشيء ونسي، وأنت ما زلت تنتظر.", "Someone promised you something and forgot, and you are still waiting."),
        WisdomLine("فلوس كنت هتصرفها وحوشتها، اكتب إحساسك.", "Money you were about to spend and saved instead. Write the feeling."),
        WisdomLine("في العزايم بتقعد في مكان واحد وبتبص على الباب.", "At family gatherings you sit in one spot and watch the door."),
        WisdomLine("شخص ضحك على نكتة قديمة فضحكت من أجله.", "Someone laughed at an old joke and you laughed for them."),
        WisdomLine("أغنية سمعتها في سيارة الأجرة ولا تعرف اسمها.", "A song you heard in a taxi and cannot name."),
        WisdomLine("شبشب تحبه ويتلف قليلًا كل سنة.", "Slippers you love, falling apart a little every year."),
        WisdomLine("أول مرة تلاحظ المطر على التكييف، سجلها.", "Rain on the air conditioner, noticed for the first time. Note it."),
        WisdomLine("بينك وبين أحد شيء تغيّر دون كلام.", "Between you and someone, something changed without words."),
        WisdomLine("مشوار تذهب إليه ماشيًا وأنت تحسب شيئًا.", "A walk you take while calculating something."),
        WisdomLine("في العمل أخذ أحد الفضل، وأنت سكتت.", "At work someone took the credit and you stayed quiet."),
        WisdomLine("ثالث قهوة اليوم، اكتب لماذا.", "Third coffee today. Write why."),
        WisdomLine("بياع الخضار عارف اسمك من زمان.", "Your vegetable seller has known your name for years."),
        WisdomLine("في واتساب رسالة قديمة ما زلت تفتحها.", "In WhatsApp there is an old message you still keep open."),
        WisdomLine("أحد من العائلة يسأل عنك كل عيد، ولا تعرف كيف تجيب.", "A relative asks about you every holiday and you never know what to say."),
        WisdomLine("صورة في تليفونك ومحدش شافها.", "A photo on your phone nobody has seen."),
        WisdomLine("أول مرة فعلت شيئًا وحدك دون مساعدة، تذكرها.", "Your first time doing something alone with no help. Remember it."),
        WisdomLine("كلام قلته في العيد ولم تقصده.", "Words you said at the holiday without meaning them."),
        WisdomLine("شخص قال لك إنك تغيّرت، وأنت غير متأكد.", "Someone said you had changed, and you are not sure."),
        WisdomLine("هدية اشتريتها ومحدش استلمها.", "A gift you bought and nobody received."),
        WisdomLine("شرفة تضع فيها أشياء ولا تجلس فيها.", "A balcony where you store things and never sit."),
        WisdomLine("شخص يسلّم عليك من بعيد ولا تعرف كيف تكمل.", "Someone waves from a distance and you do not know how to continue."),
        WisdomLine("يوم مكنش فيه نت، وانت ارتحت.", "A day with no internet, and you felt relief."),
        WisdomLine("الكلب الذي ينبح كل ليلة في الوقت نفسه.", "Every night a dog barks at the same time."),
        WisdomLine("في المستشفى بتشوف وشوش وتخاف تسأل.", "In a hospital you see faces and are afraid to ask."),
        WisdomLine("فرح اتعزمت عليه ومروحتش.", "A wedding you were invited to and did not attend."),
        WisdomLine("كلام بيتقال في التليفون بعد السلام.", "Words said on the phone after the greeting."),
        WisdomLine("شخص كان صعبًا عليك ثم صار سهلًا.", "Something used to be hard on you and became easy."),
        WisdomLine("شخص شكرك على شيء نسيته.", "Someone thanked you for something you forgot."),
        WisdomLine("عمل تفعله بسرعة وتخاف أن يظهر.", "Work you do fast and are afraid will show."),
        WisdomLine("عدة في المطبخ ومحدش بيستخدمها.", "A kitchen tool nobody uses."),
        WisdomLine("أول راتب أخذته، اكتب أول شيء اشتريته.", "Your first salary. Write the first thing you bought."),
        WisdomLine("شخص يرسل لك رسائل طويلة ولا تقرأها.", "Someone sends you long messages and you do not read them."),
        WisdomLine("القعدة على السطوح آخر النهار.", "Sitting on the roof at the end of the day."),
        WisdomLine("كلام بتحضّره في دماغك للمقابلة.", "Words you rehearse for the interview."),
        WisdomLine("شخص نسيك وسط الزحام وأنت واقف.", "Someone forgot you in the crowd while you were standing there."),
        WisdomLine("الشتاء الذي يجعل الناس يقتربون من بعضهم.", "Winter that makes people move closer together."),
        WisdomLine("خطأ فعلته وعرفته لاحقًا.", "A mistake you made and only learned about later."),
        WisdomLine("شخص يسألك نصيحة ولا يأخذ بها.", "Someone asks your advice and does not take it."),
        WisdomLine("الساعة التي تنظر فيها إلى الهاتف بلا سبب.", "The hour you check your phone for no reason."),
        WisdomLine("الكرسي في المستشفى الذي تجلس عليه ساعات.", "The hospital chair you sit in for hours."),
        WisdomLine("شخص قال فيك كلمة جميلة وأنت لا تصدق.", "Someone said something kind and you did not believe it."),
        WisdomLine("الغرفة التي تغلق بابها لتتنفس.", "The room you close the door on to breathe."),
        WisdomLine("الكلام الذي يُقال في سيارة الأجرة ولا يتكرر.", "What is said in a taxi and never repeated."),
        WisdomLine("شخص من زمان ما زال يتذكر تفصيلة عنك.", "Someone from long ago still remembers a detail about you."),
        WisdomLine("الشيء الذي تشتريه كل أسبوع من المكان نفسه.", "The thing you buy every week from the same place."),
        WisdomLine("أول يوم في عمل جديد، اكتب ما تحتاجه في المرة القادمة.", "A first day at a new job. Write what you need next time."),
        WisdomLine("شخص يسألك عن أخبارك وأنت تحكي نصفها.", "Someone asks your news and you tell half of it."),
        WisdomLine("الشيء الذي تفكر فيه وأنت في الحمام.", "The thing you think about in the bathroom."),
        WisdomLine("الكلمة التي قلتها لأخيك وسكت عنها.", "The word you said to your sibling that they let pass."),
        WisdomLine("المال الذي لا تعرف أين يُصرف.", "The money you cannot account for."),
        WisdomLine("شخص يصرخ في الشارع وأنت لا تعرف لماذا.", "Someone shouts in the street and you do not know why."),
        WisdomLine("طلب شيء ما زال يخيفك، ولا تعرف كيف تطلبه.", "Asking for something still scares you, and you do not know how to ask."),
        WisdomLine("الولد الذي يبيع المناديل عند الإشارة.", "The kid selling tissues at the traffic light."),
        WisdomLine("الشيء الذي تفعله وأنت تفكر في شيء آخر.", "The thing you do while thinking about something else."),
        WisdomLine("حد قالك \"انا فاهمك\" وأنت تعرف أنه لا يفهم.", "Someone said they understand and you know they do not."),
        WisdomLine("فخور بشيء ولا يعرف به أحد.", "Proud of something and nobody knows about it."),
        WisdomLine("الحد الذي بين العمل والبيت في الطريق.", "The border between work and home, on the road."),
        WisdomLine("شيء كنت متأكدًا أنه سيحدث ولم يحدث.", "Something you were certain would happen and did not."),
        WisdomLine("شخص يسأل عنك وأنت لا تريد أن تجيب.", "Someone checks on you and you do not want to answer."),
        WisdomLine("الشيء الذي تفعله حين تكون وحدك في البيت.", "The thing you do when you are alone at home."),
        WisdomLine("الكلام الذي تحتاجه من نفسك ولا تقوله.", "The words you need from yourself and do not say."),
        WisdomLine("شخص يترك لك مكانًا في الجلسة.", "Someone saves you a seat."),
        WisdomLine("شيء يجعلك تصمت في وسط كلامك.", "Something makes you go quiet mid-sentence."),
        WisdomLine("الملابس التي تضعها في حقيبة ولا تلبسها.", "The clothes you pack and never wear."),
        WisdomLine("شخص يتصل بك وأنت ترى الرنين ولا تجيب.", "Someone calls and you watch it ring without answering."),
        WisdomLine("باب يُفتح بسرعة، ويدك تكون أسرع.", "A door that opens fast, and your hand gets there first."),
        WisdomLine("العمل الذي تفعله وأنت غير مقتنع به.", "The work you do without believing in it."),
        WisdomLine("حد بيسألك \"انتَ مين؟\" وأنت تحاول أن تشرح.", "Someone asks who you are and you try to explain."),
        WisdomLine("طريق بتلفه وتيجي من ناحية تانية من غير سبب.", "A road you go around and come from the other side for no reason."),
        WisdomLine("الكلام الذي تحفظه لتقوله في يوم.", "The words you keep memorised for one day."),
        WisdomLine("شخص يأخذ برأيك ويعمل به.", "Someone takes your opinion and acts on it."),
        WisdomLine("شيء يُفترض أن تكون سعيدًا به وأنت لست سعيدًا.", "Something you should be happy about and are not."),
        WisdomLine("المكالمة التي أغلقتها بسرعة وندمت.", "The call you ended quickly and regretted."),
        WisdomLine("شيء يجعلك تشعر أن البيت كبير.", "Something makes the flat feel big."),
        WisdomLine("حد بيقولك \"خد وقتك\" وانت واخد وقت أكتر من اللازم.", "Someone says take your time and you take too much of it."),
        WisdomLine("الكلام الذي يُقال وأنت تنتظر المصعد.", "What is said while waiting for the lift."),
        WisdomLine("الشيء الذي تفعله كي لا تبدو سيئًا.", "The thing you do so you do not look bad."),
        WisdomLine("شخص يسألك عن شيء وأنت تكذب نصف كذبة.", "Someone asks and you tell half a lie."),
        WisdomLine("شيء تفكر فيه وأنت تصلي.", "Something you think about while praying."),
        WisdomLine("العمل الذي تحبه ولا يعرف أحد أنك تحبه.", "The work you love and nobody knows you love it."),
        WisdomLine("رسالة بتوصل ومحدش بيرجع بعدها.", "A message arrives and nobody comes back after it."),
        WisdomLine("شيء يجعلك تنظر إلى الساعة كل قليل.", "Something makes you check the clock every few minutes."),
        WisdomLine("الكلام الذي تقوله لابنك أو لأخيك الصغير.", "The words you say to your kid or younger sibling."),
        WisdomLine("شخص يسألك عن ماضيك وأنت تختصر.", "Someone asks about your past and you summarise."),
        WisdomLine("شيء يجعلك تفتح النور وأنت داخل.", "Something makes you turn the light on as you enter."),
        WisdomLine("عمل تفعله وأنت تفكر أن تتركه.", "Work you do while thinking of leaving it."),
        WisdomLine("حد بيقولك \"انتَ زي أبوك\" وأنت لا تعرف أتحزن أم تفرح.", "Someone says you are like your father and you cannot tell if it is a compliment."),
        WisdomLine("شيء يجعلك تُغلق الهاتف في وجه أحد.", "Something makes you end a call on someone."),
        WisdomLine("الكلام الذي يُقال في العائلة بعد أن يمضي أحد.", "What the family says after someone leaves."),
        WisdomLine("سؤال عن الفلوس، وانت بتغير الموضوع.", "A question about money, and you change the subject."),
        WisdomLine("شيء تفعله كل خميس.", "The thing you do every Thursday."),
        WisdomLine("شخص يتذكر تفاصيلك وأنت تتذكر اسمه بصعوبة.", "Someone remembers your details and you barely remember their name."),
        WisdomLine("الكلام الذي تحتاجه وأنت راجع من العمل.", "The words you need on the way home from work."),
        WisdomLine("شيء يجعلك تشعر أنك لست هنا.", "Something makes you feel you are not here."),
        WisdomLine("حد بيسألك \"بتعمل إيه في حياتك؟\" وانت بتفكر.", "Someone asks what you do with your life and you think about it."),
        WisdomLine("العمل الذي تفعله وأنت تنتظر رد أحد.", "The work you do while waiting for someone's answer."),
        WisdomLine("الآن، وأنت تفتح الدفتر، هناك شيء جاء بك.", "Right now, opening the notebook, something brought you here."),
        WisdomLine("شخص يقول لك سرًا ولا يطلب منك أن تحفظه.", "Someone tells you a secret and does not ask you to keep it."),
        WisdomLine("الكلام الذي يُقال في المشاجرة ولا يُنسى.", "What is said in a fight and does not get forgotten."),
        WisdomLine("الشيء الذي تفعله لتخفي تعبك.", "The thing you do to hide how tired you are."),
        WisdomLine("شخص يسلّم عليك بالسلام الذي تحبه.", "Someone greets you the way you like to be greeted."),
        WisdomLine("شيء يجعلك تخرج من البيت مبكرًا.", "Something makes you leave home early."),
        WisdomLine("العمل الذي تفعله ولا يراه أحد غيرك.", "The work only you can see."),
        WisdomLine("حد بيسألك \"لسه فاكر؟\" وانت فاكر أكتر منه.", "Someone asks if you still remember, and you remember more than they do."),
        WisdomLine("الكلام الذي تقوله وأنت تشكر أحدًا.", "The words you use when you thank someone."),
        WisdomLine("بعد أن يمضي الجميع، تبقى جالسًا.", "After everyone leaves, you stay sitting."),
        WisdomLine("شخص يترك الباب مفتوحًا خلفك.", "Someone leaves the door open behind you."),
        WisdomLine("الشيء الذي تفعله حين تشعر أنك تأخرت.", "The thing you do when you feel you are late."),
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
