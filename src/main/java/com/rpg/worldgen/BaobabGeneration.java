package com.rpg.worldgen;

import com.rpg.RpgPerfection;
import com.rpg.registry.ModFeatures;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.levelgen.GenerationStep;

import java.util.function.Predicate;

public class BaobabGeneration {

    public static void init() {
        Predicate<BiomeSelectionContext> savannaBiomes = BiomeSelectors.tag(BiomeTags.IS_SAVANNA);
        BiomeModifications.addFeature(
            savannaBiomes,
            GenerationStep.Decoration.VEGETAL_DECORATION,
            ModFeatures.BAOBAB_TREE_PLACED_KEY
        );

        RpgPerfection.LOGGER.info("BaobabGeneration inicializado: Baobab tree configurado para biomas de Sabana.");
    }
}
