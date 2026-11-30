package com.rpg.temperature;

import com.rpg.RpgPerfection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

public final class TemperatureCalculator {

    public static final float DESERT_THRESHOLD = 1.5f;
    public static final float FROZEN_THRESHOLD = 0.2f;
    public static final int CAVE_Y_LEVEL = 40;

    private TemperatureCalculator() {
    }

    /** Solo desierto, biomas helados y Nether cuentan para la temperatura. */
    public static boolean isExtremeExposure(ServerPlayer player, ServerLevel level) {
        if (level.dimension() == Level.NETHER) return true;
        Holder<Biome> biome = level.getBiome(player.blockPosition());
        return isDesert(biome) || isFrozen(biome);
    }

    public static boolean isDesert(BlockPos pos, ServerLevel level) {
        return isDesert(level.getBiome(pos));
    }

    public static boolean isFrozen(BlockPos pos, ServerLevel level) {
        return isFrozen(level.getBiome(pos));
    }

    private static boolean isDesert(Holder<Biome> biome) {
        // El desierto vanilla tiene temperatura 2.0; badlands también, pero no es desierto.
        return biome.value().getBaseTemperature() > DESERT_THRESHOLD && !biome.is(BiomeTags.IS_BADLANDS);
    }

    private static boolean isFrozen(Holder<Biome> biome) {
        return biome.value().getBaseTemperature() < FROZEN_THRESHOLD;
    }

    private static boolean isBiome(Holder<Biome> biome, String path) {
        return biome.unwrapKey()
                .map(key -> key.identifier().getNamespace().equals(RpgPerfection.MOD_ID)
                        && key.identifier().getPath().equals(path))
                .orElse(false);
    }

    /**
     * Cambio de temperatura ambiental por segundo.
     * Devuelve 0 en biomas neutros: allí el Manager aplica el decaimiento.
     */
    public static float computeDelta(ServerPlayer player, ServerLevel level) {
        float delta;
        if (level.dimension() == Level.NETHER) {
            delta = 4f;
        } else {
            Holder<Biome> biome = level.getBiome(player.blockPosition());
            int y = player.blockPosition().getY();
            // Las cuevas custom son extremas en toda su altura
            if (isBiome(biome, "desert_cave")) {
                delta = 7f;
            } else if (isBiome(biome, "ice_cave")) {
                delta = -7f;
            } else if (isDesert(biome)) {
                delta = y < CAVE_Y_LEVEL ? 7f : 2f;
            } else if (isFrozen(biome)) {
                delta = y < CAVE_Y_LEVEL ? -7f : -2f;
            } else {
                return 0f;
            }
        }

        float dampening = delta < 0f
                ? InsulationHelper.getColdDampening(player)
                : InsulationHelper.getHeatDampening(player);
        return delta * (1f - dampening);
    }
}
