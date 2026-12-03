package com.rpg.entity.illager;

import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

public class EnchanterEntity extends SpellcasterIllager {

    public static final EntityDataAccessor<Integer> DATA_ENCHANTED_TARGET_ID = SynchedEntityData.defineId(
        EnchanterEntity.class, EntityDataSerializers.INT
    );
    public static final EntityDataAccessor<Boolean> DATA_IS_CASTING = SynchedEntityData.defineId(
        EnchanterEntity.class, EntityDataSerializers.BOOLEAN
    );

    public final AnimationState castingAnimationState = new AnimationState();
    public final AnimationState generalAnimationState = new AnimationState();

    private LivingEntity clientCachedTarget = null;
    private int clientCachedTargetId = -1;
    private int beamSoundLoopTimer = 0;

    public EnchanterEntity(EntityType<? extends SpellcasterIllager> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 10;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ENCHANTED_TARGET_ID, -1);
        builder.define(DATA_IS_CASTING, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new RaiderOpenDoorGoal(this));
        this.goalSelector.addGoal(2, new EnchantAllyGoal(this));
        // Huye activamente del jugador y golems a gran velocidad cuando no está encantando a ningún mob
        this.goalSelector.addGoal(3, new FleeWhenAloneGoal<>(this, Player.class, 16.0F, 1.0D, 1.25D));
        this.goalSelector.addGoal(3, new FleeWhenAloneGoal<>(this, IronGolem.class, 16.0F, 1.0D, 1.25D));
        this.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 24.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.35D)
            .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    public boolean hasEnchantedTarget() {
        return this.getEnchantedTargetId() != -1;
    }

    public int getEnchantedTargetId() {
        return this.entityData.get(DATA_ENCHANTED_TARGET_ID);
    }

    public void setEnchantedTargetId(int id) {
        this.entityData.set(DATA_ENCHANTED_TARGET_ID, id);
    }

    public boolean isCasting() {
        return this.entityData.get(DATA_IS_CASTING);
    }

    public void setCasting(boolean casting) {
        this.entityData.set(DATA_IS_CASTING, casting);
    }

    @Nullable
    public LivingEntity getEnchantedTarget() {
        int id = this.getEnchantedTargetId();
        if (id == -1) {
            return null;
        }

        if (this.level().isClientSide()) {
            if (this.clientCachedTarget != null && this.clientCachedTargetId == id && this.clientCachedTarget.isAlive()) {
                return this.clientCachedTarget;
            }
            Entity entity = this.level().getEntity(id);
            if (entity instanceof LivingEntity living && living.isAlive()) {
                this.clientCachedTarget = living;
                this.clientCachedTargetId = id;
                return living;
            }
            return null;
        }

        Entity entity = this.level().getEntity(id);
        return (entity instanceof LivingEntity living && living.isAlive()) ? living : null;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            if (this.isCasting()) {
                this.castingAnimationState.startIfStopped(this.tickCount);
                this.generalAnimationState.stop();
            } else {
                this.generalAnimationState.startIfStopped(this.tickCount);
                this.castingAnimationState.stop();
            }

            LivingEntity target = this.getEnchantedTarget();
            if (target != null && target.isAlive()) {
                // Partículas mágicas magenta y glifos entre el Enchanter y el aliado
                Vec3 start = this.getEyePosition();
                Vec3 end = target.getEyePosition();
                Vec3 dir = end.subtract(start);
                double dist = dir.length();
                if (dist > 0.5 && this.random.nextFloat() < 0.65F) {
                    double progress = this.random.nextDouble();
                    Vec3 pos = start.add(dir.scale(progress));
                    this.level().addParticle(
                        ParticleTypes.ENCHANT,
                        pos.x + (this.random.nextDouble() - 0.5) * 0.3,
                        pos.y + (this.random.nextDouble() - 0.5) * 0.3,
                        pos.z + (this.random.nextDouble() - 0.5) * 0.3,
                        0.0, 0.05, 0.0
                    );
                    this.level().addParticle(
                        ParticleTypes.WITCH,
                        pos.x + (this.random.nextDouble() - 0.5) * 0.25,
                        pos.y + (this.random.nextDouble() - 0.5) * 0.25,
                        pos.z + (this.random.nextDouble() - 0.5) * 0.25,
                        0.0, 0.02, 0.0
                    );
                }
            }
        } else {
            LivingEntity target = this.getEnchantedTarget();
            if (target != null) {
                if (!target.isAlive() || target.isRemoved() || this.distanceToSqr(target) > 324.0D) { // 18 bloques
                    this.setEnchantedTargetId(-1);
                    this.setCasting(false);
                } else {
                    // Mantiene rotación hacia el aliado encantado
                    this.getLookControl().setLookAt(target, 30.0F, 30.0F);

                    // Refresca continuamente los encantamientos sobre el objetivo
                    target.addEffect(new MobEffectInstance(MobEffects.SPEED, 40, 1, false, false, true));      // Velocidad II
                    target.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 40, 1, false, false, true));   // Fuerza II
                    target.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 40, 0, false, false, true)); // Resistencia I

                    // Sonido de bucle del rayo
                    this.beamSoundLoopTimer++;
                    if (this.beamSoundLoopTimer >= 35) {
                        this.beamSoundLoopTimer = 0;
                        this.level().playSound(
                            null,
                            this.getX(), this.getY(), this.getZ(),
                            ModSoundEvents.ENCHANTER_BEAM_LOOP,
                            SoundSource.HOSTILE,
                            0.75F,
                            1.0F
                        );
                    }
                }
            } else {
                this.beamSoundLoopTimer = 0;
            }
        }
    }

    @Override
    public void applyRaidBuffs(ServerLevel level, int wave, boolean isLeader) {
        // En olas altas de asalto, se otorga resistencia base al propio Enchanter
        if (wave >= 4) {
            this.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, Integer.MAX_VALUE, 0, false, false));
        }
    }

    @Override
    public SoundEvent getCelebrateSound() {
        return ModSoundEvents.ENCHANTER_ATTACK;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSoundEvents.ENCHANTER_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSoundEvents.ENCHANTER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSoundEvents.ENCHANTER_DEATH;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        if (!recentlyHit) {
            return;
        }
        int emeralds = 6 + this.random.nextInt(25); // 6 ~ 30 esmeraldas
        this.spawnAtLocation(level, new ItemStack(Items.EMERALD, emeralds));
    }

    @Override
    protected SoundEvent getCastingSoundEvent() {
        return ModSoundEvents.ENCHANTER_SPELL;
    }

    @Override
    protected boolean considersEntityAsAlly(Entity entity) {
        if (super.considersEntityAsAlly(entity)) {
            return true;
        }
        if (entity instanceof Raider) {
            return true;
        }
        return entity instanceof Monster && !(entity instanceof Creeper);
    }

    @Override
    public boolean canAttack(LivingEntity entity) {
        // El Enchanter no ataca directamente, solo apoya a sus aliados
        return false;
    }

    @Override
    public AbstractIllager.IllagerArmPose getArmPose() {
        if (this.isCasting()) {
            return AbstractIllager.IllagerArmPose.SPELLCASTING;
        }
        return AbstractIllager.IllagerArmPose.CROSSED;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("EnchantedTargetId", this.getEnchantedTargetId());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setEnchantedTargetId(input.getIntOr("EnchantedTargetId", -1));
    }

    /**
     * Meta de IA: Búsqueda, aproximación y canalización de encantamientos a aliados.
     */
    static class EnchantAllyGoal extends Goal {

        private final EnchanterEntity enchanter;
        private LivingEntity currentTarget;
        private int warmUpTicks = 0;
        private int searchCooldown = 0;

        public EnchantAllyGoal(EnchanterEntity enchanter) {
            this.enchanter = enchanter;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.enchanter.isPassenger()) {
                return false;
            }

            if (this.searchCooldown > 0) {
                this.searchCooldown--;
                return false;
            }

            this.currentTarget = this.findBestAlly();
            return this.currentTarget != null;
        }

        @Override
        public boolean canContinueToUse() {
            if (this.currentTarget == null || !this.currentTarget.isAlive() || this.currentTarget.isRemoved()) {
                return false;
            }
            return this.enchanter.distanceToSqr(this.currentTarget) <= 324.0D; // 18 bloques
        }

        @Override
        public void start() {
            this.warmUpTicks = 0;
            this.enchanter.setEnchantedTargetId(this.currentTarget.getId());
            this.enchanter.setCasting(true);

            this.enchanter.level().playSound(
                null,
                this.enchanter.getX(), this.enchanter.getY(), this.enchanter.getZ(),
                ModSoundEvents.ENCHANTER_PRE_ATTACK,
                SoundSource.HOSTILE,
                0.9F,
                1.0F
            );
            this.enchanter.level().playSound(
                null,
                this.enchanter.getX(), this.enchanter.getY(), this.enchanter.getZ(),
                ModSoundEvents.ENCHANTER_BEAM_START,
                SoundSource.HOSTILE,
                0.85F,
                1.0F
            );
        }

        @Override
        public void stop() {
            this.enchanter.setEnchantedTargetId(-1);
            this.enchanter.setCasting(false);
            this.currentTarget = null;
            this.searchCooldown = 20; // 1 segundo antes de volver a escanear aliados
        }

        @Override
        public void tick() {
            if (this.currentTarget == null) {
                return;
            }

            this.enchanter.getLookControl().setLookAt(this.currentTarget, 30.0F, 30.0F);
            double distSqr = this.enchanter.distanceToSqr(this.currentTarget);

            // Mantenerse a una distancia estratégica (entre 4 y 10 bloques) del combatiente
            if (distSqr > 100.0D) { // > 10 bloques
                this.enchanter.getNavigation().moveTo(this.currentTarget, 0.75D);
            } else if (distSqr < 16.0D) { // < 4 bloques (demasiado cerca del frente de batalla)
                Vec3 away = this.enchanter.position().subtract(this.currentTarget.position()).normalize().scale(5.0D);
                Vec3 dest = this.enchanter.position().add(away);
                this.enchanter.getNavigation().moveTo(dest.x, dest.y, dest.z, 0.75D);
            } else {
                this.enchanter.getNavigation().stop();
            }

            this.warmUpTicks++;
            if (this.warmUpTicks == 10) {
                this.enchanter.level().playSound(
                    null,
                    this.enchanter.getX(), this.enchanter.getY(), this.enchanter.getZ(),
                    ModSoundEvents.ENCHANTER_SPELL,
                    SoundSource.HOSTILE,
                    0.85F,
                    1.0F
                );
            }
        }

        @Nullable
        private LivingEntity findBestAlly() {
            List<LivingEntity> list = this.enchanter.level().getEntitiesOfClass(
                LivingEntity.class,
                this.enchanter.getBoundingBox().inflate(16.0D, 8.0D, 16.0D),
                candidate -> {
                    if (candidate == this.enchanter || !candidate.isAlive()) {
                        return false;
                    }
                    if (candidate instanceof EnchanterEntity) {
                        return false;
                    }
                    // Debe ser un Raider o un mob hostil que considere aliado
                    if (!this.enchanter.considersEntityAsAlly(candidate)) {
                        return false;
                    }
                    // Si ya tiene buffs de fuerza altos, preferir otros aliados
                    return !candidate.hasEffect(MobEffects.STRENGTH);
                }
            );

            if (list.isEmpty()) {
                return null;
            }

            // Prioridad: 1. Raiders atacando, 2. Raiders en general, 3. Otros monstruos
            LivingEntity best = null;
            int bestScore = -1;

            for (LivingEntity ally : list) {
                int score = 0;
                if (ally instanceof Raider) {
                    score += 50;
                }
                if (ally instanceof Mob mob && mob.getTarget() != null) {
                    score += 30;
                }
                // Preferir aliados cercanos a enemigos
                boolean nearPlayer = !this.enchanter.level().getEntitiesOfClass(
                    Player.class, ally.getBoundingBox().inflate(10.0D)
                ).isEmpty();
                if (nearPlayer) {
                    score += 20;
                }

                if (score > bestScore) {
                    bestScore = score;
                    best = ally;
                }
            }

            return best != null ? best : list.getFirst();
        }
    }

    static class FleeWhenAloneGoal<T extends LivingEntity> extends AvoidEntityGoal<T> {
        private final EnchanterEntity enchanter;

        public FleeWhenAloneGoal(EnchanterEntity enchanter, Class<T> entityClassToAvoid, float maxDist, double walkSpeedModifier, double sprintSpeedModifier) {
            super(enchanter, entityClassToAvoid, maxDist, walkSpeedModifier, sprintSpeedModifier);
            this.enchanter = enchanter;
        }

        @Override
        public boolean canUse() {
            if (this.enchanter.hasEnchantedTarget()) {
                return false;
            }
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (this.enchanter.hasEnchantedTarget()) {
                return false;
            }
            return super.canContinueToUse();
        }
    }
}
