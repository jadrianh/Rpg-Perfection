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

public class FallingSandCascadeFeature implements Feature {

    public static final FallingSandCascadeFeature INSTANCE = new FallingSandCascadeFeature();
    public static final MapCodec<FallingSandCascadeFeature> CODEC = MapCodec.unit(() -> INSTANCE);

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

        // Disperse single hanging falling_sand blocks across ceiling in a radius of 5
        for (int i = 0; i < 16; i++) {
            int ox = random.nextInt(11) - 5;
            int oz = random.nextInt(11) - 5;
            int oy = random.nextInt(5) - 2;
            BlockPos targetPos = origin.offset(ox, oy, oz);

            if (!level.getBlockState(targetPos).isAir()) {
                continue;
            }

            BlockPos above = targetPos.above();
            BlockState aboveState = level.getBlockState(above);
            // Strictly require a solid ceiling block with a sturdy bottom face (never hanging roots or falling sand)
            if (aboveState.isFaceSturdy(level, above, Direction.DOWN)
                && !aboveState.is(Blocks.HANGING_ROOTS)
                && !aboveState.is(ModBlocks.FALLING_SAND)) {
                level.setBlock(targetPos, ModBlocks.FALLING_SAND.defaultBlockState(), 2);
                placed = true;
            }
        }

        return placed;
    }
}
