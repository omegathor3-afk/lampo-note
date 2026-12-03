#!/bin/bash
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
timeout 600 $SDKM/sdkmanager "emulator" "platform-tools" "system-images;android-34;google_apis;x86_64" 2>&1 | tail -3
echo no | $SDKM/avdmanager create avd -n t -k "system-images;android-34;google_apis;x86_64" -d pixel_6 --force
ls -l /dev/kvm > $OUT/kvm.txt 2>&1; $ANDROID_HOME/emulator/emulator -version > $OUT/emuver.txt 2>&1
nohup $ANDROID_HOME/emulator/emulator -avd t -no-window -no-audio -gpu swiftshader_indirect -no-snapshot -no-boot-anim > $OUT/emu.log 2>&1 &
ADB=$ANDROID_HOME/platform-tools/adb
timeout 120 $ADB wait-for-device
for i in $(seq 1 60); do [ "$($ADB shell getprop sys.boot_completed | tr -d '\r')" = "1" ] && break; sleep 4; done
sleep 5
$ADB install -r app/build/outputs/apk/debug/*.apk
$ADB shell pm clear $PKG >/dev/null 2>&1
$ADB root >/dev/null 2>&1; sleep 3
$ADB shell monkey -p $PKG -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1
sleep 12
$ADB shell am force-stop $PKG
printf '%s' "<?xml version='1.0' encoding='utf-8' standalone='yes' ?><map><long name=\"key_ads_disabled_until\" value=\"4102444800000\" /></map>" > /tmp/prefs.xml
$ADB push /tmp/prefs.xml /data/data/$PKG/shared_prefs/lampo_monetization_prefs.xml
$ADB shell am force-stop $PKG
$ADB shell pm grant $PKG android.permission.POST_NOTIFICATIONS
$ADB shell monkey -p $PKG -c android.intent.category.LAUNCHER 1
sleep 22

shot() { $ADB exec-out screencap -p > $OUT/$1.png; echo "SHOT $1" >> $OUT/tour.log; dump; cp /tmp/ui.xml $OUT/ui-$1.xml 2>/dev/null; }
tap() { $ADB shell input tap $1 $2; sleep ${3:-4}; }
back() { $ADB shell input keyevent KEYCODE_BACK; sleep 3; }
dump() {
  rm -f /tmp/ui.xml
  for i in 1 2 3; do
    $ADB shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
    $ADB pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1
    [ -s /tmp/ui.xml ] && break
    sleep 2
  done
}

# Tap the first node whose text or content description contains the given string.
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

# 1. Home
shot 01-home
$ADB shell input swipe 540 1700 540 800 400; sleep 2; shot 02-home-scrolled
$ADB shell input swipe 540 900 540 1700 400; sleep 2

# 2. Music tab and a playlist
tap 748 470 5; shot 03-music-playlists
tap 541 625 4; shot 05-playlist-detail
tap 226 486 5

# 3. Now playing, with a short recording of the music screen
$ADB shell screenrecord --time-limit 22 --bit-rate 4000000 /sdcard/music.mp4 &
sleep 1
tap 300 2050 8; shot 07-now-playing
tap 170 1700 2; tap 912 1700 2; tap 408 2062 2; shot 08-now-playing-modes
sleep 12
$ADB pull /sdcard/music.mp4 $OUT/music.mp4 >/dev/null 2>&1
tapText "Open music library" 8; shot 09-library
$ADB shell input swipe 540 1600 540 900 400; sleep 2; shot 10-library-scrolled
back; back

# 4. Notes and the editor
tap 360 470 4
tap 970 1658 4; shot 11-writing-menu
tap 540 1200 4; shot 12-editor
$ADB shell input text "Lampo%smusic%stest%snote"; sleep 2; shot 13-editor-typed
tap 110 350 4; shot 14-reader
back; sleep 1; back; sleep 2

# 5. Settings, themes and language
tap 998 212 4; shot 15-settings
tapText "Themes" 4; shot 16-themes
$ADB shell screenrecord --time-limit 14 --bit-rate 4000000 /sdcard/theme.mp4 &
sleep 1
tap 300 900 3; tap 700 900 3; tap 300 1300 3
sleep 8
$ADB pull /sdcard/theme.mp4 $OUT/theme.mp4 >/dev/null 2>&1
shot 16b-themes-second
back; sleep 2
tapText "Language" 4; shot 17-language
tapText "Arabic" 5; shot 18-language-switched
back; sleep 2
tap 748 470 4; shot 19-music-arabic
tap 360 470 3
tap 998 212 4; shot 20-settings-arabic
back; sleep 2

# 6. Premium hub
tapText "Premium" 5; shot 21-premium
back; sleep 2
tapText "Timer" 4; shot 22-focus-timer
back

timeout 30 $ADB logcat -d -t 400 > $OUT/logcat.txt
cd $GITHUB_WORKSPACE
git config user.name "ci"; git config user.email "ci@example.com"
git checkout --orphan shots-out; git rm -rf . >/dev/null 2>&1
cp $OUT/* . ; git add -A; git commit -qm shots; git push -f origin shots-out
