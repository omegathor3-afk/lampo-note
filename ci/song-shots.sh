#!/bin/bash
# Night tour for the four things Omega asked for on Lampo Note:
#   1. a floating create button at the bottom end of the list,
#   2. a notebook that installs empty,
#   3. a community tab that publishes, likes, comments and reports,
#   4. note cards whose chips and date never overlap the text.
# Evidence lands in /tmp/shots (run artifact) and on the shots-lampo-night branch.
set +e
PKG=com.aistudio.spaceocean.rvmpxq
OUT=/tmp/shots; mkdir -p $OUT
exec > $OUT/script.log 2>&1

publish() {
  cd "$GITHUB_WORKSPACE" || return 0
  git config user.name "ci"; git config user.email "ci@example.com"
  : > /tmp/entries.txt
  for f in $OUT/*; do
    [ -f "$f" ] || continue
    H=$(git hash-object -w "$f") || continue
    printf '100644 blob %s\t%s\n' "$H" "$(basename "$f")" >> /tmp/entries.txt
  done
  TREE=$(git mktree < /tmp/entries.txt) || return 0
  COMMIT=$(git commit-tree "$TREE" -m "lampo night shots") || return 0
  git update-ref refs/heads/shots-lampo-night "$COMMIT"
  git push -f origin shots-lampo-night > $OUT/push.log 2>&1
}
trap publish EXIT

# Two modes on one workflow: with ci/RELEASE_ONLY present this run only builds the
# unsigned release APK; without it the run only walks the tour. Keeps each job
# well under the runner's time cap.
if [ -f ci/RELEASE_ONLY ]; then
  echo "release-only run" > $OUT/tour.log
  cd "$GITHUB_WORKSPACE" || exit 0
  ./gradlew assemblePlayRelease --stacktrace > $OUT/release-build.log 2>&1
  ls -l app/build/outputs/apk/play/release/ >> $OUT/release-build.log 2>&1
  UNSIGNED=$(ls app/build/outputs/apk/play/release/*.apk 2>/dev/null | head -1)
  if [ -n "$UNSIGNED" ]; then
    cp "$UNSIGNED" $OUT/release-unsigned.apk
    sha256sum $OUT/release-unsigned.apk >> $OUT/release-build.log 2>&1
    stat -c '%s bytes' $OUT/release-unsigned.apk >> $OUT/release-build.log 2>&1
  fi
  echo "STEP release-only done" >> $OUT/tour.log
  exit 0
fi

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
$ADB install -r app/build/outputs/apk/play/debug/*.apk >> $OUT/tour.log 2>&1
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

# type_text <plain text> : types into the focused field one word at a time so the
# IME cannot drop characters, then reads the screen back to prove the field really
# holds the whole text. Retries once the field has been cleared.
type_text() {
  local plain="$1" i j w n
  local -a words; IFS=' ' read -r -a words <<< "$plain"
  n=${#words[@]}
  for i in 1 2 3; do
    for (( j=0; j<n; j++ )); do
      w="${words[$j]}"
      $ADB shell input text "$w"
      sleep 0.35
      if [ "$j" -lt "$((n-1))" ]; then $ADB shell input text "%s"; sleep 0.35; fi
    done
    sleep 2
    if dump && grep -q -- "$plain" /tmp/ui.xml; then say "OK typed '$plain' (attempt $i)"; return 0; fi
    say "typed text incomplete (attempt $i)"
    for (( j=0; j<90; j++ )); do $ADB shell input keyevent 67; done
    sleep 1
  done
  fail "typing '$plain'"
  return 1
}
# Tap the first node whose text or content-desc starts with $1.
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
# Tap by testTag (exposed as resource-id) or content-desc fragment.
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
best = None
prefix = needle[:-1] if needle.endswith('*') else None
for node in root.iter('node'):
    rid = node.get('resource-id') or ''
    hit = rid.startswith(prefix) if prefix else (rid.endswith(needle) or needle in (node.get('content-desc') or ''))
    if hit:
        b = [int(x) for x in re.findall(r'\d+', node.get('bounds', '[0,0][0,0]'))]
        area = max(0, b[2] - b[0]) * max(0, b[3] - b[1])
        if best is None or area < best[0]:
            best = (area, (b[0] + b[2]) // 2, (b[1] + b[3]) // 2)
if best:
    print(best[1], best[2])
else:
    print('')
PY
)
  if [ -z "$coords" ]; then echo "MISS $1" >> $OUT/tour.log; return 1; fi
  echo "TAP $1 -> $coords" >> $OUT/tour.log
  $ADB shell input tap $coords
  sleep ${2:-3}
}
tapIdWait() {
  local needle="$1" tries="${2:-5}"
  for i in $(seq 1 $tries); do
    if tapId "$needle" "${3:-3}"; then return 0; fi
    sleep 3
  done
  echo "MISS-ID-AFTER-$tries $needle" >> $OUT/tour.log
  return 1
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
# Bounds of a node by testTag fragment, printed as "x y" (used for long-press).
nodeXY() {
  dump
  python3 - "$1" <<'PY'
import sys, re, xml.etree.ElementTree as ET
needle = sys.argv[1]
try:
    root = ET.parse('/tmp/ui.xml').getroot()
except Exception:
    print(''); raise SystemExit
for node in root.iter('node'):
    if needle in (node.get('resource-id') or '') or needle in (node.get('text') or '') or needle in (node.get('content-desc') or ''):
        b = [int(x) for x in re.findall(r'\d+', node.get('bounds', '[0,0][0,0]'))]
        print((b[0] + b[2]) // 2, (b[1] + b[3]) // 2)
        raise SystemExit
print('')
PY
}
launch() {
  $ADB shell am force-stop $PKG; sleep 2
  $ADB shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER \
    -n $PKG/com.example.MainActivity >> $OUT/tour.log 2>&1
  sleep 14
}
dismiss_tutorial() {
  for i in 1 2 3 4 5 6; do
    dump
    if grep -q 'text="Skip"' /tmp/ui.xml; then tapText "Skip" 2; continue; fi
    if grep -q 'text="Next"' /tmp/ui.xml; then tapText "Next" 2; continue; fi
    break
  done
}

# Signed-build check: install the APK published on the release and shoot its first screen.
if [ -f ci/SIGNED_TEST ]; then
  echo "STEP signed-install" >> $OUT/tour.log
  URL="https://github.com/omegathor3-afk/lampo-note/releases/download/latest-apk/lampo-note.apk"
  timeout 300 curl -sSL -o /tmp/signed.apk "$URL" >> $OUT/tour.log 2>&1
  ls -l /tmp/signed.apk >> $OUT/tour.log 2>&1
  sha256sum /tmp/signed.apk >> $OUT/tour.log 2>&1
  $ADB uninstall $PKG >> $OUT/tour.log 2>&1; sleep 3
  $ADB install -r /tmp/signed.apk >> $OUT/tour.log 2>&1
  $ADB shell pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
  $ADB shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $PKG/com.example.MainActivity >> $OUT/tour.log 2>&1
  sleep 14
  shot 40_signed_first_run
  dump; cp /tmp/ui.xml $OUT/ui-40_signed_first_run.xml 2>/dev/null
  tapText "English" 4 || true
  sleep 6
  tapText "Skip" 4 || true
  sleep 5
  shot 41_signed_home
  dump; cp /tmp/ui.xml $OUT/ui-41_signed_home.xml 2>/dev/null
  echo "STEP signed done" >> $OUT/tour.log
  exit 0
fi

# Assertion-driven community tour, used when ci/COMMUNITY_ONLY is present.
if [ -f ci/COMMUNITY_ONLY ]; then
  export ADB OUT PKG
  bash ci/community-shots.sh
  exit $?
fi

echo "STEP first-run" >> $OUT/tour.log
launch
sleep 6
shot 01_first_run_language
tapTextWait "English" 8 4
sleep 3
shot 02_tutorial
dismiss_tutorial
sleep 3
shot 03_home_empty
dump; cp /tmp/ui.xml $OUT/ui-03_home_empty.xml 2>/dev/null

echo "STEP fab" >> $OUT/tour.log
tapIdWait "btn_new_note_fab" 4
shot 04_write_types
dump; cp /tmp/ui.xml $OUT/ui-04_write_types.xml 2>/dev/null

echo "STEP new-note" >> $OUT/tour.log
# The Story card: tap its clickable ancestor, not the label.
dump
coords=$(python3 - <<'PYEOF'
import re, xml.etree.ElementTree as ET
root = ET.parse('/tmp/ui.xml').getroot()
parent = {c: p for p in root.iter() for c in p}
target = None
for node in root.iter('node'):
    if (node.get('text') or '').strip().lower() == 'story':
        target = node; break
if target is None:
    print(''); raise SystemExit
cur = target; best = None
while cur is not None:
    if cur.get('clickable') == 'true':
        best = cur; break
    cur = parent.get(cur)
node = best if best is not None else target
b = [int(x) for x in re.findall(r'\d+', node.get('bounds', '[0,0][0,0]'))]
print((b[0] + b[2]) // 2, (b[1] + b[3]) // 2)
PYEOF
)
echo "STORY-CARD -> ${coords:-none}" >> $OUT/tour.log
[ -n "$coords" ] && $ADB shell input tap $coords
sleep 6
dump
if grep -qi 'no chapters' /tmp/ui.xml; then tapText "no chapters" 5; fi
dump; grep -q 'input_note_content' /tmp/ui.xml && echo "EDITOR-OPEN" >> $OUT/tour.log || echo "EDITOR-MISSING" >> $OUT/tour.log
shot 05_editor_new

echo "STEP write" >> $OUT/tour.log
tapIdWait "input_note_title" 3
type_text "The lighthouse at the end of the pier"
sleep 2
tapIdWait "input_note_content" 3
type_text "The lamp kept burning after the tide went out. I counted the boats until the sky turned grey, and then I wrote every name I could remember."
sleep 3
$ADB shell input keyevent 4; sleep 2
shot 06_editor_typed
$ADB shell input keyevent 4; sleep 4
shot 07_home_one_card
dump; cp /tmp/ui.xml $OUT/ui-07_home_one_card.xml 2>/dev/null

echo "STEP tags" >> $OUT/tour.log
tapIdWait "Options" 3
shot 08_card_menu
dump; cp /tmp/ui.xml $OUT/ui-08_card_menu.xml 2>/dev/null
tapText "Edit tags" 4 || tapText "Tags" 4 || tapText "علامات" 4
sleep 2
shot 09_tag_dialog
dump; cp /tmp/ui.xml $OUT/ui-09_tag_dialog.xml 2>/dev/null
$ADB shell input text "sea"
sleep 1
tapText "Add" 3
$ADB shell input text "night"
sleep 1
tapText "Add" 3
$ADB shell input keyevent 4; sleep 3
shot 10_home_card_with_tags
dump; cp /tmp/ui.xml $OUT/ui-10_home_card_with_tags.xml 2>/dev/null

echo "STEP share" >> $OUT/tour.log
tapIdWait "Options" 3
tapText "Share to community" 4
shot 11_share_sheet
dump; cp /tmp/ui.xml $OUT/ui-11_share_sheet.xml 2>/dev/null
tapIdWait "community_share_publish" 4 || tapText "Publish" 4 || tapText "Share" 4
shot 12_after_publish
sleep 2

echo "STEP community" >> $OUT/tour.log
$ADB shell input keyevent 4; sleep 3
tapIdWait "tab_community" 2 || tapText "Community" 3 || {
  $ADB shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $PKG/com.example.MainActivity >/dev/null 2>&1
  sleep 10
  tapIdWait "tab_community" 3 || tapText "Community" 4 || tapText "المجتمع" 4
}
shot 13_community_feed
dump; cp /tmp/ui.xml $OUT/ui-13_community_feed.xml 2>/dev/null
sleep 2
shot 14_community_feed_loaded
dump; cp /tmp/ui.xml $OUT/ui-14_community_feed_loaded.xml 2>/dev/null

echo "STEP post-detail" >> $OUT/tour.log
$ADB shell input tap 360 655; sleep 5
shot 15_post_sheet
dump; cp /tmp/ui.xml $OUT/ui-15_post_sheet.xml 2>/dev/null
tapIdWait "community_comment_input" 3 || tapText "comment" 3
type_text "This made me smell the sea."
sleep 2
shot 16_comment_typed
tapIdWait "community_comment_send" 6
shot 17_comment_sent
dump; cp /tmp/ui.xml $OUT/ui-17_comment_sent.xml 2>/dev/null

echo "STEP report" >> $OUT/tour.log
tapIdWait "community_report_open" 4
shot 18_report_dialog
dump; cp /tmp/ui.xml $OUT/ui-18_report_dialog.xml 2>/dev/null
$ADB shell input keyevent 4; sleep 2
$ADB shell input keyevent 4; sleep 3

echo "STEP admin" >> $OUT/tour.log
xy=$(nodeXY "Stories and poems")
echo "COMMUNITY-TITLE -> ${xy:-none}" >> $OUT/tour.log
if [ -n "$xy" ]; then
  $ADB shell input swipe $xy $xy 900
  sleep 3
  shot 19_owner_dashboard
  dump; cp /tmp/ui.xml $OUT/ui-19_owner_dashboard.xml 2>/dev/null
  $ADB shell input keyevent 4; sleep 2
fi

echo "STEP arabic" >> $OUT/tour.log
tapIdWait "btn_more" 3 || { $ADB shell input tap 654 140; sleep 3; }
shot 20_more_sheet
tapText "Language" 4
shot 21_language_picker
dump; cp /tmp/ui.xml $OUT/ui-21_language_picker.xml 2>/dev/null
tapTextWait "العربية" 5 5
sleep 4
shot 22_home_arabic
dump; cp /tmp/ui.xml $OUT/ui-22_home_arabic.xml 2>/dev/null
tapIdWait "tab_community" 3 || tapText "Community" 4 || tapText "المجتمع" 4
sleep 3
shot 23_community_arabic
dump; cp /tmp/ui.xml $OUT/ui-23_community_arabic.xml 2>/dev/null
tapIdWait "tab_notes_and_lists" 4
shot 24_home_arabic_cards
dump; cp /tmp/ui.xml $OUT/ui-24_home_arabic_cards.xml 2>/dev/null

echo "STEP done" >> $OUT/tour.log

if [ -f ci/RELEASE_IN_TOUR ]; then
echo "STEP release" >> $OUT/tour.log
cd "$GITHUB_WORKSPACE" || exit 0
./gradlew assemblePlayRelease --stacktrace > $OUT/release-build.log 2>&1
ls -l app/build/outputs/apk/play/release/ >> $OUT/release-build.log 2>&1
UNSIGNED=$(ls app/build/outputs/apk/play/release/*.apk 2>/dev/null | head -1)
if [ -n "$UNSIGNED" ]; then
  cp "$UNSIGNED" $OUT/release-unsigned.apk
  BT=$(ls "$ANDROID_HOME/build-tools" | sort -V | tail -1)
  "$ANDROID_HOME/build-tools/$BT/apksigner" sign \
    --ks debug.keystore --ks-pass pass:android --key-pass pass:android \
    --ks-key-alias androiddebugkey --out /tmp/release-test.apk "$UNSIGNED" >> $OUT/release-build.log 2>&1
  $ADB uninstall $PKG >> $OUT/release-build.log 2>&1
  $ADB install /tmp/release-test.apk >> $OUT/release-build.log 2>&1
  $ADB shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $PKG/com.example.MainActivity >> $OUT/release-build.log 2>&1
  sleep 14
  shot 30_release_launches
  dump; cp /tmp/ui.xml $OUT/ui-30_release_launches.xml 2>/dev/null
fi
echo "STEP done" >> $OUT/tour.log
fi
echo "STEP all done" >> $OUT/tour.log
