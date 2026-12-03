#!/bin/bash
set +e
mkdir -p /tmp/fossout
cp app/build/outputs/apk/foss/debug/*.apk /tmp/fossout/lampo-note-foss.apk
sha256sum /tmp/fossout/lampo-note-foss.apk > /tmp/fossout/sha256.txt
unzip -l /tmp/fossout/lampo-note-foss.apk | grep -ci "gms\|billing\|ads" > /tmp/fossout/gms-class-hits.txt
unzip -p /tmp/fossout/lampo-note-foss.apk AndroidManifest.xml | strings | grep -ci "gms\|vending.BILLING" >> /tmp/fossout/gms-class-hits.txt
cd "$GITHUB_WORKSPACE"
git config user.name ci; git config user.email ci@example.com
git checkout --orphan foss-out; git rm -rf . >/dev/null 2>&1
cp /tmp/fossout/* .; git add -A; git commit -qm foss-apk
git push -f origin foss-out
