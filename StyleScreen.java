package de.dancestyles;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StyleScreen extends Screen {
    private record Category(String id, Item item, boolean extra) {
        String label() { return Component.translatable("dancestyles.cat." + id).getString(); }
    }

    private static final List<Category> ALL = List.of(
            c("crystals", Items.END_CRYSTAL), c("pearls", Items.ENDER_PEARL), c("totems", Items.TOTEM_OF_UNDYING),
            c("gapples", Items.GOLDEN_APPLE), c("xp", Items.EXPERIENCE_BOTTLE), c("obsidian", Items.OBSIDIAN),
            c("anchors", Items.RESPAWN_ANCHOR), c("glowstone", Items.GLOWSTONE), c("cobwebs", Items.COBWEB),
            c("netherite_sword", Items.NETHERITE_SWORD), c("diamond_sword", Items.DIAMOND_SWORD),
            c("netherite_axe", Items.NETHERITE_AXE), c("diamond_axe", Items.DIAMOND_AXE),
            c("netherite_pickaxe", Items.NETHERITE_PICKAXE), c("diamond_pickaxe", Items.DIAMOND_PICKAXE),
            c("maces", Items.MACE), c("wind_charges", Items.WIND_CHARGE),
            x("shields", Items.SHIELD), x("elytra", Items.ELYTRA),
            x("netherite_armor", Items.NETHERITE_CHESTPLATE), x("diamond_armor", Items.DIAMOND_CHESTPLATE));

    private static Category c(String id, Item i) { return new Category(id, i, false); }
    private static Category x(String id, Item i) { return new Category(id, i, true); }

    // Platzhalter-Farben. Schritt 2 ersetzt sie durch Styles aus den Packs.
    private static final int[] COLORS = {0x333333, 0x6A3FBF, 0xB03030, 0xC07020, 0xB0A020, 0x30A040, 0x2090A0, 0x3050B0};

    private final Map<String, Integer> pending = new HashMap<>(StyleConfig.INSTANCE.selected);
    private Category current = ALL.get(0);
    private boolean extras;
    private int scroll;
    private String search = "";
    private String message = "";

    public StyleScreen() { super(Component.literal("Dance Styles")); }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Cosmetics"), b -> later()).bounds(96, 6, 70, 18).build());
        addRenderableWidget(Button.builder(Component.translatable("dancestyles.upload"), b -> later()).bounds(170, 6, 90, 18).build());
        EditBox box = new EditBox(font, width - 108, 6, 100, 18, Component.translatable("dancestyles.search"));
        box.setHint(Component.translatable("dancestyles.search"));
        box.setValue(search);
        box.setResponder(s -> { search = s; scroll = 0; });
        addRenderableWidget(box);

        addRenderableWidget(Button.builder(Component.literal("Items"), b -> tab(false)).bounds(8, 30, 48, 16).build());
        addRenderableWidget(Button.builder(Component.literal("Extras"), b -> tab(true)).bounds(58, 30, 48, 16).build());

        addRenderableWidget(new AbstractSliderButton(width - 128, 30, 120, 16, Component.empty(),
                (StyleConfig.INSTANCE.handSize - 50) / 150.0) {
            { updateMessage(); }
            @Override protected void updateMessage() {
                setMessage(Component.translatable("dancestyles.size", 50 + (int) Math.round(value * 150)));
            }
            @Override protected void applyValue() {
                StyleConfig.INSTANCE.handSize = 50 + (int) Math.round(value * 150);
            }
        });

        addRenderableWidget(Button.builder(Component.translatable("dancestyles.reset"), b -> { pending.clear(); apply(); })
                .bounds(width - 198, height - 24, 110, 18).build());
        addRenderableWidget(Button.builder(Component.translatable("dancestyles.apply"), b -> apply())
                .bounds(width - 84, height - 24, 76, 18).build());
    }

    private void later() { message = Component.translatable("dancestyles.later").getString(); }
    private void tab(boolean e) { extras = e; scroll = 0; }

    private void apply() {
        StyleConfig.INSTANCE.selected = new HashMap<>(pending);
        StyleConfig.save();
        message = Component.translatable("dancestyles.saved").getString();
    }

    private List<Category> visible() {
        String q = search.toLowerCase();
        return ALL.stream().filter(k -> k.extra == extras && k.label().toLowerCase().contains(q)).toList();
    }

    private int rows() { return Math.max(1, (height - 80) / 18); }
    private int columns() { return Math.max(1, (width - 122) / 52); }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fillGradient(0, 0, width, height, 0xE0102418, 0xE0241410);
        g.fill(4, 50, 110, height - 28, 0x60000000);
        for (int i = 0; i < width; i += 14) {
            g.fill(i, 1, i + 3, 4, (i / 14) % 2 == 0 ? 0xFFE04040 : 0xFF40C060);
        }
        long t = System.currentTimeMillis() / 40;
        for (int i = 0; i < 40; i++) {
            int sx = (i * 97) % Math.max(1, width);
            int sy = (int) ((t * (1 + i % 3) / 2 + i * 53) % Math.max(1, height));
            g.fill(sx, sy, sx + 2, sy + 2, 0x90FFFFFF);
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        g.drawString(font, "§c§lDance §a§lStyles", 8, 11, 0xFFFFFFFF);

        List<Category> list = visible();
        for (int i = 0; i < rows() && i + scroll < list.size(); i++) {
            Category k = list.get(i + scroll);
            int y = 52 + i * 18;
            if (k == current) g.fill(4, y, 110, y + 18, 0x80B03030);
            g.renderItem(new ItemStack(k.item), 8, y + 1);
            g.drawString(font, font.plainSubstrByWidth(k.label(), 80), 28, y + 5, 0xFFDDDDDD);
        }

        g.drawString(font, current.label() + " · " + COLORS.length + " Styles", 116, 35, 0xFFFFFFFF);
        int chosen = pending.getOrDefault(current.id, 0);
        for (int i = 0; i < COLORS.length; i++) {
            int x = 116 + (i % columns()) * 52;
            int y = 52 + (i / columns()) * 52;
            if (i == chosen) g.fill(x - 1, y - 1, x + 49, y + 49, 0xFFFFFFFF);
            g.fill(x, y, x + 48, y + 48, 0xFF000000 | COLORS[i]);
            g.pose().pushMatrix();
            g.pose().translate(x + 8, y + 8);
            g.pose().scale(2f, 2f);
            g.renderItem(new ItemStack(current.item), 0, 0);
            g.pose().popMatrix();
            if (i == 0) g.drawString(font, "Standard", x + 2, y + 39, 0xFFFFFFFF);
            if (i == chosen) g.drawString(font, "✔", x + 39, y + 2, 0xFF55FF55);
        }

        long active = pending.values().stream().filter(v -> v != 0).count();
        g.drawString(font, Component.translatable("dancestyles.active", active).getString() + "  " + message,
                8, height - 18, 0xFFAAAAAA);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        if (event.button() != 0) return false;
        double mx = event.x(), my = event.y();
        List<Category> list = visible();
        int row = (int) (my - 52) / 18;
        if (mx >= 4 && mx < 110 && my >= 52 && row < rows() && row + scroll < list.size()) {
            current = list.get(row + scroll);
            return true;
        }
        for (int i = 0; i < COLORS.length; i++) {
            int x = 116 + (i % columns()) * 52;
            int y = 52 + (i / columns()) * 52;
            if (mx >= x && mx < x + 48 && my >= y && my < y + 48) {
                pending.put(current.id, i);
                if (doubleClick) apply();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        if (mx < 110) {
            scroll = Math.max(0, Math.min(scroll - (int) Math.signum(v), visible().size() - rows()));
            return true;
        }
        return super.mouseScrolled(mx, my, h, v);
    }

    @Override
    public void onClose() {
        StyleConfig.save(); // speichert auch den Regler
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
