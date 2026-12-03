package com.rpg.entity.crocodile;

import com.rpg.entity.marine.CrabEntity;
import com.rpg.registry.ModBlocks;
import com.rpg.registry.ModEntities;
import com.rpg.registry.ModItems;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.goal.BreathAirGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class CrocodileEntity extends TamableAnimal {

    public static final byte EVENT_LUNGE = 100;
    public static final byte EVENT_DEATHROLL = 101;

    private static final EntityDataAccessor<Boolean> SITTING = SynchedEntityData.defineId(CrocodileEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DESERT = SynchedEntityData.defineId(CrocodileEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HAS_EGG = SynchedEntityData.defineId(CrocodileEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> STUN_TICKS = SynchedEntityData.defineId(CrocodileEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BASKING_TYPE = SynchedEntityData.defineId(CrocodileEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CROWNED = SynchedEntityData.defineId(CrocodileEntity.class, EntityDataSerializers.BOOLEAN);

    public final AnimationState lungeAnimationState = new AnimationState();
    public final AnimationState deathRollAnimationState = new AnimationState();

    public float prevGroundProgress;
    public float groundProgress;
    public float prevSwimProgress;
    public float swimProgress;
    public float prevBaskingProgress;
    public float baskingProgress;
    public float prevGrabProgress;
    public float grabProgress;

    private int baskingTimer;
    private int deathRollTimer;
    private int lungeCooldown;
    private int passengerDamageTimer;
    private int grappledPlayerTicks;
    @Nullable
    private UUID grappledPlayerUuid;

    public CrocodileEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
        this.moveControl = new CrocodileMoveControl(this);
        this.lookControl = new SmoothSwimmingLookControl(this, 20);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 30.0)
            .add(Attributes.FOLLOW_RANGE, 16.0)
            .add(Attributes.ARMOR, 8.0)
            .add(Attributes.ATTACK_DAMAGE, 10.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.4)
            .add(Attributes.MOVEMENT_SPEED, 0.25)
            .add(Attributes.STEP_HEIGHT, 1.0)
            .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SITTING, false);
        builder.define(DESERT, false);
        builder.define(HAS_EGG, false);
        builder.define(STUN_TICKS, 0);
        builder.define(BASKING_TYPE, 0);
        builder.define(CROWNED, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new CrocodileDragToWaterGoal(this));
        this.goalSelector.addGoal(3, new CrocodileLayEggGoal(this, 1.0));
        this.goalSelector.addGoal(4, new CrocodileBreedGoal(this, 1.0));
        this.goalSelector.addGoal(5, new BreathAirGoal(this));
        this.goalSelector.addGoal(6, new CrocodileAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 1.0, 40));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this, CrocodileEntity.class, CrabEntity.class));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (target, lvl) -> this.isAngryAtTarget(target)));
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Animal.class, 20, true, false, (target, lvl) -> !this.isTame() && !this.isBaby() && !(target instanceof CrocodileEntity) && !(target instanceof CrabEntity) && target.getBbWidth() < this.getBbWidth()));
        this.targetSelector.addGoal(6, new NearestAttackableTargetGoal<>(this, Monster.class, 20, true, false, (target, lvl) -> !this.isTame() && !this.isBaby() && !(target instanceof Creeper)));
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof CrocodileEntity || target instanceof CrabEntity) {
            return false;
        }
        if (this.isBaby()) {
            return false;
        }
        return super.canAttack(target);
    }

    private boolean isAngryAtTarget(LivingEntity target) {
        if (this.isTame() || this.isBaby()) {
            return false;
        }
        if (target instanceof CrocodileEntity || target instanceof CrabEntity) {
            return false;
        }
        if (target instanceof Player player && player.isCreative()) {
            return false;
        }
        return true;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
        BlockPos pos = this.blockPosition();
        boolean isSandy = level.getBiome(pos).is(BiomeTags.HAS_DESERT_PYRAMID) || level.getBiome(pos).getRegisteredName().contains("desert");
        this.setDesert(isSandy);
        this.setBaskingType(this.random.nextInt(2));
        return super.finalizeSpawn(level, difficulty, reason, spawnData);
    }

    @Override
    public void tick() {
        super.tick();

        this.prevGroundProgress = this.groundProgress;
        this.prevSwimProgress = this.swimProgress;
        this.prevBaskingProgress = this.baskingProgress;
        this.prevGrabProgress = this.grabProgress;

        boolean inWater = this.isInWater();
        if (inWater) {
            this.swimProgress = Math.min(10.0F, this.swimProgress + 1.0F);
            this.groundProgress = Math.max(0.0F, this.groundProgress - 1.0F);
        } else {
            this.swimProgress = Math.max(0.0F, this.swimProgress - 1.0F);
            this.groundProgress = Math.min(10.0F, this.groundProgress + 1.0F);
        }

        boolean basking = !inWater && this.isSitting();
        if (basking) {
            this.baskingProgress = Math.min(10.0F, this.baskingProgress + 1.0F);
        } else {
            this.baskingProgress = Math.max(0.0F, this.baskingProgress - 1.0F);
        }

        boolean grabbing = !this.getPassengers().isEmpty() || this.grappledPlayerTicks > 0;
        if (grabbing) {
            this.grabProgress = Math.min(10.0F, this.grabProgress + 1.0F);
        } else {
            this.grabProgress = Math.max(0.0F, this.grabProgress - 1.0F);
        }

        if (this.lungeCooldown > 0) {
            this.lungeCooldown--;
        }

        int stun = this.getStunTicks();
        if (stun > 0) {
            this.setStunTicks(stun - 1);
            if (this.level().isClientSide() && stun % 2 == 0) {
                this.level().addParticle(ParticleTypes.CRIT, this.getX(), this.getEyeY() + 0.3, this.getZ(), 0.0, 0.0, 0.0);
            }
        }

        if (!this.level().isClientSide()) {
            this.updateGrappledPlayer();
            this.updateDeathRoll();
            this.updateBaskingSchedule();
        }
    }

    private void updateGrappledPlayer() {
        if (this.grappledPlayerTicks > 0) {
            this.grappledPlayerTicks--;
            if (this.grappledPlayerUuid != null && this.level() instanceof ServerLevel serverLevel) {
                Entity entity = serverLevel.getEntity(this.grappledPlayerUuid);
                if (entity instanceof Player player && player.isAlive() && this.distanceToSqr(player) < 36.0) {
                    if (!this.hasPassenger(player) && this.getPassengers().isEmpty() && this.deathRollTimer <= 0) {
                        player.startRiding(this, true, false);
                    }

                    float angle = (float) (Math.PI / 180.0) * this.yBodyRot;
                    double forward = 1.8 * this.getScale();
                    double mouthX = this.getX() + forward * Mth.sin((float) Math.PI + angle);
                    double mouthY = this.getY() + 0.1;
                    double mouthZ = this.getZ() + forward * Mth.cos(angle);

                    if (!this.hasPassenger(player)) {
                        Vec3 pull = new Vec3(mouthX - player.getX(), mouthY - player.getY(), mouthZ - player.getZ());
                        player.setDeltaMovement(pull.scale(0.5));
                    }

                    player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 2, false, false, true));

                    if (this.tickCount % 20 == 0) {
                        player.hurt(this.damageSources().mobAttack(this), 2.0F);
                    }
                } else {
                    this.grappledPlayerTicks = 0;
                    this.grappledPlayerUuid = null;
                }
            }
        }
    }

    private void updateDeathRoll() {
        if (this.isInWater() && (this.grappledPlayerTicks > 0 || !this.getPassengers().isEmpty())) {
            if (this.deathRollTimer <= 0) {
                this.deathRollTimer = 60;
                this.level().broadcastEntityEvent(this, EVENT_DEATHROLL);
                this.playSound(ModSoundEvents.CROCODILE_BITE, 1.2F, 0.9F);
            }
        }

        if (this.deathRollTimer > 0) {
            this.deathRollTimer--;
            this.getNavigation().stop();
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.2, 0.0, 0.2).add(0.0, -0.015, 0.0));
            if (this.deathRollTimer % 10 == 0) {
                this.playSound(SoundEvents.GENERIC_SPLASH, 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
                for (Entity passenger : this.getPassengers()) {
                    passenger.hurt(this.damageSources().mobAttack(this), 5.0F);
                }
                if (this.grappledPlayerUuid != null && this.level() instanceof ServerLevel serverLevel) {
                    Entity entity = serverLevel.getEntity(this.grappledPlayerUuid);
                    if (entity instanceof Player player && player.isAlive() && this.distanceToSqr(player) < 16.0) {
                        player.hurt(this.damageSources().mobAttack(this), 5.0F);
                    }
                }
            }
            if (this.deathRollTimer == 0) {
                this.ejectPassengers();
                this.grappledPlayerTicks = 0;
                this.grappledPlayerUuid = null;
                this.lungeCooldown = 40;
            }
        }
    }

    private void updateBaskingSchedule() {
        if (!this.isInWater() && this.onGround() && !this.isTame()) {
            if (!this.isSitting() && this.baskingTimer == 0 && this.getTarget() == null && this.getNavigation().isDone()) {
                this.setOrderedToSit(true);
                this.baskingTimer = 800 + this.random.nextInt(600);
            } else if (this.isSitting()) {
                if (this.baskingTimer > 0) {
                    this.baskingTimer--;
                }
                if (this.baskingTimer <= 0 || this.getTarget() != null) {
                    this.setOrderedToSit(false);
                    this.baskingTimer = -1500 - this.random.nextInt(600);
                }
            }
        } else if (this.baskingTimer < 0) {
            this.baskingTimer++;
        }
    }

    public void performLunge(LivingEntity target) {
        if (this.isBaby() || target instanceof CrocodileEntity || target instanceof CrabEntity || this.lungeCooldown > 0 || this.getStunTicks() > 0) {
            return;
        }

        this.lungeCooldown = 25;
        this.level().broadcastEntityEvent(this, EVENT_LUNGE);
        this.playSound(ModSoundEvents.CROCODILE_BITE, 1.0F, 1.0F);

        float yaw = this.getYRot() * ((float) Math.PI / 180.0F);
        this.setDeltaMovement(this.getDeltaMovement().add(-Mth.sin(yaw) * 0.25, 0.1, Mth.cos(yaw) * 0.25));

        boolean isBlocked = target.isBlocking();
        if (isBlocked) {
            if (target instanceof Player player) {
                this.damageShieldFor(player, 10.0F);
            }
            this.setStunTicks(35 + this.random.nextInt(15));
            return;
        }

        target.hurt(this.damageSources().mobAttack(this), 10.0F);

        if (target instanceof Player player) {
            this.grappledPlayerTicks = 140;
            this.grappledPlayerUuid = player.getUUID();
            player.startRiding(this, true, false);
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 140, 2, false, false, true));
        } else if (target.getBbWidth() < this.getBbWidth() && this.getPassengers().isEmpty()) {
            target.startRiding(this, true, false);
        }
    }

    private void damageShieldFor(Player holder, float damage) {
        ItemStack shield = holder.getUseItem();
        if (shield.is(Items.SHIELD)) {
            holder.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(shield.getItem()));
            shield.hurtAndBreak(1 + Mth.floor(damage), (ServerLevel) this.level(), holder instanceof ServerPlayer sp ? sp : null, item -> {});
            if (shield.isEmpty()) {
                InteractionHand hand = holder.getUsedItemHand();
                holder.setItemSlot(hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                holder.playSound(SoundEvents.SHIELD_BREAK.value(), 0.8F, 0.8F + this.random.nextFloat() * 0.4F);
            }
        }
    }

    @Override
    public void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        if (this.hasPassenger(passenger)) {
            float angle = (float) (Math.PI / 180.0) * this.yBodyRot;
            double forward = 1.8 * this.getScale();
            double extraX = forward * Mth.sin((float) Math.PI + angle);
            double extraZ = forward * Mth.cos(angle);
            moveFunction.accept(passenger, this.getX() + extraX, this.getY() + 0.1, this.getZ() + extraZ);

            this.passengerDamageTimer++;
            if (this.passengerDamageTimer % 40 == 0) {
                passenger.hurt(this.damageSources().mobAttack(this), 2.0F);
            }
        }
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isSitting()) {
            super.travel(Vec3.ZERO);
        } else if (this.isInWater()) {
            float swimSpeed = this.getSpeed() * 0.1F;
            this.moveRelative(swimSpeed, travelVector);
            if (Math.abs(travelVector.y) > 0.001) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0, travelVector.y * swimSpeed * 0.6, 0.0));
            }
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.85));
        } else {
            super.travel(travelVector);
        }
    }

    @Override
    protected void travelInWater(Vec3 travelVector, double speed, boolean flag, double d2) {
        float swimSpeed = this.getSpeed() * 0.1F;
        this.moveRelative(swimSpeed, travelVector);
        if (Math.abs(travelVector.y) > 0.001) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, travelVector.y * swimSpeed * 0.6, 0.0));
        }
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.85));
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public int getMaxAirSupply() {
        return 4800;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);

        if (itemstack.is(Items.NAME_TAG)) {
            return super.mobInteract(player, hand);
        }

        boolean isMeat = itemstack.is(ItemTags.MEAT) || (itemstack.has(DataComponents.FOOD) && isEdibleMeat(itemstack));

        if (this.isBaby() && !this.isTame() && isMeat) {
            itemstack.consume(1, player);
            this.tame(player);
            this.setOrderedToSit(true);
            this.level().broadcastEntityEvent(this, (byte) 7);
            this.playSound(SoundEvents.GENERIC_EAT.value(), 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }

        if (this.isTame() && isMeat && this.getHealth() < this.getMaxHealth()) {
            itemstack.consume(1, player);
            this.heal(10.0F);
            this.gameEvent(GameEvent.EAT);
            this.playSound(SoundEvents.GENERIC_EAT.value(), 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }

        if (this.isTame() && this.isOwnedBy(player) && !this.isFood(itemstack)) {
            this.setOrderedToSit(!this.isSitting());
            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    private boolean isEdibleMeat(ItemStack stack) {
        FoodProperties props = stack.get(DataComponents.FOOD);
        if (props == null) return false;
        return stack.is(Items.BEEF) || stack.is(Items.COOKED_BEEF) || stack.is(Items.PORKCHOP)
            || stack.is(Items.COOKED_PORKCHOP) || stack.is(Items.CHICKEN) || stack.is(Items.COOKED_CHICKEN)
            || stack.is(Items.MUTTON) || stack.is(Items.COOKED_MUTTON) || stack.is(Items.ROTTEN_FLESH);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.ROTTEN_FLESH);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        if (!recentlyHit) {
            return;
        }
        int scutes = this.random.nextInt(3);
        if (scutes > 0) {
            this.spawnAtLocation(level, new ItemStack(ModItems.CROCODILE_SCUTE, scutes));
        }
    }

    @Override
    protected void ageBoundaryReached() {
        super.ageBoundaryReached();
        if (!this.isBaby() && this.level() instanceof ServerLevel serverLevel) {
            this.spawnAtLocation(serverLevel, new ItemStack(ModItems.CROCODILE_SCUTE, this.random.nextInt(2) + 1));
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isInvulnerableTo(level, source)) {
            return false;
        }
        this.setOrderedToSit(false);
        Entity attacker = source.getEntity();
        if (attacker != null) {
            if ((this.grappledPlayerUuid != null && attacker.getUUID().equals(this.grappledPlayerUuid)) || this.hasPassenger(attacker)) {
                if (amount >= 4.0F) {
                    this.grappledPlayerTicks = 0;
                    this.grappledPlayerUuid = null;
                    this.ejectPassengers();
                    this.setStunTicks(30);
                    this.playSound(ModSoundEvents.CROCODILE_HURT, 1.0F, 1.0F);
                }
            }
            if (this.isTame() && !(attacker instanceof Player)) {
                amount = (amount + 1.0F) / 3.0F;
            }
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        return source.is(DamageTypes.DROWN) || source.is(DamageTypes.IN_WALL) || super.isInvulnerableTo(level, source);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == EVENT_LUNGE) {
            this.lungeAnimationState.start(this.tickCount);
        } else if (id == EVENT_DEATHROLL) {
            this.deathRollAnimationState.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("CrocodileSitting", this.isSitting());
        output.putBoolean("Desert", this.isDesert());
        output.putBoolean("HasEgg", this.hasEgg());
        output.putInt("BaskingType", this.getBaskingType());
        output.putInt("StunTicks", this.getStunTicks());
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setOrderedToSit(input.getBooleanOr("CrocodileSitting", false));
        this.setDesert(input.getBooleanOr("Desert", false));
        this.setHasEgg(input.getBooleanOr("HasEgg", false));
        this.setBaskingType(input.getIntOr("BaskingType", 0));
        this.setStunTicks(input.getIntOr("StunTicks", 0));
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return null; // El huevo es puesto de forma natural en el sustrato por la madre
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isBaby() ? ModSoundEvents.CROCODILE_BABY : ModSoundEvents.CROCODILE_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSoundEvents.CROCODILE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSoundEvents.CROCODILE_HURT;
    }

    public boolean isSitting() {
        return this.entityData.get(SITTING);
    }

    public void setOrderedToSit(boolean sit) {
        this.entityData.set(SITTING, sit);
    }

    public boolean isDesert() {
        return this.entityData.get(DESERT);
    }

    public void setDesert(boolean desert) {
        this.entityData.set(DESERT, desert);
    }

    public boolean hasEgg() {
        return this.entityData.get(HAS_EGG);
    }

    public void setHasEgg(boolean hasEgg) {
        this.entityData.set(HAS_EGG, hasEgg);
    }

    public int getStunTicks() {
        return this.entityData.get(STUN_TICKS);
    }

    public void setStunTicks(int stun) {
        this.entityData.set(STUN_TICKS, stun);
    }

    public int getBaskingType() {
        return this.entityData.get(BASKING_TYPE);
    }

    public void setBaskingType(int type) {
        this.entityData.set(BASKING_TYPE, type);
    }

    public boolean isCrowned() {
        if (this.hasCustomName()) {
            String name = ChatFormatting.stripFormatting(this.getName().getString()).toLowerCase();
            return name.contains("crown") || name.contains("king") || name.contains("rool");
        }
        return this.entityData.get(CROWNED);
    }

    public BlockPos findNearestWater(int radius) {
        BlockPos current = this.blockPosition();
        BlockPos nearest = null;
        double nearestDistSq = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(current.offset(-radius, -3, -radius), current.offset(radius, 3, radius))) {
            if (this.level().getFluidState(pos).is(FluidTags.WATER)) {
                double distSq = current.distSqr(pos);
                if (distSq < nearestDistSq) {
                    nearestDistSq = distSq;
                    nearest = pos.immutable();
                }
            }
        }
        return nearest;
    }

    public int getGrappledPlayerTicks() {
        return this.grappledPlayerTicks;
    }

    @Override
    public boolean dismountsUnderwater() {
        return false;
    }

    public static class CrocodileBreedGoal extends BreedGoal {
        private final CrocodileEntity crocodile;

        public CrocodileBreedGoal(CrocodileEntity crocodile, double speed) {
            super(crocodile, speed);
            this.crocodile = crocodile;
        }

        @Override
        public boolean canUse() {
            return super.canUse() && !this.crocodile.hasEgg();
        }

        @Override
        protected void breed() {
            ServerPlayer serverPlayer = this.animal.getLoveCause();
            if (serverPlayer == null && this.partner.getLoveCause() != null) {
                serverPlayer = this.partner.getLoveCause();
            }
            if (serverPlayer != null) {
                serverPlayer.awardStat(Stats.ANIMALS_BRED);
                CriteriaTriggers.BRED_ANIMALS.trigger(serverPlayer, this.animal, this.partner, null);
            }
            this.crocodile.setHasEgg(true);
            this.animal.resetLove();
            this.partner.resetLove();
            this.animal.setAge(6000);
            this.partner.setAge(6000);
            RandomSource random = this.animal.getRandom();
            if (Boolean.TRUE.equals(this.level.getGameRules().get(GameRules.MOB_DROPS))) {
                this.level.addFreshEntity(new ExperienceOrb(this.level, this.animal.getX(), this.animal.getY(), this.animal.getZ(), random.nextInt(7) + 1));
            }
        }
    }

    public static class CrocodileMoveControl extends MoveControl {
        private final CrocodileEntity crocodile;

        public CrocodileMoveControl(CrocodileEntity crocodile) {
            super(crocodile);
            this.crocodile = crocodile;
        }

        @Override
        public void tick() {
            if (this.crocodile.isInWater()) {
                if (this.operation != Operation.MOVE_TO || this.crocodile.getNavigation().isDone()) {
                    this.crocodile.setSpeed(0.0F);
                    this.crocodile.setXxa(0.0F);
                    this.crocodile.setYya(0.0F);
                    this.crocodile.setZza(0.0F);
                    return;
                }

                double dx = this.wantedX - this.crocodile.getX();
                double dy = this.wantedY - this.crocodile.getY();
                double dz = this.wantedZ - this.crocodile.getZ();
                double distSq = dx * dx + dy * dy + dz * dz;

                if (distSq < 2.5E-7) {
                    this.crocodile.setZza(0.0F);
                    this.crocodile.setYya(0.0F);
                    return;
                }

                float targetYaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
                this.crocodile.setYRot(this.rotlerp(this.crocodile.getYRot(), targetYaw, 10.0F));
                this.crocodile.yBodyRot = this.crocodile.getYRot();
                this.crocodile.yHeadRot = this.crocodile.getYRot();

                float speed = (float) (this.speedModifier * this.crocodile.getAttributeValue(Attributes.MOVEMENT_SPEED));
                this.crocodile.setSpeed(speed);

                double horizDist = Math.sqrt(dx * dx + dz * dz);
                if (Math.abs(dy) > 1.0E-5 || Math.abs(horizDist) > 1.0E-5) {
                    float targetPitch = -((float) (Mth.atan2(dy, horizDist) * (180.0 / Math.PI)));
                    targetPitch = Mth.clamp(Mth.wrapDegrees(targetPitch), -85.0F, 85.0F);
                    this.crocodile.setXRot(this.rotlerp(this.crocodile.getXRot(), targetPitch, 5.0F));
                }

                float pitchRad = this.crocodile.getXRot() * ((float) Math.PI / 180.0F);
                this.crocodile.zza = Mth.cos(pitchRad);
                this.crocodile.yya = -Mth.sin(pitchRad);
            } else {
                super.tick();
            }
        }
    }
}
