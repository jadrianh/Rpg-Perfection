package com.rpg.registry;

import com.rpg.item.RpgItems;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;

public class ModItemGroups {

    public static final ResourceKey<CreativeModeTab> FOOD_AND_DRINKS = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.withDefaultNamespace("food_and_drinks")
    );

    public static final ResourceKey<CreativeModeTab> NATURAL_BLOCKS = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.withDefaultNamespace("natural_blocks")
    );

    public static final ResourceKey<CreativeModeTab> FUNCTIONAL_BLOCKS = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.withDefaultNamespace("functional_blocks")
    );

    public static final ResourceKey<CreativeModeTab> SPAWN_EGGS = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.withDefaultNamespace("spawn_eggs")
    );

    public static final ResourceKey<CreativeModeTab> INGREDIENTS = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.withDefaultNamespace("ingredients")
    );

    public static final ResourceKey<CreativeModeTab> COMBAT = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.withDefaultNamespace("combat")
    );

    public static final ResourceKey<CreativeModeTab> TOOLS_AND_UTILITIES = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.withDefaultNamespace("tools_and_utilities")
    );

    public static final ResourceKey<CreativeModeTab> BUILDING_BLOCKS = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.withDefaultNamespace("building_blocks")
    );

    public static final ResourceKey<CreativeModeTab> REDSTONE_BLOCKS = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.withDefaultNamespace("redstone_blocks")
    );

    public static void init() {
        // Alimentos en Comida y Bebida
        CreativeModeTabEvents.modifyOutputEvent(FOOD_AND_DRINKS).register(output -> {
            output.accept(RpgItems.TOMATO);
            output.accept(RpgItems.LETTUCE);
            output.accept(RpgItems.ONION);
            output.accept(RpgItems.CHILI);
            output.accept(RpgItems.EGGPLANT);
            output.accept(RpgItems.CORN);
            output.accept(RpgItems.PINEAPPLE);
            output.accept(RpgItems.ORANGE);
            output.accept(RpgItems.BANANA);

            // Platos preparados y banquetes
            output.accept(ModItems.FRIED_EGG);
            output.accept(ModItems.APPLE_PIE);
            output.accept(ModItems.CHOCOLATE_PIE);
            output.accept(ModItems.SWEET_BERRY_CHEESECAKE);
            output.accept(ModItems.ONION_SOUP);
            output.accept(ModItems.NETHER_SALAD);
            output.accept(ModItems.STEAK_AND_POTATOES);
            output.accept(ModItems.ROASTED_MUTTON_CHOPS);
            output.accept(ModItems.SQUID_INK_PASTA);
            output.accept(ModItems.ROAST_CHICKEN);
            output.accept(ModItems.ROAST_CHICKEN_SPECIAL);
            output.accept(ModItems.GRILLED_SALMON);
            output.accept(ModItems.HONEY_GLAZED_HAM);
            output.accept(ModItems.HONEY_GLAZED_HAM_SPECIAL);
            output.accept(ModItems.GLEAMING_SALAD);
            output.accept(ModItems.GLEAMING_SALAD_SPECIAL);
            output.accept(ModItems.STUFFED_PUMPKIN);
            output.accept(ModItems.STUFFED_PUMPKIN_SPECIAL);
        });

        // Bloques funcionales (Parrilla y Capullo de Voras)
        CreativeModeTabEvents.modifyOutputEvent(FUNCTIONAL_BLOCKS).register(output -> {
            output.accept(ModItems.GRILL);
            output.accept(ModItems.VORAS_COCOON);
            output.accept(ModItems.VORAS_WEB1_BLOCK);
            output.accept(ModItems.DUNGEON_GATEWAY);
            output.accept(ModItems.BAOBAB_PAPER_LANTERN);
            output.accept(ModItems.BAOBAB_FENCE_GATE);
            output.accept(ModItems.BAOBAB_DOOR);
            output.accept(ModItems.BAOBAB_TRAPDOOR);
        });

        // Semillas y plantones ÚNICAMENTE en Bloques Naturales (comportamiento idéntico a Vanilla: trigo, saplings, etc.)
        CreativeModeTabEvents.modifyOutputEvent(NATURAL_BLOCKS).register(output -> {
            output.accept(RpgItems.TOMATO_SEEDS);
            output.accept(RpgItems.CHILI_SEEDS);
            output.accept(RpgItems.LETTUCE_SEEDS);
            output.accept(RpgItems.EGGPLANT_SEEDS);
            output.accept(RpgItems.ONION_SEEDS);
            output.accept(RpgItems.PINEAPPLE_SEEDS);
            output.accept(RpgItems.CORN_SEEDS);
            output.accept(RpgItems.ORANGE_SEEDS);
            output.accept(RpgItems.BANANA_SEEDS);
            output.accept(ModItems.CROCODILE_EGG);
            output.accept(ModItems.VORAS_WEB1_BLOCK);
            output.accept(ModItems.BAOBAB_LOG);
            output.accept(ModItems.BAOBAB_LEAVES);
            output.accept(ModItems.BAOBAB_SAPLING);
            output.accept(ModItems.RUBY_ORE);
            output.accept(ModItems.DEEPSLATE_RUBY_ORE);
            output.accept(ModItems.SANDSTONE_RUBY_ORE);
        });

        // Bloques de Construcción
        CreativeModeTabEvents.modifyOutputEvent(BUILDING_BLOCKS).register(output -> {
            output.accept(ModItems.RUBY_BLOCK);
            output.accept(ModItems.BAOBAB_LOG);
            output.accept(ModItems.STRIPPED_BAOBAB_LOG);
            output.accept(ModItems.BAOBAB_WOOD);
            output.accept(ModItems.STRIPPED_BAOBAB_WOOD);
            output.accept(ModItems.BAOBAB_PLANKS);
            output.accept(ModItems.BAOBAB_PLANKS_CARVED);
            output.accept(ModItems.VERTICAL_BAOBAB_PLANKS);
            output.accept(ModItems.BAOBAB_BEAM);
            output.accept(ModItems.BAOBAB_STAIRS);
            output.accept(ModItems.BAOBAB_SLAB);
            output.accept(ModItems.BAOBAB_FENCE);
            output.accept(ModItems.BAOBAB_FENCE_GATE);
            output.accept(ModItems.BAOBAB_DOOR);
            output.accept(ModItems.BAOBAB_TRAPDOOR);
            output.accept(ModItems.BAOBAB_PRESSURE_PLATE);
            output.accept(ModItems.BAOBAB_BUTTON);
        });

        // Bloques de Redstone
        CreativeModeTabEvents.modifyOutputEvent(REDSTONE_BLOCKS).register(output -> {
            output.accept(ModItems.BAOBAB_PRESSURE_PLATE);
            output.accept(ModItems.BAOBAB_BUTTON);
            output.accept(ModItems.BAOBAB_DOOR);
            output.accept(ModItems.BAOBAB_TRAPDOOR);
            output.accept(ModItems.BAOBAB_FENCE_GATE);
        });

        CreativeModeTabEvents.modifyOutputEvent(SPAWN_EGGS).register(output -> {
            output.accept(ModItems.TIGER_SPAWN_EGG);
            output.accept(ModItems.GRIZZLY_BEAR_SPAWN_EGG);
            output.accept(ModItems.CROCODILE_SPAWN_EGG);
            output.accept(ModItems.SOUL_CORRUPTED_ZOMBIE_SPAWN_EGG);
            output.accept(ModItems.SOUL_CORRUPTED_SKELETON_SPAWN_EGG);
            output.accept(ModItems.SOUL_CORRUPTED_CREEPER_SPAWN_EGG);
            output.accept(ModItems.DUNGEON_SPIDER_SPAWN_EGG);
            output.accept(ModItems.ENCHANTER_SPAWN_EGG);
            output.accept(ModItems.ICEOLOGER_SPAWN_EGG);
            output.accept(ModItems.ILLUSIONER_SPAWN_EGG);
            output.accept(ModItems.TREASURE_BALLOON_SPAWN_EGG);
        });

        CreativeModeTabEvents.modifyOutputEvent(INGREDIENTS).register(output -> {
            output.accept(ModItems.RUBY);
            output.accept(ModItems.BEAR_FUR);
            output.accept(ModItems.CROCODILE_SCUTE);
            output.accept(ModItems.SOUL_SHARD);
            output.accept(ModItems.BARREL_RUNE);
            output.accept(ModItems.SLOT_RUNE);
        });

        CreativeModeTabEvents.modifyOutputEvent(COMBAT).register(output -> {
            output.accept(ModItems.CROCODILE_CHESTPLATE);
            output.accept(ModItems.WOODEN_BUCKET_HELMET);
            output.accept(ModItems.BARREL_CHESTPLATE);
            output.accept(ModItems.VORAS_BOW);
            output.accept(ModItems.VORAS_TOMBSTONE_SHIELD);
            output.accept(ModItems.PITCHFORK);
            output.accept(ModItems.WOODEN_WHEEL);

            // Claymores
            output.accept(ModItems.IRON_CLAYMORE);
            output.accept(ModItems.GOLDEN_CLAYMORE);
            output.accept(ModItems.DIAMOND_CLAYMORE);
            output.accept(ModItems.NETHERITE_CLAYMORE);
            output.accept(ModItems.RUBY_CLAYMORE);

            // Great Hammers
            output.accept(ModItems.IRON_GREAT_HAMMER);
            output.accept(ModItems.GOLDEN_GREAT_HAMMER);
            output.accept(ModItems.DIAMOND_GREAT_HAMMER);
            output.accept(ModItems.NETHERITE_GREAT_HAMMER);
            output.accept(ModItems.RUBY_GREAT_HAMMER);

            // Maces
            output.accept(ModItems.IRON_MACE);
            output.accept(ModItems.GOLDEN_MACE);
            output.accept(ModItems.DIAMOND_MACE);
            output.accept(ModItems.NETHERITE_MACE);
            output.accept(ModItems.RUBY_MACE);
            output.accept(ModItems.RAGE_GLOVE);
        });

        CreativeModeTabEvents.modifyOutputEvent(TOOLS_AND_UTILITIES).register(output -> {
            output.accept(ModItems.BOOTS_OF_SWIFTNESS);
            output.accept(ModItems.RAGE_GLOVE);
            output.accept(ModItems.TOTEM_OF_KEEPING);
            output.accept(ModItems.BACKPACK);
            output.accept(ModItems.COMMON_TREASURE_BALLOON);
            output.accept(ModItems.UNCOMMON_TREASURE_BALLOON);
            output.accept(ModItems.RARE_TREASURE_BALLOON);
            output.accept(ModItems.EPIC_TREASURE_BALLOON);
            output.accept(ModItems.LEGENDARY_TREASURE_BALLOON);
            output.accept(ModItems.UNKNOWN_TREASURE_BALLOON);
            output.accept(ModItems.BALLOON_CLOCK);
        });
    }
}
