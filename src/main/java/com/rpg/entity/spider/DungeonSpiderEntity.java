package com.rpg.entity.spider;

import com.rpg.registry.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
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

public class DungeonSpiderEntity extends Spider {

    public DungeonSpiderEntity(EntityType<? extends Spider> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Spider.createAttributes()
            .add(Attributes.MAX_HEALTH, 24.0)
            .add(Attributes.ATTACK_DAMAGE, 3.5)
            .add(Attributes.MOVEMENT_SPEED, 0.32);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new DungeonSpiderShootWebGoal(this));
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (effect.is(ModEffects.WEBBED)) {
            return false;
        }
        return super.canBeAffected(effect);
    }

    @Override
    public void tick() {
        super.tick();

        // Predator frenzy: speed burst when stalking webbed prey
        if (!this.level().isClientSide() && this.tickCount % 20 == 0) {
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive() && target.hasEffect(ModEffects.WEBBED)) {
                this.addEffect(new MobEffectInstance(MobEffects.SPEED, 40, 0, false, false, false));
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        // Bonus bite damage if target is webbed
        if (target instanceof LivingEntity living && living.hasEffect(ModEffects.WEBBED)) {
            living.hurtServer(level, this.damageSources().mobAttack(this), 1.5F);
        }
        return super.doHurtTarget(level, target);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean hitByPlayer) {
        super.dropCustomDeathLoot(level, damageSource, hitByPlayer);
        if (!hitByPlayer) {
            return;
        }

        int stringCount = 2 + this.random.nextInt(3); // 2-4 string
        this.spawnAtLocation(level, new ItemStack(Items.STRING, stringCount));

        if (hitByPlayer || this.random.nextBoolean()) {
            this.spawnAtLocation(level, new ItemStack(Items.SPIDER_EYE, 1));
        }

        // 35% chance to drop Cobweb
        if (this.random.nextFloat() < 0.35F) {
            this.spawnAtLocation(level, new ItemStack(Items.COBWEB, 1));
        }
    }
}
