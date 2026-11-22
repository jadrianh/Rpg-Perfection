package com.rpg.caves.worldgen.feature;

import com.mojang.serialization.MapCodec;
import com.rpg.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public class DesertOasisFeature implements Feature {

    public static final DesertOasisFeature INSTANCE = new DesertOasisFeature();
    public static final MapCodec<DesertOasisFeature> CODEC = MapCodec.unit(() -> INSTANCE);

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

        // Must be on a cavern floor: air at origin, solid below
        BlockPos below = origin.below();
        BlockState belowState = level.getBlockState(below);
        if (!belowState.isSolid() || !level.getBlockState(origin).isAir()) {
            return false;
        }

        int radius = 3 + random.nextInt(4); // 3 to 6 blocks
        int radiusSq = radius * radius;

        // 1. Carve water pool depression
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq <= radiusSq) {
                    BlockPos p = origin.offset(dx, 0, dz);
                    BlockPos pBelow = p.below();
                    BlockPos pFloor = p.below(2);

                    // Water pool
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    level.setBlock(pBelow, Blocks.WATER.defaultBlockState(), 2);
                    level.setBlock(pFloor, random.nextFloat() < 0.6F ? ModBlocks.WET_SAND.defaultBlockState() : Blocks.SAND.defaultBlockState(), 2);
                } else if (distSq <= (radius + 2) * (radius + 2)) {
                    // 2. Oasis Rim / Shores
                    BlockPos p = origin.offset(dx, 0, dz);
                    BlockPos pBelow = p.below();
                    if (level.getBlockState(p).isAir() && level.getBlockState(pBelow).isSolid()) {
                        // Place wet sand or moss on the shore
                        BlockState shoreState = random.nextFloat() < 0.35F ? Blocks.MOSS_BLOCK.defaultBlockState() : ModBlocks.WET_SAND.defaultBlockState();
                        level.setBlock(pBelow, shoreState, 2);

                        // Lush vegetation on rim
                        float vegRoll = random.nextFloat();
                        if (vegRoll < 0.25F) {
                            level.setBlock(p, ModBlocks.PALM_BUSH.defaultBlockState(), 2);
                        } else if (vegRoll < 0.40F) {
                            // Bamboo or Sugar Cane
                            if (random.nextBoolean()) {
                                int bambooHeight = 2 + random.nextInt(3);
                                for (int bh = 0; bh < bambooHeight; bh++) {
                                    BlockPos bp = p.above(bh);
                                    if (level.getBlockState(bp).isAir()) {
                                        level.setBlock(bp, Blocks.BAMBOO.defaultBlockState(), 2);
                                    } else {
                                        break;
                                    }
                                }
                            } else {
                                level.setBlock(p, Blocks.SUGAR_CANE.defaultBlockState(), 2);
                            }
                        } else if (vegRoll < 0.55F) {
                            level.setBlock(p, Blocks.SHORT_GRASS.defaultBlockState(), 2);
                        }
                    }
                }
            }
        }

        // 3. Hanging vines and roots from ceiling above the oasis
        for (int dx = -radius; dx <= radius; dx += 2) {
            for (int dz = -radius; dz <= radius; dz += 2) {
                if (random.nextFloat() < 0.5F) {
                    BlockPos col = origin.offset(dx, 0, dz);
                    for (int dy = 3; dy <= 16; dy++) {
                        BlockPos checkPos = col.above(dy);
                        if (level.getBlockState(checkPos).isSolid() && level.getBlockState(checkPos.below()).isAir()) {
                            // Ceiling found!
                            BlockPos hangPos = checkPos.below();
                            if (random.nextBoolean()) {
                                level.setBlock(hangPos, ModBlocks.ROOTS.defaultBlockState(), 2);
                            } else {
                                int vineLen = 1 + random.nextInt(4);
                                for (int vl = 0; vl < vineLen; vl++) {
                                    BlockPos vp = checkPos.below(1 + vl);
                                    if (level.getBlockState(vp).isAir()) {
                                        // Find adjacent solid to attach vine, or attach south/north
                                        Direction attachDir = Direction.NORTH;
                                        for (Direction d : Direction.Plane.HORIZONTAL) {
                                            if (level.getBlockState(vp.relative(d)).isSolid()) {
                                                attachDir = d;
                                                break;
                                            }
                                        }
                                        level.setBlock(vp, Blocks.VINE.defaultBlockState().setValue(VineBlock.getPropertyForFace(attachDir), true), 2);
                                    } else {
                                        break;
                                    }
                                }
                            }
                            break;
                        }
                    }
                }
            }
        }

        return true;
    }
}
