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

    public static final ResourceKey<Item> TOTEM_OF_KEEPING_KEY = itemKey("totem_of_keeping");
    public static final Item TOTEM_OF_KEEPING = registerItem(
        TOTEM_OF_KEEPING_KEY,
        new TotemOfKeepingItem(new Item.Properties().setId(TOTEM_OF_KEEPING_KEY).stacksTo(1).rarity(Rarity.UNCOMMON).component(ModDataComponents.RARITY, ArtifactRarity.SPECIAL))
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
            .component(ModDataComponents.RARITY, ArtifactRarity.RARE)
            .component(ModDataComponents.ARTIFACT_LEVEL, 1)
            .component(ModDataComponents.ARTIFACT_XP, 0))
    );

    public static final ResourceKey<Item> SOUL_LANTERN_KEY = itemKey("soul_lantern");
    public static final Item SOUL_LANTERN = registerItem(
        SOUL_LANTERN_KEY,
        new com.rpg.item.artifact.SoulLanternItem(new Item.Properties().setId(SOUL_LANTERN_KEY).stacksTo(1)
            .component(ModDataComponents.RARITY, ArtifactRarity.COMMON)
            .component(ModDataComponents.ARTIFACT_LEVEL, 1)
            .component(ModDataComponents.ARTIFACT_XP, 0))
    );

    public static final ResourceKey<Item> COPPER_SPYGLASS_KEY = itemKey("copper_spyglass");
    public static final Item COPPER_SPYGLASS = registerItem(
        COPPER_SPYGLASS_KEY,
        new com.rpg.item.artifact.CopperSpyglassItem(new Item.Properties().setId(COPPER_SPYGLASS_KEY).stacksTo(1)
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
