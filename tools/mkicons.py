import io, os

D = os.path.expanduser('~/work/proj/res-jawla/drawable')
os.makedirs(D, exist_ok=True)

HEAD = ('<?xml version="1.0" encoding="utf-8"?>\n'
        '<!-- One icon set: 24dp grid, 2dp stroke, round caps and joins, no decoration. '
        'Every icon here replaces a word. -->\n'
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
        '    android:width="24dp" android:height="24dp"\n'
        '    android:viewportWidth="24" android:viewportHeight="24">\n')
STROKE = ('        android:strokeColor="#FF000000" android:strokeWidth="2"\n'
          '        android:strokeLineJoin="round" android:strokeLineCap="round"\n'
          '        android:fillColor="@android:color/transparent"/>\n')

ICONS = {
    'ic_nav_dashboard': '<path android:pathData="M4.5,4.5 h5 v5 h-5 z M14.5,4.5 h5 v5 h-5 z '
                        'M4.5,14.5 h5 v5 h-5 z M14.5,14.5 h5 v5 h-5 z"\n' + STROKE,
    'ic_nav_inspections': '<path android:pathData="M6,5.5 h12 v14 h-12 z M9,3.5 h6 v4 h-6 z '
                          'M9,12.5 l2.2,2.2 l4,-4"\n' + STROKE,
    'ic_nav_log': '<path android:pathData="M10,7 h9 M10,12 h9 M10,17 h9"\n' + STROKE +
                  '    <path android:pathData="M6,7 m-1.4,0 a1.4,1.4 0 1,0 2.8,0 a1.4,1.4 0 1,0 -2.8,0 '
                  'M6,12 m-1.4,0 a1.4,1.4 0 1,0 2.8,0 a1.4,1.4 0 1,0 -2.8,0 '
                  'M6,17 m-1.4,0 a1.4,1.4 0 1,0 2.8,0 a1.4,1.4 0 1,0 -2.8,0"\n'
                  '        android:fillColor="#FF000000"/>\n',
    'ic_nav_capa': '<path android:pathData="M19,12 a7,7 0 1,1 -2.2,-5.1 M19,4.5 v4 h-4"\n' + STROKE,
    'ic_nav_analytics': '<path android:pathData="M4,20 h16 M7,20 v-6 M12,20 v-11 M17,20 v-4"\n' + STROKE,
    'ic_nav_reports': '<path android:pathData="M6.5,3.5 h7 l4,4 v13 h-11 z M13.5,3.5 v4 h4 '
                      'M9.5,12.5 h5 M9.5,16.5 h5"\n' + STROKE,
    'ic_nav_settings': '<path android:pathData="M4,7.5 h16 M4,16.5 h16"\n' + STROKE +
                       '    <path android:pathData="M15,7.5 m-2.2,0 a2.2,2.2 0 1,0 4.4,0 a2.2,2.2 0 1,0 -4.4,0 '
                       'M9,16.5 m-2.2,0 a2.2,2.2 0 1,0 4.4,0 a2.2,2.2 0 1,0 -4.4,0"\n'
                       '        android:strokeColor="#FF000000" android:strokeWidth="2"\n'
                       '        android:fillColor="#FFFFFFFF"/>\n',
}

for name, body in ICONS.items():
    io.open(os.path.join(D, name + '.xml'), 'w', encoding='utf-8').write(HEAD + '    ' + body + '</vector>\n')

print('wrote', len(ICONS), 'drawables to', D)
