package com.jeancarlo.dualcoords.util;

/**
 * Conversión de coordenadas Overworld <-> Nether (ratio vanilla 8:1).
 * Solo X y Z se escalan; Y se mantiene.
 */
public final class CoordMath {
    public static final int RATIO = 8;

    private CoordMath() {}

    /** Overworld -> Nether: X/Z ÷ 8, redondeando hacia abajo como vanilla (-340 -> -43). */
    public static int toNether(int coord) {
        return Math.floorDiv(coord, RATIO);
    }

    /** Nether -> Overworld: X/Z × 8. */
    public static int toOverworld(int coord) {
        return coord * RATIO;
    }
}
