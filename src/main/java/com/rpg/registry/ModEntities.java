package com.rpg.registry;

import com.rpg.RpgPerfection;
import com.rpg.entity.miniboss.black_bear.BlackBearEntity;
import com.rpg.entity.miniboss.ice_golem.IceGolemEntity;
import com.rpg.entity.miniboss.sand_golem.SandGolemEntity;
import com.rpg.entity.miniboss.sand_golem.SandstoneBoulderProjectileEntity;
import com.rpg.entity.goblin.DynamiteProjectileEntity;
import com.rpg.entity.predator.dragullager.BloodProjectileEntity;
import com.rpg.entity.predator.dragullager.DragullagerEntity;
import com.rpg.entity.predator.dragullager.VampireBatEntity;
import com.rpg.entity.predator.werewolf.WerewolfEntity;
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
import com.rpg.entity.marine.CrabEntity;
import com.rpg.entity.marine.JellyfishEntity;
import com.rpg.entity.marine.TideguardEntity;
import com.rpg.entity.marine.TideguardWaterProjectileEntity;
import com.rpg.entity.spider.SpiderWebEntity;
import com.rpg.entity.spider.SpiderWebProjectileEntity;
import com.rpg.entity.tiger.TigerEntity;
import com.rpg.entity.zombie.ZombeeEntity;
import com.rpg.entity.cave.RatEntity;
import com.rpg.entity.cave.DeeperEntity;
import com.rpg.entity.cave.EvendeeperEntity;
import com.rpg.entity.goblin.BomberGoblinEntity;
import com.rpg.entity.goblin.GoblinEntity;
import com.rpg.entity.goblin.GoblinRangerEntity;
import com.rpg.entity.goblin.SpearGoblinEntity;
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
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;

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

    // --- Tanda 2: Mobs de Combate y Minijefes ---
    public static final ResourceKey<EntityType<?>> BLACK_BEAR_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "black_bear")
    );
    public static final EntityType<BlackBearEntity> BLACK_BEAR = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        BLACK_BEAR_KEY,
        EntityType.Builder.<BlackBearEntity>of(BlackBearEntity::new, MobCategory.MONSTER)
            .sized(1.6F, 2.0F)
            .eyeHeight(1.7F)
            .clientTrackingRange(10)
            .build(BLACK_BEAR_KEY)
    );

    public static final ResourceKey<EntityType<?>> ICE_GOLEM_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ice_golem")
    );
    public static final EntityType<IceGolemEntity> ICE_GOLEM = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        ICE_GOLEM_KEY,
        EntityType.Builder.<IceGolemEntity>of(IceGolemEntity::new, MobCategory.MONSTER)
            .sized(1.4F, 2.7F)
            .eyeHeight(2.2F)
            .clientTrackingRange(10)
            .build(ICE_GOLEM_KEY)
    );

    public static final ResourceKey<EntityType<?>> SAND_GOLEM_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "sand_golem")
    );
    public static final EntityType<SandGolemEntity> SAND_GOLEM = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        SAND_GOLEM_KEY,
        EntityType.Builder.<SandGolemEntity>of(SandGolemEntity::new, MobCategory.MONSTER)
            .sized(1.6F, 3.2F)
            .eyeHeight(2.7F)
            .clientTrackingRange(10)
            .build(SAND_GOLEM_KEY)
    );

    public static final ResourceKey<EntityType<?>> SANDSTONE_BOULDER_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "sandstone_boulder")
    );
    public static final EntityType<SandstoneBoulderProjectileEntity> SANDSTONE_BOULDER = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        SANDSTONE_BOULDER_KEY,
        EntityType.Builder.<SandstoneBoulderProjectileEntity>of(SandstoneBoulderProjectileEntity::new, MobCategory.MISC)
            .sized(0.7F, 0.7F)
            .clientTrackingRange(4)
            .updateInterval(10)
            .build(SANDSTONE_BOULDER_KEY)
    );

    public static final ResourceKey<EntityType<?>> WEREWOLF_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "werewolf")
    );
    public static final EntityType<WerewolfEntity> WEREWOLF = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        WEREWOLF_KEY,
        EntityType.Builder.<WerewolfEntity>of(WerewolfEntity::new, MobCategory.MONSTER)
            .sized(0.9F, 1.9F)
            .eyeHeight(1.6F)
            .clientTrackingRange(8)
            .build(WEREWOLF_KEY)
    );

    public static final ResourceKey<EntityType<?>> DRAGULLAGER_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "dragullager")
    );
    public static final EntityType<DragullagerEntity> DRAGULLAGER = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        DRAGULLAGER_KEY,
        EntityType.Builder.<DragullagerEntity>of(DragullagerEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .eyeHeight(1.62F)
            .clientTrackingRange(8)
            .build(DRAGULLAGER_KEY)
    );

    public static final ResourceKey<EntityType<?>> BLOOD_PROJECTILE_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "blood_projectile")
    );
    public static final EntityType<BloodProjectileEntity> BLOOD_PROJECTILE = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        BLOOD_PROJECTILE_KEY,
        EntityType.Builder.<BloodProjectileEntity>of(BloodProjectileEntity::new, MobCategory.MISC)
            .sized(0.25F, 0.25F)
            .clientTrackingRange(4)
            .updateInterval(1)
            .build(BLOOD_PROJECTILE_KEY)
    );

    public static final ResourceKey<EntityType<?>> VAMPIRE_BAT_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "vampire_bat")
    );
    public static final EntityType<VampireBatEntity> VAMPIRE_BAT = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        VAMPIRE_BAT_KEY,
        EntityType.Builder.<VampireBatEntity>of(VampireBatEntity::new, MobCategory.MONSTER)
            .sized(0.5F, 0.9F)
            .eyeHeight(0.45F)
            .clientTrackingRange(6)
            .build(VAMPIRE_BAT_KEY)
    );

    // --- Wandering Eye ---
    public static final ResourceKey<EntityType<?>> WANDERING_EYE_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "wandering_eye")
    );
    public static final EntityType<com.rpg.entity.wanderingeye.WanderingEyeEntity> WANDERING_EYE = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        WANDERING_EYE_KEY,
        EntityType.Builder.<com.rpg.entity.wanderingeye.WanderingEyeEntity>of(com.rpg.entity.wanderingeye.WanderingEyeEntity::new, MobCategory.MONSTER)
            .sized(0.8F, 0.8F)
            .eyeHeight(0.4F)
            .clientTrackingRange(8)
            .build(WANDERING_EYE_KEY)
    );

    // --- Orco elite (SPEC-orc) ---
    public static final ResourceKey<EntityType<?>> ORC_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "orc")
    );
    public static final EntityType<com.rpg.entity.orc.OrcEntity> ORC = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        ORC_KEY,
        EntityType.Builder.<com.rpg.entity.orc.OrcEntity>of(com.rpg.entity.orc.OrcEntity::new, MobCategory.MONSTER)
            .sized(0.9F, 1.9F)
            .eyeHeight(1.7F)
            .clientTrackingRange(8)
            .build(ORC_KEY)
    );

    // --- Prisma Craft Marine Mobs ---
    public static final ResourceKey<EntityType<?>> CRAB_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crab")
    );
    public static final EntityType<CrabEntity> CRAB = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        CRAB_KEY,
        EntityType.Builder.<CrabEntity>of(CrabEntity::new, MobCategory.CREATURE)
            .sized(0.6F, 0.4F)
            .eyeHeight(0.3F)
            .clientTrackingRange(8)
            .build(CRAB_KEY)
    );

    public static final ResourceKey<EntityType<?>> JELLYFISH_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "jellyfish")
    );
    public static final EntityType<JellyfishEntity> JELLYFISH = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        JELLYFISH_KEY,
        EntityType.Builder.<JellyfishEntity>of(JellyfishEntity::new, MobCategory.WATER_AMBIENT)
            .sized(0.6F, 0.8F)
            .eyeHeight(0.5F)
            .clientTrackingRange(8)
            .build(JELLYFISH_KEY)
    );

    public static final ResourceKey<EntityType<?>> TIDEGUARD_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "tideguard")
    );
    public static final EntityType<TideguardEntity> TIDEGUARD = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        TIDEGUARD_KEY,
        EntityType.Builder.<TideguardEntity>of(TideguardEntity::new, MobCategory.MONSTER)
            .sized(0.8F, 2.0F)
            .eyeHeight(1.6F)
            .clientTrackingRange(10)
            .build(TIDEGUARD_KEY)
    );

    public static final ResourceKey<EntityType<?>> TIDEGUARD_WATER_PROJECTILE_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "tideguard_water_projectile")
    );
    public static final EntityType<TideguardWaterProjectileEntity> TIDEGUARD_WATER_PROJECTILE = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        TIDEGUARD_WATER_PROJECTILE_KEY,
        EntityType.Builder.<TideguardWaterProjectileEntity>of(TideguardWaterProjectileEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(6)
            .updateInterval(1)
            .build(TIDEGUARD_WATER_PROJECTILE_KEY)
    );

    // --- Zombee (No-muerto volador con abeja y casco de panal) ---
    public static final ResourceKey<EntityType<?>> ZOMBEE_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "zombee")
    );
    public static final EntityType<ZombeeEntity> ZOMBEE = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        ZOMBEE_KEY,
        EntityType.Builder.<ZombeeEntity>of(ZombeeEntity::new, MobCategory.MONSTER)
            .sized(0.7F, 1.95F)
            .eyeHeight(1.74F)
            .passengerAttachments(2.0125F)
            .clientTrackingRange(8)
            .build(ZOMBEE_KEY)
    );

    // --- Fauna Hostil Subterránea (Caverns & Chasms) ---
    public static final ResourceKey<EntityType<?>> RAT_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rat")
    );
    public static final EntityType<RatEntity> RAT = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        RAT_KEY,
        EntityType.Builder.<RatEntity>of(RatEntity::new, MobCategory.MONSTER)
            .sized(0.5F, 0.4F)
            .eyeHeight(0.3F)
            .clientTrackingRange(8)
            .build(RAT_KEY)
    );

    public static final ResourceKey<EntityType<?>> DEEPER_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "deeper")
    );
    public static final EntityType<DeeperEntity> DEEPER = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        DEEPER_KEY,
        EntityType.Builder.<DeeperEntity>of(DeeperEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.7F)
            .clientTrackingRange(8)
            .build(DEEPER_KEY)
    );

    public static final ResourceKey<EntityType<?>> EVENDEEPER_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "evendeeper")
    );
    public static final EntityType<EvendeeperEntity> EVENDEEPER = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        EVENDEEPER_KEY,
        EntityType.Builder.<EvendeeperEntity>of(EvendeeperEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.7F)
            .clientTrackingRange(8)
            .build(EVENDEEPER_KEY)
    );

    // --- Patrullas goblin (SPEC-17): solo spawn por GoblinPatrolManager, sin BiomeModifications ---
    public static final ResourceKey<EntityType<?>> GOBLIN_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "goblin")
    );
    public static final EntityType<GoblinEntity> GOBLIN = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        GOBLIN_KEY,
        EntityType.Builder.<GoblinEntity>of(GoblinEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.0F)
            .eyeHeight(0.9F)
            .clientTrackingRange(8)
            .build(GOBLIN_KEY)
    );

    public static final ResourceKey<EntityType<?>> SPEAR_GOBLIN_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "spear_goblin")
    );
    public static final EntityType<SpearGoblinEntity> SPEAR_GOBLIN = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        SPEAR_GOBLIN_KEY,
        EntityType.Builder.<SpearGoblinEntity>of(SpearGoblinEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.15F)
            .eyeHeight(1.0F)
            .clientTrackingRange(8)
            .build(SPEAR_GOBLIN_KEY)
    );

    public static final ResourceKey<EntityType<?>> GOBLIN_RANGER_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "goblin_ranger")
    );
    public static final EntityType<GoblinRangerEntity> GOBLIN_RANGER = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        GOBLIN_RANGER_KEY,
        EntityType.Builder.<GoblinRangerEntity>of(GoblinRangerEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.05F)
            .eyeHeight(0.95F)
            .clientTrackingRange(8)
            .build(GOBLIN_RANGER_KEY)
    );

    public static final ResourceKey<EntityType<?>> BOMBER_GOBLIN_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "bomber_goblin")
    );
    public static final EntityType<BomberGoblinEntity> BOMBER_GOBLIN = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        BOMBER_GOBLIN_KEY,
        EntityType.Builder.<BomberGoblinEntity>of(BomberGoblinEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.05F)
            .eyeHeight(0.95F)
            .clientTrackingRange(8)
            .build(BOMBER_GOBLIN_KEY)
    );

    public static final ResourceKey<EntityType<?>> DYNAMITE_PROJECTILE_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "dynamite_projectile")
    );
    public static final EntityType<DynamiteProjectileEntity> DYNAMITE_PROJECTILE = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        DYNAMITE_PROJECTILE_KEY,
        EntityType.Builder.<DynamiteProjectileEntity>of(DynamiteProjectileEntity::new, MobCategory.MISC)
            .sized(0.55F, 0.55F)
            .clientTrackingRange(6)
            .updateInterval(10)
            .build(DYNAMITE_PROJECTILE_KEY)
    );

    public static final ResourceKey<EntityType<?>> SEAT_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "seat")
    );

    public static final EntityType<com.rpg.deco.entity.SeatEntity> SEAT = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        SEAT_KEY,
        EntityType.Builder.<com.rpg.deco.entity.SeatEntity>of(com.rpg.deco.entity.SeatEntity::new, net.minecraft.world.entity.MobCategory.MISC)
            .sized(0.001F, 0.001F)
            .noSummon()
            .build(SEAT_KEY)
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
        FabricDefaultAttributeRegistry.register(BLACK_BEAR, BlackBearEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ICE_GOLEM, IceGolemEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(SAND_GOLEM, SandGolemEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(WEREWOLF, WerewolfEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(DRAGULLAGER, DragullagerEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(VAMPIRE_BAT, VampireBatEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(WANDERING_EYE, com.rpg.entity.wanderingeye.WanderingEyeEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(CRAB, CrabEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(JELLYFISH, JellyfishEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(TIDEGUARD, TideguardEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ZOMBEE, ZombeeEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(RAT, RatEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(DEEPER, DeeperEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(EVENDEEPER, EvendeeperEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(GOBLIN, GoblinEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(SPEAR_GOBLIN, SpearGoblinEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(GOBLIN_RANGER, GoblinRangerEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(BOMBER_GOBLIN, BomberGoblinEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ORC, com.rpg.entity.orc.OrcEntity.createAttributes());

        // Reglas de colocación (sin spawns por bioma: las patrullas las crea GoblinPatrolManager)
        SpawnPlacements.register(
            GOBLIN,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            PatrollingMonster::checkPatrollingMonsterSpawnRules
        );
        SpawnPlacements.register(
            SPEAR_GOBLIN,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            PatrollingMonster::checkPatrollingMonsterSpawnRules
        );
        SpawnPlacements.register(
            GOBLIN_RANGER,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            PatrollingMonster::checkPatrollingMonsterSpawnRules
        );
        SpawnPlacements.register(
            BOMBER_GOBLIN,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            PatrollingMonster::checkPatrollingMonsterSpawnRules
        );
        SpawnPlacements.register(
            ORC,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Monster::checkMonsterSpawnRules
        );

        // Reglas de Spawn terrestres para Tanda 2
        SpawnPlacements.register(
            BLACK_BEAR,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            BlackBearEntity::checkBlackBearSpawnRules
        );
        SpawnPlacements.register(
            ICE_GOLEM,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            IceGolemEntity::checkIceGolemSpawnRules
        );
        SpawnPlacements.register(
            SAND_GOLEM,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            SandGolemEntity::checkSandGolemSpawnRules
        );
        SpawnPlacements.register(
            WEREWOLF,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            WerewolfEntity::checkWerewolfSpawnRules
        );
        SpawnPlacements.register(
            DRAGULLAGER,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            DragullagerEntity::checkDragullagerSpawnRules
        );
        SpawnPlacements.register(
            CRAB,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Animal::checkAnimalSpawnRules
        );
        SpawnPlacements.register(
            JELLYFISH,
            SpawnPlacementTypes.IN_WATER,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            WaterAnimal::checkSurfaceWaterAnimalSpawnRules
        );
        SpawnPlacements.register(
            TIDEGUARD,
            SpawnPlacementTypes.IN_WATER,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Monster::checkMonsterSpawnRules
        );
        SpawnPlacements.register(
            ZOMBEE,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Monster::checkMonsterSpawnRules
        );
        SpawnPlacements.register(
            WANDERING_EYE,
            SpawnPlacementTypes.NO_RESTRICTIONS,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            com.rpg.entity.wanderingeye.WanderingEyeEntity::checkWanderingEyeSpawnRules
        );
        SpawnPlacements.register(
            RAT,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            RatEntity::checkRatSpawnRules
        );
        SpawnPlacements.register(
            DEEPER,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            DeeperEntity::checkDeeperSpawnRules
        );
        SpawnPlacements.register(
            EVENDEEPER,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            EvendeeperEntity::checkEvendeeperSpawnRules
        );

        // Reglas de Spawn para Mobs Corruptos de Alma (con reducción estricta en cuevas)
        SpawnPlacements.register(
            SOUL_CORRUPTED_ZOMBIE,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            com.rpg.entity.soul_corrupted.SoulCorruptedSpawnHandler::checkSoulCorruptedSpawnRules
        );
        SpawnPlacements.register(
            SOUL_CORRUPTED_SKELETON,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            com.rpg.entity.soul_corrupted.SoulCorruptedSpawnHandler::checkSoulCorruptedSpawnRules
        );
        SpawnPlacements.register(
            SOUL_CORRUPTED_CREEPER,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            com.rpg.entity.soul_corrupted.SoulCorruptedSpawnHandler::checkSoulCorruptedSpawnRules
        );

        // Pesos subidos de 14 a 24 en Overworld y de 40 a 60 en Nether, con grupos de 1-3,
        // para que las variantes corruptas de alma sean un encuentro habitual.
        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
            MobCategory.MONSTER,
            SOUL_CORRUPTED_ZOMBIE,
            6,
            1,
            3
        );

        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
            MobCategory.MONSTER,
            SOUL_CORRUPTED_SKELETON,
            6,
            1,
            3
        );

        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
            MobCategory.MONSTER,
            SOUL_CORRUPTED_CREEPER,
            6,
            1,
            3
        );

        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_NETHER),
            MobCategory.MONSTER,
            SOUL_CORRUPTED_ZOMBIE,
            12,
            1,
            3
        );

        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_NETHER),
            MobCategory.MONSTER,
            SOUL_CORRUPTED_SKELETON,
            12,
            1,
            3
        );

        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_NETHER),
            MobCategory.MONSTER,
            SOUL_CORRUPTED_CREEPER,
            12,
            1,
            3
        );

        // 1. Tigre: Junglas y todas sus variantes (bastante común)
        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_JUNGLE),
            MobCategory.CREATURE,
            TIGER,
            15,
            2,
            4
        );

        // 2. Oso: Bosques (incluyendo abedul), abeto, taigas
        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_FOREST).or(BiomeSelectors.tag(BiomeTags.IS_TAIGA)),
            MobCategory.CREATURE,
            GRIZZLY_BEAR,
            8,
            1,
            2
        );

        // Oso: Principal mob en Dappled Forest
        BiomeModifications.addSpawn(
            context -> context.getBiomeKey().identifier().getPath().contains("dappled"),
            MobCategory.CREATURE,
            GRIZZLY_BEAR,
            12,
            1,
            2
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

        // Cocodrilo: Pantanos, manglares y turberas (donde más común es)
        BiomeModifications.addSpawn(
            context -> context.getBiomeKey().identifier().getPath().equals("bog") || BiomeSelectors.includeByKey(
                net.minecraft.world.level.biome.Biomes.SWAMP,
                net.minecraft.world.level.biome.Biomes.MANGROVE_SWAMP
            ).test(context),
            MobCategory.CREATURE,
            CROCODILE,
            8,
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
            8,
            1,
            3
        );

        // --- Spawns Naturales de Tanda 2 ---
        // 1. Black Bear: Forest y Flower Forest (peso 2, grupo 1)
        BiomeModifications.addSpawn(
            BiomeSelectors.includeByKey(Biomes.FOREST, Biomes.FLOWER_FOREST),
            MobCategory.MONSTER,
            BLACK_BEAR,
            2,
            1,
            1
        );

        // 2. Ice Golem: Exclusivo de Ice Cave (peso 2, grupo 1)
        BiomeModifications.addSpawn(
            context -> context.getBiomeKey().identifier().getPath().contains("ice_cave"),
            MobCategory.MONSTER,
            ICE_GOLEM,
            2,
            1,
            1
        );

        // 2.1. Sand Golem: Desert Cave (peso 2, grupo 1) y superficie desértica rara (peso 1, grupo 1)
        BiomeModifications.addSpawn(
            context -> context.getBiomeKey().identifier().getPath().contains("desert_cave"),
            MobCategory.MONSTER,
            SAND_GOLEM,
            2,
            1,
            1
        );
        BiomeModifications.addSpawn(
            BiomeSelectors.includeByKey(Biomes.DESERT),
            MobCategory.MONSTER,
            SAND_GOLEM,
            1,
            1,
            1
        );

        // 3. Werewolf: Taigas, Dark Forest, Pale Garden (peso 10, grupo 1-2) y Savanna (peso 3, grupo 1)
        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_TAIGA).or(BiomeSelectors.includeByKey(Biomes.DARK_FOREST, Biomes.PALE_GARDEN)),
            MobCategory.MONSTER,
            WEREWOLF,
            10,
            1,
            2
        );
        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_SAVANNA),
            MobCategory.MONSTER,
            WEREWOLF,
            3,
            1,
            1
        );

        // 4. Dragullager: Dark Forest (peso 8, grupo 1) y Plains (peso 2, grupo 1)
        BiomeModifications.addSpawn(
            BiomeSelectors.includeByKey(Biomes.DARK_FOREST),
            MobCategory.MONSTER,
            DRAGULLAGER,
            8,
            1,
            1
        );
        BiomeModifications.addSpawn(
            BiomeSelectors.includeByKey(Biomes.PLAINS),
            MobCategory.MONSTER,
            DRAGULLAGER,
            2,
            1,
            1
        );

        // 4.1. Spawn base en CUALQUIER bioma del Overworld. NOTA: este peso se SUMA al de los
        // biomas temáticos (taiga/dark forest/etc.), por lo que en esos biomas el peso efectivo
        // de WEREWOLF es 10 + 6 = 16. Intencional para mantener presencia elevada.
        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
            MobCategory.MONSTER,
            WEREWOLF,
            6,
            1,
            2
        );
        // NOTA: peso base acumulativo: en Dark Forest efectivo = 8 + 5 = 13.
        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
            MobCategory.MONSTER,
            DRAGULLAGER,
            5,
            1,
            2
        );

        // 5. Prisma Craft Marine Spawns
        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_BEACH),
            MobCategory.CREATURE,
            CRAB,
            10,
            2,
            4
        );
        BiomeModifications.addSpawn(
            BiomeSelectors.includeByKey(Biomes.WARM_OCEAN),
            MobCategory.CREATURE,
            CRAB,
            6,
            1,
            3
        );
        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_OCEAN),
            MobCategory.WATER_AMBIENT,
            JELLYFISH,
            12,
            2,
            5
        );
        BiomeModifications.addSpawn(
            BiomeSelectors.includeByKey(Biomes.WARM_OCEAN, Biomes.LUKEWARM_OCEAN),
            MobCategory.WATER_AMBIENT,
            JELLYFISH,
            18,
            3,
            6
        );
        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_DEEP_OCEAN),
            MobCategory.MONSTER,
            TIDEGUARD,
            8,
            1,
            2
        );

        // Spawneo de Zombee en bosques y planicies (noche/oscuridad)
        BiomeModifications.addSpawn(
            context -> context.getBiomeKey().identifier().getPath().contains("dappled") || BiomeSelectors.includeByKey(
                Biomes.PLAINS,
                Biomes.SUNFLOWER_PLAINS,
                Biomes.MEADOW,
                Biomes.FOREST,
                Biomes.FLOWER_FOREST,
                Biomes.BIRCH_FOREST,
                Biomes.OLD_GROWTH_BIRCH_FOREST,
                Biomes.DARK_FOREST
            ).test(context),
            MobCategory.MONSTER,
            ZOMBEE,
            15,
            1,
            2
        );

        // --- Fauna Hostil Subterránea (Caverns & Chasms) ---
        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
            MobCategory.MONSTER,
            RAT,
            12,
            3,
            5
        );
        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
            MobCategory.MONSTER,
            DEEPER,
            10,
            1,
            1
        );
        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
            MobCategory.MONSTER,
            EVENDEEPER,
            12,
            1,
            1
        );

        // WANDERING_EYE ahora se spawnea vía WanderingEyeFlockHandler (handler custom, sin cap de MONSTER).

        BiomeModifications.addSpawn(
            BiomeSelectors.tag(BiomeTags.IS_OVERWORLD),
            MobCategory.MONSTER,
            ORC,
            3,
            1,
            2
        );

        RpgPerfection.LOGGER.info("ModEntities inicializado: Fauna hostil subterránea registrada.");
    }
}
