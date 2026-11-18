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
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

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
    public static final Item TOTEM_OF_KEEPING = RpgItems.TOTEM_OF_KEEPING;
    public static final Item RAGE_GLOVE = RpgItems.RAGE_GLOVE;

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

    public static final ResourceKey<Item> BAOBAB_PLANKS_CARVED_KEY = itemKey("baobab_planks_carved");
    public static final Item BAOBAB_PLANKS_CARVED = registerBlockItem(BAOBAB_PLANKS_CARVED_KEY, ModBlocks.BAOBAB_PLANKS_CARVED);

    public static final ResourceKey<Item> VERTICAL_BAOBAB_PLANKS_KEY = itemKey("vertical_baobab_planks");
    public static final Item VERTICAL_BAOBAB_PLANKS = registerBlockItem(VERTICAL_BAOBAB_PLANKS_KEY, ModBlocks.VERTICAL_BAOBAB_PLANKS);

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

    public static final ResourceKey<Item> SANDSTONE_RUBY_ORE_KEY = itemKey("sandstone_ruby_ore");
    public static final Item SANDSTONE_RUBY_ORE = registerBlockItem(SANDSTONE_RUBY_ORE_KEY, ModBlocks.SANDSTONE_RUBY_ORE);

    public static final ResourceKey<Item> RUBY_BLOCK_KEY = itemKey("ruby_block");
    public static final Item RUBY_BLOCK = registerBlockItem(RUBY_BLOCK_KEY, ModBlocks.RUBY_BLOCK);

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

    private static Item registerBlockItem(ResourceKey<Item> key, Block block) {
        return registerItem(key, new BlockItem(block, new Item.Properties().setId(key).stacksTo(64)));
    }

    private static Item registerDoubleHighBlockItem(ResourceKey<Item> key, Block block) {
        return registerItem(key, new DoubleHighBlockItem(block, new Item.Properties().setId(key).stacksTo(64)));
    }

    private static Item registerPlaceOnWaterBlockItem(ResourceKey<Item> key, Block block) {
        return registerItem(key, new PlaceOnWaterBlockItem(block, new Item.Properties().setId(key).stacksTo(64)));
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

    public static void init() {
        RpgItems.init();
        RpgPerfection.LOGGER.info("ModItems inicializado: platos preparados y banquetes registrados.");
    }
}
