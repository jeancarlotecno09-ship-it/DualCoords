package com.jeancarlo.dualcoords.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.jeancarlo.dualcoords.DualCoords;
import com.jeancarlo.dualcoords.data.CoordEntry;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** Carga/guarda las coordenadas del mundo o servidor actual en config/dual-coords/<worldKey>.json */
public final class CoordStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = new TypeToken<List<CoordEntry>>() {}.getType();
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("dual-coords");

    private static final List<CoordEntry> entries = new ArrayList<>();
    private static Path currentFile;

    private CoordStore() {}

    public static void load(String worldKey) {
        entries.clear();
        currentFile = DIR.resolve(worldKey + ".json");
        if (Files.exists(currentFile)) {
            try (Reader r = Files.newBufferedReader(currentFile, StandardCharsets.UTF_8)) {
                List<CoordEntry> loaded = GSON.fromJson(r, LIST_TYPE);
                if (loaded != null) entries.addAll(loaded);
            } catch (Exception e) {
                DualCoords.LOGGER.error("No se pudo leer {}", currentFile, e);
            }
        }
        DualCoords.LOGGER.info("Dual Coords: {} coordenadas cargadas ({})", entries.size(), worldKey);
    }

    public static void unload() {
        entries.clear();
        currentFile = null;
    }

    public static boolean isLoaded() {
        return currentFile != null;
    }

    public static List<CoordEntry> all() {
        return Collections.unmodifiableList(entries);
    }

    public static Optional<CoordEntry> findByName(String name) {
        return entries.stream().filter(e -> e.name.equalsIgnoreCase(name)).findFirst();
    }

    public static void add(CoordEntry entry) {
        entries.add(entry);
        save();
    }

    public static boolean remove(String id) {
        boolean removed = entries.removeIf(e -> e.id.equals(id));
        if (removed) save();
        return removed;
    }

    /** Llamar después de modificar los campos de una entrada existente. */
    public static void markDirty() {
        save();
    }

    private static void save() {
        if (currentFile == null) return;
        try {
            Files.createDirectories(DIR);
            Path tmp = currentFile.resolveSibling(currentFile.getFileName() + ".tmp");
            try (Writer w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                GSON.toJson(entries, LIST_TYPE, w);
            }
            try {
                Files.move(tmp, currentFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, currentFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            DualCoords.LOGGER.error("No se pudo guardar {}", currentFile, e);
        }
    }
}
