package com.rpg.worldgen;

import com.rpg.RpgPerfection;
import com.rpg.caves.worldgen.DesertCaveGeneration;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class RubyOreGeneration {

    public static final ResourceKey<PlacedFeature> ORE_RUBY_DESERT_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ore_ruby_desert")
    );

    public static final ResourceKey<PlacedFeature> ORE_QUARTZ_DESERT_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ore_quartz_desert")
    );

    public static void init() {
        // Exclusivo de Desert Caves: mineral único y raro equivalente a la esmeralda en montañas
        BiomeModifications.addFeature(
            BiomeSelectors.includeByKey(DesertCaveGeneration.DESERT_CAVE_BIOME),
            GenerationStep.Decoration.UNDERGROUND_ORES,
            ORE_RUBY_DESERT_PLACED_KEY
        );

        // Exclusivo de Desert Caves: cuarzo de caliza con abundancia equivalente al nether quartz vanilla
        BiomeModifications.addFeature(
            BiomeSelectors.includeByKey(DesertCaveGeneration.DESERT_CAVE_BIOME),
            GenerationStep.Decoration.UNDERGROUND_ORES,
            ORE_QUARTZ_DESERT_PLACED_KEY
        );

        RpgPerfection.LOGGER.info("RubyOreGeneration inicializado: Rubí (raro) y Cuarzo (abundante) configurados para Desert Caves.");
    }
}
