#!/usr/bin/env python3
"""Run negative controls in temporary copies. Never modify release sources or assets."""
import importlib.util
import json
from pathlib import Path
import shutil
import subprocess
import tempfile

BASE = Path(__file__).resolve().parents[1]


def module_at(path):
    spec = importlib.util.spec_from_file_location('content_gate',path)
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


def main():
    content=module_at(BASE/'validate-content.py')
    originals={}
    for p in sorted((BASE/'assets-jawla'/'areas').glob('*.json')):
        d=json.loads(p.read_text(encoding='utf-8'))
        if 'area_code' in d: originals[d['area_code']]=d['items']
    with tempfile.TemporaryDirectory(prefix='jawla-release-gate-') as t:
        tmp=Path(t); assets=tmp/'assets-jawla'
        shutil.copytree(BASE/'assets-jawla',assets)
        hold_file=assets/'translations'/'BL.json'
        side=json.loads(hold_file.read_text(encoding='utf-8'))
        def test(label, edit, expected):
            clone=json.loads(json.dumps(side))
            edit(clone)
            hold_file.write_text(json.dumps(clone),encoding='utf-8')
            content.problems.clear()
            content.check_translations(assets,originals)
            assert any(expected in p for p in content.problems),(label,content.problems)
            print('caught:',label)
        test('wrong Arabic hash',lambda d:d.update(area_sha256='bad'),'checksum does not match')
        test('invented ID',lambda d:d['items'].update({'BL-999':next(iter(d['items'].values()))}),'unknown ID')
        test('missing English criterion',lambda d:next(iter(d['items'].values())).update(good_en=' '),'invalid good_en')
        test('missing provenance',lambda d:next(iter(d['items'].values())).update(provenance='guideline quote'),'provenance')
        hold_file.write_text(json.dumps(side),encoding='utf-8')
        area_file=assets/'areas'/'BL.json'; area_file.write_bytes(area_file.read_bytes()+b' ')
        content.problems.clear(); content.check_translations(assets,originals)
        assert any('original checksum changed' in m for m in content.problems),content.problems
        print('caught: changed original area byte')
        src=tmp/'src'; shutil.copytree(BASE/'src-jawla'/'com/hassan/jawla',src)
        target=src/'SettingsActivity.java';keep=target.read_text(encoding='utf-8')
        target.write_text(keep.replace('settings.mode.mixed','settings.mode.mixed.removed'),encoding='utf-8')
        args=['python3',str(BASE/'tools/screen-inventory.py'),'--check',str(src)]
        inv=subprocess.run(args,check=False,capture_output=True,text=True)
        assert inv.returncode!=0 and any('LOST   SettingsActivity' in l and 'settings.language.note' in l for l in inv.stdout.splitlines())
        print('caught: removed language-mode wording')
        target.write_text(keep+'\nclass Fixture { String x = "\\u0627"; }\n',encoding='utf-8')
        args=['python3',str(BASE/'tools/strings-gate.py'),str(src)]
        strings=subprocess.run(args,check=False,capture_output=True,text=True)
        assert strings.returncode!=0 and 'SettingsActivity.java' in strings.stdout+strings.stderr
        print('caught: escaped hardcoded Arabic outside Strings.java')


if __name__=='__main__': main()
