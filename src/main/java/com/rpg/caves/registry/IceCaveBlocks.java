package com.rpg.caves.registry;

import com.rpg.RpgPerfection;
import com.rpg.block.ModStairBlock;
import com.rpg.caves.block.FrozenTreasureChestBlock;
import com.rpg.caves.block.IceCabbageBlock;
import com.rpg.caves.block.IcicleBlock;
import com.rpg.caves.block.SnowyBushBlock;
import com.rpg.caves.block.SnowyGrassBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class IceCaveBlocks {

    // --- Flora y Elementos Naturales ---
    public static final ResourceKey<Block> ICE_CABBAGE_KEY = key("ice_cabbage");
    public static final IceCabbageBlock ICE_CABBAGE = register(
        ICE_CABBAGE_KEY,
        new IceCabbageBlock(
            cropProps(ICE_CABBAGE_KEY).lightLevel(state -> state.getValue(IceCabbageBlock.AGE) == 3 ? 6 : 4),
            () -> IceCaveItems.ICE_CABBAGE_SEEDS,
            () -> IceCaveItems.ICE_CABBAGE
        )
    );

    public static final ResourceKey<Block> SNOWY_BUSH_KEY = key("snowy_bush");
    public static final SnowyBushBlock SNOWY_BUSH = register(
        SNOWY_BUSH_KEY,
        new SnowyBushBlock(bushProps(SNOWY_BUSH_KEY))
    );

    public static final ResourceKey<Block> SNOWY_GRASS_KEY = key("snowy_grass");
    public static final SnowyGrassBlock SNOWY_GRASS = register(
        SNOWY_GRASS_KEY,
        new SnowyGrassBlock(bushProps(SNOWY_GRASS_KEY))
    );

    public static final ResourceKey<Block> ICICLE_KEY = key("icicle");
    public static final IcicleBlock ICICLE = register(
        ICICLE_KEY,
        new IcicleBlock(
            net.minecraft.world.level.block.Blocks.PACKED_ICE.defaultBlockState(),
            BlockBehaviour.Properties.of()
                .setId(ICICLE_KEY)
                .mapColor(MapColor.ICE)
                .forceSolidOn()
                .noOcclusion()
                .sound(SoundType.GLASS)
                .randomTicks()
                .strength(1.5F)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> FROZEN_TREASURE_CHEST_KEY = key("frozen_treasure_chest");
    public static final FrozenTreasureChestBlock FROZEN_TREASURE_CHEST = register(
        FROZEN_TREASURE_CHEST_KEY,
        new FrozenTreasureChestBlock(
            BlockBehaviour.Properties.of()
                .setId(FROZEN_TREASURE_CHEST_KEY)
                .strength(2.5F, 5.0F)
                .sound(SoundType.WOOD)
                .lightLevel(state -> 6)
                .noOcclusion()
        )
    );

    // --- Set de Construcción de Hielo Embalado (Packed Ice Set) ---
    public static final ResourceKey<Block> PACKED_ICE_BRICKS_KEY = key("packed_ice_bricks");
    public static final Block PACKED_ICE_BRICKS = register(
        PACKED_ICE_BRICKS_KEY,
        new Block(iceProps(PACKED_ICE_BRICKS_KEY))
    );

    public static final ResourceKey<Block> PACKED_ICE_BRICKS_SLAB_KEY = key("packed_ice_bricks_slab");
    public static final SlabBlock PACKED_ICE_BRICKS_SLAB = register(
        PACKED_ICE_BRICKS_SLAB_KEY,
        new SlabBlock(iceProps(PACKED_ICE_BRICKS_SLAB_KEY))
    );

    public static final ResourceKey<Block> PACKED_ICE_BRICKS_STAIRS_KEY = key("packed_ice_bricks_stairs");
    public static final ModStairBlock PACKED_ICE_BRICKS_STAIRS = register(
        PACKED_ICE_BRICKS_STAIRS_KEY,
        new ModStairBlock(PACKED_ICE_BRICKS.defaultBlockState(), iceProps(PACKED_ICE_BRICKS_STAIRS_KEY))
    );

    public static final ResourceKey<Block> PACKED_ICE_BRICKS_WALL_KEY = key("packed_ice_bricks_wall");
    public static final WallBlock PACKED_ICE_BRICKS_WALL = register(
        PACKED_ICE_BRICKS_WALL_KEY,
        new WallBlock(iceProps(PACKED_ICE_BRICKS_WALL_KEY))
    );

    public static final ResourceKey<Block> PACKED_ICE_PILLAR_KEY = key("packed_ice_pillar");
    public static final RotatedPillarBlock PACKED_ICE_PILLAR = register(
        PACKED_ICE_PILLAR_KEY,
        new RotatedPillarBlock(iceProps(PACKED_ICE_PILLAR_KEY))
    );

    public static final ResourceKey<Block> CHISELED_PACKED_ICE_KEY = key("chiseled_packed_ice");
    public static final Block CHISELED_PACKED_ICE = register(
        CHISELED_PACKED_ICE_KEY,
        new Block(iceProps(CHISELED_PACKED_ICE_KEY))
    );

    public static final ResourceKey<Block> CHISELED_PACKED_ICE_BRICKS_KEY = key("chiseled_packed_ice_bricks");
    public static final Block CHISELED_PACKED_ICE_BRICKS = register(
        CHISELED_PACKED_ICE_BRICKS_KEY,
        new Block(iceProps(CHISELED_PACKED_ICE_BRICKS_KEY))
    );

    public static final ResourceKey<Block> CHISELED_PACKED_ICE_PILLAR_KEY = key("chiseled_packed_ice_pillar");
    public static final RotatedPillarBlock CHISELED_PACKED_ICE_PILLAR = register(
        CHISELED_PACKED_ICE_PILLAR_KEY,
        new RotatedPillarBlock(iceProps(CHISELED_PACKED_ICE_PILLAR_KEY))
    );

    public static final ResourceKey<Block> CUT_PACKED_ICE_KEY = key("cut_packed_ice");
    public static final Block CUT_PACKED_ICE = register(
        CUT_PACKED_ICE_KEY,
        new Block(iceProps(CUT_PACKED_ICE_KEY))
    );

    public static final ResourceKey<Block> POLISHED_PACKED_ICE_KEY = key("polished_packed_ice");
    public static final Block POLISHED_PACKED_ICE = register(
        POLISHED_PACKED_ICE_KEY,
        new Block(iceProps(POLISHED_PACKED_ICE_KEY))
    );

    public static final ResourceKey<Block> POLISHED_PACKED_ICE_SLAB_KEY = key("polished_packed_ice_slab");
    public static final SlabBlock POLISHED_PACKED_ICE_SLAB = register(
        POLISHED_PACKED_ICE_SLAB_KEY,
        new SlabBlock(iceProps(POLISHED_PACKED_ICE_SLAB_KEY))
    );

    public static final ResourceKey<Block> POLISHED_PACKED_ICE_STAIRS_KEY = key("polished_packed_ice_stairs");
    public static final ModStairBlock POLISHED_PACKED_ICE_STAIRS = register(
        POLISHED_PACKED_ICE_STAIRS_KEY,
        new ModStairBlock(POLISHED_PACKED_ICE.defaultBlockState(), iceProps(POLISHED_PACKED_ICE_STAIRS_KEY))
    );

    public static final ResourceKey<Block> POLISHED_PACKED_ICE_WALL_KEY = key("polished_packed_ice_wall");
    public static final WallBlock POLISHED_PACKED_ICE_WALL = register(
        POLISHED_PACKED_ICE_WALL_KEY,
        new WallBlock(iceProps(POLISHED_PACKED_ICE_WALL_KEY))
    );

    // --- Helpers de Propiedades ---
    private static ResourceKey<Block> key(String name) {
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, name));
    }

    private static BlockBehaviour.Properties iceProps(ResourceKey<Block> key) {
        return BlockBehaviour.Properties.of()
            .setId(key)
            .mapColor(MapColor.ICE)
            .friction(0.98F)
            .strength(0.5F)
            .sound(SoundType.GLASS);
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
            .noCollision()
            .instabreak()
            .sound(SoundType.GRASS)
            .pushReaction(PushReaction.POPPED);
    }

    private static <T extends Block> T register(ResourceKey<Block> key, T block) {
        return Registry.register(BuiltInRegistries.BLOCK, key, block);
    }

    public static void init() {
        RpgPerfection.LOGGER.info("IceCaveBlocks inicializado: flora y bloques de Ice Cave registrados.");
    }
}
