package com.rpg.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.rpg.world.MaintenanceManager;
import com.rpg.world.MaintenanceSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

public final class MaintenanceCommand {
    private MaintenanceCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("rpg")
                .then(Commands.literal("maintenance")
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .then(Commands.literal("on")
                        .executes(ctx -> enable(ctx, null))
                        .then(Commands.argument("reason", StringArgumentType.greedyString())
                            .executes(ctx -> enable(ctx, StringArgumentType.getString(ctx, "reason")))))
                    .then(Commands.literal("off")
                        .executes(MaintenanceCommand::disable))
                    .then(Commands.literal("status")
                        .executes(MaintenanceCommand::status))
                )
        );
    }

    private static int enable(CommandContext<CommandSourceStack> ctx, String reason) {
        CommandSourceStack source = ctx.getSource();
        ServerLevel level = source.getLevel();
        MaintenanceManager.setEnabled(level, true, reason);
        source.sendSuccess(() -> Component.literal("Modo mantenimiento ACTIVADO.").withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int disable(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        ServerLevel level = source.getLevel();
        MaintenanceManager.setEnabled(level, false, null);
        source.sendSuccess(() -> Component.literal("Modo mantenimiento DESACTIVADO.").withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int status(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        ServerLevel level = source.getLevel();
        boolean active = MaintenanceManager.isEnabled(level);
        String reason = MaintenanceManager.getReason(level);
        source.sendSuccess(() -> Component.literal("Mantenimiento: " + (active ? "ACTIVO" : "INACTIVO") + " | Motivo: " + reason), false);
        return 1;
    }
}