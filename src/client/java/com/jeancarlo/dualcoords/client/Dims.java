package com.jeancarlo.dualcoords.client;

import com.jeancarlo.dualcoords.data.CoordEntry;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class Dims {
    private Dims() {}

    public static String idOf(ResourceKey<Level> dim) {
        if (dim.equals(Level.OVERWORLD)) return CoordEntry.OVERWORLD;
        if (dim.equals(Level.NETHER)) return CoordEntry.NETHER;
        if (dim.equals(Level.END)) return CoordEntry.END;
        return dim.toString();
    }

    public static String labelKey(String id) {
        return switch (id) {
            case CoordEntry.OVERWORLD -> "dual-coords.dim.overworld";
            case CoordEntry.NETHER -> "dual-coords.dim.nether";
            case CoordEntry.END -> "dual-coords.dim.end";
            default -> "dual-coords.dim.other";
        };
    }

    public static ChatFormatting color(String id) {
        return switch (id) {
            case CoordEntry.OVERWORLD -> ChatFormatting.GREEN;
            case CoordEntry.NETHER -> ChatFormatting.RED;
            default -> ChatFormatting.LIGHT_PURPLE;
        };
    }
}
