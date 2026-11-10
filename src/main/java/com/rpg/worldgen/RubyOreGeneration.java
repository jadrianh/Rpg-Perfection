package com.rpg.worldgen;

import com.rpg.RpgPerfection;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class RubyOreGeneration {

    public static final ResourceKey<PlacedFeature> ORE_RUBY_DESERT_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ore_ruby_desert")
    );

    public static final ResourceKey<PlacedFeature> ORE_RUBY_SAVANNA_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ore_ruby_savanna")
    );

    public static void init() {
        // Desiertos: Capas de superficie y cavernas con arenisca
        BiomeModifications.addFeature(
            BiomeSelectors.includeByKey(Biomes.DESERT),
            GenerationStep.Decoration.UNDERGROUND_ORES,
            ORE_RUBY_DESERT_PLACED_KEY
        );

        // Sabanas: Capa deepslate muy rara de encontrar
        BiomeModifications.addFeature(
            BiomeSelectors.tag(BiomeTags.IS_SAVANNA),
            GenerationStep.Decoration.UNDERGROUND_ORES,
            ORE_RUBY_SAVANNA_PLACED_KEY
        );

        RpgPerfection.LOGGER.info("RubyOreGeneration inicializado: Ores de rubí configurados para Desiertos y Sabanas.");
    }
}
