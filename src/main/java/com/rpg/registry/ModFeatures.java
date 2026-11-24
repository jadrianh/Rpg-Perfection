package com.rpg.registry;

import com.mojang.serialization.MapCodec;
import com.rpg.RpgPerfection;
import com.rpg.worldgen.feature.BaobabTreeFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class ModFeatures {

    public static final ResourceKey<Feature> BAOBAB_TREE_KEY = ResourceKey.create(
        Registries.FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "baobab_tree")
    );

    public static final ResourceKey<PlacedFeature> BAOBAB_TREE_PLACED_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "baobab_tree")
    );

    public static final MapCodec<BaobabTreeFeature> BAOBAB_TREE_FEATURE_TYPE = Registry.register(
        BuiltInRegistries.FEATURE_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "baobab_tree"),
        BaobabTreeFeature.CODEC
    );

    public static final ResourceKey<Feature> PALM_TREE_KEY = ResourceKey.create(
        Registries.FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "palm_tree")
    );

    public static final MapCodec<com.rpg.worldgen.feature.PalmTreeFeature> PALM_TREE_FEATURE_TYPE = Registry.register(
        BuiltInRegistries.FEATURE_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "palm_tree"),
        com.rpg.worldgen.feature.PalmTreeFeature.CODEC
    );

    public static final ResourceKey<Feature> DESERT_WATER_PALM_TREE_KEY = ResourceKey.create(
        Registries.FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_water_palm_tree")
    );

    public static final MapCodec<com.rpg.worldgen.feature.DesertWaterPalmTreeFeature> DESERT_WATER_PALM_TREE_FEATURE_TYPE = Registry.register(
        BuiltInRegistries.FEATURE_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_water_palm_tree"),
        com.rpg.worldgen.feature.DesertWaterPalmTreeFeature.CODEC
    );

    public static void init() {
        RpgPerfection.LOGGER.info("ModFeatures inicializado: BaobabTreeFeature, PalmTreeFeature y DesertWaterPalmTreeFeature registrados.");
    }
}
