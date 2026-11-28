package com.rpg.command;

import com.mojang.brigadier.CommandDispatcher;
import com.rpg.world.BloodMoonManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerLevel;

public final class BloodMoonCommand {
    private BloodMoonCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("rpg")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("bloodmoon")
                    .then(Commands.literal("stop")
                        .executes(ctx -> {
                            CommandSourceStack source = ctx.getSource();
                            ServerLevel level = source.getLevel();
                            BloodMoonManager.deactivate(level);
                            return 1;
                        })))
        );
    }
}