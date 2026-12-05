# 391q Styles (Fabric, Minecraft 1.21.11)

Client-Mod mit Menü zum Wechseln von Texturstilen pro Kategorie (Kristalle, Rüstung, Werkzeuge, Feuer, Himmel ...). Taste **K** öffnet das Menü (in den Steuerungs-Einstellungen änderbar).

## Bauen

Voraussetzung: Java 21 und eine Internetverbindung.

    gradle wrapper        # einmalig, erzeugt gradlew
    ./gradlew build       # fertige Mod: build/libs/styles391q-0.1.0.jar

Zum Testen: `./gradlew runClient`. Die Versionen stehen in `gradle.properties`
(Loader, Loom, Fabric API) und sollten mit https://fabricmc.net/develop/ abgeglichen werden.

## Styles hinzufügen

Im Spielordner entsteht beim ersten Start `391q-styles/styles/`. Dort legst du Ordner so an:

    391q-styles/styles/<Kategorie>/<Stylename>/assets/minecraft/textures/...

Jeder Stylename-Ordner ist ein Mini-Ressourcenpaket (nur der `assets`-Ordner wird genutzt).
Beispiel: `391q-styles/styles/Crystal/Blau/assets/minecraft/textures/entity/end_crystal/end_crystal.png`

Im Menü: Kategorie wechseln, Style anklicken (wird sofort angewendet), Stern = Favorit,
Preset speichern/laden, alles zurücksetzen.

Die Mod erzeugt dabei das Paket `resourcepacks/391qStyles-Active` und lädt die Ressourcen neu.

## Hinweise

- Das Projekt wurde ohne Compiler-Test geschrieben. Falls Gradle Fehler meldet, liegt es meist an
  umbenannten Minecraft-Klassen in 1.21.11 (Menü-Klasse `StyleScreen`, Paket-Aktivierung in `StyleManager`).
- `PACK_FORMAT` in `StyleManager` steht auf 75 (1.21.11). Zeigt Minecraft das Paket als inkompatibel, dort anpassen.
- Vorschaubilder, Suchfeld und Hover-Zoom sind noch nicht enthalten.
- Nutze nur Styles, deren Texturen du selbst gemacht hast oder die du verwenden darfst.
