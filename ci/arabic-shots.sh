#!/usr/bin/env bash
# لقطات المتجر بنص عربي حقيقي: الرئيسية · المحرر · كارت لمعة قبل · كارت لمعة بعد.
# مفيش حرف لاتيني في اللقطة: الكلمات اللاتينية اللي بتُكتب للاختبار بتتمسح قبل التصوير.
set -uo pipefail
OUT="${OUT:-/tmp/shots}"; mkdir -p "$OUT"
PKG=com.lampo.note
ADB="${ADB:-adb}"
say(){ echo "$*" | tee -a "$OUT/arabic.log"; }
shot(){ $ADB exec-out screencap -p > "$OUT/$1"; say "SHOT $1 $(stat -c%s "$OUT/$1")"; }
dump(){ $ADB shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1; $ADB shell cat /sdcard/u.xml 2>/dev/null | tr '<' '\n' > "$OUT/$1"; }
tapText(){
  t="$1"; dump u.xml
  b=$(grep -F "$t" "$OUT/u.xml" | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | head -1)
  if [ -z "$b" ]; then say "NOTFOUND $t"; return 1; fi
  set -- $(echo "$b" | grep -o '[0-9]*')
  $ADB shell input tap $(( ($1+$3)/2 )) $(( ($2+$4)/2 )) >/dev/null 2>&1
  say "TAPPED $t"; return 0
}
ensureFront(){
  for i in 1 2 3 4 5; do
    F=$($ADB shell dumpsys window 2>/dev/null | grep mCurrentFocus | head -1 | tr -d '\r')
    case "$F" in *"$PKG"*) say "FRONT yes"; return 0;; esac
    say "FRONT retry$i $F"; tapText "Wait" || true; sleep 2
    $ADB shell am start -n "$PKG/com.lampo.note.MainActivity" >/dev/null 2>&1; sleep 5
  done
  say "FRONT no"; return 1
}

$ADB logcat -c 2>/dev/null || true
APK=$(ls app/build/outputs/apk/foss/debug/*.apk 2>/dev/null | head -1)
say "APK $APK"
$ADB install -r -g "$APK" 2>&1 | tail -1 | tee -a "$OUT/arabic.log"
printf '<?xml version="1.0" encoding="utf-8" standalone="yes" ?>\n<map>\n    <boolean name="first_run_language_chosen" value="true" />\n    <string name="preferred_language">ar</string>\n</map>\n' > "$OUT/locale.xml"
printf '<?xml version="1.0" encoding="utf-8" standalone="yes" ?>\n<map>\n    <boolean name="seen" value="true" />\n</map>\n' > "$OUT/tut.xml"
$ADB push "$OUT/locale.xml" /data/local/tmp/locale.xml >/dev/null 2>&1
$ADB push "$OUT/tut.xml" /data/local/tmp/tut.xml >/dev/null 2>&1
$ADB shell run-as $PKG mkdir -p shared_prefs 2>/dev/null
$ADB shell run-as $PKG cp /data/local/tmp/locale.xml shared_prefs/space_ocean_locale_prefs.xml 2>/dev/null
$ADB shell run-as $PKG cp /data/local/tmp/tut.xml shared_prefs/lampo_tutorial_prefs.xml 2>/dev/null
$ADB shell am force-stop $PKG; sleep 2
$ADB shell am start -n "$PKG/com.lampo.note.MainActivity" >/dev/null 2>&1; sleep 10
ensureFront

# ١. ملاحظة سيناريو — القالب بتاعها عربي حقيقي (داخلي - غرفة - ليل …)
tapText "ابدأ الكتابة" || true
sleep 4
tapText "سيناريو" || true
sleep 7
tapText "بدون فصول" || true
sleep 5
$ADB shell input keyevent 111 >/dev/null 2>&1; sleep 2
$ADB shell input swipe 540 600 540 1800 400 >/dev/null 2>&1; sleep 1
$ADB shell input swipe 540 600 540 1800 400 >/dev/null 2>&1; sleep 2
dump ar-2-editor.xml
say "CARD_BEFORE $(grep -c 'لمعة' "$OUT/ar-2-editor.xml")"
say "PROGRESS $(grep -o 'text="اكتب[^"]*"' "$OUT/ar-2-editor.xml" | head -1)"
say "LATIN_BEFORE $(grep -o 'text="[^"]*"' "$OUT/ar-2-editor.xml" | grep -c '[A-Za-z]')"
shot ar-2-editor.png

# ٢. ١٠ كلمات بالإيد → الكارت يقلب → الكلمات بتتمسح (عشان اللقطة تبقى عربي بالكامل)
for i in $(seq 1 5); do $ADB shell input text "ab%scd%s" >/dev/null 2>&1; sleep 0.5; done
sleep 3
$ADB logcat -d 2>/dev/null | grep -aE "LBCON (TYPEDWORDS|SPARK)" | tail -4 | tee -a "$OUT/arabic.log"
for i in $(seq 1 40); do $ADB shell input keyevent 67 >/dev/null 2>&1; done
sleep 2
$ADB shell input keyevent 111 >/dev/null 2>&1; sleep 1
$ADB shell input swipe 540 600 540 1800 400 >/dev/null 2>&1; sleep 1
$ADB shell input swipe 540 600 540 1800 400 >/dev/null 2>&1; sleep 2
dump ar-4-after.xml
say "CARD_AFTER $(grep -c 'لمعة' "$OUT/ar-4-after.xml")"
say "DONE_LINE $(grep -c 'أول ضوء' "$OUT/ar-4-after.xml")"
say "LATIN_AFTER $(grep -o 'text="[^"]*"' "$OUT/ar-4-after.xml" | grep -c '[A-Za-z]')"
shot ar-4-after.png

# ٣. الرئيسية: الملاحظة العربية في القايمة
$ADB shell input keyevent 4 >/dev/null 2>&1; sleep 3
$ADB shell input keyevent 4 >/dev/null 2>&1; sleep 3
F=$($ADB shell dumpsys window 2>/dev/null | grep mCurrentFocus | head -1 | tr -d '\r')
case "$F" in *"$PKG"*) : ;; *) $ADB shell am start -n "$PKG/com.lampo.note.MainActivity" >/dev/null 2>&1; sleep 5;; esac
sleep 2
dump ar-1-home.xml
say "HOME_LATIN $(grep -o 'text="[^"]*"' "$OUT/ar-1-home.xml" | grep -c '[A-Za-z]')"
shot ar-1-home.png
$ADB logcat -d > "$OUT/arabic-full.log" 2>/dev/null
say "DONE"
