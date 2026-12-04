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
  for i in 1 2 3 4 5 6; do
    timeout 25 $ADB shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
    $ADB pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1
    [ -s /tmp/ui.xml ] && break
    echo "DUMP-FAIL attempt $i" >> $OUT/tour.log
    sleep 3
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

echo "TOUR music-sheet-fix" >> $OUT/tour.log
launch_test
snap m-00-home
check home-mini-bar "tap to choose"
# start playback from the mini bar
tapExact "Play" 4
snap m-01-after-play-tap
check bar-playing "playing now"
# open the now-playing sheet via the track info area
tapText "Playing now" 2
snap m-02-sheet-just-opened
check sheet-on-open "now playing"
# watch whether it survives (user says it slides up and closes)
sleep 5
snap m-03-sheet-after-5s
check sheet-after-5s "now playing"
sleep 5
snap m-03b-sheet-after-10s
check sheet-after-10s "now playing"
sleep 10
snap m-03c-sheet-after-20s
check sheet-after-20s "now playing"
# retry open several times like the user did
for i in 1 2 3; do
  tapText "Playing now" 2
  dump
  check sheet-retry-$i "now playing"
  sleep 3
done
snap m-04-after-retries
# if the sheet is open now, test its controls
tapExact "Pause" 3
snap m-05-sheet-pause
check sheet-pause-state "play"
back
sleep 1
# bar buttons: pause, play, next, volume
tapExact "Pause" 3
snap m-06-bar-paused
check bar-paused "tap to choose"
tapExact "Play" 3
snap m-07-bar-playing
if ! tapExact "Next Track" 3; then $ADB shell input tap 868 2064; sleep 3; echo "TAP next-by-coords" >> $OUT/tour.log; fi
snap m-08-after-next
if ! tapExact "Volume" 2; then $ADB shell input tap 786 2064; sleep 2; echo "TAP volume-by-coords" >> $OUT/tour.log; fi
snap m-09-volume-inline
check volume-slider "volume"
$ADB logcat -d -b crash > $OUT/crash.log 2>&1
echo "STEP done"
cd $GITHUB_WORKSPACE
git config user.name "ci"; git config user.email "ci@example.com"
git checkout --orphan music-fix-out; git rm -rf . >/dev/null 2>&1
cp $OUT/* . ; git add -A; git commit -qm shots
git push -f origin music-fix-out > $OUT/push.log 2>&1
