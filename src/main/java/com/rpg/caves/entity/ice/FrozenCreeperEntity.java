package com.rpg.caves.entity.ice;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class FrozenCreeperEntity extends Creeper {

    private boolean frostExplosionTriggered = false;

    public FrozenCreeperEntity(EntityType<? extends Creeper> entityType, Level level) {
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
        double radius = this.isPowered() ? 9.0 : 5.0;
        int freezeDuration = this.isPowered() ? 300 : 160;
        int slownessAmp = this.isPowered() ? 2 : 1;

        for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius))) {
            if (target != this && target.isAlive()) {
                target.setTicksFrozen(target.getTicksRequiredToFreeze() + freezeDuration);
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, freezeDuration, slownessAmp));
            }
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                ParticleTypes.SNOWFLAKE,
                this.getX(),
                this.getY() + 0.5,
                this.getZ(),
                50,
                radius * 0.4,
                0.5,
                radius * 0.4,
                0.1
            );
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (this.level() instanceof ServerLevel serverLevel) {
            this.spawnAtLocation(serverLevel, new ItemStack(Items.SNOWBALL, this.random.nextInt(3) + 1));
        }
    }
}
