package com.rpg.caves.registry;

import com.rpg.RpgPerfection;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.Block;

public class IceCaveItems {

    // --- Comida y Semillas de Flora ---
    public static final ResourceKey<Item> ICE_CABBAGE_KEY = itemKey("ice_cabbage");
    public static final Item ICE_CABBAGE = registerItem(
        ICE_CABBAGE_KEY,
        new Item(
            new Item.Properties()
                .setId(ICE_CABBAGE_KEY)
                .food(
                    new FoodProperties.Builder().nutrition(4).saturationModifier(0.6F).build(),
                    Consumables.DEFAULT_FOOD
                )
        )
    );

    public static final ResourceKey<Item> ICE_CABBAGE_SEEDS_KEY = itemKey("ice_cabbage_seeds");
    public static final Item ICE_CABBAGE_SEEDS = registerBlockItem(ICE_CABBAGE_SEEDS_KEY, IceCaveBlocks.ICE_CABBAGE);

    // --- Comida de Yak ---
    public static final ResourceKey<Item> YAK_MEAT_KEY = itemKey("yak_meat");
    public static final Item YAK_MEAT = registerItem(
        YAK_MEAT_KEY,
        new Item(
            new Item.Properties()
                .setId(YAK_MEAT_KEY)
                .food(
                    new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build(),
                    Consumables.DEFAULT_FOOD
                )
        )
    );

    public static final ResourceKey<Item> COOKED_YAK_MEAT_KEY = itemKey("cooked_yak_meat");
    public static final Item COOKED_YAK_MEAT = registerItem(
        COOKED_YAK_MEAT_KEY,
        new Item(
            new Item.Properties()
                .setId(COOKED_YAK_MEAT_KEY)
                .food(
                    new FoodProperties.Builder().nutrition(8).saturationModifier(0.8F).build(),
                    Consumables.DEFAULT_FOOD
                )
        )
    );

    // --- Spawn Eggs de Fauna de Ice Cave ---
    public static final ResourceKey<Item> FROZEN_CREEPER_SPAWN_EGG_KEY = itemKey("frozen_creeper_spawn_egg");
    public static final Item FROZEN_CREEPER_SPAWN_EGG = registerSpawnEgg(FROZEN_CREEPER_SPAWN_EGG_KEY, IceCaveEntities.FROZEN_CREEPER);

    public static final ResourceKey<Item> BLEAK_ZOMBIE_SPAWN_EGG_KEY = itemKey("bleak_zombie_spawn_egg");
    public static final Item BLEAK_ZOMBIE_SPAWN_EGG = registerSpawnEgg(BLEAK_ZOMBIE_SPAWN_EGG_KEY, IceCaveEntities.BLEAK_ZOMBIE);

    public static final ResourceKey<Item> PALE_SPIDER_SPAWN_EGG_KEY = itemKey("pale_spider_spawn_egg");
    public static final Item PALE_SPIDER_SPAWN_EGG = registerSpawnEgg(PALE_SPIDER_SPAWN_EGG_KEY, IceCaveEntities.PALE_SPIDER);

    public static final ResourceKey<Item> YAK_SPAWN_EGG_KEY = itemKey("yak_spawn_egg");
    public static final Item YAK_SPAWN_EGG = registerSpawnEgg(YAK_SPAWN_EGG_KEY, IceCaveEntities.YAK);

    // --- BlockItems de Flora y Bloques Naturales ---
    public static final ResourceKey<Item> SNOWY_BUSH_KEY = itemKey("snowy_bush");
    public static final Item SNOWY_BUSH = registerBlockItem(SNOWY_BUSH_KEY, IceCaveBlocks.SNOWY_BUSH);

    public static final ResourceKey<Item> SNOWY_GRASS_KEY = itemKey("snowy_grass");
    public static final Item SNOWY_GRASS = registerBlockItem(SNOWY_GRASS_KEY, IceCaveBlocks.SNOWY_GRASS);

    public static final ResourceKey<Item> ICICLE_KEY = itemKey("icicle");
    public static final Item ICICLE = registerBlockItem(ICICLE_KEY, IceCaveBlocks.ICICLE);

    public static final ResourceKey<Item> FROZEN_TREASURE_CHEST_KEY = itemKey("frozen_treasure_chest");
    public static final Item FROZEN_TREASURE_CHEST = registerBlockItem(FROZEN_TREASURE_CHEST_KEY, IceCaveBlocks.FROZEN_TREASURE_CHEST);

    // --- BlockItems de Construcción de Hielo Embalado ---
    public static final ResourceKey<Item> PACKED_ICE_BRICKS_KEY = itemKey("packed_ice_bricks");
    public static final Item PACKED_ICE_BRICKS = registerBlockItem(PACKED_ICE_BRICKS_KEY, IceCaveBlocks.PACKED_ICE_BRICKS);

    public static final ResourceKey<Item> PACKED_ICE_BRICKS_SLAB_KEY = itemKey("packed_ice_bricks_slab");
    public static final Item PACKED_ICE_BRICKS_SLAB = registerBlockItem(PACKED_ICE_BRICKS_SLAB_KEY, IceCaveBlocks.PACKED_ICE_BRICKS_SLAB);

    public static final ResourceKey<Item> PACKED_ICE_BRICKS_STAIRS_KEY = itemKey("packed_ice_bricks_stairs");
    public static final Item PACKED_ICE_BRICKS_STAIRS = registerBlockItem(PACKED_ICE_BRICKS_STAIRS_KEY, IceCaveBlocks.PACKED_ICE_BRICKS_STAIRS);

    public static final ResourceKey<Item> PACKED_ICE_BRICKS_WALL_KEY = itemKey("packed_ice_bricks_wall");
    public static final Item PACKED_ICE_BRICKS_WALL = registerBlockItem(PACKED_ICE_BRICKS_WALL_KEY, IceCaveBlocks.PACKED_ICE_BRICKS_WALL);

    public static final ResourceKey<Item> PACKED_ICE_PILLAR_KEY = itemKey("packed_ice_pillar");
    public static final Item PACKED_ICE_PILLAR = registerBlockItem(PACKED_ICE_PILLAR_KEY, IceCaveBlocks.PACKED_ICE_PILLAR);

    public static final ResourceKey<Item> CHISELED_PACKED_ICE_KEY = itemKey("chiseled_packed_ice");
    public static final Item CHISELED_PACKED_ICE = registerBlockItem(CHISELED_PACKED_ICE_KEY, IceCaveBlocks.CHISELED_PACKED_ICE);

    public static final ResourceKey<Item> CHISELED_PACKED_ICE_BRICKS_KEY = itemKey("chiseled_packed_ice_bricks");
    public static final Item CHISELED_PACKED_ICE_BRICKS = registerBlockItem(CHISELED_PACKED_ICE_BRICKS_KEY, IceCaveBlocks.CHISELED_PACKED_ICE_BRICKS);

    public static final ResourceKey<Item> CHISELED_PACKED_ICE_PILLAR_KEY = itemKey("chiseled_packed_ice_pillar");
    public static final Item CHISELED_PACKED_ICE_PILLAR = registerBlockItem(CHISELED_PACKED_ICE_PILLAR_KEY, IceCaveBlocks.CHISELED_PACKED_ICE_PILLAR);

    public static final ResourceKey<Item> CUT_PACKED_ICE_KEY = itemKey("cut_packed_ice");
    public static final Item CUT_PACKED_ICE = registerBlockItem(CUT_PACKED_ICE_KEY, IceCaveBlocks.CUT_PACKED_ICE);

    public static final ResourceKey<Item> POLISHED_PACKED_ICE_KEY = itemKey("polished_packed_ice");
    public static final Item POLISHED_PACKED_ICE = registerBlockItem(POLISHED_PACKED_ICE_KEY, IceCaveBlocks.POLISHED_PACKED_ICE);

    public static final ResourceKey<Item> POLISHED_PACKED_ICE_SLAB_KEY = itemKey("polished_packed_ice_slab");
    public static final Item POLISHED_PACKED_ICE_SLAB = registerBlockItem(POLISHED_PACKED_ICE_SLAB_KEY, IceCaveBlocks.POLISHED_PACKED_ICE_SLAB);

    public static final ResourceKey<Item> POLISHED_PACKED_ICE_STAIRS_KEY = itemKey("polished_packed_ice_stairs");
    public static final Item POLISHED_PACKED_ICE_STAIRS = registerBlockItem(POLISHED_PACKED_ICE_STAIRS_KEY, IceCaveBlocks.POLISHED_PACKED_ICE_STAIRS);

    public static final ResourceKey<Item> POLISHED_PACKED_ICE_WALL_KEY = itemKey("polished_packed_ice_wall");
    public static final Item POLISHED_PACKED_ICE_WALL = registerBlockItem(POLISHED_PACKED_ICE_WALL_KEY, IceCaveBlocks.POLISHED_PACKED_ICE_WALL);

    // --- Helpers de Registro ---
    private static ResourceKey<Item> itemKey(String name) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, name));
    }

    private static Item registerBlockItem(ResourceKey<Item> key, Block block) {
        return registerItem(key, new BlockItem(block, new Item.Properties().setId(key).stacksTo(64)));
    }

    private static Item registerSpawnEgg(ResourceKey<Item> key, EntityType<?> entityType) {
        return registerItem(
            key,
            new SpawnEggItem(
                new Item.Properties()
                    .setId(key)
                    .component(DataComponents.ENTITY_DATA, TypedEntityData.of(entityType, new CompoundTag()))
            )
        );
    }

    private static Item registerItem(ResourceKey<Item> key, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void init() {
        RpgPerfection.LOGGER.info("IceCaveItems inicializado: ítems de Ice Cave registrados.");
    }
}
