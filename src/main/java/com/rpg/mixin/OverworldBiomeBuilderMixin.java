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
        // 1. Ice Cave: strictly in frozen climate regions (temperatures[0] = -1.0 to -0.45)
        this.addUndergroundBiome(
            consumer,
            this.FROZEN_RANGE,
            this.FULL_RANGE,
            this.FULL_RANGE,
            this.FULL_RANGE,
            this.FULL_RANGE,
            0.0f,
            IceCaveGeneration.ICE_CAVE_BIOME
        );

        // 2. Shielding for unfrozen temperature bands so Ice Cave never leaks into temperate, warm, or hot biomes:
        // Cold band (-0.45 to -0.15: taiga, windswept forest, stony shore)
        this.addUndergroundBiome(
            consumer,
            this.temperatures[1],
            this.FULL_RANGE,
            this.FULL_RANGE,
            this.FULL_RANGE,
            this.FULL_RANGE,
            0.0f,
            Biomes.TAIGA
        );

        // Temperate band (-0.15 to 0.20: plains, forest, meadow, swamp)
        this.addUndergroundBiome(
            consumer,
            this.temperatures[2],
            this.FULL_RANGE,
            this.FULL_RANGE,
            this.FULL_RANGE,
            this.FULL_RANGE,
            0.0f,
            Biomes.PLAINS
        );

        // Warm band (0.20 to 0.55: savanna)
        this.addUndergroundBiome(
            consumer,
            this.temperatures[3],
            this.FULL_RANGE,
            this.FULL_RANGE,
            this.FULL_RANGE,
            this.FULL_RANGE,
            0.0f,
            Biomes.SAVANNA
        );

        // Hot band (0.55 to 1.00: desert, badlands)
        this.addUndergroundBiome(
            consumer,
            this.temperatures[4],
            this.FULL_RANGE,
            this.FULL_RANGE,
            this.FULL_RANGE,
            this.FULL_RANGE,
            0.0f,
            Biomes.DESERT
        );
    }
}
