#!/usr/bin/env bash
set -uo pipefail
OUT="${OUT:-/tmp/shots}"; mkdir -p "$OUT"
PKG=com.lampo.note
ADB="${ADB:-adb}"
say(){ echo "$*" | tee -a "$OUT/paste.log"; }
shot(){ $ADB exec-out screencap -p > "$OUT/$1"; say "SHOT $1 $(stat -c%s "$OUT/$1")"; }

$ADB logcat -c 2>/dev/null || true
# التطبيق لازم يتركّب الأول — الـworkflow بيبني الـAPK ومش بيركّبه
APK=$(ls app/build/outputs/apk/foss/debug/*.apk 2>/dev/null | head -1)
say "APK $APK"
$ADB install -r "$APK" 2>&1 | tail -2 | tee -a "$OUT/launch.txt"
$ADB shell pm list packages | grep -q "$PKG" && say "INSTALLED yes" || say "INSTALLED no"
$ADB shell am force-stop $PKG; sleep 2
ACT="$PKG/com.lampo.note.MainActivity"
say "ACT $ACT"
$ADB shell am start -W -n "$ACT" 2>&1 | tr -d '\r' | grep -E "Status|Error|Activity" | tee -a "$OUT/launch.txt"
sleep 3
FOCUS=$($ADB shell dumpsys window 2>/dev/null | grep mCurrentFocus | head -1 | tr -d '\r')
say "FOCUS $FOCUS"
case "$FOCUS" in *"$PKG"*) say "LAUNCHED yes";; *) say "LAUNCHED no";; esac
for i in $(seq 1 25); do
  $ADB shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
  $ADB shell cat /sdcard/u.xml 2>/dev/null | grep -q "الكل" && break
  sleep 4
done
shot paste-01-home.png
# افتح أول ملاحظة
$ADB shell input tap 540 1200 >/dev/null 2>&1; sleep 4
shot paste-02-editor.png
# كتابة يدوية: ٦ حروف في ٣ دفعات صغيرة
for w in abc def ghi; do $ADB shell input text "$w" >/dev/null 2>&1; sleep 1; done
sleep 1
# لصق: دفعة واحدة كبيرة (٦٠ حرف)
$ADB shell input text "ThisIsALongPastedBlockOfTextThatShouldNeverCountAsTypingAtAll" >/dev/null 2>&1
sleep 3
shot paste-03-after.png
$ADB logcat -d 2>/dev/null | grep -E "LBCON (PASTE|TYPED)" > "$OUT/paste-lines.txt"
say "LINES $(wc -l < "$OUT/paste-lines.txt")"
cat "$OUT/paste-lines.txt" | tee -a "$OUT/paste.log"

cd $GITHUB_WORKSPACE
git config user.name ci; git config user.email ci@example.com
git checkout --orphan paste-out >/dev/null 2>&1; git rm -rf . >/dev/null 2>&1; git clean -fdx >/dev/null 2>&1
cp "$OUT"/*.png "$OUT/paste.log" "$OUT/paste-lines.txt" . 2>/dev/null
git add -A; git commit -qm "paste check" >/dev/null 2>&1
git push -f origin paste-out > "$OUT/push.log" 2>&1
say "PUSH $(tail -c 100 "$OUT/push.log")"
