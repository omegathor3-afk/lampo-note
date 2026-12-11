#!/usr/bin/env bash
# On this branch the emulator job is used for the Lampo Note device proof.
# ci/ENABLE_RELEASE_PROOF switches it to the published-APK proof.
# The song tour itself lives in the original script, kept out of this branch.
if [ -f ci/ENABLE_RELEASE_PROOF ]; then
  exec bash ci/release-proof.sh
fi
exec bash ci/lampo-shots.sh
