#!/bin/bash
# Lampo Note: screenshots with real content in them (a list of notes, an editor holding Arabic
# text, and the achievement cabinet). Runs on the emulator started by the workflow.
set +e
PKG=com.lampo.note
OUT=/tmp/shots; mkdir -p "$OUT"
LOG="$OUT/real.log"
exec 3>&1
exec > "$LOG" 2>&1
say(){ echo "$@" >&3; echo "$@"; }
tadb(){ timeout 90 adb "$@"; }
shot(){ tadb exec-out screencap -p > "$OUT/$1.png" 2>/dev/null
  [ "$(stat -c%s "$OUT/$1.png" 2>/dev/null || echo 0)" -lt 5000 ] && { sleep 2; tadb exec-out screencap -p > "$OUT/$1.png" 2>/dev/null; }
  say "SHOT $1 bytes=$(stat -c%s "$OUT/$1.png" 2>/dev/null||echo 0)"; }
dump(){ rm -f /tmp/ui.xml; for i in 1 2 3; do tadb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; tadb pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1; [ -s /tmp/ui.xml ] && return 0; sleep 2; done; }
tapText(){ dump
  local c; c=$(python3 - "$1" <<'PY'
import sys,re
n=sys.argv[1].lower(); s=open('/tmp/ui.xml',encoding='utf-8',errors='ignore').read()
for m in re.finditer(r'text="([^"]*)"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',s):
    if n in m.group(1).lower():
        x1,y1,x2,y2=map(int,m.groups()[1:]); print((x1+x2)//2,(y1+y2)//2); break
PY
)
  if [ -z "$c" ]; then say "MISS $1"; return 1; fi
  say "TAP $1 -> $c"; tadb shell input tap $c; sleep ${2:-3}; }

tadb wait-for-device
for i in $(seq 1 60); do [ "$(tadb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ] && break; sleep 4; done
APK=$(ls app/build/outputs/apk/foss/debug/*.apk 2>/dev/null | head -1)
say "APK=$APK bytes=$(stat -c%s "$APK" 2>/dev/null)"
tadb uninstall $PKG >/dev/null 2>&1
tadb install -r "$APK" > "$OUT/install.txt" 2>&1
say "INSTALL $(tr '\n' ' ' < "$OUT/install.txt" | tail -c 140)"
tadb shell pm grant $PKG android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
tadb shell monkey -p $PKG -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1
sleep 12
tapText "العربية" 6
tapText "يلا" 4 || tapText "ابدأ" 4 || tapText "تخطي" 4
tapText "تخطي" 4
shot real-00-after-onboarding
tadb shell am force-stop $PKG; sleep 3

# الملاحظات بتتحقن في قاعدة البيانات مباشرة: لوحة المفاتيح في adb مش بتبعت عربي
DB=databases/space_ocean_notes.db
# لازم نسحب كمان ملف الـWAL، وإلا الداتا الحقيقية تفضل على الجهاز والملف يبان فاضي
for f in "$DB" "$DB-wal" "$DB-shm"; do
  tadb exec-out run-as $PKG cat "$f" > "/tmp/$(basename $f)" 2>/dev/null
done
cp "/tmp/space_ocean_notes.db" /tmp/seed.db 2>/dev/null
cp "/tmp/space_ocean_notes.db-wal" /tmp/seed.db-wal 2>/dev/null
say "DB bytes=$(stat -c%s /tmp/seed.db 2>/dev/null || echo 0) WAL=$(stat -c%s /tmp/seed.db-wal 2>/dev/null || echo 0)"
python3 -c "
import sqlite3
c=sqlite3.connect('/tmp/seed.db')
print('TABLES',[r[0] for r in c.execute(\"select name from sqlite_master where type='table'\")])
"
python3 - <<'PY'
import sqlite3,time
con=sqlite3.connect('/tmp/seed.db'); cur=con.cursor()
now=int(time.time()*1000)
rows=[("قائمة مشتريات الأسبوع","حليب، بيض، عيش بلدي، جبنة رومي، شاي، سكر، لمون"),
      ("أفكار لفيديو الأحد","١. ليه القمر بيبعد ٣٫٨ سم كل سنة\n٢. الشمعة على القمر\n٣. أعمق نقطة في المحيط"),
      ("ملاحظات اجتماع العملاء","اتفقنا على تسليم النسخة الأولى قبل آخر الشهر. محتاجين مراجعة الأسعار."),
      ("خطة الشهر الجاي","٣ فيديوهات + تحديث التطبيق + رد على التعليقات كل يوم"),
      ("كلام عجبني من كتاب","اللي بيقيس، بيعرف. واللي بيخمّن، بيعيد الشغل تاني."),
      ("تذاكر السفر — إسكندرية","قطر الساعة ٧ الصبح، الرجوع يوم الحد بعد الضهر"),
      ("أهدافي للسنة الجديدة","أكتب كل يوم. أنشر كل أسبوع. أتعلم حاجة جديدة كل شهر.")]
cur.execute("PRAGMA table_info(notes)")
cols=[r[1] for r in cur.fetchall()]
say_cols=cols
for i,(t,c) in enumerate(rows):
    ts=now-(len(rows)-i)*3600_000
    cur.execute("INSERT INTO notes(title,content,listId,isLocked,createdAt,updatedAt,readingProgress,mood,pageThemeId,stickersJson,pageAppearanceJson,writingType,hasChapters,chaptersJson,writingMetadataJson,tagsJson) VALUES(?,?,1,0,?,?,0,'Deep Calm','classic','[]','{}','NOTE',0,'[]','{}','[]')",(t,c,ts,ts))
con.commit(); con.close()
print('SEEDED',len(rows))
PY
say "SEED $(python3 -c "import sqlite3;print(sqlite3.connect('/tmp/seed.db').execute('select count(*) from notes').fetchone()[0])")"
tadb shell "run-as $PKG sh -c 'rm -f databases/space_ocean_notes.db-wal databases/space_ocean_notes.db-shm'" >/dev/null 2>&1
SEEDN=$(python3 -c "
import sqlite3
print(sqlite3.connect('/tmp/seed.db').execute('select count(*) from notes').fetchone()[0])
" 2>/dev/null)
say "VERIFY-ON-HOST $SEEDN"
# صفر ملاحظة = فشل، مش لقطة
[ "$SEEDN" = "7" ] || { say "FAIL seed=$SEEDN — مش هصوّر قائمة فاضية"; exit 1; }
tadb shell "run-as $PKG sh -c 'cat > $DB'" < /tmp/seed.db
say "PUSHED db"

tadb shell monkey -p $PKG -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1
sleep 14
shot real-01-notes-list
if dump; then grep -q 'الكل (0)' /tmp/ui.xml && { say "FAIL list shows 0 notes"; exit 1; }; fi
say "TEXTS1 $(dump; tr '<' '\n' < /tmp/ui.xml | grep -o 'text="[^"]\+"' | head -12 | tr '\n' '|')"
# أول كارت ملاحظة في القائمة (إحداثيات من لقطة حقيقية على 1080x2400)
tadb shell input tap 540 1200 </dev/null; say "TAP first note card"; sleep 6
shot real-02-editor
say "TEXTS2 $(dump; tr '<' '\n' < /tmp/ui.xml | grep -o 'text="[^"]\+' | head -8 | tr '\n' '|')"
tadb shell input keyevent 4; sleep 3
tadb shell input keyevent 4; sleep 4
# كارت خزانة الإنجازات فوق القائمة
tadb shell input tap 540 826 </dev/null; say "TAP cabinet card"; sleep 7
say "TEXTS3 $(dump; tr '<' '\n' < /tmp/ui.xml | grep -o 'text="[^"]\+' | head -8 | tr '\n' '|')"
shot real-03-cabinet
say "TEXTS3 $(dump; tr '<' '\n' < /tmp/ui.xml | grep -o 'text="[^"]\+"' | head -12 | tr '\n' '|')"
say "REAL DONE"
