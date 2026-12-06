# Lampo Note: encouragement system design

Written for a journaling app. The mechanics are borrowed from Duolingo's public
design and research write-ups; the unit of progress is changed from "lesson
completed" to "words written", because the user writes, he does not study a
language.

## What Duolingo actually does, and why it works

| Mechanic | What it is | Why it works |
|---|---|---|
| Streak | Count of consecutive days with a completed daily goal | Duolingo's own write-up says the streak makes an abstract goal (learn a language) into a single measurable number, so the habit gets a context cue and a daily threshold. It also gets more motivating the longer it gets, because losing it costs more than the effort of one day. |
| Streak freeze | Up to two "freezes" you can equip; a freeze covers one missed day | Their cited research (Penn/UCLA) says a little slack beats rigid rules for persistence. They report that allowing two freezes instead of one *raised* daily actives rather than encouraging days off. |
| Daily goal with tiers | XP goal per day, chosen from preset tiers (Basic ~1, Casual 10, Regular 20, Serious 30, Intense 50 XP) | A goal the user picks is a goal they can hit; a fixed goal either bores heavy users or shames light ones. The tier choice is also a commitment device. |
| Daily quests | Three random small challenges per day, each paying a reward | Gives a second, shorter loop than the daily goal, so a session has a reason to exist even after the goal is met. Randomising them keeps the app from feeling like a checklist. |
| XP and leagues | XP per action; weekly leaderboard groups; top ranks promote, bottom demote, Sunday reset | Social comparison with a fresh start every week. Promotion is the carrot, demotion is the loss, and the weekly reset means a bad week is not permanent. |
| Milestone celebration | A bigger animation on streak milestone days | They measured +1.7% D7 retention from adding celebration animations on streak extension, and more on milestones. Celebration is not decoration, it is the payoff that makes the number feel earned. |
| Loss-aversion reminder | A notification late in the day when the streak is at risk | The reminder is framed around what will be lost, not what could be gained. |
| Notification pull-back | "Duo is waiting", character-led nudges | A face asking is harder to ignore than a system line of text. |

## What I am building for Lampo Note

The spine is a **writing streak**: a day counts when the user writes at least
their daily goal in words. That is one number, one condition, no ambiguity.

1. **Streak with freezes.** Two freezes, earned (one per 7-day streak
   milestone, capped at two), auto-applied on a missed day. Shown as two small
   flame outlines next to the streak number, filled when available. A freeze
   spent is announced the next day ("your freeze saved a 12-day streak"),
   because an unannounced save teaches nothing.
2. **Daily goal tiers, chosen in settings.** 50 / 150 / 300 / 500 words per day,
   labelled Light / Regular / Serious / Intense, default Regular (150). The tier
   is changeable any time; changing it does not reset the streak. The quest card
   shows words today against the goal.
3. **Three daily quests, drawn from a small pool**: hit the word goal, write in
   two different lists, add a tag to a note, write before noon, finish a note
   you left open, use a prompt from the muse, write on two separate sessions.
   Each pays "ink drops" (the app's soft currency) and one pays a freeze shard
   every seventh day. Three per day, never more, so it stays a nudge.
4. **Milestones**: 3, 7, 14, 30, 50, 100, 200, 365 days. Each gets the
   celebration frame, a distinct message, and a permanent badge on the stats
   screen. The first week is where celebration matters most.
5. **At-risk moment**: from 6pm local, if today's goal is unmet and the streak
   is 3 or more days, the compact card switches to the worried character with
   the exact remaining word count and one tap to write. One local notification
   at 8pm with the same framing. Nothing after that, no second nag.
6. **Weekly league, sized for one person's app.** No strangers and no server
   ranking at first: the weekly board is the user against his own last four
   weeks and against a single "pace" line, because inventing a fake social
   leaderboard would be dishonest and a real one needs accounts and moderation.
   If he wants real leagues later, that is a backend decision, not a UI one.
7. **Currency**: ink drops, earned from quests and milestones, spent on freeze
   refills and card themes. No purchase, no ads tie-in, nothing to buy with
   money.

## The character

Name: **Hibr** (حِبر, ink). An ink-drop spirit that lives in the notebook:
indigo teardrop body with a cyan rim light, two large eyes, blush, two stub
arms, floating with a soft glow and a few star sparks. Deliberately not an owl,
not a bird, not a lamp: original silhouette, no Duo resemblance.

Expression frames, one per app state:

| Frame | Used when |
|---|---|
| idle | nothing special, list is open |
| happy | goal met today |
| encouraging | partway to the goal (with a progress ring) |
| worried | streak at risk after 6pm |
| celebrating | milestone reached, or a freeze saved the streak |
| sleeping | no writing today yet, before the risk window |

All frames are authored as SVG with shared geometry, so they convert to Android
vector drawables and animate (blink, float, arm wave) without bitmaps.

## What I am not doing

No notifications beyond the single 8pm at-risk one. No guilt copy. No streak
repair for money. No fake social proof.
