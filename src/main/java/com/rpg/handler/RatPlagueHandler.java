package com.rpg.handler;

import com.rpg.entity.cave.RatEntity;
import com.rpg.registry.ModEntities;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Plaga de ratas en cuevas: spawn directo (sin cap de MONSTER), grupos 4-7.
 */
public final class RatPlagueHandler {

    private static final long BASE_INTERVAL = 1200L;
    private static final long EXTRA_INTERVAL = 1200L;
    private static final int RAT_CAP = 20;
    private static final double CAP_RANGE = 64.0D;
    private static final int PLAYER_POSITION_ATTEMPTS = 10;
    private static final int GROUP_POSITION_ATTEMPTS = 6;

    private static final Map<ServerLevel, Long> TIMERS = new HashMap<>();
    private static final Map<ServerLevel, Long> NEXT_INTERVALS = new HashMap<>();

    private RatPlagueHandler() {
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

        long timer = TIMERS.getOrDefault(level, 0L);
        long nextInterval = NEXT_INTERVALS.getOrDefault(level, BASE_INTERVAL);
        timer++;
        if (timer < nextInterval) {
            TIMERS.put(level, timer);
            return;
        }
        timer = 0L;
        nextInterval = BASE_INTERVAL + level.getRandom().nextInt((int) EXTRA_INTERVAL);
        TIMERS.put(level, timer);
        NEXT_INTERVALS.put(level, nextInterval);

        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) return;

        ServerPlayer player = players.get(level.getRandom().nextInt(players.size()));
        attemptSpawnNearPlayer(level, player);
    }

    public static void attemptSpawnNearPlayer(ServerLevel level, ServerPlayer player) {
        AABB capBox = player.getBoundingBox().inflate(CAP_RANGE);
        if (level.getEntitiesOfClass(RatEntity.class, capBox).size() >= RAT_CAP) return;

        BlockPos origin = findSpawnPos(level, player);
        if (origin == null) return;

        int count = 4 + level.getRandom().nextInt(4); // 4-7
        for (int i = 0; i < count; i++) {
            if (level.getEntitiesOfClass(RatEntity.class, capBox).size() >= RAT_CAP) break;
            BlockPos pos = (i == 0) ? origin : findNearbySpawnPos(level, origin);
            if (pos != null) {
                spawnRat(level, pos);
            }
        }
    }

    private static BlockPos findSpawnPos(ServerLevel level, ServerPlayer player) {
        for (int attempt = 0; attempt < PLAYER_POSITION_ATTEMPTS; attempt++) {
            double angle = level.getRandom().nextDouble() * Mth.TWO_PI;
            double distance = 12.0D + level.getRandom().nextDouble() * 16.0D;
            int x = Mth.floor(player.getX() + Mth.cos((float) angle) * distance);
            int z = Mth.floor(player.getZ() + Mth.sin((float) angle) * distance);
            for (int dy = -2; dy <= 2; dy++) {
                int baseY = Mth.clamp((int) player.getY() - 5 - level.getRandom().nextInt(16) + dy, -60, 39);
                BlockPos pos = new BlockPos(x, baseY, z);
                if (canSpawnRat(level, pos)) return pos;
            }
        }
        return null;
    }

    private static BlockPos findNearbySpawnPos(ServerLevel level, BlockPos origin) {
        for (int attempt = 0; attempt < GROUP_POSITION_ATTEMPTS; attempt++) {
            int x = origin.getX() + level.getRandom().nextInt(9) - 4;
            int z = origin.getZ() + level.getRandom().nextInt(9) - 4;
            for (int dy = -2; dy <= 2; dy++) {
                int y = Mth.clamp(origin.getY() + dy, -60, 39);
                BlockPos pos = new BlockPos(x, y, z);
                if (canSpawnRat(level, pos)) return pos;
            }
        }
        return null;
    }

    private static boolean canSpawnRat(ServerLevel level, BlockPos pos) {
        return RatEntity.checkRatSpawnRules(
            ModEntities.RAT, level, EntitySpawnReason.EVENT, pos, level.getRandom()
        );
    }

    private static void spawnRat(ServerLevel level, BlockPos pos) {
        RatEntity rat = ModEntities.RAT.create(level, EntitySpawnReason.EVENT);
        if (rat == null) return;
        rat.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        rat.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.EVENT, null);
        level.addFreshEntity(rat);
    }
}