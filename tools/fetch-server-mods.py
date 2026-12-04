"""Lädt alle Mods aus pack/mods, die auf dem Server laufen, in einen Ordner.

Damit prüft der Build, ob RogueCraft Core zusammen mit dem ganzen Modpack startet.
Aufruf: python3 tools/fetch-server-mods.py <zielordner>
"""
import glob
import sys
import tomllib
import urllib.request
from pathlib import Path

target = Path(sys.argv[1])
target.mkdir(parents=True, exist_ok=True)
for f in sorted(glob.glob("pack/mods/*.pw.toml")):
    data = tomllib.load(open(f, "rb"))
    if data.get("side") == "client":
        print(f"überspringe (nur Client): {data['filename']}")
        continue
    print(f"lade: {data['filename']}")
    req = urllib.request.Request(data["download"]["url"], headers={"User-Agent": "roguecraft-ci"})
    with urllib.request.urlopen(req) as r:
        (target / data["filename"]).write_bytes(r.read())
