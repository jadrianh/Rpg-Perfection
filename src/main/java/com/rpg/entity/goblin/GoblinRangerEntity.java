package com.rpg.entity.goblin;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Patrol leader: bow attacks from range, no melee-only behaviour of its own. */
public class GoblinRangerEntity extends AbstractGoblinEntity {

    public GoblinRangerEntity(EntityType<? extends GoblinRangerEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractGoblinEntity.createAttributes()
            .add(Attributes.MAX_HEALTH, 18.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.28D)
            .add(Attributes.ATTACK_DAMAGE, 3.5D)
            .add(Attributes.FOLLOW_RANGE, 22.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new ShootBowGoal(this));
    }

    @Override
    protected boolean usesMeleeAttack() {
        return false;
    }

    @Override
    public boolean canBeLeader() {
        return true;
    }

    @Override
    protected ItemStack createWeaponStack() {
        return new ItemStack(Items.BOW);
    }

    @Override
    protected int throwAnimationDurationTicks() {
        return 20;
    }

    private static class ShootBowGoal extends Goal {
        private final GoblinRangerEntity ranger;
        private LivingEntity target;
        private int cooldown = 0;
        private int seeTime = 0;
        private boolean charging = false;
        private int chargeTimer = 0;
        private boolean firing = false;

        ShootBowGoal(GoblinRangerEntity ranger) {
            this.ranger = ranger;
            this.setFlags(java.util.EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity living = this.ranger.getTarget();
            if (living == null || !living.isAlive()) return false;
            this.target = living;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            if (!this.canUse()) return false;
            return this.ranger.distanceToSqr(this.target) <= 196.0D;
        }

        @Override
        public void stop() {
            this.target = null;
            this.seeTime = 0;
            this.charging = false;
            this.chargeTimer = 0;
            this.firing = false;
        }

        @Override
        public void tick() {
            if (this.target == null) return;

            double distanceSqr = this.ranger.distanceToSqr(this.target);
            boolean canSee = this.ranger.getSensing().hasLineOfSight(this.target);

            if (canSee) this.seeTime++;
            else this.seeTime = Math.max(0, this.seeTime - 1);

            this.ranger.getLookControl().setLookAt(this.target, 30.0F, 30.0F);

            if (this.cooldown > 0) this.cooldown--;

            if (this.charging) {
                this.chargeTimer--;
                if (this.chargeTimer <= 0) {
                    this.fireArrow();
                    this.charging = false;
                    this.cooldown = 50;
                }
                return;
            }

            if (!this.firing && canSee && this.seeTime >= 5 && distanceSqr <= 196.0D && this.cooldown <= 0) {
                this.ranger.triggerAttackAnimation();
                this.charging = true;
                this.chargeTimer = 20;
            }

            if (distanceSqr > 100.0D) {
                this.ranger.getNavigation().moveTo(this.target, 0.9D);
            } else {
                this.ranger.getNavigation().stop();
            }
        }

        private void fireArrow() {
            if (this.target == null || !this.target.isAlive()) return;
            ItemStack bow = this.ranger.getMainHandItem();
            if (!bow.is(Items.BOW)) {
                bow = new ItemStack(Items.BOW);
            }
            Arrow arrow = new Arrow(this.ranger.level(), this.ranger, bow, new ItemStack(Items.ARROW));

            double dx = this.target.getX() - this.ranger.getX();
            double dy = this.target.getY(0.33D) - arrow.getY();
            double dz = this.target.getZ() - this.ranger.getZ();
            float horizontal = Mth.sqrt((float) (dx * dx + dz * dz));

            arrow.shoot(dx, dy + horizontal * 0.1F, dz, 1.35F, 1.2F);
            arrow.setBaseDamage(5.0D);
            this.ranger.level().addFreshEntity(arrow);
            this.ranger.level().playSound(
                null, this.ranger.getX(), this.ranger.getY(), this.ranger.getZ(),
                SoundEvents.SKELETON_SHOOT, SoundSource.HOSTILE, 1.0F, 1.0F
            );
            this.ranger.triggerAttackAnimation();
        }
    }
}
