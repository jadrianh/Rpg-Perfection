package com.rpg.handler;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;

public final class BossSpawnAnnouncer {

    /** Radio en bloques para notificar a jugadores cercanos (≈4 chunks). */
    public static final double NOTIFY_RADIUS = 64.0D;

    private BossSpawnAnnouncer() {
    }

    public static void announce(ServerLevel level, Mob mob, String translationKey) {
        if (level == null || mob == null) return;
        AABB box = mob.getBoundingBox().inflate(NOTIFY_RADIUS);
        Component message = Component.translatable(translationKey);
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, box)) {
            player.sendSystemMessage(message, false);
        }
    }
}