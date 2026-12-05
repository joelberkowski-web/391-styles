package dev.styles391q;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/** Gespeicherte Auswahl: aktive Styles je Kategorie, Favoriten und Presets. */
public final class StyleConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Kategorie -> Style-Ordnername. Fehlt ein Eintrag, gilt Vanilla. */
    public Map<String, String> selected = new TreeMap<>();
    /** Eintraege der Form "kategorie/style". */
    public Set<String> favorites = new TreeSet<>();
    /** Preset-Name -> (Kategorie -> Style). */
    public Map<String, Map<String, String>> presets = new TreeMap<>();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("391q-styles.json");
    }

    public static StyleConfig load() {
        try (Reader r = Files.newBufferedReader(file())) {
            StyleConfig c = GSON.fromJson(r, StyleConfig.class);
            if (c != null) {
                if (c.selected == null) c.selected = new TreeMap<>();
                if (c.favorites == null) c.favorites = new TreeSet<>();
                if (c.presets == null) c.presets = new TreeMap<>();
                return c;
            }
        } catch (IOException | JsonParseException ignored) {
            // keine oder kaputte Datei: mit leerer Konfiguration starten
        }
        return new StyleConfig();
    }

    public void save() {
        try (Writer w = Files.newBufferedWriter(file())) {
            GSON.toJson(this, w);
        } catch (IOException e) {
            StyleManager.LOGGER.error("Konfiguration konnte nicht gespeichert werden", e);
        }
    }
}
