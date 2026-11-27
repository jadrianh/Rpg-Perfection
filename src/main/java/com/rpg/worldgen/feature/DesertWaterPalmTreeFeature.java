package com.rpg.worldgen.feature;

import com.mojang.serialization.MapCodec;
import com.rpg.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

public class DesertWaterPalmTreeFeature implements Feature {

    public static final DesertWaterPalmTreeFeature INSTANCE = new DesertWaterPalmTreeFeature();
    public static final MapCodec<DesertWaterPalmTreeFeature> CODEC = MapCodec.unit(() -> INSTANCE);

    @Override
    public MapCodec<? extends Feature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        // En desiertos, las palmeras solo se generan cerca de agua (ríos, lagos, orillas cálidas o arena húmeda)
        if (!isNearWater(level, origin, 7)) {
            return false;
        }

        // Si el punto cae dentro de un río, confirmar que dicho río atraviesa biomas desérticos/cálidos
        if (level.getBiome(origin).is(Biomes.RIVER) && !isNearDesertBiome(level, origin, 16)) {
            return false;
        }

        return PalmTreeFeature.INSTANCE.place(level, generator, random, origin);
    }

    /**
     * Comprueba si existe agua o arena húmeda dentro de un radio horizontal dado
     * y un rango vertical moderado (-2 a +2).
     */
    public static boolean isNearWater(WorldGenLevel level, BlockPos origin, int radius) {
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();
        int rSq = radius * radius;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz <= rSq) {
                    for (int dy = -2; dy <= 2; dy++) {
                        mpos.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                        if (level.getFluidState(mpos).is(FluidTags.WATER) || level.getBlockState(mpos).is(ModBlocks.WET_SAND)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Comprueba si el entorno inmediato contiene biomas de desierto o badlands.
     */
    public static boolean isNearDesertBiome(WorldGenLevel level, BlockPos origin, int radius) {
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx += 4) {
            for (int dz = -radius; dz <= radius; dz += 4) {
                mpos.set(origin.getX() + dx, origin.getY(), origin.getZ() + dz);
                if (level.getBiome(mpos).is(Biomes.DESERT) || level.getBiome(mpos).is(BiomeTags.IS_BADLANDS)) {
                    return true;
                }
            }
        }
        return false;
    }
}
