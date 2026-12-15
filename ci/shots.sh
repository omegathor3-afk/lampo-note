#!/bin/bash

# Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
# This file is part of Lampo Note (لامبو نوت), proprietary software.
# Copying, modification or distribution without written permission is prohibited.
# See the LICENSE file in the repository root. Contact: omegasong9@gmail.com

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
  BRANCH=i18n-a11y-out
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
# Snapshot what the sweep needs: another gradle step can change the working tree
# before this script starts, and the marker has to survive that.
SWEEP_ON=0
if [ -f ci/ENABLE_SWEEP ]; then
  SWEEP_ON=1
  cp ci/sweep.py /tmp/sweep-run.py 2>/dev/null
fi
# Sweep runs resume from the evidence branch so a run killed at the cap still adds up.
if [ "$SWEEP_ON" = "1" ]; then
  git fetch -q origin i18n-a11y-out 2>/dev/null || true
  for f in $(git ls-tree -r --name-only origin/i18n-a11y-out 2>/dev/null | grep '^state-' ); do
    git show "origin/i18n-a11y-out:$f" > "$OUT/$(basename "$f")" 2>/dev/null && echo "STATE restored $f" >> $OUT/tour.log
  done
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
# Pin the adb serial. A stray second emulator turns every reading into an empty
# "more than one device/emulator" result, which reads like a failed check.
ADB_SERIAL=$($ADB devices | awk '/emulator-/{print $1; exit}')
if [ -n "$ADB_SERIAL" ]; then ADB="$ADB -s $ADB_SERIAL"; fi
echo "ADB pinned to ${ADB_SERIAL:-none}" >> $OUT/tour.log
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
# Try the tap, then scroll the note list and retry: seeded demo notes can sit
# below the fold when another seed is newer.
tapTextScroll() {
  local needle="$1" tries="${2:-6}" i
  # Start from the top of the list (newest first), then walk downward.
  $ADB shell input swipe 540 600 540 1800 300; sleep 1
  $ADB shell input swipe 540 600 540 1800 300; sleep 1
  for i in $(seq 1 "$tries"); do
    if tapImpl "$needle" inexact 1; then return 0; fi
    $ADB shell input swipe 540 1400 540 700 400; sleep 2
  done
  return 1
}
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
# Retry a testTag tap a few times: a fresh install's first composition can
# race the uiautomator dump, and a single MISS must not fail the tour.
tapIdRetry() {
  local id="$1" tries="${2:-4}" i
  for i in $(seq 1 "$tries"); do
    if tapImplId "$id" inexact 2; then return 0; fi
    sleep 2
  done
  return 1
}

# Tap until the expected id shows up in a fresh dump. The target can move
# between the dump that located it and the tap itself (RTL layout switch right
# after launch), which makes a single tap land on empty space.
tapIdUntil() {
  local id="$1" expect="$2" tries="${3:-4}" i
  for i in $(seq 1 "$tries"); do
    tapImplId "$id" inexact 2
    sleep 2
    dump
    if python3 - "$expect" <<'PY'
import sys, xml.etree.ElementTree as ET
needle = sys.argv[1]
try:
    root = ET.parse('/tmp/ui.xml').getroot()
except Exception:
    sys.exit(1)
for node in root.iter('node'):
    if needle in (node.get('resource-id') or ''):
        sys.exit(0)
sys.exit(1)
PY
    then return 0; fi
  done
  return 1
}

# A launch that restores state can leave the guide open; the tour already
# proved it, so close it before walking the list.
dismiss_tutorial_if_open() {
  dump
  if grep -q 'tutorial_overlay' /tmp/ui.xml 2>/dev/null; then
    tapIdRetry "btn_tutorial_skip"
    sleep 1
  fi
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
checkGone() {
  dump
  python3 - "$1" "$2" <<'PYX'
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
    f.write("CHECK-GONE %s: %s\n" % (label, 'STILL-PRESENT' if present else 'GONE'))
PYX
}
# Resource-id absence, for overlays whose dismissal must be proven.
checkIdGone() {
  dump
  python3 - "$1" "$2" <<'PYZ'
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
    f.write("CHECK-ID-GONE %s: %s\n" % (label, 'STILL-PRESENT' if present else 'GONE'))
PYZ
}

shot() { $ADB exec-out screencap -p > $OUT/$1.png; echo "SHOT $1" >> $OUT/tour.log; cp /tmp/ui.xml $OUT/ui-$1.xml 2>/dev/null; }
snap() { dump; shot $1; }
back() { $ADB shell input keyevent 4; sleep 2; }
set_lang() {
  printf '%s' "<?xml version='1.0' encoding='utf-8' standalone='yes' ?><map><string name=\"preferred_language\">$1</string></map>" > /tmp/loc.xml
  # Write through run-as so the file and its directory stay owned by the app
  # user. A root-owned shared_prefs directory makes every later prefs write
  # from the app fail, which used to bring the guide back on every launch.
  $ADB shell run-as $PKG mkdir -p shared_prefs >/dev/null 2>&1
  $ADB push /tmp/loc.xml /data/local/tmp/loc.xml >/dev/null 2>&1
  $ADB shell run-as $PKG sh -c 'cp /data/local/tmp/loc.xml shared_prefs/space_ocean_locale_prefs.xml && chmod 660 shared_prefs/space_ocean_locale_prefs.xml' >/dev/null 2>&1
  $ADB shell pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
}
launch_test() { $ADB shell am force-stop $PKG; sleep 2; $ADB shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $PKG/com.example.MainActivity >> $OUT/tour.log 2>&1; sleep 12; }

echo "TOUR scene-removal" >> $OUT/tour.log
# The note is a database seed, so its title is the same string in every language.
# Everything after that is addressed by testTag, never by label.
open_video_sheet() {
  local tag="$1"
  tapTextScroll "Video Demo" 6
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

# Keyless build: the writing-ideas sheet must build its plan from the note's own
# words instead of printing one fixed paragraph for every note.
prove_companion() {
  local tag="$1"
  # The video pass leaves the editor open; the companion starts from the list.
  launch_test
  $ADB shell run-as $PKG cat shared_prefs/lampo_tutorial_prefs.xml >> $OUT/tour.log 2>&1 || echo "prefs unreadable" >> $OUT/tour.log
  dismiss_tutorial_if_open
  tapTextScroll "Companion Demo" 6
  tapImplId "btn_writer_tools" inexact 3
  tapTabId "tab_tools_ai"
  dumpTexts "ai-tab-$tag"
  tapImplId "card_tools_ai_expand" inexact 5
  sleep 2
  tapImplId "chip_mode_ideas" inexact 2
  tapImplId "btn_ai_generate" inexact 4
  $ADB shell input swipe 540 1500 540 800 400; sleep 2
  $ADB shell input swipe 540 1500 540 800 400; sleep 2
  snap "companion-$tag"
  # The template marker only exists in generated ideas, so it proves the sheet
  # actually produced text; the own word proves that text came from the note.
  if [ "$tag" = "ar" ]; then
    check "$tag-companion-text" "أمثلة ملموسة"
  else
    check "$tag-companion-text" "Three concrete examples of"
  fi
  check "$tag-own-word-latin" "lamp"
  checkGone "$tag-old-fixed-paragraph" "anchor settling gently into the deep ocean floor"
  checkGone "$tag-old-fixed-paragraph-ar" "لتطفو فوق أمواج المحيط السرمدي"
  back; sleep 1; back; sleep 1
}


# First-launch tutorial: present on a fresh install, skippable, reopenable from
# home, and stable through rotation. Addressed by testTag, never by label.
prove_tutorial_en() {
  checkId "tutorial-open" "tutorial_overlay"
  snap "tutorial-1"
  check "tutorial-title-en" "Welcome to Lampo Note"
  tapIdRetry "btn_tutorial_next"
  check "tutorial-page2-en" "Write your notes"
  tapIdRetry "btn_tutorial_next"
  tapIdRetry "btn_tutorial_back"
  check "tutorial-back2-en" "Write your notes"
  tapIdRetry "btn_tutorial_skip"
  checkIdGone "tutorial-closed-en" "tutorial_overlay"
}

prove_tutorial_reopen() {
  tapIdUntil "btn_home_tutorial" "tutorial_overlay" 4
  checkId "tutorial-reopen" "tutorial_overlay"
  snap "tutorial-reopen"
  $ADB shell settings put system accelerometer_rotation 0
  $ADB shell settings put system user_rotation 1
  sleep 3
  checkId "tutorial-rotate-overlay" "tutorial_overlay"
  check "tutorial-rotate-en" "Welcome to Lampo Note"
  snap "tutorial-rotated"
  $ADB shell settings put system user_rotation 0
  sleep 2
  checkId "tutorial-rotate-back" "tutorial_overlay"
  tapIdRetry "btn_tutorial_skip"
  checkIdGone "tutorial-closed-reopen" "tutorial_overlay"
}

prove_tutorial_ar() {
  tapIdUntil "btn_home_tutorial" "tutorial_overlay" 4
  checkId "tutorial-reopen-ar" "tutorial_overlay"
  check "tutorial-title-ar" "أهلاً بك في Lampo Note"
  snap "tutorial-ar"
  tapIdRetry "btn_tutorial_skip"
}

# ---- English pass
set_lang en
launch_test
prove_tutorial_en
open_video_sheet en
prove_styles en "typewriter" "cinematic scroll" "cosmic glow" "scene animation"
back; sleep 1; back; sleep 1
prove_companion en
prove_tutorial_reopen

# ---- Arabic pass
set_lang ar
launch_test
prove_tutorial_ar
open_video_sheet ar
prove_styles ar "آلة كاتبة" "تمرير سينمائي" "توهج كوني" "مشهد متحرك"
back; sleep 1; back; sleep 1
prove_companion ar

# ---- Alternate launcher icon: the original activity must stay, one alias on
prove_icon() {
  launch_test
  local launchers
  # What the package manager itself thinks is on or off, so a FAIL says why.
  icon_state() { $ADB shell dumpsys package $PKG 2>&1 | grep -i -A1 'Icon' | head -24 >> $OUT/tour.log; }
  launchers() {
    local out
    out=$($ADB shell cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.LAUNCHER 2>&1)
    case "$out" in
      *"more than one device"*|*"error:"*|*"Exception"*)
        echo "ICON-PROOF: adb-error: $(printf '%s' "$out" | head -2 | tr '\n' ' ')" >> $OUT/tour.log ;;
    esac
    printf '%s\n' "$out" | grep "$PKG"
  }
  echo "ICON-PROOF: before = $(launchers | tr '\n' ' ')" >> $OUT/tour.log
  tapImplId "btn_settings" inexact 3
  sleep 2
  tapImplId "card_settings_app_icon" inexact 3
  sleep 2
  snap "icon-picker"
  tapImplId "icon_choice_moon" inexact 3
  sleep 3
  local moon mooncount
  moon=$(launchers)
  mooncount=$(printf '%s\n' "$moon" | grep -c "$PKG")
  echo "ICON-PROOF: after moon = $(printf '%s' "$moon" | tr '\n' ' ')" >> $OUT/tour.log
  icon_state
  if printf '%s' "$moon" | grep -q "IconMoon" && [ "$mooncount" = "1" ]; then
    echo "ICON-PROOF: PASS one launcher, IconMoon enabled" >> $OUT/tour.log
  else
    echo "ICON-PROOF: FAIL launchers=$mooncount" >> $OUT/tour.log
  fi
  # leave the device on the original icon
  tapImplId "btn_settings" inexact 3
  sleep 2
  tapImplId "card_settings_app_icon" inexact 3
  sleep 2
  tapImplId "icon_choice_default" inexact 3
  sleep 3
  local back backcount
  back=$(launchers)
  backcount=$(printf '%s\n' "$back" | grep -c "$PKG")
  echo "ICON-PROOF: after default = $(printf '%s' "$back" | tr '\n' ' ')" >> $OUT/tour.log
  icon_state
  if printf '%s' "$back" | grep -q "IconDefault" && [ "$backcount" = "1" ]; then
    echo "ICON-PROOF: PASS restored to one launcher, IconDefault enabled" >> $OUT/tour.log
  else
    echo "ICON-PROOF: FAIL restore launchers=$backcount" >> $OUT/tour.log
  fi
}

prove_icon

# ---- German / Spanish / French / Japanese passes (i18n audit proof)
# The video sheet and its style names are routed through AppStrings in every
# language; these passes prove the converted strings render natively.
prove_lang_sheet() {
  local tag="$1"
  open_video_sheet "$tag"
  prove_styles "$tag" "$2" "$3" "$4" "scene animation"
  check "$tag-sheet-title" "$5"
  check "$tag-export-btn" "$6"
  snap "sheet-$tag"
  back; sleep 1; back; sleep 1
}

set_lang de
launch_test
prove_lang_sheet de "Schreibmaschine" "Cinematisches Scrollen" "Kosmisches Glühen" "Story-Video-Generator" "exportieren & teilen"

set_lang es
launch_test
prove_lang_sheet es "Máquina de escribir" "Desplazamiento cinematográfico" "Resplandor cósmico" "Generador de video de historia" "Exportar y compartir"

set_lang fr
launch_test
prove_lang_sheet fr "Machine à écrire" "Défilement cinématographique" "Lueur cosmique" "Générateur de vidéo d'histoire" "Exporter et partager"

set_lang ja
launch_test
prove_lang_sheet ja "タイプライター" "シネマティックスクロール" "宇宙の輝き" "ストーリー動画ジェネレーター" "エクスポートして共有"

if [ "$SWEEP_ON" = "1" ]; then
  echo "STEP sweep" >> $OUT/tour.log
  SWEEP_MODE="${SWEEP_MODE:-full}"
  SWEEP_BUDGET="${SWEEP_BUDGET:-1200}"
  SHARD_INDEX="${SHARD_INDEX:-$((${GITHUB_RUN_ID:-0} % 4))}" SHARD_COUNT="${SHARD_COUNT:-4}" \
    timeout 2400 python3 /tmp/sweep-run.py "$SWEEP_MODE" "$SWEEP_BUDGET" >> $OUT/sweep-stdout.log 2>&1
  echo "SWEEP exit=$?" >> $OUT/tour.log
fi
$ADB logcat -d -b crash > $OUT/crash.log 2>&1
echo "STEP done" >> $OUT/tour.log
