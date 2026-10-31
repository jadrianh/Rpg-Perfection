package com.rpg.registry;

import com.rpg.RpgPerfection;
import com.rpg.block.CrocodileEggBlock;
import com.rpg.cooking.block.BaseCropBlock;
import com.rpg.cooking.block.FruitLeavesBlock;
import com.rpg.cooking.block.GrillBlock;
import com.rpg.cooking.block.TallCropBlock;
import com.rpg.item.RpgItems;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class ModBlocks {

    public static final ResourceKey<Block> TOMATO_CROP_KEY = key("tomato_crop");
    public static final BaseCropBlock TOMATO_CROP = registerBlock(
        TOMATO_CROP_KEY,
        new BaseCropBlock(
            cropProps(TOMATO_CROP_KEY),
            () -> RpgItems.TOMATO_SEEDS,
            () -> RpgItems.TOMATO
        )
    );

    public static final ResourceKey<Block> CHILI_CROP_KEY = key("chili_crop");
    public static final BaseCropBlock CHILI_CROP = registerBlock(
        CHILI_CROP_KEY,
        new BaseCropBlock(
            cropProps(CHILI_CROP_KEY),
            () -> RpgItems.CHILI_SEEDS,
            () -> RpgItems.CHILI
        )
    );

    public static final ResourceKey<Block> LETTUCE_CROP_KEY = key("lettuce_crop");
    public static final BaseCropBlock LETTUCE_CROP = registerBlock(
        LETTUCE_CROP_KEY,
        new BaseCropBlock(
            cropProps(LETTUCE_CROP_KEY),
            () -> RpgItems.LETTUCE_SEEDS,
            () -> RpgItems.LETTUCE
        )
    );

    public static final ResourceKey<Block> EGGPLANT_CROP_KEY = key("eggplant_crop");
    public static final BaseCropBlock EGGPLANT_CROP = registerBlock(
        EGGPLANT_CROP_KEY,
        new BaseCropBlock(
            cropProps(EGGPLANT_CROP_KEY),
            () -> RpgItems.EGGPLANT_SEEDS,
            () -> RpgItems.EGGPLANT
        )
    );

    public static final ResourceKey<Block> ONION_CROP_KEY = key("onion_crop");
    public static final BaseCropBlock ONION_CROP = registerBlock(
        ONION_CROP_KEY,
        new BaseCropBlock(
            cropProps(ONION_CROP_KEY),
            () -> RpgItems.ONION_SEEDS,
            () -> RpgItems.ONION
        )
    );

    public static final ResourceKey<Block> PINEAPPLE_CROP_KEY = key("pineapple_crop");
    public static final BaseCropBlock PINEAPPLE_CROP = registerBlock(
        PINEAPPLE_CROP_KEY,
        new BaseCropBlock(
            cropProps(PINEAPPLE_CROP_KEY),
            () -> RpgItems.PINEAPPLE_SEEDS,
            () -> RpgItems.PINEAPPLE
        )
    );

    public static final ResourceKey<Block> CORN_CROP_KEY = key("corn_crop");
    public static final TallCropBlock CORN_CROP = registerBlock(
        CORN_CROP_KEY,
        new TallCropBlock(
            cropProps(CORN_CROP_KEY),
            () -> RpgItems.CORN_SEEDS,
            () -> RpgItems.CORN
        )
    );

    public static final ResourceKey<Block> ORANGE_BUSH_KEY = key("orange_bush");
    public static final FruitLeavesBlock ORANGE_BUSH = registerBlock(
        ORANGE_BUSH_KEY,
        new FruitLeavesBlock(
            bushProps(ORANGE_BUSH_KEY),
            () -> RpgItems.ORANGE_SEEDS,
            () -> RpgItems.ORANGE
        )
    );

    public static final ResourceKey<Block> BANANA_BUSH_KEY = key("banana_bush");
    public static final FruitLeavesBlock BANANA_BUSH = registerBlock(
        BANANA_BUSH_KEY,
        new FruitLeavesBlock(
            bushProps(BANANA_BUSH_KEY),
            () -> RpgItems.BANANA_SEEDS,
            () -> RpgItems.BANANA
        )
    );

    // --- Estaciones Culinarias y Banquetes ---
    public static final ResourceKey<Block> GRILL_KEY = key("grill");
    public static final GrillBlock GRILL = registerBlock(
        GRILL_KEY,
        new GrillBlock(
            BlockBehaviour.Properties.of()
                .setId(GRILL_KEY)
                .strength(3.5F)
                .sound(SoundType.STONE)
                .lightLevel(state -> state.getValue(GrillBlock.LIT) ? 13 : 0)
        )
    );

    public static final ResourceKey<Block> CROCODILE_EGG_KEY = key("crocodile_egg");
    public static final CrocodileEggBlock CROCODILE_EGG = registerBlock(
        CROCODILE_EGG_KEY,
        new CrocodileEggBlock(
            BlockBehaviour.Properties.of()
                .setId(CROCODILE_EGG_KEY)
                .mapColor(MapColor.SAND)
                .strength(0.5F)
                .sound(SoundType.METAL)
                .randomTicks()
                .noOcclusion()
        )
    );

    private static ResourceKey<Block> key(String name) {
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, name));
    }

    private static BlockBehaviour.Properties cropProps(ResourceKey<Block> key) {
        return BlockBehaviour.Properties.of()
            .setId(key)
            .noCollision()
            .randomTicks()
            .instabreak()
            .sound(SoundType.CROP)
            .pushReaction(PushReaction.POPPED);
    }

    private static BlockBehaviour.Properties bushProps(ResourceKey<Block> key) {
        return BlockBehaviour.Properties.of()
            .setId(key)
            .randomTicks()
            .strength(0.8F)
            .sound(SoundType.GRASS)
            .pushReaction(PushReaction.POPPED)
            .noOcclusion();
    }

    private static <T extends Block> T registerBlock(ResourceKey<Block> key, T block) {
        return Registry.register(BuiltInRegistries.BLOCK, key, block);
    }

    public static void init() {
        RpgPerfection.LOGGER.info("ModBlocks inicializado: 9 bloques de cultivo registrados.");
    }
}
