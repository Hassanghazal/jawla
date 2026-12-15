import re, glob, os, subprocess

out = []
for f in sorted(glob.glob(os.path.expanduser('~/work/proj/res-jawla/drawable/ic_nav_*.xml'))):
    s = open(f, encoding='utf-8').read()
    paths = re.findall(r'<path[^>]*pathData="([^"]+)"[^>]*/>', s)
    body = ''.join('<path d="%s" fill="none" stroke="#0B2A4A" stroke-width="2" '
                   'stroke-linecap="round" stroke-linejoin="round"/>' % p for p in paths)
    name = os.path.basename(f).replace('ic_nav_', '').replace('.xml', '')
    out.append('<div style="display:flex;flex-direction:column;align-items:center;margin:12px">'
               '<svg width="72" height="72" viewBox="0 0 24 24">%s</svg>'
               '<svg width="22" height="22" viewBox="0 0 24 24" style="margin-top:6px">%s</svg>'
               '<span style="font:12px sans-serif;color:#46586B;margin-top:4px">%s</span></div>'
               % (body, body, name))

html = ('<!doctype html><html><body style="margin:0;background:#F5F8FA;display:flex;'
        'flex-wrap:wrap;width:560px">%s</body></html>') % ''.join(out)
open('/tmp/icons3.html', 'w', encoding='utf-8').write(html)
subprocess.run(['google-chrome', '--headless', '--disable-gpu', '--no-sandbox', '--hide-scrollbars',
                '--window-size=560,360', '--screenshot=/downloads/jawla-icons-754.png',
                'file:///tmp/icons3.html'], capture_output=True, text=True)
print('rendered sheet at 72px and 22px')
