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

    public static final ResourceKey<net.minecraft.world.level.biome.Biome> OASIS_KEY = ResourceKey.create(
        Registries.BIOME,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "oasis")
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

        // 2. Desiertos, ríos y oasis (únicamente cerca de masas de agua / ríos / orillas cálidas).
        // Todos los biomas que comparten este feature deben recibirlo por BiomeModifications:
        // Fabric ordena las inyecciones por id alfabético, y escribirlo a mano en el JSON de un
        // bioma crea un orden inverso respecto a los demás (Feature order cycle).
        Predicate<BiomeSelectionContext> desertWaterBiomes = BiomeSelectors.includeByKey(
            Biomes.DESERT,
            Biomes.RIVER,
            OASIS_KEY
        );

        BiomeModifications.addFeature(
            desertWaterBiomes,
            GenerationStep.Decoration.VEGETAL_DECORATION,
            PALM_DESERT_PLACED_KEY
        );

        RpgPerfection.LOGGER.info("PalmTreeGeneration inicializado: Palmeras configuradas para playas y orillas de agua en desiertos.");
    }
}
