#!/bin/bash

# Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
# This file is part of Lampo Note (لامبو نوت), proprietary software.
# Copying, modification or distribution without written permission is prohibited.
# See the LICENSE file in the repository root. Contact: omegasong9@gmail.com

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
$ADB install -r app/build/outputs/apk/play/debug/*.apk
$ADB shell pm grant $PKG android.permission.POST_NOTIFICATIONS
$ADB shell monkey -p $PKG -c android.intent.category.LAUNCHER 1
sleep 22

shot() { $ADB exec-out screencap -p > $OUT/$1.png; echo "SHOT $1" >> $OUT/tour.log; }
tap() { $ADB shell input tap $1 $2; sleep ${3:-4}; }
back() { $ADB shell input keyevent KEYCODE_BACK; sleep 3; }
dump() { $ADB shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; $ADB pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1; }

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
$ADB shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; $ADB pull /sdcard/ui.xml $OUT/ui01.xml >/dev/null 2>&1
$ADB shell input swipe 540 1700 540 800 400; sleep 2; shot 02-home-scrolled
$ADB shell input swipe 540 900 540 1700 400; sleep 2

# 2. Music tab: playlists shelf
tapText "Music Playlists" 5; shot 03-music-playlists
$ADB shell input swipe 540 1600 540 900 400; sleep 2; shot 04-music-scrolled
$ADB shell input swipe 540 900 540 1600 400; sleep 2

# 3. Playlist detail
tapText "Deep Focus" 4; shot 05-playlist-detail
tapText "Play all" 6
shot 06-music-playing

# 4. Now playing sheet (tap the player bar track row)
tap 300 2050 5; shot 07-now-playing
tapText "Shuffle" 2
tapText "Repeat mode" 2
tapText "15 min" 2
shot 08-now-playing-modes
tapText "Open music library" 4; shot 09-library
tapText "Lo-Fi" 3; shot 10-library-category
back; back

# 5. Notes tab and writing
tapText "Notes & Lists" 4
tapText "Create new writing" 4; shot 11-writing-menu
tapText "Note" 4
shot 12-editor
$ADB shell input text "Lampo%stest%snote%sabout%smusic"
sleep 2; shot 13-editor-typed
back; sleep 2
shot 14-home-with-note

# 6. Read aloud / reader entry from the note
tapText "Lampo test note" 4
shot 15-note-opened
tapText "Read Aloud" 5; shot 16-reader
back; back

# 7. Settings, themes, language
tapText "Settings" 4; shot 17-settings
tapText "Themes & Animations" 4; shot 18-themes
back
tapText "Language" 4; shot 19-language
tapText "العربية" 6; shot 20-home-arabic
tapText "قوائم الموسيقى" 5; shot 21-music-arabic
back

# 8. Premium / access hub
tapText "LAMPO Premium & Access" 5; shot 22-premium
back

# 9. Focus timer
tapText "Notes & Lists" 4
tapText "Toggle Timer" 4; shot 23-focus-timer
back

timeout 30 $ADB logcat -d -t 400 > $OUT/logcat.txt
cd $GITHUB_WORKSPACE
git config user.name "ci"; git config user.email "ci@example.com"
git checkout --orphan shots-out; git rm -rf . >/dev/null 2>&1
cp $OUT/* . ; git add -A; git commit -qm shots; git push -f origin shots-out
