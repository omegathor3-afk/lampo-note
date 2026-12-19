#!/usr/bin/env bash
set -uo pipefail
OUT="${OUT:-/tmp/shots}"; mkdir -p "$OUT"
PKG=com.lampo.note
ADB="${ADB:-adb}"
say(){ echo "$*" | tee -a "$OUT/mission.log"; }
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
$ADB shell am force-stop $PKG; sleep 2
$ADB shell am start -W -n "$PKG/com.lampo.note.MainActivity" 2>&1 | tr -d '\r' | grep -E "Status|Error" | tee -a "$OUT/launch.txt"
sleep 8
tapText "Don" || tapText "Allow" || true
sleep 3
tapText "العربية" || true
sleep 6
shot mission-01-onboarded.png
say "FOCUS $($ADB shell dumpsys window 2>/dev/null | grep mCurrentFocus | head -1 | tr -d '\r')"
# اقفل كارت الترحيب (زر «التالي») وبعدها اعمل ملاحظة جديدة بـ«+»
for i in 1 2 3 4 5 6; do tapText "التالي" || break; sleep 2; done
sleep 2
tapText "ابدأ" || true
sleep 3
$ADB shell input tap 348 210 >/dev/null 2>&1   # زر +
sleep 6
$ADB shell input tap 540 900 >/dev/null 2>&1   # ركّز على مساحة الكتابة
sleep 2
shot open-editor.png
say "EDITOR_FOCUS $($ADB shell dumpsys window 2>/dev/null | grep mCurrentFocus | head -1 | tr -d '\r')"
$ADB shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
$ADB shell cat /sdcard/u.xml 2>/dev/null | tr '<' '\n' > "$OUT/u2.xml"
say "EDIT_NODES $(grep -c 'EditText' "$OUT/u2.xml")"
shot mission-02-editor.png
for i in $(seq 1 26); do $ADB shell input text "ab%scd%s" >/dev/null 2>&1; sleep 0.6; done
sleep 3
shot mission-03-after.png
$ADB logcat -d 2>/dev/null | grep -E "LBCON (TYPED|PASTE|MISSION)" > "$OUT/mission-lines.txt"
say "LINES $(wc -l < "$OUT/mission-lines.txt")"
say "MISSION_HITS $(grep -c 'MISSION done' "$OUT/mission-lines.txt")"
tail -8 "$OUT/mission-lines.txt" | tee -a "$OUT/mission.log"
