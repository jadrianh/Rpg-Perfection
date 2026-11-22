package com.rpg.mixin;

import com.mojang.datafixers.util.Pair;
import com.rpg.caves.worldgen.IceCaveGeneration;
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

    @Shadow @Final private Climate.Parameter FULL_RANGE;
    @Shadow @Final private Climate.Parameter FROZEN_RANGE;
    @Shadow @Final private Climate.Parameter[] temperatures;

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

        // Franja caliente (0.55 a 1.00: desierto, badlands) -> Desert Cave
        this.addUndergroundBiome(
            consumer,
            this.temperatures[4],
            nonLushHumidity,
            nonDripstoneContinentalness,
            this.FULL_RANGE,
            this.FULL_RANGE,
            0.0f,
            com.rpg.caves.worldgen.DesertCaveGeneration.DESERT_CAVE_BIOME
        );
    }
}
