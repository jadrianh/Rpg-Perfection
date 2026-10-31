package com.rpg.entity.crocodile;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

public class CrocodileAttackGoal extends MeleeAttackGoal {

    private final CrocodileEntity crocodile;

    public CrocodileAttackGoal(CrocodileEntity crocodile, double speed, boolean followingTargetEvenIfNotSeen) {
        super(crocodile, speed, followingTargetEvenIfNotSeen);
        this.crocodile = crocodile;
    }

    @Override
    public boolean canUse() {
        return super.canUse() && !this.crocodile.isBaby() && this.crocodile.getPassengers().isEmpty() && this.crocodile.getGrappledPlayerTicks() <= 0 && this.crocodile.getStunTicks() <= 0;
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && !this.crocodile.isBaby() && this.crocodile.getPassengers().isEmpty() && this.crocodile.getGrappledPlayerTicks() <= 0 && this.crocodile.getStunTicks() <= 0;
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target) {
        if (this.canPerformAttack(target)) {
            this.resetAttackCooldown();
            this.crocodile.performLunge(target);
        }
    }
}
