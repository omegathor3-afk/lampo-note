#!/bin/bash
set +e
PKG=com.aistudio.spaceocean.rvmpxq
OUT=/tmp/shots; mkdir -p $OUT
exec 3>&1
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
$ADB install -r app/build/outputs/apk/debug/*.apk
$ADB root >/dev/null 2>&1; sleep 3
$ADB shell pm clear $PKG >/dev/null 2>&1
printf '%s' "<?xml version='1.0' encoding='utf-8' standalone='yes' ?><map><long name=\"key_ads_disabled_until\" value=\"4102444800000\" /></map>" > /tmp/prefs.xml
mkdir -p /data/data 2>/dev/null
$ADB shell mkdir -p /data/data/$PKG/shared_prefs
$ADB push /tmp/prefs.xml /data/data/$PKG/shared_prefs/lampo_monetization_prefs.xml
$ADB shell pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
$ADB shell pm grant $PKG android.permission.READ_MEDIA_IMAGES >/dev/null 2>&1
$ADB shell monkey -p $PKG -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1
sleep 18
echo "STEP launch done"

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
  coords=$(python3 - "$1" <<'PY'
import sys, re, xml.etree.ElementTree as ET
needle = sys.argv[1].lower()
try:
    root = ET.parse('/tmp/ui.xml').getroot()
except Exception:
    print('')
    raise SystemExit
for node in root.iter('node'):
    for attr in ('text', 'content-desc'):
        value = (node.get(attr) or '').lower()
        if needle in value:
            b = [int(x) for x in re.findall(r'\d+', node.get('bounds', '[0,0][0,0]'))]
            print((b[0] + b[2]) // 2, (b[1] + b[3]) // 2)
            raise SystemExit
print('')
PY
)
  if [ -z "$coords" ]; then echo "MISS $1" >> $OUT/tour.log; return 1; fi
  echo "TAP $1 -> $coords" >> $OUT/tour.log
  $ADB shell input tap $coords
  sleep ${2:-4}
}
shot() { $ADB exec-out screencap -p > $OUT/$1.png; echo "SHOT $1" >> $OUT/tour.log; }

# Open an existing note in the editor
tapText "Scene Demo" 6 || tapText "Stories List" 5
shot 30-note-opened
$ADB shell uiautomator dump /sdcard/ui30.xml >/dev/null 2>&1; $ADB pull /sdcard/ui30.xml $OUT/ui-30.xml >/dev/null 2>&1
echo "STEP editor ready"

# Stickers tour
tapText "Tools" 5 || tapText "أدوات" 5
sleep 2
for k in 1 2 3 4; do
  $ADB shell input swipe 900 1086 500 1086 300
  sleep 1
  tapText "Stickers" 1 && break
done
shot 40-tabs-scrolled
sleep 2
shot 41-sticker-picker
$ADB shell uiautomator dump /sdcard/u41.xml >/dev/null 2>&1; $ADB pull /sdcard/u41.xml $OUT/ui-41.xml >/dev/null 2>&1
$ADB shell input swipe 900 1500 900 900 300
sleep 1
shot 42-sticker-picker-scrolled
$ADB shell uiautomator dump /sdcard/u42.xml >/dev/null 2>&1; $ADB pull /sdcard/u42.xml $OUT/ui-42.xml >/dev/null 2>&1
tapText "Mine" 3 || tapText "My" 3 || tapText "ملصقاتي" 3
sleep 1
shot 43-mine
$ADB shell uiautomator dump /sdcard/u43.xml >/dev/null 2>&1; $ADB pull /sdcard/u43.xml $OUT/ui-43.xml >/dev/null 2>&1
$ADB shell input tap 123 2220
sleep 1
shot 44-create-dialog
$ADB logcat -d -b crash > $OUT/crash.log 2>&1
$ADB logcat -d | grep -E "spaceocean|has died|Force finishing|am_kill|am_crash|ANR in|FATAL EXCEPTION" | tail -40 > $OUT/crash2.log
$ADB shell uiautomator dump /sdcard/u44.xml >/dev/null 2>&1; $ADB pull /sdcard/u44.xml $OUT/ui-44.xml >/dev/null 2>&1
$ADB shell input tap 474 1392
sleep 1
shot 45-sticker-text-filled
tapText "Add sticker" 3
shot 46-after-add
$ADB shell input tap 984 1593
sleep 3
sleep 2
shot 47-placed-on-page
echo "STEP done"

echo "=== TOUR LOG ===" >&3
cat $OUT/tour.log >&3 2>&1
echo "=== FFPROBE ===" >&3
cat $OUT/ffprobe.txt >&3 2>&1
echo "=== ARTIFACTS ===" >&3
ls -l $OUT >&3 2>&1
cd $GITHUB_WORKSPACE
git config user.name "ci"; git config user.email "ci@example.com"
git checkout --orphan shots-out; git rm -rf . >/dev/null 2>&1
cp $OUT/* . ; git add -A; git commit -qm shots
git push -f origin shots-out > $OUT/push.log 2>&1
echo "PUSH EXIT $?" >&3
cat $OUT/push.log >&3
echo "=== SCRIPT LOG ===" >&3
cat $OUT/script.log >&3
