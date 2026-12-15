#!/bin/bash

# Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
# This file is part of Lampo Note (لامبو نوت), proprietary software.
# Copying, modification or distribution without written permission is prohibited.
# See the LICENSE file in the repository root. Contact: omegasong9@gmail.com

set +e
mkdir -p /tmp/fossout
cp app/build/outputs/apk/foss/debug/*.apk /tmp/fossout/lampo-note-foss.apk
sha256sum /tmp/fossout/lampo-note-foss.apk > /tmp/fossout/sha256.txt
unzip -l /tmp/fossout/lampo-note-foss.apk | grep -ci "gms\|billing\|ads" > /tmp/fossout/gms-class-hits.txt
unzip -p /tmp/fossout/lampo-note-foss.apk AndroidManifest.xml | strings | grep -ci "gms\|vending.BILLING" >> /tmp/fossout/gms-class-hits.txt
cd "$GITHUB_WORKSPACE"
git config user.name ci; git config user.email ci@example.com
# Build the orphan commit with plumbing instead of a checkout: checking out an
# orphan branch wipes the working tree, and the tour (which runs after this
# step) needs ci/ to still be there.
: > /tmp/foss-entries.txt
for f in /tmp/fossout/*; do
  [ -f "$f" ] || continue
  H=$(git hash-object -w "$f") || continue
  printf '100644 blob %s\t%s\n' "$H" "$(basename "$f")" >> /tmp/foss-entries.txt
done
TREE=$(git mktree < /tmp/foss-entries.txt) || exit 0
COMMIT=$(git commit-tree "$TREE" -m "foss-apk") || exit 0
git push -f origin "$COMMIT:refs/heads/foss-out"
