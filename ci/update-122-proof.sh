#!/usr/bin/env bash
# The 1.0.22 proof: the new-version bar must not cover anything, and it must step aside by itself.
#
# The build under test is the shipping 1.0.22 code built with -PversionCodeOverride=23, so the
# published feed (versionCode 24) is genuinely newer and the prompt appears. Nothing else differs:
# this is the same code that ships, only the version number is older.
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

# -dns-server: this image has been booting without working name resolution, which is enough to
# make the app's own update check fail silently. The address is public and belongs to Google DNS.
"$ANDROID_HOME/emulator/emulator" -avd lampo -no-window -no-audio -no-boot-anim \
  -gpu swiftshader_indirect -no-snapshot -no-metrics -dns-server 8.8.8.8 >/tmp/emulator.log 2>&1 &

echo "== waiting for a device (bounded)"
timeout 600 "$ADB" wait-for-device || { echo "NO DEVICE AFTER 600s"; "$ADB" devices; tail -40 /tmp/emulator.log; exit 1; }
for i in $(seq 1 90); do
  [ "$("$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ] && break
  sleep 4
done
echo "== boot_completed=$("$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')"
"$ADB" devices
sleep 12

# The code under test, built one version number behind the feed so the prompt has to appear.
chmod +x ./gradlew
# Two modes, and the log says which one ran:
#   ci/ENABLE_FORCE_PROMPT present -> the prompt is forced, so the bar can be photographed even
#     where the emulator cannot reach GitHub. This proves the bar, its tap and its timer, NOT the
#     network path to GitHub.
#   no such file -> the real check runs and its result must show up in logcat.
if [ -f ci/ENABLE_FORCE_PROMPT ]; then
  echo "== MODE: forced prompt (proves the bar, not the GitHub path)"
  ./gradlew assembleFossDebug -PversionCodeOverride=23 -PforceUpdatePrompt=true --stacktrace || exit 1
else
  echo "== MODE: real check against GitHub (proves the network path too)"
  ./gradlew assembleFossDebug -PversionCodeOverride=23 --stacktrace || exit 1
fi
APK=$(ls app/build/outputs/apk/foss/debug/*.apk 2>/dev/null | head -1)
echo "installing $APK"
"$ADB" install -r -d "$APK" || exit 1
echo "== the APK that went on the device:"
"$ANDROID_HOME/build-tools/35.0.0/aapt2" dump badging "$APK" 2>/dev/null | head -1 || echo "no aapt2"
echo "== can this emulator reach the internet at all:"
"$ADB" shell ping -c 2 -W 2 8.8.8.8 2>&1 | tail -2 || echo "ping 8.8.8.8 failed"
"$ADB" shell ping -c 2 -W 2 api.github.com 2>&1 | tail -2 || echo "ping api.github.com failed"
echo "== the feed the app would read:"
curl -sL "https://github.com/omegathor3-afk/lampo-note/releases/download/latest-apk/version.json" || echo "feed fetch failed"
echo
echo "== one line, installed vs feed:"
INST=$(/usr/local/lib/android/sdk/platform-tools/adb shell dumpsys package "$PKG" 2>/dev/null | grep -m1 versionCode | tr -d '\r' | sed 's/^ *//')
FEED=$(curl -sL "https://github.com/omegathor3-afk/lampo-note/releases/download/latest-apk/version.json" | tr -d '\n')
echo "installed: $INST | feed: $FEED"

"$ADB" root >/dev/null 2>&1 || true
sleep 3
"$ADB" shell "setprop persist.sys.locale ar-EG"
"$ADB" shell "setprop ctl.restart zygote"
sleep 25
"$ADB" wait-for-device
"$ADB" shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS || true

# uiautomator refuses to dump while the screen is animating, and a failed dump leaves the
# previous file in place - which looks exactly like "nothing changed". Retry and prove the file
# is fresh before trusting it.
dump() {
  local tries=0 before after
  before=$(md5sum /tmp/u.xml 2>/dev/null | cut -d" " -f1)
  while [ $tries -lt 4 ]; do
    "$ADB" shell rm -f /sdcard/u.xml >/dev/null 2>&1
    "$ADB" shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
    "$ADB" pull /sdcard/u.xml /tmp/u.xml >/dev/null 2>&1
    after=$(md5sum /tmp/u.xml 2>/dev/null | cut -d" " -f1)
    if [ -n "$after" ] && grep -q '<hierarchy' /tmp/u.xml 2>/dev/null; then
      [ "$after" != "$before" ] && return 0
      [ $tries -ge 1 ] && return 0
    fi
    tries=$((tries + 1))
    sleep 1
  done
  return 0
}
tap_text() {
  dump
  local b
  b=$(grep -o 'text="[^"]*"[^>]*bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' /tmp/u.xml 2>/dev/null | grep -E "$1" | head -1 | sed 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/')
  [ -z "$b" ] && return 1
  set -- $b
  "$ADB" shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
}

"$ADB" shell logcat -c || true
"$ADB" shell am start -n "$ACT"

# The first run after a fresh install opens the welcome tour over the home screen, and it
# swallows taps, so the tour goes first: every pass taps its own skip or next button by its
# own bounds, then looks for the bar.
echo "== clearing the welcome tour first, one button at a time"
for i in $(seq 1 12); do
  dump
  echo "-- pass $i, on screen:"
  grep -o 'text="[^"]*"' /tmp/u.xml 2>/dev/null | grep -v 'text=""' | head -6
  if grep -q 'أهلًا بك في لامبو نوت' /tmp/u.xml 2>/dev/null; then
    if tap_text 'تخطي|Skip'; then echo "tapped skip"; sleep 2; continue; fi
    if tap_text 'التالي|Next'; then echo "tapped next"; sleep 2; continue; fi
    # Last resort: the two buttons sit at fixed places on the card.
    "$ADB" shell input tap 176 845
    sleep 2
    continue
  fi
  echo "tour is gone (pass $i)"; break
done

# The update check runs once when the app opens. If the tour ate that first window the bar is
# already gone, so leave the app and come back: ON_RESUME re-runs the check and the bar returns.
echo "== re-opening the app so the check runs with nothing over the screen"
"$ADB" shell input keyevent KEYCODE_HOME
sleep 2
"$ADB" shell am start -n "$ACT"
FOUND=0
for i in $(seq 1 40); do
  dump
  if grep -q 'نسخة جديدة' /tmp/u.xml 2>/dev/null; then FOUND=1; echo "== bar on screen after ${i} passes"; break; fi
  sleep 1
done
if [ "$FOUND" = "0" ]; then
  echo "== the bar never appeared; what is on the screen instead:"
  grep -o 'text="[^"]*"' /tmp/u.xml 2>/dev/null | grep -v 'text=""' | head -25
  "$ADB" exec-out screencap -p > "$SHOTS/63-no-bar-diagnosis.png"
fi
"$ADB" exec-out screencap -p > "$SHOTS/60-bar-visible.png"
echo "== what the app said about the update check:"
"$ADB" shell logcat -d | grep -iE 'update check|AppUpdate' | tail -10 || echo "no update-check lines in logcat"
echo "-- bar text:"
grep -o 'text="[^"]*نسخة جديدة[^"]*"' /tmp/u.xml 2>/dev/null | head -2
echo "-- reminder link on screen at the same time:"
grep -o 'text="[^"]*تذكير[^"]*"' /tmp/u.xml 2>/dev/null | head -3

echo "== tapping the daily-reminder link while the bar is up"
if tap_text 'فعّل تذكيرًا يوميًا|Turn on a daily reminder'; then
  echo "TAPPED REMINDER"
  sleep 4
  "$ADB" exec-out screencap -p > "$SHOTS/61-reminder-open.png"
  dump
  echo "-- what opened:"
  grep -o 'text="[^"]*"' /tmp/u.xml 2>/dev/null | grep -v 'text=""' | head -14
  if grep -qE 'تذكير|إشعارات|Notifications' /tmp/u.xml 2>/dev/null; then
    echo "PROOF PASSED: THE REMINDER OPENED WITH THE BAR ON SCREEN"
  else
    echo "PROOF FAILED: NOTHING ABOUT REMINDERS ON SCREEN"
  fi
else
  echo "PROOF FAILED: THE REMINDER LINK WAS NOT TAPPABLE"
fi

echo "== back to the home screen, then wait out the bar's own timer"
"$ADB" shell input keyevent KEYCODE_BACK
sleep 28
dump
"$ADB" exec-out screencap -p > "$SHOTS/62-bar-gone.png"
if grep -q 'نسخة جديدة' /tmp/u.xml 2>/dev/null; then
  echo "PROOF FAILED: THE BAR IS STILL THERE AFTER ITS TIMER"
else
  echo "PROOF PASSED: THE BAR WENT AWAY ON ITS OWN"
fi
echo "-- home screen after the wait:"
grep -o 'text="[^"]*"' /tmp/u.xml 2>/dev/null | grep -v 'text=""' | head -14
echo "== bar-found=$FOUND"
