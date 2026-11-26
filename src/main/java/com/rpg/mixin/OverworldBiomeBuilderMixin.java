package com.rpg.mixin;

import com.mojang.datafixers.util.Pair;
import com.rpg.caves.worldgen.IceCaveGeneration;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(OverworldBiomeBuilder.class)
public abstract class OverworldBiomeBuilderMixin {

    private static final ResourceKey<Biome> BOG_BIOME = ResourceKey.create(
        Registries.BIOME,
        Identifier.fromNamespaceAndPath("rpg-perfection", "bog")
    );
    private static final ResourceKey<Biome> OASIS_BIOME = ResourceKey.create(
        Registries.BIOME,
        Identifier.fromNamespaceAndPath("rpg-perfection", "oasis")
    );
    private static final ResourceKey<Biome> MANTLED_FOREST_BIOME = ResourceKey.create(
        Registries.BIOME,
        Identifier.fromNamespaceAndPath("rpg-perfection", "mantled_forest")
    );

    @Shadow @Final private Climate.Parameter FULL_RANGE;
    @Shadow @Final private Climate.Parameter FROZEN_RANGE;
    @Shadow @Final private Climate.Parameter[] temperatures;
    @Shadow @Final private Climate.Parameter[] humidities;
    @Shadow @Final private Climate.Parameter inlandContinentalness;
    @Shadow @Final private Climate.Parameter midInlandContinentalness;

    @Shadow
    private void addSurfaceBiome(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consumer,
                                 Climate.Parameter temperature,
                                 Climate.Parameter humidity,
                                 Climate.Parameter continentalness,
                                 Climate.Parameter erosion,
                                 Climate.Parameter weirdness,
                                 float offset,
                                 ResourceKey<Biome> biome) {
        throw new AssertionError();
    }

    @Shadow
    private void addUndergroundBiome(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consumer,
                                     Climate.Parameter temperature,
                                     Climate.Parameter humidity,
                                     Climate.Parameter continentalness,
                                     Climate.Parameter erosion,
                                     Climate.Parameter weirdness,
                                     float offset,
                                     ResourceKey<Biome> biome) {
        throw new AssertionError();
    }

    @Inject(method = "addBiomes", at = @At("TAIL"))
    private void rpg$addSurfaceBiomes(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consumer, CallbackInfo ci) {
        // 1. Bog (Turbera): Cuencas/depresiones húmedas en climas fríos/taiga
        this.addSurfaceBiome(
            consumer,
            this.temperatures[1], // Frío (-0.45 a -0.15)
            this.humidities[4],   // Humedad alta (0.3 a 1.0)
            this.inlandContinentalness,
            Climate.Parameter.span(0.55f, 1.0f), // Depresiones de alta erosión
            this.FULL_RANGE,
            0.0f,
            BOG_BIOME
        );

        // 2. Oasis: Valles/depresiones protegidas con manantiales y palmeras dentro del desierto
        this.addSurfaceBiome(
            consumer,
            this.temperatures[4], // Caliente (0.55 a 1.0)
            this.humidities[0],   // Aridez de desierto (-1.0 a -0.35)
            this.inlandContinentalness,
            Climate.Parameter.span(0.1f, 0.55f), // Hondonadas
            Climate.Parameter.span(-0.95f, -0.4f), // Valles protegidos
            0.0f,
            OASIS_BIOME
        );

        // 3. Mantled Forest: Bosque otoñal frío de álamos en colinas y mesetas interiores
        this.addSurfaceBiome(
            consumer,
            this.temperatures[1], // Clima frío (-0.45 a -0.15)
            this.humidities[2],   // Humedad media (-0.1 a 0.1)
            this.midInlandContinentalness,
            Climate.Parameter.span(-0.35f, 0.4f), // Colinas onduladas
            this.FULL_RANGE,
            0.0f,
            MANTLED_FOREST_BIOME
        );
    }

    @Inject(method = "addUndergroundBiomes", at = @At("TAIL"))
    private void rpg$addIceCaveUndergroundBiome(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consumer, CallbackInfo ci) {
        // En Minecraft vanilla:
        // - LUSH_CAVES se define con humedad span(0.7F, 1.0F).
        // - DRIPSTONE_CAVES se define con continentalidad span(0.8F, 1.0F).
        // Para que Lush Caves y Dripstone Caves puedan generarse naturalmente tanto en biomas helados como templados,
        // restringimos las entradas subterráneas de Ice Cave y de apantallamiento para que NO cubran el rango alto de humedad
        // (humedad no-lush: -1.0 a 0.7) ni de continentalidad (continentalidad no-dripstone: -1.0 a 0.8).
        Climate.Parameter nonLushHumidity = Climate.Parameter.span(-1.0f, 0.7f);
        Climate.Parameter nonDripstoneContinentalness = Climate.Parameter.span(-1.0f, 0.8f);

        // 1. Ice Cave: estrictamente en regiones de clima helado (temperatures[0] = -1.0 a -0.45),
        //    dejando humedad alta para Lush Caves y continentalidad alta para Dripstone Caves.
        this.addUndergroundBiome(
            consumer,
            this.FROZEN_RANGE,
            nonLushHumidity,
            nonDripstoneContinentalness,
            this.FULL_RANGE,
            this.FULL_RANGE,
            0.0f,
            IceCaveGeneration.ICE_CAVE_BIOME
        );

        // 2. Apantallamiento para bandas no congeladas para que Ice Cave no se filtre en climas templados o cálidos,
        //    respetando igualmente nonLushHumidity y nonDripstoneContinentalness para no devorar Lush Caves ni Dripstone Caves.
        // Franja fría (-0.45 a -0.15: taiga, bosque ventoso, costa pedregosa)
        this.addUndergroundBiome(
            consumer,
            this.temperatures[1],
            nonLushHumidity,
            nonDripstoneContinentalness,
            this.FULL_RANGE,
            this.FULL_RANGE,
            0.0f,
            Biomes.TAIGA
        );

        // Franja templada (-0.15 a 0.20: llanuras, bosques, praderas, pantanos)
        this.addUndergroundBiome(
            consumer,
            this.temperatures[2],
            nonLushHumidity,
            nonDripstoneContinentalness,
            this.FULL_RANGE,
            this.FULL_RANGE,
            0.0f,
            Biomes.PLAINS
        );

        // Franja cálida (0.20 a 0.55: sabana)
        this.addUndergroundBiome(
            consumer,
            this.temperatures[3],
            nonLushHumidity,
            nonDripstoneContinentalness,
            this.FULL_RANGE,
            this.FULL_RANGE,
            0.0f,
            Biomes.SAVANNA
        );

        // 3. Franja caliente (temperatures[4] = 0.55 a 1.00):
        // En Minecraft vanilla, la franja caliente alberga Biomes.DESERT y las tres variantes de Badlands
        // (Biomes.BADLANDS, Biomes.WOODED_BADLANDS y Biomes.ERODED_BADLANDS).
        // - Badlands se genera exclusivamente en terrenos de baja erosión (erosions[0] y [1]: -1.0 a -0.375)
        //   y en mesetas/picos interiores (continentalidad >= 0.03 y erosión -0.375 a 0.05).
        // - Desert (desierto normal) se genera en terrenos con erosión >= 0.05 (erosions[4..6]: 0.05 a 1.0)
        //   y en terrenos costeros/cercanos a la costa (continentalidad < 0.03 con erosión -0.375 a 0.05).
        //
        // Para asegurar que Desert Cave se genere EXCLUSIVAMENTE debajo de Biomes.DESERT (desierto normal)
        // y NUNCA debajo de Badlands ni sus variantes rojas:

        // A) Apantallamiento subterráneo para Badlands en terrenos de baja erosión (-1.0 a -0.375):
        Climate.Parameter badlandsLowErosion = Climate.Parameter.span(-1.0f, -0.375f);
        this.addUndergroundBiome(
            consumer,
            this.temperatures[4],
            nonLushHumidity,
            nonDripstoneContinentalness,
            badlandsLowErosion,
            this.FULL_RANGE,
            0.0f,
            Biomes.BADLANDS
        );

        // B) Apantallamiento subterráneo para mesetas/picos interiores de Badlands (continentalidad 0.03 a 0.8, erosión -0.375 a 0.05):
        Climate.Parameter badlandsMidErosion = Climate.Parameter.span(-0.375f, 0.05f);
        Climate.Parameter inlandContinentalness = Climate.Parameter.span(0.03f, 0.8f);
        this.addUndergroundBiome(
            consumer,
            this.temperatures[4],
            nonLushHumidity,
            inlandContinentalness,
            badlandsMidErosion,
            this.FULL_RANGE,
            0.0f,
            Biomes.BADLANDS
        );

        // C) Desert Cave en terrenos de desierto normal de alta erosión (erosión 0.05 a 1.0 en cualquier continentalidad no-dripstone):
        Climate.Parameter desertHighErosion = Climate.Parameter.span(0.05f, 1.0f);
        this.addUndergroundBiome(
            consumer,
            this.temperatures[4],
            nonLushHumidity,
            nonDripstoneContinentalness,
            desertHighErosion,
            this.FULL_RANGE,
            0.0f,
            com.rpg.caves.worldgen.DesertCaveGeneration.DESERT_CAVE_BIOME
        );

        // D) Desert Cave en terrenos de desierto normal costeros/cercanos (continentalidad -1.0 a 0.03 con erosión -0.375 a 0.05):
        Climate.Parameter coastalContinentalness = Climate.Parameter.span(-1.0f, 0.03f);
        this.addUndergroundBiome(
            consumer,
            this.temperatures[4],
            nonLushHumidity,
            coastalContinentalness,
            badlandsMidErosion,
            this.FULL_RANGE,
            0.0f,
            com.rpg.caves.worldgen.DesertCaveGeneration.DESERT_CAVE_BIOME
        );
    }
}
