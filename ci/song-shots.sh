#!/bin/bash
# Entry point the Song Screen Shots workflow runs. The tour itself lives in
# ci/shots.sh, which boots the emulator, installs the play debug APK and writes
# /tmp/shots/tour.log (including the ICON-PROOF lines).
#
# The unit tests run here first, because no workflow in this repo ran them.
# ci/ENABLE_TEST_ONLY stops after the tests so a run can check them without
# paying for the emulator tour, and makes the job fail when they fail.
set -u
mkdir -p /tmp/shots
./gradlew testPlayDebugUnitTest --tests com.example.monetization.MonetizationSystemTest --stacktrace > /tmp/shots/unit-test.log 2>&1
status=$?
echo "UNIT-TEST exit=$status" >> /tmp/shots/tour.log
grep -E 'FAILED|tests completed|BUILD ' /tmp/shots/unit-test.log | tail -5 >> /tmp/shots/tour.log
if [ -f ci/ENABLE_TEST_ONLY ]; then
  exit $status
fi
exec bash "$(dirname "$0")/shots.sh"
