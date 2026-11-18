package com.rpg.effect;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;

public class BleedingEffect extends MobEffect {

    private static final BlockParticleOption FALLING_BLOOD = new BlockParticleOption(
        ParticleTypes.FALLING_DUST,
        Blocks.REDSTONE_BLOCK.defaultBlockState()
    );

    public BleedingEffect() {
        super(MobEffectCategory.HARMFUL, 0x8B0000);
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        // Partículas optimizadas con física de caída hacia el suelo (cada 4 ticks para máxima eficiencia)
        if (entity.tickCount % 4 == 0) {
            level.sendParticles(
                FALLING_BLOOD,
                entity.getX(),
                entity.getY() + entity.getBbHeight() * 0.7,
                entity.getZ(),
                1,
                entity.getBbWidth() * 0.25,
                0.1,
                entity.getBbWidth() * 0.25,
                0.0
            );
        }

        // Cada 20 ticks (1 segundo) inflige daño directo ignorando armadura (fuente mágica)
        if (entity.tickCount % 20 == 0) {
            float damage = 1.0f * (amplifier + 1);
            entity.hurtServer(level, level.damageSources().magic(), damage);
            level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(), 1, 0.1, 0.1, 0.1, 0.02);
        }

        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
