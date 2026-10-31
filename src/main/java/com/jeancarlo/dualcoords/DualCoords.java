package com.jeancarlo.dualcoords;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DualCoords implements ModInitializer {
    public static final String MOD_ID = "dual-coords";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Dual Coords cargado");
    }
}
