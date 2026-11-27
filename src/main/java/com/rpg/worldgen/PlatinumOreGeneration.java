package com.rpg.worldgen;

import com.rpg.RpgPerfection;
import com.rpg.caves.worldgen.IceCaveGeneration;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class PlatinumOreGeneration {

    public static final ResourceKey<PlacedFeature> ORE_PLATINUM_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ore_platinum")
    );

    public static final ResourceKey<PlacedFeature> ORE_PLATINUM_CALCITE_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ore_platinum_calcite")
    );

    public static void init() {
        // Exclusivo de Ice Caves: menas de platino en piedra/pizarra profunda y en bandas de calcita
        BiomeModifications.addFeature(
            BiomeSelectors.includeByKey(IceCaveGeneration.ICE_CAVE_BIOME),
            GenerationStep.Decoration.UNDERGROUND_ORES,
            ORE_PLATINUM_PLACED_KEY
        );

        BiomeModifications.addFeature(
            BiomeSelectors.includeByKey(IceCaveGeneration.ICE_CAVE_BIOME),
            GenerationStep.Decoration.UNDERGROUND_ORES,
            ORE_PLATINUM_CALCITE_PLACED_KEY
        );

        RpgPerfection.LOGGER.info("PlatinumOreGeneration inicializado: Menas de platino configuradas exclusivamente para Ice Caves.");
    }
}
