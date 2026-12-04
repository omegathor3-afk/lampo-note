# Vocal handoff: what the app needs from a sung take

The app shows one lyric line at a time and lights each word as it is sung. That only works if
the words in the audio are the words on the page, in order, one at a time. This file is the
contract for whoever produces the vocal.

## Audio

- Format: WAV or MP3. I decode with ffmpeg, so anything ffmpeg reads is fine; WAV 48 kHz or
  44.1 kHz is preferred because it avoids a second lossy generation.
- Channels: stereo preferred. Mono is acceptable and I will widen it, but a stereo take keeps
  the natural space.
- Loudness: do not master to a target. Send the mix at whatever level it was mixed; I normalise
  to -16 LUFS with a -2 dBTP ceiling as the last step.
- What I need delivered, in order of preference:
  1. Full mix (WAV) plus the isolated vocal stem (WAV). Best case: I can measure the vocal
     against the mix and check the words are audible over the backing.
  2. Full mix plus a vocal-forward mix.
  3. Full mix only. Workable, but I cannot verify a word is audible over the arrangement; I can
     only place the timing where the lyric sheet says it should be.

## Timing

The expensive part is knowing when each word is sung. Two ways to get it, and the first is far
cheaper for everyone:

1. Lyric sheet with timing. For each line, the exact words as sung and the start and end of the
   line in seconds, or bars and tempo. Even line-level timings plus a tempo map let me derive
   word-level timings by fitting the line's words to the sung syllables.
2. Lyric sheet with per-word timings, if the producer has them: one row per word with start and
   end in seconds. Nothing left to derive; I load it and it is exact.

If neither exists, I can estimate from the vocal stem alone with forced alignment, but that is
error-prone on a legato delivery and I would have to show the result before trusting it.

## The vocal has to meet this bar, or the timing means nothing

- Every word of the approved lyric is sung, in order. No skipped words, no reordered lines.
- No ad-libbing, harmonising or doubling over the lyric line. A doubled word reads as two hits
  and the highlight jumps.
- No words changed, added or substituted. The lyric is locked once approved.
- One voice, one line at a time. A second voice singing different words makes alignment
  ambiguous.
- Words must be separable: legato is fine, but if three words smear into one sustained vowel
  there is nothing to land a highlight on.
- Breath and silence between lines are welcome; they give the line change something to sit in.

## What I return

- The mp3 at 96 kbps stereo in res/raw.
- The word-level timings JSON in assets, one entry per line, each word with start and end.
- An emulator capture of the song playing in the app, with the words lighting in time, so the
  timing can be judged by eye before anything ships.

## Current state, for context

Three songs exist as instrumentals with a lead carrying the melody, which is the tier-3 design
approved earlier: a guide the user can sing over. If the product needs a sung voice, the vocal
comes from a producer who can reach a singing-synthesis or recording path. The app side, the
timing and the display are mine and are already working.
