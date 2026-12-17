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
OUT=$GITHUB_WORKSPACE/shots; mkdir -p $OUT
exec > $OUT/script.log 2>&1
echo "STEP start" > $OUT/tour.log

ADB=adb
echo "APK=$APK" >> $OUT/tour.log
sha256sum "$APK" >> $OUT/tour.log
APK=$GITHUB_WORKSPACE/app.apk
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

tapFirstCard() {
  dump
  local coords
  coords=$(python3 - <<'PY'
import re, xml.etree.ElementTree as ET
try:
    root = ET.parse('/tmp/ui.xml').getroot()
except Exception:
    print(''); raise SystemExit
cands = []
for n in root.iter('node'):
    b = [int(x) for x in re.findall(r'\d+', n.get('bounds', '[0,0][0,0]'))]
    w = b[2] - b[0]; h = b[3] - b[1]
    if n.get('clickable') == 'true' and w > 200 and 40 < h < 170 and b[1] > 140:
        cands.append((b[1], (b[0] + b[2]) // 2, (b[1] + b[3]) // 2))
cands.sort()
print(('%d %d' % (cands[0][1], cands[0][2])) if cands else '')
PY
)
  if [ -z "$coords" ]; then echo "MISS first card" >> $OUT/tour.log; return 1; fi
  echo "TAP first card -> $coords" >> $OUT/tour.log
  $ADB shell input tap $coords
  sleep ${1:-4}
}

pickPlainStructure() {
  dump
  if grep -q -F "$1" /tmp/ui.xml 2>/dev/null; then
    tapText "$1" 4
  else
    echo "NOTE no structure step for $1" >> $OUT/tour.log
  fi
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
tapText "Skip" 4
dump; shot "en-03-home"
absent "first_run_language" "en home reached after the guide"
tapText "Achievements" 4
dump; shot "en-04-cabinet"
check "Achievements" "en cabinet opens from the home strip"
check "unlocked" "en cabinet shows the unlocked count"
check "One note away from your first badge" "en empty cabinet shows the first-note line"
check "Write your first note" "en empty cabinet shows the new note button"
tapText "Write your first note" 4
dump; shot "en-05-type-sheet"
check "What do you want to write?" "en new note button opens the writing flow"
tapFirstCard 4
pickPlainStructure "No Chapters"
dump; shot "en-06-editor"
absent "Music Playlists" "en new note opened, home left behind"
absent "What do you want to write?" "en writing flow closed into the note"
tapText "Save and go back" 4
dump; shot "en-07-home-after-note"
check "Achievements" "en back on home after saving the note"
tapText "Achievements" 4
dump; shot "en-08-cabinet-one"
absent "0 of 10" "en cabinet counts the new note"
absent "One note away from your first badge" "en hint disappears after the first badge"
$ADB shell input swipe 160 520 160 140 300; sleep 1
$ADB shell input swipe 160 520 160 140 300; sleep 2
dump; shot "en-09-cabinet-bottom"
check "Night writer" "en cabinet scrolls to the last badges"
check "Close" "en close button still on screen after scrolling"
tapText "Close" 3
dump; absent "Night writer" "en close button leaves the cabinet"
run_case "العربية" "أهلاً بك في Lampo Note" "ar"
tapText "تخطي" 4
dump; shot "ar-03-home"
absent "first_run_language" "ar home reached after the guide"
tapText "خزانة الإنجازات" 4
dump; shot "ar-04-cabinet"
check "خزانة الإنجازات" "ar cabinet opens from the home strip"
check "أول شارة على بعد ملاحظة واحدة" "ar empty cabinet shows the first-note line"
check "اكتب أول ملاحظة" "ar empty cabinet shows the new note button"
tapText "اكتب أول ملاحظة" 4
dump; shot "ar-05-type-sheet"
check "ماذا تريد أن تكتب؟" "ar new note button opens the writing flow"
tapFirstCard 4
pickPlainStructure "بدون فصول"
dump; shot "ar-06-editor"
absent "قوائم الموسيقى" "ar new note opened, home left behind"
absent "ماذا تريد أن تكتب؟" "ar writing flow closed into the note"
tapText "حفظ ورجوع" 4
dump; shot "ar-07-home-after-note"
check "خزانة الإنجازات" "ar back on home after saving the note"
tapText "خزانة الإنجازات" 4
dump; shot "ar-08-cabinet-one"
absent "0 من 10" "ar cabinet counts the new note"
absent "أول شارة على بعد ملاحظة واحدة" "ar hint disappears after the first badge"
$ADB shell input swipe 160 520 160 140 300; sleep 1
$ADB shell input swipe 160 520 160 140 300; sleep 2
dump; shot "ar-09-cabinet-bottom"
check "كاتب الليل" "ar cabinet scrolls to the last badges"
check "إغلاق" "ar close button still on screen after scrolling"
tapText "إغلاق" 3
dump; absent "كاتب الليل" "ar close button leaves the cabinet"
echo "STEP done" >> $OUT/tour.log
