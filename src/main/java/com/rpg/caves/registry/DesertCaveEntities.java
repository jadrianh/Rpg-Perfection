package com.rpg.caves.registry;

import com.rpg.RpgPerfection;
import com.rpg.caves.entity.desert.DesertCreeperEntity;
import com.rpg.caves.worldgen.DesertCaveGeneration;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;

public class DesertCaveEntities {

    public static final ResourceKey<EntityType<?>> DESERT_CREEPER_KEY = key("desert_creeper");
    public static final EntityType<DesertCreeperEntity> DESERT_CREEPER = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        DESERT_CREEPER_KEY,
        EntityType.Builder.<DesertCreeperEntity>of(DesertCreeperEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.7F)
            .eyeHeight(1.3F)
            .build(DESERT_CREEPER_KEY)
    );

    private static ResourceKey<EntityType<?>> key(String path) {
        return ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, path));
    }

    public static void init() {
        FabricDefaultAttributeRegistry.register(DESERT_CREEPER, DesertCreeperEntity.createAttributes());

        SpawnPlacements.register(
            DESERT_CREEPER,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Monster::checkMonsterSpawnRules
        );

        BiomeModifications.addSpawn(
            context -> context.getBiomeKey().equals(DesertCaveGeneration.DESERT_CAVE_BIOME),
            MobCategory.MONSTER,
            DESERT_CREEPER,
            8,
            1,
            2
        );
    }
}
