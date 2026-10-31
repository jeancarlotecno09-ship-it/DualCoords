package com.jeancarlo.dualcoords.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.file.Path;

/** Identificador del mundo/servidor actual, usado como nombre de archivo. */
public final class WorldKey {
    private WorldKey() {}

    public static String current(Minecraft client) {
        MinecraftServer server = client.getSingleplayerServer();
        if (server != null) {
            Path root = server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
            return "sp_" + sanitize(root.getFileName().toString());
        }
        ServerData data = client.getCurrentServer();
        if (data != null && data.ip != null) {
            return "mp_" + sanitize(data.ip);
        }
        return "unknown";
    }

    private static String sanitize(String s) {
        return s.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
