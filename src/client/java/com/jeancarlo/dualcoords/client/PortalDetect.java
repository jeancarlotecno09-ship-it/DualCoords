package com.jeancarlo.dualcoords.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

public final class PortalDetect {
    private static final int R = 2;

    private PortalDetect() {}

    /** true si hay bloques de portal del Nether a 2 bloques o menos de (x, y, z) en la dimensión actual. */
    public static boolean isNearPortal(int x, int y, int z) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        for (int dx = -R; dx <= R; dx++) {
            for (int dy = -R; dy <= R; dy++) {
                for (int dz = -R; dz <= R; dz++) {
                    if (mc.level.getBlockState(new BlockPos(x + dx, y + dy, z + dz)).is(Blocks.NETHER_PORTAL)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
