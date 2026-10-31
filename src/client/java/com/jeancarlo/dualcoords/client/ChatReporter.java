package com.jeancarlo.dualcoords.client;

import com.jeancarlo.dualcoords.util.CoordMath;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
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
            player.sendSystemMessage(currentLine("dual-coords.dim.overworld", ChatFormatting.GREEN, x, y, z));
            player.sendSystemMessage(convertedLine("dual-coords.dim.nether", ChatFormatting.RED,
                    CoordMath.toNether(x), y, CoordMath.toNether(z)));
        } else if (dim.equals(Level.NETHER)) {
            player.sendSystemMessage(currentLine("dual-coords.dim.nether", ChatFormatting.RED, x, y, z));
            player.sendSystemMessage(convertedLine("dual-coords.dim.overworld", ChatFormatting.GREEN,
                    CoordMath.toOverworld(x), y, CoordMath.toOverworld(z)));
        } else {
            String key = dim.equals(Level.END) ? "dual-coords.dim.end" : "dual-coords.dim.other";
            player.sendSystemMessage(currentLine(key, ChatFormatting.LIGHT_PURPLE, x, y, z));
            player.sendSystemMessage(Component.translatable("dual-coords.msg.no_conversion")
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
    }

    /** Línea de la posición actual: [Guardar] [Copiar] */
    private static Component currentLine(String dimKey, ChatFormatting color, int x, int y, int z) {
        return Component.literal("[Dual Coords] ").withStyle(ChatFormatting.GOLD)
                .append(Component.translatable(dimKey).withStyle(color))
                .append(Component.literal(coords(x, y, z)).withStyle(ChatFormatting.WHITE))
                .append(Component.literal("  "))
                .append(saveButton(x, y, z))
                .append(Component.literal(" "))
                .append(copyButton(x, y, z));
    }

    /** Línea convertida: solo [Copiar] */
    private static Component convertedLine(String dimKey, ChatFormatting color, int x, int y, int z) {
        return Component.literal("   → ").withStyle(ChatFormatting.DARK_GRAY)
                .append(Component.translatable(dimKey).withStyle(color))
                .append(Component.literal(coords(x, y, z)).withStyle(ChatFormatting.GRAY))
                .append(Component.literal("  "))
                .append(copyButton(x, y, z));
    }

    private static String coords(int x, int y, int z) {
        return String.format(": %d, %d, %d", x, y, z);
    }

    private static MutableComponent saveButton(int x, int y, int z) {
        String cmd = String.format("/dualcoords add %d %d %d %s", x, y, z, nextDefaultName());
        return Component.translatable("dual-coords.btn.save").withStyle(style -> style
                .withColor(ChatFormatting.AQUA)
                .withClickEvent(new ClickEvent.SuggestCommand(cmd))
                .withHoverEvent(new HoverEvent.ShowText(Component.translatable("dual-coords.hover.save"))));
    }

    private static MutableComponent copyButton(int x, int y, int z) {
        String text = x + " " + y + " " + z;
        return Component.translatable("dual-coords.btn.copy").withStyle(style -> style
                .withColor(ChatFormatting.YELLOW)
                .withClickEvent(new ClickEvent.CopyToClipboard(text))
                .withHoverEvent(new HoverEvent.ShowText(Component.translatable("dual-coords.hover.copy", text))));
    }

    /** "Ubicación N" que no choque con un nombre existente. */
    private static String nextDefaultName() {
        int n = CoordStore.all().size() + 1;
        String name;
        do {
            name = Component.translatable("dual-coords.default_name", n++).getString();
        } while (CoordStore.findByName(name).isPresent());
        return name;
    }
}
