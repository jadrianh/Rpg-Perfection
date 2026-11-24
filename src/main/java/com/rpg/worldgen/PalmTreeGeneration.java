package com.rpg.worldgen;

import com.rpg.RpgPerfection;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.function.Predicate;

public class PalmTreeGeneration {

    public static final ResourceKey<PlacedFeature> PALM_BEACH_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "palm_tree_beach")
    );

    public static final ResourceKey<PlacedFeature> PALM_DESERT_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "palm_tree_desert")
    );

    public static void init() {
        // 1. Playas cálidas y templadas (excluyendo playas nevadas)
        Predicate<BiomeSelectionContext> beachBiomes = BiomeSelectors.tag(BiomeTags.IS_BEACH)
            .or(BiomeSelectors.includeByKey(Biomes.BEACH))
            .and(context -> !BiomeSelectors.includeByKey(Biomes.SNOWY_BEACH).test(context));

        BiomeModifications.addFeature(
            beachBiomes,
            GenerationStep.Decoration.VEGETAL_DECORATION,
            PALM_BEACH_PLACED_KEY
        );

        // 2. Desiertos y ríos desérticos (únicamente cerca de masas de agua / ríos / orillas cálidas)
        Predicate<BiomeSelectionContext> desertWaterBiomes = BiomeSelectors.includeByKey(Biomes.DESERT, Biomes.RIVER);

        BiomeModifications.addFeature(
            desertWaterBiomes,
            GenerationStep.Decoration.VEGETAL_DECORATION,
            PALM_DESERT_PLACED_KEY
        );

        RpgPerfection.LOGGER.info("PalmTreeGeneration inicializado: Palmeras configuradas para playas y orillas de agua en desiertos.");
    }
}
