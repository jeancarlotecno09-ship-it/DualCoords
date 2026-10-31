package com.jeancarlo.dualcoords.client;

import com.jeancarlo.dualcoords.DualCoords;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class KeyBinds {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(DualCoords.MOD_ID, "main"));

    public static KeyMapping sendCoords;
    public static KeyMapping openMenu;

    private KeyBinds() {}

    public static void register() {
        // 26.3+: SDL3 -> constantes de InputConstants (scancodes), ya no GLFW
        sendCoords = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.dual-coords.send_coords", InputConstants.KEY_J, CATEGORY));
        openMenu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.dual-coords.open_menu", InputConstants.KEY_K, CATEGORY));
    }
}
