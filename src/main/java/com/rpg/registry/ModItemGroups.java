package com.rpg.registry;

import com.rpg.RpgPerfection;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.item.RpgItems;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ModItemGroups {

    public static final ResourceKey<CreativeModeTab> ARTIFACTS = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "artifacts")
    );

    public static final CreativeModeTab ARTIFACTS_TAB = FabricCreativeModeTab.builder()
        .icon(() -> createArtifactStack(ModItems.FANG_CHARM, ArtifactRarity.SPECIAL))
        .title(Component.translatable("itemGroup.rpg-perfection.artifacts"))
        .displayItems((params, output) -> {
            // Botas de Rapidez
            for (ArtifactRarity r : ArtifactRarity.values()) {
                output.accept(createArtifactStack(ModItems.BOOTS_OF_SWIFTNESS, r));
            }
            // Guantelete de Furia
            for (ArtifactRarity r : ArtifactRarity.values()) {
                output.accept(createArtifactStack(ModItems.RAGE_GLOVE, r));
            }
            for (ArtifactRarity r : ArtifactRarity.values()) {
                output.accept(createArtifactStack(ModItems.DECOY_DUMMY, r));
            }
            output.accept(createArtifactStack(RpgItems.LOST_SHAFT_CHISEL, ArtifactRarity.UNIQUE));
            for (ArtifactRarity r : ArtifactRarity.values()) {
                output.accept(createArtifactStack(RpgItems.BOTTLE_OF_MAPPLE_SYRUP, r));
            }
            // Amuleto de Colmillo (Todas sus variantes: Common, Rare, Special, Unique)
            for (ArtifactRarity r : ArtifactRarity.values()) {
                output.accept(createArtifactStack(ModItems.FANG_CHARM, r));
            }
            // Máscara del Hambre (Common, Rare, Special)
            output.accept(createArtifactStack(ModItems.MASK_OF_HUNGER, ArtifactRarity.COMMON));
            output.accept(createArtifactStack(ModItems.MASK_OF_HUNGER, ArtifactRarity.RARE));
            output.accept(createArtifactStack(ModItems.MASK_OF_HUNGER, ArtifactRarity.SPECIAL));
            // Lámpara de Vida (Todas sus variantes evolutivas)
            for (ArtifactRarity r : ArtifactRarity.values()) {
                output.accept(createArtifactStack(ModItems.LAMP_OF_LIFE, r));
            }
            // Garra de Cangrejo (Todas sus variantes evolutivas)
            for (ArtifactRarity r : ArtifactRarity.values()) {
                output.accept(createArtifactStack(ModItems.CRAB_CLAW, r));
            }
        })
        .build();

    public static ItemStack createArtifactStack(Item item, ArtifactRarity rarity) {
        ItemStack stack = new ItemStack(item);
        stack.set(ModDataComponents.RARITY, rarity);
        stack.set(ModDataComponents.ARTIFACT_LEVEL, 1);
        stack.set(ModDataComponents.ARTIFACT_XP, 0);
        return stack;
    }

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
        CreativeModeTabEvents.modifyOutputEvent(BUILDING_BLOCKS).register(output -> {
            output.accept(ModItems.SILT_SHINGLES);
            output.accept(ModItems.SILT_SHINGLE_STAIRS);
            output.accept(ModItems.SILT_SHINGLE_SLAB);
            output.accept(ModItems.SILT_SHINGLE_WALL);
            output.accept(ModItems.WHITE_SILT_SHINGLES);
            output.accept(ModItems.ORANGE_SILT_SHINGLES);
            output.accept(ModItems.MAGENTA_SILT_SHINGLES);
            output.accept(ModItems.LIGHT_BLUE_SILT_SHINGLES);
            output.accept(ModItems.YELLOW_SILT_SHINGLES);
            output.accept(ModItems.LIME_SILT_SHINGLES);
            output.accept(ModItems.PINK_SILT_SHINGLES);
            output.accept(ModItems.GRAY_SILT_SHINGLES);
            output.accept(ModItems.LIGHT_GRAY_SILT_SHINGLES);
            output.accept(ModItems.CYAN_SILT_SHINGLES);
            output.accept(ModItems.PURPLE_SILT_SHINGLES);
            output.accept(ModItems.BLUE_SILT_SHINGLES);
            output.accept(ModItems.BROWN_SILT_SHINGLES);
            output.accept(ModItems.GREEN_SILT_SHINGLES);
            output.accept(ModItems.RED_SILT_SHINGLES);
            output.accept(ModItems.BLACK_SILT_SHINGLES);
            output.accept(ModItems.WHITE_SILT_SHINGLE_STAIRS);
            output.accept(ModItems.ORANGE_SILT_SHINGLE_STAIRS);
            output.accept(ModItems.MAGENTA_SILT_SHINGLE_STAIRS);
            output.accept(ModItems.LIGHT_BLUE_SILT_SHINGLE_STAIRS);
            output.accept(ModItems.YELLOW_SILT_SHINGLE_STAIRS);
            output.accept(ModItems.LIME_SILT_SHINGLE_STAIRS);
            output.accept(ModItems.PINK_SILT_SHINGLE_STAIRS);
            output.accept(ModItems.GRAY_SILT_SHINGLE_STAIRS);
            output.accept(ModItems.LIGHT_GRAY_SILT_SHINGLE_STAIRS);
            output.accept(ModItems.CYAN_SILT_SHINGLE_STAIRS);
            output.accept(ModItems.PURPLE_SILT_SHINGLE_STAIRS);
            output.accept(ModItems.BLUE_SILT_SHINGLE_STAIRS);
            output.accept(ModItems.BROWN_SILT_SHINGLE_STAIRS);
            output.accept(ModItems.GREEN_SILT_SHINGLE_STAIRS);
            output.accept(ModItems.RED_SILT_SHINGLE_STAIRS);
            output.accept(ModItems.BLACK_SILT_SHINGLE_STAIRS);
            output.accept(ModItems.WHITE_SILT_SHINGLE_SLAB);
            output.accept(ModItems.ORANGE_SILT_SHINGLE_SLAB);
            output.accept(ModItems.MAGENTA_SILT_SHINGLE_SLAB);
            output.accept(ModItems.LIGHT_BLUE_SILT_SHINGLE_SLAB);
            output.accept(ModItems.YELLOW_SILT_SHINGLE_SLAB);
            output.accept(ModItems.LIME_SILT_SHINGLE_SLAB);
            output.accept(ModItems.PINK_SILT_SHINGLE_SLAB);
            output.accept(ModItems.GRAY_SILT_SHINGLE_SLAB);
            output.accept(ModItems.LIGHT_GRAY_SILT_SHINGLE_SLAB);
            output.accept(ModItems.CYAN_SILT_SHINGLE_SLAB);
            output.accept(ModItems.PURPLE_SILT_SHINGLE_SLAB);
            output.accept(ModItems.BLUE_SILT_SHINGLE_SLAB);
            output.accept(ModItems.BROWN_SILT_SHINGLE_SLAB);
            output.accept(ModItems.GREEN_SILT_SHINGLE_SLAB);
            output.accept(ModItems.RED_SILT_SHINGLE_SLAB);
            output.accept(ModItems.BLACK_SILT_SHINGLE_SLAB);
            output.accept(ModItems.WHITE_SILT_SHINGLE_WALL);
            output.accept(ModItems.ORANGE_SILT_SHINGLE_WALL);
            output.accept(ModItems.MAGENTA_SILT_SHINGLE_WALL);
            output.accept(ModItems.LIGHT_BLUE_SILT_SHINGLE_WALL);
            output.accept(ModItems.YELLOW_SILT_SHINGLE_WALL);
            output.accept(ModItems.LIME_SILT_SHINGLE_WALL);
            output.accept(ModItems.PINK_SILT_SHINGLE_WALL);
            output.accept(ModItems.GRAY_SILT_SHINGLE_WALL);
            output.accept(ModItems.LIGHT_GRAY_SILT_SHINGLE_WALL);
            output.accept(ModItems.CYAN_SILT_SHINGLE_WALL);
            output.accept(ModItems.PURPLE_SILT_SHINGLE_WALL);
            output.accept(ModItems.BLUE_SILT_SHINGLE_WALL);
            output.accept(ModItems.BROWN_SILT_SHINGLE_WALL);
            output.accept(ModItems.GREEN_SILT_SHINGLE_WALL);
            output.accept(ModItems.RED_SILT_SHINGLE_WALL);
            output.accept(ModItems.BLACK_SILT_SHINGLE_WALL);
            output.accept(ModItems.SILT_POT);
            output.accept(ModItems.WHITE_SILT_POT);
            output.accept(ModItems.ORANGE_SILT_POT);
            output.accept(ModItems.MAGENTA_SILT_POT);
            output.accept(ModItems.LIGHT_BLUE_SILT_POT);
            output.accept(ModItems.YELLOW_SILT_POT);
            output.accept(ModItems.LIME_SILT_POT);
            output.accept(ModItems.PINK_SILT_POT);
            output.accept(ModItems.GRAY_SILT_POT);
            output.accept(ModItems.LIGHT_GRAY_SILT_POT);
            output.accept(ModItems.CYAN_SILT_POT);
            output.accept(ModItems.PURPLE_SILT_POT);
            output.accept(ModItems.BLUE_SILT_POT);
            output.accept(ModItems.BROWN_SILT_POT);
            output.accept(ModItems.GREEN_SILT_POT);
            output.accept(ModItems.RED_SILT_POT);
            output.accept(ModItems.BLACK_SILT_POT);
        });
        CreativeModeTabEvents.modifyOutputEvent(BUILDING_BLOCKS).register(output -> {
            output.accept(ModItems.SILT);
            output.accept(ModItems.SILT_BRICKS);
            output.accept(ModItems.SILT_BRICK_STAIRS);
            output.accept(ModItems.SILT_BRICK_SLAB);
            output.accept(ModItems.SILT_BRICK_WALL);
            output.accept(ModItems.MIXED_SILT_BRICKS);
            output.accept(ModItems.CHISELED_SILT_BRICKS);
            output.accept(ModItems.CRACKED_SILT_BRICKS);
            output.accept(ModItems.PACKED_SILT);
            output.accept(ModItems.WHITE_PACKED_SILT);
            output.accept(ModItems.ORANGE_PACKED_SILT);
            output.accept(ModItems.MAGENTA_PACKED_SILT);
            output.accept(ModItems.LIGHT_BLUE_PACKED_SILT);
            output.accept(ModItems.YELLOW_PACKED_SILT);
            output.accept(ModItems.LIME_PACKED_SILT);
            output.accept(ModItems.PINK_PACKED_SILT);
            output.accept(ModItems.GRAY_PACKED_SILT);
            output.accept(ModItems.LIGHT_GRAY_PACKED_SILT);
            output.accept(ModItems.CYAN_PACKED_SILT);
            output.accept(ModItems.PURPLE_PACKED_SILT);
            output.accept(ModItems.BLUE_PACKED_SILT);
            output.accept(ModItems.BROWN_PACKED_SILT);
            output.accept(ModItems.GREEN_PACKED_SILT);
            output.accept(ModItems.RED_PACKED_SILT);
            output.accept(ModItems.BLACK_PACKED_SILT);
            output.accept(ModItems.SILT_BALL);
            output.accept(ModItems.SILT_BRICK);
        });
        CreativeModeTabEvents.modifyOutputEvent(BUILDING_BLOCKS).register(output -> {
            output.accept(ModItems.RHYOLITE);
            output.accept(ModItems.RHYOLITE_STAIRS);
            output.accept(ModItems.RHYOLITE_SLAB);
            output.accept(ModItems.RHYOLITE_WALL);
            output.accept(ModItems.SCHIST);
            output.accept(ModItems.SCHIST_STAIRS);
            output.accept(ModItems.SCHIST_SLAB);
            output.accept(ModItems.SCHIST_WALL);
            output.accept(ModItems.BLOODSTONE);
            output.accept(ModItems.BLOODSTONE_STAIRS);
            output.accept(ModItems.BLOODSTONE_SLAB);
            output.accept(ModItems.BLOODSTONE_WALL);
            output.accept(ModItems.POLISHED_RHYOLITE);
            output.accept(ModItems.POLISHED_RHYOLITE_STAIRS);
            output.accept(ModItems.POLISHED_RHYOLITE_SLAB);
            output.accept(ModItems.POLISHED_RHYOLITE_BRICKS);
            output.accept(ModItems.POLISHED_RHYOLITE_BRICK_STAIRS);
            output.accept(ModItems.POLISHED_RHYOLITE_BRICK_SLAB);
            output.accept(ModItems.POLISHED_RHYOLITE_BRICK_WALL);
            output.accept(ModItems.CRACKED_POLISHED_RHYOLITE_BRICKS);
            output.accept(ModItems.POLISHED_SCHIST);
            output.accept(ModItems.POLISHED_SCHIST_STAIRS);
            output.accept(ModItems.POLISHED_SCHIST_SLAB);
            output.accept(ModItems.POLISHED_SCHIST_BRICKS);
            output.accept(ModItems.POLISHED_SCHIST_BRICK_STAIRS);
            output.accept(ModItems.POLISHED_SCHIST_BRICK_SLAB);
            output.accept(ModItems.POLISHED_SCHIST_BRICK_WALL);
            output.accept(ModItems.CRACKED_POLISHED_SCHIST_BRICKS);
            output.accept(ModItems.POLISHED_BLOODSTONE);
            output.accept(ModItems.POLISHED_BLOODSTONE_STAIRS);
            output.accept(ModItems.POLISHED_BLOODSTONE_SLAB);
            output.accept(ModItems.POLISHED_BLOODSTONE_BRICKS);
            output.accept(ModItems.POLISHED_BLOODSTONE_BRICK_STAIRS);
            output.accept(ModItems.POLISHED_BLOODSTONE_BRICK_SLAB);
            output.accept(ModItems.POLISHED_BLOODSTONE_BRICK_WALL);
            output.accept(ModItems.CRACKED_POLISHED_BLOODSTONE_BRICKS);
            output.accept(ModItems.QUARTZ_COLUMN);
            output.accept(ModItems.STONE_COLUMN);
            output.accept(ModItems.DEEPSLATE_COLUMN);
            output.accept(ModItems.BLACKSTONE_COLUMN);
            output.accept(ModItems.COPPER_PILLAR);
            output.accept(ModItems.EXPOSED_COPPER_PILLAR);
            output.accept(ModItems.WEATHERED_COPPER_PILLAR);
            output.accept(ModItems.OXIDIZED_COPPER_PILLAR);
            output.accept(ModItems.WAXED_COPPER_PILLAR);
            output.accept(ModItems.WAXED_EXPOSED_COPPER_PILLAR);
            output.accept(ModItems.WAXED_WEATHERED_COPPER_PILLAR);
            output.accept(ModItems.WAXED_OXIDIZED_COPPER_PILLAR);
            output.accept(ModItems.POLISHED_BASALT_BRICKS);
            output.accept(ModItems.SMOOTH_BASALT_BRICKS);
            output.accept(ModItems.SMOOTH_BASALT_BRICK_STAIRS);
            output.accept(ModItems.SMOOTH_BASALT_BRICK_SLAB);
            output.accept(ModItems.SMOOTH_BASALT_BRICK_WALL);
            output.accept(ModItems.CHISELED_SMOOTH_BASALT_BRICKS);
            output.accept(ModItems.CALCITE_STAIRS);
            output.accept(ModItems.CALCITE_SLAB);
            output.accept(ModItems.CALCITE_WALL);
            output.accept(ModItems.POLISHED_CALCITE);
            output.accept(ModItems.POLISHED_CALCITE_STAIRS);
            output.accept(ModItems.POLISHED_CALCITE_SLAB);
            output.accept(ModItems.POLISHED_CALCITE_BRICKS);
            output.accept(ModItems.POLISHED_CALCITE_BRICK_STAIRS);
            output.accept(ModItems.POLISHED_CALCITE_BRICK_SLAB);
            output.accept(ModItems.POLISHED_CALCITE_BRICK_WALL);
            output.accept(ModItems.CRACKED_POLISHED_CALCITE_BRICKS);
            output.accept(ModItems.TUFF_STAIRS);
            output.accept(ModItems.TUFF_SLAB);
            output.accept(ModItems.TUFF_WALL);
            output.accept(ModItems.POLISHED_TUFF);
            output.accept(ModItems.POLISHED_TUFF_STAIRS);
            output.accept(ModItems.POLISHED_TUFF_SLAB);
            output.accept(ModItems.POLISHED_TUFF_BRICKS);
            output.accept(ModItems.POLISHED_TUFF_BRICK_STAIRS);
            output.accept(ModItems.POLISHED_TUFF_BRICK_SLAB);
            output.accept(ModItems.POLISHED_TUFF_BRICK_WALL);
            output.accept(ModItems.CRACKED_POLISHED_TUFF_BRICKS);
            output.accept(ModItems.MIXED_BRICKS);
            output.accept(ModItems.CHISELED_BRICKS);
            output.accept(ModItems.CRACKED_BRICKS);
            output.accept(ModItems.MOSSY_BRICKS);
            output.accept(ModItems.MOSSY_BRICK_STAIRS);
            output.accept(ModItems.MOSSY_BRICK_SLAB);
            output.accept(ModItems.MOSSY_BRICK_WALL);
            output.accept(ModItems.GRAVEL_BRICKS);
            output.accept(ModItems.GRAVEL_BRICK_STAIRS);
            output.accept(ModItems.GRAVEL_BRICK_SLAB);
            output.accept(ModItems.GRAVEL_BRICK_WALL);
            output.accept(ModItems.SMOOTH_STONE_BRICKS);
            output.accept(ModItems.SMOOTH_STONE_BRICK_STAIRS);
            output.accept(ModItems.SMOOTH_STONE_BRICK_SLAB);
            output.accept(ModItems.SMOOTH_STONE_BRICK_WALL);
            output.accept(ModItems.COBBLESTONE_BRICKS);
            output.accept(ModItems.COBBLESTONE_BRICK_STAIRS);
            output.accept(ModItems.COBBLESTONE_BRICK_SLAB);
            output.accept(ModItems.COBBLESTONE_BRICK_WALL);
            output.accept(ModItems.CRACKED_COBBLESTONE_BRICKS);
            output.accept(ModItems.MOSSY_COBBLESTONE_BRICKS);
            output.accept(ModItems.MOSSY_COBBLESTONE_BRICK_STAIRS);
            output.accept(ModItems.MOSSY_COBBLESTONE_BRICK_SLAB);
            output.accept(ModItems.MOSSY_COBBLESTONE_BRICK_WALL);
            output.accept(ModItems.TWISTING_POLISHED_BLACKSTONE_BRICKS);
            output.accept(ModItems.TWISTING_POLISHED_BLACKSTONE_BRICK_STAIRS);
            output.accept(ModItems.TWISTING_POLISHED_BLACKSTONE_BRICK_SLAB);
            output.accept(ModItems.TWISTING_POLISHED_BLACKSTONE_BRICK_WALL);
            output.accept(ModItems.WEEPING_POLISHED_BLACKSTONE_BRICKS);
            output.accept(ModItems.WEEPING_POLISHED_BLACKSTONE_BRICK_STAIRS);
            output.accept(ModItems.WEEPING_POLISHED_BLACKSTONE_BRICK_SLAB);
            output.accept(ModItems.WEEPING_POLISHED_BLACKSTONE_BRICK_WALL);
            output.accept(ModItems.OAK_TABLE);
            output.accept(ModItems.SPRUCE_TABLE);
            output.accept(ModItems.BIRCH_TABLE);
            output.accept(ModItems.JUNGLE_TABLE);
            output.accept(ModItems.ACACIA_TABLE);
            output.accept(ModItems.DARK_OAK_TABLE);
            output.accept(ModItems.MANGROVE_TABLE);
            output.accept(ModItems.CHERRY_TABLE);
            output.accept(ModItems.BAMBOO_TABLE);
            output.accept(ModItems.CRIMSON_TABLE);
            output.accept(ModItems.WARPED_TABLE);
            output.accept(ModItems.BAMBOO_THATCH);
            output.accept(ModItems.BAMBOO_THATCH_SLAB);
            output.accept(ModItems.BAMBOO_MAT);
            output.accept(ModItems.POLISHED_AMETHYST);
            output.accept(ModItems.CUT_AMETHYST);
            output.accept(ModItems.CRIMSON_SHROOMLAMP);
            output.accept(ModItems.WARPED_SHROOMLAMP);
            output.accept(ModItems.COMPACTED_DRIPSTONE);
            output.accept(ModItems.ROCKY_DIRT);
        });
        // Registrar pestaña dedicada de artefactos
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ARTIFACTS, ARTIFACTS_TAB);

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
            output.accept(com.rpg.caves.registry.IceCaveItems.ICE_CABBAGE);
            output.accept(com.rpg.caves.registry.IceCaveItems.YAK_MEAT);
            output.accept(com.rpg.caves.registry.IceCaveItems.COOKED_YAK_MEAT);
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

            // Prisma Craft Foods
            output.accept(ModItems.CRAB_MEAT);
            output.accept(ModItems.CRAB_STICK);
            output.accept(ModItems.SEAFOOD_SOUP);
            output.accept(ModItems.ECHINUS);
            output.accept(ModItems.MARINE_JELLY);
        });

        // Bloques funcionales (Parrilla y Capullo de Voras)
        CreativeModeTabEvents.modifyOutputEvent(FUNCTIONAL_BLOCKS).register(output -> {
            output.accept(ModItems.GRILL);
            output.accept(ModItems.VORAS_COCOON);
            output.accept(ModItems.VORAS_WEB1_BLOCK);
            output.accept(ModItems.DUNGEON_GATEWAY);
            output.accept(ModItems.BAOBAB_PAPER_LANTERN);
            output.accept(ModItems.ACACIA_PAPER_LANTERN);
            output.accept(ModItems.BAMBOO_PAPER_LANTERN);
            output.accept(ModItems.BIRCH_PAPER_LANTERN);
            output.accept(ModItems.CHERRY_PAPER_LANTERN);
            output.accept(ModItems.DARK_OAK_PAPER_LANTERN);
            output.accept(ModItems.JUNGLE_PAPER_LANTERN);
            output.accept(ModItems.MANGROVE_PAPER_LANTERN);
            output.accept(ModItems.OAK_PAPER_LANTERN);
            output.accept(ModItems.SPRUCE_PAPER_LANTERN);
            output.accept(ModItems.PALM_PAPER_LANTERN);
            output.accept(ModItems.BAOBAB_FENCE_GATE);
            output.accept(ModItems.PALM_FENCE_GATE);
            output.accept(ModItems.BAOBAB_DOOR);
            output.accept(ModItems.BAOBAB_TRAPDOOR);
            output.accept(ModItems.SAFE);
            output.accept(ModItems.SCONCE);
            output.accept(ModItems.SOUL_SCONCE);
            output.accept(ModItems.COPPER_SCONCE);
            output.accept(ModItems.EXPOSED_COPPER_SCONCE);
            output.accept(ModItems.WEATHERED_COPPER_SCONCE);
            output.accept(ModItems.OXIDIZED_COPPER_SCONCE);
            output.accept(ModItems.SCONCE_LEVER);
            output.accept(ModItems.STONE_LAMP);
            output.accept(ModItems.DEEPSLATE_LAMP);
            output.accept(ModItems.BLACKSTONE_LAMP);
            output.accept(ModItems.END_STONE_LAMP);
            output.accept(ModItems.CANDELABRA);
            output.accept(ModItems.GOLD_CANDELABRA);
            output.accept(ModItems.IRON_GATE);
            output.accept(ModItems.BOOK_PILE);
            output.accept(ModItems.ROPE);
            output.accept(ModItems.GOLDEN_LADDER);

            // Prisma Craft Functional Blocks
            output.accept(ModItems.GLOW_TORCH);
            output.accept(ModItems.FISHTRAP);
            output.accept(ModItems.FISH_STANDER);

            // Glazed Terracotta Decorated Pots
            output.accept(ModItems.WHITE_GLAZED_DECORATED_POT);
            output.accept(ModItems.ORANGE_GLAZED_DECORATED_POT);
            output.accept(ModItems.MAGENTA_GLAZED_DECORATED_POT);
            output.accept(ModItems.LIGHT_BLUE_GLAZED_DECORATED_POT);
            output.accept(ModItems.YELLOW_GLAZED_DECORATED_POT);
            output.accept(ModItems.LIME_GLAZED_DECORATED_POT);
            output.accept(ModItems.PINK_GLAZED_DECORATED_POT);
            output.accept(ModItems.GRAY_GLAZED_DECORATED_POT);
            output.accept(ModItems.LIGHT_GRAY_GLAZED_DECORATED_POT);
            output.accept(ModItems.CYAN_GLAZED_DECORATED_POT);
            output.accept(ModItems.PURPLE_GLAZED_DECORATED_POT);
            output.accept(ModItems.BLUE_GLAZED_DECORATED_POT);
            output.accept(ModItems.BROWN_GLAZED_DECORATED_POT);
            output.accept(ModItems.GREEN_GLAZED_DECORATED_POT);
            output.accept(ModItems.RED_GLAZED_DECORATED_POT);
            output.accept(ModItems.BLACK_GLAZED_DECORATED_POT);

            // Material Decorated Pots
            output.accept(ModItems.NETHER_BRICK_DECORATED_POT);
            output.accept(ModItems.PRISMARINE_DECORATED_POT);
            output.accept(ModItems.RESIN_BRICK_DECORATED_POT);
        });

        // Semillas y plantones ÚNICAMENTE en Bloques Naturales (comportamiento idéntico a Vanilla: trigo, saplings, etc.)
        CreativeModeTabEvents.modifyOutputEvent(NATURAL_BLOCKS).register(output -> {
            output.accept(ModItems.WILD_FLAX);
            output.accept(ModItems.BEACH_GRASS);
            output.accept(ModItems.TALL_BEACH_GRASS);
            output.accept(ModItems.DRY_GRASS);
            output.accept(ModItems.TALL_DRY_GRASS);
            output.accept(ModItems.DRY_BUSH);
            output.accept(ModItems.TALL_DRY_BUSH);
            output.accept(ModItems.ORANGE_MYCENA);
            output.accept(ModItems.TALL_ORANGE_MYCENA);
            output.accept(ModItems.CATTAIL);
            output.accept(ModItems.LOTUS_PAD);
            output.accept(ModItems.PINK_LOTUS);
            output.accept(ModItems.PURPLE_LOTUS);
            output.accept(ModItems.WHITE_LOTUS);
            output.accept(ModItems.SMALL_LILY);
            output.accept(ModItems.FLAX_SEEDS);
            output.accept(ModItems.FLAX);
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
            output.accept(ModItems.PALM_LOG);
            output.accept(ModItems.PALM_LEAVES);
            output.accept(ModItems.PALM_SAPLING);
            output.accept(ModItems.PALM_CROWN);
            output.accept(ModItems.RUBY_ORE);
            output.accept(ModItems.DEEPSLATE_RUBY_ORE);
            output.accept(ModItems.LIMESTONE_RUBY_ORE);
            output.accept(ModItems.LIMESTONE_QUARTZ_ORE);
            output.accept(ModItems.PLATINUM_ORE);
            output.accept(ModItems.DEEPSLATE_PLATINUM_ORE);
            output.accept(ModItems.CALCITE_PLATINUM_ORE);
            output.accept(ModItems.RED_POPLAR_MOSS);
            output.accept(ModItems.ORANGE_POPLAR_MOSS);

            // Flora y Naturaleza de Cuevas Heladas (Ice Cave)
            output.accept(com.rpg.caves.registry.IceCaveItems.ICE_CABBAGE_SEEDS);
            output.accept(com.rpg.caves.registry.IceCaveItems.SNOWY_BUSH);
            output.accept(com.rpg.caves.registry.IceCaveItems.SNOWY_GRASS);
            output.accept(com.rpg.caves.registry.IceCaveItems.ICICLE);
            for (com.rpg.treasure.TreasureChestVariant variant : com.rpg.treasure.TreasureChestVariant.values()) {
                output.accept(com.rpg.treasure.item.TreasureChestBlockItem.createStack(ModBlocks.TREASURE_CHEST, variant));
            }

            // Flora, Terreno y Bloques de Desert Caves (Eternal Caves)
            output.accept(ModItems.LIMESTONE);
            output.accept(ModItems.WET_SAND);
            output.accept(ModItems.SAND_LAYER);
            output.accept(ModItems.QUICKSAND);
            output.accept(ModItems.FALLING_SAND);
            output.accept(ModItems.BULBOUS_CACTUS);
            output.accept(ModItems.SAGUARO_CACTUS);
            output.accept(ModItems.GLOWROOT);
            output.accept(ModItems.PALM_BUSH);
            output.accept(ModItems.ARID_BUSH);
        });

        // Bloques de Construcción
        CreativeModeTabEvents.modifyOutputEvent(BUILDING_BLOCKS).register(output -> {
            output.accept(ModItems.RUBY_BLOCK);
            output.accept(ModItems.PLATINUM_BLOCK);
            output.accept(ModItems.PLATINUM_BRICKS);
            output.accept(ModItems.PLATINUM_PILLAR);
            output.accept(com.rpg.caves.registry.IceCaveItems.PACKED_ICE_BRICKS);
            output.accept(com.rpg.caves.registry.IceCaveItems.PACKED_ICE_BRICKS_SLAB);
            output.accept(com.rpg.caves.registry.IceCaveItems.PACKED_ICE_BRICKS_STAIRS);
            output.accept(com.rpg.caves.registry.IceCaveItems.PACKED_ICE_BRICKS_WALL);
            output.accept(com.rpg.caves.registry.IceCaveItems.CHISELED_PACKED_ICE);
            output.accept(com.rpg.caves.registry.IceCaveItems.CUT_PACKED_ICE);
            output.accept(com.rpg.caves.registry.IceCaveItems.POLISHED_PACKED_ICE);
            output.accept(com.rpg.caves.registry.IceCaveItems.POLISHED_PACKED_ICE_SLAB);
            output.accept(com.rpg.caves.registry.IceCaveItems.POLISHED_PACKED_ICE_STAIRS);
            output.accept(com.rpg.caves.registry.IceCaveItems.POLISHED_PACKED_ICE_WALL);
            output.accept(ModItems.BAOBAB_LOG);
            output.accept(ModItems.STRIPPED_BAOBAB_LOG);
            output.accept(ModItems.BAOBAB_WOOD);
            output.accept(ModItems.STRIPPED_BAOBAB_WOOD);
            output.accept(ModItems.BAOBAB_PLANKS);
            output.accept(ModItems.BAOBAB_BEAM);
            output.accept(ModItems.BAOBAB_STAIRS);
            output.accept(ModItems.BAOBAB_SLAB);
            output.accept(ModItems.BAOBAB_FENCE);
            output.accept(ModItems.BAOBAB_FENCE_GATE);
            output.accept(ModItems.BAOBAB_DOOR);
            output.accept(ModItems.BAOBAB_TRAPDOOR);
            output.accept(ModItems.BAOBAB_PRESSURE_PLATE);
            output.accept(ModItems.BAOBAB_BUTTON);
            output.accept(ModItems.PALM_LOG);
            output.accept(ModItems.STRIPPED_PALM_LOG);
            output.accept(ModItems.PALM_WOOD);
            output.accept(ModItems.STRIPPED_PALM_WOOD);
            output.accept(ModItems.PALM_PLANKS);
            output.accept(ModItems.VERTICAL_PALM_PLANKS);
            output.accept(ModItems.PALM_BEAM);
            output.accept(ModItems.PALM_CROWN);
            output.accept(ModItems.PALM_STAIRS);
            output.accept(ModItems.PALM_SLAB);
            output.accept(ModItems.PALM_FENCE);
            output.accept(ModItems.PALM_FENCE_GATE);
            output.accept(ModItems.PALM_PAPER_LANTERN);
            output.accept(ModItems.ACACIA_CARVED_PLANKS);
            output.accept(ModItems.BAOBAB_CARVED_PLANKS);
            output.accept(ModItems.BIRCH_CARVED_PLANKS);
            output.accept(ModItems.CHERRY_CARVED_PLANKS);
            output.accept(ModItems.CRIMSON_CARVED_PLANKS);
            output.accept(ModItems.DARK_OAK_CARVED_PLANKS);
            output.accept(ModItems.JUNGLE_CARVED_PLANKS);
            output.accept(ModItems.MANGROVE_CARVED_PLANKS);
            output.accept(ModItems.OAK_CARVED_PLANKS);
            output.accept(ModItems.SPRUCE_CARVED_PLANKS);
            output.accept(ModItems.WARPED_CARVED_PLANKS);
            output.accept(ModItems.GOLDEN_LADDER);

            // Prisma Craft Building Blocks
            output.accept(ModItems.DARK_PRISMARINE_COLUMN);
            output.accept(ModItems.CHISELED_PRISMARINE);
            output.accept(ModItems.JELLY_BLOCK);
        });

        // Bloques de Redstone
        CreativeModeTabEvents.modifyOutputEvent(REDSTONE_BLOCKS).register(output -> {
            output.accept(ModItems.BAOBAB_PRESSURE_PLATE);
            output.accept(ModItems.BAOBAB_BUTTON);
            output.accept(ModItems.BAOBAB_DOOR);
            output.accept(ModItems.BAOBAB_TRAPDOOR);
            output.accept(ModItems.BAOBAB_FENCE_GATE);
            output.accept(ModItems.PALM_FENCE_GATE);
            output.accept(ModItems.SCONCE_LEVER);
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
            output.accept(ModItems.BLACK_BEAR_SPAWN_EGG);
            output.accept(ModItems.ICE_GOLEM_SPAWN_EGG);
            output.accept(ModItems.SAND_GOLEM_SPAWN_EGG);
            output.accept(ModItems.WEREWOLF_SPAWN_EGG);
            output.accept(ModItems.DRAGULLAGER_SPAWN_EGG);
            output.accept(ModItems.CRAB_SPAWN_EGG);
            output.accept(ModItems.JELLYFISH_SPAWN_EGG);
            output.accept(ModItems.TIDEGUARD_SPAWN_EGG);
            output.accept(ModItems.ZOMBEE_SPAWN_EGG);
            output.accept(ModItems.RAT_SPAWN_EGG);
            output.accept(ModItems.DEEPER_SPAWN_EGG);
            output.accept(ModItems.EVENDEEPER_SPAWN_EGG);
            output.accept(ModItems.GOBLIN_SPAWN_EGG);
            output.accept(ModItems.SPEAR_GOBLIN_SPAWN_EGG);
            output.accept(ModItems.GOBLIN_RANGER_SPAWN_EGG);
            output.accept(ModItems.BOMBER_GOBLIN_SPAWN_EGG);
            output.accept(ModItems.WANDERING_EYE_SPAWN_EGG);
            output.accept(ModItems.ORC_SPAWN_EGG);
            output.accept(com.rpg.caves.registry.DesertCaveItems.DESERT_CREEPER_SPAWN_EGG);
            output.accept(com.rpg.caves.registry.IceCaveItems.SNOWY_CREEPER_SPAWN_EGG);
            output.accept(com.rpg.caves.registry.IceCaveItems.BLEAK_ZOMBIE_SPAWN_EGG);
            output.accept(com.rpg.caves.registry.IceCaveItems.PALE_SPIDER_SPAWN_EGG);
            output.accept(com.rpg.caves.registry.IceCaveItems.YAK_SPAWN_EGG);
        });

        CreativeModeTabEvents.modifyOutputEvent(INGREDIENTS).register(output -> {
            output.accept(ModItems.RUBY);
            output.accept(ModItems.RAW_PLATINUM);
            output.accept(ModItems.RAW_PLATINUM_INGOT);
            output.accept(ModItems.PLATINUM_INGOT);
            output.accept(ModItems.BEAR_FUR);
            output.accept(ModItems.BLACK_BEAR_FUR);
            output.accept(ModItems.CROCODILE_SCUTE);
            output.accept(ModItems.SOUL_SHARD);
            output.accept(ModItems.SOUL_FRAGMENT);
            output.accept(ModItems.SOUL_CRYSTAL);
            output.accept(ModItems.BARREL_RUNE);
            output.accept(ModItems.SLOT_RUNE);
            output.accept(ModItems.ICE_FRAGMENT);
            output.accept(ModItems.ICE_RUNE);
            output.accept(ModItems.FIRE_RUNE);
            output.accept(ModItems.TATTERED_TOME);
            output.accept(ModItems.SOLID_EXPERIENCE);

            // Prisma Craft Ingredients
            output.accept(ModItems.DARK_PRISMARINE_SHARD);
            output.accept(ModItems.PEARL);
            output.accept(ModItems.PEARL_POWDER);
            output.accept(ModItems.STONE_OF_LIFE);
            output.accept(ModItems.SEA_URCHIN_SPINES);

            // Pottery Sherds - Nether Brick
            output.accept(ModItems.ARMOR_POTTERY_SHERD);
            output.accept(ModItems.BEAST_POTTERY_SHERD);
            output.accept(ModItems.CORE_POTTERY_SHERD);
            output.accept(ModItems.CROP_POTTERY_SHERD);
            output.accept(ModItems.DETECTION_POTTERY_SHERD);
            output.accept(ModItems.ESCAPE_POTTERY_SHERD);
            output.accept(ModItems.FLAME_POTTERY_SHERD);
            output.accept(ModItems.HORROR_POTTERY_SHERD);
            output.accept(ModItems.HUNTER_POTTERY_SHERD);
            output.accept(ModItems.MOLTEN_POTTERY_SHERD);
            output.accept(ModItems.MOUNT_POTTERY_SHERD);
            output.accept(ModItems.PORTAL_POTTERY_SHERD);
            output.accept(ModItems.RANGER_POTTERY_SHERD);
            output.accept(ModItems.RICHES_POTTERY_SHERD);
            output.accept(ModItems.SORROW_POTTERY_SHERD);
            output.accept(ModItems.SPIRIT_POTTERY_SHERD);
            output.accept(ModItems.STAR_POTTERY_SHERD);
            output.accept(ModItems.SWIRL_POTTERY_SHERD);

            // Pottery Sherds - Prismarine
            output.accept(ModItems.ARTIFACT_POTTERY_SHERD);
            output.accept(ModItems.CATCH_POTTERY_SHERD);
            output.accept(ModItems.IDOL_POTTERY_SHERD);
            output.accept(ModItems.INK_POTTERY_SHERD);
            output.accept(ModItems.PICKLE_POTTERY_SHERD);
            output.accept(ModItems.PROTECTOR_POTTERY_SHERD);
            output.accept(ModItems.REEF_POTTERY_SHERD);
            output.accept(ModItems.SHELL_POTTERY_SHERD);
            output.accept(ModItems.TURTLE_POTTERY_SHERD);
            output.accept(ModItems.VOYAGER_POTTERY_SHERD);

            // Pottery Sherds - Resin Brick
            output.accept(ModItems.AWAKEN_POTTERY_SHERD);
            output.accept(ModItems.BLIGHT_POTTERY_SHERD);
            output.accept(ModItems.LINK_POTTERY_SHERD);
            output.accept(ModItems.MOON_POTTERY_SHERD);
            output.accept(ModItems.SHADE_POTTERY_SHERD);
            output.accept(ModItems.SLUMBER_POTTERY_SHERD);
            output.accept(ModItems.STARE_POTTERY_SHERD);
            output.accept(ModItems.WATCHER_POTTERY_SHERD);
        });

        CreativeModeTabEvents.modifyOutputEvent(COMBAT).register(output -> {
            output.accept(ModItems.CROCODILE_CHESTPLATE);
            output.accept(ModItems.WOODEN_BUCKET_HELMET);
            output.accept(ModItems.BARREL_CHESTPLATE);
            output.accept(ModItems.VORAS_BOW);
            output.accept(ModItems.VORAS_TOMBSTONE_SHIELD);
            output.accept(ModItems.PITCHFORK);
            output.accept(ModItems.WOODEN_WHEEL);
            output.accept(ModItems.HARPOON);

            // Armaduras de temperatura (Goat Fur / Hoglin Hide)
            output.accept(ModItems.GOAT_FUR);
            output.accept(ModItems.GOAT_FUR_HELMET);
            output.accept(ModItems.GOAT_FUR_CHESTPLATE);
            output.accept(ModItems.GOAT_FUR_LEGGINGS);
            output.accept(ModItems.GOAT_FUR_BOOTS);
            output.accept(ModItems.HOGLIN_HIDE);
            output.accept(ModItems.HOGLIN_HELMET);
            output.accept(ModItems.HOGLIN_CHESTPLATE);
            output.accept(ModItems.HOGLIN_LEGGINGS);
            output.accept(ModItems.HOGLIN_BOOTS);

            // Armaduras de Prismarina (Base y Endurecida)
            output.accept(ModItems.PRISMARINE_HELMET);
            output.accept(ModItems.PRISMARINE_CHESTPLATE);
            output.accept(ModItems.PRISMARINE_LEGGINGS);
            output.accept(ModItems.PRISMARINE_BOOTS);
            output.accept(ModItems.HARDENED_PRISMARINE_HELMET);
            output.accept(ModItems.HARDENED_PRISMARINE_CHESTPLATE);
            output.accept(ModItems.HARDENED_PRISMARINE_LEGGINGS);
            output.accept(ModItems.HARDENED_PRISMARINE_BOOTS);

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
        });

        CreativeModeTabEvents.modifyOutputEvent(BUILDING_BLOCKS).register(output -> {
            output.accept(ModItems.ADVENTURERS_BELONGINGS_ITEM);
            output.accept(ModItems.APPLE_SACK_ITEM);
            output.accept(ModItems.BOARD_ITEM);
            output.accept(ModItems.BOTTLES_ITEM);
            output.accept(ModItems.CRATE_ITEM);
            output.accept(ModItems.CRATE_1_ITEM);
            output.accept(ModItems.CRATE_2_ITEM);
            output.accept(ModItems.DOUBLE_PALLET_ITEM);
            output.accept(ModItems.FANCY_CHAIR_ITEM);
            output.accept(ModItems.FANCY_TABLE_ITEM);
            output.accept(ModItems.OPEN_SACK_ITEM);
            output.accept(ModItems.SACK_ITEM);
            output.accept(ModItems.WINE_BOTTLE_ITEM);
            output.accept(ModItems.WOODEN_BENCH_ITEM);
            output.accept(ModItems.LAMPPOST_ITEM);
            output.accept(ModItems.BANNER_ITEM);
        });

        CreativeModeTabEvents.modifyOutputEvent(TOOLS_AND_UTILITIES).register(output -> {
            output.accept(ModItems.KEY);
            output.accept(ModItems.STRONGHOLD_KEY);
            output.accept(ModItems.DRAGON_KEY);
            output.accept(ModItems.MANSION_KEY);
            output.accept(ModItems.RAVAGER_KEY);
            output.accept(ModItems.BLOODY_TEAR);
            output.accept(ModItems.EXPERIENCE_TOME);
            output.accept(ModItems.BACKPACK);
            output.accept(ModItems.SATCHEL);
            output.accept(ModItems.COMMON_TREASURE_BALLOON);
            output.accept(ModItems.UNCOMMON_TREASURE_BALLOON);
            output.accept(ModItems.RARE_TREASURE_BALLOON);
            output.accept(ModItems.EPIC_TREASURE_BALLOON);
            output.accept(ModItems.LEGENDARY_TREASURE_BALLOON);
            output.accept(ModItems.UNKNOWN_TREASURE_BALLOON);
            output.accept(ModItems.BALLOON_CLOCK);
            output.accept(ModItems.GOLD_BUCKET);
            output.accept(ModItems.RUBY_PICKAXE);

            // Prisma Craft Consumables / Utilities
            output.accept(ModItems.LIFE_CRYSTAL);
            output.accept(ModItems.JAR_WITH_EXP);
            output.accept(ModItems.FISHER_HAT);
        });
        CreativeModeTabEvents.modifyOutputEvent(BUILDING_BLOCKS).register(output -> {
            output.accept(ModItems.ACACIA_BEAM_ITEM);
            output.accept(ModItems.BIRCH_BEAM_ITEM);
            output.accept(ModItems.CHERRY_BEAM_ITEM);
            output.accept(ModItems.DARK_OAK_BEAM_ITEM);
            output.accept(ModItems.JUNGLE_BEAM_ITEM);
            output.accept(ModItems.MANGROVE_BEAM_ITEM);
            output.accept(ModItems.OAK_BEAM_ITEM);
            output.accept(ModItems.SPRUCE_BEAM_ITEM);
        });

    }
}
