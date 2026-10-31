package com.jeancarlo.dualcoords.client;

import com.jeancarlo.dualcoords.util.CoordMath;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class ChatReporter {
    private ChatReporter() {}

    public static void sendCurrentCoords(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null) return;

        BlockPos pos = player.blockPosition();
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        ResourceKey<Level> dim = client.level.dimension();

        if (dim.equals(Level.OVERWORLD)) {
            player.sendSystemMessage(line("dual-coords.dim.overworld", ChatFormatting.GREEN, x, y, z, true));
            player.sendSystemMessage(line("dual-coords.dim.nether", ChatFormatting.RED,
                    CoordMath.toNether(x), y, CoordMath.toNether(z), false));
        } else if (dim.equals(Level.NETHER)) {
            player.sendSystemMessage(line("dual-coords.dim.nether", ChatFormatting.RED, x, y, z, true));
            player.sendSystemMessage(line("dual-coords.dim.overworld", ChatFormatting.GREEN,
                    CoordMath.toOverworld(x), y, CoordMath.toOverworld(z), false));
        } else {
            String key = dim.equals(Level.END) ? "dual-coords.dim.end" : "dual-coords.dim.other";
            player.sendSystemMessage(line(key, ChatFormatting.LIGHT_PURPLE, x, y, z, true));
            player.sendSystemMessage(Component.translatable("dual-coords.msg.no_conversion")
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
    }

    private static Component line(String dimKey, ChatFormatting color, int x, int y, int z, boolean current) {
        MutableComponent prefix = current
                ? Component.literal("[Dual Coords] ").withStyle(ChatFormatting.GOLD)
                : Component.literal("   → ").withStyle(ChatFormatting.DARK_GRAY);

        return prefix
                .append(Component.translatable(dimKey).withStyle(color))
                .append(Component.literal(String.format(": X %d  Y %d  Z %d", x, y, z))
                        .withStyle(current ? ChatFormatting.WHITE : ChatFormatting.GRAY));
    }
}
