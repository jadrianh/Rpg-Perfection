package com.rpg.registry;

import com.rpg.RpgPerfection;
import com.rpg.entity.bear.GrizzlyBearEntity;
import com.rpg.entity.crocodile.CrocodileEntity;
import com.rpg.entity.tiger.TigerEntity;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {
    public static final ResourceKey<EntityType<?>> TIGER_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "tiger")
    );

    public static final EntityType<TigerEntity> TIGER = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        TIGER_KEY,
        EntityType.Builder.<TigerEntity>of(TigerEntity::new, MobCategory.CREATURE)
            .sized(1.4F, 1.2F)
            .eyeHeight(1.0F)
            .build(TIGER_KEY)
    );

    public static final ResourceKey<EntityType<?>> GRIZZLY_BEAR_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "grizzly_bear")
    );

    public static final EntityType<GrizzlyBearEntity> GRIZZLY_BEAR = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        GRIZZLY_BEAR_KEY,
        EntityType.Builder.<GrizzlyBearEntity>of(GrizzlyBearEntity::new, MobCategory.CREATURE)
            .sized(1.7F, 1.4F)
            .eyeHeight(1.2F)
            .build(GRIZZLY_BEAR_KEY)
    );

    public static final ResourceKey<EntityType<?>> CROCODILE_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crocodile")
    );

    public static final EntityType<CrocodileEntity> CROCODILE = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        CROCODILE_KEY,
        EntityType.Builder.<CrocodileEntity>of(CrocodileEntity::new, MobCategory.CREATURE)
            .sized(1.4F, 0.7F)
            .eyeHeight(0.45F)
            .build(CROCODILE_KEY)
    );

    public static void init() {
        FabricDefaultAttributeRegistry.register(TIGER, TigerEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(GRIZZLY_BEAR, GrizzlyBearEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(CROCODILE, CrocodileEntity.createAttributes());

        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_JUNGLE),
            MobCategory.CREATURE,
            TIGER,
            6,
            1,
            2
        );

        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_TAIGA),
            MobCategory.CREATURE,
            GRIZZLY_BEAR,
            6,
            1,
            2
        );

        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_RIVER),
            MobCategory.CREATURE,
            CROCODILE,
            6,
            1,
            2
        );

        RpgPerfection.LOGGER.info("ModEntities inicializado: TigerEntity, GrizzlyBearEntity y CrocodileEntity registrados.");
    }
}
