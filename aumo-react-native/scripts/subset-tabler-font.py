#!/usr/bin/env python3
"""Membuat subset assets/fonts/tabler_icons.ttf dari font Tabler lengkap milik app Kotlin.

Glyph diambil dari src/ui/icons/TablerIcons.ts (satu-satunya sumber ikon).
Jalankan ulang setiap menambah ikon baru di TablerIcons.ts:

    pip install fonttools
    python3 scripts/subset-tabler-font.py
"""
import re
import sys
from pathlib import Path

from fontTools import subset
from fontTools.ttLib import TTFont

root = Path(__file__).resolve().parent.parent
source = root.parent / "app/src/main/res/font/tabler_icons.ttf"
target = root / "assets/fonts/tabler_icons.ttf"
icons = (root / "src/ui/icons/TablerIcons.ts").read_text(encoding="utf-8")

codepoints = sorted({int(m, 16) for m in re.findall(r"'\\u([0-9a-fA-F]{4})'", icons)})
if not codepoints:
    sys.exit("Tidak ada glyph ditemukan di TablerIcons.ts")

cmap = TTFont(source).getBestCmap()
missing = [hex(c) for c in codepoints if c not in cmap]
if missing:
    sys.exit(f"Glyph tidak ada di font sumber: {missing}")

options = subset.Options()
options.layout_features = []
options.hinting = False
options.name_IDs = [1, 2, 3, 4, 6]
options.notdef_outline = True
font = subset.load_font(str(source), options)
subsetter = subset.Subsetter(options)
subsetter.populate(unicodes=codepoints)
subsetter.subset(font)
subset.save_font(font, str(target), options)
print(f"{len(codepoints)} glyph, {target.stat().st_size} byte")
