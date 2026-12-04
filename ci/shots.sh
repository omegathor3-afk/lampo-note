#!/bin/bash
set +e
PKG=com.aistudio.spaceocean.rvmpxq
OUT=/tmp/shots; mkdir -p $OUT
exec > $OUT/script.log 2>&1
echo "STEP start"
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
echo "STEP install"
$ADB install -r app/build/outputs/apk/play/debug/*.apk
$ADB root >/dev/null 2>&1; sleep 3
$ADB shell pm clear $PKG >/dev/null 2>&1
printf '%s' "<?xml version='1.0' encoding='utf-8' standalone='yes' ?><map><string name=\"preferred_language\">en</string></map>" > /tmp/loc.xml
$ADB shell mkdir -p /data/data/$PKG/shared_prefs
$ADB push /tmp/loc.xml /data/data/$PKG/shared_prefs/space_ocean_locale_prefs.xml
$ADB shell pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
dump() {
  rm -f /tmp/ui.xml
  for i in 1 2 3; do
    timeout 25 $ADB shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
    $ADB pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1
    [ -s /tmp/ui.xml ] && break
    sleep 2
  done
}
tapImpl() {
  dump
  local coords
  coords=$(python3 - "$1" "$2" <<'PY'
import sys, re, xml.etree.ElementTree as ET
needle = sys.argv[1].lower(); exact = sys.argv[2] == 'exact'
try:
    root = ET.parse('/tmp/ui.xml').getroot()
except Exception:
    print(''); raise SystemExit
for node in root.iter('node'):
    for attr in ('text', 'content-desc'):
        value = (node.get(attr) or '').lower()
        hit = (value.strip() == needle) if exact else (needle in value)
        if hit:
            b = [int(x) for x in re.findall(r'\d+', node.get('bounds', '[0,0][0,0]'))]
            print((b[0] + b[2]) // 2, (b[1] + b[3]) // 2)
            raise SystemExit
print('')
PY
)
  if [ -z "$coords" ]; then echo "MISS $1" >> $OUT/tour.log; return 1; fi
  echo "TAP $1 -> $coords" >> $OUT/tour.log
  $ADB shell input tap $coords
  sleep ${3:-3}
}
tapText() { tapImpl "$1" inexact "${2:-3}"; }
tapExact() { tapImpl "$1" exact "${2:-3}"; }
check() {
  dump
  python3 - "$1" "$2" <<'PY'
import sys, xml.etree.ElementTree as ET
label, needle = sys.argv[1], sys.argv[2].lower()
present = False
try:
    root = ET.parse('/tmp/ui.xml').getroot()
    for node in root.iter('node'):
        for attr in ('text', 'content-desc'):
            if needle in (node.get(attr) or '').lower():
                present = True; break
        if present: break
except Exception:
    pass
with open('/tmp/shots/tour.log', 'a') as f:
    f.write(f"CHECK {label}: {'PRESENT' if present else 'ABSENT'}\n")
PY
}
shot() { $ADB exec-out screencap -p > $OUT/$1.png; echo "SHOT $1" >> $OUT/tour.log; cp /tmp/ui.xml $OUT/ui-$1.xml 2>/dev/null; }
snap() { dump; shot $1; }
back() { $ADB shell input keyevent 4; sleep 2; }
launch_test() { $ADB shell am force-stop $PKG; sleep 2; $ADB shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $PKG/com.example.MainActivity --ez lampo_test_ads true >> $OUT/tour.log 2>&1; sleep 12; }

echo "TOUR sticker-drag" >> $OUT/tour.log
launch_test
tapText "Video Demo" 5
snap s-00-note-open
# find the teddy sticker and record its center
find_sticker() {
  dump
  python3 - <<'PY' > /tmp/sticker_pos.txt
import re, xml.etree.ElementTree as ET
try:
    root = ET.parse('/tmp/ui.xml').getroot()
    for node in root.iter('node'):
        t = node.get('text') or ''
        if '\U0001F9F8' in t:
            b = [int(x) for x in re.findall(r'\d+', node.get('bounds', '[0,0][0,0]'))]
            print((b[0]+b[2])//2, (b[1]+b[3])//2)
            break
except Exception:
    pass
PY
}
find_sticker
BEFORE=$(cat /tmp/sticker_pos.txt)
echo "STICKER-BEFORE: $BEFORE" >> $OUT/tour.log
if [ -n "$BEFORE" ]; then
  CX=$(echo $BEFORE | cut -d' ' -f1); CY=$(echo $BEFORE | cut -d' ' -f2)
  # slow deliberate drag: +300 x, +400 y
  $ADB shell input swipe $CX $CY $((CX+300)) $((CY+400)) 900
  sleep 2
  snap s-01-after-drag1
  find_sticker
  AFTER=$(cat /tmp/sticker_pos.txt)
  echo "STICKER-AFTER-1: $AFTER (expected +300 +400)" >> $OUT/tour.log
  python3 - "$BEFORE" "$AFTER" <<'PY' >> $OUT/tour.log
import sys
b = sys.argv[1].split(); a = sys.argv[2].split()
if len(b) == 2 and len(a) == 2:
    dx, dy = int(a[0])-int(b[0]), int(a[1])-int(b[1])
    ok = abs(dx-300) <= 60 and abs(dy-400) <= 60
    print(f"DRAG1-RESULT: dx={dx} dy={dy} -> {'PASS' if ok else 'FAIL'}")
else:
    print("DRAG1-RESULT: FAIL (sticker lost)")
PY
  # drag back to roughly where it started
  CX2=$(echo $AFTER | cut -d' ' -f1); CY2=$(echo $AFTER | cut -d' ' -f2)
  $ADB shell input swipe $CX2 $CY2 $CX $CY 900
  sleep 2
  find_sticker
  BACK=$(cat /tmp/sticker_pos.txt)
  echo "STICKER-AFTER-2: $BACK (expected back near $BEFORE)" >> $OUT/tour.log
  python3 - "$BEFORE" "$BACK" <<'PY' >> $OUT/tour.log
import sys
b = sys.argv[1].split(); a = sys.argv[2].split()
if len(b) == 2 and len(a) == 2:
    dx, dy = int(a[0])-int(b[0]), int(a[1])-int(b[1])
    ok = abs(dx) <= 60 and abs(dy) <= 60
    print(f"DRAG2-RESULT: dx={dx} dy={dy} -> {'PASS' if ok else 'FAIL'}")
else:
    print("DRAG2-RESULT: FAIL (sticker lost)")
PY
  snap s-02-after-drag2
else
  echo "DRAG1-RESULT: FAIL (no sticker found)" >> $OUT/tour.log
fi
$ADB logcat -d -b crash > $OUT/crash.log 2>&1
echo "STEP done"
cd $GITHUB_WORKSPACE
git config user.name "ci"; git config user.email "ci@example.com"
git checkout --orphan sticker-drag-out; git rm -rf . >/dev/null 2>&1
cp $OUT/* . ; git add -A; git commit -qm shots
git push -f origin sticker-drag-out > $OUT/push.log 2>&1
