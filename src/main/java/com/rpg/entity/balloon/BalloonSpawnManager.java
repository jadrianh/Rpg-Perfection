package com.rpg.entity.balloon;

import com.rpg.registry.ModEntities;
import com.rpg.registry.ModSoundEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BalloonSpawnManager {
    public static boolean spawningEnabled = true;
    public static int spawnInterval = 12000; // 10 minutes default

    private static final Map<ServerLevel, Integer> TIMERS = new HashMap<>();

    public static void init() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.dimension() == Level.OVERWORLD) {
                tick(level);
            }
        });
    }

    public static void resetTimer(ServerLevel level) {
        TIMERS.remove(level);
    }

    public static void tick(ServerLevel level) {
        if (!spawningEnabled || !Boolean.TRUE.equals(level.getGameRules().get(GameRules.SPAWN_MOBS))) {
            return;
        }

        int interval = spawnInterval;
        if (interval <= 0) {
            interval = 12000;
        }

        int timer = TIMERS.getOrDefault(level, 0);
        timer++;
        if (timer < interval) {
            TIMERS.put(level, timer);
            return;
        }
        TIMERS.put(level, 0);

        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) {
            return;
        }

        ServerPlayer player = players.get(level.getRandom().nextInt(players.size()));
        attemptSpawnNearPlayer(level, player);
    }

    public static boolean attemptSpawnNearPlayer(ServerLevel level, ServerPlayer player) {
        BlockPos playerPos = player.blockPosition();
        if (!level.canSeeSky(playerPos.above(2))) {
            return false;
        }

        AABB searchBox = player.getBoundingBox().inflate(100.0);
        List<TreasureBalloonEntity> existing = level.getEntitiesOfClass(
            TreasureBalloonEntity.class,
            searchBox,
            b -> !b.isPopped()
        );
        if (!existing.isEmpty()) {
            return false;
        }

        int dir = level.getRandom().nextInt(4) + 1;
        double dist = 55.0;
        double sideOffset = (level.getRandom().nextDouble() - 0.5) * 40.0;
        double spawnX = player.getX();
        double spawnZ = player.getZ();
        double spawnY = player.getY() + 20.0;

        switch (dir) {
            case TreasureBalloonEntity.DIR_NORTH -> {
                spawnZ += dist;
                spawnX += sideOffset;
            }
            case TreasureBalloonEntity.DIR_EAST -> {
                spawnX -= dist;
                spawnZ += sideOffset;
            }
            case TreasureBalloonEntity.DIR_WEST -> {
                spawnX += dist;
                spawnZ += sideOffset;
            }
            case TreasureBalloonEntity.DIR_SOUTH -> {
                spawnZ -= dist;
                spawnX += sideOffset;
            }
        }

        TreasureBalloonEntity balloon = ModEntities.TREASURE_BALLOON.create(level, EntitySpawnReason.EVENT);
        if (balloon != null) {
            balloon.setPos(spawnX, spawnY, spawnZ);
            balloon.setRarity(TreasureBalloonRarity.rollRandom(level.getRandom()));
            balloon.setFlyDirection(dir);
            level.addFreshEntity(balloon);

            level.playSound(null, playerPos, ModSoundEvents.WIND_BLOW, SoundSource.AMBIENT, 0.8F, 1.0F);

            player.sendSystemMessage(
                Component.translatable("message.rpg-perfection.balloon.wind_warning")
                    .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC),
                true
            );
            return true;
        }

        return false;
    }
}
