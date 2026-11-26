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

public class CropGeneration {

    public static final ResourceKey<PlacedFeature> PATCH_TOMATO = placedKey("patch_tomato");
    public static final ResourceKey<PlacedFeature> PATCH_ONION = placedKey("patch_onion");
    public static final ResourceKey<PlacedFeature> PATCH_LETTUCE = placedKey("patch_lettuce");
    public static final ResourceKey<PlacedFeature> PATCH_CORN = placedKey("patch_corn");
    public static final ResourceKey<PlacedFeature> PATCH_PINEAPPLE = placedKey("patch_pineapple");
    public static final ResourceKey<PlacedFeature> PATCH_CHILI = placedKey("patch_chili");
    public static final ResourceKey<PlacedFeature> PATCH_BANANA = placedKey("patch_banana");
    public static final ResourceKey<PlacedFeature> PATCH_ORANGE = placedKey("patch_orange");
    public static final ResourceKey<PlacedFeature> PATCH_APPLE_BUSH = placedKey("patch_apple_bush");
    public static final ResourceKey<PlacedFeature> PATCH_EGGPLANT = placedKey("patch_eggplant");
    public static final ResourceKey<PlacedFeature> WILD_FLAX = placedKey("wild_flax");

    // Flores y Plantas Silvestres
    public static final ResourceKey<PlacedFeature> PATCH_BEACH_GRASS = placedKey("patch_beach_grass");
    public static final ResourceKey<PlacedFeature> PATCH_TALL_BEACH_GRASS = placedKey("patch_tall_beach_grass");
    public static final ResourceKey<PlacedFeature> PATCH_DRY_GRASS = placedKey("patch_dry_grass");
    public static final ResourceKey<PlacedFeature> PATCH_TALL_DRY_GRASS = placedKey("patch_tall_dry_grass");
    public static final ResourceKey<PlacedFeature> PATCH_DRY_BUSH = placedKey("patch_dry_bush");
    public static final ResourceKey<PlacedFeature> PATCH_TALL_DRY_BUSH = placedKey("patch_tall_dry_bush");
    public static final ResourceKey<PlacedFeature> PATCH_ORANGE_MYCENA = placedKey("patch_orange_mycena");
    public static final ResourceKey<PlacedFeature> PATCH_TALL_ORANGE_MYCENA = placedKey("patch_tall_orange_mycena");
    public static final ResourceKey<PlacedFeature> PATCH_CATTAIL = placedKey("patch_cattail");
    public static final ResourceKey<PlacedFeature> PATCH_WATER_LILIES = placedKey("patch_water_lilies");
    public static final ResourceKey<PlacedFeature> LAKE_LAVA_VEGETATION = placedKey("lake_lava_vegetation");

    public static final ResourceKey<net.minecraft.world.level.biome.Biome> MANTLED_FOREST_KEY = ResourceKey.create(
        Registries.BIOME,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "mantled_forest")
    );

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, name));
    }

    public static void init() {
        // 1. Pantano (Exclusivo Cebolla)
        Predicate<BiomeSelectionContext> swampBiomes = BiomeSelectors.includeByKey(
            Biomes.SWAMP,
            Biomes.MANGROVE_SWAMP
        );
        BiomeModifications.addFeature(swampBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_ONION);

        // 2. Taiga (Exclusivo Berenjena)
        Predicate<BiomeSelectionContext> taigaBiomes = BiomeSelectors.tag(BiomeTags.IS_TAIGA);
        BiomeModifications.addFeature(taigaBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_EGGPLANT);

        // 3. Birch Forest (Exclusivo Lechuga)
        Predicate<BiomeSelectionContext> birchForestBiomes = BiomeSelectors.includeByKey(
            Biomes.BIRCH_FOREST,
            Biomes.OLD_GROWTH_BIRCH_FOREST
        );
        BiomeModifications.addFeature(birchForestBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_LETTUCE);

        // 4. Sabana (Naranjas - excluida de planicies comunes para evitar saturación, y vegetación árida)
        Predicate<BiomeSelectionContext> savannaBiomes = BiomeSelectors.tag(BiomeTags.IS_SAVANNA);
        BiomeModifications.addFeature(savannaBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_ORANGE);
        BiomeModifications.addFeature(savannaBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_DRY_GRASS);
        BiomeModifications.addFeature(savannaBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_TALL_DRY_GRASS);
        BiomeModifications.addFeature(savannaBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_DRY_BUSH);
        BiomeModifications.addFeature(savannaBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_TALL_DRY_BUSH);

        // 5. Planicies y Bosques templados (Tomate)
        Predicate<BiomeSelectionContext> plainsAndTemperateForests = BiomeSelectors.includeByKey(
            Biomes.PLAINS,
            Biomes.SUNFLOWER_PLAINS,
            Biomes.MEADOW,
            Biomes.FOREST,
            Biomes.FLOWER_FOREST,
            Biomes.DARK_FOREST
        );
        BiomeModifications.addFeature(plainsAndTemperateForests, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_TOMATO);

        // 5b. Bosques y planicies templadas (Manzano Silvestre)
        Predicate<BiomeSelectionContext> appleBushBiomes = BiomeSelectors.includeByKey(
            Biomes.FOREST,
            Biomes.FLOWER_FOREST,
            Biomes.BIRCH_FOREST,
            Biomes.OLD_GROWTH_BIRCH_FOREST,
            Biomes.PLAINS,
            Biomes.SUNFLOWER_PLAINS,
            Biomes.MEADOW,
            MANTLED_FOREST_KEY
        );
        BiomeModifications.addFeature(appleBushBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_APPLE_BUSH);

        // 6. Planicies abiertas (Maíz)
        Predicate<BiomeSelectionContext> openPlains = BiomeSelectors.includeByKey(
            Biomes.PLAINS,
            Biomes.SUNFLOWER_PLAINS,
            Biomes.MEADOW
        );
        BiomeModifications.addFeature(openPlains, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_CORN);

        // 7. Junglas (Banana y Piña)
        Predicate<BiomeSelectionContext> jungleBiomes = BiomeSelectors.tag(BiomeTags.IS_JUNGLE);
        BiomeModifications.addFeature(jungleBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_BANANA);
        BiomeModifications.addFeature(jungleBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_PINEAPPLE);

        // 8. Sabanas y Tierras Cálidas (Chile)
        Predicate<BiomeSelectionContext> warmAndArid = BiomeSelectors.tag(BiomeTags.IS_SAVANNA)
            .or(BiomeSelectors.includeByKey(Biomes.BADLANDS, Biomes.ERODED_BADLANDS, Biomes.WOODED_BADLANDS));
        BiomeModifications.addFeature(warmAndArid, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_CHILI);

        // 9. Lino Silvestre (Overworld templado: excluyendo dappled forests, dark oak forest, pale garden, sabana y desiertos)
        Predicate<BiomeSelectionContext> wildFlaxBiomes = context -> {
            if (!BiomeSelectors.tag(BiomeTags.IS_OVERWORLD).test(context)) {
                return false;
            }
            String path = context.getBiomeKey().identifier().getPath();

            // Excluir Dappled Forests
            if (path.contains("dappled")) {
                return false;
            }
            // Excluir Dark Oak Forest (Dark Forest)
            if (BiomeSelectors.includeByKey(Biomes.DARK_FOREST).test(context) || path.contains("dark_forest")) {
                return false;
            }
            // Excluir Pale Garden
            if (BiomeSelectors.includeByKey(Biomes.PALE_GARDEN).test(context) || path.contains("pale_garden")) {
                return false;
            }
            // Excluir Sabanas y variantes
            if (BiomeSelectors.tag(BiomeTags.IS_SAVANNA).test(context) || path.contains("savanna")) {
                return false;
            }
            // Excluir Desiertos y variantes (desiertos, badlands)
            if (BiomeSelectors.includeByKey(Biomes.DESERT).test(context) || BiomeSelectors.tag(BiomeTags.IS_BADLANDS).test(context)
                || path.contains("desert") || path.contains("badlands")) {
                return false;
            }
            // Excluir Océanos y aguas profundas
            if (BiomeSelectors.tag(BiomeTags.IS_OCEAN).test(context) || BiomeSelectors.tag(BiomeTags.IS_DEEP_OCEAN).test(context) || path.contains("ocean")) {
                return false;
            }
            // Excluir Cuevas
            if (BiomeSelectors.includeByKey(Biomes.LUSH_CAVES, Biomes.DRIPSTONE_CAVES, Biomes.DEEP_DARK).test(context) || path.contains("caves") || path.contains("deep_dark")) {
                return false;
            }
            return true;
        };
        BiomeModifications.addFeature(wildFlaxBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, WILD_FLAX);

        // 10. Playas (Beach Grass y Tall Beach Grass - exclusivo en arena o pasto costero)
        Predicate<BiomeSelectionContext> beachBiomes = BiomeSelectors.tag(BiomeTags.IS_BEACH)
            .or(BiomeSelectors.includeByKey(Biomes.BEACH, Biomes.SNOWY_BEACH));
        BiomeModifications.addFeature(beachBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_BEACH_GRASS);
        BiomeModifications.addFeature(beachBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_TALL_BEACH_GRASS);

        // 11. Bosques oscuros, taigas añosas y campos de hongos (Orange Mycena y Tall Orange Mycena)
        Predicate<BiomeSelectionContext> mycenaBiomes = BiomeSelectors.includeByKey(
            Biomes.DARK_FOREST,
            Biomes.OLD_GROWTH_PINE_TAIGA,
            Biomes.OLD_GROWTH_SPRUCE_TAIGA,
            Biomes.MUSHROOM_FIELDS
        );
        BiomeModifications.addFeature(mycenaBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_ORANGE_MYCENA);
        BiomeModifications.addFeature(mycenaBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_TALL_ORANGE_MYCENA);

        // 12. Humedales y Ríos (Cattail)
        Predicate<BiomeSelectionContext> wetlandsBiomes = BiomeSelectors.includeByKey(
            Biomes.SWAMP,
            Biomes.MANGROVE_SWAMP,
            Biomes.RIVER
        );
        BiomeModifications.addFeature(wetlandsBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_CATTAIL);

        // 13. Pantanos, manglares y cuevas frondosas (Nenúfares y Lotos)
        Predicate<BiomeSelectionContext> waterLilyBiomes = BiomeSelectors.includeByKey(
            Biomes.SWAMP,
            Biomes.MANGROVE_SWAMP,
            Biomes.LUSH_CAVES
        );
        BiomeModifications.addFeature(waterLilyBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WATER_LILIES);

        // 13b. Mantled Forest: los features compartidos con otros biomas se inyectan siempre
        // mediante BiomeModifications (nunca como lista directa en el JSON del bioma).
        // Fabric ordena las modificaciones por el id del placed_feature (alfabéticamente), de modo
        // que inyectarlos aquí garantiza el mismo orden relativo que en old_growth_birch_forest
        // y evita el ciclo de FeatureSorter entre ambos biomas.
        BiomeModifications.addFeature(
            BiomeSelectors.includeByKey(MANTLED_FOREST_KEY),
            GenerationStep.Decoration.VEGETAL_DECORATION,
            TerrainDetailHandler.FALLEN_LOG_SPRUCE_KEY
        );
        BiomeModifications.addFeature(
            BiomeSelectors.includeByKey(MANTLED_FOREST_KEY),
            GenerationStep.Decoration.VEGETAL_DECORATION,
            TerrainDetailHandler.FALLEN_LOG_OAK_KEY
        );

        // 14. Vegetación en orillas de lagos de lava (Overworld, excluyendo océanos)
        Predicate<BiomeSelectionContext> lavaLakeBiomes = BiomeSelectors.tag(BiomeTags.IS_OVERWORLD)
            .and(context -> !BiomeSelectors.tag(BiomeTags.IS_OCEAN).test(context))
            .and(context -> !BiomeSelectors.tag(BiomeTags.IS_DEEP_OCEAN).test(context));
        BiomeModifications.addFeature(lavaLakeBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, LAKE_LAVA_VEGETATION);

        RpgPerfection.LOGGER.info("CropGeneration inicializado con distribución temática y biomas exclusivos.");
    }
}
