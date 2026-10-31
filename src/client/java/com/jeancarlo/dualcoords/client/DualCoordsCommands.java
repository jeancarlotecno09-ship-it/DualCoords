package com.jeancarlo.dualcoords.client;

import com.jeancarlo.dualcoords.data.CoordEntry;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class DualCoordsCommands {
    private DualCoordsCommands() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommands.literal("dualcoords")
                        // /dualcoords save <nombre>  -> posición actual
                        .then(ClientCommands.literal("save")
                                .then(ClientCommands.argument("name", StringArgumentType.greedyString())
                                        .executes(ctx -> {
                                            Minecraft mc = Minecraft.getInstance();
                                            if (mc.player == null) return notInWorld(ctx.getSource());
                                            BlockPos p = mc.player.blockPosition();
                                            return saveAt(ctx.getSource(), StringArgumentType.getString(ctx, "name"),
                                                    p.getX(), p.getY(), p.getZ());
                                        })))
                        // /dualcoords add <x> <y> <z> <nombre>  -> coordenadas dadas, dimensión actual
                        .then(ClientCommands.literal("add")
                                .then(ClientCommands.argument("x", IntegerArgumentType.integer())
                                        .then(ClientCommands.argument("y", IntegerArgumentType.integer())
                                                .then(ClientCommands.argument("z", IntegerArgumentType.integer())
                                                        .then(ClientCommands.argument("name", StringArgumentType.greedyString())
                                                                .executes(ctx -> saveAt(ctx.getSource(),
                                                                        StringArgumentType.getString(ctx, "name"),
                                                                        IntegerArgumentType.getInteger(ctx, "x"),
                                                                        IntegerArgumentType.getInteger(ctx, "y"),
                                                                        IntegerArgumentType.getInteger(ctx, "z"))))))))
                        // /dualcoords list
                        .then(ClientCommands.literal("list")
                                .executes(ctx -> list(ctx.getSource())))));
    }

    private static int notInWorld(FabricClientCommandSource src) {
        src.sendError(Component.translatable("dual-coords.msg.not_in_world"));
        return 0;
    }

    private static int saveAt(FabricClientCommandSource src, String rawName, int x, int y, int z) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || !CoordStore.isLoaded()) return notInWorld(src);

        String name = rawName.trim();
        if (CoordStore.findByName(name).isPresent()) {
            src.sendError(Component.translatable("dual-coords.msg.name_exists", name));
            return 0;
        }
        String dim = Dims.idOf(mc.level.dimension());
        CoordEntry entry = new CoordEntry(name, x, y, z, dim);
        entry.portal = PortalDetect.isNearPortal(x, y, z);
        CoordStore.add(entry);

        String key = entry.portal ? "dual-coords.msg.saved_portal" : "dual-coords.msg.saved";
        src.sendFeedback(Component.literal("[Dual Coords] ").withStyle(ChatFormatting.GOLD)
                .append(Component.translatable(key, name).withStyle(ChatFormatting.GREEN)));
        return 1;
    }

    private static int list(FabricClientCommandSource src) {
        List<CoordEntry> all = CoordStore.all();
        if (all.isEmpty()) {
            src.sendFeedback(Component.translatable("dual-coords.msg.list_empty").withStyle(ChatFormatting.GRAY));
            return 1;
        }
        src.sendFeedback(Component.literal("[Dual Coords] ").withStyle(ChatFormatting.GOLD)
                .append(Component.translatable("dual-coords.msg.list_header", all.size()).withStyle(ChatFormatting.YELLOW)));

        for (CoordEntry e : all) {
            src.sendFeedback(Component.literal(" • ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(Component.literal(e.name).withStyle(ChatFormatting.WHITE))
                    .append(Component.literal(" — ").withStyle(ChatFormatting.DARK_GRAY))
                    .append(Component.translatable(Dims.labelKey(e.dimension)).withStyle(Dims.color(e.dimension)))
                    .append(Component.literal(String.format(": %d, %d, %d", e.x, e.y, e.z))
                            .withStyle(ChatFormatting.GRAY)));
        }
        return 1;
    }
}
