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
nohup $ANDROID_HOME/emulator/emulator -avd t -no-window -no-audio -gpu swiftshader_indirect -no-snapshot -no-boot-anim -memory 6144 -cores 6 > $OUT/emu.log 2>&1 &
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
$ADB shell settings put global window_animation_scale 0 >/dev/null 2>&1
$ADB shell settings put global transition_animation_scale 0 >/dev/null 2>&1
$ADB shell settings put global animator_duration_scale 0 >/dev/null 2>&1
sleep 25
$ADB shell wm dismiss-keyguard >/dev/null 2>&1
$ADB shell settings put secure immersive_mode_confirmations confirmed >/dev/null 2>&1
$ADB shell svc power stayon true >/dev/null 2>&1
$ADB shell input keyevent KEYCODE_WAKEUP >/dev/null 2>&1

shot(){ $ADB exec-out screencap -p > "$OUT/$1.png" 2>/dev/null; echo "shot $1 $(stat -c%s "$OUT/$1.png" 2>/dev/null)"; }
dump(){ dismissAnr; rm -f /tmp/ui.xml; for i in 1 2 3; do timeout 30 $ADB shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; $ADB pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1; [ -s /tmp/ui.xml ] && break; sleep 2; done; cp /tmp/ui.xml "$OUT/$1.xml" 2>/dev/null; echo "dump $1 $(stat -c%s "$OUT/$1.xml" 2>/dev/null)"; }
# A "system isn't responding" dialog (android:id/aerr_wait / aerr_close) covers every
# other window and makes every later tap miss. Press "Wait" before reading the screen.
# Bounds are parsed by hand: a regex here has to survive two levels of quoting and the
# escaped version silently never matched, which is why the dialog survived a whole run.
dismissAnr(){
  for i in 1 2 3 4 5; do
    rm -f /tmp/anr.xml
    timeout 30 $ADB shell uiautomator dump /sdcard/anr.xml >/dev/null 2>&1
    $ADB pull /sdcard/anr.xml /tmp/anr.xml >/dev/null 2>&1
    [ -s /tmp/anr.xml ] || { sleep 3; continue; }
    read -r tag x y < <(python3 -c '
import xml.etree.ElementTree as ET, sys
try: root=ET.parse("/tmp/anr.xml").getroot()
except Exception: print("NONE"); sys.exit(0)
best=None
for n in root.iter("node"):
    rid=n.get("resource-id") or ""
    txt=n.get("text") or ""
    if ("aerr_wait" not in rid) and (txt not in ("\u0627\u0646\u062a\u0638\u0627\u0631","Wait")): continue
    b=n.get("bounds") or ""
    parts=b.replace("][", ",").strip("[]").split(",")
    if len(parts)!=4: continue
    try: x1,y1,x2,y2=[int(v) for v in parts]
    except Exception: continue
    best=((x1+x2)//2,(y1+y2)//2)
print("TAP %d %d"%best if best else "NONE")
' 2>/dev/null)
    if [ "$tag" = "TAP" ]; then
      echo "ANR-DIALOG dismissed at $x $y" >> $OUT/proof.log
      $ADB shell input tap "$x" "$y"; sleep 5
    else
      return 0
    fi
  done
  echo "ANR-DIALOG still present after 5 tries" >> $OUT/proof.log
  return 0
}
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
launch(){ $ADB shell am force-stop $PKG >/dev/null 2>&1; sleep 2; $ADB shell am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $ACT >/dev/null 2>&1; sleep 45; }

# A dump that carries only the system ANR dialog says nothing about the app. These
# two helpers make that visible in the log instead of letting an empty tree read as
# a state change: "gone-after-tap" was printed by the 09:05 run while the toggle had
# never been on screen at all.
appIds(){ python3 - <<'PYIDS'
import re
try: s=open('/tmp/ui.xml',encoding='utf-8').read()
except Exception: print('APP-IDS 0 none'); raise SystemExit
ids=sorted({i for i in re.findall(r'resource-id="([^"]+)"',s) if i and not i.startswith('android:id')})
print('APP-IDS', len(ids), ' '.join(ids[:12]))
PYIDS
}
treeUsable(){ python3 - <<'PYUSE'
import re,sys
try: s=open('/tmp/ui.xml',encoding='utf-8').read()
except Exception: sys.exit(1)
ids=[i for i in re.findall(r'resource-id="([^"]+)"',s) if i and not i.startswith('android:id')]
sys.exit(0 if ids else 1)
PYUSE
}
# Measured toggle state, never inferred from the absence of a tap target.
toggleState(){ python3 - "$1" <<'PYTOG' > /tmp/togstate.txt 2>/dev/null
import sys,xml.etree.ElementTree as ET
needle=sys.argv[1]
try: root=ET.parse('/tmp/ui.xml').getroot()
except Exception: print('no-tree'); raise SystemExit
for n in root.iter('node'):
    if needle in (n.get('resource-id') or ''):
        print('checked=%s text=%s' % (n.get('checked'), (n.get('text') or '')[:24])); raise SystemExit
print('absent')
PYTOG
  echo "TOGGLE-STATE $1 $(cat /tmp/togstate.txt 2>/dev/null)"
}

tapId(){ python3 - "$1" <<'PY' > /tmp/tapid.txt 2>/dev/null
import sys,re,xml.etree.ElementTree as ET
needle=sys.argv[1]
try: root=ET.parse('/tmp/ui.xml').getroot()
except Exception: print('NONE'); raise SystemExit
best=None
for n in root.iter('node'):
    if needle not in (n.get('resource-id') or ''): continue
    m=re.match(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]', n.get('bounds') or '')
    if not m: continue
    x1,y1,x2,y2=map(int,m.groups()); best=((x1+x2)//2,(y1+y2)//2)
print('TAP %d %d'%best if best else 'NONE')
PY
  read -r tag x y < /tmp/tapid.txt
  echo "tapId /$1/ -> $tag ${x:-} ${y:-}"
  if [ "$tag" = "TAP" ]; then $ADB shell input tap "$x" "$y"; return 0; fi
  return 1
}
hasId(){ python3 - "$1" <<'PY' 2>/dev/null
import sys,xml.etree.ElementTree as ET
needle=sys.argv[1]
try: root=ET.parse('/tmp/ui.xml').getroot()
except Exception: sys.exit(1)
sys.exit(0 if any(needle in (n.get('resource-id') or '') for n in root.iter('node')) else 1)
PY
}

launch
# A cold launch on swiftshader can take 40s+ and the first dump then shows only the system ANR
# dialog. Wait and re-dump before treating that as a hung app: the two runs on 2026-12-11 both
# reported HOME-IDS 0 on the first dump and never recovered because nothing retried.
for i in 1 2 3; do
  dump "ui01-home$i"
  appIds
  if treeUsable; then break; fi
  echo "RETRY launch still has no app ids (try $i); waiting 20s" >> $OUT/proof.log
  sleep 20
done
dump ui01-home; shot 01-home
# 1. The onboarding card goes first. The earlier run left it open, so every later
# tap landed on the guide instead of on the app.
for i in 1 2 3 4; do
  if hasId tutorial_overlay; then
    tapId btn_tutorial_skip || tapText 'تخطي|Skip|إغلاق|×' 3
    sleep 3; dump "ui01-skip$i"
  else break; fi
done
dump ui01c; shot 02-after-onboard
appIds
if ! treeUsable; then echo "ONBOARD state=UNKNOWN reason=no-app-ids-in-tree"
elif hasId tutorial_overlay; then echo "ONBOARD state=present"
else echo "ONBOARD state=absent"; fi

# 2. Then the permission, granted from the shell and read back. `pm grant` prints nothing
# on success, so its exit code is the only signal; and the readback must look at the
# granted= line, because the first POST_NOTIFICATIONS line in dumpsys is the requested
# permission list, which carries no granted= and made every earlier try read as empty.
G=none
for i in 1 2 3 4 5; do
  $ADB shell pm grant $PKG android.permission.POST_NOTIFICATIONS; rc=$?
  sleep 2
  G=$($ADB shell dumpsys package $PKG | grep 'POST_NOTIFICATIONS' | grep -o 'granted=[a-z]*' | head -1)
  echo "GRANT try=$i rc=$rc readback=${G:-none}"
  [ "$G" = "granted=true" ] && break
done
echo "GRANT-FINAL ${G:-none}"

# The system permission dialog is still on screen after the grant and swallows every tap after
# it: the last run's taps for the music controls all came back NONE while that dialog sat on top.
for i in 1 2 3; do
  dump "ui-grant$i"
  if hasId permission_allow_button; then
    echo "PERMISSION-DIALOG present, pressing allow"
    tapId permission_allow_button; sleep 4
  else
    echo "PERMISSION-DIALOG gone"
    break
  fi
done
launch
# The relaunch after the grant brings the first-run overlay back: HOME-IDS showed
# tutorial_overlay / btn_tutorial_skip / btn_tutorial_next on top of the home screen,
# which is why the music taps came back NONE. Clear it before reading the screen.
for i in 1 2 3 4 5; do
  dump "ui02-tut$i"
  if hasId tutorial_overlay; then
    echo "TUTORIAL present, dismissing"
    tapId btn_tutorial_skip || tapId btn_tutorial_next || tapText '\u062a\u062e\u0637\u064a|Skip|\u0625\u063a\u0644\u0627\u0642' 3
    sleep 3
  else break; fi
done
appIds
if ! treeUsable; then echo "TUTORIAL-AFTER-GRANT state=UNKNOWN reason=no-app-ids-in-tree"
elif hasId tutorial_overlay; then echo "TUTORIAL-AFTER-GRANT state=present"
else echo "TUTORIAL-AFTER-GRANT state=absent"; fi
dump ui02-home2; shot 02b-home
echo "IDS $(grep -o 'resource-id=\"[^\"]*\"' /tmp/ui.xml | sed 's/.*=\"//;s/\"//' | sort -u | tr '\n' ' ')"
python3 - <<'PY'
import re
s=open('/tmp/ui.xml',encoding='utf-8').read()
ids=sorted({i for i in re.findall(r'resource-id="([^"]+)"',s) if i and 'android:id' not in i})
print('HOME-IDS', len(ids), ids[:30])
PY

# 3. The daily-reminder toggle, tapped by its resource-id: the same control a person
# taps in the app, not a test hook. This run proves whether enabling the reminder posts
# a notification. The source read earlier says the app's only notification is the
# playback one (channel lampo_music_channel, id 2001, posted while isPlaying), so a zero
# here is a real answer about the reminder, not a harness failure.
dump ui02-rem0; shot 03-before-reminder
appIds; toggleState btn_enable_reminder; PRE=$(cat /tmp/togstate.txt 2>/dev/null)
tapId btn_enable_reminder; sleep 8
dump ui02-rem1; shot 03-after-reminder
appIds; toggleState btn_enable_reminder; POST=$(cat /tmp/togstate.txt 2>/dev/null)
echo "REMINDER-STATE before=${PRE:-none} after=${POST:-none}"
if [ "${PRE:-none}" = "none" ] || [ "${PRE:-none}" = "no-tree" ] || [ "${PRE:-none}" = "absent" ]; then
  echo "REMINDER-CLAIM none: the toggle was not measurable before the tap, so this run says nothing about it"
fi
echo "REMINDER-TEXT $(grep -o 'text="[^"]*"' /tmp/ui.xml | sed 's/text="//;s/"$//' | grep -v '^$' | head -8 | tr '\n' '|')"
$ADB shell dumpsys notification --noredact > $OUT/notifications.txt 2>&1
echo "NOTIF-RECORDS $(grep -c "NotificationRecord(.*pkg=$PKG" $OUT/notifications.txt)"
echo "CHANNEL-LINES $(grep -c 'lampo_music_channel' $OUT/notifications.txt)"
grep -n "NotificationRecord(.*pkg=$PKG" $OUT/notifications.txt | head -3
echo "--- the record's own text ---"
python3 - "$OUT/notifications.txt" "$PKG" <<'PY'
import sys,re
lines=open(sys.argv[1],encoding='utf-8',errors='replace').read().splitlines()
pkg=sys.argv[2]
idx=[i for i,l in enumerate(lines) if 'NotificationRecord(' in l and 'pkg='+pkg in l]
print('records',len(idx))
for i in idx[:2]:
    blk=lines[i:i+120]
    for l in blk:
        if re.search(r'android\.(title|text)=|channel=|id=2001|postTime|when=',l):
            print(l.strip()[:220])
PY
$ADB shell cmd statusbar expand-notifications >/dev/null 2>&1; sleep 5
shot 05-shade; dump ui04-shade
$ADB shell dumpsys activity activities 2>/dev/null | grep -E 'topResumedActivity|mResumedActivity' | head -2
echo "STEP done $(date -u +%FT%TZ)"
