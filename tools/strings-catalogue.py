#!/usr/bin/env python3
"""Every Arabic literal in the app source, per file, with its line, so the English migration can be
done as a batch instead of by hand.

Usage:
  strings-catalogue.py DIR            print a summary and write tools/strings-catalogue.json
"""
import json, os, re, sys

AR = re.compile(r'[\u0600-\u06FF]')
LIT = re.compile(r'"((?:[^"\\]|\\.)*)"')


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else 'src-jawla'
    out = {}
    for dirpath, _d, files in os.walk(root):
        for f in sorted(files):
            if not f.endswith('.java'):
                continue
            path = os.path.join(dirpath, f)
            rows = []
            for n, line in enumerate(open(path, encoding='utf-8'), 1):
                for m in LIT.finditer(line):
                    if AR.search(m.group(1)):
                        rows.append({'line': n, 'text': m.group(1),
                                     'concat': ('" +' in line or '+ "' in line)})
            if rows:
                out[f[:-5]] = rows
    with open('tools/strings-catalogue.json', 'w', encoding='utf-8') as fh:
        json.dump(out, fh, ensure_ascii=False, indent=1)
    total = sum(len(v) for v in out.values())
    concat = sum(1 for v in out.values() for r in v if r['concat'])
    print('files with Arabic: %d | literals: %d | inside a concatenation: %d'
          % (len(out), total, concat))
    for k in sorted(out, key=lambda k: -len(out[k]))[:10]:
        print('  %-22s %d' % (k, len(out[k])))


main()
