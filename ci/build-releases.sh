#!/usr/bin/env bash
# Builds both release APKs (play and foss) on the runner and drops them where
# the workflow's artifact upload picks them up. Signing happens outside CI with
# the release key, so both downloads carry one signature.
set -e
set -x
SHOTS=/tmp/shots
mkdir -p "$SHOTS"
chmod +x ./gradlew
./gradlew assemblePlayRelease assembleFossRelease --stacktrace
cp app/build/outputs/apk/play/release/*.apk "$SHOTS/play-unsigned.apk"
cp app/build/outputs/apk/foss/release/*.apk "$SHOTS/foss-unsigned.apk"
ls -l "$SHOTS"
sha256sum "$SHOTS"/*.apk
for f in "$SHOTS/play-unsigned.apk" "$SHOTS/foss-unsigned.apk"; do
  echo "== $f"
  "$ANDROID_HOME/build-tools/35.0.0/aapt2" dump badging "$f" 2>/dev/null | head -1 || echo "no aapt2"
done
