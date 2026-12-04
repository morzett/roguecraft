#!/usr/bin/env python3
"""Erzeugt die Grafiken der Core-Mod aus den Quellen in tools/art/.

- Icons (16x16) und Hintergründe aus den Pixel-SVGs des Design-Sheets "Seelenuhr"
- Pixel-Schriften (Jersey 10, Silkscreen; beide SIL Open Font License) als Minecraft-Bitmap-Fonts

Aufruf:  python3 tools/gen-assets.py      (braucht Pillow und fonttools)
Die Ergebnisse landen in mod/src/main/resources/assets/roguecraft/ und werden eingecheckt.
"""
import json
import re
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont
from fontTools.ttLib import TTFont

ROOT = Path(__file__).resolve().parent.parent
ART = ROOT / "tools" / "art"
ASSETS = ROOT / "mod" / "src" / "main" / "resources" / "assets" / "roguecraft"

RECT = re.compile(r'<rect x="(\d+)" y="(\d+)" width="(\d+)" height="(\d+)" fill="#([0-9A-Fa-f]{6})"/>')
VIEWBOX = re.compile(r'viewBox="0 0 (\d+) (\d+)"')


def svg_to_png(src: Path, dst: Path):
    text = src.read_text()
    w, h = map(int, VIEWBOX.search(text).groups())
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    px = img.load()
    for x, y, rw, rh, color in RECT.findall(text):
        rgb = tuple(int(color[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
        for yy in range(int(y), int(y) + int(rh)):
            for xx in range(int(x), int(x) + int(rw)):
                px[xx, yy] = rgb
    dst.parent.mkdir(parents=True, exist_ok=True)
    img.save(dst)


CHARS = [chr(c) for c in range(33, 127)] + list("ÄÖÜäöüß·→×◆")


def build_font(ttf: Path, name: str, grid_units: int):
    """Rastert eine Pixel-TTF exakt auf ihr Pixelraster und baut daraus einen Bitmap-Font."""
    tt = TTFont(ttf)
    upm = tt["head"].unitsPerEm
    cmap = tt.getBestCmap()
    s = 8  # Hilfsauflösung: 8 Bildpunkte pro Schrift-Pixel, abgetastet wird die Zellenmitte
    font = ImageFont.truetype(str(ttf), upm / grid_units * s)
    ascent_px, _ = font.getmetrics()

    glyphs = {}
    top, bottom = 99, -99
    for ch in CHARS:
        if ord(ch) not in cmap:
            continue
        big = Image.new("L", (40 * s, 40 * s), 0)
        ImageDraw.Draw(big).text((8 * s, 8 * s), ch, font=font, fill=255)
        bbox = big.getbbox()
        if not bbox:
            continue
        cols = {}
        # Baseline liegt bei 8*s + ascent_px (in Hilfspixeln)
        base = 8 * s + ascent_px
        for gy in range(bbox[1] // s - 1, bbox[3] // s + 2):
            for gx in range(bbox[0] // s - 1, bbox[2] // s + 2):
                if big.getpixel((gx * s + s // 2, gy * s + s // 2)) > 127:
                    cols.setdefault(gx, set()).add(gy - base // s)
        if not cols:
            continue
        left = min(cols)
        pix = {(gx - left, gy) for gx, ys in cols.items() for gy in ys}
        glyphs[ch] = pix
        top = min(top, min(p[1] for p in pix))
        bottom = max(bottom, max(p[1] for p in pix))

    cell_w = max(max(p[0] for p in pix) for pix in glyphs.values()) + 1
    cell_h = bottom - top + 1
    ascent = -top  # Pixel oberhalb der Grundlinie
    per_row = 16
    chars = list(glyphs)
    rows = [chars[i:i + per_row] for i in range(0, len(chars), per_row)]
    sheet = Image.new("RGBA", (cell_w * per_row, cell_h * len(rows)), (0, 0, 0, 0))
    for r, row in enumerate(rows):
        for c, ch in enumerate(row):
            for x, y in glyphs[ch]:
                sheet.putpixel((c * cell_w + x, r * cell_h + (y - top)), (255, 255, 255, 255))
    out = ASSETS / "textures" / "font" / f"{name}.png"
    out.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(out)

    space_adv = round(tt["hmtx"]["space"][0] / grid_units) if "space" in tt["hmtx"].metrics else 4
    padded = ["".join(row) + "\u0000" * (per_row - len(row)) for row in rows]
    data = {
        "providers": [
            {"type": "space", "advances": {" ": space_adv}},
            {"type": "bitmap", "file": f"roguecraft:font/{name}.png", "height": cell_h, "ascent": ascent, "chars": padded},
        ]
    }
    (ASSETS / "font").mkdir(parents=True, exist_ok=True)
    (ASSETS / "font" / f"{name}.json").write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n")
    print(f"font {name}: {len(glyphs)} Zeichen, Zelle {cell_w}x{cell_h}, Ascent {ascent}, Space {space_adv}")


def main():
    for svg in sorted((ART / "icons").glob("*.svg")):
        svg_to_png(svg, ASSETS / "textures" / "gui" / "icon" / f"{svg.stem}.png")
    for svg in sorted((ART / "bg").glob("*.svg")):
        svg_to_png(svg, ASSETS / "textures" / "gui" / "bg" / f"{svg.stem}.png")
    build_font(ART / "fonts" / "Jersey10-Regular.ttf", "clock", 75)
    build_font(ART / "fonts" / "Silkscreen-Regular.ttf", "label", 125)


if __name__ == "__main__":
    main()
