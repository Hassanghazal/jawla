#!/usr/bin/env python3
"""Reject Java UI text containing Arabic outside Strings.java, even via Unicode escapes.

Comments and model character literals used for Arabic normalization are not UI text.
A call with a literal key must name a real bilingual row. No pending exceptions.
"""
import re
import sys
from pathlib import Path

AR = re.compile(r'[\u0600-\u06ff\u0750-\u077f\u08a0-\u08ff\ufb50-\ufdff\ufe70-\ufeff]')
TOKENS = re.compile(r'//[^\r\n]*|/\*[\s\S]*?\*/|("(?:[^"\\]|\\.)*")|(\'(?:[^\'\\]|\\.)*\')')
Q = r'"((?:[^"\\]|\\.)*)"'
ROW = re.compile(r'\{'+Q+r'\s*,\s*'+Q+r'\s*,\s*'+Q+r'\s*\}')


def main(root):
    files = sorted(Path(root).rglob('*.java'))
    tables = [p for p in files if p.name == 'Strings.java']
    if len(tables) != 1:
        print('strings gate FAIL: expected one Strings.java')
        return 1
    table = {m[1]: (m[2], m[3]) for m in ROW.finditer(tables[0].read_text(encoding='utf-8'))}
    errors = []
    for key, (ar, en) in table.items():
        if not ar.strip() or not en.strip(): errors.append('empty translation: ' + key)
        if AR.search(en): errors.append('Arabic text in English translation: ' + key)
    for p in files:
        if p == tables[0]: continue
        text = p.read_text(encoding='utf-8')
        text = re.sub(r'(?<!\\)\\u+([0-9a-fA-F]{4})', lambda m: chr(int(m[1], 16)), text)
        for m in TOKENS.finditer(text):
            value = m[1] or (m[2] if p.stem.endswith('Activity') else None)
            if value and AR.search(value):
                errors.append(f'{p.name}:{text.count(chr(10), 0, m.start()) + 1}: Arabic literal outside string table')
        for m in re.finditer(r'Strings\.[tf]\("([^"]+)"(?=\s*[,\)])', text):
            if m[1] not in table: errors.append(f'{p.name}: missing key {m[1]}')
    print(f'strings gate: {len(files) - 1} files cleanly scoped, {len(table)} bilingual rows, 0 pending, {len(errors)} violations')
    for e in errors: print('  FAIL ' + e)
    return 1 if errors else 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1] if len(sys.argv) > 1 else 'src-jawla'))
