package dev.styles391q;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.PackRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Liest Style-Ordner und baut daraus ein aktives Ressourcenpaket.
 *
 * Ordnerstruktur im Spielverzeichnis:
 *   391q-styles/styles/<kategorie>/<style>/assets/...   (wie ein Mini-Ressourcenpaket)
 *
 * Beim Anwenden werden die gewaehlten Styles in resourcepacks/391qStyles-Active kopiert,
 * das Paket wird aktiviert und die Ressourcen neu geladen.
 */
public final class StyleManager {
    public static final Logger LOGGER = LoggerFactory.getLogger("391q-styles");

    public static final String PACK_FOLDER = "391qStyles-Active";
    public static final String PACK_ID = "file/" + PACK_FOLDER;
    /** Ressourcenpaket-Format fuer 1.21.11; bei Problemen im Spiel pruefen. */
    private static final int PACK_FORMAT = 75;

    private StyleManager() {}

    public static Path stylesDir() {
        return FabricLoader.getInstance().getGameDir().resolve("391q-styles").resolve("styles");
    }

    private static Path packDir() {
        return FabricLoader.getInstance().getGameDir().resolve("resourcepacks").resolve(PACK_FOLDER);
    }

    public static void ensureFolders() {
        try {
            Files.createDirectories(stylesDir());
        } catch (IOException e) {
            LOGGER.error("Style-Ordner konnte nicht angelegt werden", e);
        }
    }

    /** Kategorie -> Liste der Style-Namen. */
    public static Map<String, List<String>> scan() {
        Map<String, List<String>> result = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        Path root = stylesDir();
        if (!Files.isDirectory(root)) return result;

        try (Stream<Path> cats = Files.list(root)) {
            cats.filter(Files::isDirectory).forEach(cat -> {
                List<String> names = new ArrayList<>();
                try (Stream<Path> styles = Files.list(cat)) {
                    styles.filter(Files::isDirectory)
                            .map(p -> p.getFileName().toString())
                            .sorted(String.CASE_INSENSITIVE_ORDER)
                            .forEach(names::add);
                } catch (IOException e) {
                    LOGGER.warn("Kategorie nicht lesbar: {}", cat, e);
                }
                if (!names.isEmpty()) result.put(cat.getFileName().toString(), names);
            });
        } catch (IOException e) {
            LOGGER.warn("Styles nicht lesbar", e);
        }
        return result;
    }

    public static void apply(StyleConfig cfg) {
        try {
            Path pack = packDir();
            deleteRecursively(pack);
            Files.createDirectories(pack);
            Files.writeString(pack.resolve("pack.mcmeta"),
                    "{\"pack\":{\"description\":\"391q Styles (active)\",\"pack_format\":" + PACK_FORMAT + "}}");

            Path root = stylesDir().toAbsolutePath().normalize();
            for (Map.Entry<String, String> e : new TreeMap<>(cfg.selected).entrySet()) {
                Path assets = root.resolve(e.getKey()).resolve(e.getValue()).resolve("assets").normalize();
                // Schutz gegen manipulierte Config-Eintraege wie "../..":
                if (!assets.startsWith(root) || !Files.isDirectory(assets)) continue;
                copyTree(assets, pack.resolve("assets"));
            }
        } catch (IOException ex) {
            LOGGER.error("Styles konnten nicht angewendet werden", ex);
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            PackRepository repo = mc.getResourcePackRepository();
            repo.reload();
            List<String> selected = new ArrayList<>(repo.getSelectedIds());
            if (!selected.contains(PACK_ID)) {
                selected.add(PACK_ID);
                repo.setSelected(selected);
                mc.options.updateResourcePacks(repo);
            }
            mc.reloadResourcePacks();
        });
    }

    private static void copyTree(Path src, Path dst) throws IOException {
        try (Stream<Path> walk = Files.walk(src)) {
            for (Path p : (Iterable<Path>) walk::iterator) {
                Path target = dst.resolve(src.relativize(p).toString());
                if (Files.isDirectory(p)) {
                    Files.createDirectories(target);
                } else {
                    Files.createDirectories(target.getParent());
                    Files.copy(p, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    private static void deleteRecursively(Path dir) throws IOException {
        if (!Files.exists(dir)) return;
        try (Stream<Path> walk = Files.walk(dir)) {
            for (Path p : (Iterable<Path>) walk.sorted(Comparator.reverseOrder())::iterator) {
                Files.delete(p);
            }
        }
    }
}
