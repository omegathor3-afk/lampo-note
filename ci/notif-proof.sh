#!/bin/bash
# Install the published 1.0.7 play APK, enable the daily reminder, approve the
# notification permission, fire the test notification and photograph it.
# Evidence lands in /tmp/shots (artifact notif-proof-shots) and notif-proof.log.
set +e
PKG=com.aistudio.spaceocean.rvmpxq
ACT=$PKG/com.example.MainActivity
OUT=/tmp/shots; mkdir -p $OUT
exec > $OUT/proof.log 2>&1
echo "STEP start $(date -u +%FT%TZ)"

sudo apt-get install -y libpulse0 libnss3 libxkbfile1 libgl1 >/dev/null 2>&1
echo 'KERNEL=="kvm", GROUP="kvm", MODE="0666", OPTIONS+="static_node=kvm"' | sudo tee /etc/udev/rules.d/99-kvm4all.rules
sudo udevadm control --reload-rules; sudo udevadm trigger --name-match=kvm
export ANDROID_SDK_ROOT=$ANDROID_HOME
export ANDROID_AVD_HOME=$HOME/.android/avd; mkdir -p $ANDROID_AVD_HOME
SDKM=$ANDROID_HOME/cmdline-tools/latest/bin
yes | $SDKM/sdkmanager --licenses >/dev/null 2>&1
timeout 900 $SDKM/sdkmanager "emulator" "platform-tools" "system-images;android-34;google_apis;x86_64" 2>&1 | tail -2
echo no | $SDKM/avdmanager create avd -n t -k "system-images;android-34;google_apis;x86_64" -d pixel_6 --force
nohup $ANDROID_HOME/emulator/emulator -avd t -no-window -no-audio -gpu swiftshader_indirect -no-snapshot -no-boot-anim > $OUT/emu.log 2>&1 &
ADB=$ANDROID_HOME/platform-tools/adb
timeout 180 $ADB wait-for-device
for i in $(seq 1 90); do [ "$($ADB shell getprop sys.boot_completed | tr -d '\r')" = "1" ] && break; sleep 4; done
sleep 8
SER=$($ADB devices | awk '/emulator-/{print $1; exit}')
[ -n "$SER" ] && ADB="$ADB -s $SER"
echo "ADB pinned ${SER:-none}"
$ADB root >/dev/null 2>&1; sleep 3
$ADB shell 'setprop persist.sys.locale ar-EG; setprop persist.sys.language ar; setprop persist.sys.country EG' >/dev/null 2>&1
$ADB shell settings put system system_locales ar-EG >/dev/null 2>&1
$ADB reboot >/dev/null 2>&1; sleep 5
timeout 240 $ADB wait-for-device
for i in $(seq 1 90); do [ "$($ADB shell getprop sys.boot_completed | tr -d '\r')" = "1" ] && break; sleep 4; done
sleep 8
echo "LOCALE $($ADB shell getprop persist.sys.locale | tr -d '\r')"
$ADB shell wm dismiss-keyguard >/dev/null 2>&1
$ADB shell settings put secure immersive_mode_confirmations confirmed >/dev/null 2>&1
$ADB shell svc power stayon true >/dev/null 2>&1
$ADB shell input keyevent KEYCODE_WAKEUP >/dev/null 2>&1

shot(){ $ADB exec-out screencap -p > "$OUT/$1.png" 2>/dev/null; echo "shot $1 $(stat -c%s "$OUT/$1.png" 2>/dev/null)"; }
dump(){ rm -f /tmp/ui.xml; for i in 1 2 3; do timeout 30 $ADB shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; $ADB pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1; [ -s /tmp/ui.xml ] && break; sleep 2; done; cp /tmp/ui.xml "$OUT/$1.xml" 2>/dev/null; echo "dump $1 $(stat -c%s "$OUT/$1.xml" 2>/dev/null)"; }
tapText(){ python3 - "$1" <<'PY' > /tmp/tap.txt 2>/dev/null
import sys,re,xml.etree.ElementTree as ET
pat=re.compile(sys.argv[1])
try: root=ET.parse('/tmp/ui.xml').getroot()
except Exception: print('NONE parse'); sys.exit(0)
best=None
for n in root.iter('node'):
    t=(n.get('text') or '')+' | '+(n.get('content-desc') or '')
    if not pat.search(t): continue
    m=re.match(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]', n.get('bounds') or '')
    if not m: continue
    x1,y1,x2,y2=map(int,m.groups())
    cand=(0 if n.get('clickable')=='true' else 1, y1, (x1+x2)//2, (y1+y2)//2, t[:70])
    if best is None or cand<best: best=cand
print('TAP %d %d %s'%best[2:5] if best else 'NONE')
PY
  read -r tag x y rest < /tmp/tap.txt
  echo "tapText /$1/ -> $tag ${x:-} ${y:-} ${rest:-}" >> $OUT/proof.log
  if [ "$tag" = "TAP" ]; then $ADB shell input tap "$x" "$y"; return 0; fi
  return 1
}

APK=/tmp/lampo107.apk
curl -fsSL -o "$APK" "https://github.com/omegathor3-afk/lampo-note/releases/download/play-1.0.6-preview-2026-12-09/lampo-note-1.0.7-play.apk" || { echo "::error::apk download failed"; exit 1; }
[[ "$(sha256sum $APK | cut -d' ' -f1)" == "6405e1c59b0289e4a1fceb9e8342f61a7c4f936a311186291c9137695fcccbee" ]] || { echo "::error::apk hash mismatch"; exit 1; }
echo "APK-SHA256 $(sha256sum $APK | cut -d' ' -f1) $(stat -c%s $APK)"
echo "APK-BADGING $(/usr/local/lib/android/sdk/build-tools/*/aapt dump badging $APK 2>/dev/null | head -1)"
echo "STEP install"
$ADB uninstall $PKG >/dev/null 2>&1
$ADB install -r $APK
echo "INSTALL exit=$?"
$ADB shell dumpsys package $PKG | grep -i -E 'versionCode|versionName' | head -3
$ADB shell pm revoke $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
launch(){ $ADB shell am force-stop $PKG >/dev/null 2>&1; sleep 2; $ADB shell am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $ACT >/dev/null 2>&1; sleep 18; }
launch
dump ui01-home; shot 01-home
for i in 1 2 3; do tapText 'تخطي|Skip|إغلاق|×' 3; dump ui01b; done
shot 02-after-onboard
echo "STEP settings"
tapText 'الإعدادات|إعداد|Settings|setting' 5
dump ui02-settings; shot 03-settings
echo "STEP reminder toggle"
tapText 'تذكير يومي|تذكير|Daily reminder|reminder' 4
dump ui03-reminder; shot 04-reminder
echo "STEP permission"
for i in 1 2 3; do tapText 'السماح|Allow|موافق|أثناء|While' 3; done
dump ui04-perm; shot 05-permission
$ADB shell dumpsys package $PKG | grep -i -E 'POST_NOTIFICATIONS' | head -3
echo "STEP test notification"
tapText 'جرّب الإشعار|جرّب|Try' 4
dump ui05-try; shot 06-try-tapped
echo "STEP wait"
sleep 75
shot 07-after-75s
$ADB shell cmd statusbar expand-notifications >/dev/null 2>&1; sleep 5
shot 08-shade; dump ui06-shade
$ADB shell dumpsys notification --noredact > $OUT/notifications.txt 2>&1
echo "NOTIF-HITS $(grep -c "$PKG" $OUT/notifications.txt)"
grep -n -E "$PKG|android.title|android.text" $OUT/notifications.txt | head -20
$ADB shell dumpsys activity activities 2>/dev/null | grep -E 'topResumedActivity|mResumedActivity' | head -2
echo "STEP done $(date -u +%FT%TZ)"
