package com.rpg.registry;

import com.rpg.RpgPerfection;
import com.rpg.entity.bear.GrizzlyBearEntity;
import com.rpg.entity.boss.voras.VorasBabyEntity;
import com.rpg.entity.boss.voras.VorasBossEntity;
import com.rpg.entity.boss.voras.VorasCrateEntity;
import com.rpg.entity.boss.voras.VorasEggSacEntity;
import com.rpg.entity.boss.voras.VorasLegEntity;
import com.rpg.entity.boss.voras.VorasTombstoneEntity;
import com.rpg.entity.boss.voras.VorasUndeadBossEntity;
import com.rpg.entity.boss.voras.VorasVenomProjectileEntity;
import com.rpg.entity.boss.voras.VorasWebProjectileEntity;
import com.rpg.entity.crocodile.CrocodileEntity;
import com.rpg.entity.soul_corrupted.SoulCorruptedCreeperEntity;
import com.rpg.entity.soul_corrupted.SoulCorruptedSkeletonEntity;
import com.rpg.entity.soul_corrupted.SoulCorruptedZombieEntity;
import com.rpg.entity.spider.DungeonSpiderEntity;
import com.rpg.entity.spider.SpiderWebEntity;
import com.rpg.entity.spider.SpiderWebProjectileEntity;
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

    // --- Treasure Balloon ---
    public static final ResourceKey<EntityType<?>> TREASURE_BALLOON_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "treasure_balloon")
    );

    public static final EntityType<com.rpg.entity.balloon.TreasureBalloonEntity> TREASURE_BALLOON = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        TREASURE_BALLOON_KEY,
        EntityType.Builder.<com.rpg.entity.balloon.TreasureBalloonEntity>of(com.rpg.entity.balloon.TreasureBalloonEntity::new, MobCategory.MISC)
            .sized(1.2F, 2.2F)
            .clientTrackingRange(10)
            .updateInterval(1)
            .build(TREASURE_BALLOON_KEY)
    );

    // --- Soul Corrupted Mobs ---
    public static final ResourceKey<EntityType<?>> SOUL_CORRUPTED_ZOMBIE_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "soul_corrupted_zombie")
    );
    public static final EntityType<SoulCorruptedZombieEntity> SOUL_CORRUPTED_ZOMBIE = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        SOUL_CORRUPTED_ZOMBIE_KEY,
        EntityType.Builder.<SoulCorruptedZombieEntity>of(SoulCorruptedZombieEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .eyeHeight(1.74F)
            .build(SOUL_CORRUPTED_ZOMBIE_KEY)
    );

    public static final ResourceKey<EntityType<?>> SOUL_CORRUPTED_SKELETON_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "soul_corrupted_skeleton")
    );
    public static final EntityType<SoulCorruptedSkeletonEntity> SOUL_CORRUPTED_SKELETON = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        SOUL_CORRUPTED_SKELETON_KEY,
        EntityType.Builder.<SoulCorruptedSkeletonEntity>of(SoulCorruptedSkeletonEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.99F)
            .eyeHeight(1.74F)
            .build(SOUL_CORRUPTED_SKELETON_KEY)
    );

    public static final ResourceKey<EntityType<?>> SOUL_CORRUPTED_CREEPER_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "soul_corrupted_creeper")
    );
    public static final EntityType<SoulCorruptedCreeperEntity> SOUL_CORRUPTED_CREEPER = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        SOUL_CORRUPTED_CREEPER_KEY,
        EntityType.Builder.<SoulCorruptedCreeperEntity>of(SoulCorruptedCreeperEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.7F)
            .eyeHeight(1.275F)
            .build(SOUL_CORRUPTED_CREEPER_KEY)
    );

    // --- Voras Minions, Projectiles & Reward Entities ---
    public static final ResourceKey<EntityType<?>> VORAS_VENOM_PROJECTILE_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_venom_projectile")
    );
    public static final EntityType<VorasVenomProjectileEntity> VORAS_VENOM_PROJECTILE = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        VORAS_VENOM_PROJECTILE_KEY,
        EntityType.Builder.<VorasVenomProjectileEntity>of(VorasVenomProjectileEntity::new, MobCategory.MISC)
            .sized(0.3F, 0.3F)
            .clientTrackingRange(4)
            .updateInterval(10)
            .build(VORAS_VENOM_PROJECTILE_KEY)
    );

    public static final ResourceKey<EntityType<?>> VORAS_WEB_PROJECTILE_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_web_projectile")
    );
    public static final EntityType<VorasWebProjectileEntity> VORAS_WEB_PROJECTILE = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        VORAS_WEB_PROJECTILE_KEY,
        EntityType.Builder.<VorasWebProjectileEntity>of(VorasWebProjectileEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(4)
            .updateInterval(10)
            .build(VORAS_WEB_PROJECTILE_KEY)
    );

    public static final ResourceKey<EntityType<?>> VORAS_EGG_SAC_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_eggsac")
    );
    public static final EntityType<VorasEggSacEntity> VORAS_EGG_SAC = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        VORAS_EGG_SAC_KEY,
        EntityType.Builder.<VorasEggSacEntity>of(VorasEggSacEntity::new, MobCategory.MONSTER)
            .sized(0.8F, 0.8F)
            .eyeHeight(0.4F)
            .build(VORAS_EGG_SAC_KEY)
    );

    public static final ResourceKey<EntityType<?>> VORAS_BABY_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_baby")
    );
    public static final EntityType<VorasBabyEntity> VORAS_BABY = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        VORAS_BABY_KEY,
        EntityType.Builder.<VorasBabyEntity>of(VorasBabyEntity::new, MobCategory.MONSTER)
            .sized(0.5F, 0.4F)
            .eyeHeight(0.3F)
            .build(VORAS_BABY_KEY)
    );

    public static final ResourceKey<EntityType<?>> VORAS_LEG_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_leg")
    );
    public static final EntityType<VorasLegEntity> VORAS_LEG = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        VORAS_LEG_KEY,
        EntityType.Builder.<VorasLegEntity>of(VorasLegEntity::new, MobCategory.MISC)
            .sized(0.8F, 0.8F)
            .eyeHeight(0.4F)
            .build(VORAS_LEG_KEY)
    );

    public static final ResourceKey<EntityType<?>> VORAS_TOMBSTONE_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_tombstone")
    );
    public static final EntityType<VorasTombstoneEntity> VORAS_TOMBSTONE = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        VORAS_TOMBSTONE_KEY,
        EntityType.Builder.<VorasTombstoneEntity>of(VorasTombstoneEntity::new, MobCategory.MISC)
            .sized(1.2F, 1.5F)
            .eyeHeight(1.0F)
            .build(VORAS_TOMBSTONE_KEY)
    );

    public static final ResourceKey<EntityType<?>> VORAS_CRATE_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_crate")
    );
    public static final EntityType<VorasCrateEntity> VORAS_CRATE = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        VORAS_CRATE_KEY,
        EntityType.Builder.<VorasCrateEntity>of(VorasCrateEntity::new, MobCategory.MISC)
            .sized(1.0F, 1.0F)
            .eyeHeight(0.5F)
            .build(VORAS_CRATE_KEY)
    );

    // --- Voras Boss (Fase 1 y Fase 2 Undead) ---
    public static final ResourceKey<EntityType<?>> VORAS_BOSS_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras")
    );
    public static final EntityType<VorasBossEntity> VORAS_BOSS = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        VORAS_BOSS_KEY,
        EntityType.Builder.<VorasBossEntity>of(VorasBossEntity::new, MobCategory.MONSTER)
            .sized(3.0F, 2.2F)
            .eyeHeight(1.6F)
            .build(VORAS_BOSS_KEY)
    );

    public static final ResourceKey<EntityType<?>> VORAS_UNDEAD_BOSS_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "voras_undead")
    );
    public static final EntityType<VorasUndeadBossEntity> VORAS_UNDEAD_BOSS = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        VORAS_UNDEAD_BOSS_KEY,
        EntityType.Builder.<VorasUndeadBossEntity>of(VorasUndeadBossEntity::new, MobCategory.MONSTER)
            .sized(3.0F, 2.0F)
            .eyeHeight(1.5F)
            .build(VORAS_UNDEAD_BOSS_KEY)
    );

    // --- Dungeon Spider & Web Entities ---
    public static final ResourceKey<EntityType<?>> DUNGEON_SPIDER_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "dungeon_spider")
    );
    public static final EntityType<DungeonSpiderEntity> DUNGEON_SPIDER = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        DUNGEON_SPIDER_KEY,
        EntityType.Builder.<DungeonSpiderEntity>of(DungeonSpiderEntity::new, MobCategory.MONSTER)
            .sized(1.4F, 0.9F)
            .eyeHeight(0.65F)
            .clientTrackingRange(8)
            .build(DUNGEON_SPIDER_KEY)
    );

    public static final ResourceKey<EntityType<?>> SPIDER_WEB_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "spider_web")
    );
    public static final EntityType<SpiderWebEntity> SPIDER_WEB = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        SPIDER_WEB_KEY,
        EntityType.Builder.<SpiderWebEntity>of(SpiderWebEntity::new, MobCategory.MISC)
            .sized(2.5F, 0.9F)
            .clientTrackingRange(8)
            .build(SPIDER_WEB_KEY)
    );

    public static final ResourceKey<EntityType<?>> SPIDER_WEB_PROJECTILE_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "spider_web_projectile")
    );
    public static final EntityType<SpiderWebProjectileEntity> SPIDER_WEB_PROJECTILE = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        SPIDER_WEB_PROJECTILE_KEY,
        EntityType.Builder.<SpiderWebProjectileEntity>of(SpiderWebProjectileEntity::new, MobCategory.MISC)
            .sized(0.3125F, 0.3125F)
            .clientTrackingRange(4)
            .updateInterval(10)
            .build(SPIDER_WEB_PROJECTILE_KEY)
    );

    // --- Illagers ---
    public static final ResourceKey<EntityType<?>> ENCHANTER_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "enchanter")
    );

    public static final EntityType<com.rpg.entity.illager.EnchanterEntity> ENCHANTER = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        ENCHANTER_KEY,
        EntityType.Builder.<com.rpg.entity.illager.EnchanterEntity>of(com.rpg.entity.illager.EnchanterEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .eyeHeight(1.62F)
            .passengerAttachments(2.0F)
            .clientTrackingRange(8)
            .build(ENCHANTER_KEY)
    );

    public static final ResourceKey<EntityType<?>> ICEOLOGER_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "iceologer")
    );

    public static final EntityType<com.rpg.entity.illager.IceologerEntity> ICEOLOGER = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        ICEOLOGER_KEY,
        EntityType.Builder.<com.rpg.entity.illager.IceologerEntity>of(com.rpg.entity.illager.IceologerEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .eyeHeight(1.62F)
            .passengerAttachments(2.0F)
            .clientTrackingRange(8)
            .build(ICEOLOGER_KEY)
    );

    public static final ResourceKey<EntityType<?>> ICE_CHUNK_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ice_chunk")
    );

    public static final EntityType<com.rpg.entity.illager.IceChunkEntity> ICE_CHUNK = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        ICE_CHUNK_KEY,
        EntityType.Builder.<com.rpg.entity.illager.IceChunkEntity>of(com.rpg.entity.illager.IceChunkEntity::new, MobCategory.MISC)
            .sized(1.8F, 1.8F)
            .clientTrackingRange(10)
            .updateInterval(1)
            .build(ICE_CHUNK_KEY)
    );

    public static void init() {
        FabricDefaultAttributeRegistry.register(ENCHANTER, com.rpg.entity.illager.EnchanterEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ICEOLOGER, com.rpg.entity.illager.IceologerEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(TIGER, TigerEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(GRIZZLY_BEAR, GrizzlyBearEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(CROCODILE, CrocodileEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(VORAS_EGG_SAC, VorasEggSacEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(VORAS_BABY, VorasBabyEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(VORAS_LEG, VorasLegEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(VORAS_TOMBSTONE, VorasTombstoneEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(VORAS_CRATE, VorasCrateEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(VORAS_BOSS, VorasBossEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(VORAS_UNDEAD_BOSS, VorasUndeadBossEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(SOUL_CORRUPTED_ZOMBIE, SoulCorruptedZombieEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(SOUL_CORRUPTED_SKELETON, SoulCorruptedSkeletonEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(SOUL_CORRUPTED_CREEPER, SoulCorruptedCreeperEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(DUNGEON_SPIDER, DungeonSpiderEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(TREASURE_BALLOON, com.rpg.entity.balloon.TreasureBalloonEntity.createAttributes());

        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
            MobCategory.MONSTER,
            SOUL_CORRUPTED_ZOMBIE,
            12,
            1,
            1
        );

        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
            MobCategory.MONSTER,
            SOUL_CORRUPTED_SKELETON,
            12,
            1,
            1
        );

        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
            MobCategory.MONSTER,
            SOUL_CORRUPTED_CREEPER,
            12,
            1,
            1
        );

        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_NETHER),
            MobCategory.MONSTER,
            SOUL_CORRUPTED_ZOMBIE,
            25,
            1,
            1
        );

        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_NETHER),
            MobCategory.MONSTER,
            SOUL_CORRUPTED_SKELETON,
            25,
            1,
            1
        );

        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_NETHER),
            MobCategory.MONSTER,
            SOUL_CORRUPTED_CREEPER,
            25,
            1,
            1
        );

        // 1. Tigre: Junglas y todas sus variantes (bastante común)
        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_JUNGLE),
            MobCategory.CREATURE,
            TIGER,
            25,
            2,
            4
        );

        // 2. Oso: Bosques (incluyendo abedul), abeto, taigas
        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_FOREST).or(BiomeSelectors.tag(BiomeTags.IS_TAIGA)),
            MobCategory.CREATURE,
            GRIZZLY_BEAR,
            12,
            1,
            2
        );

        // Oso: Principal mob en Dappled Forest
        BiomeModifications.addSpawn(
            context -> context.getBiomeKey().identifier().getPath().contains("dappled"),
            MobCategory.CREATURE,
            GRIZZLY_BEAR,
            65,
            2,
            4
        );

        // 3. Cocodrilo: Ríos (de forma muy escasa y poco común)
        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_RIVER),
            MobCategory.CREATURE,
            CROCODILE,
            2,
            1,
            1
        );

        // Cocodrilo: Pantanos y pantanos de manglares (donde más común es)
        BiomeModifications.addSpawn(
            BiomeSelectors.includeByKey(
                net.minecraft.world.level.biome.Biomes.SWAMP,
                net.minecraft.world.level.biome.Biomes.MANGROVE_SWAMP
            ),
            MobCategory.CREATURE,
            CROCODILE,
            30,
            2,
            4
        );

        BiomeModifications.addSpawn(
            BiomeSelectors.includeByKey(
                net.minecraft.world.level.biome.Biomes.ICE_SPIKES,
                net.minecraft.world.level.biome.Biomes.JAGGED_PEAKS,
                net.minecraft.world.level.biome.Biomes.FROZEN_PEAKS,
                net.minecraft.world.level.biome.Biomes.SNOWY_SLOPES,
                net.minecraft.world.level.biome.Biomes.GROVE
            ),
            MobCategory.MONSTER,
            ICEOLOGER,
            50,
            1,
            3
        );

        RpgPerfection.LOGGER.info("ModEntities inicializado: TigerEntity, GrizzlyBearEntity y CrocodileEntity registrados.");
    }
}
