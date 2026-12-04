#!/usr/bin/env bash
# Baut die Modrinth-Datei (.mrpack) aus dem Ordner pack/ – inklusive der frisch gebauten Core-Mod.
# Voraussetzung: ./gradlew :mod:build ist gelaufen und packwiz ist installiert.
set -euo pipefail
cd "$(dirname "$0")/.."
VERSION=$(grep '^mod_version=' gradle.properties | cut -d= -f2)
WORK=$(mktemp -d)
cp -r pack/. "$WORK/"
cp "mod/build/libs/roguecraft-${VERSION}.jar" "$WORK/mods/"
(cd "$WORK" && packwiz refresh && packwiz modrinth export -o pack.mrpack)
mkdir -p build
cp "$WORK/pack.mrpack" "build/RogueCraft-${VERSION}.mrpack"
echo "Fertig: build/RogueCraft-${VERSION}.mrpack"
