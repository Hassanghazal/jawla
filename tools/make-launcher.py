#!/usr/bin/env python3
"""Draw the Jawla launcher mark, create Android layers and verify the composition with mask renders."""
from pathlib import Path
import io,sys,subprocess
from PIL import Image, ImageDraw, ImageColor, ImageChops


ROOT=Path(__file__).resolve().parent.parent/'res-jawla'
NS='http://schemas.android.com/apk/res/android'
# A magnifier that has checked its subject. The handle joins the ring toward the start corner.
ART=[('M39,61 L29,72','#82D7CB',6.4,.98),
     ('M73,48 A19,19 0 1 1 35,48 A19,19 0 1 1 73,48','#E8FCF3',5.3,1),
     ('M46,48 L52,54 L63,42','#9DE4CE',5.0,1),
     ('M69,30 Q76,32 78,39','#EACB85',3.8,.98)]
START,END='#143151','#166A6A'

def vector(monochrome=False):
    paths=[]
    for d,c,w,alpha in ART:
        if monochrome and c=='#EACB85':continue
        paths.append(f'  <path android:pathData="{d}" android:fillColor="@android:color/transparent" android:strokeColor="{ "#FFFFFFFF" if monochrome else c}" android:strokeWidth="{w}" android:strokeAlpha="{1 if monochrome else alpha}" android:strokeLineCap="round" android:strokeLineJoin="round"/>')
    return f'<vector xmlns:android="{NS}" android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">\n'+'\n'.join(paths)+'\n</vector>\n'


def render(mask, size):
    start='<svg xmlns="http://www.w3.org/2000/svg" width="108" height="108" viewBox="0 0 108 108">'
    def raster(body):
        data=(start+body+'</svg>').encode()
        return Image.open(io.BytesIO(subprocess.check_output(['convert','-background','none','-density','360','svg:-','-resize',f'{size}x{size}','png:-'],input=data))).convert('RGBA')
    paths=''
    for d,c,w,alpha in ART:paths+=f'<path d="{d}" stroke="{c}" stroke-width="{w}" stroke-opacity="{alpha}" fill="none" stroke-linecap="round" stroke-linejoin="round"/>'
    start_rgb=ImageColor.getrgb(START); end_rgb=ImageColor.getrgb(END)
    out=Image.new('RGBA',(size,size));out.putdata([tuple(round(f+(t-f)*(x+y)/(2*(size-1))) for f,t in zip(start_rgb,end_rgb))+(255,) for y in range(size) for x in range(size)])
    out.alpha_composite(raster(paths)); out.putalpha(ImageChops.multiply(out.getchannel('A'),raster(mask).getchannel('A')))
    return out


def main():
    d=ROOT/'drawable'
    (d/'ic_launcher_foreground.xml').write_text(vector(),encoding='utf-8')
    (d/'ic_launcher_monochrome.xml').write_text(vector(True),encoding='utf-8')
    (d/'ic_launcher_gradient.xml').write_text(f'<shape xmlns:android="{NS}" android:shape="rectangle"><gradient android:angle="315" android:startColor="{START}" android:endColor="{END}"/></shape>\n',encoding='utf-8')
    for api in (26,33):
        p=ROOT/f'mipmap-anydpi-v{api}';p.mkdir(exist_ok=True)
        layer='\n  <monochrome android:drawable="@drawable/ic_launcher_monochrome"/>' if api==33 else ''
        (p/'ic_launcher.xml').write_text(f'<adaptive-icon xmlns:android="{NS}">\n  <background android:drawable="@drawable/ic_launcher_gradient"/>\n  <foreground android:drawable="@drawable/ic_launcher_foreground"/>{layer}\n</adaptive-icon>\n',encoding='utf-8')
    rounded='<rect x="13" y="13" width="82" height="82" rx="17"/>'
    circle='<circle cx="54" cy="54" r="41"/>'
    squircle='<path d="M54 12 C87 12 96 21 96 54 S87 96 54 96 S12 87 12 54 S21 12 54 12Z"/>'
    for density,size in {'mdpi':48,'hdpi':72,'xhdpi':96,'xxhdpi':144,'xxxhdpi':192}.items():
        image=render(rounded,size*3)
        # Preserve a small safe fallback border without the adaptive icon's overscan padding.
        off=int(size*3*8/108); image=image.crop((off,off,size*3-off,size*3-off))
        image.resize((size,size), Image.Resampling.LANCZOS).save(ROOT/f'mipmap-{density}'/'ic_launcher.png')
    if len(sys.argv)>1:
        page=Image.new('RGB',(770,340),'#EAF1F4');draw=ImageDraw.Draw(page)
        for i,(name,mask) in enumerate((('Circle',circle),('Squircle',squircle),('Rounded square',rounded))):
            large=render(mask,230);small=render(mask,54)
            x=12+i*255
            page.paste(large,(x+10,0),large);page.paste(small,(x+98,225),small)
            draw.text((x+102,304),name,fill='#143151')
        page.save(sys.argv[1])

if __name__=='__main__': main()
