package com.rpg.handler;

import com.rpg.entity.wanderingeye.WanderingEyeEntity;
import com.rpg.registry.ModEntities;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Bandada de Wandering Eyes en superficie de noche: spawn directo, grupos 8-16.
 */
public final class WanderingEyeFlockHandler {

    private static final long BASE_INTERVAL = 600L;
    private static final int EYE_CAP = 12;
    private static final double CAP_RANGE = 64.0D;
    private static final int PLAYER_POSITION_ATTEMPTS = 10;
    private static final int GROUP_POSITION_ATTEMPTS = 6;

    private static final Map<ServerLevel, Long> TIMERS = new HashMap<>();

    private WanderingEyeFlockHandler() {
    }

    public static void init() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level instanceof ServerLevel serverLevel) {
                tick(serverLevel);
            }
        });
    }

    public static void tick(ServerLevel level) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) return;
        if (!Boolean.TRUE.equals(level.getGameRules().get(GameRules.SPAWN_MOBS))) return;

        long timeInDay = level.getOverworldClockTime() % 24000L;
        if (timeInDay < 13000L || timeInDay > 23000L) return;

        long timer = TIMERS.getOrDefault(level, 0L);
        timer++;
        if (timer < BASE_INTERVAL) {
            TIMERS.put(level, timer);
            return;
        }
        TIMERS.put(level, 0L);

        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) return;

        ServerPlayer player = players.get(level.getRandom().nextInt(players.size()));
        attemptSpawnNearPlayer(level, player);
    }

    public static void attemptSpawnNearPlayer(ServerLevel level, ServerPlayer player) {
        AABB capBox = player.getBoundingBox().inflate(CAP_RANGE);
        if (level.getEntitiesOfClass(WanderingEyeEntity.class, capBox).size() >= EYE_CAP) return;

        BlockPos origin = findSpawnPos(level, player);
        if (origin == null) return;

        int count = 8 + level.getRandom().nextInt(9); // 8-16
        for (int i = 0; i < count; i++) {
            if (level.getEntitiesOfClass(WanderingEyeEntity.class, capBox).size() >= EYE_CAP) break;
            BlockPos pos = (i == 0) ? origin : findNearbySpawnPos(level, origin);
            if (pos != null) {
                spawnEye(level, pos);
            }
        }
    }

    private static BlockPos findSpawnPos(ServerLevel level, ServerPlayer player) {
        for (int attempt = 0; attempt < PLAYER_POSITION_ATTEMPTS; attempt++) {
            float angle = level.getRandom().nextFloat() * Mth.TWO_PI;
            double distance = 20.0D + level.getRandom().nextDouble() * 12.0D;
            int x = Mth.floor(player.getX() + Mth.cos(angle) * distance);
            int z = Mth.floor(player.getZ() + Mth.sin(angle) * distance);
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (canSpawnEye(level, pos)) return pos;
        }
        return null;
    }

    private static BlockPos findNearbySpawnPos(ServerLevel level, BlockPos origin) {
        for (int attempt = 0; attempt < GROUP_POSITION_ATTEMPTS; attempt++) {
            int x = origin.getX() + level.getRandom().nextInt(9) - 4;
            int z = origin.getZ() + level.getRandom().nextInt(9) - 4;
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (canSpawnEye(level, pos)) return pos;
        }
        return null;
    }

    private static boolean canSpawnEye(ServerLevel level, BlockPos pos) {
        return WanderingEyeEntity.checkWanderingEyeSpawnRules(
            ModEntities.WANDERING_EYE, level, EntitySpawnReason.EVENT, pos, level.getRandom()
        );
    }

    private static void spawnEye(ServerLevel level, BlockPos pos) {
        WanderingEyeEntity eye = ModEntities.WANDERING_EYE.create(level, EntitySpawnReason.EVENT);
        if (eye == null) return;
        eye.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        eye.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.EVENT, null);
        level.addFreshEntity(eye);
    }
}