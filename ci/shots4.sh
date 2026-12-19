#!/usr/bin/env bash
set -uo pipefail
OUT="${OUT:-/tmp/shots}"; mkdir -p "$OUT"
PKG=com.lampo.note
ADB="${ADB:-adb}"
say(){ echo "$*" | tee -a "$OUT/shots4.log"; }
shot(){ $ADB exec-out screencap -p > "$OUT/$1"; say "SHOT $1 $(stat -c%s "$OUT/$1")"; }
dump(){ $ADB shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1; $ADB shell cat /sdcard/u.xml 2>/dev/null | tr '<' '\n' > "$OUT/$1"; }
ensureFront(){
  for i in 1 2 3 4 5; do
    F=$($ADB shell dumpsys window 2>/dev/null | grep mCurrentFocus | head -1 | tr -d '\r')
    case "$F" in *"$PKG"*) say "FRONT yes"; return 0;; esac
    say "FRONT retry$i $F"
    tapText "Wait" || true
    sleep 2
    $ADB shell am start -n "$PKG/com.lampo.note.MainActivity" >/dev/null 2>&1
    sleep 5
  done
  say "FRONT no"; return 1
}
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

# 2. محرر بنص عربي
tapText "ابدأ الكتابة" || true
sleep 4
tapText "شعر" || true
sleep 6
tapText "بدون فصول" || true
sleep 7
shot shot-2a-editor-open.png
tapText "قالب" || true
sleep 2
# اسحب لتحت جوه الورقة عشان عنوان الصفحة يبان كامل (كان مقطوع)
# ارجع لأول الورقة (اسحب لتحت مرتين) عشان العنوان يبان كامل
$ADB shell input swipe 540 600 540 1800 400 >/dev/null 2>&1; sleep 2
$ADB shell input swipe 540 600 540 1800 400 >/dev/null 2>&1; sleep 2
$ADB shell input keyevent 111 >/dev/null 2>&1; sleep 2
say "IME_SHOWN $($ADB shell dumpsys input_method 2>/dev/null | grep -c 'mInputShown=true')"
sleep 1
shot shot-2-editor.png
dump ed2.xml
say "AR_NODES $(grep -c 'الفصل' "$OUT/ed2.xml")"

# 3. رجوع للرئيسية، وبعدها القائمة
$ADB shell input keyevent 4 >/dev/null 2>&1; sleep 3
$ADB shell input keyevent 4 >/dev/null 2>&1; sleep 3
F=$($ADB shell dumpsys window 2>/dev/null | grep mCurrentFocus | head -1 | tr -d '\r')
say "FOCUS_AFTER_BACK $F"
case "$F" in *"$PKG"*) : ;; *) $ADB shell am start -n "$PKG/com.lampo.note.MainActivity" >/dev/null 2>&1; sleep 5;; esac
$ADB shell input tap 105 210 >/dev/null 2>&1; sleep 4
dump menu.xml
say "MENU_LABELS $(grep -o 'text="[^"]*"' "$OUT/menu.xml" | tr '\n' ' ' | cut -c1-400)"
shot shot-4-menu.png

# 4. خزانة الإنجازات (بديل شاشة الإعدادات — مفيش بند اسمه «الإعدادات» في القائمة)
tapText "خزانة الإنجازات" || true
sleep 5
shot shot-4-settings.png
dump set.xml
say "SET_LABELS $(grep -o 'text="[^"]*"' "$OUT/set.xml" | tr '\n' ' ' | cut -c1-400)"

# 5. القنديل (زاوية تحت يمين)
$ADB shell input keyevent 4 >/dev/null 2>&1; sleep 2
$ADB shell input tap 966 2047 >/dev/null 2>&1; sleep 5
shot shot-3-lantern.png
$ADB logcat -d > "$OUT/full.log" 2>/dev/null
# 6. ملاحظة سيناريو فيها مشهد حقيقي بالأزرار الخمسة
$ADB shell am force-stop "$PKG"; sleep 2
$ADB shell am start -n "$PKG/com.lampo.note.MainActivity" >/dev/null 2>&1; sleep 9
ensureFront
tapText "ابدأ الكتابة" || true
sleep 4
tapText "سيناريو" || true
sleep 7
tapText "داخلي" || true
sleep 2
tapText "توجيه" || true
sleep 2
tapText "شخصية" || true
sleep 2
tapText "حوار" || true
sleep 2
$ADB shell input keyevent 111 >/dev/null 2>&1; sleep 2
$ADB shell input swipe 540 600 540 1800 400 >/dev/null 2>&1; sleep 2
$ADB shell input swipe 540 600 540 1800 400 >/dev/null 2>&1; sleep 2
shot shot-5-script.png
dump script.xml
say "SCRIPT_TEXT $(grep -o 'text="[^"]*"' "$OUT/script.xml" | tr '\n' ' ' | cut -c1-500)"
$ADB logcat -d > "$OUT/full.log" 2>/dev/null
say "DONE"
