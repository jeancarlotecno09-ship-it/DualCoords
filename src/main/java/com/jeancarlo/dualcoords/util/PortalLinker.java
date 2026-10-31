package com.jeancarlo.dualcoords.util;

import com.jeancarlo.dualcoords.data.CoordEntry;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simula el enlace de portales de Java Edition entre los portales GUARDADOS:
 *  - Se convierte la posición a la otra dimensión (÷8 / ×8).
 *  - Se buscan portales en un cuadrado de ±16 (llegando al Nether) o ±128 (llegando al Overworld).
 *  - Se elige el más cercano (distancia 3D), desempate por Y más baja.
 *  - Si no hay ninguno, el juego crearía uno nuevo.
 */
public final class PortalLinker {
    public static final int RADIUS_IN_NETHER = 16;
    public static final int RADIUS_IN_OVERWORLD = 128;

    public enum Status { LINKED, CONFLICT, NO_PARTNER }

    /**
     * @param link       portal con el que enlaza (null si NO_PARTNER)
     * @param linkBack   portal al que regresa 'link' (null si 'link' no tiene pareja)
     * @param targetX/Y/Z punto exacto de llegada en la otra dimensión
     */
    public record Result(Status status, CoordEntry link, CoordEntry linkBack,
                         int targetX, int targetY, int targetZ, String targetDim, int radius) {}

    private PortalLinker() {}

    /** Analiza todos los portales Overworld/Nether. Clave = id de la entrada. */
    public static Map<String, Result> analyze(List<CoordEntry> all) {
        List<CoordEntry> portals = all.stream()
                .filter(e -> e.portal && isLinkable(e.dimension))
                .toList();

        Map<String, CoordEntry> linkOf = new HashMap<>();
        for (CoordEntry p : portals) {
            CoordEntry l = findLink(p, portals);
            if (l != null) linkOf.put(p.id, l);
        }

        Map<String, Result> results = new HashMap<>();
        for (CoordEntry p : portals) {
            boolean toNether = CoordEntry.OVERWORLD.equals(p.dimension);
            int tx = toNether ? CoordMath.toNether(p.x) : CoordMath.toOverworld(p.x);
            int tz = toNether ? CoordMath.toNether(p.z) : CoordMath.toOverworld(p.z);
            String tDim = toNether ? CoordEntry.NETHER : CoordEntry.OVERWORLD;
            int radius = toNether ? RADIUS_IN_NETHER : RADIUS_IN_OVERWORLD;

            CoordEntry link = linkOf.get(p.id);
            Status status;
            CoordEntry back = null;
            if (link == null) {
                status = Status.NO_PARTNER;
            } else {
                back = linkOf.get(link.id);
                status = (back == p) ? Status.LINKED : Status.CONFLICT;
            }
            results.put(p.id, new Result(status, link, back, tx, p.y, tz, tDim, radius));
        }
        return results;
    }

    private static boolean isLinkable(String dim) {
        return CoordEntry.OVERWORLD.equals(dim) || CoordEntry.NETHER.equals(dim);
    }

    private static CoordEntry findLink(CoordEntry from, List<CoordEntry> portals) {
        boolean toNether = CoordEntry.OVERWORLD.equals(from.dimension);
        String destDim = toNether ? CoordEntry.NETHER : CoordEntry.OVERWORLD;
        int tx = toNether ? CoordMath.toNether(from.x) : CoordMath.toOverworld(from.x);
        int tz = toNether ? CoordMath.toNether(from.z) : CoordMath.toOverworld(from.z);
        int ty = from.y;
        int r = toNether ? RADIUS_IN_NETHER : RADIUS_IN_OVERWORLD;

        return portals.stream()
                .filter(q -> destDim.equals(q.dimension))
                .filter(q -> Math.abs(q.x - tx) <= r && Math.abs(q.z - tz) <= r)
                .min(Comparator.<CoordEntry>comparingLong(q -> distSqr(q, tx, ty, tz))
                        .thenComparingInt(q -> q.y))
                .orElse(null);
    }

    private static long distSqr(CoordEntry q, int x, int y, int z) {
        long dx = q.x - x, dy = q.y - y, dz = q.z - z;
        return dx * dx + dy * dy + dz * dz;
    }
}
