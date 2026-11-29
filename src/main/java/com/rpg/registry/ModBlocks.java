package com.rpg.registry;

import com.rpg.RpgPerfection;
import com.rpg.block.CrocodileEggBlock;
import com.rpg.block.GlazedDecoratedPotBlock;
import com.rpg.block.MaterialDecoratedPotBlock;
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
import com.rpg.cooking.block.WildAppleBushBlock;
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
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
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
import net.minecraft.core.particles.ParticleTypes;
import com.rpg.security.block.SafeBlock;
import com.rpg.lighting.block.SconceBlock;
import com.rpg.lighting.block.SconceWallBlock;
import com.rpg.lighting.block.SconceLeverBlock;
import com.rpg.lighting.block.StoneLampBlock;
import com.rpg.lighting.block.CandelabraBlock;
import com.rpg.lighting.block.WallLanternBlock;
import com.rpg.architecture.block.IronGateBlock;
import com.rpg.architecture.block.BookPileBlock;
import com.rpg.architecture.block.BookPileHorizontalBlock;
import com.rpg.architecture.block.entity.BookPileBlockEntity;
import com.rpg.architecture.block.RopeBlock;
import com.rpg.architecture.block.RopeKnotBlock;
import com.rpg.architecture.block.WildFlaxBlock;
import com.rpg.architecture.block.BeachGrassBlock;
import com.rpg.architecture.block.TallBeachGrassBlock;
import com.rpg.architecture.block.DryGrassBlock;
import com.rpg.architecture.block.TallDryGrassBlock;
import com.rpg.architecture.block.DryBushBlock;
import com.rpg.architecture.block.TallDryBushBlock;
import com.rpg.architecture.block.OrangeMycenaBlock;
import com.rpg.architecture.block.TallOrangeMycenaBlock;
import com.rpg.architecture.block.CattailBlock;
import com.rpg.block.ColumnBlock;
import com.rpg.block.TableBlock;
import com.rpg.block.BambooMatBlock;
import com.rpg.block.CutAmethystBlock;
import com.rpg.block.CopperPillarBlock;
import com.rpg.architecture.block.LotusPadBlock;
import com.rpg.block.desert.QuicksandBlock;
import com.rpg.block.desert.SandLayerBlock;
import com.rpg.block.desert.FallingSandBlock;
import com.rpg.block.desert.BulbousCactusBlock;
import com.rpg.block.desert.SaguaroCactusBlock;
import com.rpg.block.desert.GlowrootBlock;
import com.rpg.block.desert.DesertBushBlock;
import com.rpg.cooking.block.TallCropBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.material.Fluids;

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

    public static final ResourceKey<Block> APPLE_BUSH_KEY = key("apple_bush");
    public static final WildAppleBushBlock APPLE_BUSH = registerBlock(
        APPLE_BUSH_KEY,
        new WildAppleBushBlock(bushProps(APPLE_BUSH_KEY))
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

    // --- Set de Madera de Palm (Palmera) ---
    public static final BlockSetType PALM_BLOCK_SET_TYPE = BlockSetTypeBuilder.copyOf(BlockSetType.OAK)
        .register(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "palm"));

    public static final WoodType PALM_WOOD_TYPE = WoodTypeBuilder.copyOf(WoodType.OAK)
        .register(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "palm"), PALM_BLOCK_SET_TYPE);

    public static final ResourceKey<Block> PALM_LOG_KEY = key("palm_log");
    public static final RotatedPillarBlock PALM_LOG = registerBlock(
        PALM_LOG_KEY,
        new RotatedPillarBlock(woodProps(PALM_LOG_KEY).strength(2.0F))
    );

    public static final ResourceKey<Block> STRIPPED_PALM_LOG_KEY = key("stripped_palm_log");
    public static final RotatedPillarBlock STRIPPED_PALM_LOG = registerBlock(
        STRIPPED_PALM_LOG_KEY,
        new RotatedPillarBlock(woodProps(STRIPPED_PALM_LOG_KEY).strength(2.0F))
    );

    public static final ResourceKey<Block> PALM_WOOD_KEY = key("palm_wood");
    public static final RotatedPillarBlock PALM_WOOD = registerBlock(
        PALM_WOOD_KEY,
        new RotatedPillarBlock(woodProps(PALM_WOOD_KEY).strength(2.0F))
    );

    public static final ResourceKey<Block> STRIPPED_PALM_WOOD_KEY = key("stripped_palm_wood");
    public static final RotatedPillarBlock STRIPPED_PALM_WOOD = registerBlock(
        STRIPPED_PALM_WOOD_KEY,
        new RotatedPillarBlock(woodProps(STRIPPED_PALM_WOOD_KEY).strength(2.0F))
    );

    public static final ResourceKey<Block> PALM_PLANKS_KEY = key("palm_planks");
    public static final Block PALM_PLANKS = registerBlock(
        PALM_PLANKS_KEY,
        new Block(woodProps(PALM_PLANKS_KEY).strength(2.0F, 3.0F))
    );

    public static final ResourceKey<Block> VERTICAL_PALM_PLANKS_KEY = key("vertical_palm_planks");
    public static final Block VERTICAL_PALM_PLANKS = registerBlock(
        VERTICAL_PALM_PLANKS_KEY,
        new Block(woodProps(VERTICAL_PALM_PLANKS_KEY).strength(2.0F, 3.0F))
    );

    public static final ResourceKey<Block> PALM_BEAM_KEY = key("palm_beam");
    public static final RotatedPillarBlock PALM_BEAM = registerBlock(
        PALM_BEAM_KEY,
        new RotatedPillarBlock(woodProps(PALM_BEAM_KEY).strength(2.0F, 3.0F))
    );

    public static final ResourceKey<Block> PALM_CROWN_KEY = key("palm_crown");
    public static final Block PALM_CROWN = registerBlock(
        PALM_CROWN_KEY,
        new Block(woodProps(PALM_CROWN_KEY).strength(2.0F, 3.0F))
    );

    public static final ResourceKey<Block> PALM_LEAVES_KEY = key("palm_leaves");
    public static final LeavesBlock PALM_LEAVES = registerBlock(
        PALM_LEAVES_KEY,
        new LeavesBlock(
            AmbientLeavesBlockSoundPlayer.noAmbientSound(),
            BlockBehaviour.Properties.of()
                .setId(PALM_LEAVES_KEY)
                .strength(0.2F)
                .randomTicks()
                .sound(SoundType.GRASS)
                .noOcclusion()
                .ignitedByLava()
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final TreeGrower PALM_TREE_GROWER = new TreeGrower(
        "palm",
        WeightedList.of(ModFeatures.PALM_TREE_KEY),
        WeightedList.of(ModFeatures.PALM_TREE_KEY),
        WeightedList.of(),
        null
    );

    public static final ResourceKey<Block> PALM_SAPLING_KEY = key("palm_sapling");
    public static final com.rpg.block.desert.PalmSaplingBlock PALM_SAPLING = registerBlock(
        PALM_SAPLING_KEY,
        new com.rpg.block.desert.PalmSaplingBlock(
            PALM_TREE_GROWER,
            BlockBehaviour.Properties.of()
                .setId(PALM_SAPLING_KEY)
                .noCollision()
                .randomTicks()
                .instabreak()
                .sound(SoundType.GRASS)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> PALM_PAPER_LANTERN_KEY = key("palm_paper_lantern");
    public static final RotatedPillarBlock PALM_PAPER_LANTERN = registerBlock(
        PALM_PAPER_LANTERN_KEY,
        new RotatedPillarBlock(
            BlockBehaviour.Properties.of()
                .setId(PALM_PAPER_LANTERN_KEY)
                .strength(0.5F)
                .sound(SoundType.WOOD)
                .lightLevel(state -> 15)
        )
    );

    public static final ResourceKey<Block> PALM_STAIRS_KEY = key("palm_stairs");
    public static final ModStairBlock PALM_STAIRS = registerBlock(
        PALM_STAIRS_KEY,
        new ModStairBlock(
            PALM_PLANKS.defaultBlockState(),
            woodProps(PALM_STAIRS_KEY).strength(2.0F, 3.0F)
        )
    );

    public static final ResourceKey<Block> PALM_SLAB_KEY = key("palm_slab");
    public static final SlabBlock PALM_SLAB = registerBlock(
        PALM_SLAB_KEY,
        new SlabBlock(woodProps(PALM_SLAB_KEY).strength(2.0F, 3.0F))
    );

    public static final ResourceKey<Block> PALM_FENCE_KEY = key("palm_fence");
    public static final FenceBlock PALM_FENCE = registerBlock(
        PALM_FENCE_KEY,
        new FenceBlock(woodProps(PALM_FENCE_KEY).strength(2.0F, 3.0F))
    );

    public static final ResourceKey<Block> PALM_FENCE_GATE_KEY = key("palm_fence_gate");
    public static final FenceGateBlock PALM_FENCE_GATE = registerBlock(
        PALM_FENCE_GATE_KEY,
        new FenceGateBlock(
            PALM_WOOD_TYPE,
            woodProps(PALM_FENCE_GATE_KEY).strength(2.0F, 3.0F)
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

    public static final ResourceKey<Block> LIMESTONE_RUBY_ORE_KEY = key("limestone_ruby_ore");
    public static final DropExperienceBlock LIMESTONE_RUBY_ORE = registerBlock(
        LIMESTONE_RUBY_ORE_KEY,
        new DropExperienceBlock(
            UniformInt.of(3, 7),
            BlockBehaviour.Properties.of()
                .setId(LIMESTONE_RUBY_ORE_KEY)
                .mapColor(MapColor.SAND)
                .requiresCorrectToolForDrops()
                .strength(3.0F, 3.0F)
                .sound(SoundType.STONE)
        )
    );

    public static final ResourceKey<Block> LIMESTONE_QUARTZ_ORE_KEY = key("limestone_quartz_ore");
    public static final DropExperienceBlock LIMESTONE_QUARTZ_ORE = registerBlock(
        LIMESTONE_QUARTZ_ORE_KEY,
        new DropExperienceBlock(
            UniformInt.of(2, 5),
            BlockBehaviour.Properties.of()
                .setId(LIMESTONE_QUARTZ_ORE_KEY)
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

    // --- Platino ---
    public static final ResourceKey<Block> PLATINUM_ORE_KEY = key("platinum_ore");
    public static final DropExperienceBlock PLATINUM_ORE = registerBlock(
        PLATINUM_ORE_KEY,
        new DropExperienceBlock(
            UniformInt.of(1, 3),
            BlockBehaviour.Properties.of()
                .setId(PLATINUM_ORE_KEY)
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops()
                .strength(3.0F, 3.0F)
                .sound(SoundType.STONE)
        )
    );

    public static final ResourceKey<Block> DEEPSLATE_PLATINUM_ORE_KEY = key("deepslate_platinum_ore");
    public static final DropExperienceBlock DEEPSLATE_PLATINUM_ORE = registerBlock(
        DEEPSLATE_PLATINUM_ORE_KEY,
        new DropExperienceBlock(
            UniformInt.of(1, 3),
            BlockBehaviour.Properties.of()
                .setId(DEEPSLATE_PLATINUM_ORE_KEY)
                .mapColor(MapColor.DEEPSLATE)
                .requiresCorrectToolForDrops()
                .strength(4.5F, 3.0F)
                .sound(SoundType.DEEPSLATE)
        )
    );

    public static final ResourceKey<Block> CALCITE_PLATINUM_ORE_KEY = key("calcite_platinum_ore");
    public static final DropExperienceBlock CALCITE_PLATINUM_ORE = registerBlock(
        CALCITE_PLATINUM_ORE_KEY,
        new DropExperienceBlock(
            UniformInt.of(1, 3),
            BlockBehaviour.Properties.of()
                .setId(CALCITE_PLATINUM_ORE_KEY)
                .mapColor(MapColor.QUARTZ)
                .requiresCorrectToolForDrops()
                .strength(1.5F, 1.5F)
                .sound(SoundType.CALCITE)
        )
    );

    public static final ResourceKey<Block> PLATINUM_BLOCK_KEY = key("platinum_block");
    public static final Block PLATINUM_BLOCK = registerBlock(
        PLATINUM_BLOCK_KEY,
        new com.rpg.deco.block.PlatinumBlock(
            BlockBehaviour.Properties.of()
                .setId(PLATINUM_BLOCK_KEY)
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(4.0F, 6.0F)
                .sound(SoundType.METAL)
        )
    );

    public static final ResourceKey<Block> PLATINUM_BRICKS_KEY = key("platinum_bricks");
    public static final Block PLATINUM_BRICKS = registerBlock(
        PLATINUM_BRICKS_KEY,
        new com.rpg.deco.block.PlatinumBlock(
            BlockBehaviour.Properties.of()
                .setId(PLATINUM_BRICKS_KEY)
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(4.0F, 6.0F)
                .sound(SoundType.METAL)
        )
    );

    public static final ResourceKey<Block> PLATINUM_PILLAR_KEY = key("platinum_pillar");
    public static final Block PLATINUM_PILLAR = registerBlock(
        PLATINUM_PILLAR_KEY,
        new com.rpg.deco.block.PlatinumPillarBlock(
            BlockBehaviour.Properties.of()
                .setId(PLATINUM_PILLAR_KEY)
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(4.0F, 6.0F)
                .sound(SoundType.METAL)
        )
    );

    // --- SEGURIDAD: SAFE ---
    public static final ResourceKey<Block> SAFE_KEY = key("safe");
    public static final SafeBlock SAFE = registerBlock(
        SAFE_KEY,
        new SafeBlock(
            BlockBehaviour.Properties.of()
                .setId(SAFE_KEY)
                .strength(3.5F, 3600000.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.NETHERITE_BLOCK)
                .pushReaction(PushReaction.IMMOVEABLE)
                .noOcclusion()
        )
    );

    // --- COFRE DE TESORO UNIFICADO (WOODEN / FANCY / OBSIDIAN) ---
    public static final ResourceKey<Block> TREASURE_CHEST_KEY = key("treasure_chest");
    public static final com.rpg.treasure.block.TreasureChestBlock TREASURE_CHEST = registerBlock(
        TREASURE_CHEST_KEY,
        new com.rpg.treasure.block.TreasureChestBlock(
            BlockBehaviour.Properties.of()
                .setId(TREASURE_CHEST_KEY)
                .mapColor(MapColor.WOOD)
                .strength(3.0F, 6.0F)
                .sound(SoundType.WOOD)
                .lightLevel(state -> state.getValue(com.rpg.treasure.block.TreasureChestBlock.VARIANT) == com.rpg.treasure.TreasureChestVariant.WOODEN ? 3 : 7)
                .noOcclusion()
        )
    );

    // --- SCONCES ---
    public static final ResourceKey<Block> SCONCE_KEY = key("sconce");
    public static final SconceBlock SCONCE = registerBlock(
        SCONCE_KEY,
        new SconceBlock(sconceProps(SCONCE_KEY, 14), ParticleTypes.FLAME)
    );

    public static final ResourceKey<Block> SCONCE_WALL_KEY = key("sconce_wall");
    public static final SconceWallBlock SCONCE_WALL = registerBlock(
        SCONCE_WALL_KEY,
        new SconceWallBlock(sconceProps(SCONCE_WALL_KEY, 14), ParticleTypes.FLAME)
    );

    public static final ResourceKey<Block> SOUL_SCONCE_KEY = key("sconce_soul");
    public static final SconceBlock SOUL_SCONCE = registerBlock(
        SOUL_SCONCE_KEY,
        new SconceBlock(sconceProps(SOUL_SCONCE_KEY, 10), ParticleTypes.SOUL_FIRE_FLAME)
    );

    public static final ResourceKey<Block> SOUL_SCONCE_WALL_KEY = key("sconce_wall_soul");
    public static final SconceWallBlock SOUL_SCONCE_WALL = registerBlock(
        SOUL_SCONCE_WALL_KEY,
        new SconceWallBlock(sconceProps(SOUL_SCONCE_WALL_KEY, 10), ParticleTypes.SOUL_FIRE_FLAME)
    );

    public static final ResourceKey<Block> COPPER_SCONCE_KEY = key("copper_sconce");
    public static final SconceBlock COPPER_SCONCE = registerBlock(
        COPPER_SCONCE_KEY,
        new SconceBlock(sconceProps(COPPER_SCONCE_KEY, 14), ParticleTypes.FLAME)
    );

    public static final ResourceKey<Block> COPPER_SCONCE_WALL_KEY = key("copper_wall_sconce");
    public static final SconceWallBlock COPPER_SCONCE_WALL = registerBlock(
        COPPER_SCONCE_WALL_KEY,
        new SconceWallBlock(sconceProps(COPPER_SCONCE_WALL_KEY, 14), ParticleTypes.FLAME)
    );

    public static final ResourceKey<Block> EXPOSED_COPPER_SCONCE_KEY = key("exposed_copper_sconce");
    public static final SconceBlock EXPOSED_COPPER_SCONCE = registerBlock(
        EXPOSED_COPPER_SCONCE_KEY,
        new SconceBlock(sconceProps(EXPOSED_COPPER_SCONCE_KEY, 14), ParticleTypes.FLAME)
    );

    public static final ResourceKey<Block> EXPOSED_COPPER_SCONCE_WALL_KEY = key("exposed_copper_wall_sconce");
    public static final SconceWallBlock EXPOSED_COPPER_SCONCE_WALL = registerBlock(
        EXPOSED_COPPER_SCONCE_WALL_KEY,
        new SconceWallBlock(sconceProps(EXPOSED_COPPER_SCONCE_WALL_KEY, 14), ParticleTypes.FLAME)
    );

    public static final ResourceKey<Block> WEATHERED_COPPER_SCONCE_KEY = key("weathered_copper_sconce");
    public static final SconceBlock WEATHERED_COPPER_SCONCE = registerBlock(
        WEATHERED_COPPER_SCONCE_KEY,
        new SconceBlock(sconceProps(WEATHERED_COPPER_SCONCE_KEY, 14), ParticleTypes.FLAME)
    );

    public static final ResourceKey<Block> WEATHERED_COPPER_SCONCE_WALL_KEY = key("weathered_copper_wall_sconce");
    public static final SconceWallBlock WEATHERED_COPPER_SCONCE_WALL = registerBlock(
        WEATHERED_COPPER_SCONCE_WALL_KEY,
        new SconceWallBlock(sconceProps(WEATHERED_COPPER_SCONCE_WALL_KEY, 14), ParticleTypes.FLAME)
    );

    public static final ResourceKey<Block> OXIDIZED_COPPER_SCONCE_KEY = key("oxidized_copper_sconce");
    public static final SconceBlock OXIDIZED_COPPER_SCONCE = registerBlock(
        OXIDIZED_COPPER_SCONCE_KEY,
        new SconceBlock(sconceProps(OXIDIZED_COPPER_SCONCE_KEY, 14), ParticleTypes.FLAME)
    );

    public static final ResourceKey<Block> OXIDIZED_COPPER_SCONCE_WALL_KEY = key("oxidized_copper_wall_sconce");
    public static final SconceWallBlock OXIDIZED_COPPER_SCONCE_WALL = registerBlock(
        OXIDIZED_COPPER_SCONCE_WALL_KEY,
        new SconceWallBlock(sconceProps(OXIDIZED_COPPER_SCONCE_WALL_KEY, 14), ParticleTypes.FLAME)
    );

    public static final ResourceKey<Block> SCONCE_LEVER_KEY = key("sconce_lever");
    public static final SconceLeverBlock SCONCE_LEVER = registerBlock(
        SCONCE_LEVER_KEY,
        new SconceLeverBlock(sconceProps(SCONCE_LEVER_KEY, 14), ParticleTypes.FLAME)
    );


    // --- STONE LAMPS ---
    public static final ResourceKey<Block> STONE_LAMP_KEY = key("stone_lamp");
    public static final StoneLampBlock STONE_LAMP = registerBlock(
        STONE_LAMP_KEY,
        new StoneLampBlock(
            BlockBehaviour.Properties.of()
                .setId(STONE_LAMP_KEY)
                .strength(1.5F, 6.0F)
                .sound(SoundType.STONE)
                .lightLevel(s -> 15)
        )
    );

    public static final ResourceKey<Block> DEEPSLATE_LAMP_KEY = key("deepslate_lamp");
    public static final StoneLampBlock DEEPSLATE_LAMP = registerBlock(
        DEEPSLATE_LAMP_KEY,
        new StoneLampBlock(
            BlockBehaviour.Properties.of()
                .setId(DEEPSLATE_LAMP_KEY)
                .strength(3.0F, 6.0F)
                .sound(SoundType.DEEPSLATE)
                .lightLevel(s -> 15)
        )
    );

    public static final ResourceKey<Block> BLACKSTONE_LAMP_KEY = key("blackstone_lamp");
    public static final StoneLampBlock BLACKSTONE_LAMP = registerBlock(
        BLACKSTONE_LAMP_KEY,
        new StoneLampBlock(
            BlockBehaviour.Properties.of()
                .setId(BLACKSTONE_LAMP_KEY)
                .strength(1.5F, 6.0F)
                .sound(SoundType.STONE)
                .lightLevel(s -> 15)
        )
    );

    public static final ResourceKey<Block> END_STONE_LAMP_KEY = key("end_stone_lamp");
    public static final StoneLampBlock END_STONE_LAMP = registerBlock(
        END_STONE_LAMP_KEY,
        new StoneLampBlock(
            BlockBehaviour.Properties.of()
                .setId(END_STONE_LAMP_KEY)
                .strength(3.0F, 9.0F)
                .sound(SoundType.STONE)
                .lightLevel(s -> 15)
        )
    );

    // --- CANDELABRAS ---
    public static final ResourceKey<Block> CANDELABRA_KEY = key("candelabra");
    public static final CandelabraBlock CANDELABRA = registerBlock(
        CANDELABRA_KEY,
        new CandelabraBlock(
            BlockBehaviour.Properties.of()
                .setId(CANDELABRA_KEY)
                .strength(0.3F)
                .sound(SoundType.LANTERN)
                .noOcclusion()
                .lightLevel(s -> s.getValue(CandelabraBlock.LIT) ? 3 + (s.getValue(CandelabraBlock.CANDLES) * 3) : 0)
        )
    );

    public static final ResourceKey<Block> GOLD_CANDELABRA_KEY = key("gold_candelabra");
    public static final CandelabraBlock GOLD_CANDELABRA = registerBlock(
        GOLD_CANDELABRA_KEY,
        new CandelabraBlock(
            BlockBehaviour.Properties.of()
                .setId(GOLD_CANDELABRA_KEY)
                .strength(0.3F)
                .sound(SoundType.LANTERN)
                .noOcclusion()
                .lightLevel(s -> s.getValue(CandelabraBlock.LIT) ? 3 + (s.getValue(CandelabraBlock.CANDLES) * 3) : 0)
        )
    );

    // --- WALL LANTERNS ---
    public static final ResourceKey<Block> WALL_LANTERN_KEY = key("wall_lantern");
    public static final WallLanternBlock WALL_LANTERN = registerBlock(
        WALL_LANTERN_KEY,
        new WallLanternBlock(
            BlockBehaviour.Properties.of()
                .setId(WALL_LANTERN_KEY)
                .strength(3.5F)
                .sound(SoundType.LANTERN)
                .noOcclusion()
                .lightLevel(s -> 15),
            false
        )
    );

    public static final ResourceKey<Block> SOUL_WALL_LANTERN_KEY = key("soul_wall_lantern");
    public static final WallLanternBlock SOUL_WALL_LANTERN = registerBlock(
        SOUL_WALL_LANTERN_KEY,
        new WallLanternBlock(
            BlockBehaviour.Properties.of()
                .setId(SOUL_WALL_LANTERN_KEY)
                .strength(3.5F)
                .sound(SoundType.LANTERN)
                .noOcclusion()
                .lightLevel(s -> 10),
            true
        )
    );

    // --- ARCHITECTURE: IRON GATE ---
    public static final ResourceKey<Block> IRON_GATE_KEY = key("iron_gate");
    public static final IronGateBlock IRON_GATE = registerBlock(
        IRON_GATE_KEY,
        new IronGateBlock(
            BlockBehaviour.Properties.of()
                .setId(IRON_GATE_KEY)
                .strength(5.0F, 6.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
        )
    );

    // --- ARCHITECTURE: ROPE KNOT ---
    public static final ResourceKey<Block> ROPE_KNOT_KEY = key("rope_knot");
    public static final RopeKnotBlock ROPE_KNOT = registerBlock(
        ROPE_KNOT_KEY,
        new RopeKnotBlock(ropeKnotProps(ROPE_KNOT_KEY))
    );

    // --- ARCHITECTURE: BOOK PILE ---
    public static final ResourceKey<Block> BOOK_PILE_KEY = key("book_pile");
    public static final BookPileBlock BOOK_PILE = registerBlock(
        BOOK_PILE_KEY,
        new BookPileBlock(
            BlockBehaviour.Properties.of()
                .setId(BOOK_PILE_KEY)
                .strength(1.5F)
                .sound(SoundType.WOOD)
                .noOcclusion()
        )
    );

    public static final ResourceKey<Block> BOOK_PILE_HORIZONTAL_KEY = key("book_pile_horizontal");
    public static final BookPileHorizontalBlock BOOK_PILE_HORIZONTAL = registerBlock(
        BOOK_PILE_HORIZONTAL_KEY,
        new BookPileHorizontalBlock(
            BlockBehaviour.Properties.of()
                .setId(BOOK_PILE_HORIZONTAL_KEY)
                .strength(1.5F)
                .sound(SoundType.WOOD)
                .noOcclusion()
        )
    );

    // --- CUERDAS: ROPE ---
    public static final ResourceKey<Block> ROPE_KEY = key("rope");
    public static final RopeBlock ROPE = registerBlock(
        ROPE_KEY,
        new RopeBlock(
            BlockBehaviour.Properties.of()
                .setId(ROPE_KEY)
                .strength(0.5F)
                .sound(SoundType.WOOL)
                .noOcclusion()
                .noCollision()
        )
    );

    // --- ESCALERA RÁPIDA DE ORO ---
    public static final ResourceKey<Block> GOLDEN_LADDER_KEY = key("golden_ladder");
    public static final com.rpg.block.GoldenLadderBlock GOLDEN_LADDER = registerBlock(
        GOLDEN_LADDER_KEY,
        new com.rpg.block.GoldenLadderBlock(
            BlockBehaviour.Properties.of()
                .setId(GOLDEN_LADDER_KEY)
                .strength(0.4F)
                .sound(SoundType.METAL)
                .noOcclusion()
                .pushReaction(PushReaction.POPPED)
        )
    );

    // --- FLAX CROP ---
    public static final ResourceKey<Block> FLAX_KEY = key("flax");
    public static final TallCropBlock FLAX = registerBlock(
        FLAX_KEY,
        new TallCropBlock(
            cropProps(FLAX_KEY),
            () -> ModItems.FLAX_SEEDS,
            () -> ModItems.FLAX
        )
    );

    // --- WILD FLAX (FLOWER VARIANT) ---
    public static final ResourceKey<Block> WILD_FLAX_KEY = key("wild_flax");
    public static final WildFlaxBlock WILD_FLAX = registerBlock(
        WILD_FLAX_KEY,
        new WildFlaxBlock(
            BlockBehaviour.Properties.of()
                .setId(WILD_FLAX_KEY)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.POPPED)
        )
    );

    // --- NATURE / PLANTS ---
    public static final ResourceKey<Block> BEACH_GRASS_KEY = key("beach_grass");
    public static final BeachGrassBlock BEACH_GRASS = registerBlock(
        BEACH_GRASS_KEY,
        new BeachGrassBlock(
            BlockBehaviour.Properties.of()
                .setId(BEACH_GRASS_KEY)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> TALL_BEACH_GRASS_KEY = key("tall_beach_grass");
    public static final TallBeachGrassBlock TALL_BEACH_GRASS = registerBlock(
        TALL_BEACH_GRASS_KEY,
        new TallBeachGrassBlock(
            BlockBehaviour.Properties.of()
                .setId(TALL_BEACH_GRASS_KEY)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> DRY_GRASS_KEY = key("dry_grass");
    public static final DryGrassBlock DRY_GRASS = registerBlock(
        DRY_GRASS_KEY,
        new DryGrassBlock(
            BlockBehaviour.Properties.of()
                .setId(DRY_GRASS_KEY)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> TALL_DRY_GRASS_KEY = key("tall_dry_grass");
    public static final TallDryGrassBlock TALL_DRY_GRASS = registerBlock(
        TALL_DRY_GRASS_KEY,
        new TallDryGrassBlock(
            BlockBehaviour.Properties.of()
                .setId(TALL_DRY_GRASS_KEY)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> DRY_BUSH_KEY = key("dry_bush");
    public static final DryBushBlock DRY_BUSH = registerBlock(
        DRY_BUSH_KEY,
        new DryBushBlock(
            BlockBehaviour.Properties.of()
                .setId(DRY_BUSH_KEY)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> TALL_DRY_BUSH_KEY = key("tall_dry_bush");
    public static final TallDryBushBlock TALL_DRY_BUSH = registerBlock(
        TALL_DRY_BUSH_KEY,
        new TallDryBushBlock(
            BlockBehaviour.Properties.of()
                .setId(TALL_DRY_BUSH_KEY)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> ORANGE_MYCENA_KEY = key("orange_mycena");
    public static final OrangeMycenaBlock ORANGE_MYCENA = registerBlock(
        ORANGE_MYCENA_KEY,
        new OrangeMycenaBlock(
            BlockBehaviour.Properties.of()
                .setId(ORANGE_MYCENA_KEY)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .lightLevel(state -> 3)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> TALL_ORANGE_MYCENA_KEY = key("tall_orange_mycena");
    public static final TallOrangeMycenaBlock TALL_ORANGE_MYCENA = registerBlock(
        TALL_ORANGE_MYCENA_KEY,
        new TallOrangeMycenaBlock(
            BlockBehaviour.Properties.of()
                .setId(TALL_ORANGE_MYCENA_KEY)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .lightLevel(state -> 5)
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> CATTAIL_KEY = key("cattail");
    public static final CattailBlock CATTAIL = registerBlock(
        CATTAIL_KEY,
        new CattailBlock(
            BlockBehaviour.Properties.of()
                .setId(CATTAIL_KEY)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> LOTUS_PAD_KEY = key("lotus_pad");
    public static final LotusPadBlock LOTUS_PAD = registerBlock(
        LOTUS_PAD_KEY,
        new LotusPadBlock(
            BlockBehaviour.Properties.of()
                .setId(LOTUS_PAD_KEY)
                .instabreak()
                .sound(SoundType.LILY_PAD)
                .noOcclusion()
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> PINK_LOTUS_KEY = key("pink_lotus");
    public static final LotusPadBlock PINK_LOTUS = registerBlock(
        PINK_LOTUS_KEY,
        new LotusPadBlock(
            BlockBehaviour.Properties.of()
                .setId(PINK_LOTUS_KEY)
                .instabreak()
                .sound(SoundType.LILY_PAD)
                .noOcclusion()
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> PURPLE_LOTUS_KEY = key("purple_lotus");
    public static final LotusPadBlock PURPLE_LOTUS = registerBlock(
        PURPLE_LOTUS_KEY,
        new LotusPadBlock(
            BlockBehaviour.Properties.of()
                .setId(PURPLE_LOTUS_KEY)
                .instabreak()
                .sound(SoundType.LILY_PAD)
                .noOcclusion()
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> WHITE_LOTUS_KEY = key("white_lotus");
    public static final LotusPadBlock WHITE_LOTUS = registerBlock(
        WHITE_LOTUS_KEY,
        new LotusPadBlock(
            BlockBehaviour.Properties.of()
                .setId(WHITE_LOTUS_KEY)
                .instabreak()
                .sound(SoundType.LILY_PAD)
                .noOcclusion()
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> SMALL_LILY_KEY = key("small_lily");
    public static final LotusPadBlock SMALL_LILY = registerBlock(
        SMALL_LILY_KEY,
        new LotusPadBlock(
            BlockBehaviour.Properties.of()
                .setId(SMALL_LILY_KEY)
                .instabreak()
                .sound(SoundType.LILY_PAD)
                .noOcclusion()
                .pushReaction(PushReaction.POPPED)
        )
    );

    // --- Glazed Terracotta Decorated Pots (16 colors) ---
    private static BlockBehaviour.Properties glazedPotProps(ResourceKey<Block> key, DyeColor color) {
        return BlockBehaviour.Properties.of()
            .setId(key)
            .mapColor(color.getMapColor())
            .strength(0.0F, 0.0F)
            .pushReaction(PushReaction.POPPED)
            .noOcclusion();
    }

    public static final ResourceKey<Block> WHITE_GLAZED_DECORATED_POT_KEY = key("white_glazed_decorated_pot");
    public static final GlazedDecoratedPotBlock WHITE_GLAZED_DECORATED_POT = registerBlock(WHITE_GLAZED_DECORATED_POT_KEY, new GlazedDecoratedPotBlock(DyeColor.WHITE, glazedPotProps(WHITE_GLAZED_DECORATED_POT_KEY, DyeColor.WHITE)));

    public static final ResourceKey<Block> ORANGE_GLAZED_DECORATED_POT_KEY = key("orange_glazed_decorated_pot");
    public static final GlazedDecoratedPotBlock ORANGE_GLAZED_DECORATED_POT = registerBlock(ORANGE_GLAZED_DECORATED_POT_KEY, new GlazedDecoratedPotBlock(DyeColor.ORANGE, glazedPotProps(ORANGE_GLAZED_DECORATED_POT_KEY, DyeColor.ORANGE)));

    public static final ResourceKey<Block> MAGENTA_GLAZED_DECORATED_POT_KEY = key("magenta_glazed_decorated_pot");
    public static final GlazedDecoratedPotBlock MAGENTA_GLAZED_DECORATED_POT = registerBlock(MAGENTA_GLAZED_DECORATED_POT_KEY, new GlazedDecoratedPotBlock(DyeColor.MAGENTA, glazedPotProps(MAGENTA_GLAZED_DECORATED_POT_KEY, DyeColor.MAGENTA)));

    public static final ResourceKey<Block> LIGHT_BLUE_GLAZED_DECORATED_POT_KEY = key("light_blue_glazed_decorated_pot");
    public static final GlazedDecoratedPotBlock LIGHT_BLUE_GLAZED_DECORATED_POT = registerBlock(LIGHT_BLUE_GLAZED_DECORATED_POT_KEY, new GlazedDecoratedPotBlock(DyeColor.LIGHT_BLUE, glazedPotProps(LIGHT_BLUE_GLAZED_DECORATED_POT_KEY, DyeColor.LIGHT_BLUE)));

    public static final ResourceKey<Block> YELLOW_GLAZED_DECORATED_POT_KEY = key("yellow_glazed_decorated_pot");
    public static final GlazedDecoratedPotBlock YELLOW_GLAZED_DECORATED_POT = registerBlock(YELLOW_GLAZED_DECORATED_POT_KEY, new GlazedDecoratedPotBlock(DyeColor.YELLOW, glazedPotProps(YELLOW_GLAZED_DECORATED_POT_KEY, DyeColor.YELLOW)));

    public static final ResourceKey<Block> LIME_GLAZED_DECORATED_POT_KEY = key("lime_glazed_decorated_pot");
    public static final GlazedDecoratedPotBlock LIME_GLAZED_DECORATED_POT = registerBlock(LIME_GLAZED_DECORATED_POT_KEY, new GlazedDecoratedPotBlock(DyeColor.LIME, glazedPotProps(LIME_GLAZED_DECORATED_POT_KEY, DyeColor.LIME)));

    public static final ResourceKey<Block> PINK_GLAZED_DECORATED_POT_KEY = key("pink_glazed_decorated_pot");
    public static final GlazedDecoratedPotBlock PINK_GLAZED_DECORATED_POT = registerBlock(PINK_GLAZED_DECORATED_POT_KEY, new GlazedDecoratedPotBlock(DyeColor.PINK, glazedPotProps(PINK_GLAZED_DECORATED_POT_KEY, DyeColor.PINK)));

    public static final ResourceKey<Block> GRAY_GLAZED_DECORATED_POT_KEY = key("gray_glazed_decorated_pot");
    public static final GlazedDecoratedPotBlock GRAY_GLAZED_DECORATED_POT = registerBlock(GRAY_GLAZED_DECORATED_POT_KEY, new GlazedDecoratedPotBlock(DyeColor.GRAY, glazedPotProps(GRAY_GLAZED_DECORATED_POT_KEY, DyeColor.GRAY)));

    public static final ResourceKey<Block> LIGHT_GRAY_GLAZED_DECORATED_POT_KEY = key("light_gray_glazed_decorated_pot");
    public static final GlazedDecoratedPotBlock LIGHT_GRAY_GLAZED_DECORATED_POT = registerBlock(LIGHT_GRAY_GLAZED_DECORATED_POT_KEY, new GlazedDecoratedPotBlock(DyeColor.LIGHT_GRAY, glazedPotProps(LIGHT_GRAY_GLAZED_DECORATED_POT_KEY, DyeColor.LIGHT_GRAY)));

    public static final ResourceKey<Block> CYAN_GLAZED_DECORATED_POT_KEY = key("cyan_glazed_decorated_pot");
    public static final GlazedDecoratedPotBlock CYAN_GLAZED_DECORATED_POT = registerBlock(CYAN_GLAZED_DECORATED_POT_KEY, new GlazedDecoratedPotBlock(DyeColor.CYAN, glazedPotProps(CYAN_GLAZED_DECORATED_POT_KEY, DyeColor.CYAN)));

    public static final ResourceKey<Block> PURPLE_GLAZED_DECORATED_POT_KEY = key("purple_glazed_decorated_pot");
    public static final GlazedDecoratedPotBlock PURPLE_GLAZED_DECORATED_POT = registerBlock(PURPLE_GLAZED_DECORATED_POT_KEY, new GlazedDecoratedPotBlock(DyeColor.PURPLE, glazedPotProps(PURPLE_GLAZED_DECORATED_POT_KEY, DyeColor.PURPLE)));

    public static final ResourceKey<Block> BLUE_GLAZED_DECORATED_POT_KEY = key("blue_glazed_decorated_pot");
    public static final GlazedDecoratedPotBlock BLUE_GLAZED_DECORATED_POT = registerBlock(BLUE_GLAZED_DECORATED_POT_KEY, new GlazedDecoratedPotBlock(DyeColor.BLUE, glazedPotProps(BLUE_GLAZED_DECORATED_POT_KEY, DyeColor.BLUE)));

    public static final ResourceKey<Block> BROWN_GLAZED_DECORATED_POT_KEY = key("brown_glazed_decorated_pot");
    public static final GlazedDecoratedPotBlock BROWN_GLAZED_DECORATED_POT = registerBlock(BROWN_GLAZED_DECORATED_POT_KEY, new GlazedDecoratedPotBlock(DyeColor.BROWN, glazedPotProps(BROWN_GLAZED_DECORATED_POT_KEY, DyeColor.BROWN)));

    public static final ResourceKey<Block> GREEN_GLAZED_DECORATED_POT_KEY = key("green_glazed_decorated_pot");
    public static final GlazedDecoratedPotBlock GREEN_GLAZED_DECORATED_POT = registerBlock(GREEN_GLAZED_DECORATED_POT_KEY, new GlazedDecoratedPotBlock(DyeColor.GREEN, glazedPotProps(GREEN_GLAZED_DECORATED_POT_KEY, DyeColor.GREEN)));

    public static final ResourceKey<Block> RED_GLAZED_DECORATED_POT_KEY = key("red_glazed_decorated_pot");
    public static final GlazedDecoratedPotBlock RED_GLAZED_DECORATED_POT = registerBlock(RED_GLAZED_DECORATED_POT_KEY, new GlazedDecoratedPotBlock(DyeColor.RED, glazedPotProps(RED_GLAZED_DECORATED_POT_KEY, DyeColor.RED)));

    public static final ResourceKey<Block> BLACK_GLAZED_DECORATED_POT_KEY = key("black_glazed_decorated_pot");
    public static final GlazedDecoratedPotBlock BLACK_GLAZED_DECORATED_POT = registerBlock(BLACK_GLAZED_DECORATED_POT_KEY, new GlazedDecoratedPotBlock(DyeColor.BLACK, glazedPotProps(BLACK_GLAZED_DECORATED_POT_KEY, DyeColor.BLACK)));

    // --- Material Decorated Pots (Nether Brick, Prismarine, Resin Brick) ---
    private static BlockBehaviour.Properties materialPotProps(ResourceKey<Block> key, MapColor color) {
        return BlockBehaviour.Properties.of()
            .setId(key)
            .mapColor(color)
            .strength(0.0F, 0.0F)
            .pushReaction(PushReaction.POPPED)
            .noOcclusion();
    }

    public static final ResourceKey<Block> NETHER_BRICK_DECORATED_POT_KEY = key("nether_brick_decorated_pot");
    public static final MaterialDecoratedPotBlock NETHER_BRICK_DECORATED_POT = registerBlock(
        NETHER_BRICK_DECORATED_POT_KEY,
        new MaterialDecoratedPotBlock(MaterialDecoratedPotBlock.Material.NETHER_BRICK, materialPotProps(NETHER_BRICK_DECORATED_POT_KEY, MapColor.NETHER))
    );

    public static final ResourceKey<Block> PRISMARINE_DECORATED_POT_KEY = key("prismarine_decorated_pot");
    public static final MaterialDecoratedPotBlock PRISMARINE_DECORATED_POT = registerBlock(
        PRISMARINE_DECORATED_POT_KEY,
        new MaterialDecoratedPotBlock(MaterialDecoratedPotBlock.Material.PRISMARINE, materialPotProps(PRISMARINE_DECORATED_POT_KEY, MapColor.COLOR_CYAN))
    );

    public static final ResourceKey<Block> RESIN_BRICK_DECORATED_POT_KEY = key("resin_brick_decorated_pot");
    public static final MaterialDecoratedPotBlock RESIN_BRICK_DECORATED_POT = registerBlock(
        RESIN_BRICK_DECORATED_POT_KEY,
        new MaterialDecoratedPotBlock(MaterialDecoratedPotBlock.Material.RESIN_BRICK, materialPotProps(RESIN_BRICK_DECORATED_POT_KEY, MapColor.COLOR_ORANGE))
    );

    public static final GlazedDecoratedPotBlock[] GLAZED_DECORATED_POTS = {
        WHITE_GLAZED_DECORATED_POT, ORANGE_GLAZED_DECORATED_POT, MAGENTA_GLAZED_DECORATED_POT, LIGHT_BLUE_GLAZED_DECORATED_POT,
        YELLOW_GLAZED_DECORATED_POT, LIME_GLAZED_DECORATED_POT, PINK_GLAZED_DECORATED_POT, GRAY_GLAZED_DECORATED_POT,
        LIGHT_GRAY_GLAZED_DECORATED_POT, CYAN_GLAZED_DECORATED_POT, PURPLE_GLAZED_DECORATED_POT, BLUE_GLAZED_DECORATED_POT,
        BROWN_GLAZED_DECORATED_POT, GREEN_GLAZED_DECORATED_POT, RED_GLAZED_DECORATED_POT, BLACK_GLAZED_DECORATED_POT
    };

    public static final Block[] CUSTOM_DECORATED_POTS = {
        WHITE_GLAZED_DECORATED_POT, ORANGE_GLAZED_DECORATED_POT, MAGENTA_GLAZED_DECORATED_POT, LIGHT_BLUE_GLAZED_DECORATED_POT,
        YELLOW_GLAZED_DECORATED_POT, LIME_GLAZED_DECORATED_POT, PINK_GLAZED_DECORATED_POT, GRAY_GLAZED_DECORATED_POT,
        LIGHT_GRAY_GLAZED_DECORATED_POT, CYAN_GLAZED_DECORATED_POT, PURPLE_GLAZED_DECORATED_POT, BLUE_GLAZED_DECORATED_POT,
        BROWN_GLAZED_DECORATED_POT, GREEN_GLAZED_DECORATED_POT, RED_GLAZED_DECORATED_POT, BLACK_GLAZED_DECORATED_POT,
        NETHER_BRICK_DECORATED_POT, PRISMARINE_DECORATED_POT, RESIN_BRICK_DECORATED_POT
    };

    // ==========================================
    // PRISMA CRAFT FUNCTIONAL & DECORATIVE BLOCKS (PHASE 2)
    // ==========================================
    public static final ResourceKey<Block> GLOW_TORCH_KEY = key("glow_torch");
    public static final com.rpg.lighting.block.GlowTorchBlock GLOW_TORCH = registerBlock(
        GLOW_TORCH_KEY,
        new com.rpg.lighting.block.GlowTorchBlock(
            BlockBehaviour.Properties.of()
                .setId(GLOW_TORCH_KEY)
                .noCollision()
                .instabreak()
                .lightLevel(state -> 14)
                .sound(SoundType.WOOD)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> GLOW_WALL_TORCH_KEY = key("glow_wall_torch");
    public static final com.rpg.lighting.block.GlowWallTorchBlock GLOW_WALL_TORCH = registerBlock(
        GLOW_WALL_TORCH_KEY,
        new com.rpg.lighting.block.GlowWallTorchBlock(
            BlockBehaviour.Properties.of()
                .setId(GLOW_WALL_TORCH_KEY)
                .noCollision()
                .instabreak()
                .lightLevel(state -> 14)
                .sound(SoundType.WOOD)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> DARK_PRISMARINE_COLUMN_KEY = key("dark_prismarine_column");
    public static final RotatedPillarBlock DARK_PRISMARINE_COLUMN = registerBlock(
        DARK_PRISMARINE_COLUMN_KEY,
        new RotatedPillarBlock(
            BlockBehaviour.Properties.of()
                .setId(DARK_PRISMARINE_COLUMN_KEY)
                .mapColor(MapColor.COLOR_CYAN)
                .requiresCorrectToolForDrops()
                .strength(1.5F, 6.0F)
                .sound(SoundType.STONE)
        )
    );

    public static final ResourceKey<Block> CHISELED_PRISMARINE_KEY = key("chiseled_prismarine");
    public static final Block CHISELED_PRISMARINE = registerBlock(
        CHISELED_PRISMARINE_KEY,
        new Block(
            BlockBehaviour.Properties.of()
                .setId(CHISELED_PRISMARINE_KEY)
                .mapColor(MapColor.COLOR_CYAN)
                .requiresCorrectToolForDrops()
                .strength(1.5F, 6.0F)
                .sound(SoundType.STONE)
        )
    );

    public static final ResourceKey<Block> FISHTRAP_KEY = key("fishtrap");
    public static final com.rpg.block.FishtrapBlock FISHTRAP = registerBlock(
        FISHTRAP_KEY,
        new com.rpg.block.FishtrapBlock(
            BlockBehaviour.Properties.of()
                .setId(FISHTRAP_KEY)
                .strength(2.0F)
                .sound(SoundType.WOOD)
                .noOcclusion()
        )
    );

    public static final ResourceKey<Block> JELLY_BLOCK_KEY = key("jelly_block");
    public static final Block JELLY_BLOCK = registerBlock(
        JELLY_BLOCK_KEY,
        new com.rpg.block.marine.JellyBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_LIGHT_BLUE)
                .friction(0.8F)
                .sound(SoundType.SLIME_BLOCK)
                .noOcclusion()
                .setId(JELLY_BLOCK_KEY)
        )
    );

    public static final ResourceKey<Block> FISH_STANDER_KEY = key("fish_stander");
    public static final Block FISH_STANDER = registerBlock(
        FISH_STANDER_KEY,
        new com.rpg.block.marine.FishStanderBlock(
            BlockBehaviour.Properties.of()
                .setId(FISH_STANDER_KEY)
                .strength(2.0F)
                .sound(SoundType.WOOD)
                .noOcclusion()
        )
    );

    // --- Desert Caves Blocks (Eternal Caves) ---
    public static final ResourceKey<Block> LIMESTONE_KEY = key("limestone");
    public static final Block LIMESTONE = registerBlock(
        LIMESTONE_KEY,
        new Block(
            BlockBehaviour.Properties.of()
                .setId(LIMESTONE_KEY)
                .mapColor(MapColor.SAND)
                .strength(1.5F, 6.0F)
                .sound(SoundType.STONE)
                .requiresCorrectToolForDrops()
        )
    );

    public static final ResourceKey<Block> WET_SAND_KEY = key("wet_sand");
    public static final Block WET_SAND = registerBlock(
        WET_SAND_KEY,
        new Block(
            BlockBehaviour.Properties.of()
                .setId(WET_SAND_KEY)
                .mapColor(MapColor.SAND)
                .strength(0.5F)
                .sound(SoundType.SAND)
        )
    );

    public static final ResourceKey<Block> SAND_LAYER_KEY = key("sand_layer");
    public static final SandLayerBlock SAND_LAYER = registerBlock(
        SAND_LAYER_KEY,
        new SandLayerBlock(
            BlockBehaviour.Properties.of()
                .setId(SAND_LAYER_KEY)
                .strength(0.1F)
                .sound(SoundType.SAND)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> QUICKSAND_KEY = key("quicksand");
    public static final QuicksandBlock QUICKSAND = registerBlock(
        QUICKSAND_KEY,
        new QuicksandBlock(
            BlockBehaviour.Properties.of()
                .setId(QUICKSAND_KEY)
                .strength(0.5F)
                .sound(SoundType.SAND)
                .noCollision()
        )
    );

    public static final ResourceKey<Block> FALLING_SAND_KEY = key("falling_sand");
    public static final FallingSandBlock FALLING_SAND = registerBlock(
        FALLING_SAND_KEY,
        new FallingSandBlock(
            BlockBehaviour.Properties.of()
                .setId(FALLING_SAND_KEY)
                .noCollision()
                .instabreak()
                .sound(SoundType.SAND)
                .lightLevel(state -> 4)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> BULBOUS_CACTUS_KEY = key("bulbous_cactus");
    public static final BulbousCactusBlock BULBOUS_CACTUS = registerBlock(
        BULBOUS_CACTUS_KEY,
        new BulbousCactusBlock(
            BlockBehaviour.Properties.of()
                .setId(BULBOUS_CACTUS_KEY)
                .strength(0.4F)
                .sound(SoundType.WOOL)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> SAGUARO_CACTUS_KEY = key("saguaro_cactus");
    public static final SaguaroCactusBlock SAGUARO_CACTUS = registerBlock(
        SAGUARO_CACTUS_KEY,
        new SaguaroCactusBlock(
            BlockBehaviour.Properties.of()
                .setId(SAGUARO_CACTUS_KEY)
                .strength(0.4F)
                .sound(SoundType.WOOL)
                .noOcclusion()
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> GLOWROOT_KEY = key("glowroot");
    public static final GlowrootBlock GLOWROOT = registerBlock(
        GLOWROOT_KEY,
        new GlowrootBlock(
            BlockBehaviour.Properties.of()
                .setId(GLOWROOT_KEY)
                .noCollision()
                .instabreak()
                .sound(SoundType.ROOTS)
                .lightLevel(state -> 11)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> PALM_BUSH_KEY = key("palm_bush");
    public static final DesertBushBlock PALM_BUSH = registerBlock(
        PALM_BUSH_KEY,
        new DesertBushBlock(
            BlockBehaviour.Properties.of()
                .setId(PALM_BUSH_KEY)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .pushReaction(PushReaction.POPPED)
        )
    );

    public static final ResourceKey<Block> ARID_BUSH_KEY = key("arid_bush");
    public static final DesertBushBlock ARID_BUSH = registerBlock(
        ARID_BUSH_KEY,
        new DesertBushBlock(
            BlockBehaviour.Properties.of()
                .setId(ARID_BUSH_KEY)
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .pushReaction(PushReaction.POPPED)
        )
    );



    private static BlockBehaviour.Properties ropeKnotProps(ResourceKey<Block> key) {
        return BlockBehaviour.Properties.of()
            .setId(key)
            .strength(2.0F)
            .sound(SoundType.WOOD)
            .noOcclusion();
    }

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

    private static BlockBehaviour.Properties sconceProps(ResourceKey<Block> key, int lightLevel) {
        return BlockBehaviour.Properties.of()
            .setId(key)
            .noCollision()
            .instabreak()
            .lightLevel(state -> state.getValue(SconceBlock.LIT) ? lightLevel : 0)
            .sound(SoundType.METAL)
            .pushReaction(PushReaction.POPPED);
    }


    private static <T extends Block> T registerBlock(ResourceKey<Block> key, T block) {
        return Registry.register(BuiltInRegistries.BLOCK, key, block);
    }

    // --- Twigs Phase 1: stone families (base blocks) ---
    public static final ResourceKey<Block> RHYOLITE_KEY = key("rhyolite");
    public static final RotatedPillarBlock RHYOLITE = registerBlock(RHYOLITE_KEY, new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(RHYOLITE_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final ResourceKey<Block> SCHIST_KEY = key("schist");
    public static final Block SCHIST = registerBlock(SCHIST_KEY, new Block(BlockBehaviour.Properties.of().setId(SCHIST_KEY).mapColor(MapColor.STONE).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final ResourceKey<Block> BLOODSTONE_KEY = key("bloodstone");
    public static final Block BLOODSTONE = registerBlock(BLOODSTONE_KEY, new Block(BlockBehaviour.Properties.of().setId(BLOODSTONE_KEY).mapColor(MapColor.NETHER).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    // --- Twigs Phase 1: stone stairs/slabs/walls ---
    public static final ResourceKey<Block> RHYOLITE_STAIRS_KEY = key("rhyolite_stairs");
    public static final StairBlock RHYOLITE_STAIRS = registerBlock(RHYOLITE_STAIRS_KEY, new StairBlock(ModBlocks.RHYOLITE.defaultBlockState(), BlockBehaviour.Properties.of().setId(RHYOLITE_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> RHYOLITE_SLAB_KEY = key("rhyolite_slab");
    public static final SlabBlock RHYOLITE_SLAB = registerBlock(RHYOLITE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(RHYOLITE_SLAB_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> RHYOLITE_WALL_KEY = key("rhyolite_wall");
    public static final WallBlock RHYOLITE_WALL = registerBlock(RHYOLITE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(RHYOLITE_WALL_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final ResourceKey<Block> SCHIST_STAIRS_KEY = key("schist_stairs");
    public static final StairBlock SCHIST_STAIRS = registerBlock(SCHIST_STAIRS_KEY, new StairBlock(ModBlocks.SCHIST.defaultBlockState(), BlockBehaviour.Properties.of().setId(SCHIST_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SCHIST_SLAB_KEY = key("schist_slab");
    public static final SlabBlock SCHIST_SLAB = registerBlock(SCHIST_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(SCHIST_SLAB_KEY).mapColor(MapColor.STONE).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SCHIST_WALL_KEY = key("schist_wall");
    public static final WallBlock SCHIST_WALL = registerBlock(SCHIST_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(SCHIST_WALL_KEY).mapColor(MapColor.STONE).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final ResourceKey<Block> BLOODSTONE_STAIRS_KEY = key("bloodstone_stairs");
    public static final StairBlock BLOODSTONE_STAIRS = registerBlock(BLOODSTONE_STAIRS_KEY, new StairBlock(ModBlocks.BLOODSTONE.defaultBlockState(), BlockBehaviour.Properties.of().setId(BLOODSTONE_STAIRS_KEY).mapColor(MapColor.NETHER).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BLOODSTONE_SLAB_KEY = key("bloodstone_slab");
    public static final SlabBlock BLOODSTONE_SLAB = registerBlock(BLOODSTONE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(BLOODSTONE_SLAB_KEY).mapColor(MapColor.NETHER).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BLOODSTONE_WALL_KEY = key("bloodstone_wall");
    public static final WallBlock BLOODSTONE_WALL = registerBlock(BLOODSTONE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(BLOODSTONE_WALL_KEY).mapColor(MapColor.NETHER).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    // --- Twigs Phase 1: Lote C (polished/bricks/cracked) ---
    // Rhyolite
    public static final ResourceKey<Block> POLISHED_RHYOLITE_KEY = key("polished_rhyolite");
    public static final Block POLISHED_RHYOLITE = registerBlock(POLISHED_RHYOLITE_KEY, new Block(BlockBehaviour.Properties.of().setId(POLISHED_RHYOLITE_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_RHYOLITE_STAIRS_KEY = key("polished_rhyolite_stairs");
    public static final StairBlock POLISHED_RHYOLITE_STAIRS = registerBlock(POLISHED_RHYOLITE_STAIRS_KEY, new StairBlock(ModBlocks.POLISHED_RHYOLITE.defaultBlockState(), BlockBehaviour.Properties.of().setId(POLISHED_RHYOLITE_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_RHYOLITE_SLAB_KEY = key("polished_rhyolite_slab");
    public static final SlabBlock POLISHED_RHYOLITE_SLAB = registerBlock(POLISHED_RHYOLITE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(POLISHED_RHYOLITE_SLAB_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final ResourceKey<Block> POLISHED_RHYOLITE_BRICKS_KEY = key("polished_rhyolite_bricks");
    public static final Block POLISHED_RHYOLITE_BRICKS = registerBlock(POLISHED_RHYOLITE_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(POLISHED_RHYOLITE_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_RHYOLITE_BRICK_STAIRS_KEY = key("polished_rhyolite_brick_stairs");
    public static final StairBlock POLISHED_RHYOLITE_BRICK_STAIRS = registerBlock(POLISHED_RHYOLITE_BRICK_STAIRS_KEY, new StairBlock(ModBlocks.POLISHED_RHYOLITE_BRICKS.defaultBlockState(), BlockBehaviour.Properties.of().setId(POLISHED_RHYOLITE_BRICK_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_RHYOLITE_BRICK_SLAB_KEY = key("polished_rhyolite_brick_slab");
    public static final SlabBlock POLISHED_RHYOLITE_BRICK_SLAB = registerBlock(POLISHED_RHYOLITE_BRICK_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(POLISHED_RHYOLITE_BRICK_SLAB_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_RHYOLITE_BRICK_WALL_KEY = key("polished_rhyolite_brick_wall");
    public static final WallBlock POLISHED_RHYOLITE_BRICK_WALL = registerBlock(POLISHED_RHYOLITE_BRICK_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(POLISHED_RHYOLITE_BRICK_WALL_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final ResourceKey<Block> CRACKED_POLISHED_RHYOLITE_BRICKS_KEY = key("cracked_polished_rhyolite_bricks");
    public static final Block CRACKED_POLISHED_RHYOLITE_BRICKS = registerBlock(CRACKED_POLISHED_RHYOLITE_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(CRACKED_POLISHED_RHYOLITE_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    // Schist
    public static final ResourceKey<Block> POLISHED_SCHIST_KEY = key("polished_schist");
    public static final Block POLISHED_SCHIST = registerBlock(POLISHED_SCHIST_KEY, new Block(BlockBehaviour.Properties.of().setId(POLISHED_SCHIST_KEY).mapColor(MapColor.STONE).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_SCHIST_STAIRS_KEY = key("polished_schist_stairs");
    public static final StairBlock POLISHED_SCHIST_STAIRS = registerBlock(POLISHED_SCHIST_STAIRS_KEY, new StairBlock(ModBlocks.POLISHED_SCHIST.defaultBlockState(), BlockBehaviour.Properties.of().setId(POLISHED_SCHIST_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_SCHIST_SLAB_KEY = key("polished_schist_slab");
    public static final SlabBlock POLISHED_SCHIST_SLAB = registerBlock(POLISHED_SCHIST_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(POLISHED_SCHIST_SLAB_KEY).mapColor(MapColor.STONE).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final ResourceKey<Block> POLISHED_SCHIST_BRICKS_KEY = key("polished_schist_bricks");
    public static final Block POLISHED_SCHIST_BRICKS = registerBlock(POLISHED_SCHIST_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(POLISHED_SCHIST_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_SCHIST_BRICK_STAIRS_KEY = key("polished_schist_brick_stairs");
    public static final StairBlock POLISHED_SCHIST_BRICK_STAIRS = registerBlock(POLISHED_SCHIST_BRICK_STAIRS_KEY, new StairBlock(ModBlocks.POLISHED_SCHIST_BRICKS.defaultBlockState(), BlockBehaviour.Properties.of().setId(POLISHED_SCHIST_BRICK_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_SCHIST_BRICK_SLAB_KEY = key("polished_schist_brick_slab");
    public static final SlabBlock POLISHED_SCHIST_BRICK_SLAB = registerBlock(POLISHED_SCHIST_BRICK_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(POLISHED_SCHIST_BRICK_SLAB_KEY).mapColor(MapColor.STONE).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_SCHIST_BRICK_WALL_KEY = key("polished_schist_brick_wall");
    public static final WallBlock POLISHED_SCHIST_BRICK_WALL = registerBlock(POLISHED_SCHIST_BRICK_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(POLISHED_SCHIST_BRICK_WALL_KEY).mapColor(MapColor.STONE).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final ResourceKey<Block> CRACKED_POLISHED_SCHIST_BRICKS_KEY = key("cracked_polished_schist_bricks");
    public static final Block CRACKED_POLISHED_SCHIST_BRICKS = registerBlock(CRACKED_POLISHED_SCHIST_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(CRACKED_POLISHED_SCHIST_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    // Bloodstone
    public static final ResourceKey<Block> POLISHED_BLOODSTONE_KEY = key("polished_bloodstone");
    public static final Block POLISHED_BLOODSTONE = registerBlock(POLISHED_BLOODSTONE_KEY, new Block(BlockBehaviour.Properties.of().setId(POLISHED_BLOODSTONE_KEY).mapColor(MapColor.NETHER).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_BLOODSTONE_STAIRS_KEY = key("polished_bloodstone_stairs");
    public static final StairBlock POLISHED_BLOODSTONE_STAIRS = registerBlock(POLISHED_BLOODSTONE_STAIRS_KEY, new StairBlock(ModBlocks.POLISHED_BLOODSTONE.defaultBlockState(), BlockBehaviour.Properties.of().setId(POLISHED_BLOODSTONE_STAIRS_KEY).mapColor(MapColor.NETHER).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_BLOODSTONE_SLAB_KEY = key("polished_bloodstone_slab");
    public static final SlabBlock POLISHED_BLOODSTONE_SLAB = registerBlock(POLISHED_BLOODSTONE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(POLISHED_BLOODSTONE_SLAB_KEY).mapColor(MapColor.NETHER).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final ResourceKey<Block> POLISHED_BLOODSTONE_BRICKS_KEY = key("polished_bloodstone_bricks");
    public static final Block POLISHED_BLOODSTONE_BRICKS = registerBlock(POLISHED_BLOODSTONE_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(POLISHED_BLOODSTONE_BRICKS_KEY).mapColor(MapColor.NETHER).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_BLOODSTONE_BRICK_STAIRS_KEY = key("polished_bloodstone_brick_stairs");
    public static final StairBlock POLISHED_BLOODSTONE_BRICK_STAIRS = registerBlock(POLISHED_BLOODSTONE_BRICK_STAIRS_KEY, new StairBlock(ModBlocks.POLISHED_BLOODSTONE_BRICKS.defaultBlockState(), BlockBehaviour.Properties.of().setId(POLISHED_BLOODSTONE_BRICK_STAIRS_KEY).mapColor(MapColor.NETHER).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_BLOODSTONE_BRICK_SLAB_KEY = key("polished_bloodstone_brick_slab");
    public static final SlabBlock POLISHED_BLOODSTONE_BRICK_SLAB = registerBlock(POLISHED_BLOODSTONE_BRICK_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(POLISHED_BLOODSTONE_BRICK_SLAB_KEY).mapColor(MapColor.NETHER).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_BLOODSTONE_BRICK_WALL_KEY = key("polished_bloodstone_brick_wall");
    public static final WallBlock POLISHED_BLOODSTONE_BRICK_WALL = registerBlock(POLISHED_BLOODSTONE_BRICK_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(POLISHED_BLOODSTONE_BRICK_WALL_KEY).mapColor(MapColor.NETHER).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final ResourceKey<Block> CRACKED_POLISHED_BLOODSTONE_BRICKS_KEY = key("cracked_polished_bloodstone_bricks");
    public static final Block CRACKED_POLISHED_BLOODSTONE_BRICKS = registerBlock(CRACKED_POLISHED_BLOODSTONE_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(CRACKED_POLISHED_BLOODSTONE_BRICKS_KEY).mapColor(MapColor.NETHER).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    // --- Twigs Phase 1: Lote D (columns + copper pillars, basic) ---
    public static final ResourceKey<Block> QUARTZ_COLUMN_KEY = key("quartz_column");
    public static final ColumnBlock QUARTZ_COLUMN = registerBlock(QUARTZ_COLUMN_KEY, new ColumnBlock(BlockBehaviour.Properties.of().setId(QUARTZ_COLUMN_KEY).mapColor(MapColor.QUARTZ).strength(2.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> STONE_COLUMN_KEY = key("stone_column");
    public static final ColumnBlock STONE_COLUMN = registerBlock(STONE_COLUMN_KEY, new ColumnBlock(BlockBehaviour.Properties.of().setId(STONE_COLUMN_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> DEEPSLATE_COLUMN_KEY = key("deepslate_column");
    public static final ColumnBlock DEEPSLATE_COLUMN = registerBlock(DEEPSLATE_COLUMN_KEY, new ColumnBlock(BlockBehaviour.Properties.of().setId(DEEPSLATE_COLUMN_KEY).mapColor(MapColor.DEEPSLATE).strength(3.0F, 6.0F).sound(SoundType.DEEPSLATE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BLACKSTONE_COLUMN_KEY = key("blackstone_column");
    public static final ColumnBlock BLACKSTONE_COLUMN = registerBlock(BLACKSTONE_COLUMN_KEY, new ColumnBlock(BlockBehaviour.Properties.of().setId(BLACKSTONE_COLUMN_KEY).mapColor(MapColor.COLOR_BLACK).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    public static final ResourceKey<Block> COPPER_PILLAR_KEY = key("copper_pillar");
    public static final Block COPPER_PILLAR = registerBlock(COPPER_PILLAR_KEY, new CopperPillarBlock(WeatheringCopper.WeatherState.UNAFFECTED, BlockBehaviour.Properties.of().setId(COPPER_PILLAR_KEY).mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 6.0F).sound(SoundType.COPPER).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> EXPOSED_COPPER_PILLAR_KEY = key("exposed_copper_pillar");
    public static final Block EXPOSED_COPPER_PILLAR = registerBlock(EXPOSED_COPPER_PILLAR_KEY, new CopperPillarBlock(WeatheringCopper.WeatherState.EXPOSED, BlockBehaviour.Properties.of().setId(EXPOSED_COPPER_PILLAR_KEY).mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 6.0F).sound(SoundType.COPPER).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> WEATHERED_COPPER_PILLAR_KEY = key("weathered_copper_pillar");
    public static final Block WEATHERED_COPPER_PILLAR = registerBlock(WEATHERED_COPPER_PILLAR_KEY, new CopperPillarBlock(WeatheringCopper.WeatherState.WEATHERED, BlockBehaviour.Properties.of().setId(WEATHERED_COPPER_PILLAR_KEY).mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 6.0F).sound(SoundType.COPPER).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> OXIDIZED_COPPER_PILLAR_KEY = key("oxidized_copper_pillar");
    public static final Block OXIDIZED_COPPER_PILLAR = registerBlock(OXIDIZED_COPPER_PILLAR_KEY, new CopperPillarBlock(WeatheringCopper.WeatherState.OXIDIZED, BlockBehaviour.Properties.of().setId(OXIDIZED_COPPER_PILLAR_KEY).mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 6.0F).sound(SoundType.COPPER).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> WAXED_COPPER_PILLAR_KEY = key("waxed_copper_pillar");
    public static final Block WAXED_COPPER_PILLAR = registerBlock(WAXED_COPPER_PILLAR_KEY, new Block(BlockBehaviour.Properties.of().setId(WAXED_COPPER_PILLAR_KEY).mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 6.0F).sound(SoundType.COPPER).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> WAXED_EXPOSED_COPPER_PILLAR_KEY = key("waxed_exposed_copper_pillar");
    public static final Block WAXED_EXPOSED_COPPER_PILLAR = registerBlock(WAXED_EXPOSED_COPPER_PILLAR_KEY, new Block(BlockBehaviour.Properties.of().setId(WAXED_EXPOSED_COPPER_PILLAR_KEY).mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 6.0F).sound(SoundType.COPPER).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> WAXED_WEATHERED_COPPER_PILLAR_KEY = key("waxed_weathered_copper_pillar");
    public static final Block WAXED_WEATHERED_COPPER_PILLAR = registerBlock(WAXED_WEATHERED_COPPER_PILLAR_KEY, new Block(BlockBehaviour.Properties.of().setId(WAXED_WEATHERED_COPPER_PILLAR_KEY).mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 6.0F).sound(SoundType.COPPER).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> WAXED_OXIDIZED_COPPER_PILLAR_KEY = key("waxed_oxidized_copper_pillar");
    public static final Block WAXED_OXIDIZED_COPPER_PILLAR = registerBlock(WAXED_OXIDIZED_COPPER_PILLAR_KEY, new Block(BlockBehaviour.Properties.of().setId(WAXED_OXIDIZED_COPPER_PILLAR_KEY).mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 6.0F).sound(SoundType.COPPER).requiresCorrectToolForDrops()));

    // --- Twigs Phase 1: Lote E ---
    public static final ResourceKey<Block> POLISHED_BASALT_BRICKS_KEY = key("polished_basalt_bricks");
    public static final Block POLISHED_BASALT_BRICKS = registerBlock(POLISHED_BASALT_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(POLISHED_BASALT_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SMOOTH_BASALT_BRICKS_KEY = key("smooth_basalt_bricks");
    public static final Block SMOOTH_BASALT_BRICKS = registerBlock(SMOOTH_BASALT_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(SMOOTH_BASALT_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SMOOTH_BASALT_BRICK_STAIRS_KEY = key("smooth_basalt_brick_stairs");
    public static final StairBlock SMOOTH_BASALT_BRICK_STAIRS = registerBlock(SMOOTH_BASALT_BRICK_STAIRS_KEY, new StairBlock(ModBlocks.SMOOTH_BASALT_BRICKS.defaultBlockState(), BlockBehaviour.Properties.of().setId(SMOOTH_BASALT_BRICK_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SMOOTH_BASALT_BRICK_SLAB_KEY = key("smooth_basalt_brick_slab");
    public static final SlabBlock SMOOTH_BASALT_BRICK_SLAB = registerBlock(SMOOTH_BASALT_BRICK_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(SMOOTH_BASALT_BRICK_SLAB_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SMOOTH_BASALT_BRICK_WALL_KEY = key("smooth_basalt_brick_wall");
    public static final WallBlock SMOOTH_BASALT_BRICK_WALL = registerBlock(SMOOTH_BASALT_BRICK_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(SMOOTH_BASALT_BRICK_WALL_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CHISELED_SMOOTH_BASALT_BRICKS_KEY = key("chiseled_smooth_basalt_bricks");
    public static final Block CHISELED_SMOOTH_BASALT_BRICKS = registerBlock(CHISELED_SMOOTH_BASALT_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(CHISELED_SMOOTH_BASALT_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CALCITE_STAIRS_KEY = key("calcite_stairs");
    public static final StairBlock CALCITE_STAIRS = registerBlock(CALCITE_STAIRS_KEY, new StairBlock(Blocks.CALCITE.defaultBlockState(), BlockBehaviour.Properties.of().setId(CALCITE_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CALCITE_SLAB_KEY = key("calcite_slab");
    public static final SlabBlock CALCITE_SLAB = registerBlock(CALCITE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(CALCITE_SLAB_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CALCITE_WALL_KEY = key("calcite_wall");
    public static final WallBlock CALCITE_WALL = registerBlock(CALCITE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(CALCITE_WALL_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_CALCITE_KEY = key("polished_calcite");
    public static final Block POLISHED_CALCITE = registerBlock(POLISHED_CALCITE_KEY, new Block(BlockBehaviour.Properties.of().setId(POLISHED_CALCITE_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_CALCITE_STAIRS_KEY = key("polished_calcite_stairs");
    public static final StairBlock POLISHED_CALCITE_STAIRS = registerBlock(POLISHED_CALCITE_STAIRS_KEY, new StairBlock(ModBlocks.POLISHED_CALCITE.defaultBlockState(), BlockBehaviour.Properties.of().setId(POLISHED_CALCITE_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_CALCITE_SLAB_KEY = key("polished_calcite_slab");
    public static final SlabBlock POLISHED_CALCITE_SLAB = registerBlock(POLISHED_CALCITE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(POLISHED_CALCITE_SLAB_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_CALCITE_BRICKS_KEY = key("polished_calcite_bricks");
    public static final Block POLISHED_CALCITE_BRICKS = registerBlock(POLISHED_CALCITE_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(POLISHED_CALCITE_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_CALCITE_BRICK_STAIRS_KEY = key("polished_calcite_brick_stairs");
    public static final StairBlock POLISHED_CALCITE_BRICK_STAIRS = registerBlock(POLISHED_CALCITE_BRICK_STAIRS_KEY, new StairBlock(ModBlocks.POLISHED_CALCITE_BRICKS.defaultBlockState(), BlockBehaviour.Properties.of().setId(POLISHED_CALCITE_BRICK_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_CALCITE_BRICK_SLAB_KEY = key("polished_calcite_brick_slab");
    public static final SlabBlock POLISHED_CALCITE_BRICK_SLAB = registerBlock(POLISHED_CALCITE_BRICK_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(POLISHED_CALCITE_BRICK_SLAB_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_CALCITE_BRICK_WALL_KEY = key("polished_calcite_brick_wall");
    public static final WallBlock POLISHED_CALCITE_BRICK_WALL = registerBlock(POLISHED_CALCITE_BRICK_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(POLISHED_CALCITE_BRICK_WALL_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CRACKED_POLISHED_CALCITE_BRICKS_KEY = key("cracked_polished_calcite_bricks");
    public static final Block CRACKED_POLISHED_CALCITE_BRICKS = registerBlock(CRACKED_POLISHED_CALCITE_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(CRACKED_POLISHED_CALCITE_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> TUFF_STAIRS_KEY = key("tuff_stairs");
    public static final StairBlock TUFF_STAIRS = registerBlock(TUFF_STAIRS_KEY, new StairBlock(Blocks.TUFF.defaultBlockState(), BlockBehaviour.Properties.of().setId(TUFF_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> TUFF_SLAB_KEY = key("tuff_slab");
    public static final SlabBlock TUFF_SLAB = registerBlock(TUFF_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(TUFF_SLAB_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> TUFF_WALL_KEY = key("tuff_wall");
    public static final WallBlock TUFF_WALL = registerBlock(TUFF_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(TUFF_WALL_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_TUFF_KEY = key("polished_tuff");
    public static final Block POLISHED_TUFF = registerBlock(POLISHED_TUFF_KEY, new Block(BlockBehaviour.Properties.of().setId(POLISHED_TUFF_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_TUFF_STAIRS_KEY = key("polished_tuff_stairs");
    public static final StairBlock POLISHED_TUFF_STAIRS = registerBlock(POLISHED_TUFF_STAIRS_KEY, new StairBlock(ModBlocks.POLISHED_TUFF.defaultBlockState(), BlockBehaviour.Properties.of().setId(POLISHED_TUFF_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_TUFF_SLAB_KEY = key("polished_tuff_slab");
    public static final SlabBlock POLISHED_TUFF_SLAB = registerBlock(POLISHED_TUFF_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(POLISHED_TUFF_SLAB_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_TUFF_BRICKS_KEY = key("polished_tuff_bricks");
    public static final Block POLISHED_TUFF_BRICKS = registerBlock(POLISHED_TUFF_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(POLISHED_TUFF_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_TUFF_BRICK_STAIRS_KEY = key("polished_tuff_brick_stairs");
    public static final StairBlock POLISHED_TUFF_BRICK_STAIRS = registerBlock(POLISHED_TUFF_BRICK_STAIRS_KEY, new StairBlock(ModBlocks.POLISHED_TUFF_BRICKS.defaultBlockState(), BlockBehaviour.Properties.of().setId(POLISHED_TUFF_BRICK_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_TUFF_BRICK_SLAB_KEY = key("polished_tuff_brick_slab");
    public static final SlabBlock POLISHED_TUFF_BRICK_SLAB = registerBlock(POLISHED_TUFF_BRICK_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(POLISHED_TUFF_BRICK_SLAB_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_TUFF_BRICK_WALL_KEY = key("polished_tuff_brick_wall");
    public static final WallBlock POLISHED_TUFF_BRICK_WALL = registerBlock(POLISHED_TUFF_BRICK_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(POLISHED_TUFF_BRICK_WALL_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CRACKED_POLISHED_TUFF_BRICKS_KEY = key("cracked_polished_tuff_bricks");
    public static final Block CRACKED_POLISHED_TUFF_BRICKS = registerBlock(CRACKED_POLISHED_TUFF_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(CRACKED_POLISHED_TUFF_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> MIXED_BRICKS_KEY = key("mixed_bricks");
    public static final Block MIXED_BRICKS = registerBlock(MIXED_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(MIXED_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CHISELED_BRICKS_KEY = key("chiseled_bricks");
    public static final Block CHISELED_BRICKS = registerBlock(CHISELED_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(CHISELED_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CRACKED_BRICKS_KEY = key("cracked_bricks");
    public static final Block CRACKED_BRICKS = registerBlock(CRACKED_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(CRACKED_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> MOSSY_BRICKS_KEY = key("mossy_bricks");
    public static final Block MOSSY_BRICKS = registerBlock(MOSSY_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(MOSSY_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> MOSSY_BRICK_STAIRS_KEY = key("mossy_brick_stairs");
    public static final StairBlock MOSSY_BRICK_STAIRS = registerBlock(MOSSY_BRICK_STAIRS_KEY, new StairBlock(ModBlocks.MOSSY_BRICKS.defaultBlockState(), BlockBehaviour.Properties.of().setId(MOSSY_BRICK_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> MOSSY_BRICK_SLAB_KEY = key("mossy_brick_slab");
    public static final SlabBlock MOSSY_BRICK_SLAB = registerBlock(MOSSY_BRICK_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(MOSSY_BRICK_SLAB_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> MOSSY_BRICK_WALL_KEY = key("mossy_brick_wall");
    public static final WallBlock MOSSY_BRICK_WALL = registerBlock(MOSSY_BRICK_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(MOSSY_BRICK_WALL_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> GRAVEL_BRICKS_KEY = key("gravel_bricks");
    public static final Block GRAVEL_BRICKS = registerBlock(GRAVEL_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(GRAVEL_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> GRAVEL_BRICK_STAIRS_KEY = key("gravel_brick_stairs");
    public static final StairBlock GRAVEL_BRICK_STAIRS = registerBlock(GRAVEL_BRICK_STAIRS_KEY, new StairBlock(ModBlocks.GRAVEL_BRICKS.defaultBlockState(), BlockBehaviour.Properties.of().setId(GRAVEL_BRICK_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> GRAVEL_BRICK_SLAB_KEY = key("gravel_brick_slab");
    public static final SlabBlock GRAVEL_BRICK_SLAB = registerBlock(GRAVEL_BRICK_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(GRAVEL_BRICK_SLAB_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> GRAVEL_BRICK_WALL_KEY = key("gravel_brick_wall");
    public static final WallBlock GRAVEL_BRICK_WALL = registerBlock(GRAVEL_BRICK_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(GRAVEL_BRICK_WALL_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SMOOTH_STONE_BRICKS_KEY = key("smooth_stone_bricks");
    public static final Block SMOOTH_STONE_BRICKS = registerBlock(SMOOTH_STONE_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(SMOOTH_STONE_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SMOOTH_STONE_BRICK_STAIRS_KEY = key("smooth_stone_brick_stairs");
    public static final StairBlock SMOOTH_STONE_BRICK_STAIRS = registerBlock(SMOOTH_STONE_BRICK_STAIRS_KEY, new StairBlock(ModBlocks.SMOOTH_STONE_BRICKS.defaultBlockState(), BlockBehaviour.Properties.of().setId(SMOOTH_STONE_BRICK_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SMOOTH_STONE_BRICK_SLAB_KEY = key("smooth_stone_brick_slab");
    public static final SlabBlock SMOOTH_STONE_BRICK_SLAB = registerBlock(SMOOTH_STONE_BRICK_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(SMOOTH_STONE_BRICK_SLAB_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SMOOTH_STONE_BRICK_WALL_KEY = key("smooth_stone_brick_wall");
    public static final WallBlock SMOOTH_STONE_BRICK_WALL = registerBlock(SMOOTH_STONE_BRICK_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(SMOOTH_STONE_BRICK_WALL_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> COBBLESTONE_BRICKS_KEY = key("cobblestone_bricks");
    public static final Block COBBLESTONE_BRICKS = registerBlock(COBBLESTONE_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(COBBLESTONE_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> COBBLESTONE_BRICK_STAIRS_KEY = key("cobblestone_brick_stairs");
    public static final StairBlock COBBLESTONE_BRICK_STAIRS = registerBlock(COBBLESTONE_BRICK_STAIRS_KEY, new StairBlock(ModBlocks.COBBLESTONE_BRICKS.defaultBlockState(), BlockBehaviour.Properties.of().setId(COBBLESTONE_BRICK_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> COBBLESTONE_BRICK_SLAB_KEY = key("cobblestone_brick_slab");
    public static final SlabBlock COBBLESTONE_BRICK_SLAB = registerBlock(COBBLESTONE_BRICK_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(COBBLESTONE_BRICK_SLAB_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> COBBLESTONE_BRICK_WALL_KEY = key("cobblestone_brick_wall");
    public static final WallBlock COBBLESTONE_BRICK_WALL = registerBlock(COBBLESTONE_BRICK_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(COBBLESTONE_BRICK_WALL_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CRACKED_COBBLESTONE_BRICKS_KEY = key("cracked_cobblestone_bricks");
    public static final Block CRACKED_COBBLESTONE_BRICKS = registerBlock(CRACKED_COBBLESTONE_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(CRACKED_COBBLESTONE_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> MOSSY_COBBLESTONE_BRICKS_KEY = key("mossy_cobblestone_bricks");
    public static final Block MOSSY_COBBLESTONE_BRICKS = registerBlock(MOSSY_COBBLESTONE_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(MOSSY_COBBLESTONE_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> MOSSY_COBBLESTONE_BRICK_STAIRS_KEY = key("mossy_cobblestone_brick_stairs");
    public static final StairBlock MOSSY_COBBLESTONE_BRICK_STAIRS = registerBlock(MOSSY_COBBLESTONE_BRICK_STAIRS_KEY, new StairBlock(ModBlocks.MOSSY_COBBLESTONE_BRICKS.defaultBlockState(), BlockBehaviour.Properties.of().setId(MOSSY_COBBLESTONE_BRICK_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> MOSSY_COBBLESTONE_BRICK_SLAB_KEY = key("mossy_cobblestone_brick_slab");
    public static final SlabBlock MOSSY_COBBLESTONE_BRICK_SLAB = registerBlock(MOSSY_COBBLESTONE_BRICK_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(MOSSY_COBBLESTONE_BRICK_SLAB_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> MOSSY_COBBLESTONE_BRICK_WALL_KEY = key("mossy_cobblestone_brick_wall");
    public static final WallBlock MOSSY_COBBLESTONE_BRICK_WALL = registerBlock(MOSSY_COBBLESTONE_BRICK_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(MOSSY_COBBLESTONE_BRICK_WALL_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> TWISTING_POLISHED_BLACKSTONE_BRICKS_KEY = key("twisting_polished_blackstone_bricks");
    public static final Block TWISTING_POLISHED_BLACKSTONE_BRICKS = registerBlock(TWISTING_POLISHED_BLACKSTONE_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(TWISTING_POLISHED_BLACKSTONE_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> TWISTING_POLISHED_BLACKSTONE_BRICK_STAIRS_KEY = key("twisting_polished_blackstone_brick_stairs");
    public static final StairBlock TWISTING_POLISHED_BLACKSTONE_BRICK_STAIRS = registerBlock(TWISTING_POLISHED_BLACKSTONE_BRICK_STAIRS_KEY, new StairBlock(ModBlocks.TWISTING_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), BlockBehaviour.Properties.of().setId(TWISTING_POLISHED_BLACKSTONE_BRICK_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> TWISTING_POLISHED_BLACKSTONE_BRICK_SLAB_KEY = key("twisting_polished_blackstone_brick_slab");
    public static final SlabBlock TWISTING_POLISHED_BLACKSTONE_BRICK_SLAB = registerBlock(TWISTING_POLISHED_BLACKSTONE_BRICK_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(TWISTING_POLISHED_BLACKSTONE_BRICK_SLAB_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> TWISTING_POLISHED_BLACKSTONE_BRICK_WALL_KEY = key("twisting_polished_blackstone_brick_wall");
    public static final WallBlock TWISTING_POLISHED_BLACKSTONE_BRICK_WALL = registerBlock(TWISTING_POLISHED_BLACKSTONE_BRICK_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(TWISTING_POLISHED_BLACKSTONE_BRICK_WALL_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> WEEPING_POLISHED_BLACKSTONE_BRICKS_KEY = key("weeping_polished_blackstone_bricks");
    public static final Block WEEPING_POLISHED_BLACKSTONE_BRICKS = registerBlock(WEEPING_POLISHED_BLACKSTONE_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(WEEPING_POLISHED_BLACKSTONE_BRICKS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> WEEPING_POLISHED_BLACKSTONE_BRICK_STAIRS_KEY = key("weeping_polished_blackstone_brick_stairs");
    public static final StairBlock WEEPING_POLISHED_BLACKSTONE_BRICK_STAIRS = registerBlock(WEEPING_POLISHED_BLACKSTONE_BRICK_STAIRS_KEY, new StairBlock(ModBlocks.WEEPING_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), BlockBehaviour.Properties.of().setId(WEEPING_POLISHED_BLACKSTONE_BRICK_STAIRS_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> WEEPING_POLISHED_BLACKSTONE_BRICK_SLAB_KEY = key("weeping_polished_blackstone_brick_slab");
    public static final SlabBlock WEEPING_POLISHED_BLACKSTONE_BRICK_SLAB = registerBlock(WEEPING_POLISHED_BLACKSTONE_BRICK_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(WEEPING_POLISHED_BLACKSTONE_BRICK_SLAB_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> WEEPING_POLISHED_BLACKSTONE_BRICK_WALL_KEY = key("weeping_polished_blackstone_brick_wall");
    public static final WallBlock WEEPING_POLISHED_BLACKSTONE_BRICK_WALL = registerBlock(WEEPING_POLISHED_BLACKSTONE_BRICK_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(WEEPING_POLISHED_BLACKSTONE_BRICK_WALL_KEY).mapColor(MapColor.STONE).strength(1.5F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    // --- Twigs Phase 1: Lote F ---
    public static final ResourceKey<Block> OAK_TABLE_KEY = key("oak_table");
    public static final TableBlock OAK_TABLE = registerBlock(OAK_TABLE_KEY, new TableBlock(BlockBehaviour.Properties.of().setId(OAK_TABLE_KEY).mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SPRUCE_TABLE_KEY = key("spruce_table");
    public static final TableBlock SPRUCE_TABLE = registerBlock(SPRUCE_TABLE_KEY, new TableBlock(BlockBehaviour.Properties.of().setId(SPRUCE_TABLE_KEY).mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BIRCH_TABLE_KEY = key("birch_table");
    public static final TableBlock BIRCH_TABLE = registerBlock(BIRCH_TABLE_KEY, new TableBlock(BlockBehaviour.Properties.of().setId(BIRCH_TABLE_KEY).mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> JUNGLE_TABLE_KEY = key("jungle_table");
    public static final TableBlock JUNGLE_TABLE = registerBlock(JUNGLE_TABLE_KEY, new TableBlock(BlockBehaviour.Properties.of().setId(JUNGLE_TABLE_KEY).mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> ACACIA_TABLE_KEY = key("acacia_table");
    public static final TableBlock ACACIA_TABLE = registerBlock(ACACIA_TABLE_KEY, new TableBlock(BlockBehaviour.Properties.of().setId(ACACIA_TABLE_KEY).mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> DARK_OAK_TABLE_KEY = key("dark_oak_table");
    public static final TableBlock DARK_OAK_TABLE = registerBlock(DARK_OAK_TABLE_KEY, new TableBlock(BlockBehaviour.Properties.of().setId(DARK_OAK_TABLE_KEY).mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> MANGROVE_TABLE_KEY = key("mangrove_table");
    public static final TableBlock MANGROVE_TABLE = registerBlock(MANGROVE_TABLE_KEY, new TableBlock(BlockBehaviour.Properties.of().setId(MANGROVE_TABLE_KEY).mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CHERRY_TABLE_KEY = key("cherry_table");
    public static final TableBlock CHERRY_TABLE = registerBlock(CHERRY_TABLE_KEY, new TableBlock(BlockBehaviour.Properties.of().setId(CHERRY_TABLE_KEY).mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BAMBOO_TABLE_KEY = key("bamboo_table");
    public static final TableBlock BAMBOO_TABLE = registerBlock(BAMBOO_TABLE_KEY, new TableBlock(BlockBehaviour.Properties.of().setId(BAMBOO_TABLE_KEY).mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CRIMSON_TABLE_KEY = key("crimson_table");
    public static final TableBlock CRIMSON_TABLE = registerBlock(CRIMSON_TABLE_KEY, new TableBlock(BlockBehaviour.Properties.of().setId(CRIMSON_TABLE_KEY).mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> WARPED_TABLE_KEY = key("warped_table");
    public static final TableBlock WARPED_TABLE = registerBlock(WARPED_TABLE_KEY, new TableBlock(BlockBehaviour.Properties.of().setId(WARPED_TABLE_KEY).mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BAMBOO_THATCH_KEY = key("bamboo_thatch");
    public static final Block BAMBOO_THATCH = registerBlock(BAMBOO_THATCH_KEY, new Block(BlockBehaviour.Properties.of().setId(BAMBOO_THATCH_KEY).mapColor(MapColor.COLOR_YELLOW).strength(0.5F, 0.5F).sound(SoundType.GRASS).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BAMBOO_THATCH_SLAB_KEY = key("bamboo_thatch_slab");
    public static final SlabBlock BAMBOO_THATCH_SLAB = registerBlock(BAMBOO_THATCH_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(BAMBOO_THATCH_SLAB_KEY).mapColor(MapColor.COLOR_YELLOW).strength(0.5F, 0.5F).sound(SoundType.GRASS).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BAMBOO_MAT_KEY = key("bamboo_mat");
    public static final BambooMatBlock BAMBOO_MAT = registerBlock(BAMBOO_MAT_KEY, new BambooMatBlock(BlockBehaviour.Properties.of().setId(BAMBOO_MAT_KEY).mapColor(MapColor.COLOR_YELLOW).strength(0.1F, 0.1F).sound(SoundType.GRASS).noOcclusion().requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> POLISHED_AMETHYST_KEY = key("polished_amethyst");
    public static final Block POLISHED_AMETHYST = registerBlock(POLISHED_AMETHYST_KEY, new Block(BlockBehaviour.Properties.of().setId(POLISHED_AMETHYST_KEY).mapColor(MapColor.COLOR_PURPLE).strength(1.5F, 6.0F).sound(SoundType.AMETHYST).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CUT_AMETHYST_KEY = key("cut_amethyst");
    public static final CutAmethystBlock CUT_AMETHYST = registerBlock(CUT_AMETHYST_KEY, new CutAmethystBlock(BlockBehaviour.Properties.of().setId(CUT_AMETHYST_KEY).mapColor(MapColor.COLOR_PURPLE).strength(1.5F, 6.0F).sound(SoundType.AMETHYST).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CRIMSON_SHROOMLAMP_KEY = key("crimson_shroomlamp");
    public static final Block CRIMSON_SHROOMLAMP = registerBlock(CRIMSON_SHROOMLAMP_KEY, new Block(BlockBehaviour.Properties.of().setId(CRIMSON_SHROOMLAMP_KEY).mapColor(MapColor.NETHER).strength(0.5F, 0.5F).lightLevel(s -> 15).sound(SoundType.WOOD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> WARPED_SHROOMLAMP_KEY = key("warped_shroomlamp");
    public static final Block WARPED_SHROOMLAMP = registerBlock(WARPED_SHROOMLAMP_KEY, new Block(BlockBehaviour.Properties.of().setId(WARPED_SHROOMLAMP_KEY).mapColor(MapColor.NETHER).strength(0.5F, 0.5F).lightLevel(s -> 15).sound(SoundType.WOOD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> COMPACTED_DRIPSTONE_KEY = key("compacted_dripstone");
    public static final Block COMPACTED_DRIPSTONE = registerBlock(COMPACTED_DRIPSTONE_KEY, new Block(BlockBehaviour.Properties.of().setId(COMPACTED_DRIPSTONE_KEY).mapColor(MapColor.STONE).strength(2.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> ROCKY_DIRT_KEY = key("rocky_dirt");
    public static final Block ROCKY_DIRT = registerBlock(ROCKY_DIRT_KEY, new Block(BlockBehaviour.Properties.of().setId(ROCKY_DIRT_KEY).mapColor(MapColor.DIRT).strength(0.5F, 0.5F).sound(SoundType.GRAVEL).requiresCorrectToolForDrops()));

    // --- Twigs Phase 1: Lote G1 (silt base) ---
    public static final ResourceKey<Block> SILT_KEY = key("silt");
    public static final Block SILT = registerBlock(SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SILT_BRICKS_KEY = key("silt_bricks");
    public static final Block SILT_BRICKS = registerBlock(SILT_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(SILT_BRICKS_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SILT_BRICK_STAIRS_KEY = key("silt_brick_stairs");
    public static final StairBlock SILT_BRICK_STAIRS = registerBlock(SILT_BRICK_STAIRS_KEY, new StairBlock(ModBlocks.SILT_BRICKS.defaultBlockState(), BlockBehaviour.Properties.of().setId(SILT_BRICK_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SILT_BRICK_SLAB_KEY = key("silt_brick_slab");
    public static final SlabBlock SILT_BRICK_SLAB = registerBlock(SILT_BRICK_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(SILT_BRICK_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SILT_BRICK_WALL_KEY = key("silt_brick_wall");
    public static final WallBlock SILT_BRICK_WALL = registerBlock(SILT_BRICK_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(SILT_BRICK_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> MIXED_SILT_BRICKS_KEY = key("mixed_silt_bricks");
    public static final Block MIXED_SILT_BRICKS = registerBlock(MIXED_SILT_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(MIXED_SILT_BRICKS_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CHISELED_SILT_BRICKS_KEY = key("chiseled_silt_bricks");
    public static final Block CHISELED_SILT_BRICKS = registerBlock(CHISELED_SILT_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(CHISELED_SILT_BRICKS_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CRACKED_SILT_BRICKS_KEY = key("cracked_silt_bricks");
    public static final Block CRACKED_SILT_BRICKS = registerBlock(CRACKED_SILT_BRICKS_KEY, new Block(BlockBehaviour.Properties.of().setId(CRACKED_SILT_BRICKS_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 6.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> PACKED_SILT_KEY = key("packed_silt");
    public static final Block PACKED_SILT = registerBlock(PACKED_SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(PACKED_SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> WHITE_PACKED_SILT_KEY = key("white_packed_silt");
    public static final Block WHITE_PACKED_SILT = registerBlock(WHITE_PACKED_SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(WHITE_PACKED_SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> ORANGE_PACKED_SILT_KEY = key("orange_packed_silt");
    public static final Block ORANGE_PACKED_SILT = registerBlock(ORANGE_PACKED_SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(ORANGE_PACKED_SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> MAGENTA_PACKED_SILT_KEY = key("magenta_packed_silt");
    public static final Block MAGENTA_PACKED_SILT = registerBlock(MAGENTA_PACKED_SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(MAGENTA_PACKED_SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIGHT_BLUE_PACKED_SILT_KEY = key("light_blue_packed_silt");
    public static final Block LIGHT_BLUE_PACKED_SILT = registerBlock(LIGHT_BLUE_PACKED_SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(LIGHT_BLUE_PACKED_SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> YELLOW_PACKED_SILT_KEY = key("yellow_packed_silt");
    public static final Block YELLOW_PACKED_SILT = registerBlock(YELLOW_PACKED_SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(YELLOW_PACKED_SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIME_PACKED_SILT_KEY = key("lime_packed_silt");
    public static final Block LIME_PACKED_SILT = registerBlock(LIME_PACKED_SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(LIME_PACKED_SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> PINK_PACKED_SILT_KEY = key("pink_packed_silt");
    public static final Block PINK_PACKED_SILT = registerBlock(PINK_PACKED_SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(PINK_PACKED_SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> GRAY_PACKED_SILT_KEY = key("gray_packed_silt");
    public static final Block GRAY_PACKED_SILT = registerBlock(GRAY_PACKED_SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(GRAY_PACKED_SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIGHT_GRAY_PACKED_SILT_KEY = key("light_gray_packed_silt");
    public static final Block LIGHT_GRAY_PACKED_SILT = registerBlock(LIGHT_GRAY_PACKED_SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(LIGHT_GRAY_PACKED_SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CYAN_PACKED_SILT_KEY = key("cyan_packed_silt");
    public static final Block CYAN_PACKED_SILT = registerBlock(CYAN_PACKED_SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(CYAN_PACKED_SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> PURPLE_PACKED_SILT_KEY = key("purple_packed_silt");
    public static final Block PURPLE_PACKED_SILT = registerBlock(PURPLE_PACKED_SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(PURPLE_PACKED_SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BLUE_PACKED_SILT_KEY = key("blue_packed_silt");
    public static final Block BLUE_PACKED_SILT = registerBlock(BLUE_PACKED_SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(BLUE_PACKED_SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BROWN_PACKED_SILT_KEY = key("brown_packed_silt");
    public static final Block BROWN_PACKED_SILT = registerBlock(BROWN_PACKED_SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(BROWN_PACKED_SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> GREEN_PACKED_SILT_KEY = key("green_packed_silt");
    public static final Block GREEN_PACKED_SILT = registerBlock(GREEN_PACKED_SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(GREEN_PACKED_SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> RED_PACKED_SILT_KEY = key("red_packed_silt");
    public static final Block RED_PACKED_SILT = registerBlock(RED_PACKED_SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(RED_PACKED_SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BLACK_PACKED_SILT_KEY = key("black_packed_silt");
    public static final Block BLACK_PACKED_SILT = registerBlock(BLACK_PACKED_SILT_KEY, new Block(BlockBehaviour.Properties.of().setId(BLACK_PACKED_SILT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.MUD).requiresCorrectToolForDrops()));

    // --- Twigs Phase 1: Lote G2 (shingles + pots) ---
    public static final ResourceKey<Block> SILT_SHINGLES_KEY = key("silt_shingles");
    public static final Block SILT_SHINGLES = registerBlock(SILT_SHINGLES_KEY, new Block(BlockBehaviour.Properties.of().setId(SILT_SHINGLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SILT_SHINGLE_STAIRS_KEY = key("silt_shingle_stairs");
    public static final StairBlock SILT_SHINGLE_STAIRS = registerBlock(SILT_SHINGLE_STAIRS_KEY, new StairBlock(ModBlocks.SILT_SHINGLES.defaultBlockState(), BlockBehaviour.Properties.of().setId(SILT_SHINGLE_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SILT_SHINGLE_SLAB_KEY = key("silt_shingle_slab");
    public static final SlabBlock SILT_SHINGLE_SLAB = registerBlock(SILT_SHINGLE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(SILT_SHINGLE_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SILT_SHINGLE_WALL_KEY = key("silt_shingle_wall");
    public static final WallBlock SILT_SHINGLE_WALL = registerBlock(SILT_SHINGLE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(SILT_SHINGLE_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> WHITE_SILT_SHINGLES_KEY = key("white_silt_shingles");
    public static final Block WHITE_SILT_SHINGLES = registerBlock(WHITE_SILT_SHINGLES_KEY, new Block(BlockBehaviour.Properties.of().setId(WHITE_SILT_SHINGLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> WHITE_SILT_SHINGLE_STAIRS_KEY = key("white_silt_shingle_stairs");
    public static final StairBlock WHITE_SILT_SHINGLE_STAIRS = registerBlock(WHITE_SILT_SHINGLE_STAIRS_KEY, new StairBlock(ModBlocks.WHITE_SILT_SHINGLES.defaultBlockState(), BlockBehaviour.Properties.of().setId(WHITE_SILT_SHINGLE_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> WHITE_SILT_SHINGLE_SLAB_KEY = key("white_silt_shingle_slab");
    public static final SlabBlock WHITE_SILT_SHINGLE_SLAB = registerBlock(WHITE_SILT_SHINGLE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(WHITE_SILT_SHINGLE_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> WHITE_SILT_SHINGLE_WALL_KEY = key("white_silt_shingle_wall");
    public static final WallBlock WHITE_SILT_SHINGLE_WALL = registerBlock(WHITE_SILT_SHINGLE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(WHITE_SILT_SHINGLE_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> ORANGE_SILT_SHINGLES_KEY = key("orange_silt_shingles");
    public static final Block ORANGE_SILT_SHINGLES = registerBlock(ORANGE_SILT_SHINGLES_KEY, new Block(BlockBehaviour.Properties.of().setId(ORANGE_SILT_SHINGLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> ORANGE_SILT_SHINGLE_STAIRS_KEY = key("orange_silt_shingle_stairs");
    public static final StairBlock ORANGE_SILT_SHINGLE_STAIRS = registerBlock(ORANGE_SILT_SHINGLE_STAIRS_KEY, new StairBlock(ModBlocks.ORANGE_SILT_SHINGLES.defaultBlockState(), BlockBehaviour.Properties.of().setId(ORANGE_SILT_SHINGLE_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> ORANGE_SILT_SHINGLE_SLAB_KEY = key("orange_silt_shingle_slab");
    public static final SlabBlock ORANGE_SILT_SHINGLE_SLAB = registerBlock(ORANGE_SILT_SHINGLE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(ORANGE_SILT_SHINGLE_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> ORANGE_SILT_SHINGLE_WALL_KEY = key("orange_silt_shingle_wall");
    public static final WallBlock ORANGE_SILT_SHINGLE_WALL = registerBlock(ORANGE_SILT_SHINGLE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(ORANGE_SILT_SHINGLE_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> MAGENTA_SILT_SHINGLES_KEY = key("magenta_silt_shingles");
    public static final Block MAGENTA_SILT_SHINGLES = registerBlock(MAGENTA_SILT_SHINGLES_KEY, new Block(BlockBehaviour.Properties.of().setId(MAGENTA_SILT_SHINGLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> MAGENTA_SILT_SHINGLE_STAIRS_KEY = key("magenta_silt_shingle_stairs");
    public static final StairBlock MAGENTA_SILT_SHINGLE_STAIRS = registerBlock(MAGENTA_SILT_SHINGLE_STAIRS_KEY, new StairBlock(ModBlocks.MAGENTA_SILT_SHINGLES.defaultBlockState(), BlockBehaviour.Properties.of().setId(MAGENTA_SILT_SHINGLE_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> MAGENTA_SILT_SHINGLE_SLAB_KEY = key("magenta_silt_shingle_slab");
    public static final SlabBlock MAGENTA_SILT_SHINGLE_SLAB = registerBlock(MAGENTA_SILT_SHINGLE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(MAGENTA_SILT_SHINGLE_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> MAGENTA_SILT_SHINGLE_WALL_KEY = key("magenta_silt_shingle_wall");
    public static final WallBlock MAGENTA_SILT_SHINGLE_WALL = registerBlock(MAGENTA_SILT_SHINGLE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(MAGENTA_SILT_SHINGLE_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIGHT_BLUE_SILT_SHINGLES_KEY = key("light_blue_silt_shingles");
    public static final Block LIGHT_BLUE_SILT_SHINGLES = registerBlock(LIGHT_BLUE_SILT_SHINGLES_KEY, new Block(BlockBehaviour.Properties.of().setId(LIGHT_BLUE_SILT_SHINGLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIGHT_BLUE_SILT_SHINGLE_STAIRS_KEY = key("light_blue_silt_shingle_stairs");
    public static final StairBlock LIGHT_BLUE_SILT_SHINGLE_STAIRS = registerBlock(LIGHT_BLUE_SILT_SHINGLE_STAIRS_KEY, new StairBlock(ModBlocks.LIGHT_BLUE_SILT_SHINGLES.defaultBlockState(), BlockBehaviour.Properties.of().setId(LIGHT_BLUE_SILT_SHINGLE_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIGHT_BLUE_SILT_SHINGLE_SLAB_KEY = key("light_blue_silt_shingle_slab");
    public static final SlabBlock LIGHT_BLUE_SILT_SHINGLE_SLAB = registerBlock(LIGHT_BLUE_SILT_SHINGLE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(LIGHT_BLUE_SILT_SHINGLE_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIGHT_BLUE_SILT_SHINGLE_WALL_KEY = key("light_blue_silt_shingle_wall");
    public static final WallBlock LIGHT_BLUE_SILT_SHINGLE_WALL = registerBlock(LIGHT_BLUE_SILT_SHINGLE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(LIGHT_BLUE_SILT_SHINGLE_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> YELLOW_SILT_SHINGLES_KEY = key("yellow_silt_shingles");
    public static final Block YELLOW_SILT_SHINGLES = registerBlock(YELLOW_SILT_SHINGLES_KEY, new Block(BlockBehaviour.Properties.of().setId(YELLOW_SILT_SHINGLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> YELLOW_SILT_SHINGLE_STAIRS_KEY = key("yellow_silt_shingle_stairs");
    public static final StairBlock YELLOW_SILT_SHINGLE_STAIRS = registerBlock(YELLOW_SILT_SHINGLE_STAIRS_KEY, new StairBlock(ModBlocks.YELLOW_SILT_SHINGLES.defaultBlockState(), BlockBehaviour.Properties.of().setId(YELLOW_SILT_SHINGLE_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> YELLOW_SILT_SHINGLE_SLAB_KEY = key("yellow_silt_shingle_slab");
    public static final SlabBlock YELLOW_SILT_SHINGLE_SLAB = registerBlock(YELLOW_SILT_SHINGLE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(YELLOW_SILT_SHINGLE_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> YELLOW_SILT_SHINGLE_WALL_KEY = key("yellow_silt_shingle_wall");
    public static final WallBlock YELLOW_SILT_SHINGLE_WALL = registerBlock(YELLOW_SILT_SHINGLE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(YELLOW_SILT_SHINGLE_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIME_SILT_SHINGLES_KEY = key("lime_silt_shingles");
    public static final Block LIME_SILT_SHINGLES = registerBlock(LIME_SILT_SHINGLES_KEY, new Block(BlockBehaviour.Properties.of().setId(LIME_SILT_SHINGLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIME_SILT_SHINGLE_STAIRS_KEY = key("lime_silt_shingle_stairs");
    public static final StairBlock LIME_SILT_SHINGLE_STAIRS = registerBlock(LIME_SILT_SHINGLE_STAIRS_KEY, new StairBlock(ModBlocks.LIME_SILT_SHINGLES.defaultBlockState(), BlockBehaviour.Properties.of().setId(LIME_SILT_SHINGLE_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIME_SILT_SHINGLE_SLAB_KEY = key("lime_silt_shingle_slab");
    public static final SlabBlock LIME_SILT_SHINGLE_SLAB = registerBlock(LIME_SILT_SHINGLE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(LIME_SILT_SHINGLE_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIME_SILT_SHINGLE_WALL_KEY = key("lime_silt_shingle_wall");
    public static final WallBlock LIME_SILT_SHINGLE_WALL = registerBlock(LIME_SILT_SHINGLE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(LIME_SILT_SHINGLE_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> PINK_SILT_SHINGLES_KEY = key("pink_silt_shingles");
    public static final Block PINK_SILT_SHINGLES = registerBlock(PINK_SILT_SHINGLES_KEY, new Block(BlockBehaviour.Properties.of().setId(PINK_SILT_SHINGLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> PINK_SILT_SHINGLE_STAIRS_KEY = key("pink_silt_shingle_stairs");
    public static final StairBlock PINK_SILT_SHINGLE_STAIRS = registerBlock(PINK_SILT_SHINGLE_STAIRS_KEY, new StairBlock(ModBlocks.PINK_SILT_SHINGLES.defaultBlockState(), BlockBehaviour.Properties.of().setId(PINK_SILT_SHINGLE_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> PINK_SILT_SHINGLE_SLAB_KEY = key("pink_silt_shingle_slab");
    public static final SlabBlock PINK_SILT_SHINGLE_SLAB = registerBlock(PINK_SILT_SHINGLE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(PINK_SILT_SHINGLE_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> PINK_SILT_SHINGLE_WALL_KEY = key("pink_silt_shingle_wall");
    public static final WallBlock PINK_SILT_SHINGLE_WALL = registerBlock(PINK_SILT_SHINGLE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(PINK_SILT_SHINGLE_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> GRAY_SILT_SHINGLES_KEY = key("gray_silt_shingles");
    public static final Block GRAY_SILT_SHINGLES = registerBlock(GRAY_SILT_SHINGLES_KEY, new Block(BlockBehaviour.Properties.of().setId(GRAY_SILT_SHINGLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> GRAY_SILT_SHINGLE_STAIRS_KEY = key("gray_silt_shingle_stairs");
    public static final StairBlock GRAY_SILT_SHINGLE_STAIRS = registerBlock(GRAY_SILT_SHINGLE_STAIRS_KEY, new StairBlock(ModBlocks.GRAY_SILT_SHINGLES.defaultBlockState(), BlockBehaviour.Properties.of().setId(GRAY_SILT_SHINGLE_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> GRAY_SILT_SHINGLE_SLAB_KEY = key("gray_silt_shingle_slab");
    public static final SlabBlock GRAY_SILT_SHINGLE_SLAB = registerBlock(GRAY_SILT_SHINGLE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(GRAY_SILT_SHINGLE_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> GRAY_SILT_SHINGLE_WALL_KEY = key("gray_silt_shingle_wall");
    public static final WallBlock GRAY_SILT_SHINGLE_WALL = registerBlock(GRAY_SILT_SHINGLE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(GRAY_SILT_SHINGLE_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIGHT_GRAY_SILT_SHINGLES_KEY = key("light_gray_silt_shingles");
    public static final Block LIGHT_GRAY_SILT_SHINGLES = registerBlock(LIGHT_GRAY_SILT_SHINGLES_KEY, new Block(BlockBehaviour.Properties.of().setId(LIGHT_GRAY_SILT_SHINGLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIGHT_GRAY_SILT_SHINGLE_STAIRS_KEY = key("light_gray_silt_shingle_stairs");
    public static final StairBlock LIGHT_GRAY_SILT_SHINGLE_STAIRS = registerBlock(LIGHT_GRAY_SILT_SHINGLE_STAIRS_KEY, new StairBlock(ModBlocks.LIGHT_GRAY_SILT_SHINGLES.defaultBlockState(), BlockBehaviour.Properties.of().setId(LIGHT_GRAY_SILT_SHINGLE_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIGHT_GRAY_SILT_SHINGLE_SLAB_KEY = key("light_gray_silt_shingle_slab");
    public static final SlabBlock LIGHT_GRAY_SILT_SHINGLE_SLAB = registerBlock(LIGHT_GRAY_SILT_SHINGLE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(LIGHT_GRAY_SILT_SHINGLE_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIGHT_GRAY_SILT_SHINGLE_WALL_KEY = key("light_gray_silt_shingle_wall");
    public static final WallBlock LIGHT_GRAY_SILT_SHINGLE_WALL = registerBlock(LIGHT_GRAY_SILT_SHINGLE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(LIGHT_GRAY_SILT_SHINGLE_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CYAN_SILT_SHINGLES_KEY = key("cyan_silt_shingles");
    public static final Block CYAN_SILT_SHINGLES = registerBlock(CYAN_SILT_SHINGLES_KEY, new Block(BlockBehaviour.Properties.of().setId(CYAN_SILT_SHINGLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CYAN_SILT_SHINGLE_STAIRS_KEY = key("cyan_silt_shingle_stairs");
    public static final StairBlock CYAN_SILT_SHINGLE_STAIRS = registerBlock(CYAN_SILT_SHINGLE_STAIRS_KEY, new StairBlock(ModBlocks.CYAN_SILT_SHINGLES.defaultBlockState(), BlockBehaviour.Properties.of().setId(CYAN_SILT_SHINGLE_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CYAN_SILT_SHINGLE_SLAB_KEY = key("cyan_silt_shingle_slab");
    public static final SlabBlock CYAN_SILT_SHINGLE_SLAB = registerBlock(CYAN_SILT_SHINGLE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(CYAN_SILT_SHINGLE_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CYAN_SILT_SHINGLE_WALL_KEY = key("cyan_silt_shingle_wall");
    public static final WallBlock CYAN_SILT_SHINGLE_WALL = registerBlock(CYAN_SILT_SHINGLE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(CYAN_SILT_SHINGLE_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> PURPLE_SILT_SHINGLES_KEY = key("purple_silt_shingles");
    public static final Block PURPLE_SILT_SHINGLES = registerBlock(PURPLE_SILT_SHINGLES_KEY, new Block(BlockBehaviour.Properties.of().setId(PURPLE_SILT_SHINGLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> PURPLE_SILT_SHINGLE_STAIRS_KEY = key("purple_silt_shingle_stairs");
    public static final StairBlock PURPLE_SILT_SHINGLE_STAIRS = registerBlock(PURPLE_SILT_SHINGLE_STAIRS_KEY, new StairBlock(ModBlocks.PURPLE_SILT_SHINGLES.defaultBlockState(), BlockBehaviour.Properties.of().setId(PURPLE_SILT_SHINGLE_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> PURPLE_SILT_SHINGLE_SLAB_KEY = key("purple_silt_shingle_slab");
    public static final SlabBlock PURPLE_SILT_SHINGLE_SLAB = registerBlock(PURPLE_SILT_SHINGLE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(PURPLE_SILT_SHINGLE_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> PURPLE_SILT_SHINGLE_WALL_KEY = key("purple_silt_shingle_wall");
    public static final WallBlock PURPLE_SILT_SHINGLE_WALL = registerBlock(PURPLE_SILT_SHINGLE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(PURPLE_SILT_SHINGLE_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BLUE_SILT_SHINGLES_KEY = key("blue_silt_shingles");
    public static final Block BLUE_SILT_SHINGLES = registerBlock(BLUE_SILT_SHINGLES_KEY, new Block(BlockBehaviour.Properties.of().setId(BLUE_SILT_SHINGLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BLUE_SILT_SHINGLE_STAIRS_KEY = key("blue_silt_shingle_stairs");
    public static final StairBlock BLUE_SILT_SHINGLE_STAIRS = registerBlock(BLUE_SILT_SHINGLE_STAIRS_KEY, new StairBlock(ModBlocks.BLUE_SILT_SHINGLES.defaultBlockState(), BlockBehaviour.Properties.of().setId(BLUE_SILT_SHINGLE_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BLUE_SILT_SHINGLE_SLAB_KEY = key("blue_silt_shingle_slab");
    public static final SlabBlock BLUE_SILT_SHINGLE_SLAB = registerBlock(BLUE_SILT_SHINGLE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(BLUE_SILT_SHINGLE_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BLUE_SILT_SHINGLE_WALL_KEY = key("blue_silt_shingle_wall");
    public static final WallBlock BLUE_SILT_SHINGLE_WALL = registerBlock(BLUE_SILT_SHINGLE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(BLUE_SILT_SHINGLE_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BROWN_SILT_SHINGLES_KEY = key("brown_silt_shingles");
    public static final Block BROWN_SILT_SHINGLES = registerBlock(BROWN_SILT_SHINGLES_KEY, new Block(BlockBehaviour.Properties.of().setId(BROWN_SILT_SHINGLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BROWN_SILT_SHINGLE_STAIRS_KEY = key("brown_silt_shingle_stairs");
    public static final StairBlock BROWN_SILT_SHINGLE_STAIRS = registerBlock(BROWN_SILT_SHINGLE_STAIRS_KEY, new StairBlock(ModBlocks.BROWN_SILT_SHINGLES.defaultBlockState(), BlockBehaviour.Properties.of().setId(BROWN_SILT_SHINGLE_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BROWN_SILT_SHINGLE_SLAB_KEY = key("brown_silt_shingle_slab");
    public static final SlabBlock BROWN_SILT_SHINGLE_SLAB = registerBlock(BROWN_SILT_SHINGLE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(BROWN_SILT_SHINGLE_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BROWN_SILT_SHINGLE_WALL_KEY = key("brown_silt_shingle_wall");
    public static final WallBlock BROWN_SILT_SHINGLE_WALL = registerBlock(BROWN_SILT_SHINGLE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(BROWN_SILT_SHINGLE_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> GREEN_SILT_SHINGLES_KEY = key("green_silt_shingles");
    public static final Block GREEN_SILT_SHINGLES = registerBlock(GREEN_SILT_SHINGLES_KEY, new Block(BlockBehaviour.Properties.of().setId(GREEN_SILT_SHINGLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> GREEN_SILT_SHINGLE_STAIRS_KEY = key("green_silt_shingle_stairs");
    public static final StairBlock GREEN_SILT_SHINGLE_STAIRS = registerBlock(GREEN_SILT_SHINGLE_STAIRS_KEY, new StairBlock(ModBlocks.GREEN_SILT_SHINGLES.defaultBlockState(), BlockBehaviour.Properties.of().setId(GREEN_SILT_SHINGLE_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> GREEN_SILT_SHINGLE_SLAB_KEY = key("green_silt_shingle_slab");
    public static final SlabBlock GREEN_SILT_SHINGLE_SLAB = registerBlock(GREEN_SILT_SHINGLE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(GREEN_SILT_SHINGLE_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> GREEN_SILT_SHINGLE_WALL_KEY = key("green_silt_shingle_wall");
    public static final WallBlock GREEN_SILT_SHINGLE_WALL = registerBlock(GREEN_SILT_SHINGLE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(GREEN_SILT_SHINGLE_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> RED_SILT_SHINGLES_KEY = key("red_silt_shingles");
    public static final Block RED_SILT_SHINGLES = registerBlock(RED_SILT_SHINGLES_KEY, new Block(BlockBehaviour.Properties.of().setId(RED_SILT_SHINGLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> RED_SILT_SHINGLE_STAIRS_KEY = key("red_silt_shingle_stairs");
    public static final StairBlock RED_SILT_SHINGLE_STAIRS = registerBlock(RED_SILT_SHINGLE_STAIRS_KEY, new StairBlock(ModBlocks.RED_SILT_SHINGLES.defaultBlockState(), BlockBehaviour.Properties.of().setId(RED_SILT_SHINGLE_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> RED_SILT_SHINGLE_SLAB_KEY = key("red_silt_shingle_slab");
    public static final SlabBlock RED_SILT_SHINGLE_SLAB = registerBlock(RED_SILT_SHINGLE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(RED_SILT_SHINGLE_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> RED_SILT_SHINGLE_WALL_KEY = key("red_silt_shingle_wall");
    public static final WallBlock RED_SILT_SHINGLE_WALL = registerBlock(RED_SILT_SHINGLE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(RED_SILT_SHINGLE_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BLACK_SILT_SHINGLES_KEY = key("black_silt_shingles");
    public static final Block BLACK_SILT_SHINGLES = registerBlock(BLACK_SILT_SHINGLES_KEY, new Block(BlockBehaviour.Properties.of().setId(BLACK_SILT_SHINGLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BLACK_SILT_SHINGLE_STAIRS_KEY = key("black_silt_shingle_stairs");
    public static final StairBlock BLACK_SILT_SHINGLE_STAIRS = registerBlock(BLACK_SILT_SHINGLE_STAIRS_KEY, new StairBlock(ModBlocks.BLACK_SILT_SHINGLES.defaultBlockState(), BlockBehaviour.Properties.of().setId(BLACK_SILT_SHINGLE_STAIRS_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BLACK_SILT_SHINGLE_SLAB_KEY = key("black_silt_shingle_slab");
    public static final SlabBlock BLACK_SILT_SHINGLE_SLAB = registerBlock(BLACK_SILT_SHINGLE_SLAB_KEY, new SlabBlock(BlockBehaviour.Properties.of().setId(BLACK_SILT_SHINGLE_SLAB_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BLACK_SILT_SHINGLE_WALL_KEY = key("black_silt_shingle_wall");
    public static final WallBlock BLACK_SILT_SHINGLE_WALL = registerBlock(BLACK_SILT_SHINGLE_WALL_KEY, new WallBlock(BlockBehaviour.Properties.of().setId(BLACK_SILT_SHINGLE_WALL_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> SILT_POT_KEY = key("silt_pot");
    public static final Block SILT_POT = registerBlock(SILT_POT_KEY, new Block(BlockBehaviour.Properties.of().setId(SILT_POT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> WHITE_SILT_POT_KEY = key("white_silt_pot");
    public static final Block WHITE_SILT_POT = registerBlock(WHITE_SILT_POT_KEY, new Block(BlockBehaviour.Properties.of().setId(WHITE_SILT_POT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> ORANGE_SILT_POT_KEY = key("orange_silt_pot");
    public static final Block ORANGE_SILT_POT = registerBlock(ORANGE_SILT_POT_KEY, new Block(BlockBehaviour.Properties.of().setId(ORANGE_SILT_POT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> MAGENTA_SILT_POT_KEY = key("magenta_silt_pot");
    public static final Block MAGENTA_SILT_POT = registerBlock(MAGENTA_SILT_POT_KEY, new Block(BlockBehaviour.Properties.of().setId(MAGENTA_SILT_POT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIGHT_BLUE_SILT_POT_KEY = key("light_blue_silt_pot");
    public static final Block LIGHT_BLUE_SILT_POT = registerBlock(LIGHT_BLUE_SILT_POT_KEY, new Block(BlockBehaviour.Properties.of().setId(LIGHT_BLUE_SILT_POT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> YELLOW_SILT_POT_KEY = key("yellow_silt_pot");
    public static final Block YELLOW_SILT_POT = registerBlock(YELLOW_SILT_POT_KEY, new Block(BlockBehaviour.Properties.of().setId(YELLOW_SILT_POT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIME_SILT_POT_KEY = key("lime_silt_pot");
    public static final Block LIME_SILT_POT = registerBlock(LIME_SILT_POT_KEY, new Block(BlockBehaviour.Properties.of().setId(LIME_SILT_POT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> PINK_SILT_POT_KEY = key("pink_silt_pot");
    public static final Block PINK_SILT_POT = registerBlock(PINK_SILT_POT_KEY, new Block(BlockBehaviour.Properties.of().setId(PINK_SILT_POT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> GRAY_SILT_POT_KEY = key("gray_silt_pot");
    public static final Block GRAY_SILT_POT = registerBlock(GRAY_SILT_POT_KEY, new Block(BlockBehaviour.Properties.of().setId(GRAY_SILT_POT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> LIGHT_GRAY_SILT_POT_KEY = key("light_gray_silt_pot");
    public static final Block LIGHT_GRAY_SILT_POT = registerBlock(LIGHT_GRAY_SILT_POT_KEY, new Block(BlockBehaviour.Properties.of().setId(LIGHT_GRAY_SILT_POT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> CYAN_SILT_POT_KEY = key("cyan_silt_pot");
    public static final Block CYAN_SILT_POT = registerBlock(CYAN_SILT_POT_KEY, new Block(BlockBehaviour.Properties.of().setId(CYAN_SILT_POT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> PURPLE_SILT_POT_KEY = key("purple_silt_pot");
    public static final Block PURPLE_SILT_POT = registerBlock(PURPLE_SILT_POT_KEY, new Block(BlockBehaviour.Properties.of().setId(PURPLE_SILT_POT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BLUE_SILT_POT_KEY = key("blue_silt_pot");
    public static final Block BLUE_SILT_POT = registerBlock(BLUE_SILT_POT_KEY, new Block(BlockBehaviour.Properties.of().setId(BLUE_SILT_POT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BROWN_SILT_POT_KEY = key("brown_silt_pot");
    public static final Block BROWN_SILT_POT = registerBlock(BROWN_SILT_POT_KEY, new Block(BlockBehaviour.Properties.of().setId(BROWN_SILT_POT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> GREEN_SILT_POT_KEY = key("green_silt_pot");
    public static final Block GREEN_SILT_POT = registerBlock(GREEN_SILT_POT_KEY, new Block(BlockBehaviour.Properties.of().setId(GREEN_SILT_POT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> RED_SILT_POT_KEY = key("red_silt_pot");
    public static final Block RED_SILT_POT = registerBlock(RED_SILT_POT_KEY, new Block(BlockBehaviour.Properties.of().setId(RED_SILT_POT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final ResourceKey<Block> BLACK_SILT_POT_KEY = key("black_silt_pot");
    public static final Block BLACK_SILT_POT = registerBlock(BLACK_SILT_POT_KEY, new Block(BlockBehaviour.Properties.of().setId(BLACK_SILT_POT_KEY).mapColor(MapColor.COLOR_BROWN).strength(0.5F, 0.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));

    // --- Deco Phase 1: decorative blocks ---
    public static final ResourceKey<Block> ADVENTURERS_BELONGINGS_KEY = key("adventurers_belongings");
    public static final Block ADVENTURERS_BELONGINGS = registerBlock(ADVENTURERS_BELONGINGS_KEY, new Block(BlockBehaviour.Properties.of().setId(ADVENTURERS_BELONGINGS_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 1.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final ResourceKey<Block> APPLE_SACK_KEY = key("apple_sack");
    public static final Block APPLE_SACK = registerBlock(APPLE_SACK_KEY, new Block(BlockBehaviour.Properties.of().setId(APPLE_SACK_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 1.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final ResourceKey<Block> BOARD_KEY = key("board");
    public static final Block BOARD = registerBlock(BOARD_KEY, new Block(BlockBehaviour.Properties.of().setId(BOARD_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 1.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final ResourceKey<Block> BOTTLES_KEY = key("bottles");
    public static final Block BOTTLES = registerBlock(BOTTLES_KEY, new com.rpg.deco.block.DecorativeBlock(BlockBehaviour.Properties.of().setId(BOTTLES_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 1.0F).sound(SoundType.GLASS).noOcclusion(), net.minecraft.world.level.block.Block.box(3.0, 0.0, 3.0, 7.0, 6.0, 8.0)));
    public static final ResourceKey<Block> CRATE_KEY = key("crate");
    public static final Block CRATE = registerBlock(CRATE_KEY, new Block(BlockBehaviour.Properties.of().setId(CRATE_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 1.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final ResourceKey<Block> CRATE_1_KEY = key("crate_1");
    public static final Block CRATE_1 = registerBlock(CRATE_1_KEY, new Block(BlockBehaviour.Properties.of().setId(CRATE_1_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 1.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final ResourceKey<Block> CRATE_2_KEY = key("crate_2");
    public static final Block CRATE_2 = registerBlock(CRATE_2_KEY, new Block(BlockBehaviour.Properties.of().setId(CRATE_2_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 1.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final ResourceKey<Block> DOUBLE_PALLET_KEY = key("double_pallet");
    public static final Block DOUBLE_PALLET = registerBlock(DOUBLE_PALLET_KEY, new Block(BlockBehaviour.Properties.of().setId(DOUBLE_PALLET_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 1.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final ResourceKey<Block> FANCY_CHAIR_KEY = key("fancy_chair");
    public static final Block FANCY_CHAIR = registerBlock(FANCY_CHAIR_KEY, new com.rpg.deco.block.SeatBlock(BlockBehaviour.Properties.of().setId(FANCY_CHAIR_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 1.0F).sound(SoundType.WOOD).noOcclusion(), 1));
    public static final ResourceKey<Block> FANCY_TABLE_KEY = key("fancy_table");
    public static final Block FANCY_TABLE = registerBlock(FANCY_TABLE_KEY, new com.rpg.deco.block.DisplayBlock(BlockBehaviour.Properties.of().setId(FANCY_TABLE_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 1.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final ResourceKey<Block> OPEN_SACK_KEY = key("open_sack");
    public static final Block OPEN_SACK = registerBlock(OPEN_SACK_KEY, new Block(BlockBehaviour.Properties.of().setId(OPEN_SACK_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 1.0F).sound(SoundType.WOOL).noOcclusion()));
    public static final ResourceKey<Block> SACK_KEY = key("sack");
    public static final Block SACK = registerBlock(SACK_KEY, new com.rpg.deco.block.SackBlock(BlockBehaviour.Properties.of().setId(SACK_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 1.0F).sound(SoundType.WOOL).noOcclusion()));
    public static final ResourceKey<Block> WINE_BOTTLE_KEY = key("wine_bottle");
    public static final Block WINE_BOTTLE = registerBlock(WINE_BOTTLE_KEY, new com.rpg.deco.block.DecorativeBlock(BlockBehaviour.Properties.of().setId(WINE_BOTTLE_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 1.0F).sound(SoundType.GLASS).noOcclusion(), net.minecraft.world.level.block.Block.box(6.0, 0.0, 6.0, 9.0, 6.0, 9.0)));
    public static final ResourceKey<Block> WOODEN_BENCH_KEY = key("wooden_bench");
    public static final Block WOODEN_BENCH = registerBlock(WOODEN_BENCH_KEY, new com.rpg.deco.block.SeatBlock(BlockBehaviour.Properties.of().setId(WOODEN_BENCH_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 1.0F).sound(SoundType.WOOD).noOcclusion(), 2));

    public static final ResourceKey<Block> LAMPPOST_KEY = key("lamppost");
    public static final Block LAMPPOST = registerBlock(LAMPPOST_KEY, new com.rpg.deco.block.LampostBlock(BlockBehaviour.Properties.of().setId(LAMPPOST_KEY).mapColor(MapColor.COLOR_GRAY).strength(2.0F, 6.0F).sound(SoundType.METAL).lightLevel(s -> 15)));
    public static final ResourceKey<Block> BANNER_KEY = key("banner");
    public static final Block BANNER = registerBlock(BANNER_KEY, new com.rpg.deco.block.BannerBlock(BlockBehaviour.Properties.of().setId(BANNER_KEY).mapColor(MapColor.COLOR_BROWN).strength(1.0F, 1.0F).sound(SoundType.WOOL).noOcclusion()));


    // --- Beams ---
    public static final ResourceKey<Block> ACACIA_BEAM_KEY = key("acacia_beam");
    public static final Block ACACIA_BEAM = registerBlock(ACACIA_BEAM_KEY, new Block(BlockBehaviour.Properties.of().setId(ACACIA_BEAM_KEY).mapColor(MapColor.COLOR_BROWN).strength(2.0F, 3.0F).sound(SoundType.WOOD)));
    public static final ResourceKey<Block> ACACIA_BEAM_HORIZONTAL_KEY = key("acacia_beam_horizontal");
    public static final Block ACACIA_BEAM_HORIZONTAL = registerBlock(ACACIA_BEAM_HORIZONTAL_KEY, new Block(BlockBehaviour.Properties.of().setId(ACACIA_BEAM_HORIZONTAL_KEY).mapColor(MapColor.COLOR_BROWN).strength(2.0F, 3.0F).sound(SoundType.WOOD)));
    public static final ResourceKey<Block> BIRCH_BEAM_KEY = key("birch_beam");
    public static final Block BIRCH_BEAM = registerBlock(BIRCH_BEAM_KEY, new Block(BlockBehaviour.Properties.of().setId(BIRCH_BEAM_KEY).mapColor(MapColor.COLOR_BROWN).strength(2.0F, 3.0F).sound(SoundType.WOOD)));
    public static final ResourceKey<Block> BIRCH_BEAM_HORIZONTAL_KEY = key("birch_beam_horizontal");
    public static final Block BIRCH_BEAM_HORIZONTAL = registerBlock(BIRCH_BEAM_HORIZONTAL_KEY, new Block(BlockBehaviour.Properties.of().setId(BIRCH_BEAM_HORIZONTAL_KEY).mapColor(MapColor.COLOR_BROWN).strength(2.0F, 3.0F).sound(SoundType.WOOD)));
    public static final ResourceKey<Block> CHERRY_BEAM_KEY = key("cherry_beam");
    public static final Block CHERRY_BEAM = registerBlock(CHERRY_BEAM_KEY, new Block(BlockBehaviour.Properties.of().setId(CHERRY_BEAM_KEY).mapColor(MapColor.COLOR_BROWN).strength(2.0F, 3.0F).sound(SoundType.WOOD)));
    public static final ResourceKey<Block> CHERRY_BEAM_HORIZONTAL_KEY = key("cherry_beam_horizontal");
    public static final Block CHERRY_BEAM_HORIZONTAL = registerBlock(CHERRY_BEAM_HORIZONTAL_KEY, new Block(BlockBehaviour.Properties.of().setId(CHERRY_BEAM_HORIZONTAL_KEY).mapColor(MapColor.COLOR_BROWN).strength(2.0F, 3.0F).sound(SoundType.WOOD)));
    public static final ResourceKey<Block> DARK_OAK_BEAM_KEY = key("dark_oak_beam");
    public static final Block DARK_OAK_BEAM = registerBlock(DARK_OAK_BEAM_KEY, new Block(BlockBehaviour.Properties.of().setId(DARK_OAK_BEAM_KEY).mapColor(MapColor.COLOR_BROWN).strength(2.0F, 3.0F).sound(SoundType.WOOD)));
    public static final ResourceKey<Block> DARK_OAK_BEAM_HORIZONTAL_KEY = key("dark_oak_beam_horizontal");
    public static final Block DARK_OAK_BEAM_HORIZONTAL = registerBlock(DARK_OAK_BEAM_HORIZONTAL_KEY, new Block(BlockBehaviour.Properties.of().setId(DARK_OAK_BEAM_HORIZONTAL_KEY).mapColor(MapColor.COLOR_BROWN).strength(2.0F, 3.0F).sound(SoundType.WOOD)));
    public static final ResourceKey<Block> JUNGLE_BEAM_KEY = key("jungle_beam");
    public static final Block JUNGLE_BEAM = registerBlock(JUNGLE_BEAM_KEY, new Block(BlockBehaviour.Properties.of().setId(JUNGLE_BEAM_KEY).mapColor(MapColor.COLOR_BROWN).strength(2.0F, 3.0F).sound(SoundType.WOOD)));
    public static final ResourceKey<Block> JUNGLE_BEAM_HORIZONTAL_KEY = key("jungle_beam_horizontal");
    public static final Block JUNGLE_BEAM_HORIZONTAL = registerBlock(JUNGLE_BEAM_HORIZONTAL_KEY, new Block(BlockBehaviour.Properties.of().setId(JUNGLE_BEAM_HORIZONTAL_KEY).mapColor(MapColor.COLOR_BROWN).strength(2.0F, 3.0F).sound(SoundType.WOOD)));
    public static final ResourceKey<Block> MANGROVE_BEAM_KEY = key("mangrove_beam");
    public static final Block MANGROVE_BEAM = registerBlock(MANGROVE_BEAM_KEY, new Block(BlockBehaviour.Properties.of().setId(MANGROVE_BEAM_KEY).mapColor(MapColor.COLOR_BROWN).strength(2.0F, 3.0F).sound(SoundType.WOOD)));
    public static final ResourceKey<Block> MANGROVE_BEAM_HORIZONTAL_KEY = key("mangrove_beam_horizontal");
    public static final Block MANGROVE_BEAM_HORIZONTAL = registerBlock(MANGROVE_BEAM_HORIZONTAL_KEY, new Block(BlockBehaviour.Properties.of().setId(MANGROVE_BEAM_HORIZONTAL_KEY).mapColor(MapColor.COLOR_BROWN).strength(2.0F, 3.0F).sound(SoundType.WOOD)));
    public static final ResourceKey<Block> OAK_BEAM_KEY = key("oak_beam");
    public static final Block OAK_BEAM = registerBlock(OAK_BEAM_KEY, new Block(BlockBehaviour.Properties.of().setId(OAK_BEAM_KEY).mapColor(MapColor.COLOR_BROWN).strength(2.0F, 3.0F).sound(SoundType.WOOD)));
    public static final ResourceKey<Block> OAK_BEAM_HORIZONTAL_KEY = key("oak_beam_horizontal");
    public static final Block OAK_BEAM_HORIZONTAL = registerBlock(OAK_BEAM_HORIZONTAL_KEY, new Block(BlockBehaviour.Properties.of().setId(OAK_BEAM_HORIZONTAL_KEY).mapColor(MapColor.COLOR_BROWN).strength(2.0F, 3.0F).sound(SoundType.WOOD)));
    public static final ResourceKey<Block> SPRUCE_BEAM_KEY = key("spruce_beam");
    public static final Block SPRUCE_BEAM = registerBlock(SPRUCE_BEAM_KEY, new Block(BlockBehaviour.Properties.of().setId(SPRUCE_BEAM_KEY).mapColor(MapColor.COLOR_BROWN).strength(2.0F, 3.0F).sound(SoundType.WOOD)));
    public static final ResourceKey<Block> SPRUCE_BEAM_HORIZONTAL_KEY = key("spruce_beam_horizontal");
    public static final Block SPRUCE_BEAM_HORIZONTAL = registerBlock(SPRUCE_BEAM_HORIZONTAL_KEY, new Block(BlockBehaviour.Properties.of().setId(SPRUCE_BEAM_HORIZONTAL_KEY).mapColor(MapColor.COLOR_BROWN).strength(2.0F, 3.0F).sound(SoundType.WOOD)));

    public static void init() {
        net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry.registerNextStage(COPPER_PILLAR, EXPOSED_COPPER_PILLAR);
        net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry.registerNextStage(EXPOSED_COPPER_PILLAR, WEATHERED_COPPER_PILLAR);
        net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry.registerNextStage(WEATHERED_COPPER_PILLAR, OXIDIZED_COPPER_PILLAR);
        net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry.registerWaxable(COPPER_PILLAR, WAXED_COPPER_PILLAR);
        net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry.registerWaxable(EXPOSED_COPPER_PILLAR, WAXED_EXPOSED_COPPER_PILLAR);
        net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry.registerWaxable(WEATHERED_COPPER_PILLAR, WAXED_WEATHERED_COPPER_PILLAR);
        net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry.registerWaxable(OXIDIZED_COPPER_PILLAR, WAXED_OXIDIZED_COPPER_PILLAR);
        RpgPerfection.LOGGER.info("ModBlocks inicializado: cultivos y set de madera Baobab registrados.");

        FlammableBlockRegistry flammableRegistry = FlammableBlockRegistry.getDefaultInstance();
        flammableRegistry.add(BAOBAB_LOG, 5, 5);
        flammableRegistry.add(STRIPPED_BAOBAB_LOG, 5, 5);
        flammableRegistry.add(BAOBAB_WOOD, 5, 5);
        flammableRegistry.add(STRIPPED_BAOBAB_WOOD, 5, 5);
        flammableRegistry.add(BAOBAB_PLANKS, 5, 20);
        flammableRegistry.add(BAOBAB_BEAM, 5, 20);
        flammableRegistry.add(BAOBAB_STAIRS, 5, 20);
        flammableRegistry.add(BAOBAB_SLAB, 5, 20);
        flammableRegistry.add(BAOBAB_FENCE, 5, 20);
        flammableRegistry.add(BAOBAB_FENCE_GATE, 5, 20);
        flammableRegistry.add(BAOBAB_LEAVES, 30, 60);
        flammableRegistry.add(PALM_LOG, 5, 5);
        flammableRegistry.add(STRIPPED_PALM_LOG, 5, 5);
        flammableRegistry.add(PALM_WOOD, 5, 5);
        flammableRegistry.add(STRIPPED_PALM_WOOD, 5, 5);
        flammableRegistry.add(PALM_PLANKS, 5, 20);
        flammableRegistry.add(VERTICAL_PALM_PLANKS, 5, 20);
        flammableRegistry.add(PALM_BEAM, 5, 20);
        flammableRegistry.add(PALM_CROWN, 5, 20);
        flammableRegistry.add(PALM_STAIRS, 5, 20);
        flammableRegistry.add(PALM_SLAB, 5, 20);
        flammableRegistry.add(PALM_FENCE, 5, 20);
        flammableRegistry.add(PALM_FENCE_GATE, 5, 20);
        flammableRegistry.add(PALM_LEAVES, 30, 60);
        flammableRegistry.add(WILD_FLAX, 60, 100);
        flammableRegistry.add(BEACH_GRASS, 60, 100);
        flammableRegistry.add(TALL_BEACH_GRASS, 60, 100);
        flammableRegistry.add(DRY_GRASS, 60, 100);
        flammableRegistry.add(TALL_DRY_GRASS, 60, 100);
        flammableRegistry.add(DRY_BUSH, 60, 100);
        flammableRegistry.add(TALL_DRY_BUSH, 60, 100);

        try {
            com.rpg.mixin.BlockEntityTypeAccessor potAccessor = (com.rpg.mixin.BlockEntityTypeAccessor) (Object) net.minecraft.world.level.block.entity.BlockEntityTypes.DECORATED_POT;
            java.util.Set<Block> newValidBlocks = new java.util.HashSet<>(potAccessor.rpg$getValidBlocks());
            for (Block pot : CUSTOM_DECORATED_POTS) {
                newValidBlocks.add(pot);
            }
            potAccessor.rpg$setValidBlocks(java.util.Set.copyOf(newValidBlocks));
        } catch (Exception e) {
            RpgPerfection.LOGGER.error("Error al registrar tiestos vidriados y de materiales en BlockEntityType.DECORATED_POT", e);
        }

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
                } else if (block == PALM_LOG) {
                    stripped = STRIPPED_PALM_LOG;
                } else if (block == PALM_WOOD) {
                    stripped = STRIPPED_PALM_WOOD;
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

            // Wall Lantern placement when right-clicking horizontal wall faces with vanilla Lanterns
            if (stack.is(Items.LANTERN) || stack.is(Items.SOUL_LANTERN)) {
                Direction direction = hitResult.getDirection();
                if (direction.getAxis().isHorizontal()) {
                    BlockPos clickPos = hitResult.getBlockPos();
                    BlockPos placePos = clickPos.relative(direction);
                    BlockState clickState = world.getBlockState(clickPos);
                    BlockState placeState = world.getBlockState(placePos);

                    if (placeState.canBeReplaced() && clickState.isFaceSturdy(world, clickPos, direction)) {
                        boolean isSoul = stack.is(Items.SOUL_LANTERN);
                        WallLanternBlock lanternBlock = isSoul ? ModBlocks.SOUL_WALL_LANTERN : ModBlocks.WALL_LANTERN;
                        boolean waterlogged = world.getFluidState(placePos).getType() == Fluids.WATER;
                        BlockState targetState = lanternBlock.defaultBlockState()
                            .setValue(WallLanternBlock.FACING, direction)
                            .setValue(WallLanternBlock.WATERLOGGED, waterlogged);

                        if (targetState.canSurvive(world, placePos)) {
                            world.playSound(player, placePos, SoundType.LANTERN.getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
                            if (!world.isClientSide()) {
                                world.setBlock(placePos, targetState, Block.UPDATE_ALL_IMMEDIATE);
                                if (!player.isCreative()) {
                                    stack.shrink(1);
                                }
                            }
                            return InteractionResult.SUCCESS;
                        }
                    }
                }
            }


            // Placeable Books (Book Pile placement when right-clicking top face with books)
            if (BookPileBlock.isBook(stack) && !stack.is(ModItems.BOOK_PILE)) {
                Direction direction = hitResult.getDirection();
                BlockPos clickPos = hitResult.getBlockPos();
                BlockState clickState = world.getBlockState(clickPos);

                if (!(clickState.getBlock() instanceof BookPileBlock)) {
                    BlockPos placePos = clickState.canBeReplaced() ? clickPos : clickPos.relative(direction);
                    BlockState placeState = world.getBlockState(placePos);

                    if (placeState.canBeReplaced() && direction == Direction.UP) {
                        boolean waterlogged = world.getFluidState(placePos).getType() == Fluids.WATER;
                        boolean placeHorizontal = player.isShiftKeyDown() || stack.is(Items.BOOK);
                        Block targetBlock = placeHorizontal ? ModBlocks.BOOK_PILE_HORIZONTAL : ModBlocks.BOOK_PILE;
                        BlockState targetState = targetBlock.defaultBlockState()
                            .setValue(BookPileBlock.BOOKS, 1)
                            .setValue(BookPileBlock.WATERLOGGED, waterlogged);
                        if (placeHorizontal) {
                            targetState = targetState.setValue(BookPileHorizontalBlock.FACING, player.getDirection().getOpposite());
                        }

                        world.playSound(player, placePos, SoundEvents.CHISELED_BOOKSHELF_INSERT, SoundSource.BLOCKS, 1.0F, 1.0F);
                        if (!world.isClientSide()) {
                            world.setBlock(placePos, targetState, Block.UPDATE_ALL_IMMEDIATE);
                            if (world.getBlockEntity(placePos) instanceof BookPileBlockEntity tile) {
                                tile.setItem(0, stack.copyWithCount(1));
                            }
                            if (!player.isCreative()) {
                                stack.shrink(1);
                            }
                        }
                        return InteractionResult.SUCCESS;
                    }
                }
            }

            return InteractionResult.PASS;
        });
    }
    public static final ResourceKey<Block> ACACIA_CARVED_PLANKS_KEY = key("acacia_carved_planks");
    public static final Block ACACIA_CARVED_PLANKS = registerBlock(ACACIA_CARVED_PLANKS_KEY, new Block(BlockBehaviour.Properties.of().setId(ACACIA_CARVED_PLANKS_KEY).strength(2.0F, 3.0F).sound(SoundType.WOOD)));

    public static final ResourceKey<Block> BAOBAB_CARVED_PLANKS_KEY = key("baobab_carved_planks");
    public static final Block BAOBAB_CARVED_PLANKS = registerBlock(BAOBAB_CARVED_PLANKS_KEY, new Block(BlockBehaviour.Properties.of().setId(BAOBAB_CARVED_PLANKS_KEY).strength(2.0F, 3.0F).sound(SoundType.WOOD)));

    public static final ResourceKey<Block> BIRCH_CARVED_PLANKS_KEY = key("birch_carved_planks");
    public static final Block BIRCH_CARVED_PLANKS = registerBlock(BIRCH_CARVED_PLANKS_KEY, new Block(BlockBehaviour.Properties.of().setId(BIRCH_CARVED_PLANKS_KEY).strength(2.0F, 3.0F).sound(SoundType.WOOD)));

    public static final ResourceKey<Block> CHERRY_CARVED_PLANKS_KEY = key("cherry_carved_planks");
    public static final Block CHERRY_CARVED_PLANKS = registerBlock(CHERRY_CARVED_PLANKS_KEY, new Block(BlockBehaviour.Properties.of().setId(CHERRY_CARVED_PLANKS_KEY).strength(2.0F, 3.0F).sound(SoundType.WOOD)));

    public static final ResourceKey<Block> CRIMSON_CARVED_PLANKS_KEY = key("crimson_carved_planks");
    public static final Block CRIMSON_CARVED_PLANKS = registerBlock(CRIMSON_CARVED_PLANKS_KEY, new Block(BlockBehaviour.Properties.of().setId(CRIMSON_CARVED_PLANKS_KEY).strength(2.0F, 3.0F).sound(SoundType.WOOD)));

    public static final ResourceKey<Block> DARK_OAK_CARVED_PLANKS_KEY = key("dark_oak_carved_planks");
    public static final Block DARK_OAK_CARVED_PLANKS = registerBlock(DARK_OAK_CARVED_PLANKS_KEY, new Block(BlockBehaviour.Properties.of().setId(DARK_OAK_CARVED_PLANKS_KEY).strength(2.0F, 3.0F).sound(SoundType.WOOD)));

    public static final ResourceKey<Block> JUNGLE_CARVED_PLANKS_KEY = key("jungle_carved_planks");
    public static final Block JUNGLE_CARVED_PLANKS = registerBlock(JUNGLE_CARVED_PLANKS_KEY, new Block(BlockBehaviour.Properties.of().setId(JUNGLE_CARVED_PLANKS_KEY).strength(2.0F, 3.0F).sound(SoundType.WOOD)));

    public static final ResourceKey<Block> MANGROVE_CARVED_PLANKS_KEY = key("mangrove_carved_planks");
    public static final Block MANGROVE_CARVED_PLANKS = registerBlock(MANGROVE_CARVED_PLANKS_KEY, new Block(BlockBehaviour.Properties.of().setId(MANGROVE_CARVED_PLANKS_KEY).strength(2.0F, 3.0F).sound(SoundType.WOOD)));

    public static final ResourceKey<Block> OAK_CARVED_PLANKS_KEY = key("oak_carved_planks");
    public static final Block OAK_CARVED_PLANKS = registerBlock(OAK_CARVED_PLANKS_KEY, new Block(BlockBehaviour.Properties.of().setId(OAK_CARVED_PLANKS_KEY).strength(2.0F, 3.0F).sound(SoundType.WOOD)));

    public static final ResourceKey<Block> SPRUCE_CARVED_PLANKS_KEY = key("spruce_carved_planks");
    public static final Block SPRUCE_CARVED_PLANKS = registerBlock(SPRUCE_CARVED_PLANKS_KEY, new Block(BlockBehaviour.Properties.of().setId(SPRUCE_CARVED_PLANKS_KEY).strength(2.0F, 3.0F).sound(SoundType.WOOD)));

    public static final ResourceKey<Block> WARPED_CARVED_PLANKS_KEY = key("warped_carved_planks");
    public static final Block WARPED_CARVED_PLANKS = registerBlock(WARPED_CARVED_PLANKS_KEY, new Block(BlockBehaviour.Properties.of().setId(WARPED_CARVED_PLANKS_KEY).strength(2.0F, 3.0F).sound(SoundType.WOOD)));

    public static final ResourceKey<Block> ACACIA_PAPER_LANTERN_KEY = key("acacia_paper_lantern");
    public static final RotatedPillarBlock ACACIA_PAPER_LANTERN = registerBlock(ACACIA_PAPER_LANTERN_KEY, new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(ACACIA_PAPER_LANTERN_KEY).strength(0.5F).sound(SoundType.WOOD).lightLevel(state -> 15)));

    public static final ResourceKey<Block> BAMBOO_PAPER_LANTERN_KEY = key("bamboo_paper_lantern");
    public static final RotatedPillarBlock BAMBOO_PAPER_LANTERN = registerBlock(BAMBOO_PAPER_LANTERN_KEY, new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(BAMBOO_PAPER_LANTERN_KEY).strength(0.5F).sound(SoundType.WOOD).lightLevel(state -> 15)));

    public static final ResourceKey<Block> BIRCH_PAPER_LANTERN_KEY = key("birch_paper_lantern");
    public static final RotatedPillarBlock BIRCH_PAPER_LANTERN = registerBlock(BIRCH_PAPER_LANTERN_KEY, new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(BIRCH_PAPER_LANTERN_KEY).strength(0.5F).sound(SoundType.WOOD).lightLevel(state -> 15)));

    public static final ResourceKey<Block> CHERRY_PAPER_LANTERN_KEY = key("cherry_paper_lantern");
    public static final RotatedPillarBlock CHERRY_PAPER_LANTERN = registerBlock(CHERRY_PAPER_LANTERN_KEY, new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(CHERRY_PAPER_LANTERN_KEY).strength(0.5F).sound(SoundType.WOOD).lightLevel(state -> 15)));

    public static final ResourceKey<Block> DARK_OAK_PAPER_LANTERN_KEY = key("dark_oak_paper_lantern");
    public static final RotatedPillarBlock DARK_OAK_PAPER_LANTERN = registerBlock(DARK_OAK_PAPER_LANTERN_KEY, new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(DARK_OAK_PAPER_LANTERN_KEY).strength(0.5F).sound(SoundType.WOOD).lightLevel(state -> 15)));

    public static final ResourceKey<Block> JUNGLE_PAPER_LANTERN_KEY = key("jungle_paper_lantern");
    public static final RotatedPillarBlock JUNGLE_PAPER_LANTERN = registerBlock(JUNGLE_PAPER_LANTERN_KEY, new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(JUNGLE_PAPER_LANTERN_KEY).strength(0.5F).sound(SoundType.WOOD).lightLevel(state -> 15)));

    public static final ResourceKey<Block> MANGROVE_PAPER_LANTERN_KEY = key("mangrove_paper_lantern");
    public static final RotatedPillarBlock MANGROVE_PAPER_LANTERN = registerBlock(MANGROVE_PAPER_LANTERN_KEY, new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(MANGROVE_PAPER_LANTERN_KEY).strength(0.5F).sound(SoundType.WOOD).lightLevel(state -> 15)));

    public static final ResourceKey<Block> OAK_PAPER_LANTERN_KEY = key("oak_paper_lantern");
    public static final RotatedPillarBlock OAK_PAPER_LANTERN = registerBlock(OAK_PAPER_LANTERN_KEY, new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(OAK_PAPER_LANTERN_KEY).strength(0.5F).sound(SoundType.WOOD).lightLevel(state -> 15)));

    public static final ResourceKey<Block> SPRUCE_PAPER_LANTERN_KEY = key("spruce_paper_lantern");
    public static final RotatedPillarBlock SPRUCE_PAPER_LANTERN = registerBlock(SPRUCE_PAPER_LANTERN_KEY, new RotatedPillarBlock(BlockBehaviour.Properties.of().setId(SPRUCE_PAPER_LANTERN_KEY).strength(0.5F).sound(SoundType.WOOD).lightLevel(state -> 15)));

}
