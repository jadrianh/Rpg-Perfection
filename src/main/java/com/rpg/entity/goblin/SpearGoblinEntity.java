package com.rpg.entity.goblin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Lancer: slower, tougher and with extended melee reach. */
public class SpearGoblinEntity extends AbstractGoblinEntity {

    @Override
    protected boolean usesMeleeAttack() {
        return false;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new ThrowTridentGoal(this));
    }

    @Override
    protected int throwAnimationDurationTicks() {
        return 20;
    }

    private static class ThrowTridentGoal extends Goal {
        private final SpearGoblinEntity spear;
        private LivingEntity target;
        private int cooldown = 0;
        private int seeTime = 0;
        private boolean pending = false;
        private int pendingTimer = 0;

        ThrowTridentGoal(SpearGoblinEntity spear) {
            this.spear = spear;
            this.setFlags(java.util.EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity living = this.spear.getTarget();
            if (living == null || !living.isAlive()) return false;
            this.target = living;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            if (!this.canUse()) return false;
            return this.spear.distanceToSqr(this.target) <= 225.0D;
        }

        @Override
        public void stop() {
            this.target = null;
            this.seeTime = 0;
            this.pending = false;
            this.pendingTimer = 0;
        }

        @Override
        public void tick() {
            if (this.target == null) return;

            double distanceSqr = this.spear.distanceToSqr(this.target);
            boolean canSee = this.spear.getSensing().hasLineOfSight(this.target);

            if (canSee) this.seeTime++;
            else this.seeTime = Math.max(0, this.seeTime - 1);

            this.spear.getLookControl().setLookAt(this.target, 30.0F, 30.0F);

            if (this.cooldown > 0) this.cooldown--;

            if (this.pending) {
                this.pendingTimer--;
                if (this.pendingTimer <= 0) {
                    this.spawnTrident();
                    this.pending = false;
                }
            }

            if (!this.pending && canSee && this.seeTime >= 5 && distanceSqr <= 225.0D && this.cooldown <= 0) {
                this.spear.triggerThrowAnimation();
                this.pending = true;
                this.pendingTimer = 8;
                this.cooldown = 60;
            }

            if (distanceSqr > 100.0D) {
                this.spear.getNavigation().moveTo(this.target, 1.0D);
            } else if (distanceSqr < 16.0D) {
                this.spear.getNavigation().stop();
            } else {
                this.spear.getNavigation().stop();
            }
        }

        private void spawnTrident() {
            if (this.target == null || !this.target.isAlive()) return;
            net.minecraft.world.entity.projectile.arrow.ThrownTrident trident =
                new net.minecraft.world.entity.projectile.arrow.ThrownTrident(this.spear.level(), this.spear, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TRIDENT));
            double dx = this.target.getX() - this.spear.getX();
            double dy = this.target.getY(0.3333333333333333D) - trident.getY();
            double dz = this.target.getZ() - this.spear.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            trident.shoot(dx, dy + dist * 0.2D, dz, 1.6F, 14.0F - this.spear.level().getDifficulty().getId() * 4.0F);
            this.spear.level().addFreshEntity(trident);
        }
    }

    public SpearGoblinEntity(EntityType<? extends SpearGoblinEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractGoblinEntity.createAttributes()
            .add(Attributes.MAX_HEALTH, 20.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.26D)
            .add(Attributes.ATTACK_DAMAGE, 4.0D);
    }

    @Override
    public boolean canBeLeader() {
        return false;
    }

    /** El alcance extra se paga con un ciclo de ataque más lento (1.5 s). */
    @Override
    protected int meleeAttackInterval() {
        return 30;
    }

    /** Alcance de lanza: ~3 bloques en lugar de los ~2 del cuerpo a cuerpo vanilla. */
    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity target) {
        return super.isWithinMeleeAttackRange(target) || this.distanceToSqr(target) <= 9.0D;
    }

    @Override
    protected ItemStack createWeaponStack() {
        return new ItemStack(net.minecraft.world.item.Items.TRIDENT);
    }
}
