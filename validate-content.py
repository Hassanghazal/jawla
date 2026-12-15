#!/usr/bin/env python3
"""
The content gate: runs before an APK is packaged, and refuses to let a broken content drop ship.

It checks the four things a drop can get wrong without anyone noticing on a phone:
  - a duplicated id (two items that would share one mark)
  - a severity the app does not know
  - a required field missing or empty
  - a count that moved without the index being updated (content-totals.json)

Usage:
  validate-content.py            check, exit 1 on any problem
  validate-content.py --write    check, then rewrite content-totals.json (only when a drop lands)
"""
import hashlib, json, os, re, sys
from pathlib import Path

PROJ = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.join(PROJ, 'assets-jawla')
AREAS = os.path.join(ASSETS, 'areas')
SUMMARY = os.path.join(ASSETS, 'summary.json')
TOTALS = os.path.join(ASSETS, 'content-totals.json')

SEVS = {'Critical', 'Major', 'Minor', 'Observation'}
ID_RE = re.compile(r'^[A-Z]{2,5}-\d{3}$')

problems = []
warnings = []


def bad(msg):
    problems.append(msg)


PROVENANCE = "ours, not the guideline's wording"
ARABIC = re.compile('[\u0621-\u064a\u0750-\u077f\u08a0-\u08ff]')
DIR_CONTROL = re.compile('[\u202a-\u202e\u2066-\u2069]')


def unique(pairs):
    out = {}
    for key, value in pairs:
        if key in out:
            raise ValueError('duplicate JSON key ' + key)
        out[key] = value
    return out


def check_translations(asset_dir, originals):
    """Validate the pinned Arabic source plus both optional English fields, without rewriting either."""
    pin_file = Path(PROJ) / 'tools' / 'checklist-original-sha256.json'
    pinned = json.loads(pin_file.read_text(encoding='utf-8'), object_pairs_hook=unique)
    if set(pinned) != set(originals):
        bad('pinned source areas and current area inventory disagree')
    sidecars = asset_dir / 'translations'
    originals_en = sidecar_en = 0
    for code, items in originals.items():
        area_hash = hashlib.sha256((asset_dir / 'areas' / (code + '.json')).read_bytes()).hexdigest()
        if pinned.get(code) != area_hash:
            bad(code + ': original checksum changed; do not update without source review')
        existing = {i['id'] for i in items if i.get('text_en', '').strip() and i.get('good_en', '').strip()}
        originals_en += len(existing)
        if code == 'WG' and len(existing) != 199:
            bad('WG: expected the 199 original English pairs')
        elif code != 'WG' and existing:
            bad(code + ': new checklist English must be carried separately from originals')
        path = sidecars / (code + '.json')
        if not path.exists():
            continue
        try:
            d = json.loads(path.read_text(encoding='utf-8'), object_pairs_hook=unique)
            if d.get('area_sha256') != area_hash or d.get('area_code') != code:
                raise ValueError('area code or original checksum does not match')
            rows = d['items']
            if not isinstance(rows, dict) or not rows:
                raise ValueError('items must be a nonempty object')
            if set(rows) - ({i['id'] for i in items} - existing):
                raise ValueError('items contain an unknown ID or replace original English')
            for id, pair in rows.items():
                if set(pair) != {'provenance', 'text_en', 'good_en'} or pair.get('provenance') != PROVENANCE:
                    raise ValueError(id + ' missing expected provenance or fields')
                for field in ('text_en', 'good_en'):
                    v = pair[field]
                    if not isinstance(v, str) or len(v) > 1200 or not re.search('[A-Za-z]', v) or ARABIC.search(v) or DIR_CONTROL.search(v):
                        raise ValueError(id + ': invalid ' + field)
            sidecar_en += len(rows)
        except (ValueError, KeyError, TypeError, OSError, AttributeError) as err:
            bad(f'{path.name}: translation sidecar invalid ({err})')
    if sidecars.exists():
        unexpected = sorted(p.name for p in sidecars.iterdir() if p.name not in {a + '.json' for a in originals})
        if unexpected:
            bad('unexpected translation assets: ' + ', '.join(unexpected))
    return originals_en, sidecar_en


def main():
    write = '--write' in sys.argv

    if not os.path.isdir(AREAS):
        print('FATAL: no assets-jawla/areas')
        return 1

    # sections.json is the section map, not an area: it carries no area_code and would fail the gate
    files = sorted(f for f in os.listdir(AREAS)
                   if f.endswith('.json') and f not in ('manifest.json', 'summary.json', 'sections.json'))
    if not files:
        print('FATAL: no area files')
        return 1

    seen = {}
    originals = {}
    per_area = {}
    total = core_total = 0
    sev_total = {k: 0 for k in SEVS}

    for f in files:
        path = os.path.join(AREAS, f)
        try:
            d = json.load(open(path, encoding='utf-8'))
        except Exception as e:
            bad('%s: not valid JSON (%s)' % (f, e))
            continue

        code = d.get('area_code', '')
        name = d.get('area_name_ar', '')
        if not code:
            bad('%s: no area_code' % f)
            continue
        if code + '.json' != f:
            bad('%s: area_code %s does not match the file name' % (f, code))
        if not name or not name.strip():
            bad('%s: empty area_name_ar' % f)

        items = d.get('items')
        if not isinstance(items, list) or not items:
            bad('%s: no items' % f)
            continue

        core = 0
        for i, it in enumerate(items):
            where = '%s item %d' % (code, i)
            if not isinstance(it, dict):
                bad('%s: not an object' % where)
                continue
            iid = it.get('id', '')
            if not iid:
                bad('%s: no id' % where)
                continue
            where = '%s %s' % (code, iid)
            if not ID_RE.match(iid):
                bad('%s: id is not CODE-000 shaped' % where)
            if not iid.startswith(code + '-'):
                bad('%s: id does not start with the area code' % where)
            if iid in seen:
                bad('%s: duplicate id, also in %s' % (where, seen[iid]))
            else:
                seen[iid] = code
            for field in ('text', 'good', 'ref'):
                v = it.get(field)
                if not isinstance(v, str) or not v.strip():
                    bad('%s: %s is missing or empty' % (where, field))
            sev = it.get('sev')
            if sev not in SEVS:
                bad('%s: severity %r is not one of %s' % (where, sev, sorted(SEVS)))
            else:
                sev_total[sev] += 1
            tags = it.get('tags')
            if not isinstance(tags, list):
                bad('%s: tags is not an array' % where)
            if not isinstance(it.get('core'), bool):
                bad('%s: core is not true/false' % where)
            elif it['core']:
                core += 1

        per_area[code] = [len(items), core]
        originals[code] = items
        total += len(items)
        core_total += core

    # the index has to name every area, with its ten lines
    try:
        summary = json.load(open(SUMMARY, encoding='utf-8'))
        entries = summary.get('areas', [])
    except Exception as e:
        bad('summary.json: not valid JSON (%s)' % e)
        entries = []

    named = set()
    for a in entries:
        code = a.get('area_code', '')
        if not code:
            bad('summary.json: an entry has no area_code')
            continue
        if code in named:
            bad('summary.json: %s is listed twice' % code)
        named.add(code)
        if code not in per_area:
            bad('summary.json: %s has no area file' % code)
        top = a.get('top10', [])
        if not isinstance(top, list) or len(top) != 10:
            bad('summary.json: %s has %d summary lines, expected 10' % (code, len(top) if isinstance(top, list) else -1))
        for line in top:
            if not isinstance(line, str) or not line.strip():
                bad('summary.json: %s has an empty summary line' % code)
                break
    for code in per_area:
        if code not in named:
            bad('summary.json: %s has a file but no index entry' % code)

    # counts against the recorded index
    want = None
    if os.path.exists(TOTALS):
        try:
            want = json.load(open(TOTALS, encoding='utf-8'))
        except Exception as e:
            bad('content-totals.json: not valid JSON (%s)' % e)
    if want is None:
        warnings.append('no content-totals.json yet: writing it now')
    elif write:
        warnings.append('--write: the index is being rewritten, so the recorded counts are not checked')
    else:
        if want.get('totalItems') != total:
            bad('index says %s items, the files hold %d' % (want.get('totalItems'), total))
        if want.get('totalCore') != core_total:
            bad('index says %s core, the files hold %d' % (want.get('totalCore'), core_total))
        if want.get('areaCount') != len(per_area):
            bad('index says %s areas, the files hold %d' % (want.get('areaCount'), len(per_area)))
        was = want.get('areas', {})
        for code in sorted(per_area):
            if code not in was:
                bad('index has no counts for %s' % code)
            elif list(was[code]) != per_area[code]:
                bad('%s: index says %s items/core, the file holds %s' % (code, was[code], per_area[code]))
        for code in sorted(was):
            if code not in per_area:
                bad('index still counts %s, which no longer has a file' % code)

    if not problems:
        try:
            originals_en, sidecar_en = check_translations(Path(ASSETS), originals)
        except (ValueError, TypeError, KeyError, OSError, AttributeError) as err:
            bad('checklist checksum inventory could not be verified: ' + str(err))

    for w in warnings:
        print('note: ' + w)
    if problems:
        print('CONTENT GATE FAILED (%d problems):' % len(problems))
        for p in problems:
            print('  - ' + p)
        return 1

    print('content gate: %d areas, %d items, %d core · حرج %d · رئيسي %d · بسيط %d · ملاحظة %d'
          % (len(per_area), total, core_total, sev_total['Critical'], sev_total['Major'],
             sev_total['Minor'], sev_total['Observation']))
    print('translation gate: %d original English, %d translated, %d Arabic fallback' %
          (originals_en, sidecar_en, total - originals_en - sidecar_en))
    for code in sorted(per_area):
        print('  %-6s %3d items %3d core' % (code, per_area[code][0], per_area[code][1]))

    if write or not os.path.exists(TOTALS):
        doc = {
            'note': 'Written by validate-content.py --write. The build refuses to package when the files disagree.',
            'areaCount': len(per_area),
            'totalItems': total,
            'totalCore': core_total,
            'severity': sev_total,
            'areas': {code: per_area[code] for code in sorted(per_area)},
        }
        with open(TOTALS, 'w', encoding='utf-8') as f:
            json.dump(doc, f, ensure_ascii=False, indent=1)
            f.write('\n')
        print('index written: %s' % TOTALS)
    return 0


if __name__ == '__main__':
    sys.exit(main())
