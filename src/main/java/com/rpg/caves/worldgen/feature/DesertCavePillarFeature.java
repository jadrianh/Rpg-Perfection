package com.rpg.caves.worldgen.feature;

import com.mojang.serialization.MapCodec;
import com.rpg.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public class DesertCavePillarFeature implements Feature {

    public static final DesertCavePillarFeature INSTANCE = new DesertCavePillarFeature();
    public static final MapCodec<DesertCavePillarFeature> CODEC = MapCodec.unit(() -> INSTANCE);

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

        // Find solid floor below origin
        BlockPos floorPos = null;
        for (int dy = 0; dy <= 16; dy++) {
            BlockPos p = origin.below(dy);
            if (!level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()) {
                floorPos = p;
                break;
            }
        }

        if (floorPos == null) {
            return false;
        }

        // Scan straight up for ceiling
        BlockPos ceilingPos = null;
        for (int dy = 5; dy <= 28; dy++) {
            BlockPos p = floorPos.above(dy);
            if (!level.getBlockState(p).isAir()) {
                ceilingPos = p;
                break;
            }
        }

        if (ceilingPos == null) {
            return false;
        }

        int height = ceilingPos.getY() - floorPos.getY();
        if (height < 5 || height > 26) {
            return false;
        }

        // Natural hourglass karst stalactite/stalagmite parameters:
        // Wide base, narrow waist in lower-middle, wide capital at ceiling
        float baseRadius = 2.0F + random.nextFloat() * 0.8F;      // ~2.0 to 2.8
        float waistRadius = 1.0F + random.nextFloat() * 0.4F;     // ~1.0 to 1.4
        float ceilingRadius = 1.7F + random.nextFloat() * 0.7F;   // ~1.7 to 2.4
        float waistT = 0.42F + random.nextFloat() * 0.14F;        // waist located at 42%-56% height

        // Gentle 3D organic bend / lean across height
        float leanAngle = random.nextFloat() * ((float) Math.PI * 2.0F);
        float maxLean = 0.4F + random.nextFloat() * 0.8F; // max deflection ~0.4 to 1.2 blocks
        float leanDirX = Mth.cos(leanAngle) * maxLean;
        float leanDirZ = Mth.sin(leanAngle) * maxLean;

        // Harmonic roughness phases for non-circular, eroded perimeter
        float phase1 = random.nextFloat() * ((float) Math.PI * 2.0F);
        float phase2 = random.nextFloat() * ((float) Math.PI * 2.0F);

        // Strata composition: ~80% limestone, ~20% sandstone and smooth sandstone
        BlockState[] strata = new BlockState[] {
            ModBlocks.LIMESTONE.defaultBlockState(),
            ModBlocks.LIMESTONE.defaultBlockState(),
            Blocks.SANDSTONE.defaultBlockState(),
            ModBlocks.LIMESTONE.defaultBlockState(),
            ModBlocks.LIMESTONE.defaultBlockState(),
            Blocks.SMOOTH_SANDSTONE.defaultBlockState()
        };
        int bandOffset = random.nextInt(strata.length);

        int floorY = floorPos.getY();
        int ceilY = ceilingPos.getY();

        // Build organic pillar layer by layer
        for (int cy = floorY; cy <= ceilY; cy++) {
            float t = (float) (cy - floorY) / (float) height;
            t = Mth.clamp(t, 0.0F, 1.0F);

            // Interpolate radius using smooth hermite curve around waist
            float currentRadius;
            if (t <= waistT) {
                float subT = t / waistT;
                currentRadius = Mth.lerp(subT * subT, baseRadius, waistRadius);
            } else {
                float subT = (t - waistT) / (1.0F - waistT);
                currentRadius = Mth.lerp(subT * (2.0F - subT), waistRadius, ceilingRadius);
            }

            // Offset layer center with natural sinusoidal bend
            float bendFactor = Mth.sin(t * (float) Math.PI);
            float layerCenterX = floorPos.getX() + leanDirX * bendFactor;
            float layerCenterZ = floorPos.getZ() + leanDirZ * bendFactor;

            int bandIdx = Math.floorMod(cy / 3 + bandOffset, strata.length);
            BlockState pillarState = strata[bandIdx];

            int searchRadius = (int) Math.ceil(currentRadius + 1.2F);

            for (int dx = -searchRadius; dx <= searchRadius; dx++) {
                for (int dz = -searchRadius; dz <= searchRadius; dz++) {
                    int colX = floorPos.getX() + dx;
                    int colZ = floorPos.getZ() + dz;

                    double distToCenter = Math.sqrt((colX - layerCenterX) * (colX - layerCenterX) + (colZ - layerCenterZ) * (colZ - layerCenterZ));
                    double angle = Math.atan2(colZ - layerCenterZ, colX - layerCenterX);

                    // Organic harmonic perturbation (breaks up harsh circular/square voxel edges)
                    double harmonicNoise = 0.28 * Math.cos(2.0 * angle + phase1) + 0.18 * Math.sin(3.0 * angle + phase2);
                    double effectiveRadius = currentRadius + harmonicNoise;

                    boolean placeBlock = false;
                    if (distToCenter <= effectiveRadius - 0.25) {
                        // Solid core
                        placeBlock = true;
                    } else if (distToCenter <= effectiveRadius + 0.3) {
                        // Weathered rough perimeter (probabilistic erosion to prevent cubic steps)
                        double edgeFactor = (effectiveRadius + 0.3 - distToCenter) / 0.55;
                        placeBlock = random.nextFloat() < (float) edgeFactor;
                    }

                    if (placeBlock) {
                        BlockPos columnPos = new BlockPos(colX, cy, colZ);
                        BlockState existing = level.getBlockState(columnPos);
                        if (existing.isAir() || existing.is(Blocks.SAND) || existing.is(ModBlocks.SAND_LAYER) || existing.is(Blocks.WATER)) {
                            level.setBlock(columnPos, pillarState, 2);
                        }
                    }
                }
            }
        }

        // Talus/scree debris around the base (anchors pillar organically into the cavern floor)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq >= 4 && distSq <= 9 && random.nextFloat() < 0.45F) {
                    BlockPos debrisPos = new BlockPos(floorPos.getX() + dx, floorY + 1, floorPos.getZ() + dz);
                    if (level.getBlockState(debrisPos).isAir() && !level.getBlockState(debrisPos.below()).isAir()) {
                        BlockState debrisState = random.nextFloat() < 0.5F ? Blocks.SANDSTONE.defaultBlockState() : ModBlocks.LIMESTONE.defaultBlockState();
                        level.setBlock(debrisPos, debrisState, 2);
                    }
                }
            }
        }

        return true;
    }
}
