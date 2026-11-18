package com.rpg.caves.registry;

import com.rpg.RpgPerfection;
import com.rpg.caves.entity.ice.BleakZombieEntity;
import com.rpg.caves.entity.ice.FrozenCreeperEntity;
import com.rpg.caves.entity.ice.PaleSpiderEntity;
import com.rpg.caves.entity.ice.YakEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

public class IceCaveEntities {

    public static final ResourceKey<EntityType<?>> FROZEN_CREEPER_KEY = key("frozen_creeper");
    public static final EntityType<FrozenCreeperEntity> FROZEN_CREEPER = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        FROZEN_CREEPER_KEY,
        EntityType.Builder.<FrozenCreeperEntity>of(FrozenCreeperEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.7F)
            .eyeHeight(1.3F)
            .build(FROZEN_CREEPER_KEY)
    );

    public static final ResourceKey<EntityType<?>> BLEAK_ZOMBIE_KEY = key("bleak_zombie");
    public static final EntityType<BleakZombieEntity> BLEAK_ZOMBIE = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        BLEAK_ZOMBIE_KEY,
        EntityType.Builder.<BleakZombieEntity>of(BleakZombieEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .eyeHeight(1.74F)
            .build(BLEAK_ZOMBIE_KEY)
    );

    public static final ResourceKey<EntityType<?>> PALE_SPIDER_KEY = key("pale_spider");
    public static final EntityType<PaleSpiderEntity> PALE_SPIDER = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        PALE_SPIDER_KEY,
        EntityType.Builder.<PaleSpiderEntity>of(PaleSpiderEntity::new, MobCategory.MONSTER)
            .sized(1.4F, 0.9F)
            .eyeHeight(0.65F)
            .build(PALE_SPIDER_KEY)
    );

    public static final ResourceKey<EntityType<?>> YAK_KEY = key("yak");
    public static final EntityType<YakEntity> YAK = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        YAK_KEY,
        EntityType.Builder.<YakEntity>of(YakEntity::new, MobCategory.CREATURE)
            .sized(1.4F, 1.8F)
            .eyeHeight(1.4F)
            .build(YAK_KEY)
    );

    private static ResourceKey<EntityType<?>> key(String path) {
        return ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, path));
    }

    private static <T extends Monster> boolean checkIceCaveMonsterSpawnRules(
        EntityType<T> type,
        ServerLevelAccessor level,
        EntitySpawnReason reason,
        BlockPos pos,
        RandomSource random
    ) {
        // Descartar el 65% de los intentos para evitar sobrepoblación en cuevas abiertas
        if (random.nextFloat() < 0.65F) {
            return false;
        }

        // Control de densidad: evitar que aparezcan grupos pegados en un radio de 16 bloques
        AABB checkArea = new AABB(pos).inflate(16.0);
        if (!level.getEntitiesOfClass(Monster.class, checkArea).isEmpty()) {
            return false;
        }

        return Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    public static void init() {
        FabricDefaultAttributeRegistry.register(FROZEN_CREEPER, FrozenCreeperEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(BLEAK_ZOMBIE, BleakZombieEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(PALE_SPIDER, PaleSpiderEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(YAK, YakEntity.createAttributes());

        // Reglas de Spawn en el suelo con filtro de densidad y probabilidad para evitar hordas concentradas
        SpawnPlacements.register(
            BLEAK_ZOMBIE,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            IceCaveEntities::checkIceCaveMonsterSpawnRules
        );
        SpawnPlacements.register(
            FROZEN_CREEPER,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            IceCaveEntities::checkIceCaveMonsterSpawnRules
        );
        SpawnPlacements.register(
            PALE_SPIDER,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            IceCaveEntities::checkIceCaveMonsterSpawnRules
        );
        SpawnPlacements.register(
            YAK,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            (type, level, reason, pos, random) -> level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP) && level.getFluidState(pos).isEmpty()
        );

        RpgPerfection.LOGGER.info("IceCaveEntities inicializado: Fauna de Ice Cave registrada con reglas de spawn terrestres filtradas.");
    }
}
