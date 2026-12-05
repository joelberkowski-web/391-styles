package dev.styles391q;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/** Einfaches Menue: Kategorie waehlen, Style anklicken, Favorit-Stern, Presets. */
public class StyleScreen extends Screen {
    private final Screen parent;
    private final StyleConfig cfg = StyleConfig.load();
    private final Map<String, List<String>> data = StyleManager.scan();
    private final List<String> categories = new ArrayList<>(data.keySet());

    private int catIndex = 0;
    private int page = 0;
    private int presetIndex = 0;

    public StyleScreen(Screen parent) {
        super(Component.translatable("screen.styles391q.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        build();
    }

    private void build() {
        clearWidgets();
        int cx = this.width / 2;

        if (!categories.isEmpty()) {
            if (catIndex >= categories.size()) catIndex = 0;
            final String cat = categories.get(catIndex);

            addRenderableWidget(Button.builder(
                    Component.translatable("screen.styles391q.category", cat),
                    b -> {
                        catIndex = (catIndex + 1) % categories.size();
                        page = 0;
                        build();
                    }).bounds(cx - 100, 28, 200, 20).build());

            List<String> entries = new ArrayList<>();
            entries.add(null); // null = Vanilla
            entries.addAll(data.get(cat));

            int perPage = Math.max(3, (this.height - 54 - 28 - 28) / 24);
            int pages = (entries.size() + perPage - 1) / perPage;
            if (page >= pages) page = 0;
            int from = page * perPage;
            int to = Math.min(entries.size(), from + perPage);
            String active = cfg.selected.get(cat);

            for (int i = from; i < to; i++) {
                final String style = entries.get(i);
                int y = 54 + (i - from) * 24;

                Component label = style == null
                        ? Component.translatable("screen.styles391q.vanilla")
                        : Component.literal(style);
                if (Objects.equals(style, active)) {
                    label = Component.literal("> ").append(label);
                }
                addRenderableWidget(Button.builder(label, b -> {
                    select(cat, style);
                    build();
                }).bounds(cx - 100, y, 170, 20).build());

                if (style != null) {
                    final String key = cat + "/" + style;
                    boolean fav = cfg.favorites.contains(key);
                    addRenderableWidget(Button.builder(
                            Component.literal(fav ? "★" : "☆"),
                            b -> {
                                if (!cfg.favorites.remove(key)) cfg.favorites.add(key);
                                cfg.save();
                                build();
                            }).bounds(cx + 74, y, 26, 20).build());
                }
            }

            int ny = 54 + (to - from) * 24 + 2;
            Button prev = Button.builder(Component.translatable("screen.styles391q.prev"),
                    b -> { page--; build(); }).bounds(cx - 100, ny, 98, 20).build();
            prev.active = page > 0;
            addRenderableWidget(prev);

            Button next = Button.builder(Component.translatable("screen.styles391q.next"),
                    b -> { page++; build(); }).bounds(cx + 2, ny, 98, 20).build();
            next.active = page < pages - 1;
            addRenderableWidget(next);
        }

        // untere Leiste
        int by = this.height - 28;
        int bx = cx - 205;

        addRenderableWidget(Button.builder(Component.translatable("screen.styles391q.save_preset"), b -> {
            cfg.presets.put("preset" + (cfg.presets.size() + 1), new TreeMap<>(cfg.selected));
            cfg.save();
            build();
        }).bounds(bx, by, 98, 20).build());

        List<String> presetNames = new ArrayList<>(cfg.presets.keySet());
        Component presetLabel = Component.translatable("screen.styles391q.load_preset",
                presetNames.isEmpty()
                        ? Component.translatable("screen.styles391q.no_preset")
                        : Component.literal(presetNames.get(presetIndex % presetNames.size())));
        Button load = Button.builder(presetLabel, b -> {
            String name = presetNames.get(presetIndex % presetNames.size());
            Map<String, String> p = cfg.presets.get(name);
            cfg.selected = p == null ? new TreeMap<>() : new TreeMap<>(p);
            presetIndex++;
            cfg.save();
            StyleManager.apply(cfg);
            build();
        }).bounds(bx + 104, by, 98, 20).build();
        load.active = !presetNames.isEmpty();
        addRenderableWidget(load);

        addRenderableWidget(Button.builder(Component.translatable("screen.styles391q.reset"), b -> {
            cfg.selected.clear();
            cfg.save();
            StyleManager.apply(cfg);
            build();
        }).bounds(bx + 208, by, 98, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("screen.styles391q.done"),
                b -> onClose()).bounds(bx + 312, by, 98, 20).build());
    }

    private void select(String cat, String style) {
        if (style == null) {
            cfg.selected.remove(cat);
        } else {
            cfg.selected.put(cat, style);
        }
        cfg.save();
        StyleManager.apply(cfg);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(this.font, this.title, this.width / 2, 12, 0xFFFFFFFF);
        if (categories.isEmpty()) {
            g.drawCenteredString(this.font,
                    Component.translatable("screen.styles391q.empty", StyleManager.stylesDir().toString()),
                    this.width / 2, this.height / 2, 0xFFAAAAAA);
        }
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }
}
