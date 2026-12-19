#!/usr/bin/env bash
set -uo pipefail
OUT="${OUT:-/tmp/shots}"; mkdir -p "$OUT"
PKG=com.lampo.note
ADB="${ADB:-adb}"
say(){ echo "$*" | tee -a "$OUT/typed.log"; }
shot(){ $ADB exec-out screencap -p > "$OUT/$1"; say "SHOT $1 $(stat -c%s "$OUT/$1")"; }
tapText(){
  t="$1"; $ADB shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
  $ADB shell cat /sdcard/u.xml 2>/dev/null | tr '<' '\n' > "$OUT/u.xml"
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
$ADB install -r -g "$APK" 2>&1 | tail -1 | tee -a "$OUT/typed.log"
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
tapText "ابدأ الكتابة" || true
sleep 4
tapText "شعر" || true
sleep 7
$ADB shell input tap 540 900 >/dev/null 2>&1; sleep 2
shot typed-01-editor.png

# ٦٠ كلمة مكتوبة بالإيد: ٣٠ دفعة كل واحدة ٨ حروف = ٢ كلمة
for i in $(seq 1 30); do $ADB shell input text "ab%scd%s" >/dev/null 2>&1; sleep 0.4; done
sleep 2
$ADB logcat -d 2>/dev/null | grep -aE "LBCON (TYPED|TYPEDWORDS|PASTE)" | tail -4 | tee -a "$OUT/typed.log"
shot typed-02-sixty-words.png

# لصق ١٠٠٠ حرف مرة واحدة
BIG=$(python3 -c "print('x'*1000)")
$ADB shell input text "$BIG" >/dev/null 2>&1
sleep 3
$ADB logcat -d 2>/dev/null | grep -aE "LBCON (TYPEDWORDS|PASTE)" | tail -4 | tee -a "$OUT/typed.log"
shot typed-03-after-paste.png

# إدخال برمجي: زر «قالب» — المفروض مفيش TYPEDWORDS جديد
# بنسيف اللوج قبل أي مسح — آخر مرة مسحت الدليل بنفسي
$ADB logcat -d 2>/dev/null | grep -a "LBCON" > "$OUT/lines-before-template.txt"
say "BEFORE_TEMPLATE $(grep -c '' "$OUT/lines-before-template.txt")"
$ADB logcat -c
tapText "قالب" || true
sleep 3
say "AFTER_TEMPLATE $( $ADB logcat -d 2>/dev/null | grep -acE 'LBCON TYPEDWORDS' )"
$ADB logcat -d 2>/dev/null | grep -a "LBCON" | tail -3 | tee -a "$OUT/typed.log"

$ADB logcat -d 2>/dev/null | grep -a "LBCON" > "$OUT/lines-after-template.txt"
cat "$OUT/lines-before-template.txt" "$OUT/lines-after-template.txt" > "$OUT/typed-lines.txt"
say "LINES $(grep -c '' "$OUT/typed-lines.txt")"
cat "$OUT/typed-lines.txt" | tee -a "$OUT/typed.log"
say "DONE"
