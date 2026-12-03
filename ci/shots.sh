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
$ADB install -r app/build/outputs/apk/play/debug/*.apk
$ADB root >/dev/null 2>&1; sleep 3
$ADB shell pm clear $PKG >/dev/null 2>&1
printf '%s' "<?xml version='1.0' encoding='utf-8' standalone='yes' ?><map><long name=\"key_ads_disabled_until\" value=\"4102444800000\" /></map>" > /tmp/prefs.xml
$ADB shell mkdir -p /data/data/$PKG/shared_prefs
$ADB push /tmp/prefs.xml /data/data/$PKG/shared_prefs/lampo_monetization_prefs.xml
printf '%s' "<?xml version='1.0' encoding='utf-8' standalone='yes' ?><map><string name=\"preferred_language\">en</string></map>" > /tmp/loc.xml
$ADB push /tmp/loc.xml /data/data/$PKG/shared_prefs/space_ocean_locale_prefs.xml
$ADB shell pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
$ADB shell monkey -p $PKG -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1
sleep 18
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
    print(''); raise SystemExit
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
shot() { $ADB exec-out screencap -p > $OUT/$1.png; echo "SHOT $1" >> $OUT/tour.log; cp /tmp/ui.xml $OUT/ui-$1.xml 2>/dev/null; }
snap() { dump; shot $1; }
back() { $ADB shell input keyevent 4; sleep 2; }

snap en-00-home
$ADB shell input swipe 540 1700 540 800 400; sleep 2; snap en-01-home-scrolled
$ADB shell input swipe 540 900 540 1700 400; sleep 2
tapText "Create new writing" 4; snap en-02-writing-menu
tapText "Story" 5 || tapText "Note" 5
snap en-03-editor
# focus the first edit field and type
dump
XY=$(python3 - <<'PY'
import re, xml.etree.ElementTree as ET
r = ET.parse('/tmp/ui.xml').getroot()
for n in r.iter('node'):
    if 'EditText' in (n.get('class') or ''):
        b = [int(x) for x in re.findall(r'\d+', n.get('bounds'))]
        print((b[0]+b[2])//2, (b[1]+b[3])//2); break
PY
)
echo "EDIT $XY" >> $OUT/tour.log
[ -n "$XY" ] && $ADB shell input tap $XY && sleep 2
$ADB shell input text "The%srobot%sdances%sunder%sthe%sstars."
sleep 2; snap en-04-typed
tapText "Tools" 5; snap en-05-tools
for t in "Themes" "Paper" "Focus" "Video" "Stickers" "Atmosphere" "Details"; do
  tapText "$t" 3 && snap "en-06-tab-$t"
done
back; back
snap en-07-after-back
$ADB logcat -d -b crash > $OUT/crash.log 2>&1
echo "STEP done"
cd $GITHUB_WORKSPACE
git config user.name "ci"; git config user.email "ci@example.com"
git checkout --orphan shots-en-out; git rm -rf . >/dev/null 2>&1
cp $OUT/* . ; git add -A; git commit -qm shots
git push -f origin shots-en-out > $OUT/push.log 2>&1
