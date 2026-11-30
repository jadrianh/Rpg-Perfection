package com.rpg.entity.soul_corrupted;

import com.rpg.caves.registry.DesertCaveEntities;
import com.rpg.caves.registry.IceCaveEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.AABB;

public class SoulCorruptedSpawnHandler {

    public enum LeaderType {
        ZOMBIE,
        SKELETON,
        CREEPER
    }

    /**
     * Regla de spawn para criaturas corruptas de alma.
     * Reduce la tasa de aparición en cuevas (descarta el 30% de los intentos) para que sean
     * visibles sin llegar a ser una plaga subterránea.
     */
    public static boolean checkSoulCorruptedSpawnRules(
        EntityType<? extends Monster> type,
        ServerLevelAccessor level,
        EntitySpawnReason reason,
        BlockPos pos,
        RandomSource random
    ) {
        if (!Mob.checkMobSpawnRules(type, level, reason, pos, random)) {
            return false;
        }

        // Si está en el subsuelo / cueva (sin cielo visible o por debajo del nivel estándar),
        // descartar el 60% de los intentos para que sea un encuentro raro y no una plaga constante.
        boolean inCave = !level.canSeeSky(pos) || pos.getY() < 55;
        if (inCave && random.nextFloat() < 0.30F) {
            return false;
        }

        return true;
    }

    /**
     * Regla específica para la Luna Sangrienta: omite el filtro de oscuridad y el descarte
     * de cuevas, dejando únicamente la validación de suelo válido de Minecraft.
     */
    public static boolean checkBloodMoonSpawnRules(
        EntityType<? extends Monster> type,
        ServerLevelAccessor level,
        EntitySpawnReason reason,
        BlockPos pos,
        RandomSource random
    ) {
        return Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }

    /**
     * Genera una patrulla de acompañantes adaptados al bioma y colocados sólidamente en el suelo.
     * Funciona similar a una patrulla de saqueadores pero más frecuente, evitando el efecto de "popping" en el aire.
     */
    public static void spawnCompanions(
        Monster leader,
        LeaderType leaderType,
        ServerLevel level,
        DifficultyInstance difficulty,
        EntitySpawnReason reason
    ) {
        // Solo generar patrulla de acompañantes en generación natural del mundo
        if (reason != EntitySpawnReason.NATURAL) {
            return;
        }

        // Evitar spawning encima del jugador si éste está demasiado cerca (< 18 bloques)
        Player nearbyPlayer = level.getNearestPlayer(leader, 18.0D);
        if (nearbyPlayer != null) {
            return;
        }

        // Limitar la población de corruptos acompañantes en la región para evitar plagas.
        AABB popBox = leader.getBoundingBox().inflate(64.0D);
        if (level.getEntitiesOfClass(Monster.class, popBox).size() >= 12) {
            return;
        }

        Holder<Biome> biome = level.getBiome(leader.blockPosition());
        EntityType<? extends Mob> companionType = resolveCompanionType(leaderType, biome);

        // Grupo reducido: 1 a 2 acompañantes (grupo total con líder: 2 o 3)
        int companionCount = 1 + level.getRandom().nextInt(2);

        for (int i = 0; i < companionCount; i++) {
            double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
            double distance = 2.5D + level.getRandom().nextDouble() * 4.5D; // Radio de 2.5 a 7 bloques
            int targetX = Mth.floor(leader.getX() + Math.cos(angle) * distance);
            int targetZ = Mth.floor(leader.getZ() + Math.sin(angle) * distance);
            int leaderY = Mth.floor(leader.getY());

            BlockPos groundPos = findValidGround(level, targetX, leaderY, targetZ);
            if (groundPos == null) {
                continue; // No spawnear si no hay suelo sólido válido
            }

            Mob companion = companionType.create(level, EntitySpawnReason.PATROL);
            if (companion != null) {
                companion.setPos(groundPos.getX() + 0.5D, groundPos.getY(), groundPos.getZ() + 0.5D);
                companion.setYRot(leader.getYRot());
                // Usar EntitySpawnReason.PATROL para evitar recursión de acompañantes
                companion.finalizeSpawn(level, difficulty, EntitySpawnReason.PATROL, null);
                level.addFreshEntity(companion);
            }
        }
    }

    /**
     * Determina la variante de mob acompañante según el tipo de líder corrupto y el bioma actual.
     */
    private static EntityType<? extends Mob> resolveCompanionType(LeaderType leaderType, Holder<Biome> biome) {
        String biomeName = biome.getRegisteredName().toLowerCase();

        boolean isDesert = biomeName.contains("desert") && !biomeName.contains("red_desert") && !biomeName.contains("badlands");
        boolean isSnowyOrIcy = biomeName.contains("ice_cave")
            || biomeName.contains("snow")
            || biomeName.contains("frozen")
            || biomeName.contains("ice_spikes")
            || biomeName.contains("peaks")
            || biomeName.contains("grove");
        boolean isWaterOrCoast = biomeName.contains("ocean")
            || biomeName.contains("river")
            || biomeName.contains("beach");
        boolean isSwamp = biomeName.contains("swamp");

        switch (leaderType) {
            case ZOMBIE:
                if (isDesert) {
                    return EntityTypes.HUSK;
                } else if (isSnowyOrIcy) {
                    return IceCaveEntities.BLEAK_ZOMBIE;
                } else if (isWaterOrCoast) {
                    return EntityTypes.DROWNED;
                } else {
                    return EntityTypes.ZOMBIE;
                }

            case SKELETON:
                if (isDesert) {
                    return EntityTypes.PARCHED;
                } else if (isSnowyOrIcy) {
                    return EntityTypes.STRAY;
                } else if (isSwamp) {
                    return EntityTypes.BOGGED;
                } else {
                    return EntityTypes.SKELETON;
                }

            case CREEPER:
                if (isDesert) {
                    return DesertCaveEntities.DESERT_CREEPER;
                } else if (isSnowyOrIcy) {
                    return IceCaveEntities.SNOWY_CREEPER;
                } else {
                    return EntityTypes.CREEPER;
                }

            default:
                return EntityTypes.ZOMBIE;
        }
    }

    /**
     * Busca un bloque de suelo sólido en una columna vertical (±4 bloques) con espacio libre para la entidad.
     */
    private static BlockPos findValidGround(ServerLevel level, int x, int startY, int z) {
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();
        for (int dy = 0; dy <= 4; dy++) {
            int[] offsets = (dy == 0) ? new int[]{0} : new int[]{dy, -dy};
            for (int offset : offsets) {
                int y = startY + offset;
                mpos.set(x, y, z);
                BlockPos below = mpos.below();
                if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)
                    && level.getBlockState(mpos).isAir()
                    && level.getBlockState(mpos.above()).isAir()
                    && level.getFluidState(mpos).isEmpty()) {
                    return mpos.immutable();
                }
            }
        }
        return null;
    }
}
