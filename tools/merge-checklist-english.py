#!/usr/bin/env python3
"""Validate one returned Arabic-to-English assignment, without changing Arabic or citations.

Candidate input: {area_code, items: [{id, text_en, good_en}, ...]}. Every previously
untranslated ID in that area must be present exactly once. Review mismatches before
--apply. Approved mismatch IDs are taken from a reviewed JSON list, not inferred.
Only a sidecar in assets-jawla/translations is written by --apply. Use --fallback
with an explicit reviewed hold list when intentionally shipping a partial sidecar.
Originals are read-only.
"""
import argparse
from collections import Counter
import hashlib
import json
import re
from pathlib import Path
import sys
import unicodedata

ROOT = Path(__file__).resolve().parent.parent
FLAG = 'ours, not the guideline\'s wording'
ARABIC = re.compile('[\u0621-\u064a\u0750-\u077f\u08a0-\u08ff]')
BIDI_CONTROL = re.compile('[\u202a-\u202e\u2066-\u2069]')


def unique(pairs):
    out = {}
    for k, v in pairs:
        if k in out:
            raise ValueError(f'duplicate JSON key: {k}')
        out[k] = v
    return out


def load(path):
    return json.loads(path.read_text(encoding='utf-8'), object_pairs_hook=unique)


def normal(s):
    s = unicodedata.normalize('NFKC', s).replace('ـ', '')
    s = re.sub('[\u064b-\u065f]', '', s)
    s = s.translate(str.maketrans('٠١٢٣٤٥٦٧٨٩۰۱۲۳۴۵۶۷۸۹٫٬٪أإآى',
                                 '01234567890123456789.,%اااي'))
    s = re.sub(r'ال(?=[A-Za-z])', ' ', s)
    return re.sub(r'(?<=\d),(?=\d{3}\b)', '', s).lower()


QUALIFIERS = {
    'BMR': (r'\bbmr\b|سجل تصنيع التشغيل[ةه]', r'\bbmr\b|\bbatch manufacturing record\b'),
    'batch': (r'(?<!\w)(?:[وف]?ال)?(?:تشغيل(?:[ةه]|ات|تين)|دفع(?:[ةه]|ات|تين)|باتش)(?!\w)|\bbatch(?:es)?\b', r'\bbatch(?:es)?\b|\blots?\b'),
    'negation': (r'(?<!\w)[وف]?(?:لا|لم|لن|مش|مفيش|ليس|ليست|غير|دون|بدون|بلا|عدم|خلو(?:ه|ها)?|خال(?:ية|ي)?)(?!\w)',
                 r"\b(?:not|no|without|neither|never|nor|free (?:of|from)|absence of|non[- ]|cannot|isn't|aren't|don't|doesn't|nothing|none|empty|unapproved|unsigned|uncorrected|unfit|unaddressed|unhandled|uncontrolled|unsealed|unauthori[sz]ed|unused|unlabelled|unlabeled|unusual|undocumented|unrecorded|incompatible|incomplete|abnormal|unjustified|unplanned|illegible|improper|insecure)\b"),
    'only': (r'(?<!\w)(?:فقط|بس)(?!\w)', r'\bonly\b|\bsolely\b'),
    'at least': (r'علي الاقل|لا يقل عن|حد ادني', r'\bat least\b|\bminimum\b|\bnot less than\b'),
    'at most': (r'علي الاكثر|لا يزيد عن|حد اقصي', r'\bat most\b|\bmaximum\b|\bnot more than\b'),
    'before': (r'(?<!\w)قبل(?!\w)', r'\bbefore\b|\bprior to\b'),
    'after': (r'(?<!\w)بعد(?!\w)', r'\bafter\b|\bfollowing\b'),
    'percent': (r'%|بالمئ[ةه]', r'%|\bpercent\b'),
    'Celsius': (r'°\s*c|درج[ةه]\s+مئوي[ةه]|°\s*م', r'°\s*c|\bcelsius\b'),
    'mm': (r'(?<![a-z])mm\b|\bمم\b|ملليمتر|مليمتر', r'(?<![a-z])mm\b|\bmillimet(?:er|re)s?\b'),
    'mmHg': (r'\bmm\s*hg\b|مم\s+زئبق', r'\bmm\s*hg\b|millimet(?:er|re)s? of mercury'),
    'cm': (r'(?<![a-z])cm\b|\bسم\b|سنتيمتر', r'(?<![a-z])cm\b|\bcentimet(?:er|re)s?\b'),
    'kg': (r'(?<![a-z])kg\b|\bكجم\b|كيلوغرام|كيلوجرام', r'(?<![a-z])kg\b|\bkilograms?\b'),
    'mg': (r'(?<![a-z])mg\b|\bمجم\b|ملليجرام|مليغرام', r'(?<![a-z])mg\b|\bmilligrams?\b'),
    'mL': (r'(?<![a-z])ml\b|\bمل\b|ملليلتر|مليلتر', r'(?<![a-z])ml\b|\bmillilit(?:er|re)s?\b'),
    'microns': (r'[µμ]m|ميكرون|مايكرون', r'[µμ]m|\bmicrons?\b|micromet(?:re|er)s?'),
    'ppm': (r'(?<![a-z])ppm\b|جزء من المليون', r'(?<![a-z])ppm\b|parts? per million'),
    'Pa': (r'(?<![a-z])pa\b|باسكال', r'(?<![a-z])pa\b|\bpascals?\b'),
    'rpm': (r'(?<![a-z])rpm\b|دور[ةه] في الدقيق[ةه]', r'(?<![a-z])rpm\b|revolutions? per minute'),
    'bar': (r'(?<![a-z])bar\b|(?<=\d)\s*بار\b', r'(?<![a-z])bar\b'),
    'minute': (r'دقيق[ةه]|دقائق|(?<![a-z])min\b', r'(?<![a-z])min\b|minutes?\b'),
    'hour': (r'ساع[ةه]|ساعات|(?<![a-z])hr\b', r'(?<![a-z])hr\b|hours?\b'),
}


def counts(s, lang):
    norm = normal(s)
    return dict(numbers=dict(Counter(re.findall(r'(?<!\d)\d+(?:\.\d+)?', norm))),
                **{k: len(re.findall(v[lang], norm)) for k, v in QUALIFIERS.items()})


def inspect(path):
    incoming = load(path)
    named = re.match(r'^jawla-([A-Z]{2,6})-', path.name)
    if isinstance(incoming, list):
        if not named:
            raise ValueError('bare-array filename must start with jawla-AREA-')
        code, rows = named[1], incoming
    else:
        code, rows = incoming['area_code'], incoming['items']
        if named and named[1] != code:
            raise ValueError('filename and area code disagree')
    if not isinstance(code, str) or not re.fullmatch('[A-Z]{2,6}', code):
        raise ValueError('invalid area code')
    if not isinstance(rows, list):
        raise ValueError('items must be an array')
    original = ROOT / 'assets-jawla' / 'areas' / (code + '.json')
    raw = original.read_bytes()
    area = load(original)
    if area['area_code'] != code:
        raise ValueError('original area code mismatch')
    expected = {i['id']: i for i in area['items'] if not (i.get('text_en', '').strip() and i.get('good_en', '').strip())}
    ready, issues = {}, []
    for row in rows:
        id = row['id']
        if id in ready or id not in expected:
            raise ValueError(f'{code}: unknown, duplicate or already-translated ID {id}')
        ready[id] = {'provenance': FLAG}
        if row.get('flag') or row.get('flag_note'):
            issues.append({'id': id, 'field': 'translator', 'flag': str(row.get('flag', 'Review')),
                           'note': str(row.get('flag_note', '')), 'source': path.name})
        for col in ('text', 'good'):
            field = col + '_en'
            value = row[field]
            if not isinstance(value, str) or not value.strip() or not re.search('[A-Za-z]', value):
                raise ValueError(f'{id}/{field}: missing English')
            value = value.strip()
            if ARABIC.search(value) or BIDI_CONTROL.search(value):
                raise ValueError(f'{id}/{field}: contains Arabic or unsupported direction controls')
            if len(value) > 1200:
                raise ValueError(f'{id}/{field}: exceeds the review length bound')
            ready[id][field] = value
            ar, en = counts(expected[id][col], 0), counts(value, 1)
            diff = {k: {'ar': ar[k], 'en': en[k]} for k in ar if ar[k] != en[k]}
            if diff:
                issues.append({'id': id, 'field': field, 'differences': diff,
                               'text_ar': expected[id][col], 'text_en': value})
    missing = sorted(expected.keys() - ready.keys())
    if missing:
        raise ValueError(f'{code}: missing {len(missing)} IDs: {", ".join(missing[:8])}')
    return code, ready, issues, hashlib.sha256(raw).hexdigest()


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('input', nargs='+', type=Path)
    p.add_argument('--review-dir', type=Path, required=True)
    p.add_argument('--approved', type=Path, help='JSON array of reviewed mismatch IDs')
    p.add_argument('--fallback', type=Path, help='JSON object mapping reviewed hold IDs to reasons')
    p.add_argument('--apply', action='store_true')
    args = p.parse_args()
    approved = set(load(args.approved)) if args.approved else set()
    hold = load(args.fallback) if args.fallback else {}
    if not isinstance(hold, dict) or any(not isinstance(v, str) or not v.strip() for v in hold.values()):
        p.error('--fallback must map reviewed hold IDs to nonempty reasons')
    if set(hold) & approved:
        p.error('a held ID cannot also be approved')
    args.review_dir.mkdir(parents=True, exist_ok=True)
    failed = False
    seen = set()
    checked = {}
    for path in args.input:
        try:
            code, rows, issues, sha = inspect(path)
            if code in seen:
                raise ValueError(f'duplicate area in this command: {code}')
            seen.add(code)
            flagged = {row['id'] for row in issues}
            translator_flags = {row['id'] for row in issues if row['field'] == 'translator'}
            pending = sorted((flagged - approved - set(hold)) | (translator_flags - set(hold)))
            checked[code] = (rows, sha, pending)
            review = {'area_code': code, 'translations': len(rows), 'pending_ids': pending, 'flags': issues}
            (args.review_dir / f'{code}-review.json').write_text(json.dumps(review, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
            print(f'{code}: {len(rows)} translation pairs, {len(issues)} flagged fields, {len(pending)} unresolved items')
        except (ValueError, TypeError, KeyError, OSError) as e:
            print(f'{path.name}: rejected: {e}', file=sys.stderr)
            failed = True
    all_ids = {id for rows, _, _ in checked.values() for id in rows}
    unknown = (set(hold) | approved) - all_ids
    if unknown:
        print(f'Review lists contain unknown IDs: {", ".join(sorted(unknown))}', file=sys.stderr)
        failed = True
    if args.apply and (failed or any(pending for _, _, pending in checked.values())):
        print('No changes made: review must classify all flagged IDs.')
        return 1
    if args.apply:
        for code, (rows, sha, _) in checked.items():
            dest = ROOT / 'assets-jawla' / 'translations' / (code + '.json')
            available = {id: pair for id, pair in rows.items() if id not in hold}
            if not available:
                dest.unlink(missing_ok=True)
                continue
            dest.parent.mkdir(exist_ok=True)
            temp = dest.with_suffix('.tmp')
            temp.write_text(json.dumps({'area_code': code, 'area_sha256': sha, 'items': available}, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
            temp.replace(dest)
            print(f'{code}: English {len(available)}, Arabic fallback {len(rows) - len(available)}')
    return int(failed)


if __name__ == '__main__':
    sys.exit(main())
