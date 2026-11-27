package com.rpg.caves.worldgen;

import com.mojang.serialization.MapCodec;
import com.rpg.RpgPerfection;
import com.rpg.caves.worldgen.feature.DesertCaveCeilingFeature;
import com.rpg.caves.worldgen.feature.DesertCaveFloraFeature;
import com.rpg.caves.worldgen.feature.DesertCavePillarFeature;
import com.rpg.caves.worldgen.feature.DesertDuneFeature;
import com.rpg.caves.worldgen.feature.DesertOasisFeature;
import com.rpg.caves.worldgen.feature.FallingSandCascadeFeature;
import com.rpg.caves.worldgen.feature.QuicksandTrapFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class DesertCaveGeneration {

    public static final ResourceKey<Biome> DESERT_CAVE_BIOME = ResourceKey.create(
        Registries.BIOME,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_cave")
    );

    // Feature types registered in BuiltInRegistries.FEATURE_TYPE
    public static final MapCodec<DesertOasisFeature> OASIS_FEATURE_TYPE = Registry.register(
        BuiltInRegistries.FEATURE_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_cave_oasis"),
        DesertOasisFeature.CODEC
    );

    public static final MapCodec<QuicksandTrapFeature> QUICKSAND_TRAP_FEATURE_TYPE = Registry.register(
        BuiltInRegistries.FEATURE_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_cave_quicksand_trap"),
        QuicksandTrapFeature.CODEC
    );

    public static final MapCodec<FallingSandCascadeFeature> FALLING_SAND_FEATURE_TYPE = Registry.register(
        BuiltInRegistries.FEATURE_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_cave_falling_sand"),
        FallingSandCascadeFeature.CODEC
    );

    public static final MapCodec<DesertCaveFloraFeature> FLORA_FEATURE_TYPE = Registry.register(
        BuiltInRegistries.FEATURE_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_cave_flora"),
        DesertCaveFloraFeature.CODEC
    );

    public static final MapCodec<DesertCavePillarFeature> PILLAR_FEATURE_TYPE = Registry.register(
        BuiltInRegistries.FEATURE_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_cave_pillar"),
        DesertCavePillarFeature.CODEC
    );

    public static final MapCodec<DesertCaveCeilingFeature> CEILING_FEATURE_TYPE = Registry.register(
        BuiltInRegistries.FEATURE_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_cave_ceiling"),
        DesertCaveCeilingFeature.CODEC
    );

    public static final MapCodec<DesertDuneFeature> DUNE_FEATURE_TYPE = Registry.register(
        BuiltInRegistries.FEATURE_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_cave_dunes"),
        DesertDuneFeature.CODEC
    );

    // Placed Feature Keys for Desert Cave
    public static final ResourceKey<PlacedFeature> OASIS_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_cave_oasis")
    );

    public static final ResourceKey<PlacedFeature> QUICKSAND_TRAP_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_cave_quicksand_trap")
    );

    public static final ResourceKey<PlacedFeature> FALLING_SAND_CASCADE_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_cave_falling_sand")
    );

    public static final ResourceKey<PlacedFeature> FLORA_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_cave_flora")
    );

    public static final ResourceKey<PlacedFeature> PILLAR_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_cave_pillar")
    );

    public static final ResourceKey<PlacedFeature> CEILING_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_cave_ceiling")
    );

    public static final ResourceKey<PlacedFeature> DUNE_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_cave_dunes")
    );

    public static final ResourceKey<PlacedFeature> PALM_TREE_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_cave_palm_tree")
    );

    public static void init() {
        RpgPerfection.LOGGER.info("DesertCaveGeneration inicializado: Bioma y caracteristicas avanzadas de Desert Cave registradas.");
    }
}
