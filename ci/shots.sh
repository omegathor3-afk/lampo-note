#!/bin/bash
set +e
PKG=com.aistudio.spaceocean.rvmpxq
OUT=/tmp/shots; mkdir -p $OUT
exec > $OUT/script.log 2>&1
sudo apt-get install -y libpulse0 libnss3 libxkbfile1 libgl1 >/dev/null 2>&1
echo 'KERNEL=="kvm", GROUP="kvm", MODE="0666", OPTIONS+="static_node=kvm"' | sudo tee /etc/udev/rules.d/99-kvm4all.rules
sudo udevadm control --reload-rules; sudo udevadm trigger --name-match=kvm
export ANDROID_SDK_ROOT=$ANDROID_HOME
export ANDROID_AVD_HOME=$HOME/.android/avd; mkdir -p $ANDROID_AVD_HOME
SDKM=$ANDROID_HOME/cmdline-tools/latest/bin
yes | $SDKM/sdkmanager --licenses >/dev/null 2>&1
timeout 600 $SDKM/sdkmanager "emulator" "platform-tools" "system-images;android-34;google_apis;x86_64" 2>&1 | tail -3
$SDKM/sdkmanager --list_installed | head -20
echo no | $SDKM/avdmanager create avd -n t -k "system-images;android-34;google_apis;x86_64" -d pixel_6 --force; $SDKM/avdmanager list avd
ls -l /dev/kvm > $OUT/kvm.txt 2>&1; $ANDROID_HOME/emulator/emulator -version > $OUT/emuver.txt 2>&1
nohup $ANDROID_HOME/emulator/emulator -avd t -no-window -no-audio -gpu swiftshader_indirect -no-snapshot -no-boot-anim > $OUT/emu.log 2>&1 &
ADB=$ANDROID_HOME/platform-tools/adb
timeout 120 $ADB wait-for-device
for i in $(seq 1 60); do [ "$($ADB shell getprop sys.boot_completed | tr -d '\r')" = "1" ] && break; sleep 4; done
sleep 5
sleep 1; ($ADB devices; $ADB shell getprop sys.boot_completed) > $OUT/state.txt 2>&1
$ADB install -r app/build/outputs/apk/debug/*.apk
$ADB shell pm grant $PKG android.permission.POST_NOTIFICATIONS
$ADB shell monkey -p $PKG -c android.intent.category.LAUNCHER 1
sleep 20
shot() { $ADB exec-out screencap -p > $OUT/$1.png; }
tap() { $ADB shell input tap $1 $2; sleep ${3:-4}; }
back() { $ADB shell input keyevent KEYCODE_BACK; sleep 2; }
shot 01-home
$ADB shell uiautomator dump /sdcard/ui.xml; $ADB pull /sdcard/ui.xml $OUT/ui01.xml
$ADB shell input swipe 540 1800 540 900 400; sleep 2; shot 02-home-scrolled
$ADB shell input swipe 540 900 540 1800 400; sleep 2
tap 778 472; shot 03-music; tap 300 472 2
tap 950 344; shot 04-premium; back
tap 992 212; shot 05-settings; back
tap 335 344; shot 06-themes; back
tap 130 344; shot 07-timer; back
tap 540 344; shot 08-translator; back
tap 500 1750; shot 09-editor
$ADB shell uiautomator dump /sdcard/ui2.xml; $ADB pull /sdcard/ui2.xml $OUT/ui09.xml
back
tap 963 1659; shot 10-new-writing; back
timeout 30 $ADB logcat -d -t 300 > $OUT/logcat.txt
cd $GITHUB_WORKSPACE
git config user.name "ci"; git config user.email "ci@example.com"
git checkout --orphan shots-out; git rm -rf . >/dev/null 2>&1
cp $OUT/* . ; git add -A; git commit -qm shots; git push -f origin shots-out
