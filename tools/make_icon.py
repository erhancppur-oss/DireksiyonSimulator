"""App icon: white steering wheel whose lower spoke becomes a road (green gradient), with an orange motorcycle badge.
Writes adaptive launcher layers (mipmap-*dpi) and store/icon-512.png, and refreshes the
icon on the feature graphic.  Usage: python tools/make_icon.py <project root>"""
import sys, math
import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageChops

root = sys.argv[1]
TOP, BOT = (0x34, 0xD3, 0x99), (0x0F, 0x76, 0x6E)


def gradient(n):
    a, b = np.array(TOP, float), np.array(BOT, float)
    y, x = np.mgrid[0:n, 0:n]
    t = ((x + y) / (2.0 * (n - 1)))[..., None]
    return Image.fromarray((a + (b - a) * t).astype('uint8'))


def foreground(n, B):
    """RGBA layer n x n; the design square (side B) is centred."""
    o = (n - B) / 2
    cx, cy = n / 2, o + B * 0.47
    R, w = B * 0.31, int(B * 0.075)
    wm = Image.new('L', (n, n), 0); d = ImageDraw.Draw(wm)
    d.ellipse([cx - R, cy - R, cx + R, cy + R], outline=255, width=w)
    hr = B * 0.085
    d.ellipse([cx - hr, cy - hr, cx + hr, cy + hr], fill=255)
    for ang in (0, 180):
        a = math.radians(ang)
        d.line([(cx, cy), (cx + math.cos(a) * (R - w / 2), cy + math.sin(a) * (R - w / 2))], fill=255, width=int(w * 0.9))
    rm = Image.new('L', (n, n), 0)
    bottom = n  # road runs to the bottom edge of the layer
    slope = (B * 0.2 - B * 0.04) / (o + B - cy)
    hw = lambda y: B * 0.04 + (y - cy) * slope
    ImageDraw.Draw(rm).polygon([(cx - hw(cy), cy), (cx + hw(cy), cy), (cx + hw(bottom), bottom), (cx - hw(bottom), bottom)], fill=255)
    layer = Image.new('RGBA', (n, n), (0, 0, 0, 0))
    sh = ImageChops.lighter(wm, rm).filter(ImageFilter.GaussianBlur(B * 0.02)).point(lambda v: int(v * 0.3))
    dy = int(B * 0.015)
    sh = ImageChops.offset(sh, 0, dy)
    ImageDraw.Draw(sh).rectangle([0, 0, n, dy + 2], fill=0)   # offset() wraps the road's shadow to the top edge
    layer.paste((0, 40, 30, 255), (0, 0), sh)
    layer.paste((0x1F, 0x29, 0x37, 255), (0, 0), rm)
    layer.paste((255, 255, 255, 255), (0, 0), wm)
    d = ImageDraw.Draw(layer)
    span = o + B - cy
    for f0, f1 in [(0.29, 0.39), (0.50, 0.66), (0.80, 1.05)]:
        y0, y1 = cy + span * f0, cy + span * f1
        t0, t1 = B * (0.006 + 0.012 * f0), B * (0.006 + 0.012 * f1)
        d.polygon([(cx - t0, y0), (cx + t0, y0), (cx + t1, y1), (cx - t1, y1)], fill=(0xFD, 0xE0, 0x47, 255))
    d.ellipse([cx - B * 0.035, cy - B * 0.035, cx + B * 0.035, cy + B * 0.035], fill=(0x10, 0xB9, 0x81, 255))
    # motorcycle badge (class A2) on the upper right of the wheel
    bx, by, br = cx + R * 0.86, cy - R * 0.86, B * 0.118
    d.ellipse([bx - br - B * 0.012, by - br - B * 0.012, bx + br + B * 0.012, by + br + B * 0.012], fill=(255, 255, 255, 255))
    d.ellipse([bx - br, by - br, bx + br, by + br], fill=(0xF5, 0x7C, 0x00, 255))
    moto(d, bx, by + br * 0.06, br * 0.84)
    return layer


def moto(d, cx, cy, r):
    """White side-view motorcycle (facing right) centred at (cx, cy), about 2r wide."""
    W = (255, 255, 255, 255)
    wr, lw = r * 0.34, max(2, int(r * 0.11))
    for wx in (cx - r * 0.62, cx + r * 0.62):
        d.ellipse([wx - wr, cy + r * 0.3 - wr, wx + wr, cy + r * 0.3 + wr], outline=W, width=lw)
        d.ellipse([wx - wr * 0.22, cy + r * 0.3 - wr * 0.22, wx + wr * 0.22, cy + r * 0.3 + wr * 0.22], fill=W)
    pts = lambda l: [(cx + x * r, cy + y * r) for x, y in l]
    # tank + seat + tail
    d.polygon(pts([(-0.95, -0.12), (-0.3, -0.2), (-0.05, -0.42), (0.38, -0.44), (0.5, -0.2), (0.2, 0.05), (-0.55, 0.05)]), fill=W)
    # engine block and swingarm
    d.polygon(pts([(-0.2, 0.02), (0.25, 0.02), (0.2, 0.32), (-0.15, 0.32)]), fill=W)
    d.line(pts([(-0.62, 0.3), (-0.15, 0.1)]), fill=W, width=lw)
    # fork, handlebar and headlight
    d.line(pts([(0.62, 0.3), (0.42, -0.42)]), fill=W, width=lw)
    d.line(pts([(0.3, -0.58), (0.48, -0.5)]), fill=W, width=lw)
    d.ellipse([cx + r * 0.5, cy - r * 0.36, cx + r * 0.7, cy - r * 0.16], fill=W)


# store icon 512
S = 2048
ic = gradient(S).convert('RGBA')
ic.alpha_composite(foreground(S, S))
ic = ic.convert('RGB').resize((512, 512), Image.LANCZOS)
ic.save(root + '/store/icon-512.png')

# adaptive layers: 108dp canvas, the design sits inside the 66dp safe zone
res = root + '/app/src/main/res/'
for dpi, k in [('mdpi', 1), ('hdpi', 1.5), ('xhdpi', 2), ('xxhdpi', 3), ('xxxhdpi', 4)]:
    n = int(108 * k)
    big = 4 * n
    foreground(big, big * 62 / 108).resize((n, n), Image.LANCZOS).save(f'{res}mipmap-{dpi}/ic_launcher_foreground.png')
    gradient(n).save(f'{res}mipmap-{dpi}/ic_launcher_background.png')

# feature graphic: replace the icon tile
fp = root + '/store/feature-1024x500.png'
fg = Image.open(fp).convert('RGB')
m = Image.new('L', (480, 480), 0); ImageDraw.Draw(m).rounded_rectangle([0, 0, 479, 479], 104, fill=255)
fg.paste(ic.resize((120, 120), Image.LANCZOS), (48, 70), m.resize((120, 120), Image.LANCZOS))
fg.save(fp)
print('ok')
