package com.jeancarlo.dualcoords.client;

import com.jeancarlo.dualcoords.DualCoords;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public class DualCoordsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBinds.register();
        DualCoordsCommands.register();

        // Cargar/descargar las coordenadas del mundo o servidor al entrar/salir
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                CoordStore.load(WorldKey.current(client)));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                CoordStore.unload());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (KeyBinds.sendCoords.consumeClick()) {
                ChatReporter.sendCurrentCoords(client);
            }
        });

        DualCoords.LOGGER.info("Dual Coords cliente inicializado");
    }
}
