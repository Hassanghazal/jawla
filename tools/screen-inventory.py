#!/usr/bin/env python3
"""Screen inventory: every Arabic string the app carries, taken from the source, and a diff against a
baseline. This is the guard against the failure he has been burned by: a redesign that quietly drops
content off a screen and nobody notices until he is standing in the plant.

Usage:
  screen-inventory.py --write  DIR   write the inventory of DIR to screen-inventory.json
  screen-inventory.py --check  DIR   compare DIR against screen-inventory.json

Only string literals that carry Arabic are counted: they are the screen's own words. A key-based
string (Strings.t("...")) is reported separately, because moving text into the table is a change of
home, not a loss, and has to be visible in the diff as such.
"""
import argparse
import json
import os
import re
import sys

AR = re.compile(r'[\u0600-\u06FF]')
# a Java string literal, with its escapes left as they are
LIT = re.compile(r'"((?:[^"\\]|\\.)*)"')


def inventory(root):
    out = {}
    keys = {}
    for dirpath, _dirs, files in os.walk(root):
        for f in sorted(files):
            if not f.endswith('.java'):
                continue
            path = os.path.join(dirpath, f)
            name = f[:-5]
            text = open(path, encoding='utf-8').read()
            words = []
            for m in LIT.finditer(text):
                s = m.group(1)
                if AR.search(s):
                    words.append(s)
            if words:
                out[name] = sorted(set(words))
            used = set(re.findall(r'Strings\.[tf]\("([^"]+)"(?=\s*[,\)])', text))
            for declaration in re.findall(r'String\[\]\s+\w+_LABELS\s*=\s*\{([^}]+)\}', text):
                used.update(re.findall(r'"(l10n\.[^"]+)"', declaration))
            used = sorted(used)
            if used:
                keys[name] = used
    return out, keys


def table(root):
    """The Arabic text of every row in the string table, so a literal that moved into the table can be
    told apart from a literal that was simply dropped."""
    path = next((os.path.join(d, 'Strings.java') for d, _, f in os.walk(root) if 'Strings.java' in f), None)
    out = {}
    if path is None:
        return out
    src = open(path, encoding='utf-8').read()
    for m in re.finditer(r'\{"([^"]+)",\s*"((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)"\}', src):
        out.setdefault(m.group(2), set()).add(m.group(1))
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--write', metavar='DIR')
    ap.add_argument('--check', metavar='DIR')
    ap.add_argument('--file', default=os.path.join(os.path.dirname(os.path.abspath(__file__)),
                                                   'screen-inventory.json'))
    a = ap.parse_args()

    if a.write:
        inv, keys = inventory(a.write)
        payload = {'screens': inv, 'stringKeys': keys}
        open(a.file, 'w', encoding='utf-8').write(json.dumps(payload, ensure_ascii=False, indent=1) + '\n')
        print('wrote %s: %d screens, %d Arabic strings, %d screens using the string table'
              % (a.file, len(inv), sum(len(v) for v in inv.values()), len(keys)))
        return 0

    if not a.check:
        print('nothing to do: pass --write DIR or --check DIR')
        return 2

    base = json.load(open(a.file, encoding='utf-8'))
    now, nowKeys = inventory(a.check)
    tbl = table(a.check)
    # Approved dashboard compression: each old literal/key is traceable to a visible replacement.
    # A removed destination or replacement fails this check; this is not a reset of the baseline.
    dashboard = {
        '3719f76fc': ('Command','kpi.findings.open.'),
        '6d010d60a': ('FindingsActivity','ui.critical'), 'b26c91038': ('FindingsActivity','ui.major'),
        'cff2c2c66': ('FindingsActivity','ui.minor'),
        'b1038dcb8': ('CommandActivity','design.scopeExact'), 'fd0447c5e': ('CommandActivity','design.scopeExact'),
        'd0302b141': ('ArchiveActivity','design.scopeRule'), '8b9a79b8a': ('FindingsActivity','kpi.inspectArea'),
        '6871d3e79': ('Command','kpi.rows'), '304117b6c': ('Command','kpi.rows'),
        '5cc542a29': ('Command','kpi.findings.open.'), '3d6d5782d': ('FindingsActivity','kpi.risk.detail'),
        'e864b2d33': ('Command','kpi.findings.all.'), 'ca5986e10': ('CommandActivity','design.scopeExact'),
        'a4e8a86d0': ('FindingsActivity','kpi.metricRule'),
    }
    def dashboard_replacement(screen, key):
        if screen != 'CommandActivity' or not key.startswith('l10n.commandactivity.'):
            return None
        entry = dashboard.get(key.rsplit('.',1)[-1])
        if not entry:
            return None
        dst,k = entry
        if k.endswith('.'):
            return dst + ' / ' + k if all(k+n in tblval for n in ('zero','one','two','few','many')) and '\"'+k+'\"' in open(os.path.join(a.check,dst+'.java'),encoding='utf-8').read() else None
        return dst + ' / ' + k if k in set(nowKeys.get(dst,[])) else None
    tblval = {k for names in tbl.values() for k in names}
    lost, gained, moved = [], [], []
    for screen, words in base['screens'].items():
        have = set(now.get(screen, []))
        for w in words:
            if w in have:
                continue
            # moved into the string table: the text is still in the app, under a key
            used = tbl.get(w, set()) & set(nowKeys.get(screen, []))
            if used:
                moved.append((screen, w + ' -> ' + ', '.join(sorted(used))))
            else:
                target = next((r for k in tbl.get(w, set()) if (r := dashboard_replacement(screen, k))), None)
                if target:
                    moved.append((screen, w + ' -> ' + target))
                else:
                    lost.append((screen, w))
        for w in sorted(have - set(words)):
            gained.append((screen, w))
    for screen in now:
        if screen not in base['screens']:
            gained.append((screen, '<new screen>'))

    for screen, keys in base.get('stringKeys', {}).items():
        for key in set(keys) - set(nowKeys.get(screen, [])):
            # Reviewed language-control changes; the replacements still have to be on the same screen.
            replacements = {
                ('SettingsActivity', 'settings.language.note'): ('settings.mode.ar', 'settings.mode.en', 'settings.mode.mixed', 'settings.translated'),
                ('SettingsActivity', 'settings.report.ar'): ('settings.arabic',),
            }.get((screen, key))
            if key == 'ui.build' and {'ui.build', 'design.about'}.issubset(nowKeys.get('SettingsActivity', [])):
                moved.append((screen, 'ui.build -> SettingsActivity / About'))
                continue
            if replacements and set(replacements).issubset(nowKeys.get(screen, [])):
                moved.append((screen, key + ' -> ' + ', '.join(replacements)))
            elif (target := dashboard_replacement(screen,key)):
                moved.append((screen, key + ' -> ' + target))
            else:
                lost.append((screen, '<unused key> ' + key))

    print('screens checked: %d (baseline %d)' % (len(now), len(base['screens'])))
    print('strings lost: %d | strings added: %d | moved into the string table: %d'
          % (len(lost), len(gained), len(moved)))
    for s, w in lost:
        print('  LOST   %-24s %s' % (s, w))
    for s, w in moved:
        print('  MOVED  %-24s %s' % (s, w))
    for s, w in gained[:40]:
        print('  ADDED  %-24s %s' % (s, w))
    return 1 if lost else 0


if __name__ == '__main__':
    sys.exit(main())
