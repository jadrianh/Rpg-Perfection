package com.rpg.caves.entity.ice;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class PaleSpiderEntity extends Spider {

    public PaleSpiderEntity(EntityType<? extends Spider> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Spider.createAttributes()
            .add(Attributes.MAX_HEALTH, 16.0)
            .add(Attributes.MOVEMENT_SPEED, 0.32)
            .add(Attributes.ATTACK_DAMAGE, 3.5);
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
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hurt = super.doHurtTarget(level, target);
        if (hurt && target instanceof LivingEntity living) {
            living.setTicksFrozen(living.getTicksRequiredToFreeze() + 100);
            living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 1), this);
            level.sendParticles(
                ParticleTypes.SNOWFLAKE,
                living.getX(),
                living.getY() + 0.5,
                living.getZ(),
                8,
                0.3,
                0.3,
                0.3,
                0.05
            );
        }
        return hurt;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean hitByPlayer) {
        super.dropCustomDeathLoot(level, damageSource, hitByPlayer);
        if (!hitByPlayer) {
            return;
        }
        if (this.random.nextFloat() < 0.4F) {
            this.spawnAtLocation(level, new ItemStack(Items.SNOWBALL, this.random.nextInt(2) + 1));
        }
    }
}
