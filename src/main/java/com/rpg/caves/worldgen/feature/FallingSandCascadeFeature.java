package com.rpg.caves.worldgen.feature;

import com.mojang.serialization.MapCodec;
import com.rpg.block.desert.SandLayerBlock;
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

        // Search upward for ceiling
        BlockPos ceilingPos = null;
        for (int dy = 0; dy <= 20; dy++) {
            BlockPos p = origin.above(dy);
            BlockState state = level.getBlockState(p);
            BlockState below = level.getBlockState(p.below());
            if (state.isSolid() && below.isAir()) {
                ceilingPos = p;
                break;
            }
        }

        if (ceilingPos == null) {
            return false;
        }

        // Hang 1 to 4 blocks of falling sand below the ceiling
        int cascadeLength = 1 + random.nextInt(4);
        BlockPos currentHang = ceilingPos.below();
        for (int i = 0; i < cascadeLength; i++) {
            BlockPos p = currentHang.below(i);
            if (level.getBlockState(p).isAir()) {
                level.setBlock(p, ModBlocks.FALLING_SAND.defaultBlockState(), 2);
            } else {
                break;
            }
        }

        // Raycast straight down to find the cavern floor
        BlockPos floorPos = null;
        for (int dy = cascadeLength + 1; dy <= 45; dy++) {
            BlockPos p = currentHang.below(dy);
            BlockState st = level.getBlockState(p);
            if (st.isSolid() && level.getBlockState(p.above()).isAir()) {
                floorPos = p;
                break;
            }
        }

        if (floorPos != null) {
            BlockPos groundAir = floorPos.above();

            // Center mound: sand block or tall sand layer
            if (level.getBlockState(groundAir).isAir()) {
                level.setBlock(groundAir, ModBlocks.SAND_LAYER.defaultBlockState().setValue(SandLayerBlock.LAYERS, 5), 2);
            }

            // Surrounding sand layers of varied heights (1 to 4 layers)
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockPos neighborGround = floorPos.relative(dir);
                BlockPos neighborAir = neighborGround.above();
                if (level.getBlockState(neighborGround).isSolid() && level.getBlockState(neighborAir).isAir()) {
                    int layers = 1 + random.nextInt(4);
                    level.setBlock(neighborAir, ModBlocks.SAND_LAYER.defaultBlockState().setValue(SandLayerBlock.LAYERS, layers), 2);
                }
            }
        }

        return true;
    }
}
