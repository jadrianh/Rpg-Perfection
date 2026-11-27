package com.rpg.caves.entity.desert;

import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.world.level.block.Blocks;

public class DesertCreeperEntity extends Creeper {

    private boolean hungerExplosionTriggered = false;

    public DesertCreeperEntity(EntityType<? extends Creeper> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 6;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Creeper.createAttributes()
            .add(Attributes.MAX_HEALTH, 20.0)
            .add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource damageSource) {
        if (damageSource.is(DamageTypes.CACTUS)) {
            return true;
        }
        return super.isInvulnerableTo(level, damageSource);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide() && this.getSwelling(1.0F) > 0.0F) {
            this.level().addParticle(
                new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
                this.getRandomX(0.5),
                this.getRandomY(),
                this.getRandomZ(0.5),
                0.0,
                0.05,
                0.0
            );
        }

        if (!this.level().isClientSide() && this.isAlive() && !this.hungerExplosionTriggered) {
            if (this.getSwelling(1.0F) >= 1.0F) {
                this.hungerExplosionTriggered = true;
                applyHungerBurst();
            }
        }
    }

    private void applyHungerBurst() {
        double radius = this.isPowered() ? 9.0 : 6.0;
        int hungerDuration = 300; // 15 segundos = 300 ticks
        int hungerAmplifier = 2;   // Hunger III (0 = I, 1 = II, 2 = III)

        for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius))) {
            if (target != this && target.isAlive()) {
                target.addEffect(new MobEffectInstance(MobEffects.HUNGER, hungerDuration, hungerAmplifier));
            }
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()),
                this.getX(),
                this.getY() + 0.5,
                this.getZ(),
                50,
                radius * 0.4,
                0.5,
                radius * 0.4,
                0.15
            );

            // Nube persistente de hambre en el epicentro de la explosión
            AreaEffectCloud cloud = new AreaEffectCloud(serverLevel, this.getX(), this.getY(), this.getZ());
            cloud.setRadius((float) radius * 0.5F);
            cloud.setDuration(120);
            cloud.setRadiusPerTick(-cloud.getRadius() / (float) cloud.getDuration());
            cloud.addEffect(new MobEffectInstance(MobEffects.HUNGER, hungerDuration, hungerAmplifier));
            serverLevel.addFreshEntity(cloud);
        }
    }
}
