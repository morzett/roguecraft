#!/usr/bin/env bash
# Baut aus pack/ zwei Dinge, jeweils mit der frisch gebauten Core-Mod:
#   build/pack-dist/                 fertiges Pack für das Auto-Update (wird auf den Branch "pack-dist" gelegt)
#   build/RogueCraft-<version>.mrpack  Datei zum Import in die Modrinth App, inkl. Updater
# Voraussetzung: ./gradlew :mod:build ist gelaufen und packwiz ist installiert.
# Optional: packwiz-installer-bootstrap.jar im Hauptordner, dann landet der Updater in der .mrpack.
set -euo pipefail
cd "$(dirname "$0")/.."
VERSION=$(grep '^mod_version=' gradle.properties | cut -d= -f2)
DIST=build/pack-dist
rm -rf "$DIST" && mkdir -p "$DIST"

# 1) Pack für das Auto-Update
cp -r pack/. "$DIST/"
cp "mod/build/libs/roguecraft-${VERSION}.jar" "$DIST/mods/"
(cd "$DIST" && packwiz refresh)
# Configs aus dem Pack werden nur beim ersten Mal installiert ("preserve").
# Danach gehören sie dir: Der Updater überschreibt sie nicht mehr.
python3 tools/mark-preserve.py "$DIST/index.toml"
(cd "$DIST" && packwiz refresh)

# 2) .mrpack = dasselbe Pack + Updater im Instanz-Ordner
WORK=$(mktemp -d)
cp -r "$DIST/." "$WORK/"
if [ -f packwiz-installer-bootstrap.jar ]; then
  cp packwiz-installer-bootstrap.jar "$WORK/"
fi
(cd "$WORK" && packwiz refresh && packwiz modrinth export -o pack.mrpack)
cp "$WORK/pack.mrpack" "build/RogueCraft-${VERSION}.mrpack"
echo "Fertig: $DIST und build/RogueCraft-${VERSION}.mrpack"
