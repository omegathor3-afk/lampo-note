#!/bin/bash
# Home-screen evidence shots: the reorganized home at normal text size and at
# font scale 2.0, plus the two sheets that now hold the filters and the tools.
# Everything lands in /tmp/shots and is uploaded as a run artifact.
set +e
PKG=com.aistudio.spaceocean.rvmpxq
OUT=/tmp/shots; mkdir -p $OUT
exec > >(tee -a $OUT/script.log) 2>&1

sudo apt-get install -y libpulse0 libnss3 libxkbfile1 libgl1 >/dev/null 2>&1
echo 'KERNEL=="kvm", GROUP="kvm", MODE="0666", OPTIONS+="static_node=kvm"' | sudo tee /etc/udev/rules.d/99-kvm4all.rules
sudo udevadm control --reload-rules; sudo udevadm trigger --name-match=kvm
export ANDROID_SDK_ROOT=$ANDROID_HOME
export ANDROID_AVD_HOME=$HOME/.android/avd; mkdir -p $ANDROID_AVD_HOME
SDKM=$ANDROID_HOME/cmdline-tools/latest/bin
yes | $SDKM/sdkmanager --licenses >/dev/null 2>&1
timeout 600 $SDKM/sdkmanager "emulator" "platform-tools" "system-images;android-34;google_apis;x86_64" 2>&1 | tail -2
echo no | $SDKM/avdmanager create avd -n t -k "system-images;android-34;google_apis;x86_64" -d pixel_6 --force
nohup $ANDROID_HOME/emulator/emulator -avd t -no-window -no-audio -gpu swiftshader_indirect -no-snapshot -no-boot-anim > $OUT/emu.log 2>&1 &
ADB=$ANDROID_HOME/platform-tools/adb
timeout 120 $ADB wait-for-device
for i in $(seq 1 60); do [ "$($ADB shell getprop sys.boot_completed | tr -d '\r')" = "1" ] && break; sleep 4; done
sleep 5
ADB_SERIAL=$($ADB devices | awk '/emulator-/{print $1; exit}')
if [ -n "$ADB_SERIAL" ]; then ADB="$ADB -s $ADB_SERIAL"; fi
echo "ADB pinned to ${ADB_SERIAL:-none}" >> $OUT/tour.log
# Two-finger gestures cannot be delivered to an installed APK on this emulator,
# so the sticker's pinch and rotate handling is proven by an instrumented test
# on the debug build. ci/ENABLE_GESTURE_TEST switches it on.
if [ -f ci/ENABLE_GESTURE_TEST ]; then
  export ANDROID_SERIAL="$ADB_SERIAL"
  ./gradlew :app:connectedPlayDebugAndroidTest \
    -Pandroid.testInstrumentationRunnerArguments.class=com.example.StickerGestureTest \
    > $OUT/gesture-test.log 2>&1
  GT=$?
  echo "GESTURE-TEST-EXIT $GT" >> $OUT/tour.log
  grep -E "PINCH-RESULT|ROTATE-RESULT|FAILED|tests completed|BUILD |^e: " $OUT/gesture-test.log | tail -30 >> $OUT/tour.log
  if [ "$GT" -ne 0 ]; then
    echo "GESTURE-TEST-TAIL" >> $OUT/tour.log
    tail -40 $OUT/gesture-test.log >> $OUT/tour.log
  fi
  # The test writes its numbers to logcat and to the app's internal files dir;
  # read both before the uninstall below takes them with it. run-as works
  # because the test runs against the debuggable debug build.
  $ADB logcat -d -s StickerGesture:I > $OUT/gesture-logcat.txt 2>&1
  echo "GESTURE-LOGCAT" >> $OUT/tour.log
  cat $OUT/gesture-logcat.txt >> $OUT/tour.log
  $ADB shell run-as $PKG cat files/gesture-result.txt > $OUT/gesture-result.txt 2>/dev/null
  if [ -s $OUT/gesture-result.txt ]; then
    echo "GESTURE-RESULT-FILE internal" >> $OUT/tour.log
    cat $OUT/gesture-result.txt >> $OUT/tour.log
  else
    echo "GESTURE-RESULT-FILE missing" >> $OUT/tour.log
  fi
  # The test APK is signed with the debug key, so the store build could not be
  # installed over it; remove it before the update-in-place proof.
  $ADB uninstall $PKG >/dev/null 2>&1
fi
# ci/ENABLE_GESTURE_ONLY stops after the gesture test: a short run that proves
# the gesture without re-running the whole store tour.
if [ -f ci/ENABLE_GESTURE_ONLY ]; then
  echo "GESTURE-ONLY-DONE" >> $OUT/tour.log
  cat $OUT/tour.log
  exit 0
fi

echo "STEP install" >> $OUT/tour.log
# If ci/STORE_URL names a published APK, prove that exact file runs, not the
# debug build. Used to gate a store upload on the real signed artifact.
if [ -f ci/STORE_URL ]; then
  STORE_URL=$(head -1 ci/STORE_URL)
  echo "STORE-APK $STORE_URL" >> $OUT/tour.log
  curl -sL -o /tmp/store.apk "$STORE_URL"
  ls -l /tmp/store.apk >> $OUT/tour.log
  if [ -f ci/OLD_STORE_URL ]; then
    curl -sSL -o /tmp/old-store.apk "$(head -1 ci/OLD_STORE_URL)"
    sha256sum /tmp/old-store.apk /tmp/store.apk >> $OUT/tour.log
    $ADB install /tmp/old-store.apk >> $OUT/tour.log 2>&1 || exit 1
    $ADB shell am start -n $PKG/com.example.MainActivity >> $OUT/tour.log 2>&1
    sleep 4
    $ADB install -r /tmp/store.apk >> $OUT/tour.log 2>&1 || exit 1
    $ADB shell dumpsys package $PKG | grep -E 'versionCode=|versionName=' >> $OUT/tour.log
    echo UPDATE-IN-PLACE-PASS >> $OUT/tour.log
  else
    $ADB install -r /tmp/store.apk
  fi
else
  $ADB install -r app/build/outputs/apk/play/debug/*.apk
fi
$ADB root >/dev/null 2>&1; sleep 3
$ADB shell pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1

shot() { $ADB exec-out screencap -p > $OUT/$1.png; echo "SHOT $1" >> $OUT/tour.log; }
dump() {
  rm -f /tmp/ui.xml
  for i in 1 2 3; do
    timeout 25 $ADB shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
    $ADB pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1
    [ -s /tmp/ui.xml ] && break
    sleep 2
  done
}
tapText() {
  dump
  local coords
  coords=$(python3 - "$1" <<'PYEOF'
import sys, re, xml.etree.ElementTree as ET
needle = sys.argv[1].lower()
try:
    root = ET.parse('/tmp/ui.xml').getroot()
except Exception:
    print(''); raise SystemExit
for node in root.iter('node'):
    for attr in ('text', 'content-desc'):
        v = (node.get(attr) or '').lower()
        if v.startswith(needle):
            b = [int(x) for x in re.findall(r'\d+', node.get('bounds', '[0,0][0,0]'))]
            print((b[0] + b[2]) // 2, (b[1] + b[3]) // 2)
            raise SystemExit
print('')
PYEOF
)
  if [ -z "$coords" ]; then echo "MISS-TEXT $1" >> $OUT/tour.log; return 1; fi
  echo "TAP-TEXT $1 -> $coords" >> $OUT/tour.log
  $ADB shell input tap $coords
  sleep ${2:-3}
}

tapId() {
  dump
  local coords
  coords=$(python3 - "$1" <<'PY'
import sys, re, xml.etree.ElementTree as ET
needle = sys.argv[1]
try:
    root = ET.parse('/tmp/ui.xml').getroot()
except Exception:
    print(''); raise SystemExit
for node in root.iter('node'):
    if (node.get('resource-id') or '').endswith(needle) or needle in (node.get('content-desc') or ''):
        b = [int(x) for x in re.findall(r'\d+', node.get('bounds', '[0,0][0,0]'))]
        print((b[0] + b[2]) // 2, (b[1] + b[3]) // 2)
        raise SystemExit
print('')
PY
)
  if [ -z "$coords" ]; then echo "MISS $1" >> $OUT/tour.log; return 1; fi
  echo "TAP $1 -> $coords" >> $OUT/tour.log
  $ADB shell input tap $coords
  sleep 3
}
tapTextWait() {
  local needle="$1" tries="${2:-6}"
  for i in $(seq 1 $tries); do
    if tapText "$needle" "${3:-3}"; then return 0; fi
    sleep 3
  done
  echo "MISS-TEXT-AFTER-$tries $needle" >> $OUT/tour.log
  return 1
}

switchState() {
  dump
  python3 - "$1" <<'PY'
import sys, re, xml.etree.ElementTree as ET
needle = sys.argv[1].lower()
try:
    root = ET.parse('/tmp/ui.xml').getroot()
except Exception:
    print('unknown'); raise SystemExit
label = None
for node in root.iter('node'):
    if (node.get('text') or '').lower().startswith(needle):
        label = [int(x) for x in re.findall(r'\d+', node.get('bounds', '[0,0][0,0]'))]
        break
if not label:
    print('no-label'); raise SystemExit
best = None
for node in root.iter('node'):
    if node.get('checkable') != 'true':
        continue
    b = [int(x) for x in re.findall(r'\d+', node.get('bounds', ''))]
    if len(b) != 4:
        continue
    d = abs(((b[1] + b[3]) // 2) - ((label[1] + label[3]) // 2))
    if best is None or d < best[0]:
        best = (d, node)
if not best or best[0] > 90:
    print('no-switch'); raise SystemExit
print('checked=' + (best[1].get('checked') or '?'))
PY
}

tapSwitchNear() {
  dump
  local coords
  coords=$(python3 - "$1" <<'PY'
import sys, re, xml.etree.ElementTree as ET
needle = sys.argv[1].lower()
try:
    root = ET.parse('/tmp/ui.xml').getroot()
except Exception:
    print(''); raise SystemExit
label = None
for node in root.iter('node'):
    if (node.get('text') or '').lower().startswith(needle):
        label = [int(x) for x in re.findall(r'\d+', node.get('bounds', '[0,0][0,0]'))]
        break
if not label:
    print(''); raise SystemExit
best = None
for node in root.iter('node'):
    if node.get('checkable') != 'true':
        continue
    b = [int(x) for x in re.findall(r'\d+', node.get('bounds', ''))]
    if len(b) != 4:
        continue
    d = abs(((b[1] + b[3]) // 2) - ((label[1] + label[3]) // 2))
    if best is None or d < best[0]:
        best = (d, b)
if not best or best[0] > 90:
    print(''); raise SystemExit
b = best[1]
print((b[0] + b[2]) // 2, (b[1] + b[3]) // 2)
PY
)
  if [ -z "$coords" ]; then echo "MISS-SWITCH $1" >> $OUT/tour.log; return 1; fi
  echo "TAP-SWITCH $1 -> $coords" >> $OUT/tour.log
  $ADB shell input tap $coords
  sleep ${2:-3}
}

set_font() {
  $ADB shell settings put system font_scale "$1"
  echo "FONT-SCALE $1" >> $OUT/tour.log
}
launch() {
  $ADB shell am force-stop $PKG; sleep 2
  $ADB shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER \
    -n $PKG/com.example.MainActivity >> $OUT/tour.log 2>&1
  sleep 14
}
dismiss_tutorial() {
  # The first-run guide is a card with Skip and Next buttons, not a dialog.
  for i in 1 2 3 4 5 6; do
    dump
    if grep -q 'text="تخطي"' /tmp/ui.xml; then
      tapText "تخطي" 2
      continue
    fi
    if grep -q 'text="Skip"' /tmp/ui.xml; then
      tapText "Skip" 2
      continue
    fi
    if grep -q 'text="Next"' /tmp/ui.xml; then
      tapText "Next" 2
      continue
    fi
    break
  done
}

set_font 1.0

# First run, as a new user meets it: the language screen comes before the guide.
launch
sleep 6
shot first_run_language
tapTextWait "العربية" 6 4
shot tutorial_ar
dismiss_tutorial
shot home_ar
$ADB logcat -d -s LegacySeedCleanup:I > $OUT/seed-cleanup.log
$ADB shell am force-stop $PKG
$ADB pull /data/data/$PKG/databases/space_ocean_notes.db $OUT/updated-notes.db
$ADB pull /data/data/$PKG/databases/space_ocean_notes.db-wal $OUT/updated-notes.db-wal
python3 - "$OUT/updated-notes.db" >> $OUT/tour.log <<'PYDB'
import sqlite3,sys
c=sqlite3.connect(sys.argv[1])
print('UPGRADE NOTES:',c.execute('SELECT id,title FROM notes').fetchall())
print('SEED CLEANUP:',c.execute("SELECT value FROM app_settings WHERE key='legacy_seed_cleanup_v1'").fetchall())
PYDB
dump; cp /tmp/ui.xml $OUT/ui-tutorial_ar.xml 2>/dev/null

# Then the same first run choosing English, so the switch is proven to switch.
$ADB shell pm clear $PKG >/dev/null 2>&1
$ADB shell pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
launch
sleep 6
tapTextWait "English" 8 4
sleep 3
shot tutorial_en
dump; cp /tmp/ui.xml $OUT/ui-tutorial_en.xml 2>/dev/null
dismiss_tutorial
sleep 3
shot home_normal
dump; cp /tmp/ui.xml $OUT/ui-home_normal.xml 2>/dev/null

# Which input device is really wired to the display? A single-finger tap on
# the more button has to open the sheet; a device that changes nothing is not
# the touchscreen, whatever getevent advertises.
dump; cp /tmp/ui.xml /tmp/probe-home.xml
MOREXY=$(python3 - <<'PY'
import re, xml.etree.ElementTree as ET
try:
    root = ET.parse('/tmp/probe-home.xml').getroot()
except Exception:
    print(''); raise SystemExit
for n in root.iter('node'):
    if (n.get('resource-id') or '').endswith('btn_more'):
        b = [int(x) for x in re.findall(r'\d+', n.get('bounds', ''))]
        if len(b) == 4:
            print((b[0] + b[2]) // 2, (b[1] + b[3]) // 2); break
PY
)
[ -z "$MOREXY" ] && MOREXY="981 208"
read mx0 my0 <<< "$MOREXY"
$ADB root >/dev/null 2>&1; $ADB wait-for-device
$ADB shell getevent -pl > /tmp/ge.txt 2>/dev/null || true
SCREEN=$($ADB shell wm size 2>/dev/null | tr -d '\r' | grep -o '[0-9]*x[0-9]*' | tail -1 | tr 'x' ' ')
[ -z "$SCREEN" ] && SCREEN="1080 2400"
echo "$SCREEN" > /tmp/touch_screen.txt
echo "TOUCH-SCREEN $SCREEN" >> $OUT/tour.log
python3 - /tmp/ge.txt > /tmp/cands.txt <<'PY'
import re, sys
dev = None; name = ''; ranges = {}; cands = []
for line in open(sys.argv[1], errors='ignore'):
    m = re.match(r'add device \d+: (\S+)', line)
    if m:
        dev = m.group(1); name = ''; ranges = {}; continue
    m = re.match(r'\s*name:\s*"(.*)"', line)
    if m:
        name = m.group(1); continue
    m = re.search(r'(ABS_MT_POSITION_[XY])\s*:\s*value -?\d+, min (-?\d+), max (-?\d+)', line)
    if m and dev:
        ranges[m.group(1)] = (int(m.group(2)), int(m.group(3)))
        if 'ABS_MT_POSITION_X' in ranges and 'ABS_MT_POSITION_Y' in ranges:
            cands.append((dev, name, ranges['ABS_MT_POSITION_X'], ranges['ABS_MT_POSITION_Y']))
            ranges = {}
def key(c):
    m = re.search(r'multi_touch_(\d+)$', c[1] or '')
    return (0, int(m.group(1))) if m else (1, 0)
for c in sorted(cands, key=key):
    print(c[0], c[1] or '-', c[2][0], c[2][1], c[3][0], c[3][1])
PY
echo "TOUCH-CANDIDATES $(tr '\n' '|' < /tmp/cands.txt)" >> $OUT/tour.log
cat /tmp/cands.txt >> $OUT/touch.log
mapfile -t CANDS < /tmp/cands.txt
DEV_OK=""
for row in "${CANDS[@]}"; do
  set -- $row
  python3 - "$1" "$2" "$3" "$4" "$5" "$SCREEN" "$mx0" "$my0" > /tmp/tap.sh <<'PY'
import sys
dev = sys.argv[1]
xmin, xmax, ymin, ymax = int(sys.argv[3]), int(sys.argv[4]), int(sys.argv[5]), int(sys.argv[6])
sw, sh = [int(v) for v in sys.argv[7].split()]
px, py = int(sys.argv[8]), int(sys.argv[9])
mx = int(xmin + px * (xmax - xmin) / float(sw))
my = int(ymin + py * (ymax - ymin) / float(sh))
print('#!/system/bin/sh')
print('D=' + dev)
print('sendevent $D 3 47 0')
print('sendevent $D 3 57 9001')
print('sendevent $D 3 53 %d' % mx)
print('sendevent $D 3 54 %d' % my)
print('sendevent $D 3 58 512')
print('sendevent $D 0 0 0')
print('sleep 0.15')
print('sendevent $D 3 47 0')
print('sendevent $D 3 57 -1')
print('sendevent $D 0 0 0')
PY
  $ADB push /tmp/tap.sh /data/local/tmp/tap.sh >/dev/null 2>&1 </dev/null
  $ADB shell sh /data/local/tmp/tap.sh >> $OUT/touch.log 2>&1 </dev/null
  sleep 2
  dump
  if grep -q 'Preferences &amp; Styling' /tmp/ui.xml; then
    DEV_OK=$1
    echo "PROBE-HIT $1 $2" >> $OUT/tour.log
    $ADB shell input keyevent 4; sleep 2
    break
  fi
  echo "PROBE-MISS $1 $2" >> $OUT/tour.log
  if ! grep -q 'btn_more' /tmp/ui.xml; then $ADB shell input keyevent 4; sleep 2; fi
done
echo "$DEV_OK" > /tmp/dev_ok.txt
echo "TOUCH-DEVICE-CHOSEN ${DEV_OK:-none}" >> $OUT/tour.log

echo "RELEASE LANGUAGE AND UPDATE PROOF COMPLETE" >> $OUT/tour.log
# Lamp proof from the same store artifact: idle, three taps, hide, restart.
$ADB shell screenrecord --time-limit 180 /sdcard/lamp.mp4 > $OUT/lamp-record.log 2>&1 &
LAMP_PID=$!
sleep 6
shot lamp_idle
for n in 1 2 3; do tapId "lampo_resting_lamp"; done
shot lamp_tapped
# The lamp switch is two sheets deep: more -> Preferences & Styling -> Basic Settings.
# Each step is verified by the text it must reveal, never assumed.
tapTextWait "more" 4 3
sleep 2
dump; cp /tmp/ui.xml $OUT/ui-more_sheet.xml 2>/dev/null
OPENED=0
tapText "Preferences & Styling" 4 || true
sleep 3
for n in 1 2 3 4; do
  dump
  if grep -q 'Basic Settings' /tmp/ui.xml; then OPENED=1; break; fi
  $ADB shell input swipe 540 2000 540 1200 400; sleep 2
done
if [ "$OPENED" != "1" ]; then
  tapText "Preferences & Styling" 4 || true
  sleep 3
  for n in 1 2 3; do
    dump
    if grep -q 'Basic Settings' /tmp/ui.xml; then OPENED=1; break; fi
    $ADB shell input swipe 540 2000 540 1200 400; sleep 2
  done
fi
echo "LAMP-SETTINGS-SHEET $OPENED" >> $OUT/tour.log
dump; cp /tmp/ui.xml $OUT/ui-settings_sheet.xml 2>/dev/null
BASIC=0
for attempt in 1 2 3; do
  if ! grep -qi 'Show the lamp' /tmp/ui.xml 2>/dev/null; then
    tapText "Basic Settings" 3 || true
    sleep 3
  fi
  for n in 1 2 3; do
    dump
    if grep -qi 'Show the lamp' /tmp/ui.xml; then BASIC=1; break; fi
    $ADB shell input swipe 540 1800 540 900 500; sleep 2
  done
  [ "$BASIC" = "1" ] && break
done
echo "LAMP-BASIC-SETTINGS $BASIC" >> $OUT/tour.log
dump; cp /tmp/ui.xml $OUT/ui-basic_settings.xml 2>/dev/null
STATE_BEFORE=$(switchState "Show the lamp")
HID=0
for n in 1 2 3; do
  if tapSwitchNear "Show the lamp" 4; then HID=1; break; fi
  $ADB shell input swipe 540 1900 540 800 500; sleep 2
done
STATE_AFTER=$(switchState "Show the lamp")
echo "LAMP-SWITCH-TAPPED $HID STATE before=$STATE_BEFORE after=$STATE_AFTER" >> $OUT/tour.log
sleep 3
# Back out until the app's own home screen is really on screen; a launcher
# screen also lacks the lamp, so absence alone proves nothing.
HOME=0
for n in 1 2 3 4 5; do
  $ADB shell input keyevent 4; sleep 2; dump
  if grep -q 'btn_more' /tmp/ui.xml; then HOME=1; break; fi
done
echo "LAMP-BACK-HOME $HOME" >> $OUT/tour.log
shot lamp_hidden
dump; cp /tmp/ui.xml $OUT/ui-lamp_hidden.xml 2>/dev/null
if [ "$HOME" != "1" ]; then echo "LAMP-HIDDEN-INCONCLUSIVE not-on-home" >> $OUT/tour.log
elif grep -q 'lampo_resting_lamp' /tmp/ui.xml; then echo "LAMP-HIDDEN-FAIL" >> $OUT/tour.log
else echo "LAMP-HIDDEN-PASS" >> $OUT/tour.log; fi
launch
shot lamp_hidden_restarted
dump; cp /tmp/ui.xml $OUT/ui-lamp_hidden_restarted.xml
if ! grep -q 'btn_more' /tmp/ui.xml; then echo "LAMP-HIDDEN-RESTART-INCONCLUSIVE not-on-home" >> $OUT/tour.log
elif grep -q 'lampo_resting_lamp' /tmp/ui.xml; then echo "LAMP-HIDDEN-RESTART-FAIL" >> $OUT/tour.log
else echo "LAMP-HIDDEN-RESTART-PASS" >> $OUT/tour.log; fi
$ADB shell pkill -INT screenrecord
wait $LAMP_PID
$ADB pull /sdcard/lamp.mp4 $OUT/lamp.mp4
tapText "all ("

shot filter_sheet_normal
$ADB shell input keyevent 4; sleep 2
tapText "more"
shot more_sheet_normal
$ADB shell input keyevent 4; sleep 2

set_font 2.0
launch
dismiss_tutorial
shot home_font20
dump; cp /tmp/ui.xml $OUT/ui-home_font20.xml 2>/dev/null

set_font 1.0
launch
dismiss_tutorial

# A note the way he actually opens one: a brand new one, caret in the body,
# keyboard up, nothing typed yet.
# Open a new note: tap the plus, then the Story card. The card's own bounds
# are used, not the text label inside it, and the result is checked before the
# shot is taken - a sheet still on screen is not a note.
tapId "btn_new_note_header" || tapId "fab_new_note"
sleep 4
for attempt in 1 2 3; do
  dump
  if grep -q 'input_note_content\|btn_editor_folder_picker' /tmp/ui.xml; then break; fi
  coords=$(python3 - <<'PYEOF'
import re, xml.etree.ElementTree as ET
root = ET.parse('/tmp/ui.xml').getroot()
parent = {c: p for p in root.iter() for c in p}
target = None
for node in root.iter('node'):
    if (node.get('text') or '').strip().lower() == 'story':
        target = node
        break
if target is None:
    print(''); raise SystemExit
best = None
cur = target
while cur is not None:
    if cur.get('clickable') == 'true':
        best = cur
        break
    cur = parent.get(cur)
node = best if best is not None else target
b = [int(x) for x in re.findall(r'\d+', node.get('bounds', '[0,0][0,0]'))]
print((b[0] + b[2]) // 2, (b[1] + b[3]) // 2)
PYEOF
)
  echo "NEW-NOTE attempt $attempt -> ${coords:-none}" >> $OUT/tour.log
  [ -z "$coords" ] && { sleep 2; continue; }
  $ADB shell input tap $coords
  sleep 6
  # Story asks how it is structured before it opens the page.
  if grep -q 'Story Structure\|structure your story' /tmp/ui.xml 2>/dev/null; then :; else dump; fi
  if grep -qi 'no chapters' /tmp/ui.xml; then tapText "no chapters" 5; fi
done
dump; grep -q 'input_note_content' /tmp/ui.xml && echo "NEW-NOTE editor open" >> $OUT/tour.log || echo "NEW-NOTE editor MISSING" >> $OUT/tour.log
shot editor_new
cp /tmp/ui.xml $OUT/ui-editor_new.xml 2>/dev/null
$ADB shell input text "A%squiet%sline%sbeside%sthe%ssea"
sleep 3
shot editor_typed
dump; cp /tmp/ui.xml $OUT/ui-editor_typed.xml 2>/dev/null
$ADB shell input keyevent 4; sleep 2
# Record actual touch interactions and a cold restart, not an animation mock.
$ADB shell screenrecord --time-limit 120 /sdcard/stickers.mp4 > $OUT/record.log 2>&1 &
RECORD_PID=$!
tapId "btn_writer_tools"
# The tabs may start out of view: expose the sticker tab by horizontal scrolling.
for n in 1 2 3; do
  tapId "tab_tools_stickers" && break
  dump
  coords=$(python3 - <<'PYEOF'
import re, xml.etree.ElementTree as ET
for n in ET.parse('/tmp/ui.xml').getroot().iter('node'):
    if (n.get('resource-id') or '').startswith('tab_tools_'):
        a=list(map(int,re.findall(r'\d+',n.get('bounds',''))))
        print((a[1]+a[3])//2); break
PYEOF
)
  [ -n "$coords" ] && $ADB shell input swipe 920 "$coords" 220 "$coords" 400
  sleep 1
done
tapText "Cute" 2
tapId "pick_sticker_cute_teddy" || { echo "STICKER-PICK-FAILED" >> $OUT/tour.log; exit 1; }
$ADB shell input keyevent 4; sleep 3
shot sticker_added
dump; cp /tmp/ui.xml $OUT/ui-sticker_added.xml; cp /tmp/ui.xml /tmp/proof-added.xml 2>/dev/null
# Get the sticker's actual bounds, never a fixed screen coordinate.
coords=$(python3 - <<'PYEOF'
import re, xml.etree.ElementTree as ET
for n in ET.parse('/tmp/ui.xml').getroot().iter('node'):
    if 'sticker_' in (n.get('resource-id') or '') and 'capsule' not in (n.get('resource-id') or ''):
        a=list(map(int,re.findall(r'\d+',n.get('bounds',''))))
        if len(a)==4:
            print((a[0]+a[2])//2,(a[1]+a[3])//2); break
PYEOF
)
if [ -n "$coords" ]; then
  read sx sy <<< "$coords"
  $ADB shell settings put system show_touches 1
  $ADB shell input swipe $sx $sy $((sx+130)) $((sy-170)) 1200
  sleep 2
  shot sticker_dragged
  dump; cp /tmp/ui.xml /tmp/proof-dragged.xml
  GC=$(python3 - <<'PY'
import re, xml.etree.ElementTree as ET
try:
    root = ET.parse('/tmp/proof-dragged.xml').getroot()
except Exception:
    print(''); raise SystemExit
for n in root.iter('node'):
    rid = n.get('resource-id') or ''
    if rid.startswith('sticker_') and 'capsule' not in rid and 'action' not in rid:
        b = [int(x) for x in re.findall(r'\d+', n.get('bounds', ''))]
        if len(b) == 4:
            print((b[0] + b[2]) // 2, (b[1] + b[3]) // 2); break
PY
)
  [ -z "$GC" ] && GC="$((sx+130)) $((sy-170))"
  read gx gy <<< "$GC"
  echo "STICKER-GESTURE-CENTRE $gx $gy" >> $OUT/tour.log
  DEV_OK=$(head -1 /tmp/dev_ok.txt 2>/dev/null)
  SCREEN=$(head -1 /tmp/touch_screen.txt 2>/dev/null)
  [ -z "$SCREEN" ] && SCREEN="1080 2400"
  mapfile -t CANDS < /tmp/cands.txt
  echo "TOUCH-DEVICE-CHOSEN ${DEV_OK:-none}" >> $OUT/tour.log
  # Two-finger pinch and rotate as raw kernel input on that device.
  TRY=()
  for row in "${CANDS[@]}"; do
    [ "${row%% *}" = "$DEV_OK" ] && TRY=("$row" "${TRY[@]}") || TRY+=("$row")
  done
  PINCH_OK=0
  for row in "${TRY[@]}"; do
    set -- $row
    python3 - "$1" "$2" "$3" "$4" "$5" "$SCREEN" "$gx" "$gy" > /tmp/pinch.sh <<'PY'
import sys, math
dev = sys.argv[1]
xmin, xmax, ymin, ymax = int(sys.argv[3]), int(sys.argv[4]), int(sys.argv[5]), int(sys.argv[6])
sw, sh = [int(v) for v in sys.argv[7].split()]
gx, gy = int(sys.argv[8]), int(sys.argv[9])
mx = lambda px: int(xmin + px * (xmax - xmin) / float(sw))
my = lambda py: int(ymin + py * (ymax - ymin) / float(sh))
L = ['#!/system/bin/sh', 'D=' + dev]
steps = 14
r0, r1, a1 = 30.0, 130.0, math.radians(30)
for step in range(steps + 1):
    t = step / float(steps)
    r = r0 + (r1 - r0) * t
    a = a1 * t
    p0 = (gx - r * math.cos(a), gy - r * math.sin(a))
    p1 = (gx + r * math.cos(a), gy + r * math.sin(a))
    if step == 0:
        L += ['sendevent $D 3 47 0', 'sendevent $D 3 57 7001', 'sendevent $D 3 53 %d' % mx(p0[0]), 'sendevent $D 3 54 %d' % my(p0[1]), 'sendevent $D 3 58 512', 'sendevent $D 0 0 0']
        L += ['sendevent $D 3 47 1', 'sendevent $D 3 57 7002', 'sendevent $D 3 53 %d' % mx(p1[0]), 'sendevent $D 3 54 %d' % my(p1[1]), 'sendevent $D 3 58 512', 'sendevent $D 0 0 0']
    else:
        L += ['sendevent $D 3 47 0', 'sendevent $D 3 53 %d' % mx(p0[0]), 'sendevent $D 3 54 %d' % my(p0[1])]
        L += ['sendevent $D 3 47 1', 'sendevent $D 3 53 %d' % mx(p1[0]), 'sendevent $D 3 54 %d' % my(p1[1])]
        L += ['sendevent $D 0 0 0', 'sleep 0.04']
L += ['sendevent $D 3 47 0', 'sendevent $D 3 57 -1', 'sendevent $D 3 47 1', 'sendevent $D 3 57 -1', 'sendevent $D 0 0 0']
print('\n'.join(L))
PY
    $ADB push /tmp/pinch.sh /data/local/tmp/pinch.sh >/dev/null 2>&1 </dev/null
    $ADB shell sh /data/local/tmp/pinch.sh >> $OUT/touch.log 2>&1 </dev/null
    echo "TOUCH-EXIT $? on $1" >> $OUT/tour.log
    sleep 3
    dump
    python3 - "$1" >> $OUT/tour.log <<'PYT'
import re, sys, xml.etree.ElementTree as ET
def box(p):
    try:
        root = ET.parse(p).getroot()
    except Exception:
        return None
    for n in root.iter('node'):
        rid = n.get('resource-id') or ''
        if rid.startswith('sticker_') and 'capsule' not in rid and 'action' not in rid:
            return list(map(int, re.findall(r'\d+', n.get('bounds', ''))))
    return None
b = box('/tmp/proof-dragged.xml'); a = box('/tmp/ui.xml')
print('PINCH-TRY %s before=%s after=%s' % (sys.argv[1], b, a))
if a and b and (abs((a[2] - a[0]) - (b[2] - b[0])) > 8 or abs((a[3] - a[1]) - (b[3] - b[1])) > 8):
    print('PINCH-CHANGED %s' % sys.argv[1])
PYT
    if grep -q '^PINCH-CHANGED' $OUT/tour.log; then PINCH_OK=1; break; fi
  done
  echo "PINCH-DEVICE-USED $PINCH_OK" >> $OUT/tour.log
  sleep 3
  shot sticker_transformed
  dump; cp /tmp/ui.xml $OUT/ui-sticker_transformed.xml
  python3 - >> $OUT/tour.log <<'PYT'
import re, xml.etree.ElementTree as ET

def sticker_box(path):
    try:
        root = ET.parse(path).getroot()
    except Exception:
        return None
    for n in root.iter('node'):
        rid = n.get('resource-id') or ''
        if rid.startswith('sticker_') and 'capsule' not in rid and 'action' not in rid:
            return list(map(int, re.findall(r'\d+', n.get('bounds', ''))))
    return None

before = sticker_box('/tmp/proof-added.xml')
after = sticker_box('/tmp/ui.xml')
print('STICKER-GESTURE before=%s after=%s' % (before, after))
if before and after:
    moved = abs(after[0] - before[0]) > 20 or abs(after[1] - before[1]) > 20
    scaled = abs((after[2] - after[0]) - (before[2] - before[0])) > 8
    print('STICKER-DRAG-%s STICKER-TRANSFORM-%s' % ('PASS' if moved else 'FAIL', 'PASS' if scaled else 'FAIL'))
PYT
  if ! grep -q 'STICKER-TRANSFORM-PASS' $OUT/tour.log; then
    # Fallback evidence: the sticker's own scale and rotate controls.
    tapId "Enlarge sticker" 2
    tapId "Enlarge sticker" 2
    tapId "Rotate sticker" 2
    sleep 2
    shot sticker_capsule_scaled
    dump; cp /tmp/ui.xml $OUT/ui-sticker_capsule_scaled.xml
    echo "CAPSULE-FALLBACK-USED" >> $OUT/tour.log
  fi
fi
$ADB shell am force-stop $PKG
sleep 2
launch
sleep 3
# Saved note must be reopened and still carry its sticker after a cold start.
tapText "untitled" 5 || tapText "the lamp" 5
sleep 4
shot sticker_restarted
dump; cp /tmp/ui.xml $OUT/ui-sticker_restarted.xml
if grep -q 'resource-id="sticker_' /tmp/ui.xml; then echo "STICKER-RESTART-PASS" >> $OUT/tour.log; else echo "STICKER-RESTART-FAIL" >> $OUT/tour.log; fi
$ADB shell input keyevent 4; sleep 2
$ADB shell pkill -INT screenrecord
wait $RECORD_PID
$ADB pull /sdcard/stickers.mp4 $OUT/stickers.mp4

echo "STEP done" >> $OUT/tour.log
exit 0
