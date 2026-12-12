#!/usr/bin/env bash
# The release proof: the exact APK that was published is installed on a fresh
# emulator and photographed. Nothing here is built. The file is downloaded from
# the published release asset URL, its sha256 is checked against the value we
# signed, and it is installed over the previous release (1.0.9) so the upgrade
# path is proven too.
set -x

SHOTS=/tmp/shots
mkdir -p "$SHOTS"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
ADB="$ANDROID_HOME/platform-tools/adb"
SDKM="$ANDROID_HOME/cmdline-tools/latest/bin"
PKG=com.aistudio.spaceocean.rvmpxq
ACT=$PKG/com.example.MainActivity
APK_URL="https://github.com/omegathor3-afk/lampo-note/releases/download/v1.0.13-2026-12-13/lampo-note-release.apk"
OLD_URL="https://github.com/omegathor3-afk/lampo-note/releases/download/v1.0.9-2026-12-11/lampo-note-1.0.9-play.apk"
EXPECT=8ec9b382b8ec72b03cd060cbeccccc9cf5b207bfb4274e567329f215b7c86da8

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

echo "== the published file, downloaded from its release asset URL"
curl -sSL "$APK_URL" -o /tmp/release.apk || { echo "DOWNLOAD FAILED"; exit 1; }
ls -l /tmp/release.apk
GOT=$(sha256sum /tmp/release.apk | cut -d' ' -f1)
echo "sha256 downloaded: $GOT"
echo "sha256 expected:   $EXPECT"
[ "$GOT" = "$EXPECT" ] || { echo "SHA256 MISMATCH"; exit 1; }
echo "== what the APK itself says it is"
"$ANDROID_HOME/build-tools/35.0.0/aapt2" dump badging /tmp/release.apk 2>/dev/null | head -3 \
  || echo "no aapt in this image"

"$ADB" root >/dev/null 2>&1 || true
"$ADB" shell "setprop persist.sys.locale ar-EG"
"$ADB" shell "setprop ctl.restart zygote"
sleep 25
"$ADB" wait-for-device

tap_text() {
  "$ADB" shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
  "$ADB" pull /sdcard/u.xml /tmp/u.xml >/dev/null 2>&1
  local b
  b=$(grep -o 'text="[^"]*"[^>]*bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' /tmp/u.xml 2>/dev/null | grep -E "$1" | head -1 | sed 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/')
  [ -z "$b" ] && return 1
  set -- $b
  "$ADB" shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
}

# ---- the release that is already out, so the upgrade path is real
echo "== installing the previous release first"
curl -sSL "$OLD_URL" -o /tmp/old.apk || { echo "OLD DOWNLOAD FAILED"; exit 1; }
ls -l /tmp/old.apk
sha256sum /tmp/old.apk
OLDSHA=$(sha256sum /tmp/old.apk | cut -d' ' -f1)
[ "$OLDSHA" = "d1a8e16e1a956a7d118e567d00b4c9577fa9ff63948b05e53d902124eeb43801" ] || { echo "OLD SHA256 MISMATCH"; exit 1; }
"$ADB" install -r /tmp/old.apk || exit 1
"$ADB" shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS || true
"$ADB" shell am start -n "$ACT"
sleep 20
for attempt in 1 2 3 4; do
  if tap_text 'تخطي|Skip'; then echo "skipped the tour on the old build (attempt $attempt)"; sleep 5; break; fi
  echo "skip not on screen yet (attempt $attempt)"
  sleep 6
done
sleep 6
"$ADB" exec-out screencap -p > "$SHOTS/old-home.png"
echo "== install state before the update"
"$ADB" shell dumpsys package "$PKG" | grep -E 'versionName|versionCode|firstInstallTime|lastUpdateTime' | head -6

# ---- the published build, over the old one
echo "== installing the published build over it"
"$ADB" install -r /tmp/release.apk || exit 1
echo "== the package the device now has"
"$ADB" shell dumpsys package "$PKG" | grep -E 'versionName|versionCode|firstInstallTime|lastUpdateTime' | head -6
"$ADB" shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS || true
"$ADB" shell am start -n "$ACT"
sleep 20

for attempt in 1 2 3 4; do
  if tap_text 'تخطي|Skip'; then echo "skipped the tour on attempt $attempt"; sleep 5; break; fi
  echo "skip not on screen yet (attempt $attempt)"
  sleep 6
done
sleep 6
"$ADB" exec-out screencap -p > "$SHOTS/release-home.png"
sleep 10
"$ADB" exec-out screencap -p > "$SHOTS/release-home-13s.png"
sleep 15
"$ADB" exec-out screencap -p > "$SHOTS/release-home-28s.png"
echo "== lottie / companion log lines"
"$ADB" logcat -d 2>/dev/null | grep -iE "lottie|companion|jar" | tail -20 || echo "none"
"$ADB" shell uiautomator dump /sdcard/ur.xml >/dev/null 2>&1
"$ADB" pull /sdcard/ur.xml /tmp/ur.xml >/dev/null 2>&1
echo "== the published build's home says:"
grep -o 'text="[^"]*"' /tmp/ur.xml 2>/dev/null | grep -v 'text=""' | head -30
echo "== is this build debuggable (it must not be)?"
"$ADB" shell dumpsys package "$PKG" | grep -i 'flags=' | head -2
"$ADB" logcat -d > "$SHOTS/logcat.txt" 2>/dev/null || true
ls -l "$SHOTS"
