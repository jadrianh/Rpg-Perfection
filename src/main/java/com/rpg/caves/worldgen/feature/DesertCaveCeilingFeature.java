package com.rpg.caves.worldgen.feature;

import com.mojang.serialization.MapCodec;
import com.rpg.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public class DesertCaveCeilingFeature implements Feature {

    public static final DesertCaveCeilingFeature INSTANCE = new DesertCaveCeilingFeature();
    public static final MapCodec<DesertCaveCeilingFeature> CODEC = MapCodec.unit(() -> INSTANCE);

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

        BlockPos ceilingAnchor = null;
        for (int dy = -4; dy <= 8; dy++) {
            BlockPos p = origin.above(dy);
            if (!level.getBlockState(p).isAir() && level.getBlockState(p.below()).isAir()) {
                ceilingAnchor = p;
                break;
            }
        }

        if (ceilingAnchor == null) {
            return false;
        }

        boolean placedAny = false;

        // Cluster hanging roots and single falling_sand blocks across ceiling (radius 5)
        for (int i = 0; i < 16; i++) {
            int ox = random.nextInt(11) - 5;
            int oz = random.nextInt(11) - 5;
            int oy = random.nextInt(5) - 2;
            BlockPos targetCeiling = ceilingAnchor.offset(ox, oy, oz);
            BlockPos hangPos = targetCeiling.below();

            BlockState ceilingState = level.getBlockState(targetCeiling);
            if (!ceilingState.isFaceSturdy(level, targetCeiling, Direction.DOWN)
                || ceilingState.is(Blocks.HANGING_ROOTS)
                || ceilingState.is(ModBlocks.FALLING_SAND)
                || !level.getBlockState(hangPos).isAir()) {
                continue;
            }

            // 60% Hanging Roots, 40% single Falling Sand (zero dripstone, zero glow berries)
            if (random.nextFloat() < 0.60F) {
                level.setBlock(hangPos, Blocks.HANGING_ROOTS.defaultBlockState(), 2);
            } else {
                level.setBlock(hangPos, ModBlocks.FALLING_SAND.defaultBlockState(), 2);
            }
            placedAny = true;
        }

        return placedAny;
    }
}
