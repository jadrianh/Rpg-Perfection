package com.rpg.registry;

import com.rpg.RpgPerfection;
import com.rpg.block.CrocodileEggBlock;
import com.rpg.block.ModButtonBlock;
import com.rpg.block.ModDoorBlock;
import com.rpg.block.ModPressurePlateBlock;
import com.rpg.block.ModSaplingBlock;
import com.rpg.block.ModStairBlock;
import com.rpg.block.ModTrapDoorBlock;
import com.rpg.block.VorasCocoonBlock;
import com.rpg.block.VorasWebBlock;
import com.rpg.cooking.block.BaseCropBlock;
import com.rpg.cooking.block.FruitLeavesBlock;
import com.rpg.cooking.block.GrillBlock;
import com.rpg.cooking.block.TallCropBlock;
import com.rpg.item.RpgItems;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.Block;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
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

    public static final ResourceKey<Block> VORAS_COCOON_KEY = key("voras_cocoon");
    public static final VorasCocoonBlock VORAS_COCOON = registerBlock(
        VORAS_COCOON_KEY,
        new VorasCocoonBlock(
            BlockBehaviour.Properties.of()
                .setId(VORAS_COCOON_KEY)
                .mapColor(MapColor.COLOR_PURPLE)
                .strength(2.0F)
                .sound(SoundType.COBWEB)
                .lightLevel(state -> 4)
                .noOcclusion()
        )
    );

    public static final ResourceKey<Block> VORAS_WEB1_BLOCK_KEY = key("voras_web1_block");
    public static final VorasWebBlock VORAS_WEB1_BLOCK = registerBlock(
        VORAS_WEB1_BLOCK_KEY,
        new VorasWebBlock(
            BlockBehaviour.Properties.of()
                .setId(VORAS_WEB1_BLOCK_KEY)
                .mapColor(MapColor.WOOL)
                .sound(SoundType.COBWEB)
                .forceSolidOn()
                .noCollision()
                .requiresCorrectToolForDrops()
                .strength(4.0F)
                .pushReaction(PushReaction.POPPED)
                .noOcclusion()
        )
    );

    // --- Mazmorras (SPEC-14) ---
    public static final ResourceKey<Block> DUNGEON_GATEWAY_KEY = key("dungeon_gateway");
    public static final com.rpg.dungeon.block.DungeonGatewayBlock DUNGEON_GATEWAY = registerBlock(
        DUNGEON_GATEWAY_KEY,
        new com.rpg.dungeon.block.DungeonGatewayBlock(
            BlockBehaviour.Properties.of()
                .setId(DUNGEON_GATEWAY_KEY)
                .strength(5.0F, 1200.0F)
                .sound(SoundType.NETHERITE_BLOCK)
                .requiresCorrectToolForDrops()
                .lightLevel(state -> 6)
        )
    );

    // --- Set de Madera de Baobab ---
    public static final BlockSetType BAOBAB_BLOCK_SET_TYPE = BlockSetTypeBuilder.copyOf(BlockSetType.OAK)
        .register(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "baobab"));

    public static final WoodType BAOBAB_WOOD_TYPE = WoodTypeBuilder.copyOf(WoodType.OAK)
        .register(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "baobab"), BAOBAB_BLOCK_SET_TYPE);

    public static final ResourceKey<Block> BAOBAB_LOG_KEY = key("baobab_log");
    public static final RotatedPillarBlock BAOBAB_LOG = registerBlock(
        BAOBAB_LOG_KEY,
        new RotatedPillarBlock(woodProps(BAOBAB_LOG_KEY).strength(2.0F))
    );

    public static final ResourceKey<Block> STRIPPED_BAOBAB_LOG_KEY = key("stripped_baobab_log");
    public static final RotatedPillarBlock STRIPPED_BAOBAB_LOG = registerBlock(
        STRIPPED_BAOBAB_LOG_KEY,
        new RotatedPillarBlock(woodProps(STRIPPED_BAOBAB_LOG_KEY).strength(2.0F))
    );

    public static final ResourceKey<Block> BAOBAB_WOOD_KEY = key("baobab_wood");
    public static final RotatedPillarBlock BAOBAB_WOOD = registerBlock(
        BAOBAB_WOOD_KEY,
        new RotatedPillarBlock(woodProps(BAOBAB_WOOD_KEY).strength(2.0F))
    );

    public static final ResourceKey<Block> STRIPPED_BAOBAB_WOOD_KEY = key("stripped_baobab_wood");
    public static final RotatedPillarBlock STRIPPED_BAOBAB_WOOD = registerBlock(
        STRIPPED_BAOBAB_WOOD_KEY,
        new RotatedPillarBlock(woodProps(STRIPPED_BAOBAB_WOOD_KEY).strength(2.0F))
    );

    public static final ResourceKey<Block> BAOBAB_PLANKS_KEY = key("baobab_planks");
    public static final Block BAOBAB_PLANKS = registerBlock(
        BAOBAB_PLANKS_KEY,
        new Block(woodProps(BAOBAB_PLANKS_KEY).strength(2.0F, 3.0F))
    );

    public static final ResourceKey<Block> BAOBAB_PLANKS_CARVED_KEY = key("baobab_planks_carved");
    public static final RotatedPillarBlock BAOBAB_PLANKS_CARVED = registerBlock(
        BAOBAB_PLANKS_CARVED_KEY,
        new RotatedPillarBlock(woodProps(BAOBAB_PLANKS_CARVED_KEY).strength(2.0F, 3.0F))
    );

    public static final ResourceKey<Block> VERTICAL_BAOBAB_PLANKS_KEY = key("vertical_baobab_planks");
    public static final Block VERTICAL_BAOBAB_PLANKS = registerBlock(
        VERTICAL_BAOBAB_PLANKS_KEY,
        new Block(woodProps(VERTICAL_BAOBAB_PLANKS_KEY).strength(2.0F, 3.0F))
    );

    public static final ResourceKey<Block> BAOBAB_BEAM_KEY = key("baobab_beam");
    public static final RotatedPillarBlock BAOBAB_BEAM = registerBlock(
        BAOBAB_BEAM_KEY,
        new RotatedPillarBlock(woodProps(BAOBAB_BEAM_KEY).strength(2.0F, 3.0F))
    );

    public static final ResourceKey<Block> BAOBAB_LEAVES_KEY = key("baobab_leaves");
    public static final LeavesBlock BAOBAB_LEAVES = registerBlock(
        BAOBAB_LEAVES_KEY,
        new LeavesBlock(
            AmbientLeavesBlockSoundPlayer.noAmbientSound(),
            BlockBehaviour.Properties.of()
                .setId(BAOBAB_LEAVES_KEY)
                .strength(0.2F)
                .randomTicks()
                .sound(SoundType.GRASS)
                .noOcclusion()
                .ignitedByLava()
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final TreeGrower BAOBAB_TREE_GROWER = new TreeGrower(
        "baobab",
        WeightedList.of(ModFeatures.BAOBAB_TREE_KEY),
        WeightedList.of(ModFeatures.BAOBAB_TREE_KEY),
        WeightedList.of(),
        null
    );

    public static final ResourceKey<Block> BAOBAB_SAPLING_KEY = key("baobab_sapling");
    public static final ModSaplingBlock BAOBAB_SAPLING = registerBlock(
        BAOBAB_SAPLING_KEY,
        new ModSaplingBlock(
            BAOBAB_TREE_GROWER,
            BlockBehaviour.Properties.of()
                .setId(BAOBAB_SAPLING_KEY)
                .noCollision()
                .randomTicks()
                .instabreak()
                .sound(SoundType.GRASS)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> BAOBAB_PAPER_LANTERN_KEY = key("baobab_paper_lantern");
    public static final RotatedPillarBlock BAOBAB_PAPER_LANTERN = registerBlock(
        BAOBAB_PAPER_LANTERN_KEY,
        new RotatedPillarBlock(
            BlockBehaviour.Properties.of()
                .setId(BAOBAB_PAPER_LANTERN_KEY)
                .strength(0.5F)
                .sound(SoundType.WOOD)
                .lightLevel(state -> 15)
        )
    );

    public static final ResourceKey<Block> BAOBAB_STAIRS_KEY = key("baobab_stairs");
    public static final ModStairBlock BAOBAB_STAIRS = registerBlock(
        BAOBAB_STAIRS_KEY,
        new ModStairBlock(
            BAOBAB_PLANKS.defaultBlockState(),
            woodProps(BAOBAB_STAIRS_KEY).strength(2.0F, 3.0F)
        )
    );

    public static final ResourceKey<Block> BAOBAB_SLAB_KEY = key("baobab_slab");
    public static final SlabBlock BAOBAB_SLAB = registerBlock(
        BAOBAB_SLAB_KEY,
        new SlabBlock(woodProps(BAOBAB_SLAB_KEY).strength(2.0F, 3.0F))
    );

    public static final ResourceKey<Block> BAOBAB_FENCE_KEY = key("baobab_fence");
    public static final FenceBlock BAOBAB_FENCE = registerBlock(
        BAOBAB_FENCE_KEY,
        new FenceBlock(woodProps(BAOBAB_FENCE_KEY).strength(2.0F, 3.0F))
    );

    public static final ResourceKey<Block> BAOBAB_FENCE_GATE_KEY = key("baobab_fence_gate");
    public static final FenceGateBlock BAOBAB_FENCE_GATE = registerBlock(
        BAOBAB_FENCE_GATE_KEY,
        new FenceGateBlock(
            BAOBAB_WOOD_TYPE,
            woodProps(BAOBAB_FENCE_GATE_KEY).strength(2.0F, 3.0F)
        )
    );

    public static final ResourceKey<Block> BAOBAB_DOOR_KEY = key("baobab_door");
    public static final ModDoorBlock BAOBAB_DOOR = registerBlock(
        BAOBAB_DOOR_KEY,
        new ModDoorBlock(
            BAOBAB_BLOCK_SET_TYPE,
            BlockBehaviour.Properties.of()
                .setId(BAOBAB_DOOR_KEY)
                .strength(3.0F)
                .sound(SoundType.WOOD)
                .noOcclusion()
                .ignitedByLava()
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> BAOBAB_TRAPDOOR_KEY = key("baobab_trapdoor");
    public static final ModTrapDoorBlock BAOBAB_TRAPDOOR = registerBlock(
        BAOBAB_TRAPDOOR_KEY,
        new ModTrapDoorBlock(
            BAOBAB_BLOCK_SET_TYPE,
            BlockBehaviour.Properties.of()
                .setId(BAOBAB_TRAPDOOR_KEY)
                .strength(3.0F)
                .sound(SoundType.WOOD)
                .noOcclusion()
                .ignitedByLava()
                .isValidSpawn((s, g, p, e) -> false)
        )
    );

    public static final ResourceKey<Block> BAOBAB_PRESSURE_PLATE_KEY = key("baobab_pressure_plate");
    public static final ModPressurePlateBlock BAOBAB_PRESSURE_PLATE = registerBlock(
        BAOBAB_PRESSURE_PLATE_KEY,
        new ModPressurePlateBlock(
            BAOBAB_BLOCK_SET_TYPE,
            BlockBehaviour.Properties.of()
                .setId(BAOBAB_PRESSURE_PLATE_KEY)
                .forceSolidOn()
                .noCollision()
                .strength(0.5F)
                .sound(SoundType.WOOD)
                .ignitedByLava()
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> BAOBAB_BUTTON_KEY = key("baobab_button");
    public static final ModButtonBlock BAOBAB_BUTTON = registerBlock(
        BAOBAB_BUTTON_KEY,
        new ModButtonBlock(
            BAOBAB_BLOCK_SET_TYPE,
            30,
            BlockBehaviour.Properties.of()
                .setId(BAOBAB_BUTTON_KEY)
                .noCollision()
                .strength(0.5F)
                .sound(SoundType.WOOD)
                .pushReaction(PushReaction.POPPED)
        )
    );

    // --- Minerales de Rubí y Bloque de Almacenamiento ---
    public static final ResourceKey<Block> RUBY_ORE_KEY = key("ruby_ore");
    public static final DropExperienceBlock RUBY_ORE = registerBlock(
        RUBY_ORE_KEY,
        new DropExperienceBlock(
            UniformInt.of(3, 7),
            BlockBehaviour.Properties.of()
                .setId(RUBY_ORE_KEY)
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops()
                .strength(3.0F, 3.0F)
                .sound(SoundType.STONE)
        )
    );

    public static final ResourceKey<Block> DEEPSLATE_RUBY_ORE_KEY = key("deepslate_ruby_ore");
    public static final DropExperienceBlock DEEPSLATE_RUBY_ORE = registerBlock(
        DEEPSLATE_RUBY_ORE_KEY,
        new DropExperienceBlock(
            UniformInt.of(3, 7),
            BlockBehaviour.Properties.of()
                .setId(DEEPSLATE_RUBY_ORE_KEY)
                .mapColor(MapColor.DEEPSLATE)
                .requiresCorrectToolForDrops()
                .strength(4.5F, 3.0F)
                .sound(SoundType.DEEPSLATE)
        )
    );

    public static final ResourceKey<Block> SANDSTONE_RUBY_ORE_KEY = key("sandstone_ruby_ore");
    public static final DropExperienceBlock SANDSTONE_RUBY_ORE = registerBlock(
        SANDSTONE_RUBY_ORE_KEY,
        new DropExperienceBlock(
            UniformInt.of(3, 7),
            BlockBehaviour.Properties.of()
                .setId(SANDSTONE_RUBY_ORE_KEY)
                .mapColor(MapColor.SAND)
                .requiresCorrectToolForDrops()
                .strength(3.0F, 3.0F)
                .sound(SoundType.STONE)
        )
    );

    public static final ResourceKey<Block> RUBY_BLOCK_KEY = key("ruby_block");
    public static final Block RUBY_BLOCK = registerBlock(
        RUBY_BLOCK_KEY,
        new Block(
            BlockBehaviour.Properties.of()
                .setId(RUBY_BLOCK_KEY)
                .mapColor(MapColor.COLOR_RED)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 6.0F)
                .sound(SoundType.METAL)
        )
    );

    private static ResourceKey<Block> key(String name) {
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, name));
    }

    private static BlockBehaviour.Properties woodProps(ResourceKey<Block> key) {
        return BlockBehaviour.Properties.of()
            .setId(key)
            .sound(SoundType.WOOD)
            .ignitedByLava();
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
        RpgPerfection.LOGGER.info("ModBlocks inicializado: cultivos y set de madera Baobab registrados.");

        FlammableBlockRegistry flammableRegistry = FlammableBlockRegistry.getDefaultInstance();
        flammableRegistry.add(BAOBAB_LOG, 5, 5);
        flammableRegistry.add(STRIPPED_BAOBAB_LOG, 5, 5);
        flammableRegistry.add(BAOBAB_WOOD, 5, 5);
        flammableRegistry.add(STRIPPED_BAOBAB_WOOD, 5, 5);
        flammableRegistry.add(BAOBAB_PLANKS, 5, 20);
        flammableRegistry.add(BAOBAB_PLANKS_CARVED, 5, 20);
        flammableRegistry.add(VERTICAL_BAOBAB_PLANKS, 5, 20);
        flammableRegistry.add(BAOBAB_BEAM, 5, 20);
        flammableRegistry.add(BAOBAB_STAIRS, 5, 20);
        flammableRegistry.add(BAOBAB_SLAB, 5, 20);
        flammableRegistry.add(BAOBAB_FENCE, 5, 20);
        flammableRegistry.add(BAOBAB_FENCE_GATE, 5, 20);
        flammableRegistry.add(BAOBAB_LEAVES, 30, 60);

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.is(ItemTags.AXES)) {
                BlockPos pos = hitResult.getBlockPos();
                BlockState state = world.getBlockState(pos);
                Block block = state.getBlock();
                Block stripped = null;
                if (block == BAOBAB_LOG) {
                    stripped = STRIPPED_BAOBAB_LOG;
                } else if (block == BAOBAB_WOOD) {
                    stripped = STRIPPED_BAOBAB_WOOD;
                }
                if (stripped != null) {
                    world.playSound(player, pos, SoundEvents.AXE_STRIP.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
                    if (!world.isClientSide()) {
                        world.setBlock(pos, stripped.defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS)), Block.UPDATE_ALL_IMMEDIATE);
                        stack.hurtAndBreak(1, player, hand);
                    }
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        });
    }
}
