#!/usr/bin/env python3
"""Export current Jawla checklist assets only, without installation or user data."""
from collections import Counter
import json
from pathlib import Path
import re
import sys
from openpyxl import Workbook, load_workbook
from openpyxl.styles import Alignment, Font, PatternFill
from openpyxl.utils import get_column_letter

ROOT = Path(__file__).resolve().parents[1] / 'assets-jawla'
NAVY, TEAL, INK, MUTED, WHITE, TINT, SAND = '0B2A4A','086D65','251F21','585254','FFFFFF','F2F7F7','F4EFEC'
ARFONT, ENFONT = 'Noto Sans Arabic','Calibri'
TRIG = {'maintenance':'الصيانة','changeover':'تغيير المنتج أو الفورمات','deviation':'انحراف','first_batch':'أول دفعة','rare_machine':'ماكينة نادرة الاستخدام','pest':'ملاحظة آفات'}
SOURCE, SUGGESTED, NONE = 'مرجع المحتوى','اقتراح منا','لا مرجع خارجي'
CLAUSE, WHOLE = 'بند محدد','فصل أو ملحق فقط'
WGSRC, OURSRC = 'الإنجليزية الأصلية المرفقة','ترجمة عمل منا، ليست نص الدليل'
HEAD = ('المنطقة','رقم البند','تعليمات الفحص بالعربية','معيار القبول بالعربية','الخطورة','أساسي؟','بند مشروط؟','الشرط','المرجع كما في المحتوى','مصدر المرجع','مستوى المرجع','تعليمات الفحص بالإنجليزية','معيار القبول بالإنجليزية','مصدر الإنجليزية')
WIDTHS = (19,14,55,46,13,13,13,25,29,17,19,54,45,22)


def align(rtl=True, center=False):
    return Alignment(horizontal='center' if center else ('right' if rtl else 'left'), vertical='center',
                     wrap_text=True, readingOrder=2 if rtl else 1)


def box(c, bg, fg=INK, size=11, bold=False, rtl=True, center=False):
    c.fill = PatternFill('solid', fgColor=bg)
    c.font = Font(name=ARFONT if rtl else ENFONT, size=size, color=fg, bold=bold)
    c.alignment = align(rtl, center)
    if isinstance(c.value, str):
        c.data_type = 's'


def band(ws,row,last,value,bg=NAVY,fg=WHITE,size=15):
    ws.merge_cells(start_row=row,start_column=1,end_row=row,end_column=last)
    c=ws.cell(row,1,value);box(c,bg,fg,size,True)


def start(ws, cols, widths, end, print_title):
    ws.sheet_view.rightToLeft = True
    ws.sheet_view.showGridLines = False
    ws.sheet_view.zoomScale = 85 if cols>10 else 100
    ws.sheet_properties.outlinePr.summaryBelow = True
    ws.sheet_properties.pageSetUpPr.fitToPage = True
    ws.print_title_rows = print_title
    ws.print_options.horizontalCentered = True
    ws.page_setup.orientation = 'landscape'
    ws.page_setup.paperSize = ws.PAPERSIZE_A3
    ws.page_setup.fitToWidth, ws.page_setup.fitToHeight = 1,0
    ws.print_area = f'A1:{get_column_letter(cols)}{end}'
    ws.page_margins.left = ws.page_margins.right = 0.24
    ws.page_margins.top = ws.page_margins.bottom = 0.3
    for i,w in enumerate(widths,1): ws.column_dimensions[get_column_letter(i)].width = w


def specificity(ref):
    if not ref.strip() or ref=='[site practice]': return NONE
    return CLAUSE if re.search(r'^21 CFR [0-9]+\.[0-9]+|,\s*[0-9]|§\s*[0-9]',ref) else WHOLE


def row_height(ixs, row, floor=34):
    chunks = []
    for i in ixs:
        v = row[i] or ''
        limit = int(WIDTHS[i] * (0.88 if i in (11,12) else .73))
        n=1;cur=0
        for word in str(v).split():
            if cur and cur+len(word)+1>limit: n+=1;cur=0
            cur+=len(word)+1
        chunks.append(n)
    return max(floor, 15*max(chunks)+12)


def sources():
    for path in sorted((ROOT/'areas').glob('*.json')):
        a=json.loads(path.read_text(encoding='utf-8'))
        if 'area_code' in a:
            en=ROOT/'translations'/path.name
            side=json.loads(en.read_text(encoding='utf-8'))['items'] if en.exists() else {}
            yield a,side


def matrix(a, side):
    for it in a['items']:
        en1,en2 = it.get('text_en'),it.get('good_en')
        english = WGSRC if en1 and en2 else None
        if it['id'] in side and not english:
            en1,en2 = side[it['id']]['text_en'],side[it['id']]['good_en']; english = OURSRC
        tr=it['triggers']; ref=it['ref']; level=specificity(ref)
        desc = '، '.join(f'{TRIG.get(t,t)} ({t})' if t in TRIG else t for t in tr) or None
        yield (a['area_name_ar'],it['id'],it['text'],it['good'],it['sev'],'أساسي' if it['core'] else 'غير أساسي',
               'مشروط' if tr else 'غير مشروط',desc,ref,SUGGESTED if it.get('ref_suggested') else NONE if level==NONE else SOURCE,
               level,en1,en2,english)


def main(path):
    wb=Workbook(); summary=wb.active; summary.title='الملخص'
    area_totals=[]; total=Counter(); area_keys=[]
    for a,side in sources():
        code=a['area_code']; area_keys.append(code); ws=wb.create_sheet(code); rows=list(matrix(a,side)); count=Counter()
        start(ws,len(HEAD),WIDTHS,len(rows)+4,'1:4')
        ws.freeze_panes='C5'; ws.auto_filter.ref=f'A4:N{len(rows)+4}'
        band(ws,1,8,a['area_name_ar'],size=17)
        ws.merge_cells('I1:N1'); box(ws['I1'],NAVY,WHITE,13,True,False); ws['I1']=code
        band(ws,2,14,f'{len(rows)} بند · النص العربي والمرجع كما في ملفات الجولة · الإنجليزية متاحة في البنود المترجمة فقط',TINT,TEAL,11)
        ws.row_dimensions[1].height=33; ws.row_dimensions[2].height=26; ws.row_dimensions[3].height=8; ws.row_dimensions[4].height=25
        for j,name in enumerate(HEAD,1): box(ws.cell(4,j,name),TEAL,WHITE,11,True)
        for n,data in enumerate(rows,5):
            bg=WHITE if n%2 else TINT
            for j,val in enumerate(data,1): box(ws.cell(n,j,val),bg,INK,11,j==2,j not in (2,5,9,12,13),j in (5,6,7))
            ws.row_dimensions[n].height=row_height((0,2,3,7,8,9,10,11,12,13),data)
            count.update(['items',data[5],data[6],data[10]])
            if data[9]==SUGGESTED: count.update([SUGGESTED])
            if data[13]: count.update(['english'])
        total.update(count);area_totals.append((code,a['area_name_ar'],count))
    start(summary,10,(13,70,13,13,14,16,16,19,16,16),10+len(area_totals),'1:7')
    summary.freeze_panes='C8'
    summary.page_setup.fitToHeight = 1
    band(summary,1,10,'جولة | ملخص محتوى قوائم التفتيش',size=18)
    notes=[f'لقطة من محتوى التطبيق قبل دمج الترجمات الجديدة: {len(area_totals):,} منطقة، {total["items"]:,} بند.',
           'المراجع المقترحة منّا لم يراجعها مختص بشري. التصنيف هنا يصف شكل الاستشهاد، ولا يعني التحقق من انطباقه.',
           f'الإنجليزية ترجمة عمل وليست نص الدليل. تتضمن هذه اللقطة {total["english"]} بنداً بالإنجليزية، من النص المرفق أصلاً في WG.',
           '«بند محدد» يشمل رقم مادة أو قسم. «فصل أو ملحق فقط» يعني أنه لا يوجد رقم بند تحته. ‎[site practice]‎ يعني لا مرجع خارجي.']
    for i,note in enumerate(notes,2): band(summary,i,10,note,SAND if i in (3,4) else TINT,MUTED,11)
    for i,h in enumerate((36,26,26,26,26,8,25),1): summary.row_dimensions[i].height=h
    h=('كود المنطقة','اسم المنطقة','البنود','الأساسية','غير الأساسية','المشروطة',CLAUSE,WHOLE,NONE,'الإنجليزية')
    for i,k in enumerate(h,1): box(summary.cell(7,i,k),TEAL,WHITE,11,True)
    metrics=['items','أساسي','غير أساسي','مشروط',CLAUSE,WHOLE,NONE,'english']
    for n,(code,name,count) in enumerate(area_totals,8):
        bg=WHITE if n%2 else TINT
        for j,val in enumerate((code,name)+tuple(count[k] for k in metrics),1): box(summary.cell(n,j,val),bg,TEAL if j==1 else INK,11,j==1,j!=1,j==1 or j>=3)
        summary.row_dimensions[n].height=28
    n=8+len(area_totals)
    for j,val in enumerate(('الإجمالي',None)+tuple(total[k] for k in metrics),1): box(summary.cell(n,j,val),NAVY,WHITE,11,True,True,j>=3)
    summary.row_dimensions[n].height=28
    band(summary,n+2,10,f'عدد المراجع الموسومة «اقتراح منا»: {total[SUGGESTED]:,}.',TINT,MUTED,11)
    summary.row_dimensions[n+2].height=24
    wb.properties.title='جولة | محتوى قوائم التفتيش'
    wb.properties.creator='Jawla'
    wb.properties.description='Checklist data only. No inspections, marks, sessions or personal records.'
    wb.save(path)
    reread=load_workbook(path,read_only=False,data_only=True)
    assert reread.sheetnames == ['الملخص']+area_keys
    assert len(area_totals)==29 and total['items']==5046
    for a,side in sources():
        s=reread[a['area_code']]
        actual=list(s.values)[4:]
        assert actual==list(matrix(a,side)), a['area_code']
        assert s.sheet_view.rightToLeft and s['C5'].alignment.readingOrder==2
    assert total['items']==sum(total[n] for n in (CLAUSE,WHOLE,NONE))
    print(dict(total))


if __name__=='__main__': main(Path(sys.argv[1]))
