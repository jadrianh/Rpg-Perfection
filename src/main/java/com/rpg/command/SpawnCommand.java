package com.rpg.command;

import com.mojang.brigadier.CommandDispatcher;
import com.rpg.handler.SpawnTeleportHandler;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

/**
 * Comando /spawn accesible para cualquier jugador (OP o no).
 * Inicia un contador de 5 segundos que se cancela si el jugador se mueve o recibe daño.
 */
public final class SpawnCommand {

    private SpawnCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("spawn")
                .requires(CommandSourceStack::isPlayer)
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    return SpawnTeleportHandler.requestTeleport(player) ? 1 : 0;
                })
        );
    }
}
