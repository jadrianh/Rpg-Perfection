package com.rpg.entity.goblin;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Patrol leader: bow attacks from range, no melee-only behaviour of its own. */
public class GoblinRangerEntity extends AbstractGoblinEntity implements RangedAttackMob {

    public GoblinRangerEntity(EntityType<? extends GoblinRangerEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractGoblinEntity.createAttributes()
            .add(Attributes.MAX_HEALTH, 18.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.28D)
            .add(Attributes.ATTACK_DAMAGE, 4.0D)
            .add(Attributes.FOLLOW_RANGE, 22.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // Antes: 20-32 ticks (1-1.6 s). Ahora 2-3 s manteniendo el alcance de 14 bloques:
        // sigue siendo letal si te quedas quieto, pero deja tiempo a reaccionar.
        this.goalSelector.addGoal(1, new RangedAttackGoal(this, 0.9D, 40, 60, 14.0F));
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
    public void performRangedAttack(LivingEntity target, float pullProgress) {
        ItemStack bow = this.getMainHandItem();
        if (!bow.is(Items.BOW)) {
            bow = new ItemStack(Items.BOW);
        }
        Arrow arrow = new Arrow(this.level(), this, bow, new ItemStack(Items.ARROW));

        double dx = target.getX() - this.getX();
        double dy = target.getY(0.33D) - arrow.getY();
        double dz = target.getZ() - this.getZ();
        float horizontal = Mth.sqrt((float) (dx * dx + dz * dz));

        arrow.shoot(dx, dy + horizontal * 0.1F, dz, 1.35F, 1.2F);
        arrow.setBaseDamage(5.0D + (double) (pullProgress * 2.0F));
        this.level().addFreshEntity(arrow);
        this.level().playSound(
            null, this.getX(), this.getY(), this.getZ(),
            SoundEvents.SKELETON_SHOOT, SoundSource.HOSTILE, 1.0F, 1.0F
        );
        this.attackAnimationState.start(this.tickCount);
    }
}
