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

        // 4. Sabana (Naranjas - excluida de planicies comunes para evitar saturación)
        Predicate<BiomeSelectionContext> savannaBiomes = BiomeSelectors.tag(BiomeTags.IS_SAVANNA);
        BiomeModifications.addFeature(savannaBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_ORANGE);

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

        RpgPerfection.LOGGER.info("CropGeneration inicializado con distribución temática y biomas exclusivos.");
    }
}
