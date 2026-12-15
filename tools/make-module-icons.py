#!/usr/bin/env python3
"""Draw Jawla module icons on a 24dp grid, without stock artwork."""
from pathlib import Path
icons = {
    'machine': 'M5,10 h14 v9 h-14 z M8,10 v-4 h8 v4 M8,15 h1 M15,15 h1 M4,20 h16',
    'controls': 'M5,7 h14 M5,12 h14 M5,17 h14 M9,5 v4 M15,10 v4 M11,15 v4',
    'carton': 'M4,8 l8,-4 l8,4 v8 l-8,4 l-8,-4 z M4,8 l8,4 l8,-4 M12,12 v8 M8,6 l8,4',
    'document': 'M6,4 h9 l3,3 v13 h-12 z M14,4 v4 h4 M9,11 h6 M9,15 h6',
    'clean': 'M12,4 c-2,3 -5,6 -5,10 a5,5 0,0 0,10 0 c0,-4 -3,-7 -5,-10 z M5,4 v4 M3,6 h4 M19,5 v4 M17,7 h4',
    'people': 'M12,9 a3,3 0,1 0,-0.1 0 M5,19 v-2 c0,-2 3,-4 7,-4 c4,0 7,2 7,4 v2',
    'measure': 'M4,17 l13,-13 l3,3 l-13,13 z M14,7 l2,2 M11,10 l2,2 M8,13 l2,2',
    'environment': 'M5,17 c1,-8 6,-11 14,-12 c0,8 -5,13 -12,13 M5,19 l8,-8',
    'arrowflow': 'M4,8 h15 m-4,-4 l4,4 l-4,4 M20,16 h-15 m4,-4 l-4,4 l4,4',
    'shield': 'M12,4 l7,3 v5 c0,4 -3,7 -7,8 c-4,-1 -7,-4 -7,-8 v-5 z M9,12 l2,2 l4,-4',
    'building': 'M5,20 v-14 h10 v14 M15,11 h4 v9 M3,20 h18 M8,9 h1 M11,9 h1 M8,13 h1 M11,13 h1 M9,20 v-3 h3 v3',
    'search': 'M10,5 a5,5 0,1 0,0 10 a5,5 0,1 0,0 -10 M14,14 l5,5',
    'clock': 'M12,4 a8,8 0,1 0,0 16 a8,8 0,1 0,0 -16 M12,8 v4 l3,2',
}
root=Path(__file__).resolve().parents[1] / 'res-jawla' / 'drawable'
for key,path in icons.items():
    (root/f'ic_module_{key}.xml').write_text(f'''<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:pathData="{path}" android:strokeColor="#FF000000" android:strokeWidth="1.8"
        android:strokeLineJoin="round" android:strokeLineCap="round" android:fillColor="@android:color/transparent"/>
</vector>
''',encoding='utf-8')
