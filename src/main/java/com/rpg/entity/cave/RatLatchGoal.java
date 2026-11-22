package com.rpg.entity.cave;

import com.rpg.registry.ModSoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class RatLatchGoal extends Goal {
    private final RatEntity rat;

    public RatLatchGoal(RatEntity rat) {
        this.rat = rat;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (this.rat.isPassenger() || this.rat.getLatchCooldown() > 0) {
            return false;
        }
        LivingEntity target = this.rat.getTarget();
        if (target == null || !target.isAlive() || target.isInWater()) {
            return false;
        }
        double distSq = this.rat.distanceToSqr(target);
        return distSq <= 1.8 * 1.8;
    }

    @Override
    public boolean canContinueToUse() {
        return false;
    }

    @Override
    public void start() {
        LivingEntity target = this.rat.getTarget();
        if (target == null) return;

        // Impulso y salto hacia el objetivo
        Vec3 toTarget = target.position().subtract(this.rat.position());
        Vec3 leapVec = toTarget.normalize().scale(0.35).add(0.0, 0.25, 0.0);
        this.rat.setDeltaMovement(leapVec);

        // Enganche físico como pasajero del objetivo
        boolean mounted = this.rat.startRiding(target);
        if (mounted) {
            this.rat.playSound(ModSoundEvents.RAT_LATCH, 1.0F, 1.0F);
            this.rat.setLatchCooldown(120);
            this.rat.resetLatchDuration();
        }
    }
}
