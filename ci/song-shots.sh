#!/usr/bin/env bash
# On this branch the emulator job is used for Lampo Note work.
# ci/ENABLE_FOSS_BUILD builds the no-ads release APK and uploads it.
# ci/ENABLE_RELEASE_PROOF installs the published APK and photographs it.
# The song tour itself lives in the original script, kept out of this branch.
if [ -f ci/ENABLE_UPDATE_122_PROOF ]; then
  exec bash ci/update-122-proof.sh
fi
if [ -f ci/ENABLE_RELEASES_BUILD ]; then
  exec bash ci/build-releases.sh
fi
if [ -f ci/ENABLE_FOSS_BUILD ]; then
  exec bash ci/build-foss.sh
fi
if [ -f ci/ENABLE_BROWSER_PROOF ]; then
  exec bash ci/update-browser-proof.sh
fi
if [ -f ci/ENABLE_INSTALL_PROOF_ALLOWED ]; then
  exec bash ci/update-install-proof.sh
fi
if [ -f ci/ENABLE_INSTALL_PROOF ]; then
  exec bash ci/update-install-proof.sh
fi
if [ -f ci/ENABLE_UPDATE_PROOF ]; then
  exec bash ci/update-bar-proof.sh
fi
if [ -f ci/ENABLE_RELEASE_PROOF ]; then
  exec bash ci/release-proof.sh
fi
exec bash ci/lampo-shots.sh
