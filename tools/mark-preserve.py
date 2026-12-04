"""Setzt in einer packwiz-index.toml bei allen Dateien unter config/ den Schalter preserve = true.

So werden Configs aus dem Pack nur beim ersten Mal installiert und danach nie überschrieben.
Aufruf: python3 tools/mark-preserve.py <pfad/zur/index.toml>
"""
import re
import sys

path = sys.argv[1]
text = open(path, encoding="utf-8").read()
blocks = text.split("[[files]]")
out = [blocks[0]]
for block in blocks[1:]:
    m = re.search(r'^file = "([^"]+)"', block, re.M)
    if m and m.group(1).startswith("config/") and "preserve = true" not in block:
        block = block.rstrip("\n") + "\npreserve = true\n\n"
    out.append(block)
open(path, "w", encoding="utf-8").write("[[files]]".join(out))
