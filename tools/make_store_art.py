import sys, math
from PIL import Image, ImageDraw, ImageFont, ImageFilter
store = sys.argv[1]
raw = store + '/raw/'
# --- screenshots: crop 2220x1080 -> 2160x1080 (max 2:1) ---
for i, f in enumerate(['l1', 'l2', 'l3', 'm_menu', 'm_lessons', 'm_quiz', 'm_car'], 1):
    im = Image.open(raw + f + '.png').convert('RGB')
    w, h = im.size
    nw = min(w, 2 * h)
    im.crop(((w - nw) // 2, 0, (w - nw) // 2 + nw, h)).save(f'{store}/screenshots/{i:02d}-{f}.png')
# --- icon 512 (same art as the adaptive launcher icon, viewport 14..94) ---
S = 2048; k = S / 80.0; o = 14
def P(x, y): return ((x - o) * k, (y - o) * k)
ic = Image.new('RGB', (S, S))
d = ImageDraw.Draw(ic)
for y in range(S):
    t = y / S
    d.line([(0, y), (S, y)], fill=(int(0x15 + (0x0D - 0x15) * t), int(0x65 + (0x27 - 0x65) * t), int(0xC0 + (0x47 - 0xC0) * t)))
d.polygon([P(42, 30), P(66, 30), P(86, 92), P(22, 92)], fill='#3A3F45')
for q in [[(53, 36), (55, 36), (55.6, 46), (52.4, 46)], [(52, 52), (56, 52), (57, 66), (51, 66)], [(50.6, 72), (57.4, 72), (58.6, 90), (49.4, 90)]]:
    d.polygon([P(*p) for p in q], fill='white')
cx, cy = P(54, 60)
d.ellipse([cx - 20 * k, cy - 20 * k, cx + 20 * k, cy + 20 * k], fill='white')
d.ellipse([cx - 14 * k, cy - 14 * k, cx + 14 * k, cy + 14 * k], fill='#3A3F45')
d.rectangle([P(36, 58), P(72, 63)], fill='white')
d.rectangle([P(51.5, 60), P(56.5, 74)], fill='white')
hx, hy = P(54, 60.5)
d.ellipse([hx - 5.5 * k, hy - 5.5 * k, hx + 5.5 * k, hy + 5.5 * k], fill='#D32F2F')
d.polygon([P(*p) for p in [(70, 20), (80, 20), (87, 27), (87, 37), (80, 44), (70, 44), (63, 37), (63, 27)]], fill='white')
d.polygon([P(*p) for p in [(70.8, 22), (79.2, 22), (85, 27.8), (85, 36.2), (79.2, 42), (70.8, 42), (65, 36.2), (65, 27.8)]], fill='#D32F2F')
f = ImageFont.truetype('C:/Windows/Fonts/segoeuib.ttf', int(6.2 * k))
x0, y0 = P(75, 32)
d.text((x0, y0), 'DUR', font=f, fill='white', anchor='mm')
ic.resize((512, 512), Image.LANCZOS).save(store + '/icon-512.png')
# --- feature graphic 1024x500 ---
bg = Image.open(raw + 'l1.png').convert('RGB')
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
fd.text((50, 375), 'Kuralları sesli öğreten 3D sürüş eğitimi', font=ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf', 28), fill='white')
fd.text((50, 415), '14 ders · sınav parkurları · Türk trafik kuralları', font=ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf', 24), fill=(200, 220, 240))
fg.convert('RGB').save(store + '/feature-1024x500.png')
print('ok')
