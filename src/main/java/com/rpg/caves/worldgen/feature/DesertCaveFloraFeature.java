package com.rpg.caves.worldgen.feature;

import com.mojang.serialization.MapCodec;
import com.rpg.block.desert.SaguaroCactusBlock;
import com.rpg.block.desert.SandstoneSledgeBlock;
import com.rpg.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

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

        // Spread flora across a small patch (radius 4)
        for (int i = 0; i < 8; i++) {
            int ox = random.nextInt(9) - 4;
            int oz = random.nextInt(9) - 4;
            int oy = random.nextInt(5) - 2;
            BlockPos targetPos = origin.offset(ox, oy, oz);

            if (!level.getBlockState(targetPos).isAir()) {
                continue;
            }

            // 1. Hanging roots on ceiling
            if (random.nextFloat() < 0.25F) {
                BlockPos above = targetPos.above();
                if (level.getBlockState(above).isSolid()) {
                    level.setBlock(targetPos, ModBlocks.ROOTS.defaultBlockState(), 2);
                    placed = true;
                    continue;
                }
            }

            // 2. Floor flora & cacti
            BlockPos below = targetPos.below();
            BlockState belowState = level.getBlockState(below);
            if (!belowState.isSolid()) {
                continue;
            }

            float roll = random.nextFloat();
            if (roll < 0.20F) {
                // Saguaro Cactus (1 to 3 blocks high)
                int cactusHeight = 1;
                if (level.getBlockState(targetPos.above()).isAir()) {
                    cactusHeight = (random.nextFloat() < 0.4F && level.getBlockState(targetPos.above(2)).isAir()) ? 3 : 2;
                }

                if (cactusHeight == 1) {
                    level.setBlock(targetPos, ModBlocks.SAGUARO_CACTUS.defaultBlockState()
                        .setValue(SaguaroCactusBlock.CONNECT_UP, false)
                        .setValue(SaguaroCactusBlock.CONNECT_DOWN, false), 2);
                } else if (cactusHeight == 2) {
                    level.setBlock(targetPos, ModBlocks.SAGUARO_CACTUS.defaultBlockState()
                        .setValue(SaguaroCactusBlock.CONNECT_UP, true)
                        .setValue(SaguaroCactusBlock.CONNECT_DOWN, false), 2);
                    level.setBlock(targetPos.above(), ModBlocks.SAGUARO_CACTUS.defaultBlockState()
                        .setValue(SaguaroCactusBlock.CONNECT_UP, false)
                        .setValue(SaguaroCactusBlock.CONNECT_DOWN, true), 2);
                } else {
                    level.setBlock(targetPos, ModBlocks.SAGUARO_CACTUS.defaultBlockState()
                        .setValue(SaguaroCactusBlock.CONNECT_UP, true)
                        .setValue(SaguaroCactusBlock.CONNECT_DOWN, false), 2);
                    level.setBlock(targetPos.above(), ModBlocks.SAGUARO_CACTUS.defaultBlockState()
                        .setValue(SaguaroCactusBlock.CONNECT_UP, true)
                        .setValue(SaguaroCactusBlock.CONNECT_DOWN, true), 2);
                    level.setBlock(targetPos.above(2), ModBlocks.SAGUARO_CACTUS.defaultBlockState()
                        .setValue(SaguaroCactusBlock.CONNECT_UP, false)
                        .setValue(SaguaroCactusBlock.CONNECT_DOWN, true), 2);
                }
                placed = true;
            } else if (roll < 0.40F) {
                // Bulbous Cactus
                level.setBlock(targetPos, ModBlocks.BULBOUS_CACTUS.defaultBlockState(), 2);
                placed = true;
            } else if (roll < 0.55F) {
                // Palm Bush
                level.setBlock(targetPos, ModBlocks.PALM_BUSH.defaultBlockState(), 2);
                placed = true;
            } else if (roll < 0.80F) {
                // Arid / Scorched / Cave Dead Bush
                float bushChoice = random.nextFloat();
                BlockState bushState;
                if (bushChoice < 0.35F) {
                    bushState = ModBlocks.ARID_BUSH.defaultBlockState();
                } else if (bushChoice < 0.70F) {
                    bushState = ModBlocks.SCORCHED_BUSH.defaultBlockState();
                } else {
                    bushState = ModBlocks.CAVES_DEAD_BUSH.defaultBlockState();
                }
                level.setBlock(targetPos, bushState, 2);
                placed = true;
            } else if (roll < 0.95F) {
                // Glowroot in dark spots
                level.setBlock(targetPos, ModBlocks.GLOWROOT.defaultBlockState(), 2);
                placed = true;
            } else {
                // Sandstone Sledge
                Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                level.setBlock(targetPos, ModBlocks.SANDSTONE_SLEDGE.defaultBlockState().setValue(SandstoneSledgeBlock.FACING, facing), 2);
                placed = true;
            }
        }

        return placed;
    }
}
