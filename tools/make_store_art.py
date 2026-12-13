import sys, math
from PIL import Image, ImageDraw, ImageFont, ImageFilter
store = sys.argv[1]
raw = store + '/raw/'
# --- screenshots: crop 2220x1080 -> 2160x1080 (max 2:1) ---
import glob, os
for old in glob.glob(store + '/screenshots/*.png'): os.remove(old)
for i, f in enumerate(['m_a2', 'a2_ride', 'a2_helmet', 'a2_gear', 'l1', 'm_b', 'a2_guide', 'a2_quiz'], 1):
    im = Image.open(raw + f + '.png').convert('RGB')
    w, h = im.size
    nw = min(w, 2 * h)
    im.crop(((w - nw) // 2, 0, (w - nw) // 2 + nw, h)).save(f'{store}/screenshots/{i:02d}-{f}.png')
# the icon (store/icon-512.png) is drawn by tools/make_icon.py
# --- feature graphic 1024x500 ---
bg = Image.open(raw + 'a2_ride.png').convert('RGB')
bw, bh = bg.size
sc = 1024 / bw
bg = bg.resize((1024, int(bh * sc)), Image.LANCZOS)
top = (bg.size[1] - 500) // 2
fg = bg.crop((0, top, 1024, top + 500))
ov = Image.new('RGBA', (1024, 500))
od = ImageDraw.Draw(ov)
for x in range(1024):
    a = int(max(0, 252 - x * 0.36))
    od.line([(x, 0), (x, 500)], fill=(8, 22, 45, a))
fg = Image.alpha_composite(fg.convert('RGBA'), ov)
fd = ImageDraw.Draw(fg)
ico = Image.open(store + '/icon-512.png').resize((120, 120), Image.LANCZOS)
m = Image.new('L', (120, 120), 0); ImageDraw.Draw(m).rounded_rectangle([0, 0, 119, 119], 26, fill=255)
fg.paste(ico, (48, 70), m)
fd.text((48, 215), 'Direksiyon Sınavı', font=ImageFont.truetype('C:/Windows/Fonts/segoeuib.ttf', 62), fill='white')
fd.text((48, 285), 'Simülatörü', font=ImageFont.truetype('C:/Windows/Fonts/segoeuib.ttf', 62), fill='#FFD54F')
fd.text((50, 375), 'B otomobil + A2 motosiklet · kask kamerası', font=ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf', 28), fill='white')
fd.text((50, 415), 'Pist sınavı · 14 ders · sınav parkurları · teori', font=ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf', 24), fill=(200, 220, 240))
fg.convert('RGB').save(store + '/feature-1024x500.png')
print('ok')
