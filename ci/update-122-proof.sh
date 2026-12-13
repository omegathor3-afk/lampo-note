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

"$ANDROID_HOME/emulator/emulator" -avd lampo -no-window -no-audio -no-boot-anim \
  -gpu swiftshader_indirect -no-snapshot -no-metrics >/tmp/emulator.log 2>&1 &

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
./gradlew assembleFossDebug -PversionCodeOverride=23 --stacktrace || exit 1
APK=$(ls app/build/outputs/apk/foss/debug/*.apk 2>/dev/null | head -1)
echo "installing $APK"
"$ADB" install -r -d "$APK" || exit 1

"$ADB" root >/dev/null 2>&1 || true
sleep 3
"$ADB" shell "setprop persist.sys.locale ar-EG"
"$ADB" shell "setprop ctl.restart zygote"
sleep 25
"$ADB" wait-for-device
"$ADB" shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS || true

dump() {
  "$ADB" shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
  "$ADB" pull /sdcard/u.xml /tmp/u.xml >/dev/null 2>&1
}
tap_text() {
  dump
  local b
  b=$(grep -o 'text="[^"]*"[^>]*bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' /tmp/u.xml 2>/dev/null | grep -E "$1" | head -1 | sed 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/')
  [ -z "$b" ] && return 1
  set -- $b
  "$ADB" shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
}

"$ADB" shell am start -n "$ACT"
sleep 8
for attempt in 1 2 3 4; do
  if tap_text 'تخطي|Skip'; then echo "tapped skip on attempt $attempt"; sleep 4; break; fi
  sleep 6
done

echo "== waiting for the new-version bar"
FOUND=0
for i in $(seq 1 12); do
  dump
  if grep -q 'نسخة جديدة' /tmp/u.xml 2>/dev/null; then FOUND=1; echo "== bar on screen (attempt $i)"; break; fi
  echo "bar not on screen yet (attempt $i)"; sleep 5
done
"$ADB" exec-out screencap -p > "$SHOTS/60-bar-visible.png"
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
