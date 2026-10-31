package com.jeancarlo.dualcoords.client.screen;

import com.jeancarlo.dualcoords.client.CoordStore;
import com.jeancarlo.dualcoords.client.Dims;
import com.jeancarlo.dualcoords.data.CoordEntry;
import com.jeancarlo.dualcoords.util.CoordMath;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class CoordsScreen extends Screen {

    private enum Sort {
        DISTANCE, NAME, NEWEST;

        Sort next() {
            return values()[(ordinal() + 1) % values().length];
        }

        Component label() {
            return Component.translatable("dual-coords.sort." + name().toLowerCase(Locale.ROOT));
        }
    }

    /** Se recuerda entre aperturas de la pantalla. */
    private static Sort sort = Sort.DISTANCE;

    private static final int TOP = 46;
    private static final int BOTTOM_MARGIN = 38;
    private static final int ROW_HEIGHT = 26;

    private final Screen parent;
    private String query = "";
    private EditBox search;
    private CoordList list;
    private Button copyButton;
    private Component status;
    private int statusTicks;

    public CoordsScreen(Screen parent) {
        super(Component.translatable("dual-coords.screen.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        // --- Buscador ---
        search = new EditBox(this.font, this.width / 2 - 110, 22, 220, 18,
                Component.translatable("dual-coords.screen.search"));
        search.setHint(Component.translatable("dual-coords.screen.search").withStyle(EditBox.SEARCH_HINT_STYLE));
        search.setMaxLength(64);
        search.setValue(query);
        search.setResponder(text -> {
            query = text;
            refresh();
        });
        addRenderableWidget(search);

        // --- Lista ---
        list = new CoordList(this.minecraft, this.width, this.height - TOP - BOTTOM_MARGIN, TOP, ROW_HEIGHT);
        addRenderableWidget(list);

        // --- Botones inferiores ---
        int y = this.height - 28;
        int x0 = this.width / 2 - 154;

        copyButton = addRenderableWidget(Button.builder(
                        Component.translatable("dual-coords.screen.copy"), b -> copySelected())
                .bounds(x0, y, 100, 20).build());

        addRenderableWidget(Button.builder(sort.label(), b -> {
                    sort = sort.next();
                    b.setMessage(sort.label());
                    refresh();
                })
                .bounds(x0 + 104, y, 100, 20).build());

        addRenderableWidget(Button.builder(
                        Component.translatable("dual-coords.screen.close"), b -> onClose())
                .bounds(x0 + 208, y, 100, 20).build());

        setInitialFocus(search);
        refresh();
    }

    private void refresh() {
        if (list == null) return;
        String q = query.trim().toLowerCase(Locale.ROOT);
        List<CoordEntry> filtered = CoordStore.all().stream()
                .filter(e -> q.isEmpty() || e.name.toLowerCase(Locale.ROOT).contains(q))
                .sorted(comparator())
                .toList();
        list.setEntries(filtered);
        updateButtons();
    }

    private static Comparator<CoordEntry> comparator() {
        return switch (sort) {
            case DISTANCE -> Comparator.<CoordEntry>comparingDouble(e -> {
                double d = distanceTo(e);
                return d < 0 ? Double.MAX_VALUE : d;
            });
            case NAME -> Comparator.comparing((CoordEntry e) -> e.name, String.CASE_INSENSITIVE_ORDER);
            case NEWEST -> Comparator.comparingLong((CoordEntry e) -> e.createdAt).reversed();
        };
    }

    private void updateButtons() {
        if (copyButton != null && list != null) {
            copyButton.active = list.getSelected() != null;
        }
    }

    private void copySelected() {
        CoordRow row = list.getSelected();
        if (row == null) return;
        String text = row.entry.x + " " + row.entry.y + " " + row.entry.z;
        this.minecraft.keyboardHandler.setClipboard(text);
        showStatus(Component.translatable("dual-coords.screen.copied", text));
    }

    private void showStatus(Component msg) {
        status = msg;
        statusTicks = 60; // ~3 segundos
    }

    @Override
    public void tick() {
        super.tick();
        if (statusTicks > 0 && --statusTicks == 0) status = null;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);

        g.centeredText(this.font, this.title, this.width / 2, 8, 0xFFFFFFFF);

        int midY = TOP + (this.height - TOP - BOTTOM_MARGIN) / 2 - 4;
        if (!CoordStore.isLoaded()) {
            g.centeredText(this.font, Component.translatable("dual-coords.screen.no_world"),
                    this.width / 2, midY, 0xFFAAAAAA);
        } else if (list.children().isEmpty()) {
            Component msg = query.isBlank()
                    ? Component.translatable("dual-coords.screen.empty")
                    : Component.translatable("dual-coords.screen.no_results", query.trim());
            g.centeredText(this.font, msg, this.width / 2, midY, 0xFFAAAAAA);
        }

        if (status != null) {
            g.centeredText(this.font, status, this.width / 2, this.height - 38, 0xFF55FF55);
        }
    }

    @Override
    public void onClose() {
        this.minecraft.setScreenAndShow(parent);
    }

    // ------------------------------------------------------------------
    // Distancia
    // ------------------------------------------------------------------

    private static boolean isCrossDimension(CoordEntry e) {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && !Dims.idOf(mc.level.dimension()).equals(e.dimension);
    }

    /**
     * Distancia horizontal en bloques desde el jugador.
     * Si la entrada es de la otra dimensión (Overworld <-> Nether) se convierte a la dimensión actual.
     * Devuelve -1 si no se puede comparar.
     */
    private static double distanceTo(CoordEntry e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return -1;

        String here = Dims.idOf(mc.level.dimension());
        double ex = e.x + 0.5;
        double ez = e.z + 0.5;

        if (!here.equals(e.dimension)) {
            if (here.equals(CoordEntry.OVERWORLD) && e.dimension.equals(CoordEntry.NETHER)) {
                ex = e.x * (double) CoordMath.RATIO;
                ez = e.z * (double) CoordMath.RATIO;
            } else if (here.equals(CoordEntry.NETHER) && e.dimension.equals(CoordEntry.OVERWORLD)) {
                ex = e.x / (double) CoordMath.RATIO;
                ez = e.z / (double) CoordMath.RATIO;
            } else {
                return -1;
            }
        }
        double dx = ex - mc.player.getX();
        double dz = ez - mc.player.getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }

    // ------------------------------------------------------------------
    // Lista
    // ------------------------------------------------------------------

    private class CoordList extends ObjectSelectionList<CoordRow> {
        CoordList(Minecraft mc, int width, int height, int y, int itemHeight) {
            super(mc, width, height, y, itemHeight);
        }

        @Override
        public int getRowWidth() {
            return Math.min(400, CoordsScreen.this.width - 40);
        }

        void setEntries(List<CoordEntry> entries) {
            replaceEntries(entries.stream().map(CoordRow::new).toList());
            setScrollAmount(0);
        }

        @Override
        public void setSelected(CoordRow row) {
            super.setSelected(row);
            updateButtons();
        }
    }

    private static class CoordRow extends ObjectSelectionList.Entry<CoordRow> {
        final CoordEntry entry;
        private final Component line2;
        private final String distance;

        CoordRow(CoordEntry e) {
            this.entry = e;

            MutableComponent l2 = Component.translatable(Dims.labelKey(e.dimension)).withStyle(Dims.color(e.dimension))
                    .append(Component.literal(": " + e.x + ", " + e.y + ", " + e.z).withStyle(ChatFormatting.GRAY));

            if (CoordEntry.OVERWORLD.equals(e.dimension)) {
                l2.append(Component.literal("  → ").withStyle(ChatFormatting.DARK_GRAY))
                  .append(Component.translatable("dual-coords.dim.nether").withStyle(ChatFormatting.DARK_RED))
                  .append(Component.literal(": " + CoordMath.toNether(e.x) + ", " + e.y + ", " + CoordMath.toNether(e.z))
                          .withStyle(ChatFormatting.DARK_GRAY));
            } else if (CoordEntry.NETHER.equals(e.dimension)) {
                l2.append(Component.literal("  → ").withStyle(ChatFormatting.DARK_GRAY))
                  .append(Component.translatable("dual-coords.dim.overworld").withStyle(ChatFormatting.DARK_GREEN))
                  .append(Component.literal(": " + CoordMath.toOverworld(e.x) + ", " + e.y + ", " + CoordMath.toOverworld(e.z))
                          .withStyle(ChatFormatting.DARK_GRAY));
            }
            this.line2 = l2;

            double d = distanceTo(e);
            this.distance = d < 0 ? "—" : (isCrossDimension(e) ? "≈" : "") + Math.round(d) + " m";
        }

        @Override
        public void extractContent(GuiGraphicsExtractor g, int mouseX, int mouseY, boolean hovered, float partialTick) {
            Font font = Minecraft.getInstance().font;
            int x = getContentX();
            int y = getContentY();

            g.text(font, entry.name, x, y + 1, 0xFFFFFFFF, true);
            g.text(font, distance, getContentRight() - font.width(distance), y + 1, 0xFFAAAAAA, true);
            g.text(font, line2, x, y + 12, 0xFFFFFFFF, true);
        }

        @Override
        public Component getNarration() {
            return Component.literal(entry.name);
        }
    }
}
