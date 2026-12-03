# Lampo Note

**A calm place to write, listen and tell stories. Free, offline, in Arabic and five more languages.**

[Download the APK](https://github.com/omegathor3-afk/lampo-note/releases/download/latest-apk/lampo-note.apk) · Android 8+ · Free with light ads

## What you can do

- **Write in the format you need.** Notes, stories, poems, letters, lists and more. Each writing type has its own toolbar with headings, templates and helpers that fit it.
- **Turn a sentence into a video.** Type "رجل يمشي ٣ خطوات" ("a man walks 3 steps") and Lampo draws a character who walks three steps. Export it as a real MP4 with optional ambient music. Characters: man, woman, boy, girl, robot, astronaut. Actions: walk, run, jump, wave, clap, dance, sit, open a door. It works offline.
- **Story videos from your text.** Typewriter, cinematic scroll and cosmic glow styles in 16:9, 9:16 and 1:1.
- **Decorate pages with stickers.** More than 150 stickers in a dozen categories. Drag, pinch to resize and rotate. Make your own from text, an emoji, a photo or a drawing.
- **Read it back.** Reader mode with voice reading, pronunciation rules and ambient soundscapes.
- **Focus.** A sprint timer and calm background audio.
- **Keep it private.** Notes stay on your phone. PIN-locked vault, JSON backup and restore.
- **Your language.** English, Arabic, German, Japanese, Spanish and French, with right-to-left layout for Arabic.

## Install

1. Download the APK from the link above.
2. Open it and allow "Install unknown apps" for your browser if Android asks.
3. Open Lampo Note.

Also listed on Uptodown (in review).

## نبذة بالعربي

لامبو نوت تطبيق للكتابة والقراءة وصناعة الفيديو من نصك. اكتب جملة مثل "رجل يمشي ٣ خطوات" وهيطلعلك فيديو بشخصية بتمشي ٣ خطوات، وتصدّره MP4. فيه ملصقات تسحبها وتكبّرها وتعمل ملصقاتك بنفسك، وقارئ صوتي، ومؤقت تركيز، وكل ملاحظاتك على موبايلك فقط.

## For developers

Open in Android Studio, or run `./gradlew assembleDebug`. GitHub Actions builds the APK on every push (`.github/workflows/build-apk.yml`). Copy `.env.example` to `.env` for optional API keys.

- `app/src/main/java/com/example/ui` screens, dialogs, theme and i18n
- `.../media` story video renderer, scene animator and MP4 export
- `.../book` page themes, stickers and custom stickers
- `.../monetization` ads (AdMob) and billing
- `.../data` Room database, models and repository
- `.../reader`, `.../audio`, `.../engine` reading, music and text engines

All user-visible text lives in `ui/i18n`. Each language file must implement every string in `AppStringsDefinition`.

## Privacy

See `privacy-policy.html` and `DATA_SAFETY.md`. Notes stay on the device.
