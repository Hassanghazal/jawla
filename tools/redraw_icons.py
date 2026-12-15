import io, os, math

D = os.path.expanduser('~/work/proj/res-jawla/drawable')
HEAD = ('<?xml version="1.0" encoding="utf-8"?>\n'
        '<!-- One icon set: 24dp grid, 2dp stroke, round caps and joins, no decoration. -->\n'
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
        '    android:width="24dp" android:height="24dp"\n'
        '    android:viewportWidth="24" android:viewportHeight="24">\n')
STROKE = ('        android:strokeColor="#FF000000" android:strokeWidth="2"\n'
          '        android:strokeLineJoin="round" android:strokeLineCap="round"\n'
          '        android:fillColor="@android:color/transparent"/>\n')


def arc(cx, cy, r, a0, a1):
    """An arc as path data, going clockwise, angles in degrees."""
    x0 = cx + r * math.cos(math.radians(a0))
    y0 = cy + r * math.sin(math.radians(a0))
    x1 = cx + r * math.cos(math.radians(a1))
    y1 = cy + r * math.sin(math.radians(a1))
    large = 1 if abs(a1 - a0) > 180 else 0
    return 'M%.2f,%.2f A%.2f,%.2f 0 %d,1 %.2f,%.2f' % (x0, y0, r, r, large, x1, y1)


# ---- capa: a shield with a check inside. Not a circular arrow: that reads as "reload".
shield = ('M12,3.4 L19,6 v5.6 c0,4.4 -2.9,7.4 -7,8.9 c-4.1,-1.5 -7,-4.5 -7,-8.9 V6 Z '
          'M8.7,12.1 l2.2,2.2 l4.3,-4.3')
capa = '<path android:pathData="%s"\n' % shield + STROKE

# ---- dashboard: a panel with a bar and a dot inside. Not four squares: that is the app launcher.
panel = ('M6.5,4 h11 a2.5,2.5 0 0 1 2.5,2.5 v11 a2.5,2.5 0 0 1 -2.5,2.5 h-11 '
         'a2.5,2.5 0 0 1 -2.5,-2.5 v-11 a2.5,2.5 0 0 1 2.5,-2.5 Z M7.6,9.4 h5.2 M7.6,14.6 h8.8')
dashboard = ('<path android:pathData="%s"\n' % panel + STROKE +
             '    <path android:pathData="M16.6,9.4 m-1.3,0 a1.3,1.3 0 1,0 2.6,0 a1.3,1.3 0 1,0 -2.6,0"\n'
             '        android:fillColor="#FF000000"/>\n')

# ---- settings: a gear. Sliders read as filters, and this app has filters of its own.
teeth = []
for i in range(8):
    a = math.radians(i * 45)
    r0, r1 = 6.1, 8.9
    teeth.append('M%.2f,%.2f L%.2f,%.2f' % (12 + r0 * math.cos(a), 12 + r0 * math.sin(a),
                                            12 + r1 * math.cos(a), 12 + r1 * math.sin(a)))
gear = ' '.join(teeth) + ' ' + arc(12, 12, 6.1, 0, 359.9) + ' ' + arc(12, 12, 2.6, 0, 359.9)
settings = '<path android:pathData="%s"\n' % gear + STROKE

for name, body in (('ic_nav_capa', capa), ('ic_nav_dashboard', dashboard), ('ic_nav_settings', settings)):
    io.open(os.path.join(D, name + '.xml'), 'w', encoding='utf-8').write(HEAD + '    ' + body + '</vector>\n')

print('redrew capa, dashboard, settings')
