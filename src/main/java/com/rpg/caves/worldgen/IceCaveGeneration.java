package com.rpg.caves.worldgen;

import com.rpg.RpgPerfection;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class IceCaveGeneration {

    public static final ResourceKey<Biome> ICE_CAVE_BIOME = ResourceKey.create(
        Registries.BIOME,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ice_cave")
    );

    // Placed Feature Keys for Ice Cave
    public static final ResourceKey<PlacedFeature> ICICLE_CLUSTER_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "icicle_cluster")
    );

    public static final ResourceKey<PlacedFeature> ICICLE_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "icicle")
    );

    public static final ResourceKey<PlacedFeature> FLOOR_DETAILS_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ice_cave_floor_details")
    );

    public static final ResourceKey<PlacedFeature> FROZEN_CHEST_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ice_cave_frozen_chest")
    );

    public static void init() {
        RpgPerfection.LOGGER.info("IceCaveGeneration inicializado: Caracteristicas y decoraciones de Ice Cave cargadas (aislamiento completo por bioma).");
    }
}
