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
echo "== what the feed serves to this runner:"
curl -sSL https://github.com/omegathor3-afk/lampo-note/releases/download/latest-apk/version.json | head -c 300 || true
echo
echo "== installed versionCode:"
"$ADB" shell dumpsys package com.aistudio.spaceocean.rvmpxq | grep -E "versionCode" | head -2
sleep 3
"$ADB" exec-out screencap -p > "$SHOTS/10-first-screen.png"

tap_text() {
  "$ADB" shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
  "$ADB" pull /sdcard/u.xml /tmp/u.xml >/dev/null 2>&1
  local b
  b=$(grep -o 'text="[^"]*"[^>]*bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' /tmp/u.xml 2>/dev/null | grep -E "$1" | head -1 | sed 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/')
  [ -z "$b" ] && return 1
  set -- $b
  "$ADB" shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
}
# The first-run guide sits over the home screen; skip it so the shot is the bar.
for attempt in 1 2 3 4; do
  if tap_text 'تخطي|Skip'; then echo "tapped skip on attempt $attempt"; sleep 4; break; fi
  echo "skip not on screen yet (attempt $attempt)"
  sleep 6
done
"$ADB" exec-out screencap -p > "$SHOTS/11-home.png"

# The update check runs once per app open; the bar then stays until dismissed.
for i in $(seq 1 12); do
  "$ADB" shell uiautomator dump /sdcard/ub.xml >/dev/null 2>&1
  "$ADB" pull /sdcard/ub.xml /tmp/ub.xml >/dev/null 2>&1
  if grep -q 'نسخة جديدة' /tmp/ub.xml 2>/dev/null; then
    echo "== update bar found on attempt $i"
    grep -o 'text="[^"]*"' /tmp/ub.xml | grep -v 'text=""' | head -12
    break
  fi
  echo "bar not on screen yet (attempt $i)"
  sleep 5
done
sleep 1
"$ADB" exec-out screencap -p > "$SHOTS/20-update-bar.png"
echo "== app still in front:"
"$ADB" shell dumpsys activity activities | grep -E "mResumedActivity|topResumedActivity" | head -3
echo "== logcat update lines:"
"$ADB" logcat -d -s AppUpdate:* | tail -20 || true
