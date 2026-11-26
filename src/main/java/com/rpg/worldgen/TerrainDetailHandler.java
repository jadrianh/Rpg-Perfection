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

/**
 * Handler desacoplado para la inyeccion de micro-detalles de terreno,
 * hitos marinos (arcos y espirales) y troncos caidos en biomas del Overworld.
 */
public class TerrainDetailHandler {

    // Hitos Marinos y Costeros
    public static final ResourceKey<PlacedFeature> OCEAN_ARCH_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ocean_arch")
    );

    public static final ResourceKey<PlacedFeature> OCEAN_SPIRES_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ocean_spires")
    );

    // Troncos Caidos (Fallen Trees con setas y enredaderas)
    public static final ResourceKey<PlacedFeature> FALLEN_LOG_OAK_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "fallen_log_oak")
    );

    public static final ResourceKey<PlacedFeature> FALLEN_LOG_BIRCH_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "fallen_log_birch")
    );

    public static final ResourceKey<PlacedFeature> FALLEN_LOG_SPRUCE_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "fallen_log_spruce")
    );

    public static final ResourceKey<PlacedFeature> FALLEN_LOG_JUNGLE_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "fallen_log_jungle")
    );

    // Geologia de Superficie
    public static final ResourceKey<PlacedFeature> STONE_CLIFF_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "stone_cliff")
    );

    public static final ResourceKey<PlacedFeature> FOREST_ROCK_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "forest_rock")
    );

    public static final ResourceKey<PlacedFeature> HILL_ROCK_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "hill_rock")
    );

    public static final ResourceKey<PlacedFeature> SURFACE_ANDESITE_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "surface_andesite")
    );

    public static final ResourceKey<PlacedFeature> ICE_BLOBS_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ice_blobs")
    );

    // Detalles Paisajisticos de Flora, Suelo y Cultivos Silvestres
    public static final ResourceKey<PlacedFeature> PATCH_MELON_SAVANNA_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "patch_melon_savanna")
    );

    public static final ResourceKey<PlacedFeature> PATCH_PUMPKIN_SUNFLOWER_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "patch_pumpkin_sunflower")
    );

    public static final ResourceKey<PlacedFeature> PATCH_COARSE_DIRT_EROSION_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "patch_coarse_dirt_erosion")
    );

    public static final ResourceKey<PlacedFeature> FOREST_FERN_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "forest_fern")
    );

    public static final ResourceKey<PlacedFeature> PATCH_DRY_GRASS_BEACH_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "patch_dry_grass_beach")
    );

    // Arboles y Variacion Arborea
    public static final ResourceKey<PlacedFeature> SUPER_BIRCH_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "super_birch")
    );

    public static final ResourceKey<PlacedFeature> TREES_FOREST_EXTRA_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "trees_forest_extra")
    );

    public static final ResourceKey<PlacedFeature> TREES_TAIGA_DENSITY_KEY = ResourceKey.create(
        Registries.PLACED_FEATURE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "trees_taiga_density")
    );

    public static final ResourceKey<net.minecraft.world.level.biome.Biome> MANTLED_FOREST_KEY = ResourceKey.create(
        Registries.BIOME,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "mantled_forest")
    );

    public static void init() {
        // 1. Hitos Marinos (Arcos y Agujas de piedra en oceanos)
        Predicate<BiomeSelectionContext> oceanBiomes = BiomeSelectors.tag(BiomeTags.IS_OCEAN);

        BiomeModifications.addFeature(
            oceanBiomes,
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            OCEAN_ARCH_KEY
        );

        BiomeModifications.addFeature(
            oceanBiomes,
            GenerationStep.Decoration.SURFACE_STRUCTURES,
            OCEAN_SPIRES_KEY
        );

        // 2. Troncos Caidos por tipo de bosque
        // Roble (Bosques templados, bosque oscuro, pantano)
        Predicate<BiomeSelectionContext> oakForestBiomes = BiomeSelectors.includeByKey(
            Biomes.FOREST, Biomes.FLOWER_FOREST, Biomes.DARK_FOREST, Biomes.SWAMP, Biomes.MANGROVE_SWAMP
        );
        BiomeModifications.addFeature(
            oakForestBiomes,
            GenerationStep.Decoration.VEGETAL_DECORATION,
            FALLEN_LOG_OAK_KEY
        );

        // Abedul
        Predicate<BiomeSelectionContext> birchBiomes = BiomeSelectors.includeByKey(
            Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST
        );
        BiomeModifications.addFeature(
            birchBiomes,
            GenerationStep.Decoration.VEGETAL_DECORATION,
            FALLEN_LOG_BIRCH_KEY
        );

        // Abeto / Taiga
        Predicate<BiomeSelectionContext> taigaBiomes = BiomeSelectors.tag(BiomeTags.IS_TAIGA);
        BiomeModifications.addFeature(
            taigaBiomes,
            GenerationStep.Decoration.VEGETAL_DECORATION,
            FALLEN_LOG_SPRUCE_KEY
        );

        // Jungla
        Predicate<BiomeSelectionContext> jungleBiomes = BiomeSelectors.tag(BiomeTags.IS_JUNGLE);
        BiomeModifications.addFeature(
            jungleBiomes,
            GenerationStep.Decoration.VEGETAL_DECORATION,
            FALLEN_LOG_JUNGLE_KEY
        );

        // 3. Geologia: Acantilados rocosos y piedras musgosas
        Predicate<BiomeSelectionContext> slopeBiomes = BiomeSelectors.tag(BiomeTags.IS_HILL)
            .or(BiomeSelectors.tag(BiomeTags.IS_MOUNTAIN))
            .or(BiomeSelectors.tag(BiomeTags.IS_FOREST))
            .or(BiomeSelectors.includeByKey(MANTLED_FOREST_KEY));

        BiomeModifications.addFeature(
            slopeBiomes,
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            STONE_CLIFF_KEY
        );

        Predicate<BiomeSelectionContext> rockBiomes = BiomeSelectors.tag(BiomeTags.IS_FOREST)
            .or(BiomeSelectors.tag(BiomeTags.IS_TAIGA))
            .or(BiomeSelectors.includeByKey(MANTLED_FOREST_KEY));

        BiomeModifications.addFeature(
            rockBiomes,
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            FOREST_ROCK_KEY
        );

        // 4. Geologia adicional: Cantos rodados en colinas, andesita costera y bloques de hielo
        Predicate<BiomeSelectionContext> hillBiomes = BiomeSelectors.includeByKey(
            Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.WINDSWEPT_FOREST
        );
        BiomeModifications.addFeature(
            hillBiomes,
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            HILL_ROCK_KEY
        );

        Predicate<BiomeSelectionContext> stonyShoreBiomes = BiomeSelectors.includeByKey(
            Biomes.STONY_SHORE, Biomes.STONY_PEAKS
        );
        BiomeModifications.addFeature(
            stonyShoreBiomes,
            GenerationStep.Decoration.RAW_GENERATION,
            SURFACE_ANDESITE_KEY
        );

        Predicate<BiomeSelectionContext> coldCoastBiomes = BiomeSelectors.includeByKey(
            Biomes.SNOWY_BEACH, Biomes.FROZEN_PEAKS, Biomes.JAGGED_PEAKS, Biomes.DEEP_FROZEN_OCEAN
        );
        BiomeModifications.addFeature(
            coldCoastBiomes,
            GenerationStep.Decoration.UNDERGROUND_ORES,
            ICE_BLOBS_KEY
        );

        // 5. Detalles Paisajisticos: Flora, Suelos y Cultivos Silvestres
        // Melones silvestres con barro compactado en la sabana
        Predicate<BiomeSelectionContext> savannaBiomes = BiomeSelectors.tag(BiomeTags.IS_SAVANNA);
        BiomeModifications.addFeature(
            savannaBiomes,
            GenerationStep.Decoration.VEGETAL_DECORATION,
            PATCH_MELON_SAVANNA_KEY
        );

        // Calabazas silvestres en praderas de girasoles
        BiomeModifications.addFeature(
            BiomeSelectors.includeByKey(Biomes.SUNFLOWER_PLAINS),
            GenerationStep.Decoration.VEGETAL_DECORATION,
            PATCH_PUMPKIN_SUNFLOWER_KEY
        );

        // Parches de tierra esteril en laderas erosionadas
        Predicate<BiomeSelectionContext> erosionBiomes = BiomeSelectors.includeByKey(
            Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.TAIGA, Biomes.SPARSE_JUNGLE, Biomes.SUNFLOWER_PLAINS
        );
        BiomeModifications.addFeature(
            erosionBiomes,
            GenerationStep.Decoration.LOCAL_MODIFICATIONS,
            PATCH_COARSE_DIRT_EROSION_KEY
        );

        // Helechos de sotobosque bajo hojas
        Predicate<BiomeSelectionContext> fernBiomes = BiomeSelectors.includeByKey(
            Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.DARK_FOREST, Biomes.FLOWER_FOREST
        );
        BiomeModifications.addFeature(
            fernBiomes,
            GenerationStep.Decoration.VEGETAL_DECORATION,
            FOREST_FERN_KEY
        );

        // Pasto seco en playas
        BiomeModifications.addFeature(
            BiomeSelectors.tag(BiomeTags.IS_BEACH),
            GenerationStep.Decoration.VEGETAL_DECORATION,
            PATCH_DRY_GRASS_BEACH_KEY
        );

        // 6. Arboles y Variacion Arborea
        // Super Birch (abedules altos con ramas decorativas y setas de repisa)
        Predicate<BiomeSelectionContext> superBirchBiomes = BiomeSelectors.includeByKey(
            Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.MEADOW
        );
        BiomeModifications.addFeature(
            superBirchBiomes,
            GenerationStep.Decoration.VEGETAL_DECORATION,
            SUPER_BIRCH_KEY
        );

        // Bosques mas densos con hojarasca
        BiomeModifications.addFeature(
            BiomeSelectors.includeByKey(Biomes.FOREST, Biomes.FLOWER_FOREST),
            GenerationStep.Decoration.VEGETAL_DECORATION,
            TREES_FOREST_EXTRA_KEY
        );

        // Densidad y variacion en taigas
        BiomeModifications.addFeature(
            taigaBiomes,
            GenerationStep.Decoration.VEGETAL_DECORATION,
            TREES_TAIGA_DENSITY_KEY
        );

        RpgPerfection.LOGGER.info("TerrainDetailHandler inicializado: Lote completo de detalles paisajisticos, arboles y rocas registrado.");
    }
}
