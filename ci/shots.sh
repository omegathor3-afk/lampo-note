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
    $ADB shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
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

# Writer tools -> video generator
tapText "Tools" 5 || tapText "أدوات" 5
shot 31-tools-sheet
$ADB shell uiautomator dump /sdcard/ui31.xml >/dev/null 2>&1; $ADB pull /sdcard/ui31.xml $OUT/ui-31.xml >/dev/null 2>&1
tapText "video" 6 || tapText "فيديو" 6
shot 32-video-sheet
$ADB shell uiautomator dump /sdcard/ui32.xml >/dev/null 2>&1; $ADB pull /sdcard/ui32.xml $OUT/ui-32.xml >/dev/null 2>&1
echo "STEP video sheet"

# Open the real generator sheet
tapText "Generate" 4 || tapText "توليد" 4
sleep 4
shot 32b-generator-sheet
$ADB shell uiautomator dump /sdcard/ui32b.xml >/dev/null 2>&1; $ADB pull /sdcard/ui32b.xml $OUT/ui-32b.xml >/dev/null 2>&1
# Scene style
tapText "Scene Animation" 4 || tapText "مشهد" 4
sleep 1
shot 34-scene-a
sleep 1
shot 34-scene-b
sleep 1
shot 34-scene-c
sleep 1
shot 34-scene-d
$ADB shell uiautomator dump /sdcard/ui34.xml >/dev/null 2>&1; $ADB pull /sdcard/ui34.xml $OUT/ui-34.xml >/dev/null 2>&1
# Export
$ADB shell rm -rf /sdcard/Android/data/$PKG/files/Movies
tapText "Export" 4 || $ADB shell input tap 540 2190
echo "STEP export tapped"
MOVIES=/sdcard/Android/data/$PKG/files/Movies
for i in $(seq 1 60); do
  f=$($ADB shell ls $MOVIES 2>/dev/null | tr -d '\r' | grep -m1 '\.mp4$')
  if [ -n "$f" ]; then echo "FOUND $f after $((i*5))s" >> $OUT/tour.log; break; fi
  sleep 5
done
sleep 3
shot 33-after-export
$ADB pull $MOVIES /tmp/movies >/dev/null 2>&1
cp /tmp/movies/*.mp4 $OUT/story-video.mp4 2>/dev/null
ls -l $OUT/story-video.mp4 >> $OUT/tour.log 2>&1
$ADB logcat -d | grep -iE "lampo|MediaCodec|muxer|codec" | tail -80 > $OUT/codec-log.txt
sudo apt-get update -qq >/dev/null 2>&1
sudo apt-get install -y ffmpeg >/dev/null 2>&1
python3 ci/mp4check.py $OUT/story-video.mp4 > $OUT/mp4check.txt 2>&1
cat $OUT/mp4check.txt >> $OUT/tour.log
ffprobe -v error -show_entries format=duration,size,format_name -show_entries stream=codec_name,codec_type,width,height,sample_rate -of default=noprint_wrappers=1 $OUT/story-video.mp4 > $OUT/ffprobe.txt 2>&1
cat $OUT/ffprobe.txt >> $OUT/tour.log
ffmpeg -v error -y -i $OUT/story-video.mp4 -vf "select=eq(n\,20)" -frames:v 1 $OUT/story-frame-early.png >> $OUT/tour.log 2>&1
ffmpeg -v error -y -i $OUT/story-video.mp4 -vf "select=eq(n\,44)" -frames:v 1 $OUT/story-frame-mid.png >> $OUT/tour.log 2>&1
ffmpeg -v error -y -i $OUT/story-video.mp4 -vf "select=eq(n\,68)" -frames:v 1 $OUT/story-frame-late.png >> $OUT/tour.log 2>&1
ffmpeg -v error -y -i $OUT/story-video.mp4 -vf "select=eq(n\,110)" -frames:v 1 $OUT/story-frame-jump.png >> $OUT/tour.log 2>&1
ls -l $OUT/story-frame-*.png >> $OUT/tour.log 2>&1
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
