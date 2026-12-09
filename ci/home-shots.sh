#!/bin/bash
# Home-screen evidence shots: the reorganized home at normal text size and at
# font scale 2.0, plus the two sheets that now hold the filters and the tools.
# Everything lands in /tmp/shots and is uploaded as a run artifact.
set +e
PKG=com.aistudio.spaceocean.rvmpxq
OUT=/tmp/shots; mkdir -p $OUT
exec > $OUT/script.log 2>&1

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
    sleep 8
    $ADB root >/dev/null 2>&1; sleep 3
    DBP=/data/data/$PKG/databases/space_ocean_notes.db
    $ADB shell "sqlite3 $DBP \"INSERT OR REPLACE INTO app_settings (\\\`key\\\`, value, updatedAt) VALUES ('proof_marker','kept-across-update',1)\"" >> $OUT/tour.log 2>&1
    echo "DATA-BEFORE $($ADB shell "sqlite3 $DBP 'select count(*) from app_settings; select count(*) from notes; select value from app_settings where key=\"proof_marker\"'" | tr '\r\n' ' ')" >> $OUT/tour.log
    $ADB shell dumpsys package $PKG | grep -E 'versionCode=|versionName=' | sed 's/^/BEFORE /' >> $OUT/tour.log
    $ADB shell am force-stop $PKG
    $ADB install -r /tmp/store.apk >> $OUT/tour.log 2>&1 || exit 1
    echo "DATA-AFTER $($ADB shell "sqlite3 $DBP 'select count(*) from app_settings; select count(*) from notes; select value from app_settings where key=\"proof_marker\"'" | tr '\r\n' ' ')" >> $OUT/tour.log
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
# Nothing in the tour touches the screen for minutes at a time, and a display
# that sleeps gives a black png and a dead uiautomator.
$ADB shell svc power stayon true >/dev/null 2>&1
$ADB shell settings put system screen_off_timeout 1800000 >/dev/null 2>&1
$ADB shell input keyevent KEYCODE_WAKEUP >/dev/null 2>&1
$ADB shell wm dismiss-keyguard >/dev/null 2>&1

shot() {
  $ADB shell input keyevent KEYCODE_WAKEUP >/dev/null 2>&1
  $ADB shell wm dismiss-keyguard >/dev/null 2>&1
  $ADB exec-out screencap -p > $OUT/$1.png
  # A blank frame is what a sleeping display looks like, and it passes every
  # later check silently, so wake once and take it again before believing it.
  if [ "$(stat -c%s $OUT/$1.png 2>/dev/null || echo 0)" -lt 20000 ]; then
    echo "SHOT-RETRY $1 blank frame" >> $OUT/tour.log
    $ADB shell input keyevent KEYCODE_WAKEUP >/dev/null 2>&1
    sleep 4
    $ADB exec-out screencap -p > $OUT/$1.png
  fi
  echo "SHOT $1 $(stat -c%s $OUT/$1.png 2>/dev/null || echo 0)" >> $OUT/tour.log
}
dump() {
  rm -f /tmp/ui.xml
  # The device-side file has to go too: when uiautomator fails, the pull would
  # quietly hand back the previous screen's dump and every later matcher would
  # read a screen that is no longer there.
  $ADB shell rm -f /sdcard/ui.xml >/dev/null 2>&1
  for i in 1 2 3; do
    timeout 25 $ADB shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
    $ADB pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1
    [ -s /tmp/ui.xml ] && break
    sleep 2
  done
  [ -s /tmp/ui.xml ] || echo "DUMP-FAIL" >> $OUT/tour.log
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

set_font() {
  $ADB shell settings put system font_scale "$1"
  echo "FONT-SCALE $1" >> $OUT/tour.log
}
# The app follows the phone's language now, so the phone is what the tour
# switches. Root is already taken before this runs.
set_locale() {
  $ADB shell "setprop persist.sys.locale $1" >/dev/null 2>&1
  $ADB shell "setprop ctl.restart zygote" >/dev/null 2>&1
  echo "LOCALE $1" >> $OUT/tour.log
  sleep 25
  $ADB wait-for-device
  sleep 5
}
launch() {
  $ADB shell am force-stop $PKG; sleep 2
  $ADB shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER \
    -n $PKG/com.example.MainActivity >> $OUT/tour.log 2>&1
  sleep 14
}
dismiss_tutorial() {
  # The first-run guide is a card with Skip and Next buttons, not a dialog, and
  # it speaks whatever language the phone does. Miss it and it sits over the
  # card the whole tour is here to photograph.
  for i in 1 2 3 4 5 6; do
    dump
    if grep -q 'text="Skip"' /tmp/ui.xml || grep -q 'text="تخطي"' /tmp/ui.xml; then
      tapText "Skip" 2 || tapText "تخطي" 2
      continue
    fi
    if grep -q 'text="Next"' /tmp/ui.xml || grep -q 'text="التالي"' /tmp/ui.xml; then
      tapText "Next" 2 || tapText "التالي" 2
      continue
    fi
    break
  done
  dump
  if grep -q 'text="تخطي"' /tmp/ui.xml || grep -q 'text="Skip"' /tmp/ui.xml; then
    echo "TUTORIAL-STILL-UP" >> $OUT/tour.log
  fi
}

set_font 1.0

# The first run, as a new user meets it now: the app speaks the phone's
# language from the first frame, so there is no chooser to cross. The emulator
# is en-US, so this is the English app.
launch
sleep 6
shot first_run_en
dump; cp /tmp/ui.xml $OUT/ui-first_run_en.xml 2>/dev/null
dismiss_tutorial
sleep 3
shot home_en
dump; cp /tmp/ui.xml $OUT/ui-home_en.xml 2>/dev/null

# Same install, same day, the other language. The line of the day has to be the
# same line read in Arabic, not a second line picked for the same date. The
# phone's language is what changes; the app's data is left alone.
set_locale ar-EG
launch
sleep 6
dismiss_tutorial
sleep 2
shot home_ar_same_install
dump; cp /tmp/ui.xml $OUT/ui-home_ar_same_install.xml 2>/dev/null
set_locale en-US
launch
sleep 6

# Then the same install with the phone in Arabic: this is the app he is building
# it for, and the card in the language it was written in.
set_locale ar-EG
$ADB shell pm clear $PKG >/dev/null 2>&1
$ADB shell pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
$ADB shell input keyevent KEYCODE_WAKEUP >/dev/null 2>&1
$ADB shell wm dismiss-keyguard >/dev/null 2>&1
echo "LOCALE-NOW $($ADB shell getprop persist.sys.locale | tr -d '\r')" >> $OUT/tour.log
launch
sleep 10
shot first_run_ar
dismiss_tutorial
sleep 3
shot home_ar
dump; cp /tmp/ui.xml $OUT/ui-home_ar.xml 2>/dev/null

# The wisdom card. It is the one thing on the home screen that has to be seen to
# be believed, so the tour scrolls until its label is on screen and shoots the
# card, the house behind it, and the share sheet its own button opens.
dismiss_tutorial
sleep 2
for i in 1 2 3 4; do
  dump
  grep -q 'حكمة النهاردة\|Today.s line' /tmp/ui.xml && break
  $ADB shell input swipe 540 1600 540 900 300
  sleep 2
done
shot wisdom_card
dump; cp /tmp/ui.xml $OUT/ui-wisdom_card.xml 2>/dev/null
if grep -q 'حكمة النهاردة' /tmp/ui.xml; then
  echo "WISDOM-CARD on screen in Arabic" >> $OUT/tour.log
elif grep -q 'Today.s line' /tmp/ui.xml; then
  echo "WISDOM-CARD on screen in English" >> $OUT/tour.log
else
  echo "WISDOM-CARD not found after scrolling" >> $OUT/tour.log
fi
if tapText "بيت الحكم" 3 || tapText "The house" 3; then
  shot wisdom_house
  dump; cp /tmp/ui.xml $OUT/ui-wisdom_house.xml 2>/dev/null
  echo "WISDOM-HOUSE opened" >> $OUT/tour.log
  $ADB shell input keyevent 4; sleep 2
else
  echo "MISS wisdom house" >> $OUT/tour.log
fi
if tapText "مشاركة" 4 || tapText "Share" 4; then
  sleep 4
  # The shot alone cannot tell a chooser from a crash: the launcher looks like a
  # picture too. So ask the window manager which window has focus, and keep the
  # logcat either way.
  $ADB shell dumpsys window > "$OUT/window-share.txt" 2>/dev/null
  $ADB logcat -d -v brief > "$OUT/logcat-share.txt" 2>/dev/null
  if grep -qi 'ResolverActivity' "$OUT/window-share.txt"; then
    echo "WISDOM-SHARE chooser is on screen" >> $OUT/tour.log
  else
    echo "WISDOM-SHARE no chooser; focus was: $(grep -m1 mCurrentFocus "$OUT/window-share.txt")" >> $OUT/tour.log
  fi
  shot wisdom_share_sheet
  $ADB shell input keyevent 4; sleep 2
else
  echo "MISS wisdom share" >> $OUT/tour.log
fi
WISDOM_SHOTS=0
for s in wisdom_card wisdom_house wisdom_share_sheet; do
  [ -s $OUT/$s.png ] && WISDOM_SHOTS=$((WISDOM_SHOTS+1))
done
echo "WISDOM-SHOTS $WISDOM_SHOTS of 3" >> $OUT/tour.log

# Back to English for the rest of the tour, whose matchers are English.
set_locale en-US
$ADB shell pm clear $PKG >/dev/null 2>&1
$ADB shell pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
launch
sleep 6
dismiss_tutorial
sleep 3

shot home_simple
dump; cp /tmp/ui.xml $OUT/ui-home_simple.xml 2>/dev/null

# The lamp has to be alive, and a still picture cannot prove that. Four raw
# frames, cropped to where the lamp is, and the pixels that changed between
# them. A dead lamp gives zeros.
lamp_motion() {
  local i
  rm -f /tmp/lamp_*.raw
  for i in $(seq 1 10); do
    $ADB exec-out screencap > /tmp/lamp_$i.raw 2>/dev/null
    sleep 0.25
  done
  python3 - "$OUT" >> $OUT/tour.log <<'PYEOF'
import struct, sys, zlib
out = sys.argv[1]

def load(p):
    d = open(p, 'rb').read()
    w, h, f = struct.unpack('<III', d[:12])
    return w, h, d[12:]

frames = [load('/tmp/lamp_%d.raw' % i) for i in range(1, 11)]
w, h, _ = frames[0]
stride = len(frames[0][2]) // h

# The lamp box, and a control box of the same size over empty sky. The star
# field moves too, so a change in the lamp box only means something if it is
# far larger than the same change over nothing.
lx0, lx1 = int(w * 0.33), int(w * 0.67)
ly0, ly1 = int(h * 0.40), int(h * 0.60)
cx0, cx1 = int(w * 0.02), int(w * 0.02) + (lx1 - lx0)
cy0, cy1 = int(h * 0.25), int(h * 0.25) + (ly1 - ly0)

def box(d, x0, x1, y0, y1):
    o = bytearray()
    for y in range(y0, y1, 2):
        row = y * stride
        o += d[row + x0 * 4: row + x1 * 4]
    return o

def diff(a, b):
    return sum(1 for x, z in zip(a, b) if abs(x - z) > 8)

lamp_d = [diff(box(frames[0][2], lx0, lx1, ly0, ly1), box(f[2], lx0, lx1, ly0, ly1)) for f in frames[1:]]
ctl_d = [diff(box(frames[0][2], cx0, cx1, cy0, cy1), box(f[2], cx0, cx1, cy0, cy1)) for f in frames[1:]]
print('LAMP-MOTION frames=%d lamp_box_max=%d control_box_max=%d' % (len(frames), max(lamp_d), max(ctl_d)))

best = max(range(1, len(frames)), key=lambda i: lamp_d[i - 1])
w2, h2, data = frames[best]
rows = b''.join(b'\x00' + data[y * stride: y * stride + w2 * 4] for y in range(h2))

def chunk(tag, payload):
    return (struct.pack('>I', len(payload)) + tag + payload
            + struct.pack('>I', zlib.crc32(tag + payload) & 0xffffffff))

png = (b'\x89PNG\r\n\x1a\n'
       + chunk(b'IHDR', struct.pack('>IIBBBBB', w2, h2, 8, 6, 0, 0, 0))
       + chunk(b'IDAT', zlib.compress(rows, 6))
       + chunk(b'IEND', b''))
name = 'lamp_frame_%d.png' % best
open(out + '/' + name, 'wb').write(png)
print('LAMP-FRAME %s changed_px=%d' % (name, lamp_d[best - 1]))
PYEOF
}
lamp_motion

# The blink lasts about a fifth of a second, and a screenshot every second will
# not catch it. So the home is recorded for twelve seconds and the frames are
# read afterwards, where the closed eyes can be found and looked at.
$ADB shell screenrecord --time-limit 12 --bit-rate 4000000 /sdcard/lamp.mp4 > $OUT/lamp-record.log 2>&1 &
LREC=$!
sleep 13
wait $LREC 2>/dev/null
$ADB pull /sdcard/lamp.mp4 $OUT/lamp.mp4 >> $OUT/tour.log 2>&1
ls -l $OUT/lamp.mp4 >> $OUT/tour.log 2>/dev/null

# The lists, the filter and the cards moved down the menu, not away. The tour
# walks in the way a reader now does: menu, the notebook, then the filter.
tapText "more"
shot more_sheet_normal
dump; cp /tmp/ui.xml $OUT/ui-more_sheet_normal.xml 2>/dev/null
tapText "notes &" 3 || tapText "الملاحظات" 3
sleep 3
shot home_notebook
dump; cp /tmp/ui.xml $OUT/ui-home_notebook.xml 2>/dev/null
tapText "all ("
shot filter_sheet_normal
$ADB shell input keyevent 4; sleep 2
tapId "btn_home_back" || tapText "back" 3
sleep 2
shot home_simple_again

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
dump; cp /tmp/ui.xml $OUT/ui-sticker_added.xml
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
  # Multi-pointer gesture injector runs with adb shell authority.
  BT=$(ls "$ANDROID_HOME/build-tools" | sort -V | tail -1)
  mkdir -p /tmp/touch
  javac -source 8 -target 8 -cp "$ANDROID_HOME/platforms/android-34/android.jar" -d /tmp/touch ci/StickerTouch.java
  "$ANDROID_HOME/build-tools/$BT/d8" --output /tmp/touch /tmp/touch/StickerTouch.class
  (cd /tmp/touch && zip -q /tmp/touch.jar classes.dex)
  $ADB push /tmp/touch.jar /data/local/tmp/touch.jar
  $ADB shell CLASSPATH=/data/local/tmp/touch.jar app_process /system/bin StickerTouch $((sx+130)) $((sy-170))
  sleep 3
  shot sticker_transformed
  dump; cp /tmp/ui.xml $OUT/ui-sticker_transformed.xml
fi
$ADB shell am force-stop $PKG
sleep 2
launch
sleep 3
# Saved note must be reopened without touching its sticker data. It lives in
# the notebook one tap down the menu now, so that is the way in.
tapText "more" 3 || true
tapText "notes &" 3 || tapText "الملاحظات" 3 || true
sleep 3
tapText "untitled" 4 || tapText "a small line" 4 || tapText "the lamp" 4
$ADB shell input keyevent 4; sleep 2
shot sticker_restarted
dump; cp /tmp/ui.xml $OUT/ui-sticker_restarted.xml
$ADB shell pkill -INT screenrecord
wait $RECORD_PID
$ADB pull /sdcard/stickers.mp4 $OUT/stickers.mp4

# The butterfly is not on a timer: it arrives when a note lands. The note this
# tour wrote is already in the notebook, so a fresh launch is that moment again
# in a new process, at a time the tour controls. The butterfly carries a test
# tag, so the hierarchy answers whether it is on screen, not the eye.
$ADB shell am force-stop $PKG; sleep 2
$ADB shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER \
  -n $PKG/com.example.MainActivity >> $OUT/tour.log 2>&1
sleep 3
dump
if grep -q 'lampo_butterfly' /tmp/ui.xml; then
  echo "BUTTERFLY on screen three seconds after launch" >> $OUT/tour.log
else
  echo "BUTTERFLY not up three seconds after launch" >> $OUT/tour.log
fi
shot butterfly_live
sleep 3
dump
if grep -q 'lampo_butterfly' /tmp/ui.xml; then
  echo "BUTTERFLY still up six seconds after launch" >> $OUT/tour.log
else
  echo "BUTTERFLY gone by six seconds" >> $OUT/tour.log
fi
sleep 4
dump
if grep -q 'lampo_butterfly' /tmp/ui.xml; then
  echo "BUTTERFLY still up ten seconds after launch" >> $OUT/tour.log
else
  echo "BUTTERFLY gone by ten seconds" >> $OUT/tour.log
fi
shot butterfly_gone

echo "STEP done" >> $OUT/tour.log
