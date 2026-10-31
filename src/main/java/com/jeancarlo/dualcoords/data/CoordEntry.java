package com.jeancarlo.dualcoords.data;

import java.util.UUID;

/** Una coordenada guardada. Campos públicos para serializar directo con Gson. */
public class CoordEntry {
    public static final String OVERWORLD = "minecraft:overworld";
    public static final String NETHER = "minecraft:the_nether";
    public static final String END = "minecraft:the_end";

    public String id;
    public String name;
    public int x;
    public int y;
    public int z;
    public String dimension;
    public long createdAt;
    /** true si esta coordenada es un portal del Nether (para el detector de enlaces). */
    public boolean portal;

    /** Requerido por Gson. */
    public CoordEntry() {}

    public CoordEntry(String name, int x, int y, int z, String dimension) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.x = x;
        this.y = y;
        this.z = z;
        this.dimension = dimension;
        this.createdAt = System.currentTimeMillis();
    }
}
