#!/usr/bin/env bash
set -uo pipefail
OUT="${OUT:-/tmp/shots}"; mkdir -p "$OUT"
PKG=com.lampo.note
ADB="${ADB:-adb}"
say(){ echo "$*" | tee -a "$OUT/mission.log"; }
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
shot mission-01-home.png
$ADB shell input tap 540 1200 >/dev/null 2>&1; sleep 4
shot mission-02-editor.png
# ٥٢ كلمة حقيقية، كل دفعة ٨ حروف = كتابة إيد مش لصق
for i in $(seq 1 26); do $ADB shell input text "ab%scd%s" >/dev/null 2>&1; sleep 0.6; done
sleep 3
shot mission-03-after.png
$ADB logcat -d 2>/dev/null | grep -E "LBCON (TYPED|PASTE|MISSION)" > "$OUT/mission-lines.txt"
say "LINES $(wc -l < "$OUT/mission-lines.txt")"
grep -c "MISSION done" "$OUT/mission-lines.txt" | sed 's/^/MISSION_HITS /' | tee -a "$OUT/mission.log"
tail -20 "$OUT/mission-lines.txt" | tee -a "$OUT/mission.log"

cd $GITHUB_WORKSPACE
git config user.name ci; git config user.email ci@example.com
git checkout --orphan mission-out >/dev/null 2>&1; git rm -rf . >/dev/null 2>&1; git clean -fdx >/dev/null 2>&1
cp "$OUT"/*.png "$OUT/mission.log" "$OUT/mission-lines.txt" . 2>/dev/null
git add -A; git commit -qm "mission check" >/dev/null 2>&1
git push -f origin mission-out > "$OUT/push.log" 2>&1
say "PUSH $(tail -c 100 "$OUT/push.log")"
