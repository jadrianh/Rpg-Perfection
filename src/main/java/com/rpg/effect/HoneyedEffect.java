package com.rpg.effect;

import com.rpg.registry.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

public class HoneyedEffect extends MobEffect {
    private static final Identifier ATTACK_SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath("rpg-perfection", "effect.honeyed.attack_speed");
    private static final Identifier BLOCK_BREAK_SPEED_MODIFIER_ID = Identifier.fromNamespaceAndPath("rpg-perfection", "effect.honeyed.block_break_speed");

    public HoneyedEffect() {
        super(MobEffectCategory.HARMFUL, 0xE8A020);
        this.addAttributeModifier(
            Attributes.ATTACK_SPEED,
            ATTACK_SPEED_MODIFIER_ID,
            -0.30,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
            Attributes.BLOCK_BREAK_SPEED,
            BLOCK_BREAK_SPEED_MODIFIER_ID,
            -0.30,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        // 1. Lavado inmediato en agua o lluvia
        if (entity.isInWaterOrRain()) {
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 0.6F, 1.3F);
            level.sendParticles(ParticleTypes.SPLASH, entity.getX(), entity.getY() + 0.5, entity.getZ(), 12, 0.3, 0.3, 0.3, 0.1);
            entity.removeEffect(ModEffects.HONEYED);
            return true;
        }

        // 2. Bloqueo de sprint
        if (entity.isSprinting()) {
            entity.setSprinting(false);
        }

        // 3. Salto reducido estilo bloque de miel (física pegajosa)
        Vec3 delta = entity.getDeltaMovement();
        if (delta.y > 0.0) {
            entity.setDeltaMovement(delta.x, delta.y * 0.5, delta.z);
        }

        // 4. Partículas de goteo de miel
        if (entity.tickCount % 4 == 0) {
            level.sendParticles(ParticleTypes.DRIPPING_HONEY, entity.getX(), entity.getY() + entity.getBbHeight() * 0.6, entity.getZ(), 2, 0.25, 0.2, 0.25, 0.02);
        }

        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
