package com.rpg.dungeon.network;

import com.rpg.RpgPerfection;
import com.rpg.dungeon.data.DungeonDefinition;
import com.rpg.dungeon.loader.DungeonRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class DungeonServerNetcode {

    public static void registerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(StartDungeonC2SPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> handleStartDungeon(player, payload));
        });
    }

    private static void handleStartDungeon(ServerPlayer player, StartDungeonC2SPayload payload) {
        // 1. Validar proximidad fisica al gateway
        var pos = payload.gatewayPos();
        if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 256.0) {
            player.sendSystemMessage(Component.translatable("dungeon.rpg-perfection.too_far").withStyle(ChatFormatting.RED));
            return;
        }

        // 2. Validar que la definicion de la mazmorra exista
        DungeonDefinition def = DungeonRegistry.get(payload.dungeonId()).orElse(null);
        if (def == null) {
            player.sendSystemMessage(Component.literal("La mazmorra especificada no se encuentra registrada: " + payload.dungeonId()).withStyle(ChatFormatting.RED));
            return;
        }

        RpgPerfection.LOGGER.info("Jugador '{}' solicito iniciar la mazmorra '{}' [Dificultad: {}] desde {}",
            player.getName().getString(), payload.dungeonId(), payload.selectedDifficulty(), payload.gatewayPos());

        // Iniciar sesión de mazmorra a través del gestor global
        com.rpg.dungeon.session.DungeonSessionManager.get().createSessionFromGateway(
            player,
            payload.gatewayPos(),
            payload.dungeonId(),
            payload.selectedDifficulty()
        );
    }
}
