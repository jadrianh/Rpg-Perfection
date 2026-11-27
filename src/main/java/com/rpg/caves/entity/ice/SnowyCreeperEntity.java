package com.rpg.caves.entity.ice;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;

public class SnowyCreeperEntity extends Creeper {

    private boolean frostExplosionTriggered = false;

    public SnowyCreeperEntity(EntityType<? extends Creeper> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 6;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Creeper.createAttributes()
            .add(Attributes.MAX_HEALTH, 20.0)
            .add(Attributes.MOVEMENT_SPEED, 0.22);
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource damageSource) {
        if (damageSource.is(DamageTypes.FREEZE)) {
            return true;
        }
        return super.isInvulnerableTo(level, damageSource);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide() && this.getSwelling(1.0F) > 0.0F) {
            this.level().addParticle(
                ParticleTypes.SNOWFLAKE,
                this.getRandomX(0.5),
                this.getRandomY(),
                this.getRandomZ(0.5),
                0.0,
                0.05,
                0.0
            );
        }

        if (!this.level().isClientSide() && this.isAlive() && !this.frostExplosionTriggered) {
            if (this.getSwelling(1.0F) >= 1.0F) {
                this.frostExplosionTriggered = true;
                applyFrostburst();
            }
        }
    }

    private void applyFrostburst() {
        double radius = this.isPowered() ? 9.0 : 6.0;
        int freezeDuration = 200; // 10 segundos = 200 ticks

        for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius))) {
            if (target != this && target.isAlive()) {
                target.setTicksFrozen(target.getTicksRequiredToFreeze() + freezeDuration);
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, freezeDuration, this.isPowered() ? 2 : 1));
            }
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                ParticleTypes.SNOWFLAKE,
                this.getX(),
                this.getY() + 0.5,
                this.getZ(),
                60,
                radius * 0.4,
                0.6,
                radius * 0.4,
                0.15
            );

            // Nube persistente helada en el epicentro de la explosión
            AreaEffectCloud cloud = new AreaEffectCloud(serverLevel, this.getX(), this.getY(), this.getZ());
            cloud.setRadius((float) radius * 0.5F);
            cloud.setDuration(100);
            cloud.setRadiusPerTick(-cloud.getRadius() / (float) cloud.getDuration());
            cloud.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 1));
            serverLevel.addFreshEntity(cloud);
        }
    }
}
