#!/usr/bin/env bash
set -uo pipefail
OUT="${OUT:-/tmp/shots}"; mkdir -p "$OUT"
PKG=com.lampo.note
ADB="${ADB:-adb}"
say(){ echo "$*" | tee -a "$OUT/paste.log"; }
shot(){ $ADB exec-out screencap -p > "$OUT/$1"; say "SHOT $1 $(stat -c%s "$OUT/$1")"; }
tapText(){
  t="$1"
  $ADB shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
  $ADB shell cat /sdcard/u.xml 2>/dev/null | tr '<' '\n' > "$OUT/u.xml"
  b=$(grep -F "$t" "$OUT/u.xml" | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | head -1)
  if [ -z "$b" ]; then say "NOTFOUND $t"; return 1; fi
  set -- $(echo "$b" | grep -o '[0-9]*')
  x=$(( ($1+$3)/2 )); y=$(( ($2+$4)/2 ))
  $ADB shell input tap $x $y >/dev/null 2>&1
  say "TAPPED $t at $x,$y"
  return 0
}

$ADB logcat -c 2>/dev/null || true
APK=$(ls app/build/outputs/apk/foss/debug/*.apk 2>/dev/null | head -1)
say "APK $APK"
$ADB install -r -g "$APK" 2>&1 | tail -2 | tee -a "$OUT/launch.txt"
$ADB shell pm list packages | grep -q "$PKG" && say "INSTALLED yes" || say "INSTALLED no"

# مش بنعدّي الكارت بالدوس — بنكتب الإعدادات اللي بتخليه يظهر من الأول
printf '<?xml version="1.0" encoding="utf-8" standalone="yes" ?>\n<map>\n    <boolean name="first_run_language_chosen" value="true" />\n</map>\n' > "$OUT/locale.xml"
printf '<?xml version="1.0" encoding="utf-8" standalone="yes" ?>\n<map>\n    <boolean name="seen" value="true" />\n</map>\n' > "$OUT/tut.xml"
$ADB push "$OUT/locale.xml" /data/local/tmp/locale.xml >/dev/null 2>&1
$ADB push "$OUT/tut.xml" /data/local/tmp/tut.xml >/dev/null 2>&1
$ADB shell run-as $PKG mkdir -p shared_prefs 2>/dev/null
$ADB shell run-as $PKG cp /data/local/tmp/locale.xml shared_prefs/space_ocean_locale_prefs.xml 2>&1 | tee -a "$OUT/launch.txt"
$ADB shell run-as $PKG cp /data/local/tmp/tut.xml shared_prefs/lampo_tutorial_prefs.xml 2>&1 | tee -a "$OUT/launch.txt"
say "PREFS $( $ADB shell run-as $PKG ls shared_prefs 2>/dev/null | tr '\n' ' ' )"

$ADB shell am force-stop $PKG; sleep 2
$ADB shell am start -W -n "$PKG/com.lampo.note.MainActivity" 2>&1 | tr -d '\r' | grep -E "Status|Error" | tee -a "$OUT/launch.txt"
sleep 10
shot home-no-carousel.png
say "FOCUS $($ADB shell dumpsys window 2>/dev/null | grep mCurrentFocus | head -1 | tr -d '\r')"
$ADB shell input tap 348 210 >/dev/null 2>&1   # زر +
sleep 6
$ADB shell input tap 540 900 >/dev/null 2>&1   # ركّز على مساحة الكتابة
sleep 2
shot open-editor.png
say "EDITOR_FOCUS $($ADB shell dumpsys window 2>/dev/null | grep mCurrentFocus | head -1 | tr -d '\r')"
$ADB shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
$ADB shell cat /sdcard/u.xml 2>/dev/null | tr '<' '\n' > "$OUT/u2.xml"
say "EDIT_NODES $(grep -c 'EditText' "$OUT/u2.xml")"
for w in abc def ghi; do $ADB shell input text "$w" >/dev/null 2>&1; sleep 1; done
sleep 1
$ADB shell input text "ThisIsALongPastedBlockOfTextThatShouldNeverCountAsTypingAtAll" >/dev/null 2>&1
sleep 3
shot paste-03-after.png
$ADB logcat -d 2>/dev/null | grep -E "LBCON (PASTE|TYPED)" > "$OUT/paste-lines.txt"
say "LINES $(wc -l < "$OUT/paste-lines.txt")"
cat "$OUT/paste-lines.txt" | tee -a "$OUT/paste.log"
