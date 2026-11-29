package com.rpg.worldgen;

import com.rpg.RpgPerfection;
import com.rpg.caves.worldgen.DesertCaveGeneration;
import com.rpg.caves.worldgen.IceCaveGeneration;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.function.Predicate;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;

public class PlatinumOreGeneration {
    public static final ResourceKey<PlacedFeature> ORE_PLATINUM_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ore_platinum")
    );
    public static final ResourceKey<PlacedFeature> ORE_CALCITE_PLATINUM_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ore_calcite_platinum")
    );

    public static void init() {
        Predicate<BiomeSelectionContext> overworldBiomes = context ->
            BiomeSelectors.tag(BiomeTags.IS_OVERWORLD).test(context)
            && !context.getBiomeKey().equals(DesertCaveGeneration.DESERT_CAVE_BIOME)
            && !context.getBiomeKey().equals(IceCaveGeneration.ICE_CAVE_BIOME);

        BiomeModifications.addFeature(overworldBiomes, GenerationStep.Decoration.UNDERGROUND_ORES, ORE_PLATINUM_PLACED_KEY);
        BiomeModifications.addFeature(overworldBiomes, GenerationStep.Decoration.UNDERGROUND_ORES, ORE_CALCITE_PLATINUM_PLACED_KEY);
        RpgPerfection.LOGGER.info("PlatinumOreGeneration inicializado.");
    }
}