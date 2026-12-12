#!/usr/bin/env bash
# The Lampo Note device proof.
#
# Boots an Android emulator on the runner (KVM is enabled by the workflow step
# before this one), installs the debug APK that was just built, and photographs
# what the home screen really shows: the six companions, and the mission card
# that names each one. No mocks, no re-rendering: these are pixels from a device.
set -x

SHOTS=/tmp/shots
mkdir -p "$SHOTS"
SDKM="$ANDROID_HOME/cmdline-tools/latest/bin"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
ADB="$ANDROID_HOME/platform-tools/adb"
PKG=com.aistudio.spaceocean.rvmpxq
ACT=$PKG/com.example.MainActivity

yes | "$SDKM/sdkmanager" --licenses >/dev/null 2>&1 || true
"$SDKM/sdkmanager" "emulator" "platform-tools" "system-images;android-34;google_apis;x86_64" 2>&1 | tail -3 || echo "SDKMANAGER INSTALL FAILED"

export ANDROID_AVD_HOME="$HOME/.android/avd"
mkdir -p "$ANDROID_AVD_HOME"
echo no | "$SDKM/avdmanager" create avd -n lampo -k "system-images;android-34;google_apis;x86_64" -d pixel_6 --force || echo "AVD CREATE FAILED"
echo "== avds:"; "$SDKM/avdmanager" list avd 2>&1 | head -12; ls -la "$ANDROID_AVD_HOME" || true

"$ANDROID_HOME/emulator/emulator" -avd lampo -no-window -no-audio -no-boot-anim \
  -gpu swiftshader_indirect -no-snapshot -no-metrics >/tmp/emulator.log 2>&1 &

echo "== waiting for a device (bounded)"
timeout 600 "$ADB" wait-for-device || { echo "NO DEVICE AFTER 600s"; "$ADB" devices; tail -40 /tmp/emulator.log; exit 1; }
echo "== device is up"
for i in $(seq 1 90); do
  [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ] && break
  sleep 4
done
echo "== boot_completed=$( "$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d "\r")"
"$ADB" devices
tail -20 /tmp/emulator.log
sleep 12

APK=$(ls app/build/outputs/apk/debug/*.apk 2>/dev/null | head -1)
echo "installing $APK"
"$ADB" install -r -d "$APK" || exit 1

# The owner is Arabic. Put the device itself in ar-EG so the app opens in the
# language it was written for, then grant the notification permission so no
# dialog sits over the home screen.
"$ADB" root >/dev/null 2>&1 || true
sleep 3
"$ADB" shell "setprop persist.sys.locale ar-EG"
"$ADB" shell "setprop ctl.restart zygote"
sleep 25
"$ADB" wait-for-device
"$ADB" shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS || true
"$ADB" shell pm grant "$PKG" android.permission.READ_EXTERNAL_STORAGE || true
"$ADB" shell am start -n "$ACT"
sleep 12
# The first-run tour covers the middle of the page. Skip it, or every shot is
# the tour instead of the home.
tap_text() {
  "$ADB" shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
  "$ADB" pull /sdcard/u.xml /tmp/u.xml >/dev/null 2>&1
  local b
  b=$(grep -o 'text="[^"]*"[^>]*bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' /tmp/u.xml 2>/dev/null | grep -E "$1" | head -1 | sed 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/')
  [ -z "$b" ] && return 1
  set -- $b
  "$ADB" shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
}
# "تخطي" is on the left in Arabic and "Skip" on the right in English, so the
# label itself is tapped rather than a guessed corner.
# The guide's own pages, before it is dismissed: page one and the companions page.
sleep 2
"$ADB" exec-out screencap -p > "$SHOTS/30-tour-1.png"
tap_text 'التالي|Next' || echo "no next button"
sleep 3
"$ADB" exec-out screencap -p > "$SHOTS/31-tour-2.png"
echo "== tour page two says:"
"$ADB" shell uiautomator dump /sdcard/u2.xml >/dev/null 2>&1
"$ADB" pull /sdcard/u2.xml /tmp/u2.xml >/dev/null 2>&1
grep -o 'text="[^"]*"' /tmp/u2.xml 2>/dev/null | grep -v 'text=""' | head -8

# The tour may still be fading in when the first dump is taken, so keep asking.
for attempt in 1 2 3 4; do
  if tap_text 'تخطي|Skip'; then echo "tapped skip on attempt $attempt"; sleep 4; break; fi
  echo "skip not on screen yet (attempt $attempt)"
  sleep 6
done
sleep 3
"$ADB" exec-out screencap -p > "$SHOTS/01-home.png"

# The six companions sit in one row of equal cells, above the mission card.
# Six taps, one per cell, each followed by a shot of the card it shows.
SIZE=$(adb shell wm size | tr -d '\r' | sed 's/.*: //')
W=$(echo "$SIZE" | cut -dx -f1)
H=$(echo "$SIZE" | cut -dx -f2)
echo "screen $W x $H"

# The row of companions sits just above the mission card. Read the card's own
# text off the screen and step up from it, instead of guessing a percentage.
"$ADB" shell uiautomator dump /sdcard/ui0.xml >/dev/null 2>&1
"$ADB" pull /sdcard/ui0.xml /tmp/ui0.xml >/dev/null 2>&1
CARD_Y=$(grep -o 'text="[^"]*"[^>]*bounds="\[[0-9]*,[0-9]*\]' /tmp/ui0.xml 2>/dev/null | grep -E 'مهمة|mission' | head -1 | sed 's/.*,\([0-9]*\)\].*/\1/')
if [ -n "$CARD_Y" ]; then Y=$(( CARD_Y - 70 )); else Y=$(( H * 53 / 100 )); fi
echo "card_y=$CARD_Y tap_y=$Y"
grep -o 'text="[^"]*"' /tmp/ui0.xml 2>/dev/null | head -20
for i in 0 1 2 3 4 5; do
  X=$(( W * (2 * i + 1) / 12 ))
  adb shell input tap "$X" "$Y"
  sleep 3
  adb exec-out screencap -p > "$SHOTS/1$i-companion.png"
done

# ---- The reward rule, on the device -------------------------------------
# A note typed by hand pays; a note that arrived in one paste does not. The
# proof is the app's own ledger, read back out of its private storage on a
# debug build: TypingStore writes the paid notes to shared_prefs/typing.xml.
read_ledger() {
  "$ADB" shell run-as "$PKG" cat /data/data/"$PKG"/shared_prefs/typing.xml 2>/dev/null \
    | tr -d '\r' | sed 's/></>\n</g' | grep -E 'paid_ids|paid_days|recent_paid' \
    || echo "ledger: (no paid entries yet)"
}

echo "== ledger before any writing"
read_ledger > "$SHOTS/ledger-0-before.txt"; cat "$SHOTS/ledger-0-before.txt"

# A note typed by hand. Every insertion stays under twenty characters, because
# one insertion of twenty or more is what the ledger calls a paste.
# A note opens in three steps, each its own screen: the writing type, then how
# the story is structured, then the page. Every step is tapped by its own label.
tap_until() {
  local pat="$1" n=0
  while [ "$n" -lt 4 ]; do
    if tap_text "$pat"; then return 0; fi
    n=$(( n + 1 )); echo "waiting for $pat (attempt $n)"; sleep 5
  done
  return 1
}
open_note() {
  tap_until 'ابدأ الكتابة|Start Writing' || { echo "no start-writing button"; return 1; }
  sleep 3
  tap_until 'text="قصة"|text="Story"' || { echo "no writing type"; return 1; }
  sleep 3
  tap_until 'text="بدون فصول"|text="No chapters"' || { echo "no structure option"; return 1; }
  sleep 6
}
# The page itself is a text field; tap the field, not a guessed fraction of the
# screen, so the keyboard goes to the note and not to whatever sits behind it.
tap_edit() {
  "$ADB" shell uiautomator dump /sdcard/ue.xml >/dev/null 2>&1
  "$ADB" pull /sdcard/ue.xml /tmp/ue.xml >/dev/null 2>&1
  local node b
  # The page has two text fields: the note's title at the top and the page
  # itself below it. Only the page counts, so it is picked by its own id.
  node=$(grep -o '<node[^>]*resource-id="input_note_content"[^>]*>' /tmp/ue.xml 2>/dev/null | head -1)
  if [ -z "$node" ]; then node=$(grep -o '<node[^>]*EditText[^>]*>' /tmp/ue.xml 2>/dev/null | tail -1); fi
  [ -z "$node" ] && return 1
  b=$(echo "$node" | sed 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/')
  set -- $b
  "$ADB" shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
}

echo "== ledger before any writing"
read_ledger > "$SHOTS/ledger-0-before.txt"; cat "$SHOTS/ledger-0-before.txt"

echo "== opening a note by hand"
open_note
"$ADB" exec-out screencap -p > "$SHOTS/21-note-open.png"
"$ADB" shell uiautomator dump /sdcard/u4.xml >/dev/null 2>&1
"$ADB" pull /sdcard/u4.xml /tmp/u4.xml >/dev/null 2>&1
echo "== the screen after choosing the structure says:"
grep -o 'text="[^"]*"' /tmp/u4.xml 2>/dev/null | grep -v 'text=""' | head -14
tap_edit && echo "tapped the text field" || { echo "no EditText on the page, tapping the page itself"; "$ADB" shell input tap $(( W / 2 )) $(( H * 40 / 100 )); }
sleep 2
# Word by word, one short insertion at a time: nothing here is long enough to
# read as a paste, so this is a note written by hand.
for w in ana baktib el naharda; do
  "$ADB" shell input text "$w"; sleep 1
  "$ADB" shell input keyevent 62; sleep 1
done
sleep 3
"$ADB" exec-out screencap -p > "$SHOTS/20-typed-note.png"
sleep 5
"$ADB" shell uiautomator dump /sdcard/uw1.xml >/dev/null 2>&1
"$ADB" pull /sdcard/uw1.xml /tmp/uw1.xml >/dev/null 2>&1
echo "== word counter with four words typed by hand:"
grep -o 'text="[^"]*كلمة[^"]*"' /tmp/uw1.xml 2>/dev/null | head -3
echo "== the note text now:"
grep -o 'text="[^"]*ana[^"]*"' /tmp/uw1.xml 2>/dev/null | head -2
for w in wahda etneen talata; do
  "$ADB" shell input text "$w"; sleep 1
  "$ADB" shell input keyevent 62; sleep 1
done
sleep 5
"$ADB" shell uiautomator dump /sdcard/uw2.xml >/dev/null 2>&1
"$ADB" pull /sdcard/uw2.xml /tmp/uw2.xml >/dev/null 2>&1
echo "== word counter with seven words typed by hand:"
grep -o 'text="[^"]*كلمة[^"]*"' /tmp/uw2.xml 2>/dev/null | head -3
echo "== the note text now:"
grep -o 'text="[^"]*ana[^"]*"' /tmp/uw2.xml 2>/dev/null | head -2
"$ADB" exec-out screencap -p > "$SHOTS/22-seven-words.png"

echo "== ledger after typing by hand"
read_ledger > "$SHOTS/ledger-1-typed.txt"; cat "$SHOTS/ledger-1-typed.txt"
"$ADB" shell uiautomator dump /sdcard/u5.xml >/dev/null 2>&1
"$ADB" pull /sdcard/u5.xml /tmp/u5.xml >/dev/null 2>&1
echo "== after typing the screen says:"
grep -o 'text="[^"]*"' /tmp/u5.xml 2>/dev/null | grep -v 'text=""' | head -16

# ---- The paste half: the same kind of note, arriving in one insertion -------
# A real paste, done the way a person does it: the note that was just typed by
# hand is selected and copied while it is still open, and pasted into a new
# note afterwards. The clipboard is filled by the app itself, so nothing here
# is a simulation of a paste.
echo "== copying the typed text with the keyboard's own shortcuts"
"$ADB" shell input keycombination 113 29
sleep 1
"$ADB" shell input keycombination 113 31
sleep 2
"$ADB" exec-out screencap -p > "$SHOTS/43b-copied.png"
"$ADB" shell uiautomator dump /sdcard/ut.xml >/dev/null 2>&1
"$ADB" pull /sdcard/ut.xml /tmp/ut.xml >/dev/null 2>&1
echo "== after select-all and copy the screen says:"
grep -o 'text="[^"]*"' /tmp/ut.xml 2>/dev/null | grep -v 'text=""' | head -14

echo "== back to the home screen"
for i in 1 2 3; do
  "$ADB" shell input keyevent 4; sleep 2
  "$ADB" shell uiautomator dump /sdcard/uh.xml >/dev/null 2>&1
  "$ADB" pull /sdcard/uh.xml /tmp/uh.xml >/dev/null 2>&1
  if grep -q 'ابدأ الكتابة' /tmp/uh.xml 2>/dev/null; then echo "home again after $i back press"; break; fi
  echo "not home yet (attempt $i), screen says:"
  grep -o 'text="[^"]*"' /tmp/uh.xml 2>/dev/null | grep -v 'text=""' | head -8
done
"$ADB" exec-out screencap -p > "$SHOTS/40-home-again.png"
echo "== ledger before the paste"
read_ledger > "$SHOTS/ledger-2-before-paste.txt"; cat "$SHOTS/ledger-2-before-paste.txt"
echo "== opening the second note"
open_note
"$ADB" exec-out screencap -p > "$SHOTS/41-paste-note-open.png"
tap_edit && echo "tapped the text field" || { echo "no EditText on the page, tapping the page itself"; "$ADB" shell input tap $(( W / 2 )) $(( H * 40 / 100 )); }
sleep 2
# A paste is one insertion of the whole clipboard, which is what the keyboard's
# paste shortcut does. If it does not land, the keyboard's own clipboard panel
# is tried next; both are ordinary user actions, not simulated text.
echo "== pasting with the keyboard shortcut"
"$ADB" shell input keycombination 113 50
sleep 3
"$ADB" exec-out screencap -p > "$SHOTS/42-pasted-note.png"
"$ADB" shell uiautomator dump /sdcard/up.xml >/dev/null 2>&1
"$ADB" pull /sdcard/up.xml /tmp/up.xml >/dev/null 2>&1
echo "== after the paste the screen says:"
grep -o 'text="[^"]*"' /tmp/up.xml 2>/dev/null | grep -v 'text=""' | head -16
if ! grep -q 'ana baktib' /tmp/up.xml 2>/dev/null; then
  echo "the shortcut paste did not land; trying the keyboard's clipboard panel"
  "$ADB" shell input tap 539 1570
  sleep 3
  "$ADB" exec-out screencap -p > "$SHOTS/44-clipboard-panel.png"
  "$ADB" shell uiautomator dump /sdcard/ucp.xml >/dev/null 2>&1
  "$ADB" pull /sdcard/ucp.xml /tmp/ucp.xml >/dev/null 2>&1
  echo "== the keyboard's clipboard panel says:"
  grep -o 'text="[^"]*"' /tmp/ucp.xml 2>/dev/null | grep -v 'text=""' | head -14
  tap_until 'text="ana baktib"' || echo "no clipboard entry to tap"
  sleep 3
  "$ADB" exec-out screencap -p > "$SHOTS/42-pasted-note.png"
  "$ADB" shell uiautomator dump /sdcard/up.xml >/dev/null 2>&1
  "$ADB" pull /sdcard/up.xml /tmp/up.xml >/dev/null 2>&1
  echo "== after the panel paste the screen says:"
  grep -o 'text="[^"]*"' /tmp/up.xml 2>/dev/null | grep -v 'text=""' | head -16
fi
echo "== ledger after the paste"
read_ledger > "$SHOTS/ledger-3-pasted.txt"; cat "$SHOTS/ledger-3-pasted.txt"

# ---- A repeat of a note that already paid ----------------------------------
# Typing the same words by hand a second time must not pay again: isDuplicate
# is the rule that stops it, and this is where it is seen working.
echo "== a third note with the same words, typed by hand"
for i in 1 2 3; do
  "$ADB" shell uiautomator dump /sdcard/ur.xml >/dev/null 2>&1
  "$ADB" pull /sdcard/ur.xml /tmp/ur.xml >/dev/null 2>&1
  if grep -q 'ابدأ الكتابة' /tmp/ur.xml 2>/dev/null; then echo "home before the repeat note"; break; fi
  "$ADB" shell input keyevent 4; sleep 3
done
open_note
tap_edit && echo "tapped the text field of the repeat note" || echo "no text field in the repeat note"
sleep 2
for w in ana baktib el naharda; do
  "$ADB" shell input text "$w"; sleep 1
  "$ADB" shell input keyevent 62; sleep 1
done
sleep 3
"$ADB" exec-out screencap -p > "$SHOTS/60-repeat-note.png"
"$ADB" shell uiautomator dump /sdcard/urep.xml >/dev/null 2>&1
"$ADB" pull /sdcard/urep.xml /tmp/urep.xml >/dev/null 2>&1
echo "== after typing the same words again the screen says:"
grep -o 'text="[^"]*"' /tmp/urep.xml 2>/dev/null | grep -v 'text=""' | head -16
echo "== ledger after the repeat"
read_ledger > "$SHOTS/ledger-4-repeat.txt"; cat "$SHOTS/ledger-4-repeat.txt"

# ---- The 24-hour ad-free promise, on the device ----------------------------
# The promise is only real if the home banner goes away after one rewarded ad.
# The test ad inventory serves without a store listing, so this can be seen.
echo "== the ads hub"
for i in 1 2 3; do
  "$ADB" shell uiautomator dump /sdcard/um.xml >/dev/null 2>&1
  "$ADB" pull /sdcard/um.xml /tmp/um.xml >/dev/null 2>&1
  if grep -q 'ابدأ الكتابة' /tmp/um.xml 2>/dev/null; then break; fi
  "$ADB" shell input keyevent 4; sleep 3
done
echo "== the banner before the ad:"
grep -o 'text="إعلان[^"]*"' /tmp/um.xml 2>/dev/null | head -3
# A banner is not on screen the instant the home appears: give it time to fill,
# or "the banner is gone afterwards" proves nothing.
sleep 14
"$ADB" exec-out screencap -p > "$SHOTS/69-home-before-ad.png"
"$ADB" shell uiautomator dump /sdcard/ub.xml >/dev/null 2>&1
"$ADB" pull /sdcard/ub.xml /tmp/ub.xml >/dev/null 2>&1
echo "== ad views on the home before the ad:"
grep -o 'class="android.webkit.WebView"\|class="[^"]*Ad[^"]*"' /tmp/ub.xml 2>/dev/null | head -5
echo "(nothing above means no ad view was on the home)"
tap_until 'content-desc="More"' || echo "no more button"
sleep 4
"$ADB" exec-out screencap -p > "$SHOTS/70-more-sheet.png"
# The sheet is longer than the screen and the premium entry sits below the fold.
PREMIUM=0
for i in 1 2 3 4; do
  if tap_text 'لامبو بريميوم|Premium'; then echo "premium entry tapped on scroll $i"; PREMIUM=1; break; fi
  echo "premium entry not on screen yet (scroll $i)"
  "$ADB" shell input swipe 540 1900 540 1000 400
  sleep 3
done
[ "$PREMIUM" = 1 ] || echo "no premium entry in the more sheet"
sleep 4
"$ADB" exec-out screencap -p > "$SHOTS/71-ads-hub.png"
"$ADB" shell uiautomator dump /sdcard/uhub.xml >/dev/null 2>&1
"$ADB" pull /sdcard/uhub.xml /tmp/uhub.xml >/dev/null 2>&1
echo "== the ads hub says:"
grep -o 'text="[^"]*"' /tmp/uhub.xml 2>/dev/null | grep -v 'text=""' | head -20
tap_until 'مشاهدة إعلان المكافأة|Watch rewarded ad' || echo "no watch-ad button"
sleep 8
"$ADB" exec-out screencap -p > "$SHOTS/72-ad-loading.png"
sleep 25
"$ADB" exec-out screencap -p > "$SHOTS/73-ad-playing.png"
"$ADB" shell uiautomator dump /sdcard/uad.xml >/dev/null 2>&1
"$ADB" pull /sdcard/uad.xml /tmp/uad.xml >/dev/null 2>&1
echo "== while the ad is up, the screen says:"
grep -o 'text="[^"]*"\|content-desc="[^"]*"' /tmp/uad.xml 2>/dev/null | grep -v '=""' | head -12
# A rewarded ad has its own close control; it only appears once the reward is earned.
for attempt in 1 2 3 4 5 6; do
  if tap_text 'content-desc="Close"|content-desc="إغلاق"|text="إغلاق"|text="Close"|text="تخطي"|text="Skip"'; then
    echo "closed the ad on attempt $attempt"; break
  fi
  echo "no close control yet (attempt $attempt)"; sleep 10
done
sleep 4
"$ADB" exec-out screencap -p > "$SHOTS/74-after-ad.png"
"$ADB" shell uiautomator dump /sdcard/uafter.xml >/dev/null 2>&1
"$ADB" pull /sdcard/uafter.xml /tmp/uafter.xml >/dev/null 2>&1
echo "== after the ad the screen says:"
grep -o 'text="[^"]*"' /tmp/uafter.xml 2>/dev/null | grep -v 'text=""' | head -14
for i in 1 2 3; do
  "$ADB" shell uiautomator dump /sdcard/uh2.xml >/dev/null 2>&1
  "$ADB" pull /sdcard/uh2.xml /tmp/uh2.xml >/dev/null 2>&1
  if grep -q 'ابدأ الكتابة' /tmp/uh2.xml 2>/dev/null; then echo "home again"; break; fi
  "$ADB" shell input keyevent 4; sleep 3
done
"$ADB" exec-out screencap -p > "$SHOTS/75-home-after-ad.png"
echo "== the banner after the ad:"
grep -o 'text="إعلان[^"]*"' /tmp/uh2.xml 2>/dev/null | head -3 || true
echo "(an empty line above means no ad banner is on the home screen)"

# ---- The daily ceiling ------------------------------------------------------
# Five notes a day pay, and the sixth does not: allowGrant is the rule that
# stops it, and this is where it is seen working. Each note says something
# different, so none of them is refused as a repeat.
echo "== the daily ceiling: five paid notes, then a sixth that must not pay"
CEILING=0
for text in "el shams telaaet badri" "shorbet ahwa bel laban" "mashit fi el sharea" "smaat agmal mazika" "ketabt haga gedeeda" "el seta we el talata"; do
  CEILING=$(( CEILING + 1 ))
  echo "== ceiling note $CEILING: $text"
  for k in 1 2 3 4; do
    "$ADB" shell uiautomator dump /sdcard/uc.xml >/dev/null 2>&1
    "$ADB" pull /sdcard/uc.xml /tmp/uc.xml >/dev/null 2>&1
    if grep -q 'ابدأ الكتابة' /tmp/uc.xml 2>/dev/null; then break; fi
    "$ADB" shell input keyevent 4; sleep 3
  done
  open_note
  tap_edit || echo "no text field on ceiling note $CEILING"
  sleep 2
  for w in $text; do
    "$ADB" shell input text "$w"; sleep 1
    "$ADB" shell input keyevent 62; sleep 1
  done
  sleep 3
  "$ADB" exec-out screencap -p > "$SHOTS/80-ceiling-$CEILING.png"
  echo "== ledger after ceiling note $CEILING"
  read_ledger > "$SHOTS/ledger-ceiling-$CEILING.txt"; cat "$SHOTS/ledger-ceiling-$CEILING.txt"
done

# ---- The sticker capsule, photographed on the page -------------------------
# A sticker lands in the middle of the page and is not selected, so the capsule
# only appears after the sticker itself is tapped.
echo "== placing a sticker"
tap_until 'text="أدوات"|text="Tools"' || echo "no tools button"
sleep 4
"$ADB" exec-out screencap -p > "$SHOTS/50-tools-sheet.png"
tap_until 'text="الملصقات"|text="Stickers"' || echo "no stickers tab"
sleep 3
# The tab opens on "my stickers", which is empty on a fresh device. A built-in
# category has to be chosen before there is anything to place.
tap_until 'text="لطيف"|text="Cute"' || echo "no cute category"
sleep 3
"$ADB" exec-out screencap -p > "$SHOTS/51-sticker-picker.png"
"$ADB" shell uiautomator dump /sdcard/us.xml >/dev/null 2>&1
"$ADB" pull /sdcard/us.xml /tmp/us.xml >/dev/null 2>&1
# The sticker tiles are pictures with no text, so the first one is found by its
# own size: every tile is fifty-four density-independent pixels square.
TILE=$(python3 - <<'PYSTICK'
import re
x = open('/tmp/us.xml', encoding='utf-8').read()
best = None
for m in re.finditer(r'<node[^>]*>', x):
    n = m.group(0)
    b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', n)
    if not b:
        continue
    x1, y1, x2, y2 = map(int, b.groups())
    w, h = x2 - x1, y2 - y1
    # A sticker tile is square; the category chips above it are wider than tall.
    if 130 <= w <= 165 and 130 <= h <= 165 and abs(w - h) <= 12:
        if best is None or (y1, x1) < best[0]:
            best = ((y1, x1), (x1 + x2) // 2, (y1 + y2) // 2)
if best:
    print(best[1], best[2])
PYSTICK
)
echo "first sticker tile at $TILE"
if [ -n "$TILE" ]; then "$ADB" shell input tap $TILE; fi
sleep 3
"$ADB" exec-out screencap -p > "$SHOTS/52-sticker-picked.png"
"$ADB" shell input keyevent 4
sleep 3
"$ADB" exec-out screencap -p > "$SHOTS/53-sticker-placed.png"
# The sticker sits in the middle of the page. Its own node carries the id, so it
# is tapped there; the measured page centre is the fallback.
"$ADB" shell uiautomator dump /sdcard/ust.xml >/dev/null 2>&1
"$ADB" pull /sdcard/ust.xml /tmp/ust.xml >/dev/null 2>&1
SB=$(grep -o '<node[^>]*resource-id="sticker_[^"]*"[^>]*>' /tmp/ust.xml 2>/dev/null | head -1 \
  | sed 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/')
if [ -n "$SB" ]; then
  set -- $SB
  echo "sticker at $SB"
  "$ADB" shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
else
  echo "no sticker node, tapping the page centre"
  "$ADB" shell input tap $(( W / 2 )) $(( H * 385 / 1000 ))
fi
sleep 3
"$ADB" exec-out screencap -p > "$SHOTS/54-capsule.png"
"$ADB" shell uiautomator dump /sdcard/uc.xml >/dev/null 2>&1
"$ADB" pull /sdcard/uc.xml /tmp/uc.xml >/dev/null 2>&1
echo "== after selecting the sticker the screen says:"
grep -o 'text="[^"]*"' /tmp/uc.xml 2>/dev/null | grep -v 'text=""' | head -22

# ---- Persistence: the note has to survive the app being closed ------------
# A note app that loses a note is worse than an ugly one, so this is the check
# that matters most: write, kill the process, reopen, and look at what is left.
echo "== persistence: close the app and reopen it"
for i in 1 2 3 4 5; do "$ADB" shell input keyevent 4; sleep 1; done
"$ADB" shell am force-stop "$PKG"
sleep 4
"$ADB" shell am start -n "$ACT"
sleep 16
"$ADB" exec-out screencap -p > "$SHOTS/90-after-restart.png"
"$ADB" shell uiautomator dump /sdcard/ur2.xml >/dev/null 2>&1
"$ADB" pull /sdcard/ur2.xml /tmp/ur2.xml >/dev/null 2>&1
echo "== after restart the screen says:"
grep -o 'text="[^"]*"' /tmp/ur2.xml 2>/dev/null | grep -v 'text=""' | head -24
echo "== the typed note is still on the screen:"
grep -c 'ana baktib' /tmp/ur2.xml 2>/dev/null || echo "0"
echo "== ledger after restart"
read_ledger > "$SHOTS/ledger-5-after-restart.txt"; cat "$SHOTS/ledger-5-after-restart.txt"
echo "== reminder settings on the device"
"$ADB" shell run-as "$PKG" cat /data/data/"$PKG"/shared_prefs/writing_companion.xml 2>/dev/null | tr -d '\r' | head -12
echo "== alarms the app has set"
"$ADB" shell dumpsys alarm 2>/dev/null | grep -i "$PKG" | head -6 || echo "no alarm entry"

# ---- The reminder itself, fired now and photographed ----------------------
echo "== firing the reminder broadcast and opening the shade"
"$ADB" shell am broadcast -n "$PKG/com.example.reminder.ReminderReceiver" --ez reminder_is_test true 2>&1 | tail -2
sleep 5
"$ADB" shell cmd statusbar expand-notifications 2>/dev/null || true
sleep 5
"$ADB" exec-out screencap -p > "$SHOTS/91-reminder-shade.png"
"$ADB" shell dumpsys notification --noredact 2>/dev/null | grep -i -A6 "daily_reminder" | head -16 || echo "no reminder notification"
"$ADB" shell cmd statusbar collapse 2>/dev/null || true
sleep 2

# Everything the device can tell us about what is on screen.
"$ADB" shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 && "$ADB" pull /sdcard/ui.xml "$SHOTS/ui.xml" >/dev/null 2>&1
"$ADB" logcat -d > "$SHOTS/logcat.txt" 2>/dev/null || true
cp /tmp/emulator.log "$SHOTS/emulator.log" 2>/dev/null || true

# The release APK is built here and signed on the agent's own machine: the
# keystore never goes into a public repository. Without it Gradle leaves the
# APK unsigned, which is exactly what is wanted.
echo "== building the release apk (unsigned)"
./gradlew :app:assemblePlayRelease --no-daemon --max-workers=2 \
  -Dorg.gradle.jvmargs="-Xmx3g" -Pandroid.enableR8.fullMode=false > /tmp/release.log 2>&1 \
  || { echo "RELEASE BUILD FAILED"; tail -30 /tmp/release.log; }
cp app/build/outputs/apk/play/release/*.apk "$SHOTS/" 2>/dev/null || echo "no release apk to copy"
ls -l "$SHOTS"/*.apk 2>/dev/null || true
ls -l "$SHOTS"
for f in "$SHOTS"/*.png; do echo "$f $(stat -c%s "$f") bytes"; done
