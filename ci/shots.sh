#!/bin/bash
# Video-style proof tour: the three writing-based styles are present in both
# languages and the removed Scene Animation style is gone.
# Runs on the emulator from the shots workflow; all evidence lands in /tmp/shots
# (uploaded as a run artifact) and /tmp/shots/tour.log.
set +e
PKG=com.aistudio.spaceocean.rvmpxq
OUT=/tmp/shots; mkdir -p $OUT
exec > $OUT/script.log 2>&1
publish() {
  # Always publish whatever evidence exists, even if the tour died early.
  cd "$GITHUB_WORKSPACE" || return 0
  git config user.name "ci"; git config user.email "ci@example.com"
  echo "STEP publish" >> $OUT/script.log
  BRANCH=scene-removal-out
  : > /tmp/entries.txt
  for f in $OUT/*; do
    [ -f "$f" ] || continue
    H=$(git hash-object -w "$f") || continue
    printf '100644 blob %s\t%s\n' "$H" "$(basename "$f")" >> /tmp/entries.txt
  done
  TREE=$(git mktree < /tmp/entries.txt) || return 0
  COMMIT=$(git commit-tree "$TREE" -m "scene style shots") || return 0
  git update-ref refs/heads/$BRANCH "$COMMIT"
  git push -f origin "$BRANCH" > $OUT/push.log 2>&1
}
trap publish EXIT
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
# Vertical centre of the tools-sheet tab row, taken from whichever tab label is
# currently on screen. RTL reverses the row, so swipes are tried in both
# directions and the y is read from the dump instead of assumed.
tabY() {
  dump
  python3 - <<'PY'
import re, xml.etree.ElementTree as ET
labels = ["الملصقات","الكتابة","مساعد الذكاء","الأجواء","التفاصيل","تصدير وقراءة","الفصول","السمات","الورق والخط","جلسة تركيز","فيديو القصة",
          "Stickers","Writing","AI Muse","Atmosphere","Details","Export & Read","Chapters","Themes","Paper & Font","Focus Sprint","Video Story"]
try:
    root = ET.parse('/tmp/ui.xml').getroot()
except Exception:
    print(1086); raise SystemExit
for node in root.iter('node'):
    if (node.get('text') or '').strip() in labels:
        b = [int(x) for x in re.findall(r'\d+', node.get('bounds', '[0,0][0,0]'))]
        print((b[1] + b[3]) // 2); raise SystemExit
print(1086)
PY
}
tapTab() {
  local label="$1" y dir
  y=$(tabY)
  echo "TABROW y=$y for '$label'" >> $OUT/tour.log
  tapText "$label" 3 && return 0
  for dir in "900 400" "400 900"; do
    set -- $dir
    for i in $(seq 1 7); do
      $ADB shell input swipe $1 "$y" $2 "$y"; sleep 1
      tapText "$label" 2 && return 0
    done
  done
  return 1
}
# Address a widget by its stable Compose testTag (exposed to uiautomator as
# resource-id), so the same tap works in every language.
tapImplId() {
  dump
  local coords
  coords=$(python3 - "$1" "$2" <<'PY'
import sys, re, xml.etree.ElementTree as ET
needle = sys.argv[1]; exact = sys.argv[2] == 'exact'
try:
    root = ET.parse('/tmp/ui.xml').getroot()
except Exception:
    print(''); raise SystemExit
for node in root.iter('node'):
    rid = (node.get('resource-id') or '')
    hit = (rid == needle) if exact else (needle in rid)
    if hit:
        b = [int(x) for x in re.findall(r'\d+', node.get('bounds', '[0,0][0,0]'))]
        print((b[0] + b[2]) // 2, (b[1] + b[3]) // 2)
        raise SystemExit
print('')
PY
)
  if [ -z "$coords" ]; then echo "MISS-ID $1" >> $OUT/tour.log; return 1; fi
  echo "TAP-ID $1 -> $coords" >> $OUT/tour.log
  $ADB shell input tap $coords
  sleep ${3:-3}
}
checkId() {
  dump
  python3 - "$1" "$2" <<'PY'
import sys, xml.etree.ElementTree as ET
label, needle = sys.argv[1], sys.argv[2]
present = False
try:
    root = ET.parse('/tmp/ui.xml').getroot()
    for node in root.iter('node'):
        if needle in (node.get('resource-id') or ''):
            present = True; break
except Exception:
    pass
with open('/tmp/shots/tour.log', 'a') as f:
    f.write(f"CHECK-ID {label}: {'PRESENT' if present else 'ABSENT'}\n")
PY
}
# Swipe the tab row until the tab id is on screen, then tap it.
tapTabId() {
  local id="$1" y dir
  y=$(tabY)
  echo "TABROW y=$y for id '$id'" >> $OUT/tour.log
  tapImplId "$id" inexact 3 && return 0
  # Controlled drags, not flings: a fling can overshoot the tab or be read as a
  # sheet drag. Try both directions because RTL reverses the row.
  for dir in "1000 120" "120 1000"; do
    set -- $dir
    for i in $(seq 1 5); do
      $ADB shell input swipe $1 "$y" $2 "$y" 400; sleep 1
      tapImplId "$id" inexact 2 && return 0
    done
  done
  return 1
}

# Every visible label, for the record and for debugging a failed tap.
dumpTexts() {
  dump
  python3 - "$1" <<'PY'
import sys, xml.etree.ElementTree as ET
tag = sys.argv[1]
seen = []
try:
    root = ET.parse('/tmp/ui.xml').getroot()
    for node in root.iter('node'):
        for attr in ('text', 'content-desc'):
            v = (node.get(attr) or '').strip()
            if v and v not in seen:
                seen.append(v)
except Exception:
    pass
with open('/tmp/shots/tour.log', 'a') as f:
    f.write("TEXTS %s: %s\n" % (tag, " | ".join(seen)))
PY
}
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
set_lang() {
  printf '%s' "<?xml version='1.0' encoding='utf-8' standalone='yes' ?><map><string name=\"preferred_language\">$1</string></map>" > /tmp/loc.xml
  $ADB push /tmp/loc.xml /data/data/$PKG/shared_prefs/space_ocean_locale_prefs.xml >/dev/null 2>&1
  $ADB shell pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
}
launch_test() { $ADB shell am force-stop $PKG; sleep 2; $ADB shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $PKG/com.example.MainActivity --ez lampo_test_ads true >> $OUT/tour.log 2>&1; sleep 12; }

echo "TOUR scene-removal" >> $OUT/tour.log
# The note is a database seed, so its title is the same string in every language.
# Everything after that is addressed by testTag, never by label.
open_video_sheet() {
  local tag="$1"
  tapText "Video Demo" 5
  tapImplId "btn_writer_tools" inexact 3
  tapTabId "tab_tools_video"
  dumpTexts "video-tab-$tag"
  tapImplId "card_tools_video_generator" inexact 5
  sleep 3
  dumpTexts "video-sheet-$tag"
}
prove_styles() {
  local tag="$1"
  snap "v-$tag"
  checkId "$tag-typewriter" "style_typewriter"
  checkId "$tag-scroll" "style_cinematic_scroll"
  checkId "$tag-cosmic" "style_cosmic_glow"
  checkId "$tag-no-scene" "style_scene"
  check "$tag-typewriter-text" "$2"
  check "$tag-scroll-text" "$3"
  check "$tag-cosmic-text" "$4"
  check "$tag-no-scene-text" "$5"
}

# ---- English pass
set_lang en
launch_test
open_video_sheet en
prove_styles en "typewriter" "cinematic scroll" "cosmic glow" "scene animation"
back; sleep 1; back; sleep 1

# ---- Arabic pass
set_lang ar
launch_test
open_video_sheet ar
prove_styles ar "آلة كاتبة" "تمرير سينمائي" "توهج كوني" "مشهد متحرك"

$ADB logcat -d -b crash > $OUT/crash.log 2>&1
echo "STEP done" >> $OUT/tour.log
