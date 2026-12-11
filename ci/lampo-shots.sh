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
    | tr -d '\r' | tr '>' '\n' | grep -E 'paid_ids|paid_days|recent_paid' || echo "ledger: (no paid entries yet)"
}

echo "== ledger before any writing"
read_ledger > "$SHOTS/ledger-0-before.txt"; cat "$SHOTS/ledger-0-before.txt"

# A note typed by hand. Every insertion stays under twenty characters, because
# one insertion of twenty or more is what the ledger calls a paste.
tap_text 'ابدأ الكتابة|Start Writing' || echo "no start-writing button"
sleep 4
# The sheet offers story / poem / dialogue / script, not "note".
tap_text 'text="قصة"|text="Story"' || echo "no writing type"
sleep 6
"$ADB" exec-out screencap -p > "$SHOTS/21-after-type-tap.png"
"$ADB" shell uiautomator dump /sdcard/u3.xml >/dev/null 2>&1
"$ADB" pull /sdcard/u3.xml /tmp/u3.xml >/dev/null 2>&1
echo "== after the writing-type tap the screen says:"
grep -o 'text="[^"]*"' /tmp/u3.xml 2>/dev/null | grep -v 'text=""' | head -12
"$ADB" shell input tap $(( W / 2 )) $(( H * 45 / 100 ))
sleep 2
"$ADB" exec-out screencap -p > "$SHOTS/22-after-focus-tap.png"
for chunk in "ana" " baktib" " el" " naharda"; do
  "$ADB" shell input text "$chunk"; sleep 1
done
sleep 3
"$ADB" exec-out screencap -p > "$SHOTS/20-typed-note.png"
echo "== ledger after typing by hand"
read_ledger > "$SHOTS/ledger-1-typed.txt"; cat "$SHOTS/ledger-1-typed.txt"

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
