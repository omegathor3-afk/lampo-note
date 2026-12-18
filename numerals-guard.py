#!/usr/bin/env python3
"""حارس الأرقام: أي نص عربي بيوصل للمستخدم وفيه رقم لاتيني (0-9) = البناء يفشل.

السبب: الأرقام كانت بتتصلّح مكان مكان، وكل مرة كان بيطلع مكان جديد.
الحارس بيمشي على:
  1. ملفات النصوص العربية (AppStringsAr.kt و res/values-ar/strings.xml)
  2. أي HTML/JS جوه الـWebView تحت app/src/main/assets
"""
import re, sys, pathlib

ROOT = pathlib.Path('.')
ARABIC = re.compile(r'[\u0600-\u06FF]')
DIGIT = re.compile(r'[0-9]')
hits = []

def scan_strings_file(p):
    text = p.read_text(encoding='utf-8', errors='ignore')
    for m in re.finditer(r'=\s*"((?:[^"\\]|\\.)*)"', text):
        s = m.group(1)
        s = re.sub(r'\\u[0-9A-Fa-f]{4}', '', s)   # \u200E ونحوه مش أرقام
        # استثناءات مقصودة: إيميلات/روابط، وحدات تقنية بتتكتب لاتيني زي 2D و dB
        if any(k in s for k in ('@', 'http', '2D', 'dB')):
            continue
        if not (ARABIC.search(s) and (DIGIT.search(s) or '$' in s)):
            continue
        # متلفّة أصلاً؟ digits(...) أو ".arabicDigits()" بعد النص
        line_start = text.rfind('\n', 0, m.start()) + 1
        before = text[line_start:m.start()]
        after = text[m.end():m.end() + 80]
        if re.search(r'(digits|arabicDigits)\(\s*$', before) or '.arabicDigits()' in after:
            continue
        line = text[:m.start()].count('\n') + 1
        hits.append((str(p), line, s.strip()[:80]))

def scan_web(p):
    text = p.read_text(encoding='utf-8', errors='ignore')
    for m in re.finditer(r'>([^<>{}]*[\u0600-\u06FF][^<>{}]*)<', text):
        s = m.group(1)
        if DIGIT.search(s):
            line = text[:m.start()].count('\n') + 1
            hits.append((str(p), line, s.strip()[:80]))

for p in ROOT.glob('app/src/main/java/**/i18n/AppStringsAr.kt'):
    scan_strings_file(p)
for p in ROOT.glob('app/src/main/res/values-ar/strings.xml'):
    scan_strings_file(p)
for p in list(ROOT.glob('app/src/main/assets/**/*.html')) + list(ROOT.glob('app/src/main/assets/**/*.js')):
    scan_web(p)

if hits:
    print('NUMERALS-GUARD FAIL: %d نص عربي فيه رقم لاتيني' % len(hits))
    for f, ln, s in hits[:40]:
        print('  %s:%d  %s' % (f, ln, s))
    sys.exit(1)
print('NUMERALS-GUARD OK')
