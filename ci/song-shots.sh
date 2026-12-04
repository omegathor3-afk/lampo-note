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
$ADB install -r app/build/outputs/apk/debug/*.apk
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


tapId() {
  dump
  local coords
  coords=$(python3 - "$1" <<'PY2'
import sys, re, xml.etree.ElementTree as ET
needle = sys.argv[1]
try:
    root = ET.parse('/tmp/ui.xml').getroot()
except Exception:
    print(''); raise SystemExit
for node in root.iter('node'):
    if (node.get('resource-id') or '') == needle:
        b = [int(x) for x in re.findall(r'\d+', node.get('bounds', '[0,0][0,0]'))]
        print((b[0] + b[2]) // 2, (b[1] + b[3]) // 2)
        raise SystemExit
print('')
PY2
)
  if [ -z "$coords" ]; then echo "MISSID $1" >> $OUT/tour.log; return 1; fi
  echo "TAPID $1 -> $coords" >> $OUT/tour.log
  $ADB shell input tap $coords
  sleep ${2:-2}
}
dismiss_perm() {
  tapId "com.android.permissioncontroller:id/permission_allow_button" 2 >/dev/null 2>&1 || true
  $ADB shell pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
}

log_texts() {
  dump
  python3 - <<'PY2' >> $OUT/tour.log 2>&1
import xml.etree.ElementTree as ET
try:
    root=ET.parse('/tmp/ui.xml').getroot()
except Exception:
    print('TEXTS none'); raise SystemExit
seen=[]
for n in root.iter('node'):
    for a in ('text','content-desc'):
        v=(n.get(a) or '').strip()
        if v and v not in seen: seen.append(v)
print('TEXTS ' + ' | '.join(seen[:40]))
PY2
}

echo "TOUR song" >> $OUT/tour.log
$ADB shell am force-stop $PKG; sleep 2
$ADB shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $PKG/com.example.MainActivity --ez lampo_open_song true >> $OUT/tour.log 2>&1
sleep 9
dismiss_perm
sleep 1
snap s-00-idle
check s-lamp "lamp"
check s-radiator "radiator"
tapExact "Play" 1
for i in $(seq 1 13); do
  sleep 1
  snap s-$(printf %02d $i)-play
done
check s-play-words "past three"
$ADB shell am force-stop $PKG; sleep 2
$ADB shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $PKG/com.example.MainActivity --ez lampo_open_song true --es lampo_song long-way-home >> $OUT/tour.log 2>&1
sleep 8
dismiss_perm
snap lw-00-idle
check lw-title "long way home"
tapExact "Play" 1
for i in $(seq 1 8); do sleep 1; snap lw-$(printf %02d $i)-play; done

for pair in "second-cup:the second cup:sc" "house-keeps:what the house keeps:hk"; do
  SLUG=${pair%%:*}; REST=${pair#*:}; TITLE=${REST%%:*}; PFX=${REST##*:}
  $ADB shell am force-stop $PKG; sleep 2
  $ADB shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $PKG/com.example.MainActivity --ez lampo_open_song true --es lampo_song $SLUG >> $OUT/tour.log 2>&1
  sleep 8
  dismiss_perm
  snap $PFX-00-idle
  check $PFX-title "$TITLE"
  tapExact "Play" 1
  for i in 1 2 3 4 5; do sleep 1; snap $PFX-$(printf %02d $i)-play; done
done
$ADB logcat -d -b crash > $OUT/crash.log 2>&1
echo "STEP done"

echo "TOUR styles" >> $OUT/tour.log
$ADB shell am force-stop $PKG; sleep 2
$ADB shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $PKG/com.example.MainActivity --ez lampo_test_ads true >> $OUT/tour.log 2>&1
sleep 10
dismiss_perm
sleep 1
log_texts
tapText "Video Demo" 5
tapText "Tools" 3
for k in 1 2 3 4 5 6; do
  tapText "Video Story" 1 && break
  $ADB shell input swipe 900 1086 400 1086; sleep 1
done
tapText "Generate" 5
snap st-00-styles-en
check st-typewriter "typewriter"
check st-cinematic "cinematic"
check st-cosmic "cosmic"
check st-no-scene "scene animation"
printf '%s' "<?xml version='1.0' encoding='utf-8' standalone='yes' ?><map><string name=\"preferred_language\">ar</string></map>" > /tmp/loc.xml
$ADB push /tmp/loc.xml /data/data/$PKG/shared_prefs/space_ocean_locale_prefs.xml >/dev/null 2>&1
$ADB shell pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
$ADB shell am force-stop $PKG; sleep 2
$ADB shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $PKG/com.example.MainActivity --ez lampo_test_ads true >> $OUT/tour.log 2>&1
sleep 10
dismiss_perm
sleep 1
log_texts
tapText "Video Demo" 5
tapText "Tools" 3
for k in 1 2 3 4 5 6; do
  tapText "Video Story" 1 && break
  $ADB shell input swipe 400 1086 900 1086; sleep 1
done
tapText "Generate" 5
snap st-01-styles-ar
log_texts

echo "shots kept in $OUT for the upload step"
exit 0
