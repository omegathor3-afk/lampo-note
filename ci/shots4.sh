#!/usr/bin/env bash
set -uo pipefail
OUT="${OUT:-/tmp/shots}"; mkdir -p "$OUT"
PKG=com.lampo.note
ADB="${ADB:-adb}"
say(){ echo "$*" | tee -a "$OUT/shots4.log"; }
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

$ADB logcat -c 2>/dev/null || true
APK=$(ls app/build/outputs/apk/foss/debug/*.apk 2>/dev/null | head -1)
$ADB install -r -g "$APK" 2>&1 | tail -1 | tee -a "$OUT/shots4.log"
printf '<?xml version="1.0" encoding="utf-8" standalone="yes" ?>\n<map>\n    <boolean name="first_run_language_chosen" value="true" />\n    <string name="preferred_language">ar</string>\n</map>\n' > "$OUT/locale.xml"
printf '<?xml version="1.0" encoding="utf-8" standalone="yes" ?>\n<map>\n    <boolean name="seen" value="true" />\n</map>\n' > "$OUT/tut.xml"
$ADB push "$OUT/locale.xml" /data/local/tmp/locale.xml >/dev/null 2>&1
$ADB push "$OUT/tut.xml" /data/local/tmp/tut.xml >/dev/null 2>&1
$ADB shell run-as $PKG mkdir -p shared_prefs 2>/dev/null
$ADB shell run-as $PKG cp /data/local/tmp/locale.xml shared_prefs/space_ocean_locale_prefs.xml 2>/dev/null
$ADB shell run-as $PKG cp /data/local/tmp/tut.xml shared_prefs/lampo_tutorial_prefs.xml 2>/dev/null
$ADB shell am force-stop $PKG; sleep 2
$ADB shell am start -W -n "$PKG/com.lampo.note.MainActivity" 2>&1 | tr -d '\r' | grep -E "Status|Error" | tee -a "$OUT/shots4.log"
sleep 12
# دايالوج ANR بتاع الـlauncher بيسرق الفوكس — اقفله ورجّع التطبيق للمقدمة
for i in 1 2 3 4; do
  F=$($ADB shell dumpsys window 2>/dev/null | grep mCurrentFocus | head -1 | tr -d '\r')
  say "FOCUS_TRY$i $F"
  case "$F" in *"$PKG"*) say "FRONT yes"; break;; esac
  tapText "Wait" || true
  sleep 2
  $ADB shell am start -n "$PKG/com.lampo.note.MainActivity" >/dev/null 2>&1
  sleep 4
done
$ADB logcat -d 2>/dev/null | grep -iE "FATAL EXCEPTION|AndroidRuntime: " | head -20 > "$OUT/crash.txt"
say "CRASH_LINES $(grep -c '' "$OUT/crash.txt")"
shot shot-1-home.png

# 2. محرر بنص
tapText "ابدأ الكتابة" || tapText "Start Writing" || $ADB shell input tap 348 210 >/dev/null 2>&1
sleep 6
$ADB shell input tap 540 900 >/dev/null 2>&1; sleep 2
dump ed.xml
say "EDIT_NODES $(grep -c 'EditText' "$OUT/ed.xml")"
# نص عربي حقيقي من قالب التطبيق نفسه (adb مابيكتبش عربي)
tapText "قالب" || true
sleep 2
tapText "قالب" || true
sleep 2
if [ "$(grep -c 'قالب' "$OUT/ed.xml")" = "0" ]; then
  $ADB shell input text "Lampo%sNote" >/dev/null 2>&1; sleep 2
fi
dump ed2.xml
say "AR_NODES $(grep -c 'الفصل' "$OUT/ed2.xml")"
shot shot-2-editor.png
$ADB logcat -d 2>/dev/null | grep -E "LBCON (PASTE|TYPED)" > "$OUT/paste-lines.txt"
say "LBCON_LINES $(wc -l < "$OUT/paste-lines.txt")"
cat "$OUT/paste-lines.txt" | tee -a "$OUT/shots4.log"

# 3. شاشة القنديل/الفراشة (أيقونة الفانوس تحت يمين)
$ADB shell input keyevent 4 >/dev/null 2>&1; sleep 3
$ADB shell input tap 966 2047 >/dev/null 2>&1; sleep 6
shot shot-3-lantern.png

# 4. الإعدادات (قائمة ⋮ فوق شمال)
$ADB shell input keyevent 4 >/dev/null 2>&1; sleep 3
$ADB shell input tap 105 210 >/dev/null 2>&1; sleep 4
shot shot-4-menu.png
tapText "الإعدادات" || true
sleep 4
shot shot-4-settings.png
$ADB logcat -d > "$OUT/full.log" 2>/dev/null
say "DONE"
