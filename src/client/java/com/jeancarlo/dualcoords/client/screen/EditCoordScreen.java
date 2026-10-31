package com.jeancarlo.dualcoords.client.screen;

import com.jeancarlo.dualcoords.client.ChatReporter;
import com.jeancarlo.dualcoords.client.CoordStore;
import com.jeancarlo.dualcoords.client.Dims;
import com.jeancarlo.dualcoords.client.PortalDetect;
import com.jeancarlo.dualcoords.data.CoordEntry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/** Formulario para crear o editar una coordenada. editing == null -> crear. */
public class EditCoordScreen extends Screen {
    private static final int FIELD_W = 150;
    private static final int INVALID_COLOR = 0xFFFF5555;

    private final Screen parent;
    private final CoordEntry editing;

    // Valores actuales (sobreviven a un resize, que vuelve a llamar init())
    private String name;
    private String xs;
    private String ys;
    private String zs;
    private String dimension;
    private boolean portal;

    private EditBox nameBox;
    private EditBox xBox;
    private EditBox yBox;
    private EditBox zBox;
    private Button saveButton;
    private Component error;

    private EditCoordScreen(Screen parent, CoordEntry editing, String name, int x, int y, int z,
                            String dimension, boolean portal) {
        super(Component.translatable(editing == null ? "dual-coords.edit.title_new" : "dual-coords.edit.title_edit"));
        this.parent = parent;
        this.editing = editing;
        this.name = name;
        this.xs = String.valueOf(x);
        this.ys = String.valueOf(y);
        this.zs = String.valueOf(z);
        this.dimension = dimension;
        this.portal = portal;
    }

    /** Nuevo: prellenado con la posición y dimensión actuales (+ autodetección de portal). */
    public static EditCoordScreen create(Screen parent) {
        Minecraft mc = Minecraft.getInstance();
        int x = 0, y = 64, z = 0;
        String dim = CoordEntry.OVERWORLD;
        boolean portal = false;
        if (mc.player != null && mc.level != null) {
            BlockPos p = mc.player.blockPosition();
            x = p.getX();
            y = p.getY();
            z = p.getZ();
            dim = Dims.idOf(mc.level.dimension());
            portal = PortalDetect.isNearPortal(x, y, z);
        }
        return new EditCoordScreen(parent, null, ChatReporter.nextDefaultName(), x, y, z, dim, portal);
    }

    /** Editar una entrada existente. */
    public static EditCoordScreen edit(Screen parent, CoordEntry entry) {
        return new EditCoordScreen(parent, entry, entry.name, entry.x, entry.y, entry.z,
                entry.dimension, entry.portal);
    }

    private int top() {
        return this.height / 2 - 80;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = top();
        int fx = cx - 40;

        nameBox = field(fx, top, 64, name, v -> name = v);
        xBox = field(fx, top + 24, 12, xs, v -> xs = v);
        yBox = field(fx, top + 48, 12, ys, v -> ys = v);
        zBox = field(fx, top + 72, 12, zs, v -> zs = v);

        addRenderableWidget(Button.builder(dimLabel(), b -> {
                    dimension = nextDim(dimension);
                    b.setMessage(dimLabel());
                })
                .bounds(fx, top + 96, FIELD_W, 20).build());

        addRenderableWidget(Button.builder(portalLabel(), b -> {
                    portal = !portal;
                    b.setMessage(portalLabel());
                })
                .bounds(fx, top + 120, FIELD_W, 20).build());

        saveButton = addRenderableWidget(Button.builder(
                        Component.translatable("dual-coords.edit.save"), b -> save())
                .bounds(cx - 102, top + 154, 100, 20).build());

        addRenderableWidget(Button.builder(
                        Component.translatable("dual-coords.edit.cancel"), b -> onClose())
                .bounds(cx + 2, top + 154, 100, 20).build());

        setInitialFocus(nameBox);
        validate();
    }

    private EditBox field(int x, int y, int maxLen, String value, Consumer<String> onChange) {
        EditBox box = new EditBox(this.font, x, y, FIELD_W, 18, Component.empty());
        box.setMaxLength(maxLen);
        box.setValue(value);
        box.setResponder(v -> {
            onChange.accept(v);
            validate();
        });
        return addRenderableWidget(box);
    }

    // ------------------------------------------------------------------
    // Dimensión / Portal
    // ------------------------------------------------------------------

    private Component dimLabel() {
        return Component.translatable(Dims.labelKey(dimension)).withStyle(Dims.color(dimension));
    }

    private Component portalLabel() {
        return portal
                ? Component.translatable("dual-coords.edit.portal.yes").withStyle(ChatFormatting.LIGHT_PURPLE)
                : Component.translatable("dual-coords.edit.portal.no").withStyle(ChatFormatting.GRAY);
    }

    private static String nextDim(String current) {
        return switch (current) {
            case CoordEntry.OVERWORLD -> CoordEntry.NETHER;
            case CoordEntry.NETHER -> CoordEntry.END;
            default -> CoordEntry.OVERWORLD;
        };
    }

    // ------------------------------------------------------------------
    // Validación y guardado
    // ------------------------------------------------------------------

    private static Integer parse(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void mark(EditBox box, boolean valid) {
        if (box != null) box.setTextColor(valid ? EditBox.DEFAULT_TEXT_COLOR : INVALID_COLOR);
    }

    private boolean validate() {
        String n = name.trim();
        Integer x = parse(xs), y = parse(ys), z = parse(zs);

        boolean nameEmpty = n.isEmpty();
        boolean nameTaken = !nameEmpty && CoordStore.findByName(n).filter(e -> e != editing).isPresent();

        mark(nameBox, !nameEmpty && !nameTaken);
        mark(xBox, x != null);
        mark(yBox, y != null);
        mark(zBox, z != null);

        if (nameEmpty) {
            error = Component.translatable("dual-coords.edit.error.name_empty");
        } else if (nameTaken) {
            error = Component.translatable("dual-coords.msg.name_exists", n);
        } else if (x == null || y == null || z == null) {
            error = Component.translatable("dual-coords.edit.error.number");
        } else {
            error = null;
        }

        boolean ok = error == null;
        if (saveButton != null) saveButton.active = ok;
        return ok;
    }

    private void save() {
        if (!validate() || !CoordStore.isLoaded()) return;

        String n = name.trim();
        int x = parse(xs), y = parse(ys), z = parse(zs);

        if (editing != null) {
            editing.name = n;
            editing.x = x;
            editing.y = y;
            editing.z = z;
            editing.dimension = dimension;
            editing.portal = portal;
            CoordStore.markDirty();
        } else {
            CoordEntry e = new CoordEntry(n, x, y, z, dimension);
            e.portal = portal;
            CoordStore.add(e);
        }
        onClose();
    }

    // ------------------------------------------------------------------
    // Render
    // ------------------------------------------------------------------

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);

        int cx = this.width / 2;
        int top = top();
        int lx = cx - 102;
        int labelColor = 0xFFA0A0A0;

        g.centeredText(this.font, this.title, cx, top - 24, 0xFFFFFFFF);

        g.text(this.font, Component.translatable("dual-coords.edit.name"), lx, top + 5, labelColor, true);
        g.text(this.font, "X", lx, top + 29, labelColor, true);
        g.text(this.font, "Y", lx, top + 53, labelColor, true);
        g.text(this.font, "Z", lx, top + 77, labelColor, true);
        g.text(this.font, Component.translatable("dual-coords.edit.dimension"), lx, top + 102, labelColor, true);
        g.text(this.font, Component.translatable("dual-coords.edit.portal"), lx, top + 126, labelColor, true);

        if (error != null) {
            g.centeredText(this.font, error, cx, top + 182, INVALID_COLOR);
        }
    }

    @Override
    public void onClose() {
        this.minecraft.setScreenAndShow(parent);
    }
}
