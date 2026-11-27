package com.rpg.handler;

import com.rpg.entity.cave.RatEntity;
import com.rpg.entity.goblin.GoblinPatrolManager;
import com.rpg.entity.predator.dragullager.DragullagerEntity;
import com.rpg.entity.predator.werewolf.WerewolfEntity;
import com.rpg.entity.soul_corrupted.SoulCorruptedSpawnHandler;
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
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Spawns adicionales de superficie durante la Luna Sangrienta.
 * Se añaden a los spawns vanilla con un ritmo muy superior y permiten que
 * depredadores, patrullas goblin y corruptos de alma aparezcan en cualquier bioma.
 */
public final class BloodMoonSpawnHandler {

    /** 100 ticks = 5 s por jugador: duplica el ritmo global del evento (antes 200 ticks = 10 s). */
    private static final long SPAWN_INTERVAL = 100L;
    /** Techo subido de 34 a 48 para que el doble de ritmo se traduzca en más mobs vivos. */
    private static final int LOCAL_MONSTER_LIMIT = 48;
    /** Probabilidad de que cada ciclo plus una patrulla goblin adicional. */
    private static final float GOBLIN_PATROL_CHANCE = 0.28F;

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
        if (level.getGameTime() % SPAWN_INTERVAL != 0L || level.players().isEmpty()) {
            return;
        }

        for (ServerPlayer player : level.players()) {
            attemptSpawnNearPlayer(level, player);
        }
    }

    private static void attemptSpawnNearPlayer(ServerLevel level, ServerPlayer player) {
        AABB searchBox = player.getBoundingBox().inflate(72.0D);
        if (level.getEntitiesOfClass(Monster.class, searchBox).size() >= LOCAL_MONSTER_LIMIT) {
            return;
        }

        // Patrullas goblin adicionales: se fuerzan para que la luna roja las haga aparecer
        // aunque ya quede una patrulla normal cerca del jugador.
        if (level.getRandom().nextFloat() < GOBLIN_PATROL_CHANCE) {
            GoblinPatrolManager.attemptSpawnNearPlayer(level, player, true);
        }
        if (level.getEntitiesOfClass(Monster.class, searchBox).size() >= LOCAL_MONSTER_LIMIT) {
            return;
        }

        BlockPos origin = findSpawnPos(level, player);
        if (origin == null) {
            return;
        }

        EntityType<? extends Monster> type = SURFACE_SPAWNS.get(level.getRandom().nextInt(SURFACE_SPAWNS.size()));
        int count = type == ModEntities.RAT ? 4 + level.getRandom().nextInt(3) : 2 + level.getRandom().nextInt(2);

        for (int i = 0; i < count; i++) {
            BlockPos pos = i == 0 ? origin : offsetPos(level, origin, 4);
            if (pos != null && canSpawn(type, level, pos)) {
                spawnMonster(level, type, pos);
            }
        }
    }

    private static BlockPos findSpawnPos(ServerLevel level, ServerPlayer player) {
        float angle = level.getRandom().nextFloat() * Mth.TWO_PI;
        double distance = 18.0D + level.getRandom().nextDouble() * 26.0D;
        int x = Mth.floor(player.getX() + Mth.cos(angle) * distance);
        int z = Mth.floor(player.getZ() + Mth.sin(angle) * distance);
        return toValidSurfacePos(level, x, z);
    }

    private static BlockPos offsetPos(ServerLevel level, BlockPos origin, int radius) {
        int x = origin.getX() + level.getRandom().nextInt(radius * 2 + 1) - radius;
        int z = origin.getZ() + level.getRandom().nextInt(radius * 2 + 1) - radius;
        return toValidSurfacePos(level, x, z);
    }

    private static BlockPos toValidSurfacePos(ServerLevel level, int x, int z) {
        BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        if (pos.getY() < 50 || !level.canSeeSky(pos) || level.getRawBrightness(pos, 0) > 7) {
            return null;
        }
        return pos;
    }

    @SuppressWarnings("unchecked")
    private static boolean canSpawn(EntityType<? extends Monster> type, ServerLevel level, BlockPos pos) {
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
        Monster monster = type.create(level, EntitySpawnReason.EVENT);
        if (monster == null) {
            return;
        }
        monster.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        monster.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.EVENT, null);
        level.addFreshEntity(monster);
    }
}
