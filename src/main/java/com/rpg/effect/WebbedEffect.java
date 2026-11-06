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

public class WebbedEffect extends MobEffect {
    private static final Identifier SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath("rpg-perfection", "effect.webbed.speed");
    private static final Identifier ATTACK_SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath("rpg-perfection", "effect.webbed.attack_speed");

    public WebbedEffect() {
        super(MobEffectCategory.HARMFUL, 0xE8ECEF);
        this.addAttributeModifier(
            Attributes.MOVEMENT_SPEED,
            SPEED_MODIFIER_ID,
            -0.50,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
            Attributes.ATTACK_SPEED,
            ATTACK_SPEED_MODIFIER_ID,
            -0.30,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.isOnFire() || entity.isInLava()) {
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.7F, 1.2F);
            level.sendParticles(ParticleTypes.SMOKE, entity.getX(), entity.getY() + 0.5, entity.getZ(), 8, 0.2, 0.2, 0.2, 0.05);
            entity.removeEffect(ModEffects.WEBBED);
            return true;
        }

        Vec3 delta = entity.getDeltaMovement();
        if (delta.y > 0.0) {
            entity.setDeltaMovement(delta.x, 0.0, delta.z);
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
            entity.removeEffect(ModEffects.WEBBED);
        }
    }
}
