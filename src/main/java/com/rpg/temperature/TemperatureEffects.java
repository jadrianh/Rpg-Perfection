package com.rpg.temperature;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class TemperatureEffects {

    private TemperatureEffects() {
    }

    public static void apply(ServerPlayer player, float temp) {
        // Frío
        if (temp <= -80f) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 2, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 40, 2, false, false));
        } else if (temp <= -60f) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 40, 1, false, false));
        } else if (temp <= -40f) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0, false, false));
        }

        // Calor
        if (temp >= 80f) {
            player.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 40, 2, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 1, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 40, 0, false, false));
        } else if (temp >= 60f) {
            player.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 40, 1, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0, false, false));
        } else if (temp >= 40f) {
            player.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 40, 0, false, false));
        }
    }
}
