package com.rpg.entity.spider;

import com.rpg.registry.ModEffects;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.spider.Spider;

import java.util.EnumSet;

public class DungeonSpiderShootWebGoal extends Goal {
    private final Spider spider;
    private int cooldown = 40;
    private int aimTime = 0;

    public DungeonSpiderShootWebGoal(Spider spider) {
        this.spider = spider;
        this.setFlags(EnumSet.of(Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }

        LivingEntity target = this.spider.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }

        double distSq = this.spider.distanceToSqr(target);
        if (distSq < 16.0 || distSq > 256.0) { // between 4 and 16 blocks
            return false;
        }

        MobEffectInstance webbed = target.getEffect(ModEffects.WEBBED);
        if (webbed != null && webbed.getDuration() > 30) {
            return false;
        }

        return this.spider.getSensing().hasLineOfSight(target);
    }

    @Override
    public void start() {
        this.aimTime = 0;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.spider.getTarget();
        return target != null && target.isAlive() && this.aimTime < 15;
    }

    @Override
    public void tick() {
        LivingEntity target = this.spider.getTarget();
        if (target == null) {
            return;
        }

        this.spider.getLookControl().setLookAt(target, 30.0F, 30.0F);
        this.aimTime++;

        if (this.aimTime == 10) {
            SpiderWebProjectileEntity projectile = new SpiderWebProjectileEntity(this.spider.level(), this.spider);
            double dx = target.getX() - this.spider.getX();
            double dy = target.getEyeY() - 0.2 - projectile.getY();
            double dz = target.getZ() - this.spider.getZ();
            double horizDist = Math.sqrt(dx * dx + dz * dz);

            projectile.shoot(dx, dy + horizDist * 0.18, dz, 1.2F, 1.0F);

            this.spider.level().playSound(
                null,
                this.spider.getX(),
                this.spider.getY(),
                this.spider.getZ(),
                ModSoundEvents.WEB_THROW,
                SoundSource.HOSTILE,
                1.0F,
                1.0F
            );

            this.spider.level().addFreshEntity(projectile);
            this.cooldown = 140; // 7 seconds cooldown
        }
    }

    @Override
    public void stop() {
        this.aimTime = 0;
    }
}
