package com.jeancarlo.dualcoords.client;

import com.jeancarlo.dualcoords.DualCoords;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class DualCoordsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBinds.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (KeyBinds.sendCoords.consumeClick()) {
                ChatReporter.sendCurrentCoords(client);
            }
        });

        DualCoords.LOGGER.info("Dual Coords cliente inicializado");
    }
}
