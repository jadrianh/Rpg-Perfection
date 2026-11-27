package com.rpg.caves.worldgen.feature;

import com.mojang.serialization.MapCodec;
import com.rpg.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public class QuicksandTrapFeature implements Feature {

    public static final QuicksandTrapFeature INSTANCE = new QuicksandTrapFeature();
    public static final MapCodec<QuicksandTrapFeature> CODEC = MapCodec.unit(() -> INSTANCE);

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

        // Floor check
        BlockPos below = origin.below();
        BlockState belowState = level.getBlockState(below);
        if (!belowState.isSolid() || !level.getBlockState(origin).isAir()) {
            return false;
        }

        int radius = 2 + random.nextInt(3); // 2 to 4 blocks
        int depth = 2 + random.nextInt(2);  // 2 to 3 blocks deep
        int radiusSq = radius * radius;

        boolean placedAny = false;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq <= radiusSq) {
                    BlockPos surfacePos = origin.offset(dx, -1, dz);
                    // Check if there is air above this column
                    if (level.getBlockState(surfacePos.above()).isAir()) {
                        for (int dy = 0; dy < depth; dy++) {
                            BlockPos targetPos = surfacePos.below(dy);
                            BlockState cur = level.getBlockState(targetPos);
                            if (cur.is(Blocks.SAND) || cur.is(ModBlocks.LIMESTONE) || cur.is(Blocks.SANDSTONE) || cur.is(Blocks.STONE) || cur.is(Blocks.DEEPSLATE)) {
                                level.setBlock(targetPos, ModBlocks.QUICKSAND.defaultBlockState(), 2);
                                placedAny = true;
                            }
                        }
                    }
                }
            }
        }

        return placedAny;
    }
}
