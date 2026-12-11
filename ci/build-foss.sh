#!/usr/bin/env bash
# Builds the no-ads (foss) release APK on the runner and drops it where the
# workflow's artifact upload picks it up. Signing happens outside CI, with the
# same key as the play build, so both downloads carry one signature.
set -e
set -x

SHOTS=/tmp/shots
mkdir -p "$SHOTS"
chmod +x ./gradlew
./gradlew assembleFossRelease --stacktrace
ls -l app/build/outputs/apk/foss/release/
cp app/build/outputs/apk/foss/release/*.apk "$SHOTS/foss-unsigned.apk"
ls -l "$SHOTS"
sha256sum "$SHOTS/foss-unsigned.apk"
echo "== version"
"$ANDROID_HOME/build-tools/35.0.0/aapt2" dump badging "$SHOTS/foss-unsigned.apk" 2>/dev/null | head -3 || echo "no aapt2"
