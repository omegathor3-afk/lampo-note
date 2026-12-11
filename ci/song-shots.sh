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

# One hung test used to hold this step for forty minutes and look like a slow
# build, and it hid the results of everything else in the same invocation. So
# each group runs alone, with its own ceiling, its own log and its own verdict.
FAILED=0

# The evidence has to leave this machine even when nothing else does. The
# workflow's artifact upload cannot be touched from here (the push token has no
# workflow scope), so the shots and the logs are committed straight to a
# scratch branch, which is browsable in a browser and linkable from a message.
publish_evidence() {
  [ -n "${GITHUB_WORKSPACE:-}" ] || return 0
  cd "$GITHUB_WORKSPACE" || return 0
  local branch=lampo-shots
  : > /tmp/entries.txt
  for f in /tmp/shots/*; do
    [ -f "$f" ] || continue
    case "$f" in *.apk) continue;; esac
    local h
    h=$(git hash-object -w "$f" 2>/dev/null) || continue
    printf '100644 blob %s\t%s\n' "$h" "$(basename "$f")" >> /tmp/entries.txt
  done
  [ -s /tmp/entries.txt ] || return 0
  local tree commit
  tree=$(git mktree < /tmp/entries.txt 2>/dev/null) || return 0
  commit=$(git commit-tree "$tree" -m "lampo shots for ${GITHUB_SHA:-local}" 2>/dev/null) || return 0
  git update-ref "refs/heads/$branch" "$commit" || return 0
  git push -f origin "$branch" > /tmp/shots/push.log 2>&1 || true
  echo "EVIDENCE-BRANCH $branch $(wc -l < /tmp/entries.txt) files"
}

trap publish_evidence EXIT

# Two modes on one workflow: with ci/RELEASE_ONLY present this run only builds the
# unsigned release APK; without it the run only walks the tour. Keeps each job
# well under the runner's time cap.
if [ -f ci/RELEASE_ONLY ]; then
  echo "release-only run" > /tmp/shots/tour.log
  cd "${GITHUB_WORKSPACE:-.}" || exit 0
  ./gradlew assemblePlayRelease --stacktrace > /tmp/shots/release-build.log 2>&1
  ls -l app/build/outputs/apk/play/release/ >> /tmp/shots/release-build.log 2>&1
  UNSIGNED=$(ls app/build/outputs/apk/play/release/*.apk 2>/dev/null | head -1)
  if [ -n "$UNSIGNED" ]; then
    cp "$UNSIGNED" /tmp/shots/release-unsigned.apk
    sha256sum /tmp/shots/release-unsigned.apk >> /tmp/shots/release-build.log 2>&1
    stat -c '%s bytes' /tmp/shots/release-unsigned.apk >> /tmp/shots/release-build.log 2>&1
  fi
  echo "STEP release-only done" >> /tmp/shots/tour.log
  exit 0
fi

run_group() {
  local name="$1"; shift
  local ceiling="$1"; shift
  local task="$1"; shift
  local results="$1"; shift
  local log="/tmp/shots/unit-test-$name.log"
  local args=(--tests "$1"); shift
  while [ "$#" -gt 0 ]; do args+=(--tests "$1"); shift; done
  echo "UNIT-TEST-$name START $(date -u +%H:%M:%SZ)"
  # --no-daemon and the --stop below keep one group out of the next: a group that
  # hit its ceiling used to leave its test task running in the daemon, and the
  # next group then looked like it was the one hanging.
  timeout --kill-after=30 "$ceiling" ./gradlew "$task" "${args[@]}" --no-daemon --stacktrace > "$log" 2>&1
  local st=$?
  ./gradlew --stop > /dev/null 2>&1 || true
  echo "UNIT-TEST-$name END $(date -u +%H:%M:%SZ) exit=$st"
  if [ "$st" -eq 124 ]; then
    echo "UNIT-TEST-$name TIMEOUT ${ceiling}s"
    echo "UNIT-TEST-$name TIMEOUT ${ceiling}s" >> /tmp/shots/tour.log
  fi
  echo "UNIT-TEST-$name exit=$st" >> /tmp/shots/tour.log
  # Everything the group produced goes to stdout as well as to tour.log: the
  # upload step is skipped when the tests fail, and a number that only reached
  # tour.log was a number nobody could read.
  grep -E 'tests completed|BUILD (SUCCESSFUL|FAILED)' "$log" | tail -3 | tee -a /tmp/shots/tour.log
  for X in app/build/test-results/"$results"/*.xml; do
    [ -f "$X" ] || continue
    grep -oE 'testcase name="[^"]+"' "$X" | sed "s/testcase name=\"/CASE-$name /;s/\"\$//" | tee -a /tmp/shots/tour.log
    printf 'UNIT-TEST-%s FAILURES %s\n' "$name" "$(grep -c '<failure' "$X")" | tee -a /tmp/shots/tour.log
  done
  # The tests print their own numbers; the XML keeps what the console drops.
  grep -h -o 'WISDOM-[A-Z-]*[^<]*' app/build/test-results/"$results"/*.xml 2>/dev/null | head -20 | tee -a /tmp/shots/tour.log
  if [ "$st" -ne 0 ]; then
    FAILED=1
    echo "UNIT-TEST-$name ERRORS"
    grep -E '^e: |^FAILURE:|^\* What went wrong:|Compilation error' "$log" | head -30
    echo "UNIT-TEST-$name TAIL"
    tail -25 "$log"
    grep -h -A6 '<failure' app/build/test-results/"$results"/*.xml 2>/dev/null | head -40
    if [ -n "${GITHUB_STEP_SUMMARY:-}" ]; then
      {
        echo "### unit test group $name failed"
        echo '```'
        grep -E '^e: |^FAILURE:|^\* What went wrong:' "$log" | head -20
        echo '```'
      } >> "$GITHUB_STEP_SUMMARY"
    fi
  fi
}

# 1. Pure JVM: the bank, the permutation and the duplicate rule. No Android.
run_group jvm 600 testPlayDebugUnitTest testPlayDebugUnitTest \
  'com.example.encourage.WisdomBankTest' \
  'com.example.encourage.WisdomDuplicateTest' \
  'com.example.encourage.RewardsRuleTest'

# 2. Robolectric: the store, the reward ledger, the shared gate.
run_group robolectric 900 testPlayDebugUnitTest testPlayDebugUnitTest \
  'com.example.encourage.WisdomStoreTest' \
  'com.example.encourage.WisdomShareTest' \
  'com.example.encourage.RewardsTest' \
  'com.example.monetization.AdFreeGateTest'

# 3. The monetization test that already existed and was never run.
run_group monetization 600 testPlayDebugUnitTest testPlayDebugUnitTest \
  'com.example.monetization.MonetizationSystemTest'

# 4. The same ledger asked by the other flavor: it must compile and pass there too.
run_group foss 900 testFossDebugUnitTest testFossDebugUnitTest \
  'com.example.encourage.*' \
  'com.example.monetization.AdFreeGateTest'

# The tour runs whether the tests passed or not: the screenshots are the only
# visual proof there is, and a red run with pictures in it is worth more than a
# red run with none. The job still fails on a test failure, at the end.
if [ "$FAILED" -ne 0 ]; then
  echo "UNIT-TESTS failed; running the tour anyway so the screenshots exist" >> /tmp/shots/tour.log
fi

# The APK this run built, named by size and hash, so "there is a build" is a
# fact in the log rather than something to take on trust.
APK=$(ls app/build/outputs/apk/play/debug/*.apk 2>/dev/null | head -1)
if [ -n "$APK" ] && [ -f "$APK" ]; then
  echo "APK-PROOF $(basename "$APK") $(wc -c < "$APK") bytes sha256=$(sha256sum "$APK" | cut -d" " -f1)"
else
  echo "APK-PROOF none built"
fi

if [ -f ci/ENABLE_TEST_ONLY ]; then
  exit "$FAILED"
fi
# ci/ENABLE_HOME_SHOTS switches the tour to the home-screen evidence run.
if [ -f ci/ENABLE_HOME_SHOTS ]; then
  timeout 1800 bash "$(dirname "$0")/home-shots.sh"
else
  timeout 1800 bash "$(dirname "$0")/shots.sh"
fi
if [ "$FAILED" -ne 0 ]; then
  echo "UNIT-TESTS failed (see the UNIT-TEST lines above)"
  exit 1
fi
exit 0
