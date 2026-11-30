package com.rpg.handler;

import com.rpg.entity.cave.RatEntity;
import com.rpg.entity.goblin.GoblinPatrolManager;
import com.rpg.entity.predator.dragullager.DragullagerEntity;
import com.rpg.entity.predator.werewolf.WerewolfEntity;
import com.rpg.entity.soul_corrupted.SoulCorruptedSpawnHandler;
import com.rpg.entity.wanderingeye.WanderingEyeEntity;
import com.rpg.registry.ModEntities;
import com.rpg.world.BloodMoonManager;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Spawns adicionales de superficie durante la Luna Sangrienta.
 * Se añaden a los spawns vanilla con un ritmo muy superior y permiten que
 * depredadores, patrullas goblin y corruptos de alma aparezcan en cualquier bioma.
 */
public final class BloodMoonSpawnHandler {

    /** Un intento cada 2,5 s por jugador, siempre sujeto al límite local de monstruos. */
    private static final long SPAWN_INTERVAL = 50L;
    private static final int NEARBY_MONSTER_LIMIT = 56;
    private static final double NEARBY_MONSTER_RANGE = 40.0D;
    private static final int TOTAL_MONSTER_LIMIT = 80;
    private static final double TOTAL_MONSTER_RANGE = 72.0D;
    private static final int MAX_GOBLIN_PATROL_SIZE = 11;
    private static final int PLAYER_POSITION_ATTEMPTS = 8;
    private static final int GROUP_POSITION_ATTEMPTS = 6;
    private static final int WANDERING_EYE_CHANCE_DENOMINATOR = 14;
    /** Probabilidad por ciclo; equivale a una patrulla adicional cada ~125 s en promedio. */
    private static final float GOBLIN_PATROL_CHANCE = 0.02F;

    private static final List<EntityType<? extends Monster>> SURFACE_SPAWNS = List.of(
        ModEntities.WEREWOLF,
        ModEntities.DRAGULLAGER,
        ModEntities.RAT,
        ModEntities.SOUL_CORRUPTED_ZOMBIE,
        ModEntities.SOUL_CORRUPTED_SKELETON,
        ModEntities.SOUL_CORRUPTED_CREEPER
    );

    private BloodMoonSpawnHandler() {
    }

    public static void init() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.dimension() == Level.OVERWORLD) {
                tick(level);
            }
        });
    }

    public static void tick(ServerLevel level) {
        if (!BloodMoonManager.isBloodMoonActive(level)) {
            return;
        }
        if (!Boolean.TRUE.equals(level.getGameRules().get(GameRules.SPAWN_MOBS))) {
            return;
        }
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        if (level.getGameTime() % SPAWN_INTERVAL != 0L || level.players().isEmpty()) {
            return;
        }

        for (ServerPlayer player : level.players()) {
            attemptSpawnNearPlayer(level, player);
        }
    }

    private static void attemptSpawnNearPlayer(ServerLevel level, ServerPlayer player) {
        if (isAtSpawnLimit(level, player)) {
            return;
        }

        // Las patrullas de Luna Sangrienta son ocasionales y respetan las patrullas ya cercanas.
        if (level.getRandom().nextFloat() < GOBLIN_PATROL_CHANCE && hasPatrolCapacity(level, player)) {
            GoblinPatrolManager.attemptSpawnNearPlayer(level, player);
        }
        if (isAtSpawnLimit(level, player)) {
            return;
        }

        EntityType<? extends Monster> type = selectSpawnType(level);
        BlockPos origin = findSpawnPos(level, player, type);
        if (origin == null) {
            return;
        }

        int count = type == ModEntities.RAT
            ? 6 + level.getRandom().nextInt(3)
            : type == ModEntities.WANDERING_EYE
                ? 3 + level.getRandom().nextInt(4)
                : 3 + level.getRandom().nextInt(2);

        for (int i = 0; i < count; i++) {
            if (isAtSpawnLimit(level, player)) {
                break;
            }
            BlockPos pos = i == 0 ? origin : findNearbySpawnPos(level, origin, type);
            if (pos != null) {
                spawnMonster(level, type, pos);
            }
        }
    }

    private static int countMonstersWithin(ServerLevel level, ServerPlayer player, double range) {
        AABB searchBox = player.getBoundingBox().inflate(range);
        return level.getEntitiesOfClass(Monster.class, searchBox).size();
    }

    private static boolean isAtSpawnLimit(ServerLevel level, ServerPlayer player) {
        return countMonstersWithin(level, player, NEARBY_MONSTER_RANGE) >= NEARBY_MONSTER_LIMIT
            || countMonstersWithin(level, player, TOTAL_MONSTER_RANGE) >= TOTAL_MONSTER_LIMIT;
    }

    private static boolean hasPatrolCapacity(ServerLevel level, ServerPlayer player) {
        return countMonstersWithin(level, player, NEARBY_MONSTER_RANGE)
                <= NEARBY_MONSTER_LIMIT - MAX_GOBLIN_PATROL_SIZE
            && countMonstersWithin(level, player, TOTAL_MONSTER_RANGE)
                <= TOTAL_MONSTER_LIMIT - MAX_GOBLIN_PATROL_SIZE;
    }

    private static EntityType<? extends Monster> selectSpawnType(ServerLevel level) {
        if (level.getRandom().nextInt(WANDERING_EYE_CHANCE_DENOMINATOR) == 0) {
            return ModEntities.WANDERING_EYE;
        }
        return SURFACE_SPAWNS.get(level.getRandom().nextInt(SURFACE_SPAWNS.size()));
    }

    private static BlockPos findSpawnPos(ServerLevel level, ServerPlayer player, EntityType<? extends Monster> type) {
        for (int attempt = 0; attempt < PLAYER_POSITION_ATTEMPTS; attempt++) {
            float angle = level.getRandom().nextFloat() * Mth.TWO_PI;
            double distance = level.getRandom().nextFloat() < 0.85F
                ? 20.0D + level.getRandom().nextDouble() * 10.0D
                : 32.0D + level.getRandom().nextDouble() * 10.0D;
            int x = Mth.floor(player.getX() + Mth.cos(angle) * distance);
            int z = Mth.floor(player.getZ() + Mth.sin(angle) * distance);
            BlockPos pos = findValidSpawnPos(level, x, z, type);
            if (pos != null) {
                return pos;
            }
        }
        return null;
    }

    private static BlockPos findNearbySpawnPos(ServerLevel level, BlockPos origin, EntityType<? extends Monster> type) {
        for (int attempt = 0; attempt < GROUP_POSITION_ATTEMPTS; attempt++) {
            int x = origin.getX() + level.getRandom().nextInt(9) - 4;
            int z = origin.getZ() + level.getRandom().nextInt(9) - 4;
            BlockPos pos = findValidSpawnPos(level, x, z, type);
            if (pos != null) {
                return pos;
            }
        }
        return null;
    }

    private static BlockPos findValidSpawnPos(ServerLevel level, int x, int z, EntityType<? extends Monster> type) {
        BlockPos surfacePos = toValidSurfacePos(level, x, z);
        if (surfacePos == null || !canSpawn(type, level, surfacePos)) {
            return null;
        }
        if (type != ModEntities.WANDERING_EYE) {
            return surfacePos;
        }

        BlockPos eyePos = surfacePos.above(2 + level.getRandom().nextInt(2));
        return hasClearEyeSpawnSpace(level, eyePos) ? eyePos : null;
    }

    private static BlockPos toValidSurfacePos(ServerLevel level, int x, int z) {
        BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        if (pos.getY() < 50 || !level.canSeeSky(pos) || level.getRawBrightness(pos, 0) > 7) {
            return null;
        }
        return pos;
    }

    private static boolean hasClearEyeSpawnSpace(ServerLevel level, BlockPos pos) {
        for (int offset = 0; offset < 2; offset++) {
            BlockPos checkPos = pos.above(offset);
            if (!level.getBlockState(checkPos).getCollisionShape(level, checkPos).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    private static boolean canSpawn(EntityType<? extends Monster> type, ServerLevel level, BlockPos pos) {
        if (type == ModEntities.WANDERING_EYE) {
            return WanderingEyeEntity.checkWanderingEyeSpawnRules(
                (EntityType<WanderingEyeEntity>) type, level, EntitySpawnReason.EVENT, pos, level.getRandom()
            );
        }
        if (type == ModEntities.WEREWOLF) {
            return WerewolfEntity.checkWerewolfSpawnRules(
                (EntityType<WerewolfEntity>) type, level, EntitySpawnReason.EVENT, pos, level.getRandom()
            );
        }
        if (type == ModEntities.DRAGULLAGER) {
            return DragullagerEntity.checkDragullagerSpawnRules(
                (EntityType<DragullagerEntity>) type, level, EntitySpawnReason.EVENT, pos, level.getRandom()
            );
        }
        if (type == ModEntities.RAT) {
            return RatEntity.checkRatSpawnRules(
                (EntityType<RatEntity>) type, level, EntitySpawnReason.EVENT, pos, level.getRandom()
            );
        }
        if (type == ModEntities.SOUL_CORRUPTED_ZOMBIE
            || type == ModEntities.SOUL_CORRUPTED_SKELETON
            || type == ModEntities.SOUL_CORRUPTED_CREEPER) {
            return SoulCorruptedSpawnHandler.checkBloodMoonSpawnRules(
                type, level, EntitySpawnReason.EVENT, pos, level.getRandom()
            );
        }
        return false;
    }

    private static void spawnMonster(ServerLevel level, EntityType<? extends Monster> type, BlockPos pos) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        Monster monster = type.create(level, EntitySpawnReason.EVENT);
        if (monster == null) {
            return;
        }
        monster.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        monster.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.EVENT, null);
        level.addFreshEntity(monster);
    }
}
