# RogueCraft

Ein Minecraft-Modpack (1.21.1, NeoForge), das Minecraft in ein Action-Roguelike verwandelt:
Runs mit Timer, Seelenfunken und Level-ups, Wellen, Bosse und Stages von der Oberwelt über den Nether bis ins End.

Dieses Repo enthält **alles**: die eigene Core-Mod und die Liste aller Mods des Modpacks.

## Modpack spielen (Modrinth App)

1. Auf GitHub unter **Releases → „Neueste Version (main)“** die Datei `RogueCraft-x.y.z.mrpack` herunterladen.
2. In der Modrinth App: **+ (Instanz hinzufügen) → Aus Datei importieren** → die `.mrpack` auswählen.
3. **Einmalig das Auto-Update einschalten:** Instanz öffnen → **Einstellungen (Zahnrad) → Launch hooks → Pre-launch** und diese Zeile eintragen:

   ```
   "$INST_JAVA" -jar packwiz-installer-bootstrap.jar https://raw.githubusercontent.com/morzett/roguecraft/pack-dist/pack.toml
   ```

Ab dann prüft die Instanz bei jedem Spielstart, ob es eine neue Version gibt, und lädt nur geänderte Mods nach.
Welten und Einstellungen bleiben erhalten. Neu importieren musst du nur, wenn sich die NeoForge-Version ändert.

**Configs:** Was in `pack/config/` liegt, wird nur beim ersten Start installiert. Danach gehört die Datei dir,
und der Updater überschreibt sie nie. Configs, die nicht im Pack liegen, fasst der Updater sowieso nicht an.
Soll eine neue Version aus dem Pack doch übernommen werden, die Datei in der Instanz löschen; beim nächsten Start kommt die neue.

Das Auto-Update braucht ein **öffentliches** Repo, weil der Updater ohne GitHub-Login herunterlädt.
Pack und `.mrpack` werden bei jeder Änderung auf `main` automatisch neu gebaut.

## Aufbau

| Ordner | Inhalt |
| --- | --- |
| `mod/` | **RogueCraft Core**, die eigene Mod (Java, NeoForge ModDevGradle) |
| `pack/` | Das Modpack als [packwiz](https://packwiz.infra.link/)-Projekt: eine kleine Textdatei pro Mod |
| `tools/` | Hilfsskripte für den Export und die Tests |
| `.github/workflows/` | Der automatische Build auf GitHub |

## Was der automatische Build prüft

1. Die Core-Mod wird gebaut.
2. Test 1: Ein Minecraft-Server ohne Fenster startet nur mit der Core-Mod und führt die Spieltests aus.
3. Test 2: Derselbe Server startet mit allen Server-Mods des Modpacks, um Konflikte früh zu sehen.
4. Daraus entsteht die `.mrpack`-Datei für die Modrinth App.

## Für Entwickler

```bash
./gradlew :mod:build              # Mod bauen
./gradlew :mod:runClient          # Spiel mit der Mod starten
./gradlew :mod:runGameTestServer  # Spieltests ausführen
cd pack && packwiz modrinth add <slug>   # Mod zum Pack hinzufügen
./tools/export-pack.sh            # .mrpack bauen (nach dem Mod-Build)
```
