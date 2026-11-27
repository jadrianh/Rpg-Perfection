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
        if (belowState.isAir() || !level.getBlockState(origin).isAir()) {
            return false;
        }

        int radius = 3 + random.nextInt(3); // 3 to 5 blocks radius
        int radiusSq = radius * radius;
        int poolY = origin.getY() - 1;

        // 1. Canyon / Chasm Drop-Off Pre-Check:
        // Sample points around the perimeter to ensure no deep void/chasm drop (> 3 blocks)
        for (int angle = 0; angle < 360; angle += 45) {
            double rad = Math.toRadians(angle);
            int sx = (int) Math.round((radius + 1) * Math.cos(rad));
            int sz = (int) Math.round((radius + 1) * Math.sin(rad));
            BlockPos samplePos = new BlockPos(origin.getX() + sx, poolY, origin.getZ() + sz);
            
            // Check downward for 4 blocks
            boolean foundGround = false;
            for (int dy = 0; dy <= 4; dy++) {
                if (!level.getBlockState(samplePos.below(dy)).isAir()) {
                    foundGround = true;
                    break;
                }
            }
            if (!foundGround) {
                // Perimeter falls off into a deep chasm; abort this oasis to avoid floating water
                return false;
            }
        }

        // 2. Watertight Basin Construction & Pool Filling
        java.util.List<BlockPos> palmCandidates = new java.util.ArrayList<>();
        for (int dx = -radius - 2; dx <= radius + 2; dx++) {
            for (int dz = -radius - 2; dz <= radius + 2; dz++) {
                int distSq = dx * dx + dz * dz;

                if (distSq <= radiusSq) {
                    // WATER BASIN
                    BlockPos pWater = new BlockPos(origin.getX() + dx, poolY, origin.getZ() + dz);
                    BlockPos pAir = pWater.above();

                    // Clear air above water
                    if (!level.getBlockState(pAir).isAir()) {
                        level.setBlock(pAir, Blocks.AIR.defaultBlockState(), 2);
                    }

                    // Place water block
                    level.setBlock(pWater, Blocks.WATER.defaultBlockState(), 2);

                    // Seal floor underneath water (prevent leaks/voids)
                    BlockPos pFloor = pWater.below();
                    level.setBlock(pFloor, ModBlocks.WET_SAND.defaultBlockState(), 2);
                    BlockPos pSubFloor = pFloor.below();
                    if (level.getBlockState(pSubFloor).isAir()) {
                        level.setBlock(pSubFloor, ModBlocks.LIMESTONE.defaultBlockState(), 2);
                    }
                } else if (distSq <= (radius + 2) * (radius + 2)) {
                    // RETAINING SHORE RIM (Dam containing the water)
                    BlockPos pShoreBase = new BlockPos(origin.getX() + dx, poolY, origin.getZ() + dz);

                    // Ensure retaining solid barrier at water level and below
                    if (level.getBlockState(pShoreBase).isAir() || level.getBlockState(pShoreBase).is(Blocks.WATER)) {
                        level.setBlock(pShoreBase, ModBlocks.WET_SAND.defaultBlockState(), 2);
                    }
                    if (level.getBlockState(pShoreBase.below()).isAir()) {
                        level.setBlock(pShoreBase.below(), ModBlocks.LIMESTONE.defaultBlockState(), 2);
                    }

                    // Shore surface block on top of rim
                    BlockPos pShoreSurface = pShoreBase.above();
                    if (level.getBlockState(pShoreSurface).isAir()) {
                        float shoreRoll = random.nextFloat();
                        BlockState shoreState;
                        if (shoreRoll < 0.40F) {
                            shoreState = ModBlocks.WET_SAND.defaultBlockState();
                        } else if (shoreRoll < 0.75F) {
                            shoreState = Blocks.MOSS_BLOCK.defaultBlockState();
                        } else {
                            shoreState = Blocks.GRASS_BLOCK.defaultBlockState();
                        }
                        level.setBlock(pShoreSurface, shoreState, 2);
                        palmCandidates.add(pShoreSurface);

                        // Dense oasis vegetation on shore
                        BlockPos pVeg = pShoreSurface.above();
                        if (level.getBlockState(pVeg).isAir()) {
                            float vegRoll = random.nextFloat();
                            if (vegRoll < 0.12F) {
                                level.setBlock(pVeg, ModBlocks.PALM_BUSH.defaultBlockState(), 2);
                            } else if (vegRoll < 0.50F) {
                                int caneHeight = 2 + random.nextInt(3);
                                for (int ch = 0; ch < caneHeight; ch++) {
                                    BlockPos cp = pVeg.above(ch);
                                    if (level.getBlockState(cp).isAir()) {
                                        level.setBlock(cp, Blocks.SUGAR_CANE.defaultBlockState(), 2);
                                    } else {
                                        break;
                                    }
                                }
                            } else if (vegRoll < 0.75F) {
                                int bambooHeight = 2 + random.nextInt(3);
                                for (int bh = 0; bh < bambooHeight; bh++) {
                                    BlockPos bp = pVeg.above(bh);
                                    if (level.getBlockState(bp).isAir()) {
                                        level.setBlock(bp, Blocks.BAMBOO.defaultBlockState(), 2);
                                    } else {
                                        break;
                                    }
                                }
                            } else if (vegRoll < 0.90F) {
                                level.setBlock(pVeg, ModBlocks.DRY_BUSH.defaultBlockState(), 2);
                            } else {
                                level.setBlock(pVeg, Blocks.SHORT_GRASS.defaultBlockState(), 2);
                            }
                        }
                    }
                }
            }
        }

        // Palmera subterránea en el oasis (rara, ~20% de probabilidad si hay altura de techo >= 7 bloques)
        if (random.nextFloat() < 0.20F && !palmCandidates.isEmpty()) {
            java.util.Collections.shuffle(palmCandidates);
            for (BlockPos cand : palmCandidates) {
                BlockPos treePos = cand.above();
                boolean clearCeiling = true;
                for (int h = 1; h <= 7; h++) {
                    if (!level.getBlockState(treePos.above(h)).isAir()) {
                        clearCeiling = false;
                        break;
                    }
                }
                if (clearCeiling) {
                    if (com.rpg.worldgen.feature.PalmTreeFeature.INSTANCE.place(level, generator, random, treePos)) {
                        break;
                    }
                }
            }
        }

        // 3. Wall-Attached Vines (strictly attached to vertical rock walls, never floating)
        for (int dx = -radius - 3; dx <= radius + 3; dx++) {
            for (int dz = -radius - 3; dz <= radius + 3; dz++) {
                if (random.nextFloat() < 0.25F) {
                    BlockPos searchPos = new BlockPos(origin.getX() + dx, poolY + 1, origin.getZ() + dz);

                    for (Direction dir : Direction.Plane.HORIZONTAL) {
                        BlockPos wallPos = searchPos;
                        BlockPos vinePos = wallPos.relative(dir);

                        // Wall must be sturdy towards vinePos, and vinePos must be air
                        if (level.getBlockState(wallPos).isFaceSturdy(level, wallPos, dir) && level.getBlockState(vinePos).isAir()) {
                            // Property face is the direction pointing back to the wall
                            Direction attachFace = dir.getOpposite();
                            BlockState vineState = Blocks.VINE.defaultBlockState().setValue(VineBlock.getPropertyForFace(attachFace), true);
                            level.setBlock(vinePos, vineState, 2);

                            // Cascade downwards 1 to 3 blocks along the wall if wall continues
                            int vineLength = 1 + random.nextInt(3);
                            for (int step = 1; step <= vineLength; step++) {
                                BlockPos downWall = wallPos.below(step);
                                BlockPos downVine = vinePos.below(step);
                                if (level.getBlockState(downWall).isFaceSturdy(level, downWall, dir) && level.getBlockState(downVine).isAir()) {
                                    level.setBlock(downVine, vineState, 2);
                                } else {
                                    break;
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
