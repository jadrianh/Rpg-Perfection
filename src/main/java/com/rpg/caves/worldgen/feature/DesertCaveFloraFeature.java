package com.rpg.caves.worldgen.feature;

import com.mojang.serialization.MapCodec;
import com.rpg.block.desert.FallingSandBlock;
import com.rpg.block.desert.SaguaroCactusBlock;
import com.rpg.block.desert.SandLayerBlock;
import com.rpg.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DesertCaveFloraFeature implements Feature {

    public static final DesertCaveFloraFeature INSTANCE = new DesertCaveFloraFeature();
    public static final MapCodec<DesertCaveFloraFeature> CODEC = MapCodec.unit(() -> INSTANCE);

    @Override
    public MapCodec<? extends Feature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        int y = origin.getY();
        if (y < -45 || y > 50) {
            return false;
        }

        boolean placed = false;
        Set<BlockPos> occupiedPositions = new HashSet<>();
        List<BlockPos> saguaroBasePositions = new ArrayList<>();

        // Moderate natural density per flora patch
        int attempts = 24;
        for (int i = 0; i < attempts; i++) {
            int ox = random.nextInt(11) - 5;
            int oz = random.nextInt(11) - 5;
            int oy = random.nextInt(5) - 2;
            BlockPos targetPos = origin.offset(ox, oy, oz);

            if (occupiedPositions.contains(targetPos) || !level.getBlockState(targetPos).isAir()) {
                continue;
            }

            // Ceiling roots check (10% chance if sturdy solid stone/limestone above)
            if (random.nextFloat() < 0.10F) {
                BlockPos above = targetPos.above();
                BlockState aboveState = level.getBlockState(above);
                if (aboveState.isFaceSturdy(level, above, Direction.DOWN)
                    && !(aboveState.getBlock() instanceof BushBlock)
                    && !aboveState.is(Blocks.HANGING_ROOTS)
                    && !(aboveState.getBlock() instanceof FallingSandBlock)) {
                    BlockState rootState = Blocks.HANGING_ROOTS.defaultBlockState();
                    if (rootState.canSurvive(level, targetPos)) {
                        level.setBlock(targetPos, rootState, 2);
                        occupiedPositions.add(targetPos);
                        placed = true;
                        continue;
                    }
                }
            }

            // Floor ground check: must be sturdy natural terrain, NEVER another plant or decoration
            BlockPos below = targetPos.below();
            BlockState belowState = level.getBlockState(below);
            if (!isValidFloraGround(level, below, belowState)) {
                continue;
            }

            float roll = random.nextFloat();

            // Saguaro Cactus: reduced to ~9% with strict height control (mostly 1-2 blocks tall)
            if (roll < 0.09F) {
                // Ensure distance from any other saguaro cactus in the patch (minimum 3 blocks)
                boolean tooClose = false;
                for (BlockPos sp : saguaroBasePositions) {
                    if (sp.distManhattan(targetPos) < 3) {
                        tooClose = true;
                        break;
                    }
                }
                if (tooClose) {
                    continue;
                }

                // Saguaro height: 60% 1-block, 32% 2-blocks, 8% 3-blocks (0% 4-blocks)
                float hRoll = random.nextFloat();
                int desiredHeight;
                if (hRoll < 0.60F) {
                    desiredHeight = 1;
                } else if (hRoll < 0.92F) {
                    desiredHeight = 2;
                } else {
                    desiredHeight = 3;
                }

                // Verify vertical air clearance for the entire cactus PLUS 1 clearance block above
                int availableClearance = 0;
                for (int h = 0; h <= desiredHeight; h++) {
                    BlockPos checkPos = targetPos.above(h);
                    if (level.getBlockState(checkPos).isAir() && !occupiedPositions.contains(checkPos)) {
                        availableClearance++;
                    } else {
                        break;
                    }
                }

                // Must have at least 1 cactus block + 1 air clearance block above
                if (availableClearance < 2) {
                    continue;
                }

                int cactusHeight = Math.min(desiredHeight, availableClearance - 1);

                // Place multi-segment saguaro with proper connect properties
                for (int h = 0; h < cactusHeight; h++) {
                    BlockPos p = targetPos.above(h);
                    boolean connectUp = (h < cactusHeight - 1);
                    boolean connectDown = (h > 0);
                    BlockState s = ModBlocks.SAGUARO_CACTUS.defaultBlockState()
                        .setValue(SaguaroCactusBlock.CONNECT_UP, connectUp)
                        .setValue(SaguaroCactusBlock.CONNECT_DOWN, connectDown);
                    level.setBlock(p, s, 2);
                    occupiedPositions.add(p);
                }

                // Reserve the clearance block above the top of the cactus to prevent any stacking!
                occupiedPositions.add(targetPos.above(cactusHeight));
                saguaroBasePositions.add(targetPos);
                placed = true;
            } else if (roll < 0.40F) {
                // Bulbous Cactus (compact desert plant)
                BlockState s = ModBlocks.BULBOUS_CACTUS.defaultBlockState();
                if (s.canSurvive(level, targetPos)) {
                    level.setBlock(targetPos, s, 2);
                    occupiedPositions.add(targetPos);
                    placed = true;
                }
            } else if (roll < 0.46F) {
                // Palm Bush (rare low foliage in desert caves)
                BlockState s = ModBlocks.PALM_BUSH.defaultBlockState();
                if (s.canSurvive(level, targetPos)) {
                    level.setBlock(targetPos, s, 2);
                    occupiedPositions.add(targetPos);
                    placed = true;
                }
            } else if (roll < 0.52F) {
                // Glowroot on dark cavern floor (rare ambient glow in desert caves)
                BlockState s = ModBlocks.GLOWROOT.defaultBlockState();
                if (s.canSurvive(level, targetPos)) {
                    level.setBlock(targetPos, s, 2);
                    occupiedPositions.add(targetPos);
                    placed = true;
                }
            } else {
                // Vegetation: vanilla short_dry_grass, vanilla tall_dry_grass, dry_bush, vanilla dead_bush, arid_bush
                float vegChoice = random.nextFloat();
                BlockState vegState;
                if (vegChoice < 0.28F) {
                    vegState = Blocks.SHORT_DRY_GRASS.defaultBlockState();
                } else if (vegChoice < 0.50F) {
                    vegState = Blocks.TALL_DRY_GRASS.defaultBlockState();
                } else if (vegChoice < 0.70F) {
                    vegState = ModBlocks.DRY_BUSH.defaultBlockState();
                } else if (vegChoice < 0.88F) {
                    vegState = Blocks.DEAD_BUSH.defaultBlockState();
                } else {
                    vegState = ModBlocks.ARID_BUSH.defaultBlockState();
                }

                if (vegState.canSurvive(level, targetPos)) {
                    level.setBlock(targetPos, vegState, 2);
                    occupiedPositions.add(targetPos);
                    placed = true;
                }
            }
        }

        return placed;
    }

    /**
     * Strictly verifies that the ground is solid natural terrain and NOT another decoration, plant, or sand layer.
     */
    private boolean isValidFloraGround(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (!state.isFaceSturdy(level, pos, Direction.UP)) {
            return false;
        }

        // Prohibit stacking onto existing flora, cacti, layers, roots, or hanging elements
        if (state.getBlock() instanceof BushBlock
            || state.getBlock() instanceof SaguaroCactusBlock
            || state.getBlock() instanceof SandLayerBlock
            || state.is(Blocks.HANGING_ROOTS)
            || state.getBlock() instanceof FallingSandBlock) {
            return false;
        }

        // Must be natural cave ground
        return state.is(BlockTags.SAND)
            || state.is(ModBlocks.LIMESTONE)
            || state.is(ModBlocks.WET_SAND)
            || state.is(Blocks.SANDSTONE)
            || state.is(Blocks.SMOOTH_SANDSTONE)
            || state.is(Blocks.RED_SANDSTONE)
            || state.is(BlockTags.TERRACOTTA)
            || state.is(BlockTags.DIRT)
            || state.is(BlockTags.BASE_STONE_OVERWORLD);
    }
}
