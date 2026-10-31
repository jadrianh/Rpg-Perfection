package com.rpg.entity.crocodile;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class CrocodileDragToWaterGoal extends Goal {

    private final CrocodileEntity crocodile;
    private BlockPos targetWaterPos;

    public CrocodileDragToWaterGoal(CrocodileEntity crocodile) {
        this.crocodile = crocodile;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.crocodile.isBaby() || this.crocodile.isInWater() || this.crocodile.getStunTicks() > 0 || this.crocodile.isSitting()) {
            return false;
        }
        if (this.crocodile.getPassengers().isEmpty() && this.crocodile.getGrappledPlayerTicks() <= 0) {
            return false;
        }
        this.targetWaterPos = this.crocodile.findNearestWater(24);
        return this.targetWaterPos != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.crocodile.isInWater() || this.crocodile.getStunTicks() > 0 || this.crocodile.isSitting()) {
            return false;
        }
        if (this.crocodile.getPassengers().isEmpty() && this.crocodile.getGrappledPlayerTicks() <= 0) {
            return false;
        }
        return this.targetWaterPos != null && !this.crocodile.getNavigation().isDone();
    }

    @Override
    public void start() {
        if (this.targetWaterPos != null) {
            this.crocodile.getNavigation().moveTo(this.targetWaterPos.getX() + 0.5, this.targetWaterPos.getY(), this.targetWaterPos.getZ() + 0.5, 1.35);
        }
    }

    @Override
    public void tick() {
        if (this.targetWaterPos != null) {
            if (this.crocodile.tickCount % 8 == 0) {
                BlockPos closer = this.crocodile.findNearestWater(24);
                if (closer != null) {
                    this.targetWaterPos = closer;
                }
                this.crocodile.getNavigation().moveTo(this.targetWaterPos.getX() + 0.5, this.targetWaterPos.getY(), this.targetWaterPos.getZ() + 0.5, 1.35);
            }
            this.crocodile.getLookControl().setLookAt(this.targetWaterPos.getX() + 0.5, this.targetWaterPos.getY() + 0.5, this.targetWaterPos.getZ() + 0.5, 30.0F, 30.0F);
        }
    }
}
