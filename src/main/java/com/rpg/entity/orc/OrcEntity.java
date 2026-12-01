package com.rpg.entity.orc;

import com.rpg.registry.ModItems;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

/**
 * Orco elite: tanque cuerpo a cuerpo con maza y escudo. Puede bloquear algunos ataques.
 */
public class OrcEntity extends Monster {

    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState blockAnimationState = new AnimationState();

    private static final EntityDataAccessor<Integer> ATTACK_TICK =
        SynchedEntityData.defineId(OrcEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BLOCK_TICK =
        SynchedEntityData.defineId(OrcEntity.class, EntityDataSerializers.INT);

    private int lastAttackTick;
    private int lastBlockTick;
    private int blockCooldown;

    public OrcEntity(EntityType<? extends OrcEntity> type, Level level) {
        super(type, level);
        this.xpReward = 12;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 40.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.26D)
            .add(Attributes.ATTACK_DAMAGE, 5.0D)
            .add(Attributes.ARMOR, 6.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.25D)
            .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ATTACK_TICK, 0);
        builder.define(BLOCK_TICK, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new OrcMeleeGoal(this, 1.0D, 30));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, OrcEntity.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof OrcEntity) return false;
        return super.canAttack(target);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                       EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.IRON_MACE));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.05F);
        return data;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.blockCooldown > 0) this.blockCooldown--;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        int atk = this.entityData.get(ATTACK_TICK);
        if (atk != this.lastAttackTick && atk > 0) {
            this.lastAttackTick = atk;
            this.attackAnimationState.start(this.tickCount);
        }
        this.attackAnimationState.animateWhen(
            atk > 0 && this.tickCount - atk < 20, this.tickCount
        );

        int blk = this.entityData.get(BLOCK_TICK);
        if (blk != this.lastBlockTick && blk > 0) {
            this.lastBlockTick = blk;
            this.blockAnimationState.start(this.tickCount);
        }
        this.blockAnimationState.animateWhen(
            blk > 0 && this.tickCount - blk < 10, this.tickCount
        );
    }

    private void triggerAttackAnimation() {
        this.entityData.set(ATTACK_TICK, this.tickCount);
    }

    private void triggerBlockAnimation() {
        this.entityData.set(BLOCK_TICK, this.tickCount);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.blockCooldown <= 0 && this.random.nextFloat() < 0.35F && source.getEntity() instanceof LivingEntity) {
            this.blockCooldown = 60;
            triggerBlockAnimation();
            amount *= 0.5F;
        }
        return super.hurtServer(level, source, amount);
    }

    public static class OrcMeleeGoal extends MeleeAttackGoal {
        private final OrcEntity orc;

        public OrcMeleeGoal(OrcEntity orc, double speedModifier, int attackInterval) {
            super(orc, speedModifier, true);
            this.orc = orc;
        }

        @Override
        protected int getAttackInterval() {
            return 30;
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            boolean willHit = this.isTimeToAttack() && this.canPerformAttack(target);
            if (willHit && !this.orc.level().isClientSide()) {
                this.orc.triggerAttackAnimation();
            }
            super.checkAndPerformAttack(target);
        }
    }
}
