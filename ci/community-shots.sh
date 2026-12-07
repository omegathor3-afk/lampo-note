#!/bin/bash
# Community screens with assertions: every step reads the screen back and
# refuses to move on (and fails the run) unless the expected marker is there.
# Needs ADB, OUT and PKG in the environment; the caller sets them up.
set -u
: "${ADB:?}"; : "${OUT:?}"; : "${PKG:?}"
LOG=$OUT/tour.log
FAILED=0

say() { echo "$*" >> $LOG; }
fail() { say "ASSERT-FAIL $*"; FAILED=1; }

dump() {
  rm -f /tmp/ui.xml
  for i in 1 2 3; do
    timeout 25 $ADB shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
    $ADB pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1
    [ -s /tmp/ui.xml ] && return 0
    sleep 2
  done
  return 1
}

# on_screen <needle> : true when the current dump mentions the needle
on_screen() {
  dump || return 1
  grep -q -- "$1" /tmp/ui.xml
}

shot() { $ADB exec-out screencap -p > $OUT/$1.png; say "SHOT $1"; }

# coords <id-or-text> : centre of the smallest matching node, or empty
coords() {
  dump || { echo ""; return; }
  python3 - "$1" <<'PY'
import sys, re, xml.etree.ElementTree as ET
needle = sys.argv[1]
try:
    root = ET.parse('/tmp/ui.xml').getroot()
except Exception:
    print(''); raise SystemExit
best = None
for node in root.iter('node'):
    rid = node.get('resource-id') or ''
    desc = node.get('content-desc') or ''
    txt = node.get('text') or ''
    if needle.endswith('*'):
        hit = rid.startswith(needle[:-1])
    else:
        hit = (rid == needle) or rid.endswith(needle) or (needle in desc) or (needle in txt)
    if hit:
        b = [int(x) for x in re.findall(r'\d+', node.get('bounds', '[0,0][0,0]'))]
        area = max(0, b[2]-b[0]) * max(0, b[3]-b[1])
        if area > 0 and (best is None or area < best[0]):
            best = (area, (b[0]+b[2])//2, (b[1]+b[3])//2)
print(best[1] if best else '', best[2] if best else '')
PY
}

# tap <id-or-text> <label> : taps and says whether it found the target
tap() {
  local needle="$1" label="$2"
  local xy; xy=$(coords "$needle")
  local x=${xy%% *} y=${xy##* }
  if [ -z "$x" ] || [ -z "$y" ]; then say "MISS $label ($needle)"; return 1; fi
  say "TAP $label -> $x $y"
  $ADB shell input tap "$x" "$y"
  sleep 3
  return 0
}

# need <needle> <what> : the screen must show this before we go on
need() {
  local needle="$1" what="$2" i
  for i in 1 2 3 4 5 6; do
    on_screen "$needle" && { say "OK $what"; return 0; }
    sleep 2
  done
  fail "$what (expected '$needle')"
  return 1
}

# type_text <plain text> : types into the focused field one word at a time so the
# IME cannot drop characters, then reads the screen back to prove the field really
# holds the whole text. Retries once the field has been cleared.
type_text() {
  local plain="$1" i j w n
  local -a words; IFS=' ' read -r -a words <<< "$plain"
  n=${#words[@]}
  for i in 1 2 3; do
    for (( j=0; j<n; j++ )); do
      w="${words[$j]}"
      $ADB shell input text "$w"
      sleep 0.35
      if [ "$j" -lt "$((n-1))" ]; then $ADB shell input text "%s"; sleep 0.35; fi
    done
    sleep 2
    if dump && grep -q -- "$plain" /tmp/ui.xml; then say "OK typed '$plain' (attempt $i)"; return 0; fi
    say "typed text incomplete (attempt $i)"
    for (( j=0; j<90; j++ )); do $ADB shell input keyevent 67; done
    sleep 1
  done
  fail "typing '$plain'"
  return 1
}

relaunch() {
  say "RELAUNCH app"
  $ADB shell am force-stop $PKG >/dev/null 2>&1; sleep 2
  $ADB shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $PKG/com.example.MainActivity >/dev/null 2>&1
  sleep 10
}

home() {
  local i
  for i in 1 2 3; do
    on_screen "Notes &amp; Lists" && return 0
    on_screen "Notes & Lists" && return 0
    relaunch
    on_screen "Choose your language" && { tap "English" "english"; sleep 5; tap "Skip" "skip"; sleep 5; }
  done
  fail "home screen (tab strip not found)"
  return 1
}

open_community() {
  local i
  for i in 1 2 3; do
    home || return 1
    tap "tab_community" "community tab" || tap "Community" "community tab by label" || tap "المجتمع" "community tab by label ar"
    if need "community_search" "community screen"; then return 0; fi
    relaunch
  done
  return 1
}

# --- 1. community feed -------------------------------------------------------
open_community || { say "STOP: community tab unreachable"; exit 1; }
sleep 3
shot 50_community_feed
need "Search posts" "feed text" || true
if on_screen "زجاج البحر" && on_screen "The lamp kept burning"; then
  say "OK english feed shows an arabic post and an english post"
else
  fail "arabic and english posts in the same english feed"
fi

# --- 2. post detail ----------------------------------------------------------
# The detail sheet is a ModalBottomSheet: Compose testTags are not exposed there,
# so this part is driven by the words on screen.
tap_at() { say "TAP at $1 $2"; $ADB shell input tap "$1" "$2"; sleep 4; }
opened=0
for attempt in 1 2 3; do
  if ! on_screen "Search posts"; then open_community || { say "community unreachable on attempt $attempt"; continue; }; fi
  case $attempt in
    1) xy=$(coords "community_post_*") ;;
    2) xy=$(coords "community_comment_*") ;;
    3) xy=$(coords "by Lampo writer") ;;
  esac
  if [ -z "${xy// /}" ]; then say "no target for attempt $attempt"; continue; fi
  tap_at ${xy%% *} ${xy##* }
  if on_screen "Write a comment"; then opened=1; say "OK post detail sheet (attempt $attempt)"; break; fi
  say "post detail not open after attempt $attempt"
done
if [ "$opened" = 0 ]; then
  fail "post detail sheet"
  shot 51_post_detail_failed
else
  shot 51_post_detail
  if tap "Write a comment" "comment field"; then
    type_text "This made me smell the sea."
    shot 52_comment_typed
    if tap "Send" "send"; then
      sleep 5
      shot 53_comment_sent
      need "smell the sea" "comment visible on the post" || true
    else
      fail "send button"
    fi
  else
    fail "comment field"
  fi
  if tap "Report" "report"; then
    sleep 3
    shot 54_report_dialog
    dump && cp /tmp/ui.xml $OUT/ui-report-dialog.xml 2>/dev/null
    if on_screen "Report"; then say "OK report dialog"; else fail "report dialog"; fi
    $ADB shell input keyevent 4; sleep 2
  else
    fail "report button"
  fi
fi

# --- 5. Arabic ---------------------------------------------------------------
if home; then
  if tap "btn_more" "more menu"; then
    if need "Select App Language" "settings sheet"; then
      tap "Select App Language" "language row"
      if need "العربية" "language list"; then
        tap "العربية" "arabic"
        sleep 6
        if need "tab_community" "home in arabic"; then
          shot 55_home_arabic
          if tap "tab_community" "community tab ar"; then
            sleep 4
            if need "community_search" "community in arabic"; then
              shot 56_community_arabic
              if on_screen "زجاج البحر" && on_screen "The lamp kept burning"; then
                say "OK arabic and english posts in one feed"
              else
                fail "arabic and english posts visible in the same arabic feed"
              fi
            else
              shot 56_community_arabic_failed
            fi
          fi
        fi
      fi
    fi
  else
    fail "more menu button"
  fi
fi

say "ASSERT-RESULT failed=$FAILED"
exit $FAILED
