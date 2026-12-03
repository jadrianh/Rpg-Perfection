package com.rpg.item;

import com.rpg.RpgPerfection;
import com.rpg.cooking.item.CropSeedItem;
import com.rpg.cooking.item.RawFoodItem;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.registry.ModBlocks;
import com.rpg.registry.ModDataComponents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.Consumables;

public class RpgItems {

    // --- Utilitarios y Existentes ---
    public static final ResourceKey<Item> NPC_AXE_KEY = itemKey("npc_axe");
    public static final Item NPC_AXE = registerItem(
        NPC_AXE_KEY,
        new NpcAxeItem(new Item.Properties().setId(NPC_AXE_KEY).stacksTo(1).rarity(Rarity.EPIC))
    );

    public static final ResourceKey<Item> GRAVESTONE_ITEM_KEY = itemKey("gravestone");
    public static final Item GRAVESTONE_ITEM = registerItem(
        GRAVESTONE_ITEM_KEY,
        new BlockItem(RpgPerfection.GRAVESTONE_BLOCK, new Item.Properties().setId(GRAVESTONE_ITEM_KEY).stacksTo(64))
    );

    // --- Artefactos Base (SPEC-08) ---
    public static final ResourceKey<Item> BOOTS_OF_SWIFTNESS_KEY = itemKey("boots_of_swiftness");
    public static final Item BOOTS_OF_SWIFTNESS = registerItem(
        BOOTS_OF_SWIFTNESS_KEY,
        new com.rpg.item.artifact.BootsOfSwiftnessItem(new Item.Properties().setId(BOOTS_OF_SWIFTNESS_KEY).stacksTo(1).durability(240)
            .component(ModDataComponents.RARITY, ArtifactRarity.COMMON)
            .component(ModDataComponents.ARTIFACT_LEVEL, 1)
            .component(ModDataComponents.ARTIFACT_XP, 0))
    );

    public static final ResourceKey<Item> RAGE_GLOVE_KEY = itemKey("rage_glove");
    public static final Item RAGE_GLOVE = registerItem(
        RAGE_GLOVE_KEY,
        new com.rpg.item.artifact.RageGloveItem(new Item.Properties().setId(RAGE_GLOVE_KEY).stacksTo(1).durability(350)
            .component(ModDataComponents.RARITY, ArtifactRarity.UNIQUE)
            .component(ModDataComponents.ARTIFACT_LEVEL, 1)
            .component(ModDataComponents.ARTIFACT_XP, 0))
    );

    public static final ResourceKey<Item> DECOY_DUMMY_KEY = itemKey("decoy_dummy");
    public static final Item DECOY_DUMMY = registerItem(
        DECOY_DUMMY_KEY,
        new com.rpg.item.artifact.DecoyDummyItem(new Item.Properties().setId(DECOY_DUMMY_KEY).stacksTo(1)
            .component(ModDataComponents.RARITY, ArtifactRarity.COMMON)
            .component(ModDataComponents.ARTIFACT_LEVEL, 1)
            .component(ModDataComponents.ARTIFACT_XP, 0))
    );

    public static final ResourceKey<Item> LOST_SHAFT_CHISEL_KEY = itemKey("lost_shaft_chisel");
    public static final Item LOST_SHAFT_CHISEL = registerItem(
        LOST_SHAFT_CHISEL_KEY,
        new com.rpg.item.artifact.LostShaftChiselItem(new Item.Properties().setId(LOST_SHAFT_CHISEL_KEY).stacksTo(1)
            .component(ModDataComponents.RARITY, ArtifactRarity.UNIQUE)
            .component(ModDataComponents.ARTIFACT_LEVEL, 1)
            .component(ModDataComponents.ARTIFACT_XP, 0))
    );

    public static final ResourceKey<Item> BOTTLE_OF_MAPPLE_SYRUP_KEY = itemKey("bottle_of_mapple_syrup");
    public static final Item BOTTLE_OF_MAPPLE_SYRUP = registerItem(
        BOTTLE_OF_MAPPLE_SYRUP_KEY,
        new com.rpg.item.artifact.BottleOfMappleSyrupItem(new Item.Properties().setId(BOTTLE_OF_MAPPLE_SYRUP_KEY).stacksTo(1)
            .component(ModDataComponents.RARITY, ArtifactRarity.COMMON)
            .component(ModDataComponents.ARTIFACT_LEVEL, 1)
            .component(ModDataComponents.ARTIFACT_XP, 0))
    );

    // --- Frutas y Verduras Crudas ---
    public static final ResourceKey<Item> TOMATO_KEY = itemKey("tomato");
    public static final Item TOMATO = registerItem(
        TOMATO_KEY,
        new RawFoodItem(foodProps(TOMATO_KEY, new FoodProperties(2, 0.2f, false)))
    );

    public static final ResourceKey<Item> LETTUCE_KEY = itemKey("lettuce");
    public static final Item LETTUCE = registerItem(
        LETTUCE_KEY,
        new RawFoodItem(fastFoodProps(LETTUCE_KEY, new FoodProperties(1, 0.2f, false), 0.8f))
    );

    public static final ResourceKey<Item> ONION_KEY = itemKey("onion");
    public static final Item ONION = registerItem(
        ONION_KEY,
        new RawFoodItem(foodProps(ONION_KEY, new FoodProperties(2, 0.2f, false)))
    );

    public static final ResourceKey<Item> CHILI_KEY = itemKey("chili");
    public static final Item CHILI = registerItem(
        CHILI_KEY,
        new RawFoodItem(fastFoodProps(CHILI_KEY, new FoodProperties(1, 0.1f, false), 0.8f))
    );

    public static final ResourceKey<Item> EGGPLANT_KEY = itemKey("eggplant");
    public static final Item EGGPLANT = registerItem(
        EGGPLANT_KEY,
        new RawFoodItem(foodProps(EGGPLANT_KEY, new FoodProperties(2, 0.2f, false)))
    );

    public static final ResourceKey<Item> CORN_KEY = itemKey("corn");
    public static final Item CORN = registerItem(
        CORN_KEY,
        new RawFoodItem(foodProps(CORN_KEY, new FoodProperties(3, 0.3f, false)))
    );

    public static final ResourceKey<Item> PINEAPPLE_KEY = itemKey("pineapple");
    public static final Item PINEAPPLE = registerItem(
        PINEAPPLE_KEY,
        new RawFoodItem(foodProps(PINEAPPLE_KEY, new FoodProperties(3, 0.3f, false)))
    );

    public static final ResourceKey<Item> ORANGE_KEY = itemKey("orange");
    public static final Item ORANGE = registerItem(
        ORANGE_KEY,
        new RawFoodItem(fastFoodProps(ORANGE_KEY, new FoodProperties(3, 0.3f, false), 1.2f))
    );

    public static final ResourceKey<Item> BANANA_KEY = itemKey("banana");
    public static final Item BANANA = registerItem(
        BANANA_KEY,
        new RawFoodItem(fastFoodProps(BANANA_KEY, new FoodProperties(3, 0.3f, false), 1.2f))
    );

    // --- Semillas ---
    public static final ResourceKey<Item> TOMATO_SEEDS_KEY = itemKey("tomato_seeds");
    public static final Item TOMATO_SEEDS = registerItem(
        TOMATO_SEEDS_KEY,
        new CropSeedItem(ModBlocks.TOMATO_CROP, seedProps(TOMATO_SEEDS_KEY), true)
    );

    public static final ResourceKey<Item> CHILI_SEEDS_KEY = itemKey("chili_seeds");
    public static final Item CHILI_SEEDS = registerItem(
        CHILI_SEEDS_KEY,
        new CropSeedItem(ModBlocks.CHILI_CROP, seedProps(CHILI_SEEDS_KEY), true)
    );

    public static final ResourceKey<Item> LETTUCE_SEEDS_KEY = itemKey("lettuce_seeds");
    public static final Item LETTUCE_SEEDS = registerItem(
        LETTUCE_SEEDS_KEY,
        new CropSeedItem(ModBlocks.LETTUCE_CROP, seedProps(LETTUCE_SEEDS_KEY), true)
    );

    public static final ResourceKey<Item> EGGPLANT_SEEDS_KEY = itemKey("eggplant_seeds");
    public static final Item EGGPLANT_SEEDS = registerItem(
        EGGPLANT_SEEDS_KEY,
        new CropSeedItem(ModBlocks.EGGPLANT_CROP, seedProps(EGGPLANT_SEEDS_KEY), true)
    );

    public static final ResourceKey<Item> ONION_SEEDS_KEY = itemKey("onion_seeds");
    public static final Item ONION_SEEDS = registerItem(
        ONION_SEEDS_KEY,
        new CropSeedItem(ModBlocks.ONION_CROP, seedProps(ONION_SEEDS_KEY), true)
    );

    public static final ResourceKey<Item> PINEAPPLE_SEEDS_KEY = itemKey("pineapple_seeds");
    public static final Item PINEAPPLE_SEEDS = registerItem(
        PINEAPPLE_SEEDS_KEY,
        new CropSeedItem(ModBlocks.PINEAPPLE_CROP, seedProps(PINEAPPLE_SEEDS_KEY), true)
    );

    public static final ResourceKey<Item> CORN_SEEDS_KEY = itemKey("corn_seeds");
    public static final Item CORN_SEEDS = registerItem(
        CORN_SEEDS_KEY,
        new CropSeedItem(ModBlocks.CORN_CROP, seedProps(CORN_SEEDS_KEY), true)
    );

    public static final ResourceKey<Item> ORANGE_SEEDS_KEY = itemKey("orange_seeds");
    public static final Item ORANGE_SEEDS = registerItem(
        ORANGE_SEEDS_KEY,
        new CropSeedItem(ModBlocks.ORANGE_BUSH, seedProps(ORANGE_SEEDS_KEY), false)
    );

    public static final ResourceKey<Item> BANANA_SEEDS_KEY = itemKey("banana_seeds");
    public static final Item BANANA_SEEDS = registerItem(
        BANANA_SEEDS_KEY,
        new CropSeedItem(ModBlocks.BANANA_BUSH, seedProps(BANANA_SEEDS_KEY), false)
    );

    private static ResourceKey<Item> itemKey(String name) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, name));
    }

    private static Item.Properties foodProps(ResourceKey<Item> key, FoodProperties food) {
        return new Item.Properties()
            .setId(key)
            .food(food, Consumables.DEFAULT_FOOD);
    }

    private static Item.Properties fastFoodProps(ResourceKey<Item> key, FoodProperties food, float consumeSeconds) {
        return new Item.Properties()
            .setId(key)
            .food(food, Consumables.defaultFood().consumeSeconds(consumeSeconds).build());
    }

    private static Item.Properties seedProps(ResourceKey<Item> key) {
        return new Item.Properties().setId(key);
    }

    private static Item registerItem(ResourceKey<Item> key, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void init() {
        RpgPerfection.LOGGER.info("RpgItems inicializado: alimentos crudos y semillas registrados.");
    }

    public static boolean isNpcAxe(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is(NPC_AXE);
    }
}
