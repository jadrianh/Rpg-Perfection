package com.rpg.entity.goblin;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Demolition goblin: lanza dinamita a distancia; cráter muy pequeño al impactar. */
public class BomberGoblinEntity extends AbstractGoblinEntity {

    private static final float MIN_THROW_DISTANCE_SQR = 4.0F;
    private static final float MAX_THROW_DISTANCE_SQR = 144.0F;
    private static final int THROW_INTERVAL = 80;

    public BomberGoblinEntity(EntityType<? extends BomberGoblinEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractGoblinEntity.createAttributes()
            .add(Attributes.MAX_HEALTH, 16.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.30D)
            .add(Attributes.ATTACK_DAMAGE, 3.5D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new ThrowDynamiteGoal(this));
    }

    @Override
    protected boolean usesMeleeAttack() {
        return false;
    }

    @Override
    protected int throwAnimationDurationTicks() {
        return 32;
    }

    @Override
    public boolean canBeLeader() {
        return false;
    }

    @Override
    protected ItemStack createWeaponStack() {
        return new ItemStack(Items.TNT);
    }

    /** Igual que RangedAttackGoal: exige ver al objetivo y mantiene distancia media. */
    private static class ThrowDynamiteGoal extends Goal {

        private final BomberGoblinEntity bomber;
        private LivingEntity target;
        private int throwCooldown = 0;
        private int seeTime = 0;
        private boolean pendingThrow = false;
        private int pendingTimer = 0;

        ThrowDynamiteGoal(BomberGoblinEntity bomber) {
            this.bomber = bomber;
            this.setFlags(java.util.EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity living = this.bomber.getTarget();
            if (living == null || !living.isAlive()) {
                return false;
            }
            this.target = living;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            if (!this.canUse()) {
                return false;
            }
            if (!this.bomber.getNavigation().isDone()) {
                return true;
            }
            return this.bomber.distanceToSqr(this.target) <= MAX_THROW_DISTANCE_SQR;
        }

        @Override
        public void stop() {
            this.target = null;
            this.seeTime = 0;
            this.pendingThrow = false;
            this.pendingTimer = 0;
        }

        @Override
        public void tick() {
            if (this.target == null) {
                return;
            }

            if (this.pendingThrow) {
                this.pendingTimer--;
                if (this.pendingTimer <= 0) {
                    this.spawnDynamite();
                    this.pendingThrow = false;
                }
            }

            double distanceSqr = this.bomber.distanceToSqr(this.target);
            boolean canSee = this.bomber.getSensing().hasLineOfSight(this.target);

            if (canSee != this.seeTime > 0) {
                this.seeTime = 0;
            }
            if (canSee) {
                this.seeTime++;
            } else {
                this.seeTime--;
            }

            this.bomber.getLookControl().setLookAt(
                this.target, 30.0F, 30.0F
            );

            if (this.throwCooldown > 0) {
                this.throwCooldown--;
            }

            if (canSee && this.seeTime >= 8 && distanceSqr <= MAX_THROW_DISTANCE_SQR
                && this.throwCooldown <= 0 && !this.pendingThrow) {
                this.bomber.triggerThrowAnimation();
                this.pendingThrow = true;
                this.pendingTimer = 10;
                this.throwCooldown = THROW_INTERVAL;
            }

            if (distanceSqr > 100.0D) {
                this.bomber.getNavigation().moveTo(this.target, 1.0D);
            } else if (distanceSqr < 25.0D) {
                this.bomber.getNavigation().stop();
            } else {
                this.bomber.getNavigation().stop();
            }
        }

        private void spawnDynamite() {
            if (this.target == null || !this.target.isAlive()) {
                return;
            }
            DynamiteProjectileEntity projectile =
                new DynamiteProjectileEntity(this.bomber.level(), this.bomber);

            double dx = this.target.getX() - projectile.getX();
            double dy = this.target.getY(0.5D) - projectile.getY();
            double dz = this.target.getZ() - projectile.getZ();
            float horizontal = Mth.sqrt((float) (dx * dx + dz * dz));

            projectile.shoot(dx, dy + horizontal * 0.14F, dz, 0.95F, 1.4F);
            this.bomber.level().addFreshEntity(projectile);

            this.bomber.level().playSound(
                null, this.bomber.getX(), this.bomber.getY(), this.bomber.getZ(),
                SoundEvents.SNOWBALL_THROW, SoundSource.HOSTILE, 1.0F, 0.9F
            );
        }
    }
}
