package com.rpg.handler;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gestiona el contador de teletransporte de 5 segundos para el comando /spawn.
 * Cancela el teletransporte si el jugador se mueve o recibe daño durante la espera.
 */
public final class SpawnTeleportHandler {

    public static final int COUNTDOWN_SECONDS = 5;
    private static final int TICKS_PER_SECOND = 20;
    private static final int COUNTDOWN_TICKS = COUNTDOWN_SECONDS * TICKS_PER_SECOND;
    private static final double MOVE_TOLERANCE_SQR = 0.09D; // 0.3 bloques de tolerancia ante ajustes mínimos

    private static final Map<UUID, PendingTeleport> PENDING_TELEPORTS = new ConcurrentHashMap<>();

    private SpawnTeleportHandler() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(SpawnTeleportHandler::onServerTick);
        ServerLivingEntityEvents.AFTER_DAMAGE.register(SpawnTeleportHandler::onAfterDamage);
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayer player) {
                PENDING_TELEPORTS.remove(player.getUUID());
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
            PENDING_TELEPORTS.remove(handler.getPlayer().getUUID())
        );
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> PENDING_TELEPORTS.clear());
    }

    /**
     * Inicia el contador de 5 segundos hacia el worldspawn para el jugador.
     *
     * @return {@code true} si se inició el contador, {@code false} si no pudo iniciarse.
     */
    public static boolean requestTeleport(ServerPlayer player) {
        if (!player.isAlive() || player.isRemoved()) {
            return false;
        }

        UUID playerId = player.getUUID();
        if (PENDING_TELEPORTS.containsKey(playerId)) {
            player.sendSystemMessage(
                Component.translatable("rpg.command.spawn.already_pending").withStyle(ChatFormatting.YELLOW),
                false
            );
            return false;
        }

        PENDING_TELEPORTS.put(playerId, new PendingTeleport(player.level().dimension(), player.position(), COUNTDOWN_TICKS));

        player.sendSystemMessage(
            Component.translatable("rpg.command.spawn.started", COUNTDOWN_SECONDS).withStyle(ChatFormatting.AQUA),
            false
        );
        player.sendSystemMessage(
            Component.translatable("rpg.command.spawn.countdown", COUNTDOWN_SECONDS).withStyle(ChatFormatting.YELLOW),
            true
        );
        return true;
    }

    private static void onAfterDamage(LivingEntity entity, net.minecraft.world.damagesource.DamageSource source,
                                      float baseDamageTaken, float damageTaken, boolean blocked) {
        if (!(entity instanceof ServerPlayer player) || damageTaken <= 0.0F) {
            return;
        }
        if (PENDING_TELEPORTS.remove(player.getUUID()) != null) {
            sendCancelled(player, "rpg.command.spawn.cancelled_damage");
        }
    }

    private static void onServerTick(MinecraftServer server) {
        if (PENDING_TELEPORTS.isEmpty()) {
            return;
        }

        Iterator<Map.Entry<UUID, PendingTeleport>> iterator = PENDING_TELEPORTS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, PendingTeleport> entry = iterator.next();
            UUID playerId = entry.getKey();
            PendingTeleport pending = entry.getValue();

            ServerPlayer player = server.getPlayerList().getPlayer(playerId);
            if (player == null || !player.isAlive() || player.isRemoved()) {
                iterator.remove();
                continue;
            }

            if (hasMoved(player, pending)) {
                iterator.remove();
                sendCancelled(player, "rpg.command.spawn.cancelled_move");
                continue;
            }

            pending.ticksRemaining--;
            if (pending.ticksRemaining <= 0) {
                iterator.remove();
                executeTeleport(player);
                continue;
            }

            if (pending.ticksRemaining % TICKS_PER_SECOND == 0) {
                int secondsLeft = pending.ticksRemaining / TICKS_PER_SECOND;
                player.sendSystemMessage(
                    Component.translatable("rpg.command.spawn.countdown", secondsLeft).withStyle(ChatFormatting.YELLOW),
                    true
                );
            }
        }
    }

    private static boolean hasMoved(ServerPlayer player, PendingTeleport pending) {
        if (!player.level().dimension().equals(pending.originDimension)) {
            return true;
        }
        return player.position().distanceToSqr(pending.originPos) > MOVE_TOLERANCE_SQR;
    }

    private static void sendCancelled(ServerPlayer player, String translationKey) {
        Component message = Component.translatable(translationKey).withStyle(ChatFormatting.RED);
        player.sendSystemMessage(message, true);
        player.sendSystemMessage(message, false);
    }

    private static void executeTeleport(ServerPlayer player) {
        TeleportTransition transition = TeleportTransition.createDefault(player, TeleportTransition.DO_NOTHING);
        ServerPlayer teleported = player.teleport(transition);
        ServerPlayer target = teleported != null ? teleported : player;

        target.resetFallDistance();
        target.level().playSound(
            null,
            target.getX(),
            target.getY(),
            target.getZ(),
            SoundEvents.ENDERMAN_TELEPORT,
            SoundSource.PLAYERS,
            1.0F,
            1.0F
        );
        target.sendSystemMessage(
            Component.translatable("rpg.command.spawn.success").withStyle(ChatFormatting.GREEN),
            true
        );
    }

    private static final class PendingTeleport {
        private final ResourceKey<Level> originDimension;
        private final Vec3 originPos;
        private int ticksRemaining;

        private PendingTeleport(ResourceKey<Level> originDimension, Vec3 originPos, int ticksRemaining) {
            this.originDimension = originDimension;
            this.originPos = originPos;
            this.ticksRemaining = ticksRemaining;
        }
    }
}
