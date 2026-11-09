package com.rpg.effect;

import com.rpg.registry.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

public class FreezingEffect extends MobEffect {

    private static final Identifier SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath("rpg-perfection", "effect.freezing.speed");
    private static final Identifier ATTACK_SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath("rpg-perfection", "effect.freezing.attack_speed");

    public FreezingEffect() {
        super(MobEffectCategory.HARMFUL, 0x70C8FF);
        this.addAttributeModifier(
            Attributes.MOVEMENT_SPEED,
            SPEED_MODIFIER_ID,
            -0.85,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
            Attributes.ATTACK_SPEED,
            ATTACK_SPEED_MODIFIER_ID,
            -0.60,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.isOnFire() || entity.isInLava()) {
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.7F, 1.2F);
            level.sendParticles(ParticleTypes.SMOKE, entity.getX(), entity.getY() + 0.5, entity.getZ(), 8, 0.2, 0.2, 0.2, 0.05);
            entity.removeEffect(ModEffects.FREEZING);
            return true;
        }

        // Incrementa la congelación interna (efecto visual de hielo en bordes de pantalla y temblor)
        int targetFrozen = entity.getTicksRequiredToFreeze() + 80;
        if (entity.getTicksFrozen() < targetFrozen) {
            entity.setTicksFrozen(Math.min(targetFrozen, entity.getTicksFrozen() + 15));
        }

        // Bloquea el salto mientras esté congelado / aturdido
        Vec3 delta = entity.getDeltaMovement();
        if (delta.y > 0.0) {
            entity.setDeltaMovement(delta.x, 0.0, delta.z);
        }

        if (level.getRandom().nextFloat() < 0.35F) {
            level.sendParticles(
                ParticleTypes.SNOWFLAKE,
                entity.getX() + (level.getRandom().nextDouble() - 0.5) * entity.getBbWidth(),
                entity.getY() + level.getRandom().nextDouble() * entity.getBbHeight(),
                entity.getZ() + (level.getRandom().nextDouble() - 0.5) * entity.getBbWidth(),
                2, 0.05, 0.05, 0.05, 0.01
            );
        }

        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void onMobHurt(ServerLevel level, LivingEntity entity, int amplifier, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_FIRE)) {
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.7F, 1.2F);
            level.sendParticles(ParticleTypes.SMOKE, entity.getX(), entity.getY() + 0.5, entity.getZ(), 8, 0.2, 0.2, 0.2, 0.05);
            entity.removeEffect(ModEffects.FREEZING);
        }
    }
}
