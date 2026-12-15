# Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
# This file is part of Lampo Note (لامبو نوت), proprietary software.
# Copying, modification or distribution without written permission is prohibited.
# See the LICENSE file in the repository root. Contact: omegasong9@gmail.com

import subprocess, re, time, json, os, random, hashlib, sys, signal
import xml.etree.ElementTree as ET
ADB = os.environ['ANDROID_HOME'] + '/platform-tools/adb'
PKG = 'com.aistudio.spaceocean.rvmpxq'
OUT = os.environ.get('OUT', '/tmp/shots')
random.seed(int(os.environ.get('SEED','7')))
SHARD_INDEX = int(os.environ.get('SHARD_INDEX', '0'))
SHARD_COUNT = max(1, int(os.environ.get('SHARD_COUNT', '1')))
results = []   # (path, status, detail)
t0 = time.time()

def sh(cmd, timeout=40):
    try:
        return subprocess.run([ADB] + cmd, capture_output=True, text=True, timeout=timeout).stdout
    except Exception as e:
        return ''

def log(msg):
    with open(OUT + '/sweep.log', 'a') as f:
        f.write(f'[{int(time.time()-t0)}s] {msg}\n')

STATE = None  # path to the resumable state file, set in main
LAST_TRIED = set()  # kept in sync by crawl so the summary can persist progress

def load_state():
    if STATE and os.path.exists(STATE):
        try:
            d = json.load(open(STATE))
            return d
        except Exception:
            return {}
    return {}

def save_state(tried, results):
    if not STATE:
        return
    try:
        json.dump({'tried': [list(k) for k in tried],
                   'results': results,
                   'saved_at': int(time.time())}, open(STATE, 'w'), ensure_ascii=False)
    except Exception as e:
        log(f'state save failed: {e}')

def dump():
    for _ in range(3):
        sh(['shell', 'uiautomator', 'dump', '/sdcard/w.xml'], 30)
        x = sh(['exec-out', 'cat', '/sdcard/w.xml'], 30)
        if '<hierarchy' in x:
            try:
                return ET.fromstring(x)
            except Exception:
                pass
        time.sleep(1)
    return None

def nodes(root):
    out = []
    if root is None:
        return out
    for n in root.iter('node'):
        b = [int(v) for v in re.findall(r'\d+', n.get('bounds', '0,0,0,0'))]
        if len(b) != 4 or b[2] <= b[0] or b[3] <= b[1]:
            continue
        out.append(dict(pkg=n.get('package', ''), rid=n.get('resource-id', ''), text=n.get('text', ''), desc=n.get('content-desc', ''),
                        cls=n.get('class', ''), click=n.get('clickable') == 'true',
                        scroll=n.get('scrollable') == 'true', edit='EditText' in n.get('class', ''),
                        b=b, cx=(b[0] + b[2]) // 2, cy=(b[1] + b[3]) // 2))
    return out

def crash_check():
    c = sh(['logcat', '-b', 'crash', '-d'], 30)
    anr = sh(['logcat', '-b', 'events', '-d', '-t', '200'], 30)
    res = None
    if 'FATAL EXCEPTION' in c:
        lines = c.splitlines()
        exc = next((l for l in lines if re.search(r'(Exception|Error)\b', l) and 'FATAL' not in l), '')
        frame = next((l for l in lines if 'at com.example' in l), '')
        res = (re.sub(r'^.*?E AndroidRuntime: ', '', exc).strip()[:220], re.sub(r'^.*?E AndroidRuntime: ', '', frame).strip()[:200])
    elif 'am_anr' in anr and PKG in anr:
        res = ('ANR', '')
    sh(['logcat', '-b', 'all', '-c'], 20)
    return res

def fg_ok():
    out = sh(['shell', 'dumpsys', 'window'], 30)
    m = re.search(r'mCurrentFocus=.*?\{[^ ]+ [^ ]+ ([^/ }]+)', out)
    return (m is None) or (m.group(1) == PKG)

def relaunch():
    sh(['shell', 'am', 'force-stop', PKG])
    sh(['shell', 'monkey', '-p', PKG, '-c', 'android.intent.category.LAUNCHER', '1'])
    time.sleep(9)

def tap(x, y): sh(['shell', 'input', 'tap', str(x), str(y)])
def back(): sh(['shell', 'input', 'keyevent', '4'])
def swipe(a, b, c, d, ms=300): sh(['shell', 'input', 'swipe', str(a), str(b), str(c), str(d), str(ms)])

def record(path, status, detail=''):
    results.append((path, status, detail))
    log(f'{status}: {path} {detail}')

def after(path, wait=2.0):
    time.sleep(wait)
    c = crash_check()
    if c:
        record(path, 'CRASH', f'{c[0]} @ {c[1]}')
        shot('crash-%d' % len(results))
        relaunch()
        return False
    if not fg_ok():
        back(); time.sleep(1)
        if not fg_ok():
            relaunch()
    record(path, 'pass')
    return True

def shot(name):
    with open(f'{OUT}/{name}.png', 'wb') as f:
        f.write(subprocess.run([ADB, 'exec-out', 'screencap', '-p'], capture_output=True, timeout=30).stdout)

def find(text, root=None, exact=False):
    root = root if root is not None else dump()
    t = text.lower()
    for n in nodes(root):
        for v in (n['text'], n['desc']):
            vv = v.lower()
            if (vv == t) if exact else (t in vv):
                return n
    return None

def tap_text(text, wait=2.0, exact=False):
    n = find(text, exact=exact)
    if not n:
        return False
    tap(n['cx'], n['cy']); time.sleep(wait)
    return True

def find_id(needle, root=None):
    root = root if root is not None else dump()
    for n in nodes(root):
        if needle in n['rid']:
            return n
    return None

def tap_id(needle, wait=2.0):
    n = find_id(needle)
    if not n:
        return False
    tap(n['cx'], n['cy']); time.sleep(wait)
    return True

# The tools sheet is reached by id: its button label is localized and the row scrolls.
TOOL_TABS = {
    'Themes': 'tab_tools_themes',
    'Paper': 'tab_tools_appearance',
    'Focus Sprint': 'tab_tools_focus',
    'Video Story': 'tab_tools_video',
    'Stickers': 'tab_tools_stickers',
    'Writing': 'tab_tools_writing',
    'AI Muse': 'tab_tools_ai',
    'Atmosphere': 'tab_tools_music',
    'Details': 'tab_tools_security',
    'Export': 'tab_tools_export',
}

def tab_y(root=None):
    n = find_id('tab_tools_', root)
    return n['cy'] if n else 1086

def tap_tab(name, wait=2.0):
    """Swipe the tab row until the tab id is reachable, then tap it."""
    rid = TOOL_TABS.get(name)
    if not rid:
        return tap_text(name, wait=wait)
    if tap_id(rid, wait=wait):
        return True
    y = tab_y()
    for a, b in ((1000, 120), (120, 1000)):
        for _ in range(5):
            swipe(a, y, b, y, 400); time.sleep(1)
            if tap_id(rid, wait=wait):
                return True
    return False

def ensure_tools_sheet():
    """The tools sheet can close underneath the sweep; re-open it when the tab row is gone."""
    if find_id('tab_tools_'):
        return True
    return tap_id('btn_writer_tools', wait=2.5)

def dismiss_gate():
    """If a premium unlock dialog is showing, decline it and report True."""
    if find('Watch an ad') or find('unlock this free'):
        tap_text('No thanks', wait=1.5)
        return True
    if find('supporter edition') or find('ad-supported build'):
        tap_text('OK', wait=1.5)
        return True
    return False

def step(path, text, wait=2.0, exact=False):
    """Tap text; record pass/crash/not found."""
    if not tap_text(text, wait=0.5, exact=exact):
        record(path, 'NOT-FOUND', f'no "{text}" on screen')
        return False
    return after(path, wait)

def type_text(s):
    sh(['shell', 'input', 'text', s.replace(' ', '%s')])

def set_note_text(s):
    n = next((x for x in nodes(dump()) if x['edit']), None)
    if not n:
        return False
    tap(n['cx'], n['cy']); time.sleep(0.8)
    sh(['shell', 'input', 'keycombination', '113', '29'])  # ctrl+A
    sh(['shell', 'input', 'keyevent', '67'])
    type_text(s); time.sleep(0.8)
    return True

def close_sheets():
    for _ in range(3):
        back(); time.sleep(0.8)

# ---------- scripted paths ----------
def scripted(mode):
    P = lambda s: f'[{mode}] {s}'
    relaunch()
    shot(f'{mode}-00-home')
    record(P('cold start to home'), 'pass' if crash_check() is None else 'CRASH')
    # open the demo note
    if not step(P('open note Video Demo'), 'Video Demo', 4):
        return
    shot(f'{mode}-01-note')
    # tools sheet and every tab
    if not tap_id('btn_writer_tools', wait=3):
        record(P('open Writer Tools sheet'), 'NOT-FOUND', 'no btn_writer_tools on screen')
        return
    after(P('open Writer Tools sheet'), 1.5)
    tabs = ['Themes', 'Paper', 'Focus Sprint', 'Video Story', 'Stickers', 'Writing', 'AI Muse', 'Atmosphere', 'Details', 'Export']
    for t in tabs:
        if tap_tab(t, wait=1.2):
            after(P(f'Writer Tools tab "{t}"'), 1.2)
        else:
            record(P(f'Writer Tools tab "{t}"'), 'NOT-FOUND')
    # themes
    for k in range(6):
        swipe(300, 1086, 900, 1086); time.sleep(0.3)
    for k in range(6):
        if tap_tab('Themes', wait=1.5):
            break
        ensure_tools_sheet()
        swipe(300, 1086, 900, 1086); time.sleep(0.4)
    themes = ['Classic', 'Old Book', 'Yellowed', 'Vintage Linen', 'Feminine', 'Romantic', 'Dark Book', 'Modern', 'Digital', 'Ruled', 'Diary', 'Fantasy', 'Royal', 'Minimal', 'Parchment', 'Manuscript', 'Cartoon', 'DarkWood', 'Fighting', 'Cinematic', 'Girl Magic', 'Comic']
    for th in themes:
        found = None
        for k in range(8):
            found = find(th)
            if found and found['cy'] < 2200:
                break
            found = None
            if k == 3:
                if ensure_tools_sheet():
                    tap_tab('Themes', wait=1.5)
            swipe(540, 1900, 540, 1300); time.sleep(0.6)
        if found:
            tap(found['cx'], found['cy']); time.sleep(1.2)
            if dismiss_gate():
                record(P(f'apply theme "{th}"'), 'pass', 'premium gate dialog shown and declined')
            else:
                after(P(f'apply theme "{th}"'), 1.0)
        else:
            record(P(f'apply theme "{th}"'), 'NOT-FOUND')
    # stickers: every category, insert one
    for k in range(8):
        swipe(900, 1086, 400, 1086); time.sleep(0.3)
    for k in range(6):
        if tap_tab('Stickers', wait=1.5):
            break
        ensure_tools_sheet()
        swipe(900, 1086, 400, 1086); time.sleep(0.4)
    cats = ['Mine', 'Cute', 'Feminine', 'Vintage', 'Fantasy', 'Nature', 'Study', 'Minimal', 'Space', 'Ocean', 'Music', 'Food', 'Travel', 'Celebration', 'Weather', 'Symbols', 'Arabic']
    for c in cats:
        ok = False
        for k in range(10):
            n = find(c, exact=True)
            if n and n['cy'] > 1500:
                tap(n['cx'], n['cy']); ok = True; break
            swipe(900, 1620, 300, 1620); time.sleep(0.4)
        if not ok:
            for k in range(14):
                swipe(300, 1620, 900, 1620); time.sleep(0.3)
                n = find(c, exact=True)
                if n and n['cy'] > 1500:
                    tap(n['cx'], n['cy']); ok = True; break
        if not ok:
            record(P(f'sticker category "{c}"'), 'NOT-FOUND'); continue
        time.sleep(1)
        if dismiss_gate():
            record(P(f'sticker category "{c}"'), 'pass', 'premium gate dialog shown and declined')
            continue
        if after(P(f'sticker category "{c}" opens'), 1) and c != 'Mine':
            # tap first sticker in grid (below chips)
            tap(150, 1990); after(P(f'insert sticker from "{c}"'), 1.5)
    shot(f'{mode}-02-stickers')
    # custom sticker dialog: create with text
    for k in range(6):
        swipe(300, 1620, 900, 1620); time.sleep(0.3)
    if tap_text('Mine', wait=1.5):
        tap(123, 2220); after(P('open create-sticker dialog'), 2)
        shot(f'{mode}-03-create-dialog')
        close_sheets()
    # place and manipulate a sticker on the page: drag, pinch via two swipes
    swipe(540, 1100, 700, 900, 500); after(P('drag on page after insert'), 1)
    close_sheets(); relaunch()
    # story video: writing-based styles only (Scene Animation was removed)
    if not step(P('reopen note for story video'), 'Video Demo', 4):
        relaunch()
    else:
        back(); time.sleep(0.5)
        tap_text('Tools', wait=2)
        for k in range(6):
            if tap_text('Video Story', wait=1): break
            swipe(900, 1086, 400, 1086); time.sleep(0.4)
        tap_text('Generate', wait=4)
        for style in ('Typewriter', 'Cinematic', 'Cosmic'):
            if tap_text(style, wait=2):
                after(P(f'story video style {style} preview'), 3)
        shot(f'{mode}-03-video-styles')
        # export mp4 once from a writing-based style
        sh(['shell', 'rm', '-rf', f'/sdcard/Android/data/{PKG}/files/Movies'])
        if tap_text('Export', wait=3):
            ok = False
            for i in range(40):
                f = sh(['shell', 'ls', f'/sdcard/Android/data/{PKG}/files/Movies']).strip()
                if '.mp4' in f: ok = True; break
                time.sleep(4)
            after(P('export MP4 (writing style)'), 3)
            record(P('MP4 file produced'), 'pass' if ok else 'FAIL', '' if ok else 'no mp4 after 160s')
        close_sheets(); relaunch()
    # language change mid-note
    if step(P('open note for language change'), 'Video Demo', 4):
        back(); time.sleep(1)
        for lab in ('Settings', 'الإعدادات'):
            if tap_text(lab, wait=3): break
        for lang in ('Language', 'اللغة'):
            if tap_text(lang, wait=3): break
        for L in ('العربية', 'Deutsch', 'Español', 'Français', '日本語', 'English'):
            if tap_text(L, wait=3):
                after(P(f'switch language to {L}'), 2)
                relaunch()
                tap_text('Video Demo', wait=4) or tap(540, 1500)
                after(P(f'open note after switching to {L}'), 2)
                back(); time.sleep(1)
                for lab in ('Settings', 'الإعدادات', 'Einstellungen', 'Ajustes', 'Paramètres', '設定'):
                    if tap_text(lab, wait=3): break
                for lang in ('Language', 'اللغة', 'Sprache', 'Idioma', 'Langue', '言語'):
                    if tap_text(lang, wait=3): break

# ---------- crawler ----------
SKIP = re.compile(r'(share|مشاركة|Teilen|Compartir|Partager|共有)', re.I)
def crawl(mode, budget):
    global LAST_TRIED
    st = load_state()
    tried = set(tuple(k) for k in st.get('tried', []))
    LAST_TRIED = tried
    for r in st.get('results', []):
        if isinstance(r, list) and len(r) == 3 and tuple(r) not in [tuple(x) for x in results]:
            results.append(tuple(r))
    log(f'crawl {mode}: resuming with {len(tried)} tried actions and {len(results)} recorded results')
    n_actions = 0
    stuck = 0
    relaunch()
    while n_actions < budget and time.time() - t0 < int(os.environ.get('CAP','2400')):
        root = dump()
        ns = [n for n in nodes(root) if n['pkg'] == PKG]
        if not ns:
            stuck += 1
            back(); time.sleep(1)
            if stuck > 2: relaunch(); stuck = 0
            continue
        cands = []
        for n in ns:
            if n['edit']:
                key = ('edit', n['b'][1] // 20, n['text'][:10])
            elif n['click']:
                key = (n['text'][:20], n['desc'][:20], n['cls'], n['cx'] // 40, n['cy'] // 40)
            else:
                continue
            if key in tried:
                continue
            if SHARD_COUNT > 1 and (int(hashlib.md5(str(key).encode()).hexdigest()[:8], 16) % SHARD_COUNT) != SHARD_INDEX:
                continue
            cands.append((key, n))
        if not cands:
            # nothing new here: scroll once to reveal, then back out
            sc = next((n for n in ns if n['scroll']), None)
            if sc and ('scroll', sc['cy']) not in tried:
                tried.add(('scroll', sc['cy']))
                swipe(sc['cx'], min(sc['b'][3] - 40, 2000), sc['cx'], max(sc['b'][1] + 40, 600))
                time.sleep(1); continue
            back(); time.sleep(1.2)
            stuck += 1
            if stuck > 3:
                relaunch(); stuck = 0
                tried = set(k for k in tried if k[0] == 'edit')  # allow revisiting after restart
                LAST_TRIED = tried
                globals()['LAST_TRIED'] = tried
                if n_actions > budget // 2 and not cands: break
            continue
        stuck = 0
        key, n = random.choice(cands)
        tried.add(key)
        label = (n['text'] or n['desc'] or n['cls'].split('.')[-1])[:30]
        if SKIP.search(label):
            pass
        if n['edit']:
            tap(n['cx'], n['cy']); time.sleep(0.6)
            type_text('hello world 123'); time.sleep(0.6)
            back(); time.sleep(0.5)
            act = f'type in field "{label}"'
        else:
            tap(n['cx'], n['cy'])
            act = f'tap "{label}" @({n["cx"]},{n["cy"]})'
        n_actions += 1
        time.sleep(1.3)
        save_state(LAST_TRIED, results)
        c = crash_check()
        if c:
            record(f'[{mode}] crawl {act}', 'CRASH', f'{c[0]} @ {c[1]}')
            shot(f'crash-{len(results)}')
            relaunch()
        else:
            if not fg_ok():
                back(); time.sleep(1)
                if not fg_ok(): relaunch()
            results.append((f'[{mode}] crawl {act}', 'pass', ''))
    log(f'crawl {mode}: {n_actions} actions')

def write_summary(mode):
    json.dump(results, open(f'{OUT}/sweep-{mode}.json', 'w'), ensure_ascii=False)
    npass = sum(1 for r in results if r[1] == 'pass')
    ncr = [r for r in results if r[1] == 'CRASH']
    nf = [r for r in results if r[1] in ('NOT-FOUND', 'FAIL')]
    with open(f'{OUT}/sweep-{mode}.txt', 'w') as f:
        f.write(f'mode={mode} shard={SHARD_INDEX}/{SHARD_COUNT} total={len(results)} pass={npass} '
                f'crash={len(ncr)} notfound_or_fail={len(nf)}\n')
        for r in results:
            if r[1] != 'pass':
                f.write(f'{r[1]}: {r[0]} {r[2]}\n')

def _bail(signum, frame):
    raise SystemExit(0)

if __name__ == '__main__':
    mode = sys.argv[1]
    budget = int(sys.argv[2])
    STATE = f'{OUT}/state-{mode}-shard{SHARD_INDEX}.json'
    signal.signal(signal.SIGTERM, _bail)
    signal.signal(signal.SIGINT, _bail)
    sh(['logcat', '-b', 'all', '-c'])
    try:
        scripted(mode)
        crawl(mode, budget)
    finally:
        # Always leave usable numbers, even when the job is killed at the cap.
        save_state(LAST_TRIED, results)
        write_summary(mode)
        log(f'wrote summary for {mode} shard {SHARD_INDEX}/{SHARD_COUNT}: {len(results)} results')
