package com.rpg.entity.goblin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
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
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

/**
 * Base compartida de las cuatro variantes goblin. Hereda {@link PatrollingMonster}
 * para reutilizar el goal de patrulla vanilla sin tocar PatrolSpawnerMixin.
 */
public abstract class AbstractGoblinEntity extends PatrollingMonster {

    /** Estado de la animación de ataque original (sincronizado al cliente). */
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState throwAnimationState = new AnimationState();

    private static final EntityDataAccessor<Integer> SKIN =
        SynchedEntityData.defineId(AbstractGoblinEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK_TICK =
        SynchedEntityData.defineId(AbstractGoblinEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> THROW_TICK =
        SynchedEntityData.defineId(AbstractGoblinEntity.class, EntityDataSerializers.INT);

    protected AbstractGoblinEntity(EntityType<? extends AbstractGoblinEntity> type, Level level) {
        super(type, level);
        this.xpReward = 6;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 20.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.28D)
            .add(Attributes.ATTACK_DAMAGE, 5.0D)
            .add(Attributes.ARMOR, 1.0D)
            .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SKIN, 0);
        builder.define(ATTACK_TICK, 0);
        builder.define(THROW_TICK, 0);
    }

    /** 0 = goblin_1.png, 1 = goblin_2.png. Sincronizado, sin NBT. */
    public int getSkin() {
        return this.entityData.get(SKIN);
    }

    public void setSkin(int skin) {
        this.entityData.set(SKIN, skin == 1 ? 1 : 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals(); // incluye LongDistancePatrolGoal de PatrollingMonster
        if (this.usesMeleeAttack()) {
            this.goalSelector.addGoal(1, new GoblinMeleeGoal(this, 1.0D, this.meleeAttackInterval()));
        }
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, AbstractGoblinEntity.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof AbstractGoblinEntity) {
            return false;
        }
        return super.canAttack(target);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);

        // Armas como mallas: el item se equipa y el renderer lo dibuja en la mano.
        this.setItemSlot(EquipmentSlot.MAINHAND, this.createWeaponStack());
        this.setDropChance(EquipmentSlot.MAINHAND, 0.02F);
        this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        this.setDropChance(EquipmentSlot.HEAD, 0.0F);

        if (this instanceof GoblinEntity) {
            this.setSkin(level.getRandom().nextInt(2));
        }
        return data;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        int startTick = this.entityData.get(ATTACK_TICK);
        if (startTick != this.lastAttackTick && startTick > 0) {
            this.lastAttackTick = startTick;
            this.attackAnimationState.start(this.tickCount);
        }
        this.attackAnimationState.animateWhen(
            startTick > 0 && this.tickCount - startTick < ATTACK_ANIMATION_TICKS, this.tickCount
        );

        int throwTick = this.entityData.get(THROW_TICK);
        if (throwTick != this.lastThrowTick && throwTick > 0) {
            this.lastThrowTick = throwTick;
            this.throwAnimationState.start(this.tickCount);
        }
        this.throwAnimationState.animateWhen(
            throwTick > 0 && this.tickCount - throwTick < this.throwAnimationDurationTicks(), this.tickCount
        );
    }

    /** 0.5 s a 20 TPS: duración del clip original de ataque. Solo en memoria, nunca en NBT. */
    private static final int ATTACK_ANIMATION_TICKS = 10;
    private int lastAttackTick;
    private int lastThrowTick;

    protected final void triggerAttackAnimation() {
        this.entityData.set(ATTACK_TICK, this.tickCount);
    }

    protected final void triggerThrowAnimation() {
        this.entityData.set(THROW_TICK, this.tickCount);
    }

    protected int throwAnimationDurationTicks() {
        return 16;
    }

    /** Por defecto los goblins son cuerpo a cuerpo; arqueros y bombers lo desactivan. */
    protected boolean usesMeleeAttack() {
        return true;
    }

    /** Cool-down cuerpo a cuerpo; el lancero lo alarga para compensar su alcance. */
    protected int meleeAttackInterval() {
        return 24;
    }

    protected abstract ItemStack createWeaponStack();

    /** Ataque cuerpo a cuerpo que dispara la animación de golpe de SPEC-16. */
    public static class GoblinMeleeGoal extends MeleeAttackGoal {

        private final AbstractGoblinEntity goblin;
        private final int attackInterval;

        public GoblinMeleeGoal(AbstractGoblinEntity goblin, double speedModifier, int attackInterval) {
            super(goblin, speedModifier, true);
            this.goblin = goblin;
            this.attackInterval = attackInterval;
        }

        @Override
        protected int getAttackInterval() {
            return this.attackInterval;
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            // MeleeAttackGoal llama a este método cada tick; solo animar si realmente golpea.
            boolean willHit = this.isTimeToAttack() && this.canPerformAttack(target);
            super.checkAndPerformAttack(target);
            if (willHit && (this.goblin instanceof GoblinEntity || this.goblin instanceof SpearGoblinEntity)
                && !this.goblin.level().isClientSide()) {
                this.goblin.triggerAttackAnimation();
            }
        }
    }
}
