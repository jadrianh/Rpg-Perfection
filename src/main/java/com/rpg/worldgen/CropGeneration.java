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

        // 9. Lino Silvestre (Overworld templado, planicies y bosques)
        Predicate<BiomeSelectionContext> overworldWildFlax = BiomeSelectors.tag(BiomeTags.IS_OVERWORLD);
        BiomeModifications.addFeature(overworldWildFlax, GenerationStep.Decoration.VEGETAL_DECORATION, WILD_FLAX);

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

        RpgPerfection.LOGGER.info("CropGeneration inicializado con distribución temática y biomas exclusivos.");
    }
}
