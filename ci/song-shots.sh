#!/bin/bash

# Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
# This file is part of Lampo Note (لامبو نوت), proprietary software.
# Copying, modification or distribution without written permission is prohibited.
# See the LICENSE file in the repository root. Contact: omegasong9@gmail.com

# Entry point the Song Screen Shots workflow runs. The tour itself lives in
# ci/shots.sh, which boots the emulator, installs the play debug APK and writes
# /tmp/shots/tour.log (including the ICON-PROOF lines).
#
# The unit tests run here first, because no workflow in this repo ran them.
# A failing test fails the job and skips the tour, so a green run means the
# tests passed and the screenshots were taken.
# ci/ENABLE_TEST_ONLY stops after the tests, for a run that only needs them.
set -u
mkdir -p /tmp/shots
./gradlew testPlayDebugUnitTest --tests com.example.monetization.MonetizationSystemTest --stacktrace > /tmp/shots/unit-test.log 2>&1
status=$?
echo "UNIT-TEST exit=$status" >> /tmp/shots/tour.log
grep -E 'FAILED|tests completed|BUILD ' /tmp/shots/unit-test.log | tail -5 >> /tmp/shots/tour.log
if [ "$status" -ne 0 ]; then
  echo "UNIT-TEST failed; tour skipped" >> /tmp/shots/tour.log
  exit "$status"
fi
if [ -f ci/ENABLE_TEST_ONLY ]; then
  exit 0
fi
# ci/ENABLE_HOME_SHOTS switches the tour to the home-screen evidence run.
if [ -f ci/ENABLE_HOME_SHOTS ]; then
  exec bash "$(dirname "$0")/home-shots.sh"
fi
if [ -f ci/ENABLE_FIRSTRUN_SHOTS ]; then
  exec bash "$(dirname "$0")/firstrun-shots.sh"
fi
exec bash "$(dirname "$0")/shots.sh"
