package com.rpg.registry;

import com.rpg.RpgPerfection;
import com.rpg.cooking.item.PreparedFoodItem;
import com.rpg.cooking.item.PreparedFoodItem.EffectEntry;
import com.rpg.item.BearFurItem;
import com.rpg.item.CrocodileChestplateItem;
import com.rpg.item.RpgItems;
import com.rpg.item.TigerFurItem;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Map;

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
    public static final Item SOUL_LANTERN = RpgItems.SOUL_LANTERN;
    public static final Item COPPER_SPYGLASS = RpgItems.COPPER_SPYGLASS;
    public static final Item TOTEM_OF_KEEPING = RpgItems.TOTEM_OF_KEEPING;

    // --- Bloques Items ---
    public static final ResourceKey<Item> GRILL_KEY = itemKey("grill");
    public static final Item GRILL = registerItem(
        GRILL_KEY,
        new BlockItem(ModBlocks.GRILL, new Item.Properties().setId(GRILL_KEY).stacksTo(64))
    );

    // --- Ítems Derivados del Tigre ---
    public static final ResourceKey<Item> TIGER_FUR_KEY = itemKey("tiger_fur");
    public static final Item TIGER_FUR = registerItem(
        TIGER_FUR_KEY,
        new TigerFurItem(new Item.Properties().setId(TIGER_FUR_KEY).stacksTo(64))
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
