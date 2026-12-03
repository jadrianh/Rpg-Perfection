package com.rpg.entity.goblin;

import com.rpg.entity.orc.OrcEntity;
import com.rpg.registry.ModEntities;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Spawn de patrullas goblin estilo pillager, sin tocar PatrolSpawnerMixin
 * y sin añadir BiomeModifications. Timer 100% en memoria.
 */
public class GoblinPatrolManager {

    /** Intervalo más variable: 2400-7200 ticks ≈ 2-6 min. */
    private static final int BASE_INTERVAL = 2400;
    private static final int EXTRA_INTERVAL = 4800;

    private static final Map<ServerLevel, Integer> TIMERS = new HashMap<>();
    private static final Map<ServerLevel, Integer> NEXT_INTERVALS = new HashMap<>();

    public static void init() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.dimension() == Level.OVERWORLD) {
                tick(level);
            }
        });
    }

    public static void resetTimer() {
        TIMERS.clear();
        NEXT_INTERVALS.clear();
    }

    public static void resetTimer(ServerLevel level) {
        TIMERS.remove(level);
        NEXT_INTERVALS.remove(level);
    }

    public static void tick(ServerLevel level) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        if (!Boolean.TRUE.equals(level.getGameRules().get(GameRules.SPAWN_MOBS))) {
            return;
        }

        int timer = TIMERS.getOrDefault(level, 0);
        int nextInterval = NEXT_INTERVALS.getOrDefault(level, BASE_INTERVAL);
        timer++;
        if (timer < nextInterval) {
            TIMERS.put(level, timer);
            return;
        }
        timer = 0;
        nextInterval = BASE_INTERVAL + level.getRandom().nextInt(EXTRA_INTERVAL);
        TIMERS.put(level, timer);
        NEXT_INTERVALS.put(level, nextInterval);

        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) {
            return;
        }
        attemptSpawnNearPlayer(level, players.get(level.getRandom().nextInt(players.size())));
    }

    public static boolean attemptSpawnNearPlayer(ServerLevel level, ServerPlayer player) {
        return attemptSpawnNearPlayer(level, player, false);
    }

    /**
     * @param ignoreNearbyPatrol permite a la Luna Sangrienta reforzar las patrullas
     *                           aunque ya exista una cerca del jugador.
     */
    public static boolean attemptSpawnNearPlayer(ServerLevel level, ServerPlayer player, boolean ignoreNearbyPatrol) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        AABB searchBox = player.getBoundingBox().inflate(80.0);
        if (!ignoreNearbyPatrol && !level.getEntitiesOfClass(AbstractGoblinEntity.class, searchBox).isEmpty()) {
            return false;
        }

        float angle = level.getRandom().nextFloat() * Mth.TWO_PI;
        double distance = 24.0D + level.getRandom().nextDouble() * 23.0D;
        int x = Mth.floor(player.getX() + (double) Mth.cos(angle) * distance);
        int z = Mth.floor(player.getZ() + (double) Mth.sin(angle) * distance);
        BlockPos origin = new BlockPos(
            x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z
        );

        if (!PatrollingMonster.checkPatrollingMonsterSpawnRules(
            ModEntities.GOBLIN, level, EntitySpawnReason.PATROL, origin, level.getRandom()
        )) {
            return false;
        }
        if (isCloseToVillage(level, origin)) {
            return false;
        }

        BlockPos routeTarget = origin.offset(
            level.getRandom().nextInt(65) - 32, 0, level.getRandom().nextInt(65) - 32
        );

        GoblinRangerEntity leader = spawnMember(
            level, ModEntities.GOBLIN_RANGER, origin, routeTarget, true, EntitySpawnReason.PATROL
        );
        if (leader == null) {
            return false;
        }

        int followers = 4 + level.getRandom().nextInt(3); // 4-6 integrantes aleatorios
        for (int i = 0; i < followers; i++) {
            int roll = level.getRandom().nextInt(100);
            EntityType<? extends AbstractGoblinEntity> type;
            if (roll < 50) {
                type = ModEntities.GOBLIN;
            } else if (roll < 75) {
                type = ModEntities.GOBLIN_RANGER;
            } else if (roll < 90) {
                type = ModEntities.SPEAR_GOBLIN;
            } else {
                type = ModEntities.BOMBER_GOBLIN;
            }
            AbstractGoblinEntity member = spawnMember(
                level, type, findFollowerSpawnPos(level, origin, 8), routeTarget, false,
                EntitySpawnReason.EVENT
            );
            if (member instanceof GoblinEntity goblin) {
                goblin.setSkin(level.getRandom().nextInt(2));
            }
        }

        // Orco raro: probabilidad baja e independiente de la composicion de goblins
        if (level.getRandom().nextFloat() < 0.20F) {
            spawnOrc(level, findFollowerSpawnPos(level, origin, 10), routeTarget);
        }

        return true;
    }

    private static BlockPos findFollowerSpawnPos(ServerLevel level, BlockPos origin, int radius) {
        for (int attempt = 0; attempt < 8; attempt++) {
            int dx = level.getRandom().nextInt(radius * 2 + 1) - radius;
            int dz = level.getRandom().nextInt(radius * 2 + 1) - radius;
            int x = origin.getX() + dx;
            int z = origin.getZ() + dz;
            BlockPos candidate = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (PatrollingMonster.checkPatrollingMonsterSpawnRules(
                ModEntities.GOBLIN, level, EntitySpawnReason.EVENT, candidate, level.getRandom()
            )) {
                return candidate;
            }
        }
        return origin;
    }

    private static <T extends AbstractGoblinEntity> T spawnMember(ServerLevel level, EntityType<T> type,
                                                                  BlockPos pos, BlockPos routeTarget,
                                                                  boolean leader, EntitySpawnReason reason) {
        T entity = type.create(level, reason);
        if (entity == null) {
            return null;
        }

        entity.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        entity.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), reason, null);
        entity.setPatrolLeader(leader && entity.canBeLeader());
        entity.setPatrolTarget(routeTarget);

        if (entity.isPatrolLeader()) {
            // PatrollingMonster coloca un estandarte ominoso al líder; los goblins no lo usan.
            entity.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            entity.setDropChance(EquipmentSlot.HEAD, 0.0F);
        }

        level.addFreshEntity(entity);
        return entity;
    }

    private static void spawnOrc(ServerLevel level, BlockPos pos, BlockPos routeTarget) {
        OrcEntity entity = ModEntities.ORC.create(level, EntitySpawnReason.EVENT);
        if (entity == null) return;
        entity.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        entity.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.EVENT, null);
        level.addFreshEntity(entity);
    }

    private static boolean isCloseToVillage(ServerLevel level, BlockPos pos) {
        return level.getPoiManager()
            .getInRange(holder -> holder.is(PoiTypes.MEETING), pos, 2, PoiManager.Occupancy.ANY)
            .findAny()
            .isPresent();
    }
}
