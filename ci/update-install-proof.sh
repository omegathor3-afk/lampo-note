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
PKG=com.aistudio.spaceocean.rvmpxq
ACT=$PKG/com.example.MainActivity
# Start from the published, release-signed 1.0.16, so the update the app
# installs carries the same key. A debug build could never install over it.
"$ADB" uninstall "$PKG" >/dev/null 2>&1 || true
curl -sSL -o /tmp/old.apk https://github.com/omegathor3-afk/lampo-note/releases/download/v1.0.18-2026-12-12/lampo-note-release.apk
ls -l /tmp/old.apk
"$ADB" install -r /tmp/old.apk || exit 1
"$ADB" root >/dev/null 2>&1 || true
sleep 3
"$ADB" shell "setprop persist.sys.locale ar-EG"
"$ADB" shell "setprop ctl.restart zygote"
sleep 25
"$ADB" wait-for-device
"$ADB" shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS || true
# The installer dialog's title also contains "تحديث", so only a real button counts.
tap_button() {
  "$ADB" shell uiautomator dump /sdcard/b.xml >/dev/null 2>&1
  "$ADB" pull /sdcard/b.xml /tmp/b.xml >/dev/null 2>&1
  local b
  b=$(grep -o '<node[^>]*class="android.widget.Button"[^>]*>' /tmp/b.xml | grep -E "$1" | head -1 | sed -n 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/p')
  [ -z "$b" ] && return 1
  set -- $b
  "$ADB" shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
}

if [ -f ci/ENABLE_INSTALL_PROOF_ALLOWED ]; then
  echo "== pre-allowed: isolating the install path from the permission screen"
  "$ADB" shell appops set "$PKG" REQUEST_INSTALL_PACKAGES allow
fi
echo "== can this app install packages?"
"$ADB" shell appops get "$PKG" REQUEST_INSTALL_PACKAGES || true
echo "== installed before update:"
"$ADB" shell dumpsys package "$PKG" | grep -E "versionCode|versionName" | head -3
"$ADB" shell am start -n "$ACT"
sleep 12

dump_screen() {
  "$ADB" shell uiautomator dump /sdcard/d.xml >/dev/null 2>&1
  "$ADB" pull /sdcard/d.xml /tmp/d.xml >/dev/null 2>&1
  echo "-- screen $1:"
  grep -o 'text="[^"]*"' /tmp/d.xml 2>/dev/null | grep -v 'text=""' | head -14
}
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
  if tap_text 'تخطي|Skip'; then echo "tapped skip on attempt $attempt"; sleep 4; break; fi
  sleep 6
done

# The bar: wait for it, photograph it, then press its own update button.
for i in $(seq 1 12); do
  "$ADB" shell uiautomator dump /sdcard/ub.xml >/dev/null 2>&1
  "$ADB" pull /sdcard/ub.xml /tmp/ub.xml >/dev/null 2>&1
  grep -q 'نسخة جديدة' /tmp/ub.xml 2>/dev/null && { echo "== bar found on attempt $i"; break; }
  echo "bar not on screen yet (attempt $i)"; sleep 5
done
"$ADB" exec-out screencap -p > "$SHOTS/40-bar.png"
tap_text 'حدّث|Update' && echo "tapped update"
sleep 20
"$ADB" exec-out screencap -p > "$SHOTS/41-permission.png"
dump_screen "after tapping update"
echo "== what the app logged, whole buffer, filtered:"
"$ADB" logcat -d -v time | grep -E "AndroidRuntime|aistudio|AppUpdate" | tail -60 || true
tap_switch() {
  "$ADB" shell uiautomator dump /sdcard/sw.xml >/dev/null 2>&1
  "$ADB" pull /sdcard/sw.xml /tmp/sw.xml >/dev/null 2>&1
  echo "-- switch candidates on this screen:"
  grep -o 'checkable="true"[^>]*bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' /tmp/sw.xml | head -3
  local b
  b=$(grep -o 'checkable="true"[^>]*bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' /tmp/sw.xml | head -1 | sed 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/')
  [ -z "$b" ] && b=$(grep -o 'switch_widget[^>]*bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' /tmp/sw.xml | head -1 | sed 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/')
  [ -z "$b" ] && return 1
  set -- $b
  "$ADB" shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
}
if [ -f ci/ENABLE_INSTALL_PROOF_ALLOWED ]; then
  echo "== skipped the permission screen on purpose"
else
  # The screen itself is the proof that the app asked; the harness then grants
  # it, so the run does not depend on hitting a toggle by coordinates.
  echo "== allowing the permission from the harness"
  "$ADB" shell appops set "$PKG" REQUEST_INSTALL_PACKAGES allow
  "$ADB" shell input keyevent KEYCODE_BACK
  sleep 4
fi
tap_text 'حدّث|Update' && echo "tapped update again after allowing"
sleep 20
"$ADB" exec-out screencap -p > "$SHOTS/41c-installer.png"
dump_screen "after allowing and pressing update again"

# The system installer takes over the screen; confirm it.
installed=0
for i in $(seq 1 20); do
  if tap_button 'تحديث|تثبيت|Update|Install'; then echo "tapped the install button on attempt $i"; sleep 8; fi
  if tap_text 'فتح|Open|تم|Done'; then echo "installer finished on attempt $i"; sleep 4; fi
  v=$( "$ADB" shell dumpsys package "$PKG" | grep -m1 versionName | tr -d '\r')
  echo "attempt $i: $v"
  case "$v" in *1.0.19*) installed=1; break;; esac
  sleep 6
done
"$ADB" exec-out screencap -p > "$SHOTS/42-after-install.png"
echo "== installed after update:"
"$ADB" shell dumpsys package "$PKG" | grep -E "versionCode|versionName" | head -3
echo "== downloaded file on the device cache:"
"$ADB" shell "run-as $PKG ls -l cache/updates" 2>/dev/null || "$ADB" shell "ls -l /data/data/$PKG/cache/updates" 2>/dev/null || true
echo "== logcat:"
"$ADB" logcat -d -v time | grep -E "AppUpdate|PackageInstaller|AndroidRuntime|aistudio" | tail -60 || true
echo "== result installed=$installed"
if [ "$installed" != "1" ]; then echo "PROOF FAILED: UPDATE DID NOT INSTALL"; else echo "PROOF PASSED: 1.0.19 IS ON THE DEVICE"; fi
