#!/usr/bin/env python3
"""
Generator ikon launcher Ular Tangga (fallback pra-Android 8 / API <26).

Menggambar ikon gaya kartun yang sama dengan vektor
(res/drawable/ic_launcher.xml): latar kuning membulat, ular hijau
bergelombang berkepala, dan tangga kayu. Hasil PNG diletakkan di
android/app/src/main/res/mipmap-<densitas>/ic_launcher.png dan
ic_launcher_round.png.

Pemakaian:
    python3 tools/make_launcher_icons.py

Butuh: Pillow (python3 -m pip install pillow).
Ikon adaptif (Android 8+) tetap memakai vektor di
res/mipmap-anydpi-v26/; skrip ini hanya menyediakan PNG untuk API 24-25.
"""

import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "android", "app", "src", "main", "res")

# nama folder density -> ukuran piksel launcher (48dp mdpi dst.)
DENSITIES = {
    "mdpi": 48,
    "hdpi": 72,
    "xhdpi": 96,
    "xxhdpi": 144,
    "xxxhdpi": 192,
}

# Palet (selaras dengan res/values/colors.xml dan vektor ikon)
BG = (247, 201, 72, 255)
SNAKE_BODY = (95, 163, 92, 255)
SNAKE_HEAD = (111, 191, 115, 255)
EYE_WHITE = (255, 255, 255, 255)
EYE_BLACK = (51, 38, 26, 255)
TONGUE = (229, 86, 75, 255)
RAIL = (141, 90, 43, 255)
RUNG = (198, 146, 94, 255)


def cubic(p0, p1, p2, p3, steps=16):
    """Sampel kurva bezier kubik dari p0 ke p3."""
    pts = []
    for i in range(steps + 1):
        t = i / steps
        u = 1 - t
        x = u ** 3 * p0[0] + 3 * u * u * t * p1[0] + 3 * u * t * t * p2[0] + t ** 3 * p3[0]
        y = u ** 3 * p0[1] + 3 * u * u * t * p1[1] + 3 * u * t * t * p2[1] + t ** 3 * p3[1]
        pts.append((x, y))
    return pts


def draw_icon(size: int) -> Image.Image:
    k = size / 108.0
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    def sc(pt):
        return (pt[0] * k, pt[1] * k)

    # Latar kuning membulat.
    box = tuple(v * k for v in (8, 8, 100, 100))
    try:
        d.rounded_rectangle(box, radius=20 * k, fill=BG)
    except AttributeError:
        d.rectangle(box, fill=BG)

    # Tubuh ular: dua segmen kurva (digambar dulu, kepala menutup ujungnya).
    seg1 = cubic((30, 80), (41, 71), (28, 63), (38, 55))
    seg2 = cubic((38, 55), (47, 48), (36, 41), (47, 34))
    body = [sc(p) for p in seg1 + seg2[1:]]
    d.line(body, fill=SNAKE_BODY, width=max(2, round(8 * k)), joint="curve")

    # Kepala ular.
    hc = sc((48, 28.5))
    hr = 9.5 * k
    d.ellipse((hc[0] - hr, hc[1] - hr, hc[0] + hr, hc[1] + hr), fill=SNAKE_HEAD)
    for eye in ((45.5, 26.2), (52.7, 26.2)):
        ec = sc(eye)
        er = 2.3 * k
        d.ellipse((ec[0] - er, ec[1] - er, ec[0] + er, ec[1] + er), fill=EYE_WHITE)
        pr = 1.15 * k
        d.ellipse((ec[0] - pr, ec[1] - pr, ec[0] + pr, ec[1] + pr), fill=EYE_BLACK)

    # Lidah merah bercabang.
    w = max(1, round(1.6 * k))
    d.line([sc((57, 30)), sc((63, 28.5))], fill=TONGUE, width=w)
    d.line([sc((57, 31.5)), sc((63, 33))], fill=TONGUE, width=w)

    # Tangga kayu: dua rel + anak tangga.
    rw = max(1, round(3.4 * k))
    d.line([sc((63, 82)), sc((79, 36))], fill=RAIL, width=rw)
    d.line([sc((69, 84)), sc((85, 38))], fill=RAIL, width=rw)
    gw = max(1, round(2.6 * k))
    rungs = [
        ((65.2, 76.5), (71.4, 78.6)),
        ((67.2, 70.9), (73.4, 73.0)),
        ((69.2, 65.3), (75.4, 67.4)),
        ((71.2, 59.7), (77.4, 61.8)),
        ((73.2, 54.1), (79.4, 56.2)),
        ((75.2, 48.5), (81.4, 50.6)),
    ]
    for a, b in rungs:
        d.line([sc(a), sc(b)], fill=RUNG, width=gw)

    return img


def main():
    for density, px in DENSITIES.items():
        folder = os.path.join(RES, f"mipmap-{density}")
        os.makedirs(folder, exist_ok=True)
        icon = draw_icon(px)
        for name in ("ic_launcher.png", "ic_launcher_round.png"):
            icon.save(os.path.join(folder, name))
        print(f"OK {density}: {px}x{px}")


if __name__ == "__main__":
    main()
