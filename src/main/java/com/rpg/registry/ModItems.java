package com.rpg.registry;

import com.rpg.RpgPerfection;
import com.rpg.cooking.item.PreparedFoodItem;
import com.rpg.cooking.item.PreparedFoodItem.EffectEntry;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.item.BarrelChestplateItem;
import com.rpg.item.BearFurItem;
import com.rpg.item.CrocodileChestplateItem;
import com.rpg.item.RpgItems;
import com.rpg.item.WoodenBucketHelmetItem;
import com.rpg.item.material.ModToolMaterials;
import com.rpg.item.weapon.ClaymoreItem;
import com.rpg.item.weapon.GreatHammerItem;
import com.rpg.item.weapon.MaceItem;
import com.rpg.item.weapon.PitchforkItem;
import com.rpg.item.weapon.VorasBowItem;
import com.rpg.item.weapon.VorasTombstoneShieldItem;
import com.rpg.item.weapon.WoodenWheelItem;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.core.Direction;
import com.rpg.security.item.KeyItem;
import com.rpg.architecture.item.RopeItem;
import com.rpg.cooking.item.CropSeedItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.references.ItemIds;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStackTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ModItems {
    // --- Delegados de Cultivos Vanilla/Existentes ---
    public static final Item TOMATO = RpgItems.TOMATO;
    public static final Item TOMATO_SEEDS = RpgItems.TOMATO_SEEDS;
    public static final Item LETTUCE = RpgItems.LETTUCE;
    public static final Item LETTUCE_SEEDS = RpgItems.LETTUCE_SEEDS;
    public static final Item ONION = RpgItems.ONION;
    public static final Item ONION_SEEDS = RpgItems.ONION_SEEDS;
    public static final Item CHILI = RpgItems.CHILI;
    public static final Item CHILI_SEEDS = RpgItems.CHILI_SEEDS;
    public static final Item EGGPLANT = RpgItems.EGGPLANT;
    public static final Item EGGPLANT_SEEDS = RpgItems.EGGPLANT_SEEDS;
    public static final Item CORN = RpgItems.CORN;
    public static final Item CORN_SEEDS = RpgItems.CORN_SEEDS;
    public static final Item PINEAPPLE = RpgItems.PINEAPPLE;
    public static final Item PINEAPPLE_SEEDS = RpgItems.PINEAPPLE_SEEDS;
    public static final Item ORANGE = RpgItems.ORANGE;
    public static final Item ORANGE_SEEDS = RpgItems.ORANGE_SEEDS;
    public static final Item BANANA = RpgItems.BANANA;
    public static final Item BANANA_SEEDS = RpgItems.BANANA_SEEDS;

    // --- Artefactos Base (SPEC-08) ---
    public static final Item BOOTS_OF_SWIFTNESS = RpgItems.BOOTS_OF_SWIFTNESS;
    public static final Item RAGE_GLOVE = RpgItems.RAGE_GLOVE;
    public static final Item DECOY_DUMMY = RpgItems.DECOY_DUMMY;

    // --- Bloques Items ---
    public static final ResourceKey<Item> GRILL_KEY = itemKey("grill");
    public static final Item GRILL = registerItem(
        GRILL_KEY,
        new BlockItem(ModBlocks.GRILL, new Item.Properties().setId(GRILL_KEY).stacksTo(64))
    );

    public static final ResourceKey<Item> TIGER_SPAWN_EGG_KEY = itemKey("tiger_spawn_egg");
    public static final Item TIGER_SPAWN_EGG = registerItem(
        TIGER_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(TIGER_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.TIGER, new CompoundTag()))
        )
    );

    // --- Ítems Derivados del Oso Grizzly ---
    public static final ResourceKey<Item> BEAR_FUR_KEY = itemKey("bear_fur");
    public static final Item BEAR_FUR = registerItem(
        BEAR_FUR_KEY,
        new BearFurItem(new Item.Properties().setId(BEAR_FUR_KEY).stacksTo(64))
    );

    public static final ResourceKey<Item> BLACK_BEAR_FUR_KEY = itemKey("black_bear_fur");
    public static final Item BLACK_BEAR_FUR = registerItem(
        BLACK_BEAR_FUR_KEY,
        new Item(new Item.Properties().setId(BLACK_BEAR_FUR_KEY).stacksTo(64))
    );

    public static final ResourceKey<Item> GRIZZLY_BEAR_SPAWN_EGG_KEY = itemKey("grizzly_bear_spawn_egg");
    public static final Item GRIZZLY_BEAR_SPAWN_EGG = registerItem(
        GRIZZLY_BEAR_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(GRIZZLY_BEAR_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.GRIZZLY_BEAR, new CompoundTag()))
        )
    );

    // --- Ítems Derivados del Cocodrilo ---
    public static final ResourceKey<EquipmentAsset> CROCODILE_EQUIPMENT_ASSET = ResourceKey.create(
        EquipmentAssets.ROOT_ID,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crocodile")
    );

    public static final TagKey<Item> REPAIRS_CROCODILE_ARMOR = TagKey.create(
        Registries.ITEM,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "repairs_crocodile_armor")
    );

    public static final TagKey<Item> UNIQUE_ITEMS = TagKey.create(
        Registries.ITEM,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "unique")
    );

    public static final TagKey<Item> SPECIAL_ITEMS = TagKey.create(
        Registries.ITEM,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "special")
    );

    public static final ArmorMaterial CROCODILE_ARMOR_MATERIAL = new ArmorMaterial(
        22,
        Map.of(
            ArmorType.CHESTPLATE, 7,
            ArmorType.BOOTS, 2,
            ArmorType.LEGGINGS, 5,
            ArmorType.HELMET, 3,
            ArmorType.BODY, 7
        ),
        25,
        SoundEvents.ARMOR_EQUIP_TURTLE,
        1.0F,
        0.0F,
        REPAIRS_CROCODILE_ARMOR,
        CROCODILE_EQUIPMENT_ASSET
    );

    public static final ResourceKey<Item> CROCODILE_SCUTE_KEY = itemKey("crocodile_scute");
    public static final Item CROCODILE_SCUTE = registerItem(
        CROCODILE_SCUTE_KEY,
        new Item(new Item.Properties().setId(CROCODILE_SCUTE_KEY).stacksTo(64))
    );

    public static final ResourceKey<Item> CROCODILE_CHESTPLATE_KEY = itemKey("crocodile_chestplate");
    public static final Item CROCODILE_CHESTPLATE = registerItem(
        CROCODILE_CHESTPLATE_KEY,
        new CrocodileChestplateItem(
            new Item.Properties()
                .setId(CROCODILE_CHESTPLATE_KEY)
                .humanoidArmor(CROCODILE_ARMOR_MATERIAL, ArmorType.CHESTPLATE)
                .repairable(REPAIRS_CROCODILE_ARMOR)
        )
    );

    public static final ResourceKey<Item> CROCODILE_EGG_KEY = itemKey("crocodile_egg");
    public static final Item CROCODILE_EGG = registerItem(
        CROCODILE_EGG_KEY,
        new BlockItem(ModBlocks.CROCODILE_EGG, new Item.Properties().setId(CROCODILE_EGG_KEY).stacksTo(16))
    );

    public static final ResourceKey<Item> CROCODILE_SPAWN_EGG_KEY = itemKey("crocodile_spawn_egg");
    public static final Item CROCODILE_SPAWN_EGG = registerItem(
        CROCODILE_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(CROCODILE_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.CROCODILE, new CompoundTag()))
        )
    );

    // --- Set Caballero Barril (Barrel Knight) ---
    public static final ResourceKey<EquipmentAsset> BARREL_KNIGHT_EQUIPMENT_ASSET = ResourceKey.create(
        EquipmentAssets.ROOT_ID,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "barrel_knight")
    );

    public static final ArmorMaterial BARREL_KNIGHT_ARMOR_MATERIAL = new ArmorMaterial(
        18,
        Map.of(
            ArmorType.HELMET, 2,
            ArmorType.CHESTPLATE, 6,
            ArmorType.LEGGINGS, 5,
            ArmorType.BOOTS, 2
        ),
        12,
        SoundEvents.ARMOR_EQUIP_GENERIC,
        1.0F,
        0.05F,
        ItemTags.PLANKS,
        BARREL_KNIGHT_EQUIPMENT_ASSET
    );

    public static final ResourceKey<Item> WOODEN_BUCKET_HELMET_KEY = itemKey("wooden_bucket_helmet");
    public static final Item WOODEN_BUCKET_HELMET = registerItem(
        WOODEN_BUCKET_HELMET_KEY,
        new WoodenBucketHelmetItem(
            new Item.Properties()
                .setId(WOODEN_BUCKET_HELMET_KEY)
                .humanoidArmor(BARREL_KNIGHT_ARMOR_MATERIAL, ArmorType.HELMET)
                .repairable(ItemTags.PLANKS)
        )
    );

    public static final ResourceKey<Item> BARREL_CHESTPLATE_KEY = itemKey("barrel_chestplate");
    public static final Item BARREL_CHESTPLATE = registerItem(
        BARREL_CHESTPLATE_KEY,
        new BarrelChestplateItem(
            new Item.Properties()
                .setId(BARREL_CHESTPLATE_KEY)
                .humanoidArmor(BARREL_KNIGHT_ARMOR_MATERIAL, ArmorType.CHESTPLATE)
                .repairable(ItemTags.PLANKS)
        )
    );

    public static final ResourceKey<Item> BARREL_RUNE_KEY = itemKey("barrel_rune");
    public static final Item BARREL_RUNE = registerItem(
        BARREL_RUNE_KEY,
        new Item(new Item.Properties().setId(BARREL_RUNE_KEY).stacksTo(64))
    );

    public static final ResourceKey<Item> SLOT_RUNE_KEY = itemKey("slot_rune");
    public static final Item SLOT_RUNE = registerItem(
        SLOT_RUNE_KEY,
        new Item(new Item.Properties().setId(SLOT_RUNE_KEY).stacksTo(64))
    );

    public static final ResourceKey<Item> BACKPACK_KEY = itemKey("backpack");
    public static final Item BACKPACK = registerItem(
        BACKPACK_KEY,
        new com.rpg.item.BackpackItem(
            new Item.Properties()
                .setId(BACKPACK_KEY)
                .stacksTo(1)
                .component(ModDataComponents.BACKPACK_SLOTS, com.rpg.item.BackpackItem.MIN_SLOTS)
                .component(ModDataComponents.BACKPACK_COSMETIC, com.rpg.item.BackpackItem.DEFAULT_COSMETIC)
        )
    );

    public static final ResourceKey<Item> SATCHEL_KEY = itemKey("satchel");
    public static final Item SATCHEL = registerItem(
        SATCHEL_KEY,
        new com.rpg.item.SatchelItem(
            new Item.Properties()
                .setId(SATCHEL_KEY)
                .stacksTo(1)
                .component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
                .component(DataComponents.DYED_COLOR, new net.minecraft.world.item.component.DyedItemColor(com.rpg.item.SatchelItem.DEFAULT_COLOR))
        )
    );

    // --- Soul Corrupted Mobs & Drops ---
    public static final ResourceKey<Item> SOUL_SHARD_KEY = itemKey("soul_shard");
    public static final Item SOUL_SHARD = registerItem(
        SOUL_SHARD_KEY,
        new Item(new Item.Properties().setId(SOUL_SHARD_KEY).stacksTo(64))
    );

    public static final ResourceKey<Item> SOUL_FRAGMENT_KEY = itemKey("soul_fragment");
    public static final Item SOUL_FRAGMENT = registerItem(
        SOUL_FRAGMENT_KEY,
        new Item(new Item.Properties().setId(SOUL_FRAGMENT_KEY).stacksTo(64))
    );

    public static final ResourceKey<Item> SOUL_CRYSTAL_KEY = itemKey("soul_crystal");
    public static final Item SOUL_CRYSTAL = registerItem(
        SOUL_CRYSTAL_KEY,
        new Item(new Item.Properties().setId(SOUL_CRYSTAL_KEY).stacksTo(64))
    );

    public static final ResourceKey<Item> SOUL_CORRUPTED_ZOMBIE_SPAWN_EGG_KEY = itemKey("soul_corrupted_zombie_spawn_egg");
    public static final Item SOUL_CORRUPTED_ZOMBIE_SPAWN_EGG = registerItem(
        SOUL_CORRUPTED_ZOMBIE_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(SOUL_CORRUPTED_ZOMBIE_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.SOUL_CORRUPTED_ZOMBIE, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> SOUL_CORRUPTED_SKELETON_SPAWN_EGG_KEY = itemKey("soul_corrupted_skeleton_spawn_egg");
    public static final Item SOUL_CORRUPTED_SKELETON_SPAWN_EGG = registerItem(
        SOUL_CORRUPTED_SKELETON_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(SOUL_CORRUPTED_SKELETON_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.SOUL_CORRUPTED_SKELETON, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> SOUL_CORRUPTED_CREEPER_SPAWN_EGG_KEY = itemKey("soul_corrupted_creeper_spawn_egg");
    public static final Item SOUL_CORRUPTED_CREEPER_SPAWN_EGG = registerItem(
        SOUL_CORRUPTED_CREEPER_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(SOUL_CORRUPTED_CREEPER_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.SOUL_CORRUPTED_CREEPER, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> DUNGEON_SPIDER_SPAWN_EGG_KEY = itemKey("dungeon_spider_spawn_egg");
    public static final Item DUNGEON_SPIDER_SPAWN_EGG = registerItem(
        DUNGEON_SPIDER_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(DUNGEON_SPIDER_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.DUNGEON_SPIDER, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> ENCHANTER_SPAWN_EGG_KEY = itemKey("enchanter_spawn_egg");
    public static final Item ENCHANTER_SPAWN_EGG = registerItem(
        ENCHANTER_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(ENCHANTER_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.ENCHANTER, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> ICEOLOGER_SPAWN_EGG_KEY = itemKey("iceologer_spawn_egg");
    public static final Item ICEOLOGER_SPAWN_EGG = registerItem(
        ICEOLOGER_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(ICEOLOGER_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.ICEOLOGER, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> ILLUSIONER_SPAWN_EGG_KEY = itemKey("illusioner_spawn_egg");
    public static final Item ILLUSIONER_SPAWN_EGG = registerItem(
        ILLUSIONER_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(ILLUSIONER_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(EntityTypes.ILLUSIONER, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> ILUSIONER_SPAWN_EGG_KEY = itemKey("ilusioner_spawn_egg");
    public static final Item ILUSIONER_SPAWN_EGG = registerItem(
        ILUSIONER_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(ILUSIONER_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(EntityTypes.ILLUSIONER, new CompoundTag()))
        )
    );

    // --- Spawn Eggs de Tanda 2 ---
    public static final ResourceKey<Item> BLACK_BEAR_SPAWN_EGG_KEY = itemKey("black_bear_spawn_egg");
    public static final Item BLACK_BEAR_SPAWN_EGG = registerItem(
        BLACK_BEAR_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(BLACK_BEAR_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.BLACK_BEAR, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> ICE_GOLEM_SPAWN_EGG_KEY = itemKey("ice_golem_spawn_egg");
    public static final Item ICE_GOLEM_SPAWN_EGG = registerItem(
        ICE_GOLEM_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(ICE_GOLEM_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.ICE_GOLEM, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> SAND_GOLEM_SPAWN_EGG_KEY = itemKey("sand_golem_spawn_egg");
    public static final Item SAND_GOLEM_SPAWN_EGG = registerItem(
        SAND_GOLEM_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(SAND_GOLEM_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.SAND_GOLEM, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> WEREWOLF_SPAWN_EGG_KEY = itemKey("werewolf_spawn_egg");
    public static final Item WEREWOLF_SPAWN_EGG = registerItem(
        WEREWOLF_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(WEREWOLF_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.WEREWOLF, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> DRAGULLAGER_SPAWN_EGG_KEY = itemKey("dragullager_spawn_egg");
    public static final Item DRAGULLAGER_SPAWN_EGG = registerItem(
        DRAGULLAGER_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(DRAGULLAGER_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.DRAGULLAGER, new CompoundTag()))
        )
    );

    // --- Prisma Craft Marine Spawn Eggs ---
    public static final ResourceKey<Item> CRAB_SPAWN_EGG_KEY = itemKey("crab_spawn_egg");
    public static final Item CRAB_SPAWN_EGG = registerItem(
        CRAB_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(CRAB_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.CRAB, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> JELLYFISH_SPAWN_EGG_KEY = itemKey("jellyfish_spawn_egg");
    public static final Item JELLYFISH_SPAWN_EGG = registerItem(
        JELLYFISH_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(JELLYFISH_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.JELLYFISH, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> TIDEGUARD_SPAWN_EGG_KEY = itemKey("tideguard_spawn_egg");
    public static final Item TIDEGUARD_SPAWN_EGG = registerItem(
        TIDEGUARD_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(TIDEGUARD_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.TIDEGUARD, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> ZOMBEE_SPAWN_EGG_KEY = itemKey("zombee_spawn_egg");
    public static final Item ZOMBEE_SPAWN_EGG = registerItem(
        ZOMBEE_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(ZOMBEE_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.ZOMBEE, new CompoundTag()))
        )
    );

    // --- Spawn Eggs Caverns & Chasms ---
    public static final ResourceKey<Item> RAT_SPAWN_EGG_KEY = itemKey("rat_spawn_egg");
    public static final Item RAT_SPAWN_EGG = registerItem(
        RAT_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(RAT_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.RAT, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> DEEPER_SPAWN_EGG_KEY = itemKey("deeper_spawn_egg");
    public static final Item DEEPER_SPAWN_EGG = registerItem(
        DEEPER_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(DEEPER_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.DEEPER, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> EVENDEEPER_SPAWN_EGG_KEY = itemKey("evendeeper_spawn_egg");
    public static final Item EVENDEEPER_SPAWN_EGG = registerItem(
        EVENDEEPER_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(EVENDEEPER_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.EVENDEEPER, new CompoundTag()))
        )
    );

    // --- Ítems y Bloques de Oro (Afinidad Áurea) ---
    public static final ResourceKey<Item> GOLD_BUCKET_KEY = itemKey("gold_bucket");
    public static final Item GOLD_BUCKET = registerItem(
        GOLD_BUCKET_KEY,
        new com.rpg.item.bucket.GoldBucketItem(
            new Item.Properties()
                .setId(GOLD_BUCKET_KEY)
                .stacksTo(1)
                .component(ModDataComponents.GOLD_BUCKET_CONTENTS, com.rpg.item.bucket.GoldBucketContents.EMPTY)
        )
    );

    public static final ResourceKey<Item> GOLDEN_LADDER_KEY = itemKey("golden_ladder");
    public static final Item GOLDEN_LADDER = registerItem(
        GOLDEN_LADDER_KEY,
        new BlockItem(ModBlocks.GOLDEN_LADDER, new Item.Properties().setId(GOLDEN_LADDER_KEY).stacksTo(64))
    );

    // --- Platos Preparados y Consumibles ---

    // 1. Fried Egg
    public static final ResourceKey<Item> FRIED_EGG_KEY = itemKey("fried_egg");
    public static final Item FRIED_EGG = registerItem(
        FRIED_EGG_KEY,
        new PreparedFoodItem(foodProps(FRIED_EGG_KEY, new FoodProperties(4, 0.6f, false)))
    );

    // 2. Apple Pie (Suerte 3:00)
    public static final ResourceKey<Item> APPLE_PIE_KEY = itemKey("apple_pie");
    public static final Item APPLE_PIE = registerItem(
        APPLE_PIE_KEY,
        new PreparedFoodItem(
            foodProps(APPLE_PIE_KEY, new FoodProperties(8, 0.8f, false)),
            null,
            List.of(new EffectEntry(MobEffects.LUCK, 3600, 0))
        )
    );

    // 3. Chocolate Pie (Velocidad III 3:00)
    public static final ResourceKey<Item> CHOCOLATE_PIE_KEY = itemKey("chocolate_pie");
    public static final Item CHOCOLATE_PIE = registerItem(
        CHOCOLATE_PIE_KEY,
        new PreparedFoodItem(
            foodProps(CHOCOLATE_PIE_KEY, new FoodProperties(8, 0.8f, false)),
            null,
            List.of(new EffectEntry(MobEffects.SPEED, 3600, 2))
        )
    );

    // 4. Sweet Berry Cheesecake (Consumible, Haste 3:00)
    public static final ResourceKey<Item> SWEET_BERRY_CHEESECAKE_KEY = itemKey("sweet_berry_cheesecake");
    public static final Item SWEET_BERRY_CHEESECAKE = registerItem(
        SWEET_BERRY_CHEESECAKE_KEY,
        new PreparedFoodItem(
            foodProps(SWEET_BERRY_CHEESECAKE_KEY, new FoodProperties(8, 0.8f, false)),
            null,
            List.of(new EffectEntry(MobEffects.HASTE, 3600, 0))
        )
    );

    // 5. Onion Soup (Saturación 1:00, cuenco)
    public static final ResourceKey<Item> ONION_SOUP_KEY = itemKey("onion_soup");
    public static final Item ONION_SOUP = registerItem(
        ONION_SOUP_KEY,
        new PreparedFoodItem(
            foodProps(ONION_SOUP_KEY, new FoodProperties(6, 0.8f, false)),
            Items.BOWL,
            List.of(new EffectEntry(MobEffects.SATURATION, 1200, 0))
        )
    );

    // 6. Nether Salad (Fire Resistance I 1:00, cuenco)
    public static final ResourceKey<Item> NETHER_SALAD_KEY = itemKey("nether_salad");
    public static final Item NETHER_SALAD = registerItem(
        NETHER_SALAD_KEY,
        new PreparedFoodItem(
            foodProps(NETHER_SALAD_KEY, new FoodProperties(7, 0.8f, false)),
            Items.BOWL,
            List.of(new EffectEntry(MobEffects.FIRE_RESISTANCE, 1200, 0))
        )
    );

    // 7. Steak and Potatoes (Fuerza I 1:00, cuenco)
    public static final ResourceKey<Item> STEAK_AND_POTATOES_KEY = itemKey("steak_and_potatoes");
    public static final Item STEAK_AND_POTATOES = registerItem(
        STEAK_AND_POTATOES_KEY,
        new PreparedFoodItem(
            foodProps(STEAK_AND_POTATOES_KEY, new FoodProperties(10, 0.9f, false)),
            Items.BOWL,
            List.of(new EffectEntry(MobEffects.STRENGTH, 1200, 0))
        )
    );

    // 8. Roasted Mutton Chops (Regeneración I 1:00, cuenco)
    public static final ResourceKey<Item> ROASTED_MUTTON_CHOPS_KEY = itemKey("roasted_mutton_chops");
    public static final Item ROASTED_MUTTON_CHOPS = registerItem(
        ROASTED_MUTTON_CHOPS_KEY,
        new PreparedFoodItem(
            foodProps(ROASTED_MUTTON_CHOPS_KEY, new FoodProperties(9, 0.8f, false)),
            Items.BOWL,
            List.of(new EffectEntry(MobEffects.REGENERATION, 1200, 0))
        )
    );

    // 9. Squid Ink Pasta (Visión Nocturna + Gracia de Delfín 1:00, cuenco)
    public static final ResourceKey<Item> SQUID_INK_PASTA_KEY = itemKey("squid_ink_pasta");
    public static final Item SQUID_INK_PASTA = registerItem(
        SQUID_INK_PASTA_KEY,
        new PreparedFoodItem(
            foodProps(SQUID_INK_PASTA_KEY, new FoodProperties(8, 0.8f, false)),
            Items.BOWL,
            List.of(
                new EffectEntry(MobEffects.NIGHT_VISION, 1200, 0),
                new EffectEntry(MobEffects.DOLPHINS_GRACE, 1200, 0)
            )
        )
    );

    // 10. Roast Chicken (Resistencia I 1:00, cuenco) & Special (Resistencia II 2:00)
    public static final ResourceKey<Item> ROAST_CHICKEN_KEY = itemKey("roast_chicken");
    public static final Item ROAST_CHICKEN = registerItem(
        ROAST_CHICKEN_KEY,
        new PreparedFoodItem(
            foodProps(ROAST_CHICKEN_KEY, new FoodProperties(9, 0.8f, false)),
            Items.BOWL,
            List.of(new EffectEntry(MobEffects.RESISTANCE, 1200, 0))
        )
    );

    public static final ResourceKey<Item> ROAST_CHICKEN_SPECIAL_KEY = itemKey("roast_chicken_special");
    public static final Item ROAST_CHICKEN_SPECIAL = registerItem(
        ROAST_CHICKEN_SPECIAL_KEY,
        new PreparedFoodItem(
            foodProps(ROAST_CHICKEN_SPECIAL_KEY, new FoodProperties(13, 1.0f, false)).stacksTo(16),
            Items.BOWL,
            List.of(new EffectEntry(MobEffects.RESISTANCE, 2400, 1))
        )
    );

    // 11. Grilled Salmon (Nado Veloz / Gracia de Delfín + Respiración Acuática 1:00, cuenco)
    public static final ResourceKey<Item> GRILLED_SALMON_KEY = itemKey("grilled_salmon");
    public static final Item GRILLED_SALMON = registerItem(
        GRILLED_SALMON_KEY,
        new PreparedFoodItem(
            foodProps(GRILLED_SALMON_KEY, new FoodProperties(9, 0.8f, false)),
            Items.BOWL,
            List.of(
                new EffectEntry(MobEffects.DOLPHINS_GRACE, 1200, 0),
                new EffectEntry(MobEffects.WATER_BREATHING, 1200, 0)
            )
        )
    );

    // 12. Honey Glazed Ham (Resistencia II + Saturación 1:00) & Special (Resistencia III + Saturación II 2:00)
    public static final ResourceKey<Item> HONEY_GLAZED_HAM_KEY = itemKey("honey_glazed_ham");
    public static final Item HONEY_GLAZED_HAM = registerItem(
        HONEY_GLAZED_HAM_KEY,
        new PreparedFoodItem(
            foodProps(HONEY_GLAZED_HAM_KEY, new FoodProperties(10, 0.9f, false)),
            Items.BOWL,
            List.of(
                new EffectEntry(MobEffects.RESISTANCE, 1200, 1),
                new EffectEntry(MobEffects.SATURATION, 1200, 0)
            )
        )
    );

    public static final ResourceKey<Item> HONEY_GLAZED_HAM_SPECIAL_KEY = itemKey("honey_glazed_ham_special");
    public static final Item HONEY_GLAZED_HAM_SPECIAL = registerItem(
        HONEY_GLAZED_HAM_SPECIAL_KEY,
        new PreparedFoodItem(
            foodProps(HONEY_GLAZED_HAM_SPECIAL_KEY, new FoodProperties(14, 1.0f, false)).stacksTo(16),
            Items.BOWL,
            List.of(
                new EffectEntry(MobEffects.RESISTANCE, 2400, 2),
                new EffectEntry(MobEffects.SATURATION, 2400, 1)
            )
        )
    );

    // 13. Gleaming Salad (Absorción II 1:00) & Special (Absorción IV 2:00)
    public static final ResourceKey<Item> GLEAMING_SALAD_KEY = itemKey("gleaming_salad");
    public static final Item GLEAMING_SALAD = registerItem(
        GLEAMING_SALAD_KEY,
        new PreparedFoodItem(
            foodProps(GLEAMING_SALAD_KEY, new FoodProperties(7, 0.8f, false)),
            Items.BOWL,
            List.of(new EffectEntry(MobEffects.ABSORPTION, 1200, 1))
        )
    );

    public static final ResourceKey<Item> GLEAMING_SALAD_SPECIAL_KEY = itemKey("gleaming_salad_special");
    public static final Item GLEAMING_SALAD_SPECIAL = registerItem(
        GLEAMING_SALAD_SPECIAL_KEY,
        new PreparedFoodItem(
            foodProps(GLEAMING_SALAD_SPECIAL_KEY, new FoodProperties(10, 1.0f, false)).stacksTo(16),
            Items.BOWL,
            List.of(new EffectEntry(MobEffects.ABSORPTION, 2400, 3))
        )
    );

    // 14. Stuffed Pumpkin (Saturación II 1:00, cuenco, stack 64) & Special (Saturación II 2:00, cuenco, stack 16)
    public static final ResourceKey<Item> STUFFED_PUMPKIN_KEY = itemKey("stuffed_pumpkin");
    public static final Item STUFFED_PUMPKIN = registerItem(
        STUFFED_PUMPKIN_KEY,
        new PreparedFoodItem(
            foodProps(STUFFED_PUMPKIN_KEY, new FoodProperties(10, 0.9f, false)),
            Items.BOWL,
            List.of(new EffectEntry(MobEffects.SATURATION, 1200, 1))
        )
    );

    public static final ResourceKey<Item> STUFFED_PUMPKIN_SPECIAL_KEY = itemKey("stuffed_pumpkin_special");
    public static final Item STUFFED_PUMPKIN_SPECIAL = registerItem(
        STUFFED_PUMPKIN_SPECIAL_KEY,
        new PreparedFoodItem(
            foodProps(STUFFED_PUMPKIN_SPECIAL_KEY, new FoodProperties(14, 1.0f, false)).stacksTo(16),
            Items.BOWL,
            List.of(new EffectEntry(MobEffects.SATURATION, 2400, 1))
        )
    );

    // --- Voras Boss Rewards ---
    public static final ResourceKey<Item> VORAS_BOW_KEY = itemKey("voras_bow");
    public static final Item VORAS_BOW = registerItem(
        VORAS_BOW_KEY,
        new VorasBowItem(
            new Item.Properties()
                .setId(VORAS_BOW_KEY)
                .durability(600)
                .enchantable(1)
                .rarity(Rarity.EPIC)
                .component(ModDataComponents.RARITY, ArtifactRarity.UNIQUE)
        )
    );

    public static final ResourceKey<Item> VORAS_TOMBSTONE_SHIELD_KEY = itemKey("voras_tombstone_shield");
    public static final Item VORAS_TOMBSTONE_SHIELD = registerItem(
        VORAS_TOMBSTONE_SHIELD_KEY,
        new VorasTombstoneShieldItem(
            new Item.Properties()
                .setId(VORAS_TOMBSTONE_SHIELD_KEY)
                .durability(650)
                .rarity(Rarity.EPIC)
                .component(ModDataComponents.RARITY, ArtifactRarity.UNIQUE)
                .component(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY)
                .repairable(ItemTags.WOODEN_TOOL_MATERIALS)
                .equippableUnswappable(EquipmentSlot.OFFHAND)
                .delayedComponent(DataComponents.BLOCKS_ATTACKS, lookupProvider -> new BlocksAttacks(
                    0.25f,
                    1.0f,
                    List.of(new BlocksAttacks.DamageReduction(90.0f, Optional.empty(), 0.0f, 1.0f)),
                    new BlocksAttacks.ItemDamageFunction(3.0f, 1.0f, 1.0f),
                    Optional.of(lookupProvider.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
                    Optional.of(SoundEvents.SHIELD_BLOCK),
                    Optional.of(SoundEvents.SHIELD_BREAK)
                ))
                .component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK)
        )
    );

    public static final ResourceKey<Item> PITCHFORK_KEY = itemKey("pitchfork");
    public static final Item PITCHFORK = registerItem(
        PITCHFORK_KEY,
        new PitchforkItem(
            new Item.Properties()
                .setId(PITCHFORK_KEY)
                .spear(ToolMaterial.IRON, 0.95f, 0.95f, 0.6f, 2.5f, 11.0f, 6.75f, 5.1f, 11.25f, 4.6f)
                .durability(550)
                .rarity(Rarity.RARE)
                .component(ModDataComponents.RARITY, ArtifactRarity.SPECIAL)
        )
    );

    public static final ResourceKey<Item> WOODEN_WHEEL_KEY = itemKey("wooden_wheel");
    public static final Item WOODEN_WHEEL = registerItem(
        WOODEN_WHEEL_KEY,
        new WoodenWheelItem(
            new Item.Properties()
                .setId(WOODEN_WHEEL_KEY)
                .durability(500)
                .rarity(Rarity.RARE)
                .component(ModDataComponents.RARITY, ArtifactRarity.SPECIAL)
                .component(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY)
                .repairable(ItemTags.WOODEN_TOOL_MATERIALS)
                .equippableUnswappable(EquipmentSlot.OFFHAND)
                .delayedComponent(DataComponents.BLOCKS_ATTACKS, lookupProvider -> new BlocksAttacks(
                    0.25f,
                    1.0f,
                    List.of(new BlocksAttacks.DamageReduction(90.0f, Optional.empty(), 0.0f, 1.0f)),
                    new BlocksAttacks.ItemDamageFunction(3.0f, 1.0f, 1.0f),
                    Optional.of(lookupProvider.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
                    Optional.of(SoundEvents.SHIELD_BLOCK),
                    Optional.of(SoundEvents.SHIELD_BREAK)
                ))
                .component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK)
        )
    );

    // --- Armas Pesadas RPG: Claymore, Great Hammer, Mace ---

    // --- Claymores ---
    public static final ResourceKey<Item> IRON_CLAYMORE_KEY = itemKey("iron_claymore");
    public static final Item IRON_CLAYMORE = registerItem(
        IRON_CLAYMORE_KEY,
        new ClaymoreItem(
            ToolMaterial.IRON, 5.0f, -2.8f,
            new Item.Properties().setId(IRON_CLAYMORE_KEY).durability(350)
        )
    );

    public static final ResourceKey<Item> GOLDEN_CLAYMORE_KEY = itemKey("golden_claymore");
    public static final Item GOLDEN_CLAYMORE = registerItem(
        GOLDEN_CLAYMORE_KEY,
        new ClaymoreItem(
            ToolMaterial.GOLD, 5.0f, -2.8f,
            new Item.Properties().setId(GOLDEN_CLAYMORE_KEY).durability(64)
        )
    );

    public static final ResourceKey<Item> DIAMOND_CLAYMORE_KEY = itemKey("diamond_claymore");
    public static final Item DIAMOND_CLAYMORE = registerItem(
        DIAMOND_CLAYMORE_KEY,
        new ClaymoreItem(
            ToolMaterial.DIAMOND, 5.0f, -2.8f,
            new Item.Properties().setId(DIAMOND_CLAYMORE_KEY).durability(1661)
        )
    );

    public static final ResourceKey<Item> NETHERITE_CLAYMORE_KEY = itemKey("netherite_claymore");
    public static final Item NETHERITE_CLAYMORE = registerItem(
        NETHERITE_CLAYMORE_KEY,
        new ClaymoreItem(
            ToolMaterial.NETHERITE, 5.0f, -2.8f,
            new Item.Properties().setId(NETHERITE_CLAYMORE_KEY).durability(2131).fireResistant()
        )
    );

    public static final ResourceKey<Item> RUBY_CLAYMORE_KEY = itemKey("ruby_claymore");
    public static final Item RUBY_CLAYMORE = registerItem(
        RUBY_CLAYMORE_KEY,
        new ClaymoreItem(
            ModToolMaterials.RUBY, 5.0f, -2.8f,
            new Item.Properties().setId(RUBY_CLAYMORE_KEY).durability(1950).fireResistant().rarity(Rarity.RARE)
        )
    );

    // --- Great Hammers ---
    public static final ResourceKey<Item> IRON_GREAT_HAMMER_KEY = itemKey("iron_great_hammer");
    public static final Item IRON_GREAT_HAMMER = registerItem(
        IRON_GREAT_HAMMER_KEY,
        new GreatHammerItem(
            ToolMaterial.IRON, 7.0f, -3.2f,
            new Item.Properties().setId(IRON_GREAT_HAMMER_KEY).durability(450)
        )
    );

    public static final ResourceKey<Item> GOLDEN_GREAT_HAMMER_KEY = itemKey("golden_great_hammer");
    public static final Item GOLDEN_GREAT_HAMMER = registerItem(
        GOLDEN_GREAT_HAMMER_KEY,
        new GreatHammerItem(
            ToolMaterial.GOLD, 7.0f, -3.2f,
            new Item.Properties().setId(GOLDEN_GREAT_HAMMER_KEY).durability(80)
        )
    );

    public static final ResourceKey<Item> DIAMOND_GREAT_HAMMER_KEY = itemKey("diamond_great_hammer");
    public static final Item DIAMOND_GREAT_HAMMER = registerItem(
        DIAMOND_GREAT_HAMMER_KEY,
        new GreatHammerItem(
            ToolMaterial.DIAMOND, 7.0f, -3.2f,
            new Item.Properties().setId(DIAMOND_GREAT_HAMMER_KEY).durability(1761)
        )
    );

    public static final ResourceKey<Item> NETHERITE_GREAT_HAMMER_KEY = itemKey("netherite_great_hammer");
    public static final Item NETHERITE_GREAT_HAMMER = registerItem(
        NETHERITE_GREAT_HAMMER_KEY,
        new GreatHammerItem(
            ToolMaterial.NETHERITE, 7.0f, -3.2f,
            new Item.Properties().setId(NETHERITE_GREAT_HAMMER_KEY).durability(2231).fireResistant()
        )
    );

    public static final ResourceKey<Item> RUBY_GREAT_HAMMER_KEY = itemKey("ruby_great_hammer");
    public static final Item RUBY_GREAT_HAMMER = registerItem(
        RUBY_GREAT_HAMMER_KEY,
        new GreatHammerItem(
            ModToolMaterials.RUBY, 7.0f, -3.2f,
            new Item.Properties().setId(RUBY_GREAT_HAMMER_KEY).durability(2050).fireResistant().rarity(Rarity.RARE)
        )
    );

    // --- Maces ---
    public static final ResourceKey<Item> IRON_MACE_KEY = itemKey("iron_mace");
    public static final Item IRON_MACE = registerItem(
        IRON_MACE_KEY,
        new MaceItem(
            ToolMaterial.IRON, 4.0f, -2.6f,
            new Item.Properties().setId(IRON_MACE_KEY).durability(250)
        )
    );

    public static final ResourceKey<Item> GOLDEN_MACE_KEY = itemKey("golden_mace");
    public static final Item GOLDEN_MACE = registerItem(
        GOLDEN_MACE_KEY,
        new MaceItem(
            ToolMaterial.GOLD, 4.0f, -2.6f,
            new Item.Properties().setId(GOLDEN_MACE_KEY).durability(32)
        )
    );

    public static final ResourceKey<Item> DIAMOND_MACE_KEY = itemKey("diamond_mace");
    public static final Item DIAMOND_MACE = registerItem(
        DIAMOND_MACE_KEY,
        new MaceItem(
            ToolMaterial.DIAMOND, 4.0f, -2.6f,
            new Item.Properties().setId(DIAMOND_MACE_KEY).durability(1561)
        )
    );

    public static final ResourceKey<Item> NETHERITE_MACE_KEY = itemKey("netherite_mace");
    public static final Item NETHERITE_MACE = registerItem(
        NETHERITE_MACE_KEY,
        new MaceItem(
            ToolMaterial.NETHERITE, 4.0f, -2.6f,
            new Item.Properties().setId(NETHERITE_MACE_KEY).durability(2031).fireResistant()
        )
    );

    public static final ResourceKey<Item> RUBY_MACE_KEY = itemKey("ruby_mace");
    public static final Item RUBY_MACE = registerItem(
        RUBY_MACE_KEY,
        new MaceItem(
            ModToolMaterials.RUBY, 4.0f, -2.6f,
            new Item.Properties().setId(RUBY_MACE_KEY).durability(1850).fireResistant().rarity(Rarity.RARE)
        )
    );

    public static final ResourceKey<Item> RUBY_PICKAXE_KEY = itemKey("ruby_pickaxe");
    public static final Item RUBY_PICKAXE = registerItem(
        RUBY_PICKAXE_KEY,
        new Item(
            ModToolMaterials.RUBY.applyToolProperties(
                new Item.Properties().setId(RUBY_PICKAXE_KEY).durability(2200).fireResistant().rarity(Rarity.RARE),
                net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE,
                9.5f, 2.0f, -2.8f
            )
        )
    );

    public static final ResourceKey<Item> VORAS_COCOON_KEY = itemKey("voras_cocoon");
    public static final Item VORAS_COCOON = registerItem(
        VORAS_COCOON_KEY,
        new BlockItem(ModBlocks.VORAS_COCOON, new Item.Properties().setId(VORAS_COCOON_KEY).stacksTo(64))
    );

    public static final ResourceKey<Item> VORAS_WEB1_BLOCK_KEY = itemKey("voras_web1_block");
    public static final Item VORAS_WEB1_BLOCK = registerItem(
        VORAS_WEB1_BLOCK_KEY,
        new BlockItem(ModBlocks.VORAS_WEB1_BLOCK, new Item.Properties().setId(VORAS_WEB1_BLOCK_KEY).stacksTo(64))
    );

    // --- Goblin Nose Artifact ---
    public static final ResourceKey<Item> GOBLIN_NOSE_KEY = itemKey("goblin_nose");
    public static final Item GOBLIN_NOSE = registerItem(
        GOBLIN_NOSE_KEY,
        new com.rpg.item.artifact.GoblinNoseItem(
            new Item.Properties()
                .setId(GOBLIN_NOSE_KEY)
                .stacksTo(1)
                .rarity(Rarity.RARE)
                .component(ModDataComponents.RARITY, com.rpg.equipment.artifact.ArtifactRarity.RARE)
        )
    );

    // --- Mazmorras (SPEC-14) ---
    public static final ResourceKey<Item> DUNGEON_GATEWAY_KEY = itemKey("dungeon_gateway");
    public static final Item DUNGEON_GATEWAY = registerBlockItem(DUNGEON_GATEWAY_KEY, ModBlocks.DUNGEON_GATEWAY);

    // --- Baobab Wood Set Items ---
    public static final ResourceKey<Item> BAOBAB_LOG_KEY = itemKey("baobab_log");
    public static final Item BAOBAB_LOG = registerBlockItem(BAOBAB_LOG_KEY, ModBlocks.BAOBAB_LOG);

    public static final ResourceKey<Item> STRIPPED_BAOBAB_LOG_KEY = itemKey("stripped_baobab_log");
    public static final Item STRIPPED_BAOBAB_LOG = registerBlockItem(STRIPPED_BAOBAB_LOG_KEY, ModBlocks.STRIPPED_BAOBAB_LOG);

    public static final ResourceKey<Item> BAOBAB_WOOD_KEY = itemKey("baobab_wood");
    public static final Item BAOBAB_WOOD = registerBlockItem(BAOBAB_WOOD_KEY, ModBlocks.BAOBAB_WOOD);

    public static final ResourceKey<Item> STRIPPED_BAOBAB_WOOD_KEY = itemKey("stripped_baobab_wood");
    public static final Item STRIPPED_BAOBAB_WOOD = registerBlockItem(STRIPPED_BAOBAB_WOOD_KEY, ModBlocks.STRIPPED_BAOBAB_WOOD);

    public static final ResourceKey<Item> BAOBAB_PLANKS_KEY = itemKey("baobab_planks");
    public static final Item BAOBAB_PLANKS = registerBlockItem(BAOBAB_PLANKS_KEY, ModBlocks.BAOBAB_PLANKS);

    public static final ResourceKey<Item> BAOBAB_BEAM_KEY = itemKey("baobab_beam");
    public static final Item BAOBAB_BEAM = registerBlockItem(BAOBAB_BEAM_KEY, ModBlocks.BAOBAB_BEAM);

    public static final ResourceKey<Item> BAOBAB_LEAVES_KEY = itemKey("baobab_leaves");
    public static final Item BAOBAB_LEAVES = registerBlockItem(BAOBAB_LEAVES_KEY, ModBlocks.BAOBAB_LEAVES);

    public static final ResourceKey<Item> BAOBAB_SAPLING_KEY = itemKey("baobab_sapling");
    public static final Item BAOBAB_SAPLING = registerBlockItem(BAOBAB_SAPLING_KEY, ModBlocks.BAOBAB_SAPLING);

    public static final ResourceKey<Item> BAOBAB_PAPER_LANTERN_KEY = itemKey("baobab_paper_lantern");
    public static final Item BAOBAB_PAPER_LANTERN = registerBlockItem(BAOBAB_PAPER_LANTERN_KEY, ModBlocks.BAOBAB_PAPER_LANTERN);

    public static final ResourceKey<Item> BAOBAB_STAIRS_KEY = itemKey("baobab_stairs");
    public static final Item BAOBAB_STAIRS = registerBlockItem(BAOBAB_STAIRS_KEY, ModBlocks.BAOBAB_STAIRS);

    public static final ResourceKey<Item> BAOBAB_SLAB_KEY = itemKey("baobab_slab");
    public static final Item BAOBAB_SLAB = registerBlockItem(BAOBAB_SLAB_KEY, ModBlocks.BAOBAB_SLAB);

    public static final ResourceKey<Item> BAOBAB_FENCE_KEY = itemKey("baobab_fence");
    public static final Item BAOBAB_FENCE = registerBlockItem(BAOBAB_FENCE_KEY, ModBlocks.BAOBAB_FENCE);

    public static final ResourceKey<Item> BAOBAB_FENCE_GATE_KEY = itemKey("baobab_fence_gate");
    public static final Item BAOBAB_FENCE_GATE = registerBlockItem(BAOBAB_FENCE_GATE_KEY, ModBlocks.BAOBAB_FENCE_GATE);

    public static final ResourceKey<Item> BAOBAB_DOOR_KEY = itemKey("baobab_door");
    public static final Item BAOBAB_DOOR = registerItem(
        BAOBAB_DOOR_KEY,
        new DoubleHighBlockItem(ModBlocks.BAOBAB_DOOR, new Item.Properties().setId(BAOBAB_DOOR_KEY).stacksTo(64))
    );

    public static final ResourceKey<Item> BAOBAB_TRAPDOOR_KEY = itemKey("baobab_trapdoor");
    public static final Item BAOBAB_TRAPDOOR = registerBlockItem(BAOBAB_TRAPDOOR_KEY, ModBlocks.BAOBAB_TRAPDOOR);

    public static final ResourceKey<Item> BAOBAB_PRESSURE_PLATE_KEY = itemKey("baobab_pressure_plate");
    public static final Item BAOBAB_PRESSURE_PLATE = registerBlockItem(BAOBAB_PRESSURE_PLATE_KEY, ModBlocks.BAOBAB_PRESSURE_PLATE);

    public static final ResourceKey<Item> BAOBAB_BUTTON_KEY = itemKey("baobab_button");
    public static final Item BAOBAB_BUTTON = registerBlockItem(BAOBAB_BUTTON_KEY, ModBlocks.BAOBAB_BUTTON);

    // --- Palm Wood Set Items ---
    public static final ResourceKey<Item> PALM_LOG_KEY = itemKey("palm_log");
    public static final Item PALM_LOG = registerBlockItem(PALM_LOG_KEY, ModBlocks.PALM_LOG);

    public static final ResourceKey<Item> STRIPPED_PALM_LOG_KEY = itemKey("stripped_palm_log");
    public static final Item STRIPPED_PALM_LOG = registerBlockItem(STRIPPED_PALM_LOG_KEY, ModBlocks.STRIPPED_PALM_LOG);

    public static final ResourceKey<Item> PALM_WOOD_KEY = itemKey("palm_wood");
    public static final Item PALM_WOOD = registerBlockItem(PALM_WOOD_KEY, ModBlocks.PALM_WOOD);

    public static final ResourceKey<Item> STRIPPED_PALM_WOOD_KEY = itemKey("stripped_palm_wood");
    public static final Item STRIPPED_PALM_WOOD = registerBlockItem(STRIPPED_PALM_WOOD_KEY, ModBlocks.STRIPPED_PALM_WOOD);

    public static final ResourceKey<Item> PALM_PLANKS_KEY = itemKey("palm_planks");
    public static final Item PALM_PLANKS = registerBlockItem(PALM_PLANKS_KEY, ModBlocks.PALM_PLANKS);

    public static final ResourceKey<Item> VERTICAL_PALM_PLANKS_KEY = itemKey("vertical_palm_planks");
    public static final Item VERTICAL_PALM_PLANKS = registerBlockItem(VERTICAL_PALM_PLANKS_KEY, ModBlocks.VERTICAL_PALM_PLANKS);

    public static final ResourceKey<Item> PALM_BEAM_KEY = itemKey("palm_beam");
    public static final Item PALM_BEAM = registerBlockItem(PALM_BEAM_KEY, ModBlocks.PALM_BEAM);

    public static final ResourceKey<Item> PALM_CROWN_KEY = itemKey("palm_crown");
    public static final Item PALM_CROWN = registerBlockItem(PALM_CROWN_KEY, ModBlocks.PALM_CROWN);

    public static final ResourceKey<Item> PALM_LEAVES_KEY = itemKey("palm_leaves");
    public static final Item PALM_LEAVES = registerBlockItem(PALM_LEAVES_KEY, ModBlocks.PALM_LEAVES);

    public static final ResourceKey<Item> PALM_SAPLING_KEY = itemKey("palm_sapling");
    public static final Item PALM_SAPLING = registerBlockItem(PALM_SAPLING_KEY, ModBlocks.PALM_SAPLING);

    public static final ResourceKey<Item> PALM_PAPER_LANTERN_KEY = itemKey("palm_paper_lantern");
    public static final Item PALM_PAPER_LANTERN = registerBlockItem(PALM_PAPER_LANTERN_KEY, ModBlocks.PALM_PAPER_LANTERN);

    public static final ResourceKey<Item> PALM_STAIRS_KEY = itemKey("palm_stairs");
    public static final Item PALM_STAIRS = registerBlockItem(PALM_STAIRS_KEY, ModBlocks.PALM_STAIRS);

    public static final ResourceKey<Item> PALM_SLAB_KEY = itemKey("palm_slab");
    public static final Item PALM_SLAB = registerBlockItem(PALM_SLAB_KEY, ModBlocks.PALM_SLAB);

    public static final ResourceKey<Item> PALM_FENCE_KEY = itemKey("palm_fence");
    public static final Item PALM_FENCE = registerBlockItem(PALM_FENCE_KEY, ModBlocks.PALM_FENCE);

    public static final ResourceKey<Item> PALM_FENCE_GATE_KEY = itemKey("palm_fence_gate");
    public static final Item PALM_FENCE_GATE = registerBlockItem(PALM_FENCE_GATE_KEY, ModBlocks.PALM_FENCE_GATE);

    // --- Rubí, Minerales y Bloque ---
    public static final ResourceKey<Item> RUBY_KEY = itemKey("ruby");
    public static final Item RUBY = registerItem(
        RUBY_KEY,
        new Item(new Item.Properties().setId(RUBY_KEY))
    );

    public static final ResourceKey<Item> RUBY_ORE_KEY = itemKey("ruby_ore");
    public static final Item RUBY_ORE = registerBlockItem(RUBY_ORE_KEY, ModBlocks.RUBY_ORE);

    public static final ResourceKey<Item> DEEPSLATE_RUBY_ORE_KEY = itemKey("deepslate_ruby_ore");
    public static final Item DEEPSLATE_RUBY_ORE = registerBlockItem(DEEPSLATE_RUBY_ORE_KEY, ModBlocks.DEEPSLATE_RUBY_ORE);

    public static final ResourceKey<Item> LIMESTONE_RUBY_ORE_KEY = itemKey("limestone_ruby_ore");
    public static final Item LIMESTONE_RUBY_ORE = registerBlockItem(LIMESTONE_RUBY_ORE_KEY, ModBlocks.LIMESTONE_RUBY_ORE);

    public static final ResourceKey<Item> LIMESTONE_QUARTZ_ORE_KEY = itemKey("limestone_quartz_ore");
    public static final Item LIMESTONE_QUARTZ_ORE = registerBlockItem(LIMESTONE_QUARTZ_ORE_KEY, ModBlocks.LIMESTONE_QUARTZ_ORE);

    public static final ResourceKey<Item> RUBY_BLOCK_KEY = itemKey("ruby_block");
    public static final Item RUBY_BLOCK = registerBlockItem(RUBY_BLOCK_KEY, ModBlocks.RUBY_BLOCK);

    // --- Platino ---
    public static final ResourceKey<Item> RAW_PLATINUM_KEY = itemKey("raw_platinum");
    public static final Item RAW_PLATINUM = registerItem(RAW_PLATINUM_KEY, new Item(new Item.Properties().setId(RAW_PLATINUM_KEY)));

    public static final ResourceKey<Item> RAW_PLATINUM_INGOT_KEY = itemKey("raw_platinum_ingot");
    public static final Item RAW_PLATINUM_INGOT = registerItem(RAW_PLATINUM_INGOT_KEY, new Item(new Item.Properties().setId(RAW_PLATINUM_INGOT_KEY)));

    public static final ResourceKey<Item> PLATINUM_INGOT_KEY = itemKey("platinum_ingot");
    public static final Item PLATINUM_INGOT = registerItem(PLATINUM_INGOT_KEY, new Item(new Item.Properties().setId(PLATINUM_INGOT_KEY)));

    public static final ResourceKey<Item> PLATINUM_ORE_KEY = itemKey("platinum_ore");
    public static final Item PLATINUM_ORE = registerBlockItem(PLATINUM_ORE_KEY, ModBlocks.PLATINUM_ORE);

    public static final ResourceKey<Item> DEEPSLATE_PLATINUM_ORE_KEY = itemKey("deepslate_platinum_ore");
    public static final Item DEEPSLATE_PLATINUM_ORE = registerBlockItem(DEEPSLATE_PLATINUM_ORE_KEY, ModBlocks.DEEPSLATE_PLATINUM_ORE);

    public static final ResourceKey<Item> CALCITE_PLATINUM_ORE_KEY = itemKey("calcite_platinum_ore");
    public static final Item CALCITE_PLATINUM_ORE = registerBlockItem(CALCITE_PLATINUM_ORE_KEY, ModBlocks.CALCITE_PLATINUM_ORE);

    public static final ResourceKey<Item> PLATINUM_BLOCK_KEY = itemKey("platinum_block");
    public static final Item PLATINUM_BLOCK = registerBlockItem(PLATINUM_BLOCK_KEY, ModBlocks.PLATINUM_BLOCK);

    public static final ResourceKey<Item> PLATINUM_BRICKS_KEY = itemKey("platinum_bricks");
    public static final Item PLATINUM_BRICKS = registerBlockItem(PLATINUM_BRICKS_KEY, ModBlocks.PLATINUM_BRICKS);

    public static final ResourceKey<Item> PLATINUM_PILLAR_KEY = itemKey("platinum_pillar");
    public static final Item PLATINUM_PILLAR = registerBlockItem(PLATINUM_PILLAR_KEY, ModBlocks.PLATINUM_PILLAR);

    // --- Cofre de Tesoro Unificado ---
    public static final ResourceKey<Item> TREASURE_CHEST_KEY = itemKey("treasure_chest");
    public static final Item TREASURE_CHEST = registerItem(
        TREASURE_CHEST_KEY,
        new com.rpg.treasure.item.TreasureChestBlockItem(
            ModBlocks.TREASURE_CHEST,
            new Item.Properties().setId(TREASURE_CHEST_KEY).stacksTo(64)
        )
    );

    // --- Treasure Balloons & Tools ---
    public static final ResourceKey<Item> TREASURE_BALLOON_SPAWN_EGG_KEY = itemKey("treasure_balloon_spawn_egg");
    public static final Item TREASURE_BALLOON_SPAWN_EGG = registerItem(
        TREASURE_BALLOON_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(TREASURE_BALLOON_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.TREASURE_BALLOON, new CompoundTag()))
        )
    );

    // --- Goblin patrol spawn eggs (SPEC-17) ---
    public static final ResourceKey<Item> GOBLIN_SPAWN_EGG_KEY = itemKey("goblin_spawn_egg");
    public static final Item GOBLIN_SPAWN_EGG = registerItem(
        GOBLIN_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(GOBLIN_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.GOBLIN, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> SPEAR_GOBLIN_SPAWN_EGG_KEY = itemKey("spear_goblin_spawn_egg");
    public static final Item SPEAR_GOBLIN_SPAWN_EGG = registerItem(
        SPEAR_GOBLIN_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(SPEAR_GOBLIN_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.SPEAR_GOBLIN, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> GOBLIN_RANGER_SPAWN_EGG_KEY = itemKey("goblin_ranger_spawn_egg");
    public static final Item GOBLIN_RANGER_SPAWN_EGG = registerItem(
        GOBLIN_RANGER_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(GOBLIN_RANGER_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.GOBLIN_RANGER, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> BOMBER_GOBLIN_SPAWN_EGG_KEY = itemKey("bomber_goblin_spawn_egg");
    public static final Item BOMBER_GOBLIN_SPAWN_EGG = registerItem(
        BOMBER_GOBLIN_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(BOMBER_GOBLIN_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.BOMBER_GOBLIN, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> ORC_SPAWN_EGG_KEY = itemKey("orc_spawn_egg");
    public static final Item ORC_SPAWN_EGG = registerItem(
        ORC_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(ORC_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.ORC, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> WANDERING_EYE_SPAWN_EGG_KEY = itemKey("wandering_eye_spawn_egg");
    public static final Item WANDERING_EYE_SPAWN_EGG = registerItem(
        WANDERING_EYE_SPAWN_EGG_KEY,
        new SpawnEggItem(
            new Item.Properties()
                .setId(WANDERING_EYE_SPAWN_EGG_KEY)
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(ModEntities.WANDERING_EYE, new CompoundTag()))
        )
    );

    public static final ResourceKey<Item> COMMON_TREASURE_BALLOON_KEY = itemKey("common_treasure_balloon");
    public static final Item COMMON_TREASURE_BALLOON = registerItem(
        COMMON_TREASURE_BALLOON_KEY,
        new com.rpg.item.balloon.TreasureBalloonItem(
            new Item.Properties().setId(COMMON_TREASURE_BALLOON_KEY).stacksTo(16),
            com.rpg.entity.balloon.TreasureBalloonRarity.COMMON
        )
    );

    public static final ResourceKey<Item> UNCOMMON_TREASURE_BALLOON_KEY = itemKey("uncommon_treasure_balloon");
    public static final Item UNCOMMON_TREASURE_BALLOON = registerItem(
        UNCOMMON_TREASURE_BALLOON_KEY,
        new com.rpg.item.balloon.TreasureBalloonItem(
            new Item.Properties().setId(UNCOMMON_TREASURE_BALLOON_KEY).stacksTo(16).rarity(Rarity.UNCOMMON),
            com.rpg.entity.balloon.TreasureBalloonRarity.UNCOMMON
        )
    );

    public static final ResourceKey<Item> RARE_TREASURE_BALLOON_KEY = itemKey("rare_treasure_balloon");
    public static final Item RARE_TREASURE_BALLOON = registerItem(
        RARE_TREASURE_BALLOON_KEY,
        new com.rpg.item.balloon.TreasureBalloonItem(
            new Item.Properties().setId(RARE_TREASURE_BALLOON_KEY).stacksTo(16).rarity(Rarity.RARE),
            com.rpg.entity.balloon.TreasureBalloonRarity.RARE
        )
    );

    public static final ResourceKey<Item> EPIC_TREASURE_BALLOON_KEY = itemKey("epic_treasure_balloon");
    public static final Item EPIC_TREASURE_BALLOON = registerItem(
        EPIC_TREASURE_BALLOON_KEY,
        new com.rpg.item.balloon.TreasureBalloonItem(
            new Item.Properties().setId(EPIC_TREASURE_BALLOON_KEY).stacksTo(16).rarity(Rarity.EPIC),
            com.rpg.entity.balloon.TreasureBalloonRarity.EPIC
        )
    );

    public static final ResourceKey<Item> LEGENDARY_TREASURE_BALLOON_KEY = itemKey("legendary_treasure_balloon");
    public static final Item LEGENDARY_TREASURE_BALLOON = registerItem(
        LEGENDARY_TREASURE_BALLOON_KEY,
        new com.rpg.item.balloon.TreasureBalloonItem(
            new Item.Properties().setId(LEGENDARY_TREASURE_BALLOON_KEY).stacksTo(16).rarity(Rarity.EPIC),
            com.rpg.entity.balloon.TreasureBalloonRarity.LEGENDARY
        )
    );

    public static final ResourceKey<Item> UNKNOWN_TREASURE_BALLOON_KEY = itemKey("unknown_treasure_balloon");
    public static final Item UNKNOWN_TREASURE_BALLOON = registerItem(
        UNKNOWN_TREASURE_BALLOON_KEY,
        new com.rpg.item.balloon.TreasureBalloonItem(
            new Item.Properties().setId(UNKNOWN_TREASURE_BALLOON_KEY).stacksTo(16),
            null
        )
    );

    public static final ResourceKey<Item> BALLOON_CLOCK_KEY = itemKey("balloon_clock");
    public static final Item BALLOON_CLOCK = registerItem(
        BALLOON_CLOCK_KEY,
        new com.rpg.item.balloon.BalloonClockItem(
            new Item.Properties().setId(BALLOON_CLOCK_KEY).stacksTo(1).rarity(Rarity.EPIC)
        )
    );

    // --- Tanda 1: Items y Artefactos de Sangre, Hielo y Experiencia ---
    public static final ResourceKey<Item> ICE_FRAGMENT_KEY = itemKey("ice_fragment");
    public static final Item ICE_FRAGMENT = registerItem(
        ICE_FRAGMENT_KEY,
        new Item(new Item.Properties().setId(ICE_FRAGMENT_KEY).stacksTo(64).rarity(Rarity.RARE))
    );

    public static final ResourceKey<Item> ICE_RUNE_KEY = itemKey("ice_rune");
    public static final Item ICE_RUNE = registerItem(
        ICE_RUNE_KEY,
        new Item(new Item.Properties().setId(ICE_RUNE_KEY).stacksTo(16).rarity(Rarity.RARE))
    );

    public static final ResourceKey<Item> FIRE_RUNE_KEY = itemKey("fire_rune");
    public static final Item FIRE_RUNE = registerItem(
        FIRE_RUNE_KEY,
        new Item(new Item.Properties().setId(FIRE_RUNE_KEY).stacksTo(16).rarity(Rarity.RARE))
    );

    public static final ResourceKey<Item> BLOODY_TEAR_KEY = itemKey("bloody_tear");
    public static final Item BLOODY_TEAR = registerItem(
        BLOODY_TEAR_KEY,
        new com.rpg.item.BloodyTearItem(new Item.Properties().setId(BLOODY_TEAR_KEY).stacksTo(16).rarity(Rarity.RARE))
    );

    public static final ResourceKey<Item> FANG_CHARM_KEY = itemKey("fang_charm");
    public static final Item FANG_CHARM = registerItem(
        FANG_CHARM_KEY,
        new com.rpg.item.artifact.FangCharmItem(
            new Item.Properties().setId(FANG_CHARM_KEY).stacksTo(1).durability(300)
                .component(ModDataComponents.RARITY, ArtifactRarity.SPECIAL)
                .component(ModDataComponents.ARTIFACT_LEVEL, 1)
                .component(ModDataComponents.ARTIFACT_XP, 0)
        )
    );

    public static final ResourceKey<Item> MASK_OF_HUNGER_KEY = itemKey("mask_of_hunger");
    public static final Item MASK_OF_HUNGER = registerItem(
        MASK_OF_HUNGER_KEY,
        new com.rpg.item.artifact.MaskOfHungerItem(
            new Item.Properties().setId(MASK_OF_HUNGER_KEY).stacksTo(1).durability(250)
                .component(ModDataComponents.RARITY, ArtifactRarity.COMMON)
                .component(ModDataComponents.ARTIFACT_LEVEL, 1)
                .component(ModDataComponents.ARTIFACT_XP, 0)
        )
    );

    public static final ResourceKey<Item> TATTERED_TOME_KEY = itemKey("tattered_tome");
    public static final Item TATTERED_TOME = registerItem(
        TATTERED_TOME_KEY,
        new Item(new Item.Properties().setId(TATTERED_TOME_KEY).stacksTo(16).rarity(Rarity.RARE))
    );

    public static final ResourceKey<Item> SOLID_EXPERIENCE_KEY = itemKey("solid_experience");
    public static final Item SOLID_EXPERIENCE = registerItem(
        SOLID_EXPERIENCE_KEY,
        new Item(new Item.Properties().setId(SOLID_EXPERIENCE_KEY).stacksTo(64).rarity(Rarity.UNCOMMON))
    );

    public static final ResourceKey<Item> EXPERIENCE_TOME_KEY = itemKey("experience_tome");
    public static final Item EXPERIENCE_TOME = registerItem(
        EXPERIENCE_TOME_KEY,
        new com.rpg.item.ExperienceTomeItem(
            new Item.Properties().setId(EXPERIENCE_TOME_KEY).stacksTo(1)
                .component(ModDataComponents.STORED_XP, 0)
        )
    );

    // --- SEGURIDAD: LLAVES Y CAJAS FUERTES ---
    public static final ResourceKey<Item> KEY_KEY = itemKey("key");
    public static final Item KEY = registerItem(
        KEY_KEY,
        new KeyItem(new Item.Properties().setId(KEY_KEY).stacksTo(1))
    );

    // --- LLAVES DE ESTRUCTURA NATIVAS (STRONGHOLD & MANSION) ---
    public static final ResourceKey<Item> STRONGHOLD_KEY_KEY = itemKey("stronghold_key");
    public static final Item STRONGHOLD_KEY = registerItem(
        STRONGHOLD_KEY_KEY,
        new Item(new Item.Properties().setId(STRONGHOLD_KEY_KEY).stacksTo(16).rarity(Rarity.RARE))
    );

    public static final ResourceKey<Item> DRAGON_KEY_KEY = itemKey("dragon_key");
    public static final Item DRAGON_KEY = registerItem(
        DRAGON_KEY_KEY,
        new Item(new Item.Properties().setId(DRAGON_KEY_KEY).stacksTo(16).rarity(Rarity.EPIC))
    );

    public static final ResourceKey<Item> MANSION_KEY_KEY = itemKey("mansion_key");
    public static final Item MANSION_KEY = registerItem(
        MANSION_KEY_KEY,
        new Item(new Item.Properties().setId(MANSION_KEY_KEY).stacksTo(16).rarity(Rarity.RARE))
    );

    public static final ResourceKey<Item> RAVAGER_KEY_KEY = itemKey("ravager_key");
    public static final Item RAVAGER_KEY = registerItem(
        RAVAGER_KEY_KEY,
        new Item(new Item.Properties().setId(RAVAGER_KEY_KEY).stacksTo(16).rarity(Rarity.EPIC))
    );

    public static final ResourceKey<Item> SAFE_KEY = itemKey("safe");
    public static final Item SAFE = registerBlockItem(SAFE_KEY, ModBlocks.SAFE);

    // --- SCONCES ---
    public static final ResourceKey<Item> SCONCE_KEY = itemKey("sconce");
    public static final Item SCONCE = registerItem(
        SCONCE_KEY,
        new StandingAndWallBlockItem(ModBlocks.SCONCE, ModBlocks.SCONCE_WALL, Direction.DOWN, new Item.Properties().setId(SCONCE_KEY))
    );

    public static final ResourceKey<Item> SOUL_SCONCE_KEY = itemKey("sconce_soul");
    public static final Item SOUL_SCONCE = registerItem(
        SOUL_SCONCE_KEY,
        new StandingAndWallBlockItem(ModBlocks.SOUL_SCONCE, ModBlocks.SOUL_SCONCE_WALL, Direction.DOWN, new Item.Properties().setId(SOUL_SCONCE_KEY))
    );

    public static final ResourceKey<Item> COPPER_SCONCE_KEY = itemKey("copper_sconce");
    public static final Item COPPER_SCONCE = registerItem(
        COPPER_SCONCE_KEY,
        new StandingAndWallBlockItem(ModBlocks.COPPER_SCONCE, ModBlocks.COPPER_SCONCE_WALL, Direction.DOWN, new Item.Properties().setId(COPPER_SCONCE_KEY))
    );

    public static final ResourceKey<Item> EXPOSED_COPPER_SCONCE_KEY = itemKey("exposed_copper_sconce");
    public static final Item EXPOSED_COPPER_SCONCE = registerItem(
        EXPOSED_COPPER_SCONCE_KEY,
        new StandingAndWallBlockItem(ModBlocks.EXPOSED_COPPER_SCONCE, ModBlocks.EXPOSED_COPPER_SCONCE_WALL, Direction.DOWN, new Item.Properties().setId(EXPOSED_COPPER_SCONCE_KEY))
    );

    public static final ResourceKey<Item> WEATHERED_COPPER_SCONCE_KEY = itemKey("weathered_copper_sconce");
    public static final Item WEATHERED_COPPER_SCONCE = registerItem(
        WEATHERED_COPPER_SCONCE_KEY,
        new StandingAndWallBlockItem(ModBlocks.WEATHERED_COPPER_SCONCE, ModBlocks.WEATHERED_COPPER_SCONCE_WALL, Direction.DOWN, new Item.Properties().setId(WEATHERED_COPPER_SCONCE_KEY))
    );

    public static final ResourceKey<Item> OXIDIZED_COPPER_SCONCE_KEY = itemKey("oxidized_copper_sconce");
    public static final Item OXIDIZED_COPPER_SCONCE = registerItem(
        OXIDIZED_COPPER_SCONCE_KEY,
        new StandingAndWallBlockItem(ModBlocks.OXIDIZED_COPPER_SCONCE, ModBlocks.OXIDIZED_COPPER_SCONCE_WALL, Direction.DOWN, new Item.Properties().setId(OXIDIZED_COPPER_SCONCE_KEY))
    );

    public static final ResourceKey<Item> SCONCE_LEVER_KEY = itemKey("sconce_lever");
    public static final Item SCONCE_LEVER = registerBlockItem(SCONCE_LEVER_KEY, ModBlocks.SCONCE_LEVER);


    // --- STONE LAMPS ---
    public static final ResourceKey<Item> STONE_LAMP_KEY = itemKey("stone_lamp");
    public static final Item STONE_LAMP = registerBlockItem(STONE_LAMP_KEY, ModBlocks.STONE_LAMP);

    public static final ResourceKey<Item> DEEPSLATE_LAMP_KEY = itemKey("deepslate_lamp");
    public static final Item DEEPSLATE_LAMP = registerBlockItem(DEEPSLATE_LAMP_KEY, ModBlocks.DEEPSLATE_LAMP);

    public static final ResourceKey<Item> BLACKSTONE_LAMP_KEY = itemKey("blackstone_lamp");
    public static final Item BLACKSTONE_LAMP = registerBlockItem(BLACKSTONE_LAMP_KEY, ModBlocks.BLACKSTONE_LAMP);

    public static final ResourceKey<Item> END_STONE_LAMP_KEY = itemKey("end_stone_lamp");
    public static final Item END_STONE_LAMP = registerBlockItem(END_STONE_LAMP_KEY, ModBlocks.END_STONE_LAMP);

    // --- CANDELABRAS ---
    public static final ResourceKey<Item> CANDELABRA_KEY = itemKey("candelabra");
    public static final Item CANDELABRA = registerBlockItem(CANDELABRA_KEY, ModBlocks.CANDELABRA);

    public static final ResourceKey<Item> GOLD_CANDELABRA_KEY = itemKey("gold_candelabra");
    public static final Item GOLD_CANDELABRA = registerBlockItem(GOLD_CANDELABRA_KEY, ModBlocks.GOLD_CANDELABRA);

    // --- ARCHITECTURE: IRON GATE ---
    public static final ResourceKey<Item> IRON_GATE_KEY = itemKey("iron_gate");
    public static final Item IRON_GATE = registerBlockItem(IRON_GATE_KEY, ModBlocks.IRON_GATE);



    // --- ARCHITECTURE: BOOK PILE ---
    public static final ResourceKey<Item> BOOK_PILE_KEY = itemKey("book_pile");
    public static final Item BOOK_PILE = registerBlockItem(BOOK_PILE_KEY, ModBlocks.BOOK_PILE);

    // --- CUERDAS: ROPE ---
    public static final ResourceKey<Item> ROPE_KEY = itemKey("rope");
    public static final Item ROPE = registerItem(ROPE_KEY, new RopeItem(ModBlocks.ROPE, new Item.Properties().setId(ROPE_KEY).stacksTo(64)));

    // --- FLAX & SEEDS ---
    public static final ResourceKey<Item> FLAX_KEY = itemKey("flax");
    public static final Item FLAX = registerItem(FLAX_KEY, new Item(new Item.Properties().setId(FLAX_KEY)));

    public static final ResourceKey<Item> FLAX_SEEDS_KEY = itemKey("flax_seeds");
    public static final Item FLAX_SEEDS = registerItem(
        FLAX_SEEDS_KEY,
        new CropSeedItem(ModBlocks.FLAX, new Item.Properties().setId(FLAX_SEEDS_KEY), true)
    );

    public static final ResourceKey<Item> WILD_FLAX_KEY = itemKey("wild_flax");
    public static final Item WILD_FLAX = registerBlockItem(WILD_FLAX_KEY, ModBlocks.WILD_FLAX);

    // --- NATURE / PLANTS ---
    public static final ResourceKey<Item> BEACH_GRASS_KEY = itemKey("beach_grass");
    public static final Item BEACH_GRASS = registerBlockItem(BEACH_GRASS_KEY, ModBlocks.BEACH_GRASS);

    public static final ResourceKey<Item> TALL_BEACH_GRASS_KEY = itemKey("tall_beach_grass");
    public static final Item TALL_BEACH_GRASS = registerDoubleHighBlockItem(TALL_BEACH_GRASS_KEY, ModBlocks.TALL_BEACH_GRASS);

    public static final ResourceKey<Item> DRY_GRASS_KEY = itemKey("dry_grass");
    public static final Item DRY_GRASS = registerBlockItem(DRY_GRASS_KEY, ModBlocks.DRY_GRASS);

    public static final ResourceKey<Item> TALL_DRY_GRASS_KEY = itemKey("tall_dry_grass");
    public static final Item TALL_DRY_GRASS = registerDoubleHighBlockItem(TALL_DRY_GRASS_KEY, ModBlocks.TALL_DRY_GRASS);

    public static final ResourceKey<Item> DRY_BUSH_KEY = itemKey("dry_bush");
    public static final Item DRY_BUSH = registerBlockItem(DRY_BUSH_KEY, ModBlocks.DRY_BUSH);

    public static final ResourceKey<Item> TALL_DRY_BUSH_KEY = itemKey("tall_dry_bush");
    public static final Item TALL_DRY_BUSH = registerDoubleHighBlockItem(TALL_DRY_BUSH_KEY, ModBlocks.TALL_DRY_BUSH);

    public static final ResourceKey<Item> ORANGE_MYCENA_KEY = itemKey("orange_mycena");
    public static final Item ORANGE_MYCENA = registerBlockItem(ORANGE_MYCENA_KEY, ModBlocks.ORANGE_MYCENA);

    public static final ResourceKey<Item> TALL_ORANGE_MYCENA_KEY = itemKey("tall_orange_mycena");
    public static final Item TALL_ORANGE_MYCENA = registerDoubleHighBlockItem(TALL_ORANGE_MYCENA_KEY, ModBlocks.TALL_ORANGE_MYCENA);

    public static final ResourceKey<Item> CATTAIL_KEY = itemKey("cattail");
    public static final Item CATTAIL = registerDoubleHighBlockItem(CATTAIL_KEY, ModBlocks.CATTAIL);

    public static final ResourceKey<Item> LOTUS_PAD_KEY = itemKey("lotus_pad");
    public static final Item LOTUS_PAD = registerPlaceOnWaterBlockItem(LOTUS_PAD_KEY, ModBlocks.LOTUS_PAD);

    public static final ResourceKey<Item> PINK_LOTUS_KEY = itemKey("pink_lotus");
    public static final Item PINK_LOTUS = registerPlaceOnWaterBlockItem(PINK_LOTUS_KEY, ModBlocks.PINK_LOTUS);

    public static final ResourceKey<Item> PURPLE_LOTUS_KEY = itemKey("purple_lotus");
    public static final Item PURPLE_LOTUS = registerPlaceOnWaterBlockItem(PURPLE_LOTUS_KEY, ModBlocks.PURPLE_LOTUS);

    public static final ResourceKey<Item> WHITE_LOTUS_KEY = itemKey("white_lotus");
    public static final Item WHITE_LOTUS = registerPlaceOnWaterBlockItem(WHITE_LOTUS_KEY, ModBlocks.WHITE_LOTUS);

    public static final ResourceKey<Item> SMALL_LILY_KEY = itemKey("small_lily");
    public static final Item SMALL_LILY = registerPlaceOnWaterBlockItem(SMALL_LILY_KEY, ModBlocks.SMALL_LILY);

    // --- Pottery Sherds - Nether Brick (18) ---
    public static final ResourceKey<Item> ARMOR_POTTERY_SHERD_KEY = itemKey("armor_pottery_sherd");
    public static final Item ARMOR_POTTERY_SHERD = registerSherdItem(ARMOR_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.ARMOR);

    public static final ResourceKey<Item> BEAST_POTTERY_SHERD_KEY = itemKey("beast_pottery_sherd");
    public static final Item BEAST_POTTERY_SHERD = registerSherdItem(BEAST_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.BEAST);

    public static final ResourceKey<Item> CORE_POTTERY_SHERD_KEY = itemKey("core_pottery_sherd");
    public static final Item CORE_POTTERY_SHERD = registerSherdItem(CORE_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.CORE);

    public static final ResourceKey<Item> CROP_POTTERY_SHERD_KEY = itemKey("crop_pottery_sherd");
    public static final Item CROP_POTTERY_SHERD = registerSherdItem(CROP_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.CROP);

    public static final ResourceKey<Item> DETECTION_POTTERY_SHERD_KEY = itemKey("detection_pottery_sherd");
    public static final Item DETECTION_POTTERY_SHERD = registerSherdItem(DETECTION_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.DETECTION);

    public static final ResourceKey<Item> ESCAPE_POTTERY_SHERD_KEY = itemKey("escape_pottery_sherd");
    public static final Item ESCAPE_POTTERY_SHERD = registerSherdItem(ESCAPE_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.ESCAPE);

    public static final ResourceKey<Item> FLAME_POTTERY_SHERD_KEY = itemKey("flame_pottery_sherd");
    public static final Item FLAME_POTTERY_SHERD = registerSherdItem(FLAME_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.FLAME);

    public static final ResourceKey<Item> HORROR_POTTERY_SHERD_KEY = itemKey("horror_pottery_sherd");
    public static final Item HORROR_POTTERY_SHERD = registerSherdItem(HORROR_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.HORROR);

    public static final ResourceKey<Item> HUNTER_POTTERY_SHERD_KEY = itemKey("hunter_pottery_sherd");
    public static final Item HUNTER_POTTERY_SHERD = registerSherdItem(HUNTER_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.HUNTER);

    public static final ResourceKey<Item> MOLTEN_POTTERY_SHERD_KEY = itemKey("molten_pottery_sherd");
    public static final Item MOLTEN_POTTERY_SHERD = registerSherdItem(MOLTEN_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.MOLTEN);

    public static final ResourceKey<Item> MOUNT_POTTERY_SHERD_KEY = itemKey("mount_pottery_sherd");
    public static final Item MOUNT_POTTERY_SHERD = registerSherdItem(MOUNT_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.MOUNT);

    public static final ResourceKey<Item> PORTAL_POTTERY_SHERD_KEY = itemKey("portal_pottery_sherd");
    public static final Item PORTAL_POTTERY_SHERD = registerSherdItem(PORTAL_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.PORTAL);

    public static final ResourceKey<Item> RANGER_POTTERY_SHERD_KEY = itemKey("ranger_pottery_sherd");
    public static final Item RANGER_POTTERY_SHERD = registerSherdItem(RANGER_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.RANGER);

    public static final ResourceKey<Item> RICHES_POTTERY_SHERD_KEY = itemKey("riches_pottery_sherd");
    public static final Item RICHES_POTTERY_SHERD = registerSherdItem(RICHES_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.RICHES);

    public static final ResourceKey<Item> SORROW_POTTERY_SHERD_KEY = itemKey("sorrow_pottery_sherd");
    public static final Item SORROW_POTTERY_SHERD = registerSherdItem(SORROW_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.SORROW);

    public static final ResourceKey<Item> SPIRIT_POTTERY_SHERD_KEY = itemKey("spirit_pottery_sherd");
    public static final Item SPIRIT_POTTERY_SHERD = registerSherdItem(SPIRIT_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.SPIRIT);

    public static final ResourceKey<Item> STAR_POTTERY_SHERD_KEY = itemKey("star_pottery_sherd");
    public static final Item STAR_POTTERY_SHERD = registerSherdItem(STAR_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.STAR);

    public static final ResourceKey<Item> SWIRL_POTTERY_SHERD_KEY = itemKey("swirl_pottery_sherd");
    public static final Item SWIRL_POTTERY_SHERD = registerSherdItem(SWIRL_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.SWIRL);

    // --- Pottery Sherds - Prismarine (10) ---
    public static final ResourceKey<Item> ARTIFACT_POTTERY_SHERD_KEY = itemKey("artifact_pottery_sherd");
    public static final Item ARTIFACT_POTTERY_SHERD = registerSherdItem(ARTIFACT_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.ARTIFACT);

    public static final ResourceKey<Item> CATCH_POTTERY_SHERD_KEY = itemKey("catch_pottery_sherd");
    public static final Item CATCH_POTTERY_SHERD = registerSherdItem(CATCH_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.CATCH);

    public static final ResourceKey<Item> IDOL_POTTERY_SHERD_KEY = itemKey("idol_pottery_sherd");
    public static final Item IDOL_POTTERY_SHERD = registerSherdItem(IDOL_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.IDOL);

    public static final ResourceKey<Item> INK_POTTERY_SHERD_KEY = itemKey("ink_pottery_sherd");
    public static final Item INK_POTTERY_SHERD = registerSherdItem(INK_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.INK);

    public static final ResourceKey<Item> PICKLE_POTTERY_SHERD_KEY = itemKey("pickle_pottery_sherd");
    public static final Item PICKLE_POTTERY_SHERD = registerSherdItem(PICKLE_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.PICKLE);

    public static final ResourceKey<Item> PROTECTOR_POTTERY_SHERD_KEY = itemKey("protector_pottery_sherd");
    public static final Item PROTECTOR_POTTERY_SHERD = registerSherdItem(PROTECTOR_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.PROTECTOR);

    public static final ResourceKey<Item> REEF_POTTERY_SHERD_KEY = itemKey("reef_pottery_sherd");
    public static final Item REEF_POTTERY_SHERD = registerSherdItem(REEF_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.REEF);

    public static final ResourceKey<Item> SHELL_POTTERY_SHERD_KEY = itemKey("shell_pottery_sherd");
    public static final Item SHELL_POTTERY_SHERD = registerSherdItem(SHELL_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.SHELL);

    public static final ResourceKey<Item> TURTLE_POTTERY_SHERD_KEY = itemKey("turtle_pottery_sherd");
    public static final Item TURTLE_POTTERY_SHERD = registerSherdItem(TURTLE_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.TURTLE);

    public static final ResourceKey<Item> VOYAGER_POTTERY_SHERD_KEY = itemKey("voyager_pottery_sherd");
    public static final Item VOYAGER_POTTERY_SHERD = registerSherdItem(VOYAGER_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.VOYAGER);

    // --- Pottery Sherds - Resin Brick (8) ---
    public static final ResourceKey<Item> AWAKEN_POTTERY_SHERD_KEY = itemKey("awaken_pottery_sherd");
    public static final Item AWAKEN_POTTERY_SHERD = registerSherdItem(AWAKEN_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.AWAKEN);

    public static final ResourceKey<Item> BLIGHT_POTTERY_SHERD_KEY = itemKey("blight_pottery_sherd");
    public static final Item BLIGHT_POTTERY_SHERD = registerSherdItem(BLIGHT_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.BLIGHT);

    public static final ResourceKey<Item> LINK_POTTERY_SHERD_KEY = itemKey("link_pottery_sherd");
    public static final Item LINK_POTTERY_SHERD = registerSherdItem(LINK_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.LINK);

    public static final ResourceKey<Item> MOON_POTTERY_SHERD_KEY = itemKey("moon_pottery_sherd");
    public static final Item MOON_POTTERY_SHERD = registerSherdItem(MOON_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.MOON);

    public static final ResourceKey<Item> SHADE_POTTERY_SHERD_KEY = itemKey("shade_pottery_sherd");
    public static final Item SHADE_POTTERY_SHERD = registerSherdItem(SHADE_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.SHADE);

    public static final ResourceKey<Item> SLUMBER_POTTERY_SHERD_KEY = itemKey("slumber_pottery_sherd");
    public static final Item SLUMBER_POTTERY_SHERD = registerSherdItem(SLUMBER_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.SLUMBER);

    public static final ResourceKey<Item> STARE_POTTERY_SHERD_KEY = itemKey("stare_pottery_sherd");
    public static final Item STARE_POTTERY_SHERD = registerSherdItem(STARE_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.STARE);

    public static final ResourceKey<Item> WATCHER_POTTERY_SHERD_KEY = itemKey("watcher_pottery_sherd");
    public static final Item WATCHER_POTTERY_SHERD = registerSherdItem(WATCHER_POTTERY_SHERD_KEY, ModDecoratedPotPatterns.WATCHER);

    // --- Glazed Terracotta Decorated Pots (16) ---
    public static final ResourceKey<Item> WHITE_GLAZED_DECORATED_POT_KEY = itemKey("white_glazed_decorated_pot");
    public static final Item WHITE_GLAZED_DECORATED_POT = registerDecoratedPotItem(WHITE_GLAZED_DECORATED_POT_KEY, ModBlocks.WHITE_GLAZED_DECORATED_POT, glazedKey(DyeColor.WHITE));

    public static final ResourceKey<Item> ORANGE_GLAZED_DECORATED_POT_KEY = itemKey("orange_glazed_decorated_pot");
    public static final Item ORANGE_GLAZED_DECORATED_POT = registerDecoratedPotItem(ORANGE_GLAZED_DECORATED_POT_KEY, ModBlocks.ORANGE_GLAZED_DECORATED_POT, glazedKey(DyeColor.ORANGE));

    public static final ResourceKey<Item> MAGENTA_GLAZED_DECORATED_POT_KEY = itemKey("magenta_glazed_decorated_pot");
    public static final Item MAGENTA_GLAZED_DECORATED_POT = registerDecoratedPotItem(MAGENTA_GLAZED_DECORATED_POT_KEY, ModBlocks.MAGENTA_GLAZED_DECORATED_POT, glazedKey(DyeColor.MAGENTA));

    public static final ResourceKey<Item> LIGHT_BLUE_GLAZED_DECORATED_POT_KEY = itemKey("light_blue_glazed_decorated_pot");
    public static final Item LIGHT_BLUE_GLAZED_DECORATED_POT = registerDecoratedPotItem(LIGHT_BLUE_GLAZED_DECORATED_POT_KEY, ModBlocks.LIGHT_BLUE_GLAZED_DECORATED_POT, glazedKey(DyeColor.LIGHT_BLUE));

    public static final ResourceKey<Item> YELLOW_GLAZED_DECORATED_POT_KEY = itemKey("yellow_glazed_decorated_pot");
    public static final Item YELLOW_GLAZED_DECORATED_POT = registerDecoratedPotItem(YELLOW_GLAZED_DECORATED_POT_KEY, ModBlocks.YELLOW_GLAZED_DECORATED_POT, glazedKey(DyeColor.YELLOW));

    public static final ResourceKey<Item> LIME_GLAZED_DECORATED_POT_KEY = itemKey("lime_glazed_decorated_pot");
    public static final Item LIME_GLAZED_DECORATED_POT = registerDecoratedPotItem(LIME_GLAZED_DECORATED_POT_KEY, ModBlocks.LIME_GLAZED_DECORATED_POT, glazedKey(DyeColor.LIME));

    public static final ResourceKey<Item> PINK_GLAZED_DECORATED_POT_KEY = itemKey("pink_glazed_decorated_pot");
    public static final Item PINK_GLAZED_DECORATED_POT = registerDecoratedPotItem(PINK_GLAZED_DECORATED_POT_KEY, ModBlocks.PINK_GLAZED_DECORATED_POT, glazedKey(DyeColor.PINK));

    public static final ResourceKey<Item> GRAY_GLAZED_DECORATED_POT_KEY = itemKey("gray_glazed_decorated_pot");
    public static final Item GRAY_GLAZED_DECORATED_POT = registerDecoratedPotItem(GRAY_GLAZED_DECORATED_POT_KEY, ModBlocks.GRAY_GLAZED_DECORATED_POT, glazedKey(DyeColor.GRAY));

    public static final ResourceKey<Item> LIGHT_GRAY_GLAZED_DECORATED_POT_KEY = itemKey("light_gray_glazed_decorated_pot");
    public static final Item LIGHT_GRAY_GLAZED_DECORATED_POT = registerDecoratedPotItem(LIGHT_GRAY_GLAZED_DECORATED_POT_KEY, ModBlocks.LIGHT_GRAY_GLAZED_DECORATED_POT, glazedKey(DyeColor.LIGHT_GRAY));

    public static final ResourceKey<Item> CYAN_GLAZED_DECORATED_POT_KEY = itemKey("cyan_glazed_decorated_pot");
    public static final Item CYAN_GLAZED_DECORATED_POT = registerDecoratedPotItem(CYAN_GLAZED_DECORATED_POT_KEY, ModBlocks.CYAN_GLAZED_DECORATED_POT, glazedKey(DyeColor.CYAN));

    public static final ResourceKey<Item> PURPLE_GLAZED_DECORATED_POT_KEY = itemKey("purple_glazed_decorated_pot");
    public static final Item PURPLE_GLAZED_DECORATED_POT = registerDecoratedPotItem(PURPLE_GLAZED_DECORATED_POT_KEY, ModBlocks.PURPLE_GLAZED_DECORATED_POT, glazedKey(DyeColor.PURPLE));

    public static final ResourceKey<Item> BLUE_GLAZED_DECORATED_POT_KEY = itemKey("blue_glazed_decorated_pot");
    public static final Item BLUE_GLAZED_DECORATED_POT = registerDecoratedPotItem(BLUE_GLAZED_DECORATED_POT_KEY, ModBlocks.BLUE_GLAZED_DECORATED_POT, glazedKey(DyeColor.BLUE));

    public static final ResourceKey<Item> BROWN_GLAZED_DECORATED_POT_KEY = itemKey("brown_glazed_decorated_pot");
    public static final Item BROWN_GLAZED_DECORATED_POT = registerDecoratedPotItem(BROWN_GLAZED_DECORATED_POT_KEY, ModBlocks.BROWN_GLAZED_DECORATED_POT, glazedKey(DyeColor.BROWN));

    public static final ResourceKey<Item> GREEN_GLAZED_DECORATED_POT_KEY = itemKey("green_glazed_decorated_pot");
    public static final Item GREEN_GLAZED_DECORATED_POT = registerDecoratedPotItem(GREEN_GLAZED_DECORATED_POT_KEY, ModBlocks.GREEN_GLAZED_DECORATED_POT, glazedKey(DyeColor.GREEN));

    public static final ResourceKey<Item> RED_GLAZED_DECORATED_POT_KEY = itemKey("red_glazed_decorated_pot");
    public static final Item RED_GLAZED_DECORATED_POT = registerDecoratedPotItem(RED_GLAZED_DECORATED_POT_KEY, ModBlocks.RED_GLAZED_DECORATED_POT, glazedKey(DyeColor.RED));

    public static final ResourceKey<Item> BLACK_GLAZED_DECORATED_POT_KEY = itemKey("black_glazed_decorated_pot");
    public static final Item BLACK_GLAZED_DECORATED_POT = registerDecoratedPotItem(BLACK_GLAZED_DECORATED_POT_KEY, ModBlocks.BLACK_GLAZED_DECORATED_POT, glazedKey(DyeColor.BLACK));

    // --- Material Decorated Pots (3) ---
    public static final ResourceKey<Item> NETHER_BRICK_DECORATED_POT_KEY = itemKey("nether_brick_decorated_pot");
    public static final Item NETHER_BRICK_DECORATED_POT = registerDecoratedPotItem(NETHER_BRICK_DECORATED_POT_KEY, ModBlocks.NETHER_BRICK_DECORATED_POT, ItemIds.NETHER_BRICK);

    public static final ResourceKey<Item> PRISMARINE_DECORATED_POT_KEY = itemKey("prismarine_decorated_pot");
    public static final Item PRISMARINE_DECORATED_POT = registerDecoratedPotItem(PRISMARINE_DECORATED_POT_KEY, ModBlocks.PRISMARINE_DECORATED_POT, ItemIds.PRISMARINE_SHARD);

    public static final ResourceKey<Item> RESIN_BRICK_DECORATED_POT_KEY = itemKey("resin_brick_decorated_pot");
    public static final Item RESIN_BRICK_DECORATED_POT = registerDecoratedPotItem(RESIN_BRICK_DECORATED_POT_KEY, ModBlocks.RESIN_BRICK_DECORATED_POT, ItemIds.RESIN_BRICK);

    // ==========================================
    // PRISMA CRAFT RESCUED ITEMS (PHASE 1)
    // ==========================================
    public static final ResourceKey<Item> DARK_PRISMARINE_SHARD_KEY = itemKey("dark_prismarine_shard");
    public static final Item DARK_PRISMARINE_SHARD = registerItem(
        DARK_PRISMARINE_SHARD_KEY,
        new Item(new Item.Properties().setId(DARK_PRISMARINE_SHARD_KEY).stacksTo(64))
    );

    public static final ResourceKey<Item> PEARL_KEY = itemKey("pearl");
    public static final Item PEARL = registerItem(
        PEARL_KEY,
        new Item(new Item.Properties().setId(PEARL_KEY).stacksTo(64))
    );

    public static final ResourceKey<Item> PEARL_POWDER_KEY = itemKey("pearl_powder");
    public static final Item PEARL_POWDER = registerItem(
        PEARL_POWDER_KEY,
        new Item(new Item.Properties().setId(PEARL_POWDER_KEY).stacksTo(64))
    );

    public static final ResourceKey<Item> STONE_OF_LIFE_KEY = itemKey("stone_of_life");
    public static final Item STONE_OF_LIFE = registerItem(
        STONE_OF_LIFE_KEY,
        new Item(new Item.Properties().setId(STONE_OF_LIFE_KEY).stacksTo(64).rarity(Rarity.RARE))
    );

    public static final ResourceKey<Item> LIFE_CRYSTAL_KEY = itemKey("life_crystal");
    public static final Item LIFE_CRYSTAL = registerItem(
        LIFE_CRYSTAL_KEY,
        new com.rpg.item.LifeCrystalItem(new Item.Properties().setId(LIFE_CRYSTAL_KEY).stacksTo(64).rarity(Rarity.UNCOMMON))
    );

    public static final ResourceKey<Item> CRAB_MEAT_KEY = itemKey("crab_meat");
    public static final Item CRAB_MEAT = registerItem(
        CRAB_MEAT_KEY,
        new Item(foodProps(CRAB_MEAT_KEY, new FoodProperties(3, 0.4f, false)).stacksTo(64))
    );

    public static final ResourceKey<Item> CRAB_STICK_KEY = itemKey("crab_stick");
    public static final Item CRAB_STICK = registerItem(
        CRAB_STICK_KEY,
        new Item(foodProps(CRAB_STICK_KEY, new FoodProperties(4, 0.5f, false)).stacksTo(64))
    );

    public static final ResourceKey<Item> SEAFOOD_SOUP_KEY = itemKey("seafood_soup");
    public static final Item SEAFOOD_SOUP = registerItem(
        SEAFOOD_SOUP_KEY,
        new PreparedFoodItem(
            foodProps(SEAFOOD_SOUP_KEY, new FoodProperties(8, 0.8f, false)).stacksTo(16),
            Items.BOWL,
            List.of(new EffectEntry(MobEffects.LUCK, 3600, 0))
        )
    );

    public static final ResourceKey<Item> JAR_WITH_EXP_KEY = itemKey("jar_with_exp");
    public static final Item JAR_WITH_EXP = registerItem(
        JAR_WITH_EXP_KEY,
        new com.rpg.item.JarWithExpItem(new Item.Properties().setId(JAR_WITH_EXP_KEY).stacksTo(16).rarity(Rarity.UNCOMMON))
    );

    public static final ResourceKey<Item> ECHINUS_KEY = itemKey("echinus");
    public static final Item ECHINUS = registerItem(
        ECHINUS_KEY,
        new PreparedFoodItem(
            foodProps(ECHINUS_KEY, new FoodProperties(5, 0.3f, false)).stacksTo(64),
            null,
            List.of(new EffectEntry(MobEffects.POISON, 120, 1))
        )
    );

    public static final ResourceKey<Item> SEA_URCHIN_SPINES_KEY = itemKey("sea_urchin_spines");
    public static final Item SEA_URCHIN_SPINES = registerItem(
        SEA_URCHIN_SPINES_KEY,
        new Item(new Item.Properties().setId(SEA_URCHIN_SPINES_KEY).stacksTo(64))
    );

    // ==========================================
    // PRISMA CRAFT EQUIPMENT, TOOLS & BLOCKS (PHASE 2)
    // ==========================================
    public static final ResourceKey<EquipmentAsset> PRISMARINE_EQUIPMENT_ASSET = ResourceKey.create(
        EquipmentAssets.ROOT_ID,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "prismarine")
    );

    public static final ArmorMaterial PRISMARINE_ARMOR_MATERIAL = new ArmorMaterial(
        25,
        Map.of(
            ArmorType.HELMET, 2,
            ArmorType.CHESTPLATE, 6,
            ArmorType.LEGGINGS, 5,
            ArmorType.BOOTS, 2
        ),
        15,
        SoundEvents.ARMOR_EQUIP_IRON,
        1.0F,
        0.0F,
        ModToolMaterials.REPAIRS_PRISMARINE,
        PRISMARINE_EQUIPMENT_ASSET
    );

    public static final ResourceKey<EquipmentAsset> HARDENED_PRISMARINE_EQUIPMENT_ASSET = ResourceKey.create(
        EquipmentAssets.ROOT_ID,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "hardened_prismarine")
    );

    public static final ArmorMaterial HARDENED_PRISMARINE_ARMOR_MATERIAL = new ArmorMaterial(
        37,
        Map.of(
            ArmorType.HELMET, 3,
            ArmorType.CHESTPLATE, 8,
            ArmorType.LEGGINGS, 6,
            ArmorType.BOOTS, 3
        ),
        18,
        SoundEvents.ARMOR_EQUIP_NETHERITE,
        2.5F,
        0.1F,
        ModToolMaterials.REPAIRS_PRISMARINE,
        HARDENED_PRISMARINE_EQUIPMENT_ASSET
    );

    public static final ArmorMaterial FISHER_HAT_ARMOR_MATERIAL = new ArmorMaterial(
        15,
        Map.of(
            ArmorType.HELMET, 1,
            ArmorType.CHESTPLATE, 1,
            ArmorType.LEGGINGS, 1,
            ArmorType.BOOTS, 1
        ),
        15,
        SoundEvents.ARMOR_EQUIP_LEATHER,
        0.0F,
        0.0F,
        ItemTags.WOOL,
        BARREL_KNIGHT_EQUIPMENT_ASSET
    );

    // --- Set Goat Fur (resistencia al frío extremo) ---
    public static final ResourceKey<EquipmentAsset> GOAT_FUR_EQUIPMENT_ASSET = ResourceKey.create(
        EquipmentAssets.ROOT_ID,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "goat_fur")
    );

    public static final TagKey<Item> REPAIRS_GOAT_FUR = TagKey.create(
        Registries.ITEM,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "repairs_goat_fur")
    );

    public static final ArmorMaterial GOAT_FUR_ARMOR_MATERIAL = new ArmorMaterial(
        12,
        Map.of(
            ArmorType.HELMET, 2,
            ArmorType.CHESTPLATE, 5,
            ArmorType.LEGGINGS, 3,
            ArmorType.BOOTS, 2
        ),
        12,
        SoundEvents.ARMOR_EQUIP_LEATHER,
        0.0F,
        0.0F,
        REPAIRS_GOAT_FUR,
        GOAT_FUR_EQUIPMENT_ASSET
    );

    public static final ResourceKey<Item> GOAT_FUR_KEY = itemKey("goat_fur");
    public static final Item GOAT_FUR = registerItem(
        GOAT_FUR_KEY,
        new Item(new Item.Properties().setId(GOAT_FUR_KEY).stacksTo(64))
    );

    public static final ResourceKey<Item> GOAT_FUR_HELMET_KEY = itemKey("goat_fur_helmet");
    public static final Item GOAT_FUR_HELMET = registerItem(
        GOAT_FUR_HELMET_KEY,
        new Item(new Item.Properties().setId(GOAT_FUR_HELMET_KEY).humanoidArmor(GOAT_FUR_ARMOR_MATERIAL, ArmorType.HELMET).repairable(REPAIRS_GOAT_FUR))
    );

    public static final ResourceKey<Item> GOAT_FUR_CHESTPLATE_KEY = itemKey("goat_fur_chestplate");
    public static final Item GOAT_FUR_CHESTPLATE = registerItem(
        GOAT_FUR_CHESTPLATE_KEY,
        new Item(new Item.Properties().setId(GOAT_FUR_CHESTPLATE_KEY).humanoidArmor(GOAT_FUR_ARMOR_MATERIAL, ArmorType.CHESTPLATE).repairable(REPAIRS_GOAT_FUR))
    );

    public static final ResourceKey<Item> GOAT_FUR_LEGGINGS_KEY = itemKey("goat_fur_leggings");
    public static final Item GOAT_FUR_LEGGINGS = registerItem(
        GOAT_FUR_LEGGINGS_KEY,
        new Item(new Item.Properties().setId(GOAT_FUR_LEGGINGS_KEY).humanoidArmor(GOAT_FUR_ARMOR_MATERIAL, ArmorType.LEGGINGS).repairable(REPAIRS_GOAT_FUR))
    );

    public static final ResourceKey<Item> GOAT_FUR_BOOTS_KEY = itemKey("goat_fur_boots");
    public static final Item GOAT_FUR_BOOTS = registerItem(
        GOAT_FUR_BOOTS_KEY,
        new Item(new Item.Properties().setId(GOAT_FUR_BOOTS_KEY).humanoidArmor(GOAT_FUR_ARMOR_MATERIAL, ArmorType.BOOTS).repairable(REPAIRS_GOAT_FUR))
    );

    // --- Set Hoglin Hide (resistencia al calor extremo, 40 min) ---
    public static final ResourceKey<EquipmentAsset> HOGLIN_EQUIPMENT_ASSET = ResourceKey.create(
        EquipmentAssets.ROOT_ID,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "hoglin")
    );

    public static final TagKey<Item> REPAIRS_HOGLIN_HIDE = TagKey.create(
        Registries.ITEM,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "repairs_hoglin_hide")
    );

    public static final ArmorMaterial HOGLIN_ARMOR_MATERIAL = new ArmorMaterial(
        14,
        Map.of(
            ArmorType.HELMET, 2,
            ArmorType.CHESTPLATE, 6,
            ArmorType.LEGGINGS, 4,
            ArmorType.BOOTS, 2
        ),
        14,
        SoundEvents.ARMOR_EQUIP_LEATHER,
        0.0F,
        0.0F,
        REPAIRS_HOGLIN_HIDE,
        HOGLIN_EQUIPMENT_ASSET
    );

    public static final ResourceKey<Item> HOGLIN_HIDE_KEY = itemKey("hoglin_hide");
    public static final Item HOGLIN_HIDE = registerItem(
        HOGLIN_HIDE_KEY,
        new Item(new Item.Properties().setId(HOGLIN_HIDE_KEY).stacksTo(64))
    );

    public static final ResourceKey<Item> HOGLIN_HELMET_KEY = itemKey("hoglin_helmet");
    public static final Item HOGLIN_HELMET = registerItem(
        HOGLIN_HELMET_KEY,
        new Item(new Item.Properties().setId(HOGLIN_HELMET_KEY).humanoidArmor(HOGLIN_ARMOR_MATERIAL, ArmorType.HELMET).repairable(REPAIRS_HOGLIN_HIDE))
    );

    public static final ResourceKey<Item> HOGLIN_CHESTPLATE_KEY = itemKey("hoglin_chestplate");
    public static final Item HOGLIN_CHESTPLATE = registerItem(
        HOGLIN_CHESTPLATE_KEY,
        new Item(new Item.Properties().setId(HOGLIN_CHESTPLATE_KEY).humanoidArmor(HOGLIN_ARMOR_MATERIAL, ArmorType.CHESTPLATE).repairable(REPAIRS_HOGLIN_HIDE))
    );

    public static final ResourceKey<Item> HOGLIN_LEGGINGS_KEY = itemKey("hoglin_leggings");
    public static final Item HOGLIN_LEGGINGS = registerItem(
        HOGLIN_LEGGINGS_KEY,
        new Item(new Item.Properties().setId(HOGLIN_LEGGINGS_KEY).humanoidArmor(HOGLIN_ARMOR_MATERIAL, ArmorType.LEGGINGS).repairable(REPAIRS_HOGLIN_HIDE))
    );

    public static final ResourceKey<Item> HOGLIN_BOOTS_KEY = itemKey("hoglin_boots");
    public static final Item HOGLIN_BOOTS = registerItem(
        HOGLIN_BOOTS_KEY,
        new Item(new Item.Properties().setId(HOGLIN_BOOTS_KEY).humanoidArmor(HOGLIN_ARMOR_MATERIAL, ArmorType.BOOTS).repairable(REPAIRS_HOGLIN_HIDE))
    );

    // Set Prismarina
    public static final ResourceKey<Item> PRISMARINE_HELMET_KEY = itemKey("prismarine_helmet");
    public static final Item PRISMARINE_HELMET = registerItem(
        PRISMARINE_HELMET_KEY,
        new Item(new Item.Properties().setId(PRISMARINE_HELMET_KEY).humanoidArmor(PRISMARINE_ARMOR_MATERIAL, ArmorType.HELMET).repairable(ModToolMaterials.REPAIRS_PRISMARINE))
    );

    public static final ResourceKey<Item> PRISMARINE_CHESTPLATE_KEY = itemKey("prismarine_chestplate");
    public static final Item PRISMARINE_CHESTPLATE = registerItem(
        PRISMARINE_CHESTPLATE_KEY,
        new Item(new Item.Properties().setId(PRISMARINE_CHESTPLATE_KEY).humanoidArmor(PRISMARINE_ARMOR_MATERIAL, ArmorType.CHESTPLATE).repairable(ModToolMaterials.REPAIRS_PRISMARINE))
    );

    public static final ResourceKey<Item> PRISMARINE_LEGGINGS_KEY = itemKey("prismarine_leggings");
    public static final Item PRISMARINE_LEGGINGS = registerItem(
        PRISMARINE_LEGGINGS_KEY,
        new Item(new Item.Properties().setId(PRISMARINE_LEGGINGS_KEY).humanoidArmor(PRISMARINE_ARMOR_MATERIAL, ArmorType.LEGGINGS).repairable(ModToolMaterials.REPAIRS_PRISMARINE))
    );

    public static final ResourceKey<Item> PRISMARINE_BOOTS_KEY = itemKey("prismarine_boots");
    public static final Item PRISMARINE_BOOTS = registerItem(
        PRISMARINE_BOOTS_KEY,
        new Item(new Item.Properties().setId(PRISMARINE_BOOTS_KEY).humanoidArmor(PRISMARINE_ARMOR_MATERIAL, ArmorType.BOOTS).repairable(ModToolMaterials.REPAIRS_PRISMARINE))
    );

    // Set Prismarina Endurecida
    public static final ResourceKey<Item> HARDENED_PRISMARINE_HELMET_KEY = itemKey("hardened_prismarine_helmet");
    public static final Item HARDENED_PRISMARINE_HELMET = registerItem(
        HARDENED_PRISMARINE_HELMET_KEY,
        new Item(new Item.Properties().setId(HARDENED_PRISMARINE_HELMET_KEY).humanoidArmor(HARDENED_PRISMARINE_ARMOR_MATERIAL, ArmorType.HELMET).fireResistant().rarity(Rarity.RARE).repairable(ModToolMaterials.REPAIRS_PRISMARINE))
    );

    public static final ResourceKey<Item> HARDENED_PRISMARINE_CHESTPLATE_KEY = itemKey("hardened_prismarine_chestplate");
    public static final Item HARDENED_PRISMARINE_CHESTPLATE = registerItem(
        HARDENED_PRISMARINE_CHESTPLATE_KEY,
        new Item(new Item.Properties().setId(HARDENED_PRISMARINE_CHESTPLATE_KEY).humanoidArmor(HARDENED_PRISMARINE_ARMOR_MATERIAL, ArmorType.CHESTPLATE).fireResistant().rarity(Rarity.RARE).repairable(ModToolMaterials.REPAIRS_PRISMARINE))
    );

    public static final ResourceKey<Item> HARDENED_PRISMARINE_LEGGINGS_KEY = itemKey("hardened_prismarine_leggings");
    public static final Item HARDENED_PRISMARINE_LEGGINGS = registerItem(
        HARDENED_PRISMARINE_LEGGINGS_KEY,
        new Item(new Item.Properties().setId(HARDENED_PRISMARINE_LEGGINGS_KEY).humanoidArmor(HARDENED_PRISMARINE_ARMOR_MATERIAL, ArmorType.LEGGINGS).fireResistant().rarity(Rarity.RARE).repairable(ModToolMaterials.REPAIRS_PRISMARINE))
    );

    public static final ResourceKey<Item> HARDENED_PRISMARINE_BOOTS_KEY = itemKey("hardened_prismarine_boots");
    public static final Item HARDENED_PRISMARINE_BOOTS = registerItem(
        HARDENED_PRISMARINE_BOOTS_KEY,
        new Item(new Item.Properties().setId(HARDENED_PRISMARINE_BOOTS_KEY).humanoidArmor(HARDENED_PRISMARINE_ARMOR_MATERIAL, ArmorType.BOOTS).fireResistant().rarity(Rarity.RARE).repairable(ModToolMaterials.REPAIRS_PRISMARINE))
    );

    public static final ResourceKey<Item> HARPOON_KEY = itemKey("harpoon");
    public static final Item HARPOON = registerItem(
        HARPOON_KEY,
        new com.rpg.item.HarpoonItem(
            new Item.Properties().setId(HARPOON_KEY).durability(500).rarity(Rarity.UNCOMMON)
        )
    );

    public static final ResourceKey<Item> FISHER_HAT_KEY = itemKey("fisher_hat");
    public static final Item FISHER_HAT = registerItem(
        FISHER_HAT_KEY,
        new com.rpg.item.FisherHatItem(
            new Item.Properties()
                .setId(FISHER_HAT_KEY)
                .durability(250)
                .equippable(EquipmentSlot.HEAD)
                .attributes(
                    ItemAttributeModifiers.builder()
                        .add(
                            Attributes.ARMOR,
                            new AttributeModifier(Identifier.fromNamespaceAndPath(com.rpg.RpgPerfection.MOD_ID, "fisher_hat_armor"), 1.0, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.HEAD
                        )
                        .add(
                            Attributes.LUCK,
                            new AttributeModifier(Identifier.fromNamespaceAndPath(com.rpg.RpgPerfection.MOD_ID, "fisher_hat_luck"), 2.0, AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.HEAD
                        )
                        .build()
                )
        )
    );

    // Artefacto Lamp of Life
    public static final ResourceKey<Item> LAMP_OF_LIFE_KEY = itemKey("lamp_of_life");
    public static final Item LAMP_OF_LIFE = registerItem(
        LAMP_OF_LIFE_KEY,
        new com.rpg.item.artifact.LampOfLifeItem(
            new Item.Properties().setId(LAMP_OF_LIFE_KEY).stacksTo(1).durability(350)
                .component(ModDataComponents.RARITY, ArtifactRarity.COMMON)
                .component(ModDataComponents.ARTIFACT_LEVEL, 1)
                .component(ModDataComponents.ARTIFACT_XP, 0)
        )
    );

    // Bloques Phase 2
    public static final ResourceKey<Item> GLOW_TORCH_KEY = itemKey("glow_torch");
    public static final Item GLOW_TORCH = registerItem(
        GLOW_TORCH_KEY,
        new StandingAndWallBlockItem(ModBlocks.GLOW_TORCH, ModBlocks.GLOW_WALL_TORCH, Direction.DOWN, new Item.Properties().setId(GLOW_TORCH_KEY).stacksTo(64))
    );

    public static final ResourceKey<Item> DARK_PRISMARINE_COLUMN_KEY = itemKey("dark_prismarine_column");
    public static final Item DARK_PRISMARINE_COLUMN = registerBlockItem(DARK_PRISMARINE_COLUMN_KEY, ModBlocks.DARK_PRISMARINE_COLUMN);

    public static final ResourceKey<Item> CHISELED_PRISMARINE_KEY = itemKey("chiseled_prismarine");
    public static final Item CHISELED_PRISMARINE = registerBlockItem(CHISELED_PRISMARINE_KEY, ModBlocks.CHISELED_PRISMARINE);

    public static final ResourceKey<Item> FISHTRAP_KEY = itemKey("fishtrap");
    public static final Item FISHTRAP = registerBlockItem(FISHTRAP_KEY, ModBlocks.FISHTRAP);

    // Phase 4: Crab Claw Artifact, Marine Jelly & Blocks
    public static final ResourceKey<Item> CRAB_CLAW_KEY = itemKey("crab_claw");
    public static final Item CRAB_CLAW = registerItem(
        CRAB_CLAW_KEY,
        new com.rpg.item.artifact.CrabClawItem(
            new Item.Properties().setId(CRAB_CLAW_KEY).stacksTo(1).durability(350)
                .component(ModDataComponents.RARITY, ArtifactRarity.COMMON)
                .component(ModDataComponents.ARTIFACT_LEVEL, 1)
                .component(ModDataComponents.ARTIFACT_XP, 0)
        )
    );

    public static final ResourceKey<Item> MARINE_JELLY_KEY = itemKey("marine_jelly");
    public static final Item MARINE_JELLY = registerItem(
        MARINE_JELLY_KEY,
        new Item(
            new Item.Properties().setId(MARINE_JELLY_KEY)
                .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).alwaysEdible().build())
        )
    );

    public static final ResourceKey<Item> JELLY_BLOCK_KEY = itemKey("jelly_block");
    public static final Item JELLY_BLOCK = registerBlockItem(JELLY_BLOCK_KEY, ModBlocks.JELLY_BLOCK);

    public static final ResourceKey<Item> FISH_STANDER_KEY = itemKey("fish_stander");
    public static final Item FISH_STANDER = registerBlockItem(FISH_STANDER_KEY, ModBlocks.FISH_STANDER);

    // Desert Caves Blocks (Eternal Caves)
    public static final ResourceKey<Item> LIMESTONE_KEY = itemKey("limestone");
    public static final Item LIMESTONE = registerBlockItem(LIMESTONE_KEY, ModBlocks.LIMESTONE);

    public static final ResourceKey<Item> WET_SAND_KEY = itemKey("wet_sand");
    public static final Item WET_SAND = registerBlockItem(WET_SAND_KEY, ModBlocks.WET_SAND);

    public static final ResourceKey<Item> SAND_LAYER_KEY = itemKey("sand_layer");
    public static final Item SAND_LAYER = registerBlockItem(SAND_LAYER_KEY, ModBlocks.SAND_LAYER);

    public static final ResourceKey<Item> QUICKSAND_KEY = itemKey("quicksand");
    public static final Item QUICKSAND = registerBlockItem(QUICKSAND_KEY, ModBlocks.QUICKSAND);

    public static final ResourceKey<Item> FALLING_SAND_KEY = itemKey("falling_sand");
    public static final Item FALLING_SAND = registerBlockItem(FALLING_SAND_KEY, ModBlocks.FALLING_SAND);

    public static final ResourceKey<Item> BULBOUS_CACTUS_KEY = itemKey("bulbous_cactus");
    public static final Item BULBOUS_CACTUS = registerBlockItem(BULBOUS_CACTUS_KEY, ModBlocks.BULBOUS_CACTUS);

    public static final ResourceKey<Item> SAGUARO_CACTUS_KEY = itemKey("saguaro_cactus");
    public static final Item SAGUARO_CACTUS = registerBlockItem(SAGUARO_CACTUS_KEY, ModBlocks.SAGUARO_CACTUS);

    public static final ResourceKey<Item> GLOWROOT_KEY = itemKey("glowroot");
    public static final Item GLOWROOT = registerBlockItem(GLOWROOT_KEY, ModBlocks.GLOWROOT);

    public static final ResourceKey<Item> PALM_BUSH_KEY = itemKey("palm_bush");
    public static final Item PALM_BUSH = registerBlockItem(PALM_BUSH_KEY, ModBlocks.PALM_BUSH);

    public static final ResourceKey<Item> ARID_BUSH_KEY = itemKey("arid_bush");
    public static final Item ARID_BUSH = registerBlockItem(ARID_BUSH_KEY, ModBlocks.ARID_BUSH);



    private static ResourceKey<Item> glazedKey(DyeColor color) {
        return ResourceKey.create(Registries.ITEM, Identifier.withDefaultNamespace(color.getSerializedName() + "_glazed_terracotta"));
    }

    private static Item registerBlockItem(ResourceKey<Item> key, Block block) {
        return registerItem(key, new BlockItem(block, new Item.Properties().setId(key).stacksTo(64)));
    }

    private static Item registerDoubleHighBlockItem(ResourceKey<Item> key, Block block) {
        return registerItem(key, new DoubleHighBlockItem(block, new Item.Properties().setId(key).stacksTo(64)));
    }

    private static Item registerPlaceOnWaterBlockItem(ResourceKey<Item> key, Block block) {
        return registerItem(key, new PlaceOnWaterBlockItem(block, new Item.Properties().setId(key).stacksTo(64)));
    }

    private static Item registerDecoratedPotItem(ResourceKey<Item> key, Block block, ResourceKey<Item> materialKey) {
        return registerItem(key, new BlockItem(block, new Item.Properties()
            .setId(key)
            .delayedComponent(DataComponents.POT_DECORATIONS, lookup -> {
                Holder.Reference<Item> ref = lookup.lookupOrThrow(Registries.ITEM).getOrThrow(materialKey);
                ItemStackTemplate template = new ItemStackTemplate(ref, 1, DataComponentPatch.EMPTY);
                Optional<ItemStackTemplate> opt = Optional.of(template);
                return new PotDecorations(opt, opt, opt, opt);
            })
            .component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
            .stacksTo(1)));
    }

    private static Item registerSherdItem(ResourceKey<Item> key, ResourceKey<DecoratedPotPattern> pattern) {
        return registerItem(key, new Item(new Item.Properties()
            .setId(key)
            .rarity(Rarity.UNCOMMON)
            .potPattern(pattern)
            .stacksTo(64)));
    }

    private static ResourceKey<Item> itemKey(String name) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, name));
    }

    private static Item.Properties foodProps(ResourceKey<Item> key, FoodProperties food) {
        return new Item.Properties()
            .setId(key)
            .food(food, Consumables.DEFAULT_FOOD);
    }

    private static Item registerItem(ResourceKey<Item> key, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    // --- Twigs Phase 1: stone families (base blocks) ---
    public static final ResourceKey<Item> RHYOLITE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rhyolite"));
    public static final Item RHYOLITE = registerItem(RHYOLITE_ITEM_KEY, new BlockItem(ModBlocks.RHYOLITE, new Item.Properties().setId(RHYOLITE_ITEM_KEY).stacksTo(64)));

    public static final ResourceKey<Item> SCHIST_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "schist"));
    public static final Item SCHIST = registerItem(SCHIST_ITEM_KEY, new BlockItem(ModBlocks.SCHIST, new Item.Properties().setId(SCHIST_ITEM_KEY).stacksTo(64)));

    public static final ResourceKey<Item> BLOODSTONE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "bloodstone"));
    public static final Item BLOODSTONE = registerItem(BLOODSTONE_ITEM_KEY, new BlockItem(ModBlocks.BLOODSTONE, new Item.Properties().setId(BLOODSTONE_ITEM_KEY).stacksTo(64)));

    // --- Twigs Phase 1: stone stairs/slabs/walls ---
    public static final ResourceKey<Item> RHYOLITE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rhyolite_stairs"));
    public static final Item RHYOLITE_STAIRS = registerItem(RHYOLITE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.RHYOLITE_STAIRS, new Item.Properties().setId(RHYOLITE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> RHYOLITE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rhyolite_slab"));
    public static final Item RHYOLITE_SLAB = registerItem(RHYOLITE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.RHYOLITE_SLAB, new Item.Properties().setId(RHYOLITE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> RHYOLITE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rhyolite_wall"));
    public static final Item RHYOLITE_WALL = registerItem(RHYOLITE_WALL_ITEM_KEY, new BlockItem(ModBlocks.RHYOLITE_WALL, new Item.Properties().setId(RHYOLITE_WALL_ITEM_KEY).stacksTo(64)));

    public static final ResourceKey<Item> SCHIST_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "schist_stairs"));
    public static final Item SCHIST_STAIRS = registerItem(SCHIST_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.SCHIST_STAIRS, new Item.Properties().setId(SCHIST_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SCHIST_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "schist_slab"));
    public static final Item SCHIST_SLAB = registerItem(SCHIST_SLAB_ITEM_KEY, new BlockItem(ModBlocks.SCHIST_SLAB, new Item.Properties().setId(SCHIST_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SCHIST_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "schist_wall"));
    public static final Item SCHIST_WALL = registerItem(SCHIST_WALL_ITEM_KEY, new BlockItem(ModBlocks.SCHIST_WALL, new Item.Properties().setId(SCHIST_WALL_ITEM_KEY).stacksTo(64)));

    public static final ResourceKey<Item> BLOODSTONE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "bloodstone_stairs"));
    public static final Item BLOODSTONE_STAIRS = registerItem(BLOODSTONE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.BLOODSTONE_STAIRS, new Item.Properties().setId(BLOODSTONE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BLOODSTONE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "bloodstone_slab"));
    public static final Item BLOODSTONE_SLAB = registerItem(BLOODSTONE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.BLOODSTONE_SLAB, new Item.Properties().setId(BLOODSTONE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BLOODSTONE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "bloodstone_wall"));
    public static final Item BLOODSTONE_WALL = registerItem(BLOODSTONE_WALL_ITEM_KEY, new BlockItem(ModBlocks.BLOODSTONE_WALL, new Item.Properties().setId(BLOODSTONE_WALL_ITEM_KEY).stacksTo(64)));

    // --- Twigs Phase 1: Lote C items ---
    public static final ResourceKey<Item> POLISHED_RHYOLITE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_rhyolite"));
    public static final Item POLISHED_RHYOLITE = registerItem(POLISHED_RHYOLITE_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_RHYOLITE, new Item.Properties().setId(POLISHED_RHYOLITE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_RHYOLITE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_rhyolite_stairs"));
    public static final Item POLISHED_RHYOLITE_STAIRS = registerItem(POLISHED_RHYOLITE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_RHYOLITE_STAIRS, new Item.Properties().setId(POLISHED_RHYOLITE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_RHYOLITE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_rhyolite_slab"));
    public static final Item POLISHED_RHYOLITE_SLAB = registerItem(POLISHED_RHYOLITE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_RHYOLITE_SLAB, new Item.Properties().setId(POLISHED_RHYOLITE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_RHYOLITE_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_rhyolite_bricks"));
    public static final Item POLISHED_RHYOLITE_BRICKS = registerItem(POLISHED_RHYOLITE_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_RHYOLITE_BRICKS, new Item.Properties().setId(POLISHED_RHYOLITE_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_RHYOLITE_BRICK_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_rhyolite_brick_stairs"));
    public static final Item POLISHED_RHYOLITE_BRICK_STAIRS = registerItem(POLISHED_RHYOLITE_BRICK_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_RHYOLITE_BRICK_STAIRS, new Item.Properties().setId(POLISHED_RHYOLITE_BRICK_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_RHYOLITE_BRICK_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_rhyolite_brick_slab"));
    public static final Item POLISHED_RHYOLITE_BRICK_SLAB = registerItem(POLISHED_RHYOLITE_BRICK_SLAB_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_RHYOLITE_BRICK_SLAB, new Item.Properties().setId(POLISHED_RHYOLITE_BRICK_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_RHYOLITE_BRICK_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_rhyolite_brick_wall"));
    public static final Item POLISHED_RHYOLITE_BRICK_WALL = registerItem(POLISHED_RHYOLITE_BRICK_WALL_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_RHYOLITE_BRICK_WALL, new Item.Properties().setId(POLISHED_RHYOLITE_BRICK_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CRACKED_POLISHED_RHYOLITE_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cracked_polished_rhyolite_bricks"));
    public static final Item CRACKED_POLISHED_RHYOLITE_BRICKS = registerItem(CRACKED_POLISHED_RHYOLITE_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.CRACKED_POLISHED_RHYOLITE_BRICKS, new Item.Properties().setId(CRACKED_POLISHED_RHYOLITE_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_SCHIST_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_schist"));
    public static final Item POLISHED_SCHIST = registerItem(POLISHED_SCHIST_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_SCHIST, new Item.Properties().setId(POLISHED_SCHIST_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_SCHIST_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_schist_stairs"));
    public static final Item POLISHED_SCHIST_STAIRS = registerItem(POLISHED_SCHIST_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_SCHIST_STAIRS, new Item.Properties().setId(POLISHED_SCHIST_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_SCHIST_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_schist_slab"));
    public static final Item POLISHED_SCHIST_SLAB = registerItem(POLISHED_SCHIST_SLAB_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_SCHIST_SLAB, new Item.Properties().setId(POLISHED_SCHIST_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_SCHIST_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_schist_bricks"));
    public static final Item POLISHED_SCHIST_BRICKS = registerItem(POLISHED_SCHIST_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_SCHIST_BRICKS, new Item.Properties().setId(POLISHED_SCHIST_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_SCHIST_BRICK_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_schist_brick_stairs"));
    public static final Item POLISHED_SCHIST_BRICK_STAIRS = registerItem(POLISHED_SCHIST_BRICK_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_SCHIST_BRICK_STAIRS, new Item.Properties().setId(POLISHED_SCHIST_BRICK_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_SCHIST_BRICK_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_schist_brick_slab"));
    public static final Item POLISHED_SCHIST_BRICK_SLAB = registerItem(POLISHED_SCHIST_BRICK_SLAB_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_SCHIST_BRICK_SLAB, new Item.Properties().setId(POLISHED_SCHIST_BRICK_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_SCHIST_BRICK_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_schist_brick_wall"));
    public static final Item POLISHED_SCHIST_BRICK_WALL = registerItem(POLISHED_SCHIST_BRICK_WALL_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_SCHIST_BRICK_WALL, new Item.Properties().setId(POLISHED_SCHIST_BRICK_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CRACKED_POLISHED_SCHIST_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cracked_polished_schist_bricks"));
    public static final Item CRACKED_POLISHED_SCHIST_BRICKS = registerItem(CRACKED_POLISHED_SCHIST_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.CRACKED_POLISHED_SCHIST_BRICKS, new Item.Properties().setId(CRACKED_POLISHED_SCHIST_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_BLOODSTONE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_bloodstone"));
    public static final Item POLISHED_BLOODSTONE = registerItem(POLISHED_BLOODSTONE_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_BLOODSTONE, new Item.Properties().setId(POLISHED_BLOODSTONE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_BLOODSTONE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_bloodstone_stairs"));
    public static final Item POLISHED_BLOODSTONE_STAIRS = registerItem(POLISHED_BLOODSTONE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_BLOODSTONE_STAIRS, new Item.Properties().setId(POLISHED_BLOODSTONE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_BLOODSTONE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_bloodstone_slab"));
    public static final Item POLISHED_BLOODSTONE_SLAB = registerItem(POLISHED_BLOODSTONE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_BLOODSTONE_SLAB, new Item.Properties().setId(POLISHED_BLOODSTONE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_BLOODSTONE_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_bloodstone_bricks"));
    public static final Item POLISHED_BLOODSTONE_BRICKS = registerItem(POLISHED_BLOODSTONE_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_BLOODSTONE_BRICKS, new Item.Properties().setId(POLISHED_BLOODSTONE_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_BLOODSTONE_BRICK_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_bloodstone_brick_stairs"));
    public static final Item POLISHED_BLOODSTONE_BRICK_STAIRS = registerItem(POLISHED_BLOODSTONE_BRICK_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_BLOODSTONE_BRICK_STAIRS, new Item.Properties().setId(POLISHED_BLOODSTONE_BRICK_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_BLOODSTONE_BRICK_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_bloodstone_brick_slab"));
    public static final Item POLISHED_BLOODSTONE_BRICK_SLAB = registerItem(POLISHED_BLOODSTONE_BRICK_SLAB_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_BLOODSTONE_BRICK_SLAB, new Item.Properties().setId(POLISHED_BLOODSTONE_BRICK_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_BLOODSTONE_BRICK_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_bloodstone_brick_wall"));
    public static final Item POLISHED_BLOODSTONE_BRICK_WALL = registerItem(POLISHED_BLOODSTONE_BRICK_WALL_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_BLOODSTONE_BRICK_WALL, new Item.Properties().setId(POLISHED_BLOODSTONE_BRICK_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CRACKED_POLISHED_BLOODSTONE_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cracked_polished_bloodstone_bricks"));
    public static final Item CRACKED_POLISHED_BLOODSTONE_BRICKS = registerItem(CRACKED_POLISHED_BLOODSTONE_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.CRACKED_POLISHED_BLOODSTONE_BRICKS, new Item.Properties().setId(CRACKED_POLISHED_BLOODSTONE_BRICKS_ITEM_KEY).stacksTo(64)));

    // --- Twigs Phase 1: Lote D items ---
    public static final ResourceKey<Item> QUARTZ_COLUMN_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "quartz_column"));
    public static final Item QUARTZ_COLUMN = registerItem(QUARTZ_COLUMN_ITEM_KEY, new BlockItem(ModBlocks.QUARTZ_COLUMN, new Item.Properties().setId(QUARTZ_COLUMN_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> STONE_COLUMN_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "stone_column"));
    public static final Item STONE_COLUMN = registerItem(STONE_COLUMN_ITEM_KEY, new BlockItem(ModBlocks.STONE_COLUMN, new Item.Properties().setId(STONE_COLUMN_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> DEEPSLATE_COLUMN_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "deepslate_column"));
    public static final Item DEEPSLATE_COLUMN = registerItem(DEEPSLATE_COLUMN_ITEM_KEY, new BlockItem(ModBlocks.DEEPSLATE_COLUMN, new Item.Properties().setId(DEEPSLATE_COLUMN_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BLACKSTONE_COLUMN_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "blackstone_column"));
    public static final Item BLACKSTONE_COLUMN = registerItem(BLACKSTONE_COLUMN_ITEM_KEY, new BlockItem(ModBlocks.BLACKSTONE_COLUMN, new Item.Properties().setId(BLACKSTONE_COLUMN_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> COPPER_PILLAR_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "copper_pillar"));
    public static final Item COPPER_PILLAR = registerItem(COPPER_PILLAR_ITEM_KEY, new BlockItem(ModBlocks.COPPER_PILLAR, new Item.Properties().setId(COPPER_PILLAR_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> EXPOSED_COPPER_PILLAR_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "exposed_copper_pillar"));
    public static final Item EXPOSED_COPPER_PILLAR = registerItem(EXPOSED_COPPER_PILLAR_ITEM_KEY, new BlockItem(ModBlocks.EXPOSED_COPPER_PILLAR, new Item.Properties().setId(EXPOSED_COPPER_PILLAR_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WEATHERED_COPPER_PILLAR_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "weathered_copper_pillar"));
    public static final Item WEATHERED_COPPER_PILLAR = registerItem(WEATHERED_COPPER_PILLAR_ITEM_KEY, new BlockItem(ModBlocks.WEATHERED_COPPER_PILLAR, new Item.Properties().setId(WEATHERED_COPPER_PILLAR_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> OXIDIZED_COPPER_PILLAR_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "oxidized_copper_pillar"));
    public static final Item OXIDIZED_COPPER_PILLAR = registerItem(OXIDIZED_COPPER_PILLAR_ITEM_KEY, new BlockItem(ModBlocks.OXIDIZED_COPPER_PILLAR, new Item.Properties().setId(OXIDIZED_COPPER_PILLAR_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WAXED_COPPER_PILLAR_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "waxed_copper_pillar"));
    public static final Item WAXED_COPPER_PILLAR = registerItem(WAXED_COPPER_PILLAR_ITEM_KEY, new BlockItem(ModBlocks.WAXED_COPPER_PILLAR, new Item.Properties().setId(WAXED_COPPER_PILLAR_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WAXED_EXPOSED_COPPER_PILLAR_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "waxed_exposed_copper_pillar"));
    public static final Item WAXED_EXPOSED_COPPER_PILLAR = registerItem(WAXED_EXPOSED_COPPER_PILLAR_ITEM_KEY, new BlockItem(ModBlocks.WAXED_EXPOSED_COPPER_PILLAR, new Item.Properties().setId(WAXED_EXPOSED_COPPER_PILLAR_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WAXED_WEATHERED_COPPER_PILLAR_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "waxed_weathered_copper_pillar"));
    public static final Item WAXED_WEATHERED_COPPER_PILLAR = registerItem(WAXED_WEATHERED_COPPER_PILLAR_ITEM_KEY, new BlockItem(ModBlocks.WAXED_WEATHERED_COPPER_PILLAR, new Item.Properties().setId(WAXED_WEATHERED_COPPER_PILLAR_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WAXED_OXIDIZED_COPPER_PILLAR_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "waxed_oxidized_copper_pillar"));
    public static final Item WAXED_OXIDIZED_COPPER_PILLAR = registerItem(WAXED_OXIDIZED_COPPER_PILLAR_ITEM_KEY, new BlockItem(ModBlocks.WAXED_OXIDIZED_COPPER_PILLAR, new Item.Properties().setId(WAXED_OXIDIZED_COPPER_PILLAR_ITEM_KEY).stacksTo(64)));

    // --- Twigs Phase 1: Lote E items ---
    public static final ResourceKey<Item> POLISHED_BASALT_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_basalt_bricks"));
    public static final Item POLISHED_BASALT_BRICKS = registerItem(POLISHED_BASALT_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_BASALT_BRICKS, new Item.Properties().setId(POLISHED_BASALT_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SMOOTH_BASALT_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "smooth_basalt_bricks"));
    public static final Item SMOOTH_BASALT_BRICKS = registerItem(SMOOTH_BASALT_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.SMOOTH_BASALT_BRICKS, new Item.Properties().setId(SMOOTH_BASALT_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SMOOTH_BASALT_BRICK_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "smooth_basalt_brick_stairs"));
    public static final Item SMOOTH_BASALT_BRICK_STAIRS = registerItem(SMOOTH_BASALT_BRICK_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.SMOOTH_BASALT_BRICK_STAIRS, new Item.Properties().setId(SMOOTH_BASALT_BRICK_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SMOOTH_BASALT_BRICK_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "smooth_basalt_brick_slab"));
    public static final Item SMOOTH_BASALT_BRICK_SLAB = registerItem(SMOOTH_BASALT_BRICK_SLAB_ITEM_KEY, new BlockItem(ModBlocks.SMOOTH_BASALT_BRICK_SLAB, new Item.Properties().setId(SMOOTH_BASALT_BRICK_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SMOOTH_BASALT_BRICK_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "smooth_basalt_brick_wall"));
    public static final Item SMOOTH_BASALT_BRICK_WALL = registerItem(SMOOTH_BASALT_BRICK_WALL_ITEM_KEY, new BlockItem(ModBlocks.SMOOTH_BASALT_BRICK_WALL, new Item.Properties().setId(SMOOTH_BASALT_BRICK_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CHISELED_SMOOTH_BASALT_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "chiseled_smooth_basalt_bricks"));
    public static final Item CHISELED_SMOOTH_BASALT_BRICKS = registerItem(CHISELED_SMOOTH_BASALT_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.CHISELED_SMOOTH_BASALT_BRICKS, new Item.Properties().setId(CHISELED_SMOOTH_BASALT_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CALCITE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "calcite_stairs"));
    public static final Item CALCITE_STAIRS = registerItem(CALCITE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.CALCITE_STAIRS, new Item.Properties().setId(CALCITE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CALCITE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "calcite_slab"));
    public static final Item CALCITE_SLAB = registerItem(CALCITE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.CALCITE_SLAB, new Item.Properties().setId(CALCITE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CALCITE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "calcite_wall"));
    public static final Item CALCITE_WALL = registerItem(CALCITE_WALL_ITEM_KEY, new BlockItem(ModBlocks.CALCITE_WALL, new Item.Properties().setId(CALCITE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_CALCITE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_calcite"));
    public static final Item POLISHED_CALCITE = registerItem(POLISHED_CALCITE_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_CALCITE, new Item.Properties().setId(POLISHED_CALCITE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_CALCITE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_calcite_stairs"));
    public static final Item POLISHED_CALCITE_STAIRS = registerItem(POLISHED_CALCITE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_CALCITE_STAIRS, new Item.Properties().setId(POLISHED_CALCITE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_CALCITE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_calcite_slab"));
    public static final Item POLISHED_CALCITE_SLAB = registerItem(POLISHED_CALCITE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_CALCITE_SLAB, new Item.Properties().setId(POLISHED_CALCITE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_CALCITE_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_calcite_bricks"));
    public static final Item POLISHED_CALCITE_BRICKS = registerItem(POLISHED_CALCITE_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_CALCITE_BRICKS, new Item.Properties().setId(POLISHED_CALCITE_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_CALCITE_BRICK_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_calcite_brick_stairs"));
    public static final Item POLISHED_CALCITE_BRICK_STAIRS = registerItem(POLISHED_CALCITE_BRICK_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_CALCITE_BRICK_STAIRS, new Item.Properties().setId(POLISHED_CALCITE_BRICK_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_CALCITE_BRICK_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_calcite_brick_slab"));
    public static final Item POLISHED_CALCITE_BRICK_SLAB = registerItem(POLISHED_CALCITE_BRICK_SLAB_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_CALCITE_BRICK_SLAB, new Item.Properties().setId(POLISHED_CALCITE_BRICK_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_CALCITE_BRICK_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_calcite_brick_wall"));
    public static final Item POLISHED_CALCITE_BRICK_WALL = registerItem(POLISHED_CALCITE_BRICK_WALL_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_CALCITE_BRICK_WALL, new Item.Properties().setId(POLISHED_CALCITE_BRICK_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CRACKED_POLISHED_CALCITE_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cracked_polished_calcite_bricks"));
    public static final Item CRACKED_POLISHED_CALCITE_BRICKS = registerItem(CRACKED_POLISHED_CALCITE_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.CRACKED_POLISHED_CALCITE_BRICKS, new Item.Properties().setId(CRACKED_POLISHED_CALCITE_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> TUFF_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "tuff_stairs"));
    public static final Item TUFF_STAIRS = registerItem(TUFF_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.TUFF_STAIRS, new Item.Properties().setId(TUFF_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> TUFF_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "tuff_slab"));
    public static final Item TUFF_SLAB = registerItem(TUFF_SLAB_ITEM_KEY, new BlockItem(ModBlocks.TUFF_SLAB, new Item.Properties().setId(TUFF_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> TUFF_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "tuff_wall"));
    public static final Item TUFF_WALL = registerItem(TUFF_WALL_ITEM_KEY, new BlockItem(ModBlocks.TUFF_WALL, new Item.Properties().setId(TUFF_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_TUFF_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_tuff"));
    public static final Item POLISHED_TUFF = registerItem(POLISHED_TUFF_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_TUFF, new Item.Properties().setId(POLISHED_TUFF_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_TUFF_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_tuff_stairs"));
    public static final Item POLISHED_TUFF_STAIRS = registerItem(POLISHED_TUFF_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_TUFF_STAIRS, new Item.Properties().setId(POLISHED_TUFF_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_TUFF_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_tuff_slab"));
    public static final Item POLISHED_TUFF_SLAB = registerItem(POLISHED_TUFF_SLAB_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_TUFF_SLAB, new Item.Properties().setId(POLISHED_TUFF_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_TUFF_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_tuff_bricks"));
    public static final Item POLISHED_TUFF_BRICKS = registerItem(POLISHED_TUFF_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_TUFF_BRICKS, new Item.Properties().setId(POLISHED_TUFF_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_TUFF_BRICK_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_tuff_brick_stairs"));
    public static final Item POLISHED_TUFF_BRICK_STAIRS = registerItem(POLISHED_TUFF_BRICK_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_TUFF_BRICK_STAIRS, new Item.Properties().setId(POLISHED_TUFF_BRICK_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_TUFF_BRICK_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_tuff_brick_slab"));
    public static final Item POLISHED_TUFF_BRICK_SLAB = registerItem(POLISHED_TUFF_BRICK_SLAB_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_TUFF_BRICK_SLAB, new Item.Properties().setId(POLISHED_TUFF_BRICK_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_TUFF_BRICK_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_tuff_brick_wall"));
    public static final Item POLISHED_TUFF_BRICK_WALL = registerItem(POLISHED_TUFF_BRICK_WALL_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_TUFF_BRICK_WALL, new Item.Properties().setId(POLISHED_TUFF_BRICK_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CRACKED_POLISHED_TUFF_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cracked_polished_tuff_bricks"));
    public static final Item CRACKED_POLISHED_TUFF_BRICKS = registerItem(CRACKED_POLISHED_TUFF_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.CRACKED_POLISHED_TUFF_BRICKS, new Item.Properties().setId(CRACKED_POLISHED_TUFF_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MIXED_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "mixed_bricks"));
    public static final Item MIXED_BRICKS = registerItem(MIXED_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.MIXED_BRICKS, new Item.Properties().setId(MIXED_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CHISELED_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "chiseled_bricks"));
    public static final Item CHISELED_BRICKS = registerItem(CHISELED_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.CHISELED_BRICKS, new Item.Properties().setId(CHISELED_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CRACKED_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cracked_bricks"));
    public static final Item CRACKED_BRICKS = registerItem(CRACKED_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.CRACKED_BRICKS, new Item.Properties().setId(CRACKED_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MOSSY_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "mossy_bricks"));
    public static final Item MOSSY_BRICKS = registerItem(MOSSY_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.MOSSY_BRICKS, new Item.Properties().setId(MOSSY_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MOSSY_BRICK_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "mossy_brick_stairs"));
    public static final Item MOSSY_BRICK_STAIRS = registerItem(MOSSY_BRICK_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.MOSSY_BRICK_STAIRS, new Item.Properties().setId(MOSSY_BRICK_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MOSSY_BRICK_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "mossy_brick_slab"));
    public static final Item MOSSY_BRICK_SLAB = registerItem(MOSSY_BRICK_SLAB_ITEM_KEY, new BlockItem(ModBlocks.MOSSY_BRICK_SLAB, new Item.Properties().setId(MOSSY_BRICK_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MOSSY_BRICK_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "mossy_brick_wall"));
    public static final Item MOSSY_BRICK_WALL = registerItem(MOSSY_BRICK_WALL_ITEM_KEY, new BlockItem(ModBlocks.MOSSY_BRICK_WALL, new Item.Properties().setId(MOSSY_BRICK_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> GRAVEL_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "gravel_bricks"));
    public static final Item GRAVEL_BRICKS = registerItem(GRAVEL_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.GRAVEL_BRICKS, new Item.Properties().setId(GRAVEL_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> GRAVEL_BRICK_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "gravel_brick_stairs"));
    public static final Item GRAVEL_BRICK_STAIRS = registerItem(GRAVEL_BRICK_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.GRAVEL_BRICK_STAIRS, new Item.Properties().setId(GRAVEL_BRICK_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> GRAVEL_BRICK_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "gravel_brick_slab"));
    public static final Item GRAVEL_BRICK_SLAB = registerItem(GRAVEL_BRICK_SLAB_ITEM_KEY, new BlockItem(ModBlocks.GRAVEL_BRICK_SLAB, new Item.Properties().setId(GRAVEL_BRICK_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> GRAVEL_BRICK_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "gravel_brick_wall"));
    public static final Item GRAVEL_BRICK_WALL = registerItem(GRAVEL_BRICK_WALL_ITEM_KEY, new BlockItem(ModBlocks.GRAVEL_BRICK_WALL, new Item.Properties().setId(GRAVEL_BRICK_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SMOOTH_STONE_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "smooth_stone_bricks"));
    public static final Item SMOOTH_STONE_BRICKS = registerItem(SMOOTH_STONE_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.SMOOTH_STONE_BRICKS, new Item.Properties().setId(SMOOTH_STONE_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SMOOTH_STONE_BRICK_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "smooth_stone_brick_stairs"));
    public static final Item SMOOTH_STONE_BRICK_STAIRS = registerItem(SMOOTH_STONE_BRICK_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.SMOOTH_STONE_BRICK_STAIRS, new Item.Properties().setId(SMOOTH_STONE_BRICK_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SMOOTH_STONE_BRICK_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "smooth_stone_brick_slab"));
    public static final Item SMOOTH_STONE_BRICK_SLAB = registerItem(SMOOTH_STONE_BRICK_SLAB_ITEM_KEY, new BlockItem(ModBlocks.SMOOTH_STONE_BRICK_SLAB, new Item.Properties().setId(SMOOTH_STONE_BRICK_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SMOOTH_STONE_BRICK_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "smooth_stone_brick_wall"));
    public static final Item SMOOTH_STONE_BRICK_WALL = registerItem(SMOOTH_STONE_BRICK_WALL_ITEM_KEY, new BlockItem(ModBlocks.SMOOTH_STONE_BRICK_WALL, new Item.Properties().setId(SMOOTH_STONE_BRICK_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> COBBLESTONE_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cobblestone_bricks"));
    public static final Item COBBLESTONE_BRICKS = registerItem(COBBLESTONE_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.COBBLESTONE_BRICKS, new Item.Properties().setId(COBBLESTONE_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> COBBLESTONE_BRICK_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cobblestone_brick_stairs"));
    public static final Item COBBLESTONE_BRICK_STAIRS = registerItem(COBBLESTONE_BRICK_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.COBBLESTONE_BRICK_STAIRS, new Item.Properties().setId(COBBLESTONE_BRICK_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> COBBLESTONE_BRICK_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cobblestone_brick_slab"));
    public static final Item COBBLESTONE_BRICK_SLAB = registerItem(COBBLESTONE_BRICK_SLAB_ITEM_KEY, new BlockItem(ModBlocks.COBBLESTONE_BRICK_SLAB, new Item.Properties().setId(COBBLESTONE_BRICK_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> COBBLESTONE_BRICK_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cobblestone_brick_wall"));
    public static final Item COBBLESTONE_BRICK_WALL = registerItem(COBBLESTONE_BRICK_WALL_ITEM_KEY, new BlockItem(ModBlocks.COBBLESTONE_BRICK_WALL, new Item.Properties().setId(COBBLESTONE_BRICK_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CRACKED_COBBLESTONE_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cracked_cobblestone_bricks"));
    public static final Item CRACKED_COBBLESTONE_BRICKS = registerItem(CRACKED_COBBLESTONE_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.CRACKED_COBBLESTONE_BRICKS, new Item.Properties().setId(CRACKED_COBBLESTONE_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MOSSY_COBBLESTONE_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "mossy_cobblestone_bricks"));
    public static final Item MOSSY_COBBLESTONE_BRICKS = registerItem(MOSSY_COBBLESTONE_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.MOSSY_COBBLESTONE_BRICKS, new Item.Properties().setId(MOSSY_COBBLESTONE_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MOSSY_COBBLESTONE_BRICK_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "mossy_cobblestone_brick_stairs"));
    public static final Item MOSSY_COBBLESTONE_BRICK_STAIRS = registerItem(MOSSY_COBBLESTONE_BRICK_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.MOSSY_COBBLESTONE_BRICK_STAIRS, new Item.Properties().setId(MOSSY_COBBLESTONE_BRICK_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MOSSY_COBBLESTONE_BRICK_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "mossy_cobblestone_brick_slab"));
    public static final Item MOSSY_COBBLESTONE_BRICK_SLAB = registerItem(MOSSY_COBBLESTONE_BRICK_SLAB_ITEM_KEY, new BlockItem(ModBlocks.MOSSY_COBBLESTONE_BRICK_SLAB, new Item.Properties().setId(MOSSY_COBBLESTONE_BRICK_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MOSSY_COBBLESTONE_BRICK_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "mossy_cobblestone_brick_wall"));
    public static final Item MOSSY_COBBLESTONE_BRICK_WALL = registerItem(MOSSY_COBBLESTONE_BRICK_WALL_ITEM_KEY, new BlockItem(ModBlocks.MOSSY_COBBLESTONE_BRICK_WALL, new Item.Properties().setId(MOSSY_COBBLESTONE_BRICK_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> TWISTING_POLISHED_BLACKSTONE_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "twisting_polished_blackstone_bricks"));
    public static final Item TWISTING_POLISHED_BLACKSTONE_BRICKS = registerItem(TWISTING_POLISHED_BLACKSTONE_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.TWISTING_POLISHED_BLACKSTONE_BRICKS, new Item.Properties().setId(TWISTING_POLISHED_BLACKSTONE_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> TWISTING_POLISHED_BLACKSTONE_BRICK_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "twisting_polished_blackstone_brick_stairs"));
    public static final Item TWISTING_POLISHED_BLACKSTONE_BRICK_STAIRS = registerItem(TWISTING_POLISHED_BLACKSTONE_BRICK_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.TWISTING_POLISHED_BLACKSTONE_BRICK_STAIRS, new Item.Properties().setId(TWISTING_POLISHED_BLACKSTONE_BRICK_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> TWISTING_POLISHED_BLACKSTONE_BRICK_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "twisting_polished_blackstone_brick_slab"));
    public static final Item TWISTING_POLISHED_BLACKSTONE_BRICK_SLAB = registerItem(TWISTING_POLISHED_BLACKSTONE_BRICK_SLAB_ITEM_KEY, new BlockItem(ModBlocks.TWISTING_POLISHED_BLACKSTONE_BRICK_SLAB, new Item.Properties().setId(TWISTING_POLISHED_BLACKSTONE_BRICK_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> TWISTING_POLISHED_BLACKSTONE_BRICK_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "twisting_polished_blackstone_brick_wall"));
    public static final Item TWISTING_POLISHED_BLACKSTONE_BRICK_WALL = registerItem(TWISTING_POLISHED_BLACKSTONE_BRICK_WALL_ITEM_KEY, new BlockItem(ModBlocks.TWISTING_POLISHED_BLACKSTONE_BRICK_WALL, new Item.Properties().setId(TWISTING_POLISHED_BLACKSTONE_BRICK_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WEEPING_POLISHED_BLACKSTONE_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "weeping_polished_blackstone_bricks"));
    public static final Item WEEPING_POLISHED_BLACKSTONE_BRICKS = registerItem(WEEPING_POLISHED_BLACKSTONE_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.WEEPING_POLISHED_BLACKSTONE_BRICKS, new Item.Properties().setId(WEEPING_POLISHED_BLACKSTONE_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WEEPING_POLISHED_BLACKSTONE_BRICK_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "weeping_polished_blackstone_brick_stairs"));
    public static final Item WEEPING_POLISHED_BLACKSTONE_BRICK_STAIRS = registerItem(WEEPING_POLISHED_BLACKSTONE_BRICK_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.WEEPING_POLISHED_BLACKSTONE_BRICK_STAIRS, new Item.Properties().setId(WEEPING_POLISHED_BLACKSTONE_BRICK_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WEEPING_POLISHED_BLACKSTONE_BRICK_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "weeping_polished_blackstone_brick_slab"));
    public static final Item WEEPING_POLISHED_BLACKSTONE_BRICK_SLAB = registerItem(WEEPING_POLISHED_BLACKSTONE_BRICK_SLAB_ITEM_KEY, new BlockItem(ModBlocks.WEEPING_POLISHED_BLACKSTONE_BRICK_SLAB, new Item.Properties().setId(WEEPING_POLISHED_BLACKSTONE_BRICK_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WEEPING_POLISHED_BLACKSTONE_BRICK_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "weeping_polished_blackstone_brick_wall"));
    public static final Item WEEPING_POLISHED_BLACKSTONE_BRICK_WALL = registerItem(WEEPING_POLISHED_BLACKSTONE_BRICK_WALL_ITEM_KEY, new BlockItem(ModBlocks.WEEPING_POLISHED_BLACKSTONE_BRICK_WALL, new Item.Properties().setId(WEEPING_POLISHED_BLACKSTONE_BRICK_WALL_ITEM_KEY).stacksTo(64)));

    // --- Twigs Phase 1: Lote F items ---
    public static final ResourceKey<Item> OAK_TABLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "oak_table"));
    public static final Item OAK_TABLE = registerItem(OAK_TABLE_ITEM_KEY, new BlockItem(ModBlocks.OAK_TABLE, new Item.Properties().setId(OAK_TABLE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SPRUCE_TABLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "spruce_table"));
    public static final Item SPRUCE_TABLE = registerItem(SPRUCE_TABLE_ITEM_KEY, new BlockItem(ModBlocks.SPRUCE_TABLE, new Item.Properties().setId(SPRUCE_TABLE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BIRCH_TABLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "birch_table"));
    public static final Item BIRCH_TABLE = registerItem(BIRCH_TABLE_ITEM_KEY, new BlockItem(ModBlocks.BIRCH_TABLE, new Item.Properties().setId(BIRCH_TABLE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> JUNGLE_TABLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "jungle_table"));
    public static final Item JUNGLE_TABLE = registerItem(JUNGLE_TABLE_ITEM_KEY, new BlockItem(ModBlocks.JUNGLE_TABLE, new Item.Properties().setId(JUNGLE_TABLE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> ACACIA_TABLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "acacia_table"));
    public static final Item ACACIA_TABLE = registerItem(ACACIA_TABLE_ITEM_KEY, new BlockItem(ModBlocks.ACACIA_TABLE, new Item.Properties().setId(ACACIA_TABLE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> DARK_OAK_TABLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "dark_oak_table"));
    public static final Item DARK_OAK_TABLE = registerItem(DARK_OAK_TABLE_ITEM_KEY, new BlockItem(ModBlocks.DARK_OAK_TABLE, new Item.Properties().setId(DARK_OAK_TABLE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MANGROVE_TABLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "mangrove_table"));
    public static final Item MANGROVE_TABLE = registerItem(MANGROVE_TABLE_ITEM_KEY, new BlockItem(ModBlocks.MANGROVE_TABLE, new Item.Properties().setId(MANGROVE_TABLE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CHERRY_TABLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cherry_table"));
    public static final Item CHERRY_TABLE = registerItem(CHERRY_TABLE_ITEM_KEY, new BlockItem(ModBlocks.CHERRY_TABLE, new Item.Properties().setId(CHERRY_TABLE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BAMBOO_TABLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "bamboo_table"));
    public static final Item BAMBOO_TABLE = registerItem(BAMBOO_TABLE_ITEM_KEY, new BlockItem(ModBlocks.BAMBOO_TABLE, new Item.Properties().setId(BAMBOO_TABLE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CRIMSON_TABLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crimson_table"));
    public static final Item CRIMSON_TABLE = registerItem(CRIMSON_TABLE_ITEM_KEY, new BlockItem(ModBlocks.CRIMSON_TABLE, new Item.Properties().setId(CRIMSON_TABLE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WARPED_TABLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "warped_table"));
    public static final Item WARPED_TABLE = registerItem(WARPED_TABLE_ITEM_KEY, new BlockItem(ModBlocks.WARPED_TABLE, new Item.Properties().setId(WARPED_TABLE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BAMBOO_THATCH_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "bamboo_thatch"));
    public static final Item BAMBOO_THATCH = registerItem(BAMBOO_THATCH_ITEM_KEY, new BlockItem(ModBlocks.BAMBOO_THATCH, new Item.Properties().setId(BAMBOO_THATCH_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BAMBOO_THATCH_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "bamboo_thatch_slab"));
    public static final Item BAMBOO_THATCH_SLAB = registerItem(BAMBOO_THATCH_SLAB_ITEM_KEY, new BlockItem(ModBlocks.BAMBOO_THATCH_SLAB, new Item.Properties().setId(BAMBOO_THATCH_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BAMBOO_MAT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "bamboo_mat"));
    public static final Item BAMBOO_MAT = registerItem(BAMBOO_MAT_ITEM_KEY, new BlockItem(ModBlocks.BAMBOO_MAT, new Item.Properties().setId(BAMBOO_MAT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> POLISHED_AMETHYST_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "polished_amethyst"));
    public static final Item POLISHED_AMETHYST = registerItem(POLISHED_AMETHYST_ITEM_KEY, new BlockItem(ModBlocks.POLISHED_AMETHYST, new Item.Properties().setId(POLISHED_AMETHYST_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CUT_AMETHYST_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cut_amethyst"));
    public static final Item CUT_AMETHYST = registerItem(CUT_AMETHYST_ITEM_KEY, new BlockItem(ModBlocks.CUT_AMETHYST, new Item.Properties().setId(CUT_AMETHYST_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CRIMSON_SHROOMLAMP_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crimson_shroomlamp"));
    public static final Item CRIMSON_SHROOMLAMP = registerItem(CRIMSON_SHROOMLAMP_ITEM_KEY, new BlockItem(ModBlocks.CRIMSON_SHROOMLAMP, new Item.Properties().setId(CRIMSON_SHROOMLAMP_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WARPED_SHROOMLAMP_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "warped_shroomlamp"));
    public static final Item WARPED_SHROOMLAMP = registerItem(WARPED_SHROOMLAMP_ITEM_KEY, new BlockItem(ModBlocks.WARPED_SHROOMLAMP, new Item.Properties().setId(WARPED_SHROOMLAMP_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> COMPACTED_DRIPSTONE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "compacted_dripstone"));
    public static final Item COMPACTED_DRIPSTONE = registerItem(COMPACTED_DRIPSTONE_ITEM_KEY, new BlockItem(ModBlocks.COMPACTED_DRIPSTONE, new Item.Properties().setId(COMPACTED_DRIPSTONE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> ROCKY_DIRT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rocky_dirt"));
    public static final Item ROCKY_DIRT = registerItem(ROCKY_DIRT_ITEM_KEY, new BlockItem(ModBlocks.ROCKY_DIRT, new Item.Properties().setId(ROCKY_DIRT_ITEM_KEY).stacksTo(64)));

    // --- Twigs Phase 1: Lote G1 items ---
    public static final ResourceKey<Item> SILT_BALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "silt_ball"));
    public static final Item SILT_BALL = registerItem(SILT_BALL_ITEM_KEY, new Item(new Item.Properties().setId(SILT_BALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SILT_BRICK_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "silt_brick"));
    public static final Item SILT_BRICK = registerItem(SILT_BRICK_ITEM_KEY, new Item(new Item.Properties().setId(SILT_BRICK_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "silt"));
    public static final Item SILT = registerItem(SILT_ITEM_KEY, new BlockItem(ModBlocks.SILT, new Item.Properties().setId(SILT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SILT_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "silt_bricks"));
    public static final Item SILT_BRICKS = registerItem(SILT_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.SILT_BRICKS, new Item.Properties().setId(SILT_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SILT_BRICK_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "silt_brick_stairs"));
    public static final Item SILT_BRICK_STAIRS = registerItem(SILT_BRICK_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.SILT_BRICK_STAIRS, new Item.Properties().setId(SILT_BRICK_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SILT_BRICK_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "silt_brick_slab"));
    public static final Item SILT_BRICK_SLAB = registerItem(SILT_BRICK_SLAB_ITEM_KEY, new BlockItem(ModBlocks.SILT_BRICK_SLAB, new Item.Properties().setId(SILT_BRICK_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SILT_BRICK_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "silt_brick_wall"));
    public static final Item SILT_BRICK_WALL = registerItem(SILT_BRICK_WALL_ITEM_KEY, new BlockItem(ModBlocks.SILT_BRICK_WALL, new Item.Properties().setId(SILT_BRICK_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MIXED_SILT_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "mixed_silt_bricks"));
    public static final Item MIXED_SILT_BRICKS = registerItem(MIXED_SILT_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.MIXED_SILT_BRICKS, new Item.Properties().setId(MIXED_SILT_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CHISELED_SILT_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "chiseled_silt_bricks"));
    public static final Item CHISELED_SILT_BRICKS = registerItem(CHISELED_SILT_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.CHISELED_SILT_BRICKS, new Item.Properties().setId(CHISELED_SILT_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CRACKED_SILT_BRICKS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cracked_silt_bricks"));
    public static final Item CRACKED_SILT_BRICKS = registerItem(CRACKED_SILT_BRICKS_ITEM_KEY, new BlockItem(ModBlocks.CRACKED_SILT_BRICKS, new Item.Properties().setId(CRACKED_SILT_BRICKS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> PACKED_SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "packed_silt"));
    public static final Item PACKED_SILT = registerItem(PACKED_SILT_ITEM_KEY, new BlockItem(ModBlocks.PACKED_SILT, new Item.Properties().setId(PACKED_SILT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WHITE_PACKED_SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "white_packed_silt"));
    public static final Item WHITE_PACKED_SILT = registerItem(WHITE_PACKED_SILT_ITEM_KEY, new BlockItem(ModBlocks.WHITE_PACKED_SILT, new Item.Properties().setId(WHITE_PACKED_SILT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> ORANGE_PACKED_SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "orange_packed_silt"));
    public static final Item ORANGE_PACKED_SILT = registerItem(ORANGE_PACKED_SILT_ITEM_KEY, new BlockItem(ModBlocks.ORANGE_PACKED_SILT, new Item.Properties().setId(ORANGE_PACKED_SILT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MAGENTA_PACKED_SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "magenta_packed_silt"));
    public static final Item MAGENTA_PACKED_SILT = registerItem(MAGENTA_PACKED_SILT_ITEM_KEY, new BlockItem(ModBlocks.MAGENTA_PACKED_SILT, new Item.Properties().setId(MAGENTA_PACKED_SILT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIGHT_BLUE_PACKED_SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "light_blue_packed_silt"));
    public static final Item LIGHT_BLUE_PACKED_SILT = registerItem(LIGHT_BLUE_PACKED_SILT_ITEM_KEY, new BlockItem(ModBlocks.LIGHT_BLUE_PACKED_SILT, new Item.Properties().setId(LIGHT_BLUE_PACKED_SILT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> YELLOW_PACKED_SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "yellow_packed_silt"));
    public static final Item YELLOW_PACKED_SILT = registerItem(YELLOW_PACKED_SILT_ITEM_KEY, new BlockItem(ModBlocks.YELLOW_PACKED_SILT, new Item.Properties().setId(YELLOW_PACKED_SILT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIME_PACKED_SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "lime_packed_silt"));
    public static final Item LIME_PACKED_SILT = registerItem(LIME_PACKED_SILT_ITEM_KEY, new BlockItem(ModBlocks.LIME_PACKED_SILT, new Item.Properties().setId(LIME_PACKED_SILT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> PINK_PACKED_SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "pink_packed_silt"));
    public static final Item PINK_PACKED_SILT = registerItem(PINK_PACKED_SILT_ITEM_KEY, new BlockItem(ModBlocks.PINK_PACKED_SILT, new Item.Properties().setId(PINK_PACKED_SILT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> GRAY_PACKED_SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "gray_packed_silt"));
    public static final Item GRAY_PACKED_SILT = registerItem(GRAY_PACKED_SILT_ITEM_KEY, new BlockItem(ModBlocks.GRAY_PACKED_SILT, new Item.Properties().setId(GRAY_PACKED_SILT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIGHT_GRAY_PACKED_SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "light_gray_packed_silt"));
    public static final Item LIGHT_GRAY_PACKED_SILT = registerItem(LIGHT_GRAY_PACKED_SILT_ITEM_KEY, new BlockItem(ModBlocks.LIGHT_GRAY_PACKED_SILT, new Item.Properties().setId(LIGHT_GRAY_PACKED_SILT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CYAN_PACKED_SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cyan_packed_silt"));
    public static final Item CYAN_PACKED_SILT = registerItem(CYAN_PACKED_SILT_ITEM_KEY, new BlockItem(ModBlocks.CYAN_PACKED_SILT, new Item.Properties().setId(CYAN_PACKED_SILT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> PURPLE_PACKED_SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "purple_packed_silt"));
    public static final Item PURPLE_PACKED_SILT = registerItem(PURPLE_PACKED_SILT_ITEM_KEY, new BlockItem(ModBlocks.PURPLE_PACKED_SILT, new Item.Properties().setId(PURPLE_PACKED_SILT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BLUE_PACKED_SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "blue_packed_silt"));
    public static final Item BLUE_PACKED_SILT = registerItem(BLUE_PACKED_SILT_ITEM_KEY, new BlockItem(ModBlocks.BLUE_PACKED_SILT, new Item.Properties().setId(BLUE_PACKED_SILT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BROWN_PACKED_SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "brown_packed_silt"));
    public static final Item BROWN_PACKED_SILT = registerItem(BROWN_PACKED_SILT_ITEM_KEY, new BlockItem(ModBlocks.BROWN_PACKED_SILT, new Item.Properties().setId(BROWN_PACKED_SILT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> GREEN_PACKED_SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "green_packed_silt"));
    public static final Item GREEN_PACKED_SILT = registerItem(GREEN_PACKED_SILT_ITEM_KEY, new BlockItem(ModBlocks.GREEN_PACKED_SILT, new Item.Properties().setId(GREEN_PACKED_SILT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> RED_PACKED_SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "red_packed_silt"));
    public static final Item RED_PACKED_SILT = registerItem(RED_PACKED_SILT_ITEM_KEY, new BlockItem(ModBlocks.RED_PACKED_SILT, new Item.Properties().setId(RED_PACKED_SILT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BLACK_PACKED_SILT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "black_packed_silt"));
    public static final Item BLACK_PACKED_SILT = registerItem(BLACK_PACKED_SILT_ITEM_KEY, new BlockItem(ModBlocks.BLACK_PACKED_SILT, new Item.Properties().setId(BLACK_PACKED_SILT_ITEM_KEY).stacksTo(64)));

    // --- Twigs Phase 1: Lote G2 items ---
    public static final ResourceKey<Item> SILT_SHINGLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "silt_shingles"));
    public static final Item SILT_SHINGLES = registerItem(SILT_SHINGLES_ITEM_KEY, new BlockItem(ModBlocks.SILT_SHINGLES, new Item.Properties().setId(SILT_SHINGLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SILT_SHINGLE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "silt_shingle_stairs"));
    public static final Item SILT_SHINGLE_STAIRS = registerItem(SILT_SHINGLE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.SILT_SHINGLE_STAIRS, new Item.Properties().setId(SILT_SHINGLE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SILT_SHINGLE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "silt_shingle_slab"));
    public static final Item SILT_SHINGLE_SLAB = registerItem(SILT_SHINGLE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.SILT_SHINGLE_SLAB, new Item.Properties().setId(SILT_SHINGLE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SILT_SHINGLE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "silt_shingle_wall"));
    public static final Item SILT_SHINGLE_WALL = registerItem(SILT_SHINGLE_WALL_ITEM_KEY, new BlockItem(ModBlocks.SILT_SHINGLE_WALL, new Item.Properties().setId(SILT_SHINGLE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WHITE_SILT_SHINGLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "white_silt_shingles"));
    public static final Item WHITE_SILT_SHINGLES = registerItem(WHITE_SILT_SHINGLES_ITEM_KEY, new BlockItem(ModBlocks.WHITE_SILT_SHINGLES, new Item.Properties().setId(WHITE_SILT_SHINGLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> ORANGE_SILT_SHINGLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "orange_silt_shingles"));
    public static final Item ORANGE_SILT_SHINGLES = registerItem(ORANGE_SILT_SHINGLES_ITEM_KEY, new BlockItem(ModBlocks.ORANGE_SILT_SHINGLES, new Item.Properties().setId(ORANGE_SILT_SHINGLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MAGENTA_SILT_SHINGLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "magenta_silt_shingles"));
    public static final Item MAGENTA_SILT_SHINGLES = registerItem(MAGENTA_SILT_SHINGLES_ITEM_KEY, new BlockItem(ModBlocks.MAGENTA_SILT_SHINGLES, new Item.Properties().setId(MAGENTA_SILT_SHINGLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIGHT_BLUE_SILT_SHINGLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "light_blue_silt_shingles"));
    public static final Item LIGHT_BLUE_SILT_SHINGLES = registerItem(LIGHT_BLUE_SILT_SHINGLES_ITEM_KEY, new BlockItem(ModBlocks.LIGHT_BLUE_SILT_SHINGLES, new Item.Properties().setId(LIGHT_BLUE_SILT_SHINGLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> YELLOW_SILT_SHINGLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "yellow_silt_shingles"));
    public static final Item YELLOW_SILT_SHINGLES = registerItem(YELLOW_SILT_SHINGLES_ITEM_KEY, new BlockItem(ModBlocks.YELLOW_SILT_SHINGLES, new Item.Properties().setId(YELLOW_SILT_SHINGLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIME_SILT_SHINGLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "lime_silt_shingles"));
    public static final Item LIME_SILT_SHINGLES = registerItem(LIME_SILT_SHINGLES_ITEM_KEY, new BlockItem(ModBlocks.LIME_SILT_SHINGLES, new Item.Properties().setId(LIME_SILT_SHINGLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> PINK_SILT_SHINGLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "pink_silt_shingles"));
    public static final Item PINK_SILT_SHINGLES = registerItem(PINK_SILT_SHINGLES_ITEM_KEY, new BlockItem(ModBlocks.PINK_SILT_SHINGLES, new Item.Properties().setId(PINK_SILT_SHINGLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> GRAY_SILT_SHINGLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "gray_silt_shingles"));
    public static final Item GRAY_SILT_SHINGLES = registerItem(GRAY_SILT_SHINGLES_ITEM_KEY, new BlockItem(ModBlocks.GRAY_SILT_SHINGLES, new Item.Properties().setId(GRAY_SILT_SHINGLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIGHT_GRAY_SILT_SHINGLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "light_gray_silt_shingles"));
    public static final Item LIGHT_GRAY_SILT_SHINGLES = registerItem(LIGHT_GRAY_SILT_SHINGLES_ITEM_KEY, new BlockItem(ModBlocks.LIGHT_GRAY_SILT_SHINGLES, new Item.Properties().setId(LIGHT_GRAY_SILT_SHINGLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CYAN_SILT_SHINGLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cyan_silt_shingles"));
    public static final Item CYAN_SILT_SHINGLES = registerItem(CYAN_SILT_SHINGLES_ITEM_KEY, new BlockItem(ModBlocks.CYAN_SILT_SHINGLES, new Item.Properties().setId(CYAN_SILT_SHINGLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> PURPLE_SILT_SHINGLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "purple_silt_shingles"));
    public static final Item PURPLE_SILT_SHINGLES = registerItem(PURPLE_SILT_SHINGLES_ITEM_KEY, new BlockItem(ModBlocks.PURPLE_SILT_SHINGLES, new Item.Properties().setId(PURPLE_SILT_SHINGLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BLUE_SILT_SHINGLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "blue_silt_shingles"));
    public static final Item BLUE_SILT_SHINGLES = registerItem(BLUE_SILT_SHINGLES_ITEM_KEY, new BlockItem(ModBlocks.BLUE_SILT_SHINGLES, new Item.Properties().setId(BLUE_SILT_SHINGLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BROWN_SILT_SHINGLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "brown_silt_shingles"));
    public static final Item BROWN_SILT_SHINGLES = registerItem(BROWN_SILT_SHINGLES_ITEM_KEY, new BlockItem(ModBlocks.BROWN_SILT_SHINGLES, new Item.Properties().setId(BROWN_SILT_SHINGLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> GREEN_SILT_SHINGLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "green_silt_shingles"));
    public static final Item GREEN_SILT_SHINGLES = registerItem(GREEN_SILT_SHINGLES_ITEM_KEY, new BlockItem(ModBlocks.GREEN_SILT_SHINGLES, new Item.Properties().setId(GREEN_SILT_SHINGLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> RED_SILT_SHINGLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "red_silt_shingles"));
    public static final Item RED_SILT_SHINGLES = registerItem(RED_SILT_SHINGLES_ITEM_KEY, new BlockItem(ModBlocks.RED_SILT_SHINGLES, new Item.Properties().setId(RED_SILT_SHINGLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BLACK_SILT_SHINGLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "black_silt_shingles"));
    public static final Item BLACK_SILT_SHINGLES = registerItem(BLACK_SILT_SHINGLES_ITEM_KEY, new BlockItem(ModBlocks.BLACK_SILT_SHINGLES, new Item.Properties().setId(BLACK_SILT_SHINGLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WHITE_SILT_SHINGLE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "white_silt_shingle_stairs"));
    public static final Item WHITE_SILT_SHINGLE_STAIRS = registerItem(WHITE_SILT_SHINGLE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.WHITE_SILT_SHINGLE_STAIRS, new Item.Properties().setId(WHITE_SILT_SHINGLE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> ORANGE_SILT_SHINGLE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "orange_silt_shingle_stairs"));
    public static final Item ORANGE_SILT_SHINGLE_STAIRS = registerItem(ORANGE_SILT_SHINGLE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.ORANGE_SILT_SHINGLE_STAIRS, new Item.Properties().setId(ORANGE_SILT_SHINGLE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MAGENTA_SILT_SHINGLE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "magenta_silt_shingle_stairs"));
    public static final Item MAGENTA_SILT_SHINGLE_STAIRS = registerItem(MAGENTA_SILT_SHINGLE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.MAGENTA_SILT_SHINGLE_STAIRS, new Item.Properties().setId(MAGENTA_SILT_SHINGLE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIGHT_BLUE_SILT_SHINGLE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "light_blue_silt_shingle_stairs"));
    public static final Item LIGHT_BLUE_SILT_SHINGLE_STAIRS = registerItem(LIGHT_BLUE_SILT_SHINGLE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.LIGHT_BLUE_SILT_SHINGLE_STAIRS, new Item.Properties().setId(LIGHT_BLUE_SILT_SHINGLE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> YELLOW_SILT_SHINGLE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "yellow_silt_shingle_stairs"));
    public static final Item YELLOW_SILT_SHINGLE_STAIRS = registerItem(YELLOW_SILT_SHINGLE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.YELLOW_SILT_SHINGLE_STAIRS, new Item.Properties().setId(YELLOW_SILT_SHINGLE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIME_SILT_SHINGLE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "lime_silt_shingle_stairs"));
    public static final Item LIME_SILT_SHINGLE_STAIRS = registerItem(LIME_SILT_SHINGLE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.LIME_SILT_SHINGLE_STAIRS, new Item.Properties().setId(LIME_SILT_SHINGLE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> PINK_SILT_SHINGLE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "pink_silt_shingle_stairs"));
    public static final Item PINK_SILT_SHINGLE_STAIRS = registerItem(PINK_SILT_SHINGLE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.PINK_SILT_SHINGLE_STAIRS, new Item.Properties().setId(PINK_SILT_SHINGLE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> GRAY_SILT_SHINGLE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "gray_silt_shingle_stairs"));
    public static final Item GRAY_SILT_SHINGLE_STAIRS = registerItem(GRAY_SILT_SHINGLE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.GRAY_SILT_SHINGLE_STAIRS, new Item.Properties().setId(GRAY_SILT_SHINGLE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIGHT_GRAY_SILT_SHINGLE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "light_gray_silt_shingle_stairs"));
    public static final Item LIGHT_GRAY_SILT_SHINGLE_STAIRS = registerItem(LIGHT_GRAY_SILT_SHINGLE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.LIGHT_GRAY_SILT_SHINGLE_STAIRS, new Item.Properties().setId(LIGHT_GRAY_SILT_SHINGLE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CYAN_SILT_SHINGLE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cyan_silt_shingle_stairs"));
    public static final Item CYAN_SILT_SHINGLE_STAIRS = registerItem(CYAN_SILT_SHINGLE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.CYAN_SILT_SHINGLE_STAIRS, new Item.Properties().setId(CYAN_SILT_SHINGLE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> PURPLE_SILT_SHINGLE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "purple_silt_shingle_stairs"));
    public static final Item PURPLE_SILT_SHINGLE_STAIRS = registerItem(PURPLE_SILT_SHINGLE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.PURPLE_SILT_SHINGLE_STAIRS, new Item.Properties().setId(PURPLE_SILT_SHINGLE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BLUE_SILT_SHINGLE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "blue_silt_shingle_stairs"));
    public static final Item BLUE_SILT_SHINGLE_STAIRS = registerItem(BLUE_SILT_SHINGLE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.BLUE_SILT_SHINGLE_STAIRS, new Item.Properties().setId(BLUE_SILT_SHINGLE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BROWN_SILT_SHINGLE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "brown_silt_shingle_stairs"));
    public static final Item BROWN_SILT_SHINGLE_STAIRS = registerItem(BROWN_SILT_SHINGLE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.BROWN_SILT_SHINGLE_STAIRS, new Item.Properties().setId(BROWN_SILT_SHINGLE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> GREEN_SILT_SHINGLE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "green_silt_shingle_stairs"));
    public static final Item GREEN_SILT_SHINGLE_STAIRS = registerItem(GREEN_SILT_SHINGLE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.GREEN_SILT_SHINGLE_STAIRS, new Item.Properties().setId(GREEN_SILT_SHINGLE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> RED_SILT_SHINGLE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "red_silt_shingle_stairs"));
    public static final Item RED_SILT_SHINGLE_STAIRS = registerItem(RED_SILT_SHINGLE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.RED_SILT_SHINGLE_STAIRS, new Item.Properties().setId(RED_SILT_SHINGLE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BLACK_SILT_SHINGLE_STAIRS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "black_silt_shingle_stairs"));
    public static final Item BLACK_SILT_SHINGLE_STAIRS = registerItem(BLACK_SILT_SHINGLE_STAIRS_ITEM_KEY, new BlockItem(ModBlocks.BLACK_SILT_SHINGLE_STAIRS, new Item.Properties().setId(BLACK_SILT_SHINGLE_STAIRS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WHITE_SILT_SHINGLE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "white_silt_shingle_slab"));
    public static final Item WHITE_SILT_SHINGLE_SLAB = registerItem(WHITE_SILT_SHINGLE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.WHITE_SILT_SHINGLE_SLAB, new Item.Properties().setId(WHITE_SILT_SHINGLE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> ORANGE_SILT_SHINGLE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "orange_silt_shingle_slab"));
    public static final Item ORANGE_SILT_SHINGLE_SLAB = registerItem(ORANGE_SILT_SHINGLE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.ORANGE_SILT_SHINGLE_SLAB, new Item.Properties().setId(ORANGE_SILT_SHINGLE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MAGENTA_SILT_SHINGLE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "magenta_silt_shingle_slab"));
    public static final Item MAGENTA_SILT_SHINGLE_SLAB = registerItem(MAGENTA_SILT_SHINGLE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.MAGENTA_SILT_SHINGLE_SLAB, new Item.Properties().setId(MAGENTA_SILT_SHINGLE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIGHT_BLUE_SILT_SHINGLE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "light_blue_silt_shingle_slab"));
    public static final Item LIGHT_BLUE_SILT_SHINGLE_SLAB = registerItem(LIGHT_BLUE_SILT_SHINGLE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.LIGHT_BLUE_SILT_SHINGLE_SLAB, new Item.Properties().setId(LIGHT_BLUE_SILT_SHINGLE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> YELLOW_SILT_SHINGLE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "yellow_silt_shingle_slab"));
    public static final Item YELLOW_SILT_SHINGLE_SLAB = registerItem(YELLOW_SILT_SHINGLE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.YELLOW_SILT_SHINGLE_SLAB, new Item.Properties().setId(YELLOW_SILT_SHINGLE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIME_SILT_SHINGLE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "lime_silt_shingle_slab"));
    public static final Item LIME_SILT_SHINGLE_SLAB = registerItem(LIME_SILT_SHINGLE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.LIME_SILT_SHINGLE_SLAB, new Item.Properties().setId(LIME_SILT_SHINGLE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> PINK_SILT_SHINGLE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "pink_silt_shingle_slab"));
    public static final Item PINK_SILT_SHINGLE_SLAB = registerItem(PINK_SILT_SHINGLE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.PINK_SILT_SHINGLE_SLAB, new Item.Properties().setId(PINK_SILT_SHINGLE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> GRAY_SILT_SHINGLE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "gray_silt_shingle_slab"));
    public static final Item GRAY_SILT_SHINGLE_SLAB = registerItem(GRAY_SILT_SHINGLE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.GRAY_SILT_SHINGLE_SLAB, new Item.Properties().setId(GRAY_SILT_SHINGLE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIGHT_GRAY_SILT_SHINGLE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "light_gray_silt_shingle_slab"));
    public static final Item LIGHT_GRAY_SILT_SHINGLE_SLAB = registerItem(LIGHT_GRAY_SILT_SHINGLE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.LIGHT_GRAY_SILT_SHINGLE_SLAB, new Item.Properties().setId(LIGHT_GRAY_SILT_SHINGLE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CYAN_SILT_SHINGLE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cyan_silt_shingle_slab"));
    public static final Item CYAN_SILT_SHINGLE_SLAB = registerItem(CYAN_SILT_SHINGLE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.CYAN_SILT_SHINGLE_SLAB, new Item.Properties().setId(CYAN_SILT_SHINGLE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> PURPLE_SILT_SHINGLE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "purple_silt_shingle_slab"));
    public static final Item PURPLE_SILT_SHINGLE_SLAB = registerItem(PURPLE_SILT_SHINGLE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.PURPLE_SILT_SHINGLE_SLAB, new Item.Properties().setId(PURPLE_SILT_SHINGLE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BLUE_SILT_SHINGLE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "blue_silt_shingle_slab"));
    public static final Item BLUE_SILT_SHINGLE_SLAB = registerItem(BLUE_SILT_SHINGLE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.BLUE_SILT_SHINGLE_SLAB, new Item.Properties().setId(BLUE_SILT_SHINGLE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BROWN_SILT_SHINGLE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "brown_silt_shingle_slab"));
    public static final Item BROWN_SILT_SHINGLE_SLAB = registerItem(BROWN_SILT_SHINGLE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.BROWN_SILT_SHINGLE_SLAB, new Item.Properties().setId(BROWN_SILT_SHINGLE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> GREEN_SILT_SHINGLE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "green_silt_shingle_slab"));
    public static final Item GREEN_SILT_SHINGLE_SLAB = registerItem(GREEN_SILT_SHINGLE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.GREEN_SILT_SHINGLE_SLAB, new Item.Properties().setId(GREEN_SILT_SHINGLE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> RED_SILT_SHINGLE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "red_silt_shingle_slab"));
    public static final Item RED_SILT_SHINGLE_SLAB = registerItem(RED_SILT_SHINGLE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.RED_SILT_SHINGLE_SLAB, new Item.Properties().setId(RED_SILT_SHINGLE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BLACK_SILT_SHINGLE_SLAB_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "black_silt_shingle_slab"));
    public static final Item BLACK_SILT_SHINGLE_SLAB = registerItem(BLACK_SILT_SHINGLE_SLAB_ITEM_KEY, new BlockItem(ModBlocks.BLACK_SILT_SHINGLE_SLAB, new Item.Properties().setId(BLACK_SILT_SHINGLE_SLAB_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WHITE_SILT_SHINGLE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "white_silt_shingle_wall"));
    public static final Item WHITE_SILT_SHINGLE_WALL = registerItem(WHITE_SILT_SHINGLE_WALL_ITEM_KEY, new BlockItem(ModBlocks.WHITE_SILT_SHINGLE_WALL, new Item.Properties().setId(WHITE_SILT_SHINGLE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> ORANGE_SILT_SHINGLE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "orange_silt_shingle_wall"));
    public static final Item ORANGE_SILT_SHINGLE_WALL = registerItem(ORANGE_SILT_SHINGLE_WALL_ITEM_KEY, new BlockItem(ModBlocks.ORANGE_SILT_SHINGLE_WALL, new Item.Properties().setId(ORANGE_SILT_SHINGLE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MAGENTA_SILT_SHINGLE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "magenta_silt_shingle_wall"));
    public static final Item MAGENTA_SILT_SHINGLE_WALL = registerItem(MAGENTA_SILT_SHINGLE_WALL_ITEM_KEY, new BlockItem(ModBlocks.MAGENTA_SILT_SHINGLE_WALL, new Item.Properties().setId(MAGENTA_SILT_SHINGLE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIGHT_BLUE_SILT_SHINGLE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "light_blue_silt_shingle_wall"));
    public static final Item LIGHT_BLUE_SILT_SHINGLE_WALL = registerItem(LIGHT_BLUE_SILT_SHINGLE_WALL_ITEM_KEY, new BlockItem(ModBlocks.LIGHT_BLUE_SILT_SHINGLE_WALL, new Item.Properties().setId(LIGHT_BLUE_SILT_SHINGLE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> YELLOW_SILT_SHINGLE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "yellow_silt_shingle_wall"));
    public static final Item YELLOW_SILT_SHINGLE_WALL = registerItem(YELLOW_SILT_SHINGLE_WALL_ITEM_KEY, new BlockItem(ModBlocks.YELLOW_SILT_SHINGLE_WALL, new Item.Properties().setId(YELLOW_SILT_SHINGLE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIME_SILT_SHINGLE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "lime_silt_shingle_wall"));
    public static final Item LIME_SILT_SHINGLE_WALL = registerItem(LIME_SILT_SHINGLE_WALL_ITEM_KEY, new BlockItem(ModBlocks.LIME_SILT_SHINGLE_WALL, new Item.Properties().setId(LIME_SILT_SHINGLE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> PINK_SILT_SHINGLE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "pink_silt_shingle_wall"));
    public static final Item PINK_SILT_SHINGLE_WALL = registerItem(PINK_SILT_SHINGLE_WALL_ITEM_KEY, new BlockItem(ModBlocks.PINK_SILT_SHINGLE_WALL, new Item.Properties().setId(PINK_SILT_SHINGLE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> GRAY_SILT_SHINGLE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "gray_silt_shingle_wall"));
    public static final Item GRAY_SILT_SHINGLE_WALL = registerItem(GRAY_SILT_SHINGLE_WALL_ITEM_KEY, new BlockItem(ModBlocks.GRAY_SILT_SHINGLE_WALL, new Item.Properties().setId(GRAY_SILT_SHINGLE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIGHT_GRAY_SILT_SHINGLE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "light_gray_silt_shingle_wall"));
    public static final Item LIGHT_GRAY_SILT_SHINGLE_WALL = registerItem(LIGHT_GRAY_SILT_SHINGLE_WALL_ITEM_KEY, new BlockItem(ModBlocks.LIGHT_GRAY_SILT_SHINGLE_WALL, new Item.Properties().setId(LIGHT_GRAY_SILT_SHINGLE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CYAN_SILT_SHINGLE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cyan_silt_shingle_wall"));
    public static final Item CYAN_SILT_SHINGLE_WALL = registerItem(CYAN_SILT_SHINGLE_WALL_ITEM_KEY, new BlockItem(ModBlocks.CYAN_SILT_SHINGLE_WALL, new Item.Properties().setId(CYAN_SILT_SHINGLE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> PURPLE_SILT_SHINGLE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "purple_silt_shingle_wall"));
    public static final Item PURPLE_SILT_SHINGLE_WALL = registerItem(PURPLE_SILT_SHINGLE_WALL_ITEM_KEY, new BlockItem(ModBlocks.PURPLE_SILT_SHINGLE_WALL, new Item.Properties().setId(PURPLE_SILT_SHINGLE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BLUE_SILT_SHINGLE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "blue_silt_shingle_wall"));
    public static final Item BLUE_SILT_SHINGLE_WALL = registerItem(BLUE_SILT_SHINGLE_WALL_ITEM_KEY, new BlockItem(ModBlocks.BLUE_SILT_SHINGLE_WALL, new Item.Properties().setId(BLUE_SILT_SHINGLE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BROWN_SILT_SHINGLE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "brown_silt_shingle_wall"));
    public static final Item BROWN_SILT_SHINGLE_WALL = registerItem(BROWN_SILT_SHINGLE_WALL_ITEM_KEY, new BlockItem(ModBlocks.BROWN_SILT_SHINGLE_WALL, new Item.Properties().setId(BROWN_SILT_SHINGLE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> GREEN_SILT_SHINGLE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "green_silt_shingle_wall"));
    public static final Item GREEN_SILT_SHINGLE_WALL = registerItem(GREEN_SILT_SHINGLE_WALL_ITEM_KEY, new BlockItem(ModBlocks.GREEN_SILT_SHINGLE_WALL, new Item.Properties().setId(GREEN_SILT_SHINGLE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> RED_SILT_SHINGLE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "red_silt_shingle_wall"));
    public static final Item RED_SILT_SHINGLE_WALL = registerItem(RED_SILT_SHINGLE_WALL_ITEM_KEY, new BlockItem(ModBlocks.RED_SILT_SHINGLE_WALL, new Item.Properties().setId(RED_SILT_SHINGLE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BLACK_SILT_SHINGLE_WALL_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "black_silt_shingle_wall"));
    public static final Item BLACK_SILT_SHINGLE_WALL = registerItem(BLACK_SILT_SHINGLE_WALL_ITEM_KEY, new BlockItem(ModBlocks.BLACK_SILT_SHINGLE_WALL, new Item.Properties().setId(BLACK_SILT_SHINGLE_WALL_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SILT_POT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "silt_pot"));
    public static final Item SILT_POT = registerItem(SILT_POT_ITEM_KEY, new BlockItem(ModBlocks.SILT_POT, new Item.Properties().setId(SILT_POT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WHITE_SILT_POT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "white_silt_pot"));
    public static final Item WHITE_SILT_POT = registerItem(WHITE_SILT_POT_ITEM_KEY, new BlockItem(ModBlocks.WHITE_SILT_POT, new Item.Properties().setId(WHITE_SILT_POT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> ORANGE_SILT_POT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "orange_silt_pot"));
    public static final Item ORANGE_SILT_POT = registerItem(ORANGE_SILT_POT_ITEM_KEY, new BlockItem(ModBlocks.ORANGE_SILT_POT, new Item.Properties().setId(ORANGE_SILT_POT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MAGENTA_SILT_POT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "magenta_silt_pot"));
    public static final Item MAGENTA_SILT_POT = registerItem(MAGENTA_SILT_POT_ITEM_KEY, new BlockItem(ModBlocks.MAGENTA_SILT_POT, new Item.Properties().setId(MAGENTA_SILT_POT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIGHT_BLUE_SILT_POT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "light_blue_silt_pot"));
    public static final Item LIGHT_BLUE_SILT_POT = registerItem(LIGHT_BLUE_SILT_POT_ITEM_KEY, new BlockItem(ModBlocks.LIGHT_BLUE_SILT_POT, new Item.Properties().setId(LIGHT_BLUE_SILT_POT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> YELLOW_SILT_POT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "yellow_silt_pot"));
    public static final Item YELLOW_SILT_POT = registerItem(YELLOW_SILT_POT_ITEM_KEY, new BlockItem(ModBlocks.YELLOW_SILT_POT, new Item.Properties().setId(YELLOW_SILT_POT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIME_SILT_POT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "lime_silt_pot"));
    public static final Item LIME_SILT_POT = registerItem(LIME_SILT_POT_ITEM_KEY, new BlockItem(ModBlocks.LIME_SILT_POT, new Item.Properties().setId(LIME_SILT_POT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> PINK_SILT_POT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "pink_silt_pot"));
    public static final Item PINK_SILT_POT = registerItem(PINK_SILT_POT_ITEM_KEY, new BlockItem(ModBlocks.PINK_SILT_POT, new Item.Properties().setId(PINK_SILT_POT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> GRAY_SILT_POT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "gray_silt_pot"));
    public static final Item GRAY_SILT_POT = registerItem(GRAY_SILT_POT_ITEM_KEY, new BlockItem(ModBlocks.GRAY_SILT_POT, new Item.Properties().setId(GRAY_SILT_POT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LIGHT_GRAY_SILT_POT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "light_gray_silt_pot"));
    public static final Item LIGHT_GRAY_SILT_POT = registerItem(LIGHT_GRAY_SILT_POT_ITEM_KEY, new BlockItem(ModBlocks.LIGHT_GRAY_SILT_POT, new Item.Properties().setId(LIGHT_GRAY_SILT_POT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CYAN_SILT_POT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cyan_silt_pot"));
    public static final Item CYAN_SILT_POT = registerItem(CYAN_SILT_POT_ITEM_KEY, new BlockItem(ModBlocks.CYAN_SILT_POT, new Item.Properties().setId(CYAN_SILT_POT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> PURPLE_SILT_POT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "purple_silt_pot"));
    public static final Item PURPLE_SILT_POT = registerItem(PURPLE_SILT_POT_ITEM_KEY, new BlockItem(ModBlocks.PURPLE_SILT_POT, new Item.Properties().setId(PURPLE_SILT_POT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BLUE_SILT_POT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "blue_silt_pot"));
    public static final Item BLUE_SILT_POT = registerItem(BLUE_SILT_POT_ITEM_KEY, new BlockItem(ModBlocks.BLUE_SILT_POT, new Item.Properties().setId(BLUE_SILT_POT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BROWN_SILT_POT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "brown_silt_pot"));
    public static final Item BROWN_SILT_POT = registerItem(BROWN_SILT_POT_ITEM_KEY, new BlockItem(ModBlocks.BROWN_SILT_POT, new Item.Properties().setId(BROWN_SILT_POT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> GREEN_SILT_POT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "green_silt_pot"));
    public static final Item GREEN_SILT_POT = registerItem(GREEN_SILT_POT_ITEM_KEY, new BlockItem(ModBlocks.GREEN_SILT_POT, new Item.Properties().setId(GREEN_SILT_POT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> RED_SILT_POT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "red_silt_pot"));
    public static final Item RED_SILT_POT = registerItem(RED_SILT_POT_ITEM_KEY, new BlockItem(ModBlocks.RED_SILT_POT, new Item.Properties().setId(RED_SILT_POT_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BLACK_SILT_POT_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "black_silt_pot"));
    public static final Item BLACK_SILT_POT = registerItem(BLACK_SILT_POT_ITEM_KEY, new BlockItem(ModBlocks.BLACK_SILT_POT, new Item.Properties().setId(BLACK_SILT_POT_ITEM_KEY).stacksTo(64)));

    public static final ResourceKey<Item> IGUANO_SPEAR_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "iguano_spear"));
    public static final Item IGUANO_SPEAR = registerItem(IGUANO_SPEAR_KEY, new Item(new Item.Properties().setId(IGUANO_SPEAR_KEY).stacksTo(1)));

    // --- Deco Phase 1 ---
    public static final ResourceKey<Item> ADVENTURERS_BELONGINGS_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "adventurers_belongings"));
    public static final Item ADVENTURERS_BELONGINGS_ITEM = registerItem(ADVENTURERS_BELONGINGS_ITEM_KEY, new BlockItem(ModBlocks.ADVENTURERS_BELONGINGS, new Item.Properties().setId(ADVENTURERS_BELONGINGS_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> APPLE_SACK_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "apple_sack"));
    public static final Item APPLE_SACK_ITEM = registerItem(APPLE_SACK_ITEM_KEY, new BlockItem(ModBlocks.APPLE_SACK, new Item.Properties().setId(APPLE_SACK_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BOARD_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "board"));
    public static final Item BOARD_ITEM = registerItem(BOARD_ITEM_KEY, new BlockItem(ModBlocks.BOARD, new Item.Properties().setId(BOARD_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BOTTLES_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "bottles"));
    public static final Item BOTTLES_ITEM = registerItem(BOTTLES_ITEM_KEY, new BlockItem(ModBlocks.BOTTLES, new Item.Properties().setId(BOTTLES_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CRATE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crate"));
    public static final Item CRATE_ITEM = registerItem(CRATE_ITEM_KEY, new BlockItem(ModBlocks.CRATE, new Item.Properties().setId(CRATE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CRATE_1_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crate_1"));
    public static final Item CRATE_1_ITEM = registerItem(CRATE_1_ITEM_KEY, new BlockItem(ModBlocks.CRATE_1, new Item.Properties().setId(CRATE_1_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CRATE_2_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crate_2"));
    public static final Item CRATE_2_ITEM = registerItem(CRATE_2_ITEM_KEY, new BlockItem(ModBlocks.CRATE_2, new Item.Properties().setId(CRATE_2_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> DOUBLE_PALLET_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "double_pallet"));
    public static final Item DOUBLE_PALLET_ITEM = registerItem(DOUBLE_PALLET_ITEM_KEY, new BlockItem(ModBlocks.DOUBLE_PALLET, new Item.Properties().setId(DOUBLE_PALLET_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> FANCY_CHAIR_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "fancy_chair"));
    public static final Item FANCY_CHAIR_ITEM = registerItem(FANCY_CHAIR_ITEM_KEY, new BlockItem(ModBlocks.FANCY_CHAIR, new Item.Properties().setId(FANCY_CHAIR_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> FANCY_TABLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "fancy_table"));
    public static final Item FANCY_TABLE_ITEM = registerItem(FANCY_TABLE_ITEM_KEY, new BlockItem(ModBlocks.FANCY_TABLE, new Item.Properties().setId(FANCY_TABLE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> OPEN_SACK_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "open_sack"));
    public static final Item OPEN_SACK_ITEM = registerItem(OPEN_SACK_ITEM_KEY, new BlockItem(ModBlocks.OPEN_SACK, new Item.Properties().setId(OPEN_SACK_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SACK_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "sack"));
    public static final Item SACK_ITEM = registerItem(SACK_ITEM_KEY, new BlockItem(ModBlocks.SACK, new Item.Properties().setId(SACK_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WINE_BOTTLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "wine_bottle"));
    public static final Item WINE_BOTTLE_ITEM = registerItem(WINE_BOTTLE_ITEM_KEY, new BlockItem(ModBlocks.WINE_BOTTLE, new Item.Properties().setId(WINE_BOTTLE_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> WOODEN_BENCH_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "wooden_bench"));
    public static final Item WOODEN_BENCH_ITEM = registerItem(WOODEN_BENCH_ITEM_KEY, new BlockItem(ModBlocks.WOODEN_BENCH, new Item.Properties().setId(WOODEN_BENCH_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> LAMPPOST_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "lamppost"));
    public static final Item LAMPPOST_ITEM = registerItem(LAMPPOST_ITEM_KEY, new BlockItem(ModBlocks.LAMPPOST, new Item.Properties().setId(LAMPPOST_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BANNER_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "banner"));
    public static final Item BANNER_ITEM = registerItem(BANNER_ITEM_KEY, new BlockItem(ModBlocks.BANNER, new Item.Properties().setId(BANNER_ITEM_KEY).stacksTo(64)));


    // --- Beams ---
    public static final ResourceKey<Item> ACACIA_BEAM_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "acacia_beam"));
    public static final Item ACACIA_BEAM_ITEM = registerItem(ACACIA_BEAM_ITEM_KEY, new BlockItem(ModBlocks.ACACIA_BEAM, new Item.Properties().setId(ACACIA_BEAM_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> BIRCH_BEAM_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "birch_beam"));
    public static final Item BIRCH_BEAM_ITEM = registerItem(BIRCH_BEAM_ITEM_KEY, new BlockItem(ModBlocks.BIRCH_BEAM, new Item.Properties().setId(BIRCH_BEAM_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> CHERRY_BEAM_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cherry_beam"));
    public static final Item CHERRY_BEAM_ITEM = registerItem(CHERRY_BEAM_ITEM_KEY, new BlockItem(ModBlocks.CHERRY_BEAM, new Item.Properties().setId(CHERRY_BEAM_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> DARK_OAK_BEAM_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "dark_oak_beam"));
    public static final Item DARK_OAK_BEAM_ITEM = registerItem(DARK_OAK_BEAM_ITEM_KEY, new BlockItem(ModBlocks.DARK_OAK_BEAM, new Item.Properties().setId(DARK_OAK_BEAM_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> JUNGLE_BEAM_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "jungle_beam"));
    public static final Item JUNGLE_BEAM_ITEM = registerItem(JUNGLE_BEAM_ITEM_KEY, new BlockItem(ModBlocks.JUNGLE_BEAM, new Item.Properties().setId(JUNGLE_BEAM_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> MANGROVE_BEAM_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "mangrove_beam"));
    public static final Item MANGROVE_BEAM_ITEM = registerItem(MANGROVE_BEAM_ITEM_KEY, new BlockItem(ModBlocks.MANGROVE_BEAM, new Item.Properties().setId(MANGROVE_BEAM_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> OAK_BEAM_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "oak_beam"));
    public static final Item OAK_BEAM_ITEM = registerItem(OAK_BEAM_ITEM_KEY, new BlockItem(ModBlocks.OAK_BEAM, new Item.Properties().setId(OAK_BEAM_ITEM_KEY).stacksTo(64)));
    public static final ResourceKey<Item> SPRUCE_BEAM_ITEM_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "spruce_beam"));
    public static final Item SPRUCE_BEAM_ITEM = registerItem(SPRUCE_BEAM_ITEM_KEY, new BlockItem(ModBlocks.SPRUCE_BEAM, new Item.Properties().setId(SPRUCE_BEAM_ITEM_KEY).stacksTo(64)));

    public static void init() {
        RpgItems.init();
        RpgPerfection.LOGGER.info("ModItems inicializado: platos preparados y banquetes registrados.");
    }
    public static final ResourceKey<Item> ACACIA_CARVED_PLANKS_KEY = itemKey("acacia_carved_planks");
    public static final Item ACACIA_CARVED_PLANKS = registerItem(ACACIA_CARVED_PLANKS_KEY, new BlockItem(ModBlocks.ACACIA_CARVED_PLANKS, new Item.Properties().setId(ACACIA_CARVED_PLANKS_KEY)));

    public static final ResourceKey<Item> BAOBAB_CARVED_PLANKS_KEY = itemKey("baobab_carved_planks");
    public static final Item BAOBAB_CARVED_PLANKS = registerItem(BAOBAB_CARVED_PLANKS_KEY, new BlockItem(ModBlocks.BAOBAB_CARVED_PLANKS, new Item.Properties().setId(BAOBAB_CARVED_PLANKS_KEY)));

    public static final ResourceKey<Item> BIRCH_CARVED_PLANKS_KEY = itemKey("birch_carved_planks");
    public static final Item BIRCH_CARVED_PLANKS = registerItem(BIRCH_CARVED_PLANKS_KEY, new BlockItem(ModBlocks.BIRCH_CARVED_PLANKS, new Item.Properties().setId(BIRCH_CARVED_PLANKS_KEY)));

    public static final ResourceKey<Item> CHERRY_CARVED_PLANKS_KEY = itemKey("cherry_carved_planks");
    public static final Item CHERRY_CARVED_PLANKS = registerItem(CHERRY_CARVED_PLANKS_KEY, new BlockItem(ModBlocks.CHERRY_CARVED_PLANKS, new Item.Properties().setId(CHERRY_CARVED_PLANKS_KEY)));

    public static final ResourceKey<Item> CRIMSON_CARVED_PLANKS_KEY = itemKey("crimson_carved_planks");
    public static final Item CRIMSON_CARVED_PLANKS = registerItem(CRIMSON_CARVED_PLANKS_KEY, new BlockItem(ModBlocks.CRIMSON_CARVED_PLANKS, new Item.Properties().setId(CRIMSON_CARVED_PLANKS_KEY)));

    public static final ResourceKey<Item> DARK_OAK_CARVED_PLANKS_KEY = itemKey("dark_oak_carved_planks");
    public static final Item DARK_OAK_CARVED_PLANKS = registerItem(DARK_OAK_CARVED_PLANKS_KEY, new BlockItem(ModBlocks.DARK_OAK_CARVED_PLANKS, new Item.Properties().setId(DARK_OAK_CARVED_PLANKS_KEY)));

    public static final ResourceKey<Item> JUNGLE_CARVED_PLANKS_KEY = itemKey("jungle_carved_planks");
    public static final Item JUNGLE_CARVED_PLANKS = registerItem(JUNGLE_CARVED_PLANKS_KEY, new BlockItem(ModBlocks.JUNGLE_CARVED_PLANKS, new Item.Properties().setId(JUNGLE_CARVED_PLANKS_KEY)));

    public static final ResourceKey<Item> MANGROVE_CARVED_PLANKS_KEY = itemKey("mangrove_carved_planks");
    public static final Item MANGROVE_CARVED_PLANKS = registerItem(MANGROVE_CARVED_PLANKS_KEY, new BlockItem(ModBlocks.MANGROVE_CARVED_PLANKS, new Item.Properties().setId(MANGROVE_CARVED_PLANKS_KEY)));

    public static final ResourceKey<Item> OAK_CARVED_PLANKS_KEY = itemKey("oak_carved_planks");
    public static final Item OAK_CARVED_PLANKS = registerItem(OAK_CARVED_PLANKS_KEY, new BlockItem(ModBlocks.OAK_CARVED_PLANKS, new Item.Properties().setId(OAK_CARVED_PLANKS_KEY)));

    public static final ResourceKey<Item> SPRUCE_CARVED_PLANKS_KEY = itemKey("spruce_carved_planks");
    public static final Item SPRUCE_CARVED_PLANKS = registerItem(SPRUCE_CARVED_PLANKS_KEY, new BlockItem(ModBlocks.SPRUCE_CARVED_PLANKS, new Item.Properties().setId(SPRUCE_CARVED_PLANKS_KEY)));

    public static final ResourceKey<Item> WARPED_CARVED_PLANKS_KEY = itemKey("warped_carved_planks");
    public static final Item WARPED_CARVED_PLANKS = registerItem(WARPED_CARVED_PLANKS_KEY, new BlockItem(ModBlocks.WARPED_CARVED_PLANKS, new Item.Properties().setId(WARPED_CARVED_PLANKS_KEY)));

    public static final ResourceKey<Item> ACACIA_PAPER_LANTERN_KEY = itemKey("acacia_paper_lantern");
    public static final Item ACACIA_PAPER_LANTERN = registerItem(ACACIA_PAPER_LANTERN_KEY, new BlockItem(ModBlocks.ACACIA_PAPER_LANTERN, new Item.Properties().setId(ACACIA_PAPER_LANTERN_KEY)));

    public static final ResourceKey<Item> BAMBOO_PAPER_LANTERN_KEY = itemKey("bamboo_paper_lantern");
    public static final Item BAMBOO_PAPER_LANTERN = registerItem(BAMBOO_PAPER_LANTERN_KEY, new BlockItem(ModBlocks.BAMBOO_PAPER_LANTERN, new Item.Properties().setId(BAMBOO_PAPER_LANTERN_KEY)));

    public static final ResourceKey<Item> BIRCH_PAPER_LANTERN_KEY = itemKey("birch_paper_lantern");
    public static final Item BIRCH_PAPER_LANTERN = registerItem(BIRCH_PAPER_LANTERN_KEY, new BlockItem(ModBlocks.BIRCH_PAPER_LANTERN, new Item.Properties().setId(BIRCH_PAPER_LANTERN_KEY)));

    public static final ResourceKey<Item> CHERRY_PAPER_LANTERN_KEY = itemKey("cherry_paper_lantern");
    public static final Item CHERRY_PAPER_LANTERN = registerItem(CHERRY_PAPER_LANTERN_KEY, new BlockItem(ModBlocks.CHERRY_PAPER_LANTERN, new Item.Properties().setId(CHERRY_PAPER_LANTERN_KEY)));

    public static final ResourceKey<Item> DARK_OAK_PAPER_LANTERN_KEY = itemKey("dark_oak_paper_lantern");
    public static final Item DARK_OAK_PAPER_LANTERN = registerItem(DARK_OAK_PAPER_LANTERN_KEY, new BlockItem(ModBlocks.DARK_OAK_PAPER_LANTERN, new Item.Properties().setId(DARK_OAK_PAPER_LANTERN_KEY)));

    public static final ResourceKey<Item> JUNGLE_PAPER_LANTERN_KEY = itemKey("jungle_paper_lantern");
    public static final Item JUNGLE_PAPER_LANTERN = registerItem(JUNGLE_PAPER_LANTERN_KEY, new BlockItem(ModBlocks.JUNGLE_PAPER_LANTERN, new Item.Properties().setId(JUNGLE_PAPER_LANTERN_KEY)));

    public static final ResourceKey<Item> MANGROVE_PAPER_LANTERN_KEY = itemKey("mangrove_paper_lantern");
    public static final Item MANGROVE_PAPER_LANTERN = registerItem(MANGROVE_PAPER_LANTERN_KEY, new BlockItem(ModBlocks.MANGROVE_PAPER_LANTERN, new Item.Properties().setId(MANGROVE_PAPER_LANTERN_KEY)));

    public static final ResourceKey<Item> OAK_PAPER_LANTERN_KEY = itemKey("oak_paper_lantern");
    public static final Item OAK_PAPER_LANTERN = registerItem(OAK_PAPER_LANTERN_KEY, new BlockItem(ModBlocks.OAK_PAPER_LANTERN, new Item.Properties().setId(OAK_PAPER_LANTERN_KEY)));

    public static final ResourceKey<Item> SPRUCE_PAPER_LANTERN_KEY = itemKey("spruce_paper_lantern");
    public static final Item SPRUCE_PAPER_LANTERN = registerItem(SPRUCE_PAPER_LANTERN_KEY, new BlockItem(ModBlocks.SPRUCE_PAPER_LANTERN, new Item.Properties().setId(SPRUCE_PAPER_LANTERN_KEY)));

    public static final ResourceKey<Item> RED_POPLAR_MOSS_KEY = itemKey("red_poplar_moss");
    public static final Item RED_POPLAR_MOSS = registerItem(
        RED_POPLAR_MOSS_KEY,
        new BlockItem(ModBlocks.RED_POPLAR_MOSS, new Item.Properties().setId(RED_POPLAR_MOSS_KEY))
    );

    public static final ResourceKey<Item> ORANGE_POPLAR_MOSS_KEY = itemKey("orange_poplar_moss");
    public static final Item ORANGE_POPLAR_MOSS = registerItem(
        ORANGE_POPLAR_MOSS_KEY,
        new BlockItem(ModBlocks.ORANGE_POPLAR_MOSS, new Item.Properties().setId(ORANGE_POPLAR_MOSS_KEY))
    );

}
