package com.rpg.entity.tiger;

import com.rpg.registry.ModEffects;
import com.rpg.registry.ModEntities;
import com.rpg.registry.ModItems;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

public class TigerEntity extends Animal implements NeutralMob {

    public static final byte EVENT_PAW_RIGHT = 100;
    public static final byte EVENT_PAW_LEFT = 101;
    public static final byte EVENT_LEAP = 102;
    public static final byte EVENT_TAIL_FLICK = 103;

    private static final EntityDataAccessor<Boolean> WHITE = SynchedEntityData.defineId(TigerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> RUNNING = SynchedEntityData.defineId(TigerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SITTING = SynchedEntityData.defineId(TigerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SLEEPING = SynchedEntityData.defineId(TigerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> STEALTH_MODE = SynchedEntityData.defineId(TigerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Long> ANGER_END_TIME = SynchedEntityData.defineId(TigerEntity.class, EntityDataSerializers.LONG);

    private static final UniformInt ANGRY_TIMER = TimeUtil.rangeOfSeconds(30, 60);

    public final AnimationState pawRightAnimationState = new AnimationState();
    public final AnimationState pawLeftAnimationState = new AnimationState();
    public final AnimationState tailFlickAnimationState = new AnimationState();
    public final AnimationState leapAnimationState = new AnimationState();

    public float prevSitProgress;
    public float sitProgress;
    public float prevSleepProgress;
    public float sleepProgress;
    public float prevStealthProgress;
    public float stealthProgress;

    private EntityReference<LivingEntity> persistentAngerTarget;
    private int sittingTime;
    private int maxSitTime = 200;

    public TigerEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 45.0)
            .add(Attributes.ATTACK_DAMAGE, 7.0)
            .add(Attributes.MOVEMENT_SPEED, 0.21)
            .add(Attributes.FOLLOW_RANGE, 20.0)
            .add(Attributes.STEP_HEIGHT, 1.0);
    }

    public static boolean canTigerSpawn(EntityType<? extends Animal> type, LevelAccessor world, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return world.getRawBrightness(pos, 0) > 8;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WHITE, false);
        builder.define(RUNNING, false);
        builder.define(SITTING, false);
        builder.define(SLEEPING, false);
        builder.define(STEALTH_MODE, false);
        builder.define(ANGER_END_TIME, -1L);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new PanicGoal(this, 1.25) {
            @Override
            public boolean canUse() {
                return TigerEntity.this.isBaby() && super.canUse();
            }
        });
        this.goalSelector.addGoal(3, new TigerMeleeGoal());
        this.goalSelector.addGoal(4, new TigerEatDroppedMeatGoal());
        this.goalSelector.addGoal(5, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(6, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.85));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));

        // Reacción defensiva y territorial de NeutralMob
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        // Detección territorial activa: persigue a jugadores sin bendición a menos de 10 bloques
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
            (target, level) -> {
                if (this.isBaby() || target.hasEffect(ModEffects.TIGERS_BLESSING)) return false;
                if (target instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
                return this.distanceToSqr(target) <= 100.0;
            }
        ));
        // Caza esporádica de animales pequeños a corta distancia
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 300, false, false,
            (target, level) -> !this.isBaby() && target instanceof Animal && !(target instanceof TigerEntity) && this.distanceToSqr(target) <= 144.0));
        this.targetSelector.addGoal(4, new ResetUniversalAngerTargetGoal<>(this, true));
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader world) {
        return !world.containsAnyLiquid(this.getBoundingBox());
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("White", this.isWhite());
        output.putBoolean("TigerSitting", this.isSitting());
        output.putBoolean("TigerSleeping", this.isSleeping());
        this.addPersistentAngerSaveData(output);
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setWhite(input.getBooleanOr("White", false));
        this.setSitting(input.getBooleanOr("TigerSitting", false));
        this.setSleeping(input.getBooleanOr("TigerSleeping", false));
        this.readPersistentAngerSaveData(this.level(), input);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        if (this.isStealth()) {
            return null;
        }
        return this.isAngry() ? ModSoundEvents.TIGER_ANGRY : ModSoundEvents.TIGER_IDLE;
    }

    @Override
    public int getAmbientSoundInterval() {
        return this.isAngry() ? 50 : 120;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSoundEvents.TIGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSoundEvents.TIGER_HURT;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return this.isMeat(stack);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.isFood(stack)) {
            if (this.isSleeping()) {
                this.setSleeping(false);
            }
            if (this.isSitting()) {
                this.setSitting(false);
            }
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public double getVisibilityPercent(ServerLevel level, @Nullable Entity lookingEntity) {
        return this.isStealth() ? 0.2 : super.getVisibilityPercent(level, lookingEntity);
    }

    @Override
    public void travel(Vec3 vec) {
        if (this.isSitting() || this.isSleeping()) {
            if (this.getNavigation().getPath() != null) {
                this.getNavigation().stop();
            }
            vec = Vec3.ZERO;
        }
        super.travel(vec);
    }

    @Override
    public boolean causeFallDamage(double distance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        if (!recentlyHit) {
            return;
        }
        int count = 6 + this.random.nextInt(7); // 6 ~ 12
        this.spawnAtLocation(level, new ItemStack(this.isOnFire() ? Items.COOKED_BEEF : Items.BEEF, count));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && source.getEntity() instanceof LivingEntity hurter) {
            if (hurter.hasEffect(ModEffects.TIGERS_BLESSING)) {
                hurter.removeEffect(ModEffects.TIGERS_BLESSING);
            }
        }
        return hurt;
    }

    @Override
    public void handleEntityEvent(byte status) {
        if (status == EVENT_PAW_RIGHT) {
            this.pawRightAnimationState.start(this.tickCount);
        } else if (status == EVENT_PAW_LEFT) {
            this.pawLeftAnimationState.start(this.tickCount);
        } else if (status == EVENT_LEAP) {
            this.leapAnimationState.start(this.tickCount);
        } else if (status == EVENT_TAIL_FLICK) {
            this.tailFlickAnimationState.start(this.tickCount);
        } else {
            super.handleEntityEvent(status);
        }
    }

    @Override
    public void tick() {
        super.tick();

        this.prevSitProgress = this.sitProgress;
        this.prevSleepProgress = this.sleepProgress;
        this.prevStealthProgress = this.stealthProgress;

        if (this.isSitting()) {
            if (this.sitProgress < 5.0F) this.sitProgress++;
        } else if (this.sitProgress > 0.0F) {
            this.sitProgress--;
        }

        if (this.isSleeping()) {
            if (this.sleepProgress < 5.0F) this.sleepProgress++;
        } else if (this.sleepProgress > 0.0F) {
            this.sleepProgress--;
        }

        if (this.isStealth()) {
            if (this.stealthProgress < 10.0F) this.stealthProgress += 0.5F;
        } else if (this.stealthProgress > 0.0F) {
            this.stealthProgress -= 0.5F;
        }

        if (!this.level().isClientSide()) {
            this.setSprinting(this.isRunning());

            if ((this.isSitting() || this.isSleeping()) && (++this.sittingTime > this.maxSitTime || this.getTarget() != null || this.isInLove() || this.isInWater())) {
                this.setSitting(false);
                this.setSleeping(false);
                this.sittingTime = 0;
                this.maxSitTime = 120 + this.random.nextInt(120);
            }

            if (this.getTarget() == null && this.getDeltaMovement().lengthSqr() < 0.03 && !this.isSleeping() && !this.isSitting() && !this.isInWater() && this.random.nextInt(150) == 0) {
                this.sittingTime = 0;
                if (this.random.nextBoolean()) {
                    this.maxSitTime = 120 + this.random.nextInt(250);
                    this.setSitting(true);
                    this.setSleeping(false);
                } else {
                    this.maxSitTime = 180 + this.random.nextInt(300);
                    this.setSitting(false);
                    this.setSleeping(true);
                }
            }

            if (this.getDeltaMovement().lengthSqr() < 0.03 && !this.isSleeping() && !this.isSitting() && this.random.nextInt(100) == 0) {
                this.level().broadcastEntityEvent(this, EVENT_TAIL_FLICK);
            }
        }

        if (this.getTarget() != null && this.getTarget().hasEffect(ModEffects.TIGERS_BLESSING)) {
            this.setTarget(null);
            this.setLastHurtByMob(null);
        }
    }

    public boolean isMeat(ItemStack stack) {
        FoodProperties food = stack.get(net.minecraft.core.component.DataComponents.FOOD);
        if (food == null) return false;
        return stack.is(Items.PORKCHOP) || stack.is(Items.COOKED_PORKCHOP)
            || stack.is(Items.CHICKEN) || stack.is(Items.COOKED_CHICKEN)
            || stack.is(Items.BEEF) || stack.is(Items.COOKED_BEEF)
            || stack.is(Items.MUTTON) || stack.is(Items.COOKED_MUTTON)
            || stack.is(Items.RABBIT) || stack.is(Items.COOKED_RABBIT);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        TigerEntity baby = ModEntities.TIGER.create(level, EntitySpawnReason.BREEDING);
        if (baby != null) {
            boolean otherWhite = otherParent instanceof TigerEntity tiger && tiger.isWhite();
            double whiteChance = 0.10;
            if (this.isWhite() && otherWhite) {
                whiteChance = 0.80;
            } else if (this.isWhite() || otherWhite) {
                whiteChance = 0.40;
            }
            baby.setWhite(this.random.nextDouble() < whiteChance);
            baby.setBaby(true);
        }
        return baby;
    }

    @Override
    public long getPersistentAngerEndTime() {
        return this.entityData.get(ANGER_END_TIME);
    }

    @Override
    public void setPersistentAngerEndTime(long endTime) {
        this.entityData.set(ANGER_END_TIME, endTime);
    }

    @Nullable
    @Override
    public EntityReference<LivingEntity> getPersistentAngerTarget() {
        return this.persistentAngerTarget;
    }

    @Override
    public void setPersistentAngerTarget(@Nullable EntityReference<LivingEntity> target) {
        this.persistentAngerTarget = target;
    }

    @Override
    public void startPersistentAngerTimer() {
        this.setTimeToRemainAngry(ANGRY_TIMER.sample(this.random));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        this.updatePersistentAnger(level, false);
        super.customServerAiStep(level);
    }

    public boolean isWhite() {
        return this.entityData.get(WHITE);
    }

    public void setWhite(boolean white) {
        this.entityData.set(WHITE, white);
    }

    public boolean isRunning() {
        return this.entityData.get(RUNNING);
    }

    public void setRunning(boolean running) {
        this.entityData.set(RUNNING, running);
    }

    public boolean isSitting() {
        return this.entityData.get(SITTING);
    }

    public void setSitting(boolean sitting) {
        this.entityData.set(SITTING, sitting);
    }

    @Override
    public boolean isSleeping() {
        return this.entityData.get(SLEEPING);
    }

    public void setSleeping(boolean sleeping) {
        this.entityData.set(SLEEPING, sleeping);
    }

    public boolean isStealth() {
        return this.entityData.get(STEALTH_MODE);
    }

    public void setStealth(boolean stealth) {
        this.entityData.set(STEALTH_MODE, stealth);
    }

    public float getSitProgress(float partialTicks) {
        return Mth.lerp(partialTicks, this.prevSitProgress, this.sitProgress);
    }

    public float getSleepProgress(float partialTicks) {
        return Mth.lerp(partialTicks, this.prevSleepProgress, this.sleepProgress);
    }

    public float getStealthProgress(float partialTicks) {
        return Mth.lerp(partialTicks, this.prevStealthProgress, this.stealthProgress);
    }

    private class TigerMeleeGoal extends Goal {
        private int jumpCooldown = 0;
        private int attackCooldown = 0;
        private boolean isLeaping = false;

        public TigerMeleeGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = TigerEntity.this.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void tick() {
            if (this.jumpCooldown > 0) {
                this.jumpCooldown--;
            }
            if (this.attackCooldown > 0) {
                this.attackCooldown--;
            }

            LivingEntity target = TigerEntity.this.getTarget();
            if (target != null && target.isAlive()) {
                double dist = TigerEntity.this.distanceTo(target);

                // Sigilo a larga distancia (> 16 bloques)
                if (dist > 16.0) {
                    TigerEntity.this.setRunning(false);
                    TigerEntity.this.setStealth(true);
                } else {
                    TigerEntity.this.setStealth(false);
                    TigerEntity.this.setRunning(true);
                }

                // Ataque 1: Salto ofensivo único y potente (entre 5.0 y 10.0 bloques)
                if (dist >= 5.0 && dist <= 10.0 && TigerEntity.this.onGround() && this.jumpCooldown <= 0) {
                    TigerEntity.this.level().broadcastEntityEvent(TigerEntity.this, EVENT_LEAP);
                    this.jumpCooldown = 80;
                    this.isLeaping = true;

                    TigerEntity.this.getNavigation().stop();
                    Vec3 vec = target.position().subtract(TigerEntity.this.position());
                    TigerEntity.this.setYRot(-((float) Mth.atan2(vec.x, vec.z)) * (180.0F / (float) Math.PI));
                    TigerEntity.this.yBodyRot = TigerEntity.this.getYRot();

                    Vec3 delta = new Vec3(target.getX() - TigerEntity.this.getX(), 0.0, target.getZ() - TigerEntity.this.getZ());
                    if (delta.lengthSqr() > 1.0E-7) {
                        delta = delta.normalize().scale(Math.min(dist, 10.0) * 0.20F);
                    }
                    TigerEntity.this.setDeltaMovement(delta.x, 0.38 + 0.06 * Mth.clamp(target.getEyeY() - TigerEntity.this.getY(), 0.0, 2.0), delta.z);
                }

                // Detección de impacto del salto: un solo golpe potente con retroceso, sin enganchar
                if (this.isLeaping) {
                    boolean touched = dist < 2.2F + target.getBbWidth();
                    if (touched) {
                        target.hurtServer((ServerLevel) TigerEntity.this.level(), TigerEntity.this.damageSources().mobAttack(TigerEntity.this), 14.0F);
                        // Knockback al impactar
                        Vec3 kb = target.position().subtract(TigerEntity.this.position()).normalize().scale(0.5);
                        target.setDeltaMovement(target.getDeltaMovement().add(kb.x, 0.25, kb.z));
                        this.isLeaping = false;
                        this.attackCooldown = 25;
                    } else if (TigerEntity.this.onGround() && this.jumpCooldown < 65) {
                        this.isLeaping = false;
                    }
                }

                // Ataque 2: Zarpazo normal cuerpo a cuerpo (daño balanceado de 7.5F con cooldown)
                if (dist < 3.0F + target.getBbWidth() && this.attackCooldown <= 0 && !this.isLeaping) {
                    this.attackCooldown = 22;
                    byte pawEvent = TigerEntity.this.random.nextBoolean() ? EVENT_PAW_LEFT : EVENT_PAW_RIGHT;
                    TigerEntity.this.level().broadcastEntityEvent(TigerEntity.this, pawEvent);
                    target.hurtServer((ServerLevel) TigerEntity.this.level(), TigerEntity.this.damageSources().mobAttack(TigerEntity.this), 7.5F);
                }

                double speedMod = TigerEntity.this.isStealth() ? 0.75 : (TigerEntity.this.isRunning() ? 1.08 : 0.95);
                TigerEntity.this.getNavigation().moveTo(target, speedMod);
            }
        }

        @Override
        public void stop() {
            TigerEntity.this.setStealth(false);
            TigerEntity.this.setRunning(false);
            this.isLeaping = false;
        }
    }

    private class TigerEatDroppedMeatGoal extends Goal {
        private ItemEntity targetItem;
        private int eatCooldown = 0;

        public TigerEatDroppedMeatGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.eatCooldown > 0) {
                this.eatCooldown--;
                return false;
            }
            if (TigerEntity.this.getTarget() != null || TigerEntity.this.isSleeping()) {
                return false;
            }

            AABB searchBox = TigerEntity.this.getBoundingBox().inflate(10.0, 3.0, 10.0);
            List<ItemEntity> items = TigerEntity.this.level().getEntitiesOfClass(ItemEntity.class, searchBox, item -> {
                return item.isAlive() && item.onGround() && !item.hasPickUpDelay() && TigerEntity.this.isMeat(item.getItem());
            });

            if (items.isEmpty()) {
                return false;
            }

            items.sort((a, b) -> Double.compare(TigerEntity.this.distanceToSqr(a), TigerEntity.this.distanceToSqr(b)));
            this.targetItem = items.get(0);
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.targetItem != null && this.targetItem.isAlive() && this.targetItem.onGround() && TigerEntity.this.getTarget() == null && !TigerEntity.this.isSleeping();
        }

        @Override
        public void start() {
            if (TigerEntity.this.isSitting()) {
                TigerEntity.this.setSitting(false);
            }
            TigerEntity.this.getNavigation().moveTo(this.targetItem, 1.0);
        }

        @Override
        public void tick() {
            if (this.targetItem == null || !this.targetItem.isAlive()) {
                return;
            }

            TigerEntity.this.getLookControl().setLookAt(this.targetItem, 30.0F, 30.0F);

            double distSqr = TigerEntity.this.distanceToSqr(this.targetItem);
            if (distSqr <= 2.25) {
                TigerEntity.this.getNavigation().stop();
                this.eatItem(this.targetItem);
                this.eatCooldown = 25;
                this.targetItem = null;
            } else {
                if (TigerEntity.this.tickCount % 8 == 0) {
                    TigerEntity.this.getNavigation().moveTo(this.targetItem, 1.0);
                }
            }
        }

        private void eatItem(ItemEntity itemEntity) {
            ItemStack stack = itemEntity.getItem();
            if (stack.isEmpty()) return;

            TigerEntity.this.gameEvent(GameEvent.EAT);
            TigerEntity.this.playSound(SoundEvents.GENERIC_EAT.value(), 1.0F, 0.9F);
            TigerEntity.this.heal(6.0F);

            if (TigerEntity.this.isBaby()) {
                TigerEntity.this.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-TigerEntity.this.getAge()), true);
            } else {
                // Alimentar tirando comida al suelo otorga el efecto de Tiger's Blessing
                Player recipient = null;
                if (itemEntity.getOwner() instanceof Player player) {
                    recipient = player;
                } else {
                    recipient = TigerEntity.this.level().getNearestPlayer(TigerEntity.this, 12.0);
                }

                if (recipient != null) {
                    recipient.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        ModEffects.TIGERS_BLESSING,
                        12000,
                        0,
                        false,
                        true,
                        true
                    ));
                    TigerEntity.this.setTarget(null);
                    TigerEntity.this.setLastHurtByMob(null);
                    TigerEntity.this.stopBeingAngry();
                }
            }

            stack.shrink(1);
            if (stack.isEmpty()) {
                itemEntity.discard();
            }
        }

        @Override
        public void stop() {
            this.targetItem = null;
        }
    }
}
