#!/bin/bash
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
# The runner is shared and a hung test holds it for an hour, so the step has a
# ceiling of its own: 40 minutes, then the log tail says what was still running.
timeout 2400 ./gradlew testPlayDebugUnitTest \
  --tests 'com.example.monetization.MonetizationSystemTest' \
  --tests 'com.example.encourage.*' \
  --stacktrace > /tmp/shots/unit-test.log 2>&1
status=$?
if [ "$status" -eq 124 ]; then
  echo "UNIT-TEST-TIMEOUT 2400s"
fi
echo "UNIT-TEST exit=$status" >> /tmp/shots/tour.log
grep -E 'FAILED|tests completed|BUILD ' /tmp/shots/unit-test.log | tail -5 >> /tmp/shots/tour.log
# The tests report their own numbers; the XML keeps what the console drops.
for X in app/build/test-results/testPlayDebugUnitTest/*.xml; do
  [ -f "$X" ] || continue
  grep -oE 'testcase name="[^"]+"' "$X" | sed 's/testcase name="/UNIT-TEST-CASE /;s/"$//' >> /tmp/shots/tour.log
  printf 'UNIT-TEST-FAILURES %s\n' "$(grep -c '<failure' "$X")" >> /tmp/shots/tour.log
done
grep -h -o 'WISDOM-CAPACITY [0-9]*' app/build/test-results/testPlayDebugUnitTest/*.xml 2>/dev/null | head -1 >> /tmp/shots/tour.log
if [ "$status" -ne 0 ]; then
  # The tail is stack trace when the test sources do not compile, so print the
  # compiler and gradle verdict lines first: an e: line is the actual error.
  echo "UNIT-TEST-ERRORS"
  grep -E '^e: |^FAILURE:|^\* What went wrong:|Compilation error' /tmp/shots/unit-test.log | head -40
  if [ -n "${GITHUB_STEP_SUMMARY:-}" ]; then
    {
      echo '### unit test failure'
      echo '```'
      grep -E '^e: |^FAILURE:|^\* What went wrong:' /tmp/shots/unit-test.log | head -40
      echo '```'
    } >> "$GITHUB_STEP_SUMMARY"
  fi
  echo "UNIT-TEST-TAIL"
  tail -40 /tmp/shots/unit-test.log
  grep -h -A6 '<failure' app/build/test-results/testPlayDebugUnitTest/*.xml 2>/dev/null | head -60
  echo "UNIT-TEST failed; tour skipped" >> /tmp/shots/tour.log
  exit "$status"
fi
# The reward ledger and the ad-free gate live in main and are asked by both
# flavors, so the foss build runs the same tests rather than trusting the play one.
timeout 2400 ./gradlew testFossDebugUnitTest \
  --tests 'com.example.encourage.*' \
  --tests 'com.example.monetization.AdFreeGateTest' \
  --stacktrace > /tmp/shots/unit-test-foss.log 2>&1
fossStatus=$?
echo "UNIT-TEST-FOSS exit=$fossStatus" >> /tmp/shots/tour.log
grep -E 'FAILED|tests completed|BUILD ' /tmp/shots/unit-test-foss.log | tail -5 >> /tmp/shots/tour.log
for X in app/build/test-results/testFossDebugUnitTest/*.xml; do
  [ -f "$X" ] || continue
  grep -oE 'testcase name="[^"]+"' "$X" | sed 's/testcase name="/FOSS-TEST-CASE /;s/"$//' >> /tmp/shots/tour.log
  printf 'FOSS-TEST-FAILURES %s\n' "$(grep -c '<failure' "$X")" >> /tmp/shots/tour.log
done
if [ "$fossStatus" -ne 0 ]; then
  echo "UNIT-TEST-FOSS-ERRORS"
  grep -E '^e: |^FAILURE:|^\* What went wrong:' /tmp/shots/unit-test-foss.log | head -40
  tail -40 /tmp/shots/unit-test-foss.log
  echo "foss unit tests failed" >> /tmp/shots/tour.log
  exit "$fossStatus"
fi

if [ -f ci/ENABLE_TEST_ONLY ]; then
  exit 0
fi
# ci/ENABLE_HOME_SHOTS switches the tour to the home-screen evidence run.
if [ -f ci/ENABLE_HOME_SHOTS ]; then
  exec bash "$(dirname "$0")/home-shots.sh"
fi
exec bash "$(dirname "$0")/shots.sh"
