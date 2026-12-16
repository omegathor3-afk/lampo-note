#!/bin/bash

# Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
# This file is part of Lampo Note (لامبو نوت), proprietary software.
# Copying, modification or distribution without written permission is prohibited.
# See the LICENSE file in the repository root. Contact: omegasong9@gmail.com

# First-run proof tour: a fresh install must ask for the language before the
# guide, and the guide must then speak the language that was chosen. Two cases
# run back to back (English, then Arabic) from a cleared data directory, and the
# uiautomator dumps plus screenshots land in /tmp/shots (uploaded as an artifact).
set +e
PKG=com.aistudio.spaceocean.rvmpxq
OUT=/tmp/shots; mkdir -p $OUT
exec > $OUT/script.log 2>&1
echo "STEP start" > $OUT/tour.log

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

APK=$(ls app/build/outputs/apk/play/debug/*.apk 2>/dev/null | head -1)
echo "APK=$APK" >> $OUT/tour.log
$ADB uninstall $PKG >/dev/null 2>&1
$ADB install -r "$APK" >> $OUT/tour.log 2>&1
$ADB shell dumpsys package $PKG | grep -E 'versionCode=|versionName=' >> $OUT/tour.log

dump() {
  rm -f /tmp/ui.xml
  for i in 1 2 3; do
    timeout 25 $ADB shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
    $ADB pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1
    [ -s /tmp/ui.xml ] && return 0
    sleep 2
  done
}
shot() { $ADB exec-out screencap -p > $OUT/$1.png; echo "SHOT $1" >> $OUT/tour.log; cp /tmp/ui.xml $OUT/ui-$1.xml 2>/dev/null; }
check() {
  if grep -q -F "$1" /tmp/ui.xml 2>/dev/null; then echo "PASS $2" >> $OUT/tour.log; else echo "FAIL $2" >> $OUT/tour.log; fi
}
absent() {
  if grep -q -F "$1" /tmp/ui.xml 2>/dev/null; then echo "FAIL $2" >> $OUT/tour.log; else echo "PASS $2" >> $OUT/tour.log; fi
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
  sleep ${2:-3}
}

run_case() {
  local row="$1" title="$2" tag="$3"
  echo "CASE $tag" >> $OUT/tour.log
  $ADB shell am force-stop $PKG; $ADB shell pm clear $PKG >/dev/null 2>&1; sleep 2
  $ADB shell monkey -p $PKG -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1
  sleep 12
  dump; shot "$tag-01-first-screen"
  check "اختر لغتك" "$tag first screen shows the language question"
  check "Choose your language" "$tag first screen subtitle"
  check "first_run_language" "$tag language sheet resource id visible"
  absent "Welcome to Lampo Note" "$tag guide must not appear before the choice"
  absent "أهلاً بك في Lampo Note" "$tag guide must not appear before the choice (ar)"
  tapText "$row" 6
  dump; shot "$tag-02-after-choice"
  check "$title" "$tag guide in the chosen language"
  absent "first_run_language" "$tag language sheet closed after the choice"
}

run_case "English" "Welcome to Lampo Note" "en"
run_case "العربية" "أهلاً بك في Lampo Note" "ar"
echo "STEP done" >> $OUT/tour.log
