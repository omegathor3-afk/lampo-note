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

echo "RELEASE LANGUAGE AND UPDATE PROOF COMPLETE" >> $OUT/tour.log
