package com.rpg.caves.worldgen.feature;

import com.mojang.serialization.MapCodec;
import com.rpg.block.desert.SandLayerBlock;
import com.rpg.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public class DesertDuneFeature implements Feature {

    public static final DesertDuneFeature INSTANCE = new DesertDuneFeature();
    public static final MapCodec<DesertDuneFeature> CODEC = MapCodec.unit(() -> INSTANCE);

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

        // Locate cavern floor at origin
        BlockPos centerFloor = null;
        for (int dy = 3; dy >= -6; dy--) {
            BlockPos p = origin.above(dy);
            if (!level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()) {
                centerFloor = p;
                break;
            }
        }

        if (centerFloor == null) {
            return false;
        }

        int originFloorY = centerFloor.getY();

        // Dune morphology: organic windblown drift mound
        // Peak layer height: 3 to 6 layers
        float peakLayers = 3.5F + random.nextFloat() * 3.0F;

        // Drift orientation angle
        float driftAngle = random.nextFloat() * ((float) Math.PI * 2.0F);
        float cosA = Mth.cos(driftAngle);
        float sinA = Mth.sin(driftAngle);

        // Major (along wind drift) and minor (across wind drift) radii
        float radiusLong = 4.0F + random.nextFloat() * 3.0F;   // 4.0 to 7.0 blocks
        float radiusShort = 2.5F + random.nextFloat() * 2.0F;  // 2.5 to 4.5 blocks

        boolean placed = false;
        int maxSearch = (int) Math.ceil(Math.max(radiusLong, radiusShort));

        for (int dx = -maxSearch; dx <= maxSearch; dx++) {
            for (int dz = -maxSearch; dz <= maxSearch; dz++) {
                // Rotated coordinates aligned with wind drift
                float u = dx * cosA + dz * sinA;
                float v = -dx * sinA + dz * cosA;

                float distNormSq = (u * u) / (radiusLong * radiusLong) + (v * v) / (radiusShort * radiusShort);
                if (distNormSq > 1.0F) {
                    continue;
                }

                float distNorm = Mth.sqrt(distNormSq);

                // Find local cavern floor at column (dx, dz)
                BlockPos colPos = centerFloor.offset(dx, 0, dz);
                BlockPos floorPos = null;
                for (int dy = 3; dy >= -4; dy--) {
                    BlockPos p = colPos.above(dy);
                    if (!level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()) {
                        floorPos = p;
                        break;
                    }
                }

                if (floorPos == null) {
                    continue;
                }

                BlockState floorState = level.getBlockState(floorPos);
                if (!floorState.is(BlockTags.SAND) && !floorState.is(ModBlocks.LIMESTONE)
                    && !floorState.is(ModBlocks.WET_SAND) && !floorState.is(Blocks.SANDSTONE)
                    && !floorState.is(Blocks.SMOOTH_SANDSTONE) && !floorState.is(BlockTags.TERRACOTTA)
                    && !floorState.is(BlockTags.BASE_STONE_OVERWORLD)) {
                    continue;
                }

                BlockPos airPos = floorPos.above();
                if (!level.getBlockState(airPos).isAir()) {
                    continue;
                }

                // 1. Base parabolic profile tapering toward edge
                float baseHeight = peakLayers * (1.0F - distNorm * distNorm);

                // 2. Wind ripple micro-texture
                float ripple = 0.65F * Mth.sin(u * 1.6F + v * 0.4F);

                // 3. Coordinate jitter for natural erosion
                int coordHash = (dx * 31 + dz * 17) & 0x7FFFFFFF;
                float jitter = ((coordHash % 7) - 3) * 0.25F;

                // 4. Slope responsiveness: sand settles and pools deeper in depressions/dips,
                // and blows thin over crests and ledges
                int deltaY = floorPos.getY() - originFloorY;
                float slopeMod = 0.0F;
                if (deltaY < 0) {
                    // Depressed pocket: accumulates sand drift
                    slopeMod = Math.min(2.0F, Math.abs(deltaY) * 0.75F);
                } else if (deltaY > 0) {
                    // Elevated ridge: thinner sand cover
                    slopeMod = -Math.min(2.0F, deltaY * 0.65F);
                }

                float totalLayerFloat = baseHeight + ripple + jitter + slopeMod;

                // 5. Edge breakup / imperfections (prevents artificial geometric boundaries)
                if (distNorm > 0.70F && random.nextFloat() < 0.28F) {
                    continue;
                }

                int layers = Math.round(totalLayerFloat);
                if (layers < 1) {
                    continue;
                }
                layers = Math.min(layers, 7); // 1 to 7 layers of sand

                level.setBlock(airPos, ModBlocks.SAND_LAYER.defaultBlockState().setValue(SandLayerBlock.LAYERS, layers), 2);
                placed = true;
            }
        }

        return placed;
    }
}
