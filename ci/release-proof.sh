#!/usr/bin/env bash
# The release proof: the exact APK that will be published is installed on a
# fresh emulator, and the home screen is photographed. Nothing here is built;
# the file is downloaded from the branch it was pushed to, so what is
# photographed is byte for byte what a person will download.
set -x

SHOTS=/tmp/shots
mkdir -p "$SHOTS"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
ADB="$ANDROID_HOME/platform-tools/adb"
SDKM="$ANDROID_HOME/cmdline-tools/latest/bin"
PKG=com.aistudio.spaceocean.rvmpxq
ACT=$PKG/com.example.MainActivity
APK_URL="https://raw.githubusercontent.com/omegathor3-afk/lampo-note/lampo-release-apk/lampo-note-release.apk"

yes | "$SDKM/sdkmanager" --licenses >/dev/null 2>&1 || true
"$SDKM/sdkmanager" "emulator" "platform-tools" "system-images;android-34;google_apis;x86_64" 2>&1 | tail -3 || echo "SDKMANAGER INSTALL FAILED"
export ANDROID_AVD_HOME="$HOME/.android/avd"
mkdir -p "$ANDROID_AVD_HOME"
echo no | "$SDKM/avdmanager" create avd -n lampo -k "system-images;android-34;google_apis;x86_64" -d pixel_6 --force || echo "AVD CREATE FAILED"

"$ANDROID_HOME/emulator/emulator" -avd lampo -no-window -no-audio -no-boot-anim \
  -gpu swiftshader_indirect -no-snapshot -no-metrics >/tmp/emulator.log 2>&1 &

timeout 600 "$ADB" wait-for-device || { echo "NO DEVICE AFTER 600s"; exit 1; }
for i in $(seq 1 90); do
  [ "$("$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ] && break
  sleep 4
done
sleep 12

echo "== the file that will be published"
curl -sSL "$APK_URL" -o /tmp/release.apk || { echo "DOWNLOAD FAILED"; exit 1; }
ls -l /tmp/release.apk
sha256sum /tmp/release.apk
echo "== what the APK itself says it is"
"$ANDROID_HOME/build-tools/35.0.0/aapt2" dump badging /tmp/release.apk 2>/dev/null | head -3 \
  || "$ANDROID_HOME/build-tools/34.0.0/aapt" dump badging /tmp/release.apk 2>/dev/null | head -3 \
  || echo "no aapt in this image"

"$ADB" install -r /tmp/release.apk || exit 1
echo "== the package the device now has"
"$ADB" shell dumpsys package "$PKG" | grep -E 'versionName|versionCode|lastUpdateTime' | head -4

"$ADB" root >/dev/null 2>&1 || true
sleep 3
"$ADB" shell "setprop persist.sys.locale ar-EG"
"$ADB" shell "setprop ctl.restart zygote"
sleep 25
"$ADB" wait-for-device
"$ADB" shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS || true
"$ADB" shell am start -n "$ACT"
sleep 20

tap_text() {
  "$ADB" shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
  "$ADB" pull /sdcard/u.xml /tmp/u.xml >/dev/null 2>&1
  local b
  b=$(grep -o 'text="[^"]*"[^>]*bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' /tmp/u.xml 2>/dev/null | grep -E "$1" | head -1 | sed 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/')
  [ -z "$b" ] && return 1
  set -- $b
  "$ADB" shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
}

for attempt in 1 2 3 4; do
  if tap_text 'تخطي|Skip'; then echo "skipped the tour on attempt $attempt"; sleep 5; break; fi
  echo "skip not on screen yet (attempt $attempt)"
  sleep 6
done
sleep 6
"$ADB" exec-out screencap -p > "$SHOTS/release-home.png"
"$ADB" shell uiautomator dump /sdcard/ur.xml >/dev/null 2>&1
"$ADB" pull /sdcard/ur.xml /tmp/ur.xml >/dev/null 2>&1
echo "== the published build's home says:"
grep -o 'text="[^"]*"' /tmp/ur.xml 2>/dev/null | grep -v 'text=""' | head -24
echo "== is this build debuggable (it must not be)?"
"$ADB" shell dumpsys package "$PKG" | grep -i 'flags=' | head -2
"$ADB" logcat -d > "$SHOTS/logcat.txt" 2>/dev/null || true
ls -l "$SHOTS"
