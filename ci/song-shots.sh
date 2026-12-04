#!/bin/bash
# Entry point the Song Screen Shots workflow runs.
# 1) Unit tests for the monetization config run first; the result is written to
#    /tmp/shots/unit-test.log and published with the tour evidence.
# 2) The tour itself lives in ci/shots.sh (emulator, play debug APK, tour.log
#    including the ICON-PROOF lines).
mkdir -p /tmp/shots-ut
( ./gradlew testPlayDebugUnitTest --tests 'com.example.monetization.MonetizationSystemTest' --stacktrace > /tmp/shots-ut/unit-test.log 2>&1
  echo "UNIT-TEST exit=$?" >> /tmp/shots-ut/unit-test.log ) 
export UNIT_TEST_LOG=/tmp/shots-ut/unit-test.log
exec bash "$(dirname "$0")/shots.sh"
