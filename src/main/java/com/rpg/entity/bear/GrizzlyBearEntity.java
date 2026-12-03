package com.rpg.entity.bear;

import com.rpg.registry.ModEntities;
import com.rpg.registry.ModItems;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

public class GrizzlyBearEntity extends TamableAnimal implements NeutralMob {

    public static final byte EVENT_SWIPE_R = 110;
    public static final byte EVENT_SWIPE_L = 111;
    public static final byte EVENT_MAUL = 112;

    private static final EntityDataAccessor<Boolean> SITTING = SynchedEntityData.defineId(GrizzlyBearEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HONEYED = SynchedEntityData.defineId(GrizzlyBearEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> EATING = SynchedEntityData.defineId(GrizzlyBearEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SNOWY = SynchedEntityData.defineId(GrizzlyBearEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> COMMAND = SynchedEntityData.defineId(GrizzlyBearEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> ANGER_END_TIME = SynchedEntityData.defineId(GrizzlyBearEntity.class, EntityDataSerializers.LONG);

    private static final UniformInt ANGRY_TIMER = TimeUtil.rangeOfSeconds(20, 40);
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.8F, 0.65F).withEyeHeight(0.55F);

    public final AnimationState swipeRightAnimationState = new AnimationState();
    public final AnimationState swipeLeftAnimationState = new AnimationState();
    public final AnimationState maulAnimationState = new AnimationState();

    public float prevSitProgress;
    public float sitProgress;

    private int honeyedTime = 0;
    private int beehiveCooldown = 0;
    private int timeUntilNextFur;
    private int attackCooldown = 0;
    private int eatingTicks = 0;
    private int droppedFoodCooldown = 0;
    private float rideMomentum = 0.0F;
    private UUID foodGiverUuid = null;
    private EntityReference<LivingEntity> persistentAngerTarget;

    public GrizzlyBearEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
        this.timeUntilNextFur = 24000 + this.random.nextInt(24000);
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return this.isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
        if (spawnData == null) {
            spawnData = new AgeableMob.AgeableMobGroupData(0.25F);
        } else if (spawnData instanceof AgeableMob.AgeableMobGroupData groupData && groupData.getGroupSize() > 0 && this.random.nextFloat() <= groupData.getBabySpawnChance()) {
            this.setBaby(true);
        }
        return super.finalizeSpawn(level, difficulty, reason, spawnData);
    }

    @Override
    public float getVoicePitch() {
        return this.isBaby() ? (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.45F : super.getVoicePitch();
    }

    public boolean hasBabyNearby() {
        return !this.level().getEntitiesOfClass(GrizzlyBearEntity.class, this.getBoundingBox().inflate(9.0, 4.0, 9.0), GrizzlyBearEntity::isBaby).isEmpty();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 50.0)
            .add(Attributes.ATTACK_DAMAGE, 7.5)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.60)
            .add(Attributes.MOVEMENT_SPEED, 0.23)
            .add(Attributes.FOLLOW_RANGE, 24.0)
            .add(Attributes.STEP_HEIGHT, 1.0);
    }

    public static boolean canGrizzlyBearSpawn(EntityType<? extends Animal> type, LevelAccessor world, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return world.getRawBrightness(pos, 0) > 8;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SITTING, false);
        builder.define(HONEYED, false);
        builder.define(EATING, false);
        builder.define(SNOWY, false);
        builder.define(COMMAND, 0);
        builder.define(ANGER_END_TIME, -1L);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new PanicGoal(this, 1.25) {
            @Override
            public boolean canUse() {
                return GrizzlyBearEntity.this.isBaby() && super.canUse();
            }
        });
        this.goalSelector.addGoal(4, new GrizzlyMeleeGoal());
        this.goalSelector.addGoal(5, new GrizzlyBeehiveGoal(this));
        this.goalSelector.addGoal(6, new GrizzlyEatDroppedFoodGoal());
        this.goalSelector.addGoal(7, new FollowOwnerGoal(this, 1.0, 6.0F, 2.0F) {
            @Override
            public boolean canUse() {
                return super.canUse() && GrizzlyBearEntity.this.getCommand() == 1;
            }
        });
        this.goalSelector.addGoal(8, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(9, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(10, new WaterAvoidingRandomStrollGoal(this, 0.7) {
            @Override
            public boolean canUse() {
                return super.canUse() && (!GrizzlyBearEntity.this.isTame() || GrizzlyBearEntity.this.getCommand() == 2);
            }
        });
        this.goalSelector.addGoal(11, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(12, new RandomLookAroundGoal(this));

        // Metas de Objetivo (Target)
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return !GrizzlyBearEntity.this.isVehicle() && super.canUse();
            }
        });
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this) {
            @Override
            public boolean canUse() {
                return !GrizzlyBearEntity.this.isVehicle() && super.canUse();
            }
        });
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return !GrizzlyBearEntity.this.isVehicle() && super.canUse();
            }
        }.setAlertOthers());

        // Intrusión territorial con jugadores: solo ataca si no está domesticado y no está saciado de miel
        // Si hay una cría cerca, la madre defiende ferozmente en un radio mayor (9 bloques)
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 20, true, false,
            (target, level) -> {
                if (this.isTame() || this.isBaby() || this.isHoneyed() || this.isVehicle()) return false;
                if (target instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
                if (this.hasBabyNearby()) {
                    return this.distanceToSqr(target) <= 81.0; // 9 bloques si protege cría
                }
                return this.distanceToSqr(target) <= 36.0; // 6 bloques de proximidad territorial estándar
            }
        ));

        // Control estricto de depredación: rango menor a 5 bloques, jamás ataca mascotas domesticadas
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Animal.class, 120, false, false,
            (target, level) -> {
                if (this.isBaby() || this.isTame() || this.isVehicle()) return false;
                if (!(target instanceof Fox || target instanceof Wolf)) return false;
                if (target instanceof TamableAnimal tamable && tamable.isTame()) return false;
                return this.distanceToSqr(target) <= 25.0; // Menos de 5 bloques
            }
        ));

        this.targetSelector.addGoal(6, new ResetUniversalAngerTargetGoal<>(this, true));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isEating()) {
            this.setEating(false);
            this.eatingTicks = 0;
            this.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("BearSitting", this.isSitting());
        output.putBoolean("BearHoneyed", this.isHoneyed());
        output.putBoolean("BearEating", this.isEating());
        output.putBoolean("BearSnowy", this.isSnowy());
        output.putInt("BearCommand", this.getCommand());
        output.putInt("HoneyedTime", this.honeyedTime);
        output.putInt("BeehiveCooldown", this.beehiveCooldown);
        output.putInt("TimeUntilNextFur", this.timeUntilNextFur);
        this.addPersistentAngerSaveData(output);
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setSitting(input.getBooleanOr("BearSitting", false));
        this.setHoneyed(input.getBooleanOr("BearHoneyed", false));
        this.setEating(input.getBooleanOr("BearEating", false));
        this.setSnowy(input.getBooleanOr("BearSnowy", false));
        this.setCommand(input.getIntOr("BearCommand", 0));
        this.honeyedTime = input.getIntOr("HoneyedTime", 0);
        this.beehiveCooldown = input.getIntOr("BeehiveCooldown", 0);
        this.timeUntilNextFur = input.getIntOr("TimeUntilNextFur", 24000);
        this.readPersistentAngerSaveData(this.level(), input);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSoundEvents.GRIZZLY_BEAR_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSoundEvents.GRIZZLY_BEAR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSoundEvents.GRIZZLY_BEAR_DIE;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        if (!recentlyHit) {
            return;
        }
        int count = this.random.nextInt(3);
        if (count > 0) {
            this.spawnAtLocation(level, new ItemStack(ModItems.BEAR_FUR, count));
        }
    }

    @Override
    public void handleEntityEvent(byte status) {
        if (status == EVENT_SWIPE_R) {
            this.swipeRightAnimationState.start(this.tickCount);
        } else if (status == EVENT_SWIPE_L) {
            this.swipeLeftAnimationState.start(this.tickCount);
        } else if (status == EVENT_MAUL) {
            this.maulAnimationState.start(this.tickCount);
        } else {
            super.handleEntityEvent(status);
        }
    }

    @Override
    public void tick() {
        super.tick();

        this.prevSitProgress = this.sitProgress;

        if (this.isSitting() || this.isEating()) {
            if (this.sitProgress < 10.0F) this.sitProgress += 1.0F;
        } else if (this.sitProgress > 0.0F) {
            this.sitProgress -= 1.0F;
        }

        if (!this.level().isClientSide()) {
            if (this.attackCooldown > 0) {
                this.attackCooldown--;
            }
            if (this.beehiveCooldown > 0) {
                this.beehiveCooldown--;
            }
            if (this.droppedFoodCooldown > 0) {
                this.droppedFoodCooldown--;
            }

            if (this.eatingTicks > 0) {
                if (this.eatingTicks % 8 == 0) {
                    this.playSound(SoundEvents.GENERIC_EAT.value(), 0.8F, 0.9F + this.random.nextFloat() * 0.2F);
                    ItemStack held = this.getItemInHand(InteractionHand.MAIN_HAND);
                    if (!held.isEmpty() && this.level() instanceof ServerLevel serverLevel) {
                        Vec3 mouthPos = this.position().add(0, 0.9, 0).add(this.getLookAngle().scale(0.4));
                        serverLevel.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, held.getItem()), mouthPos.x, mouthPos.y, mouthPos.z, 3, 0.08, 0.08, 0.08, 0.05);
                    }
                }
                if (--this.eatingTicks == 0) {
                    this.finishEating();
                }
            }

            if (this.isHoneyed()) {
                if (--this.honeyedTime <= 0) {
                    this.setHoneyed(false);
                }
            }

            // Mudanza natural de pelaje
            if (!this.isBaby() && --this.timeUntilNextFur <= 0) {
                this.spawnAtLocation((ServerLevel) this.level(), new ItemStack(ModItems.BEAR_FUR));
                this.timeUntilNextFur = 24000 + this.random.nextInt(24000);
            }

            // Comportamiento de nieve
            if (this.isInWaterOrRain() && this.isSnowy()) {
                this.setSnowy(false);
            }
        }
    }

    public void startEating(ItemStack stack, @Nullable Player giver) {
        this.setItemInHand(InteractionHand.MAIN_HAND, stack.copyWithCount(1));
        this.foodGiverUuid = giver != null ? giver.getUUID() : null;
        this.setEating(true);
        this.eatingTicks = 70; // 3.5 segundos de masticar y comer sentado estilo panda
        this.setSitting(true);
        this.getNavigation().stop();
    }

    private void finishEating() {
        this.setEating(false);
        ItemStack eaten = this.getItemInHand(InteractionHand.MAIN_HAND);
        this.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

        if (!this.isOrderedToSit()) {
            this.setSitting(false);
        }

        if (eaten.isEmpty()) {
            return;
        }

        this.playSound(SoundEvents.PLAYER_BURP, 0.8F, 1.0F);

        Player giver = null;
        if (this.foodGiverUuid != null && this.level() instanceof ServerLevel serverLevel) {
            giver = serverLevel.getPlayerByUUID(this.foodGiverUuid);
        }

        if (isHoneyItem(eaten)) {
            this.heal(10.0F);
            this.setHoneyed(true);
            this.stopBeingAngry();
            if (this.isBaby()) {
                this.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-this.getAge()), true);
            }
        } else if (isSalmonItem(eaten)) {
            this.heal(6.0F);
            if (!this.isTame()) {
                if (this.isHoneyed()) {
                    // Miel previa + salmón del suelo = Domesticación exitosa
                    Player tamer = giver;
                    if (tamer == null && this.level() instanceof ServerLevel serverLevel) {
                        tamer = serverLevel.getNearestPlayer(this, 12.0);
                    }
                    if (tamer != null) {
                        this.tame(tamer);
                        this.setCommand(0);
                        this.setOrderedToSit(true);
                        this.setSitting(true);
                        this.getNavigation().stop();
                        this.spawnTamingParticles(true);
                        this.stopBeingAngry();
                    }
                } else {
                    this.stopBeingAngry();
                }
            } else {
                if (this.isBaby()) {
                    this.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-this.getAge()), true);
                }
            }
        } else {
            this.heal(4.0F);
        }

        this.foodGiverUuid = null;
    }

    public static boolean isHoneyItem(ItemStack stack) {
        return stack.is(Items.HONEY_BOTTLE) || stack.is(Items.HONEYCOMB) || stack.is(Items.HONEY_BLOCK) || stack.is(Items.HONEYCOMB_BLOCK);
    }

    public static boolean isSalmonItem(ItemStack stack) {
        return stack.is(Items.SALMON) || stack.is(Items.COOKED_SALMON);
    }

    public static boolean isHealFood(ItemStack stack) {
        return isSalmonItem(stack) || isHoneyItem(stack) || stack.is(Items.SWEET_BERRIES) || stack.is(Items.GLOW_BERRIES) || stack.is(Items.COD) || stack.is(Items.COOKED_COD);
    }

    @Override
    public boolean canFallInLove() {
        return super.canFallInLove();
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return isSalmonItem(stack);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Nieve con pala
        if (stack.is(Items.SNOW) && !this.isSnowy()) {
            if (!player.isCreative()) stack.shrink(1);
            this.setSnowy(true);
            this.playSound(SoundEvents.SNOW_PLACE, 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }

        if (stack.is(ItemTags.SHOVELS) && this.isSnowy()) {
            stack.hurtAndBreak(1, player, hand);
            this.setSnowy(false);
            this.playSound(SoundEvents.SNOW_BREAK, 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }

        // Bayas para oseznos (crecimiento y curación)
        if (this.isBaby() && (stack.is(Items.SWEET_BERRIES) || stack.is(Items.GLOW_BERRIES))) {
            this.usePlayerItem(player, hand, stack);
            this.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-this.getAge()), true);
            this.heal(3.0F);
            this.playSound(SoundEvents.GENERIC_EAT.value(), 1.0F, 1.2F);
            return InteractionResult.SUCCESS;
        }

        // Si ya está comiendo, no interrumpir ni montar accidentalmente
        if (this.isEating()) {
            return InteractionResult.CONSUME;
        }

        // Alimentar con Miel (Pacifica, cura 10 HP y vuelve Honeyed)
        if (isHoneyItem(stack)) {
            ItemStack single = stack.copy();
            single.setCount(1);

            if (!player.isCreative()) {
                if (stack.is(Items.HONEY_BOTTLE)) {
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
                } else {
                    stack.shrink(1);
                }
            }

            this.setHoneyed(true);
            this.stopBeingAngry();
            this.startEating(single, player);
            return InteractionResult.SUCCESS;
        }

        // Alimentar con Salmón (Clic derecho en cualquier estado) -> REPRODUCCIÓN / CRECIMIENTO
        if (isSalmonItem(stack)) {
            if (this.isBaby()) {
                this.usePlayerItem(player, hand, stack);
                this.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-this.getAge()), true);
                this.playSound(SoundEvents.GENERIC_EAT.value(), 1.0F, 0.9F);
                return InteractionResult.SUCCESS;
            }

            // Adulto en cualquier estado: entra en celo
            if (this.canFallInLove()) {
                this.usePlayerItem(player, hand, stack);
                this.setInLove(player);
                this.playSound(SoundEvents.GENERIC_EAT.value(), 1.0F, 0.9F);
                this.level().broadcastEntityEvent(this, (byte) 7); // Corazones de reproducción
                return InteractionResult.SUCCESS;
            }

            if (this.isInLove()) {
                return InteractionResult.CONSUME;
            }
        }

        // Otros alimentos curativos para osos domesticados heridos
        if (this.isTame() && isHealFood(stack)) {
            if (this.getHealth() < this.getMaxHealth()) {
                ItemStack single = stack.copy();
                single.setCount(1);
                if (!player.isCreative()) stack.shrink(1);
                this.startEating(single, player);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.CONSUME;
        }

        // Si es domesticado y le pertenece al jugador (Interacción con manos libres o herramientas)
        if (this.isTame() && this.isOwnedBy(player)) {
            if (player.isShiftKeyDown()) {
                // Alternar comando: 0=Sit, 1=Follow, 2=Wander
                int next = (this.getCommand() + 1) % 3;
                this.setCommand(next);
                if (next == 0) {
                    this.setOrderedToSit(true);
                    this.setSitting(true);
                    player.sendOverlayMessage(Component.translatable("entity.rpg-perfection.grizzly_bear.command.sit"));
                } else if (next == 1) {
                    this.setOrderedToSit(false);
                    this.setSitting(false);
                    player.sendOverlayMessage(Component.translatable("entity.rpg-perfection.grizzly_bear.command.follow"));
                } else {
                    this.setOrderedToSit(false);
                    this.setSitting(false);
                    player.sendOverlayMessage(Component.translatable("entity.rpg-perfection.grizzly_bear.command.wander"));
                }
                return InteractionResult.SUCCESS;
            } else if (!this.isBaby()) {
                if (this.isSitting()) {
                    this.setOrderedToSit(false);
                    this.setSitting(false);
                }
                player.startRiding(this);
                return InteractionResult.SUCCESS;
            }
        }

        return super.mobInteract(player, hand);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        GrizzlyBearEntity baby = ModEntities.GRIZZLY_BEAR.create(level, EntitySpawnReason.BREEDING);
        if (baby != null) {
            baby.setBaby(true);
            if (this.isTame()) {
                if (this.getOwner() instanceof Player owner) {
                    baby.tame(owner);
                } else if (this.getOwnerReference() != null) {
                    baby.setOwnerReference(this.getOwnerReference());
                }
            }
        }
        return baby;
    }

    // Soporte de Montura Controlable
    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        Entity passenger = this.getFirstPassenger();
        if (passenger instanceof Player player && this.isTame() && this.isOwnedBy(player)) {
            return player;
        }
        return super.getControllingPassenger();
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        Vec3 point = super.getPassengerAttachmentPoint(passenger, dimensions, scale);
        // Elevar al jugador ~4 píxeles (0.25 bloques) para que se siente correctamente sobre el lomo
        return point.add(0.0, 0.25, 0.0);
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 deltaIn) {
        float strafe = player.xxa * 0.5F;
        float forward = player.zza <= 0.0F ? player.zza * 0.3F : player.zza;
        return new Vec3(strafe, 0.0, forward);
    }

    @Override
    protected void tickRidden(Player player, Vec3 movementInput) {
        super.tickRidden(player, movementInput);
        if (this.getTarget() != null) {
            this.setTarget(null);
        }
        this.setRot(player.getYRot(), player.getXRot() * 0.5F);
        this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();

        if (movementInput.z > 0.0) {
            // Aceleración gradual estilo camello
            float accelRate = player.isSprinting() ? 0.035F : 0.02F;
            this.rideMomentum = Math.min(1.0F, this.rideMomentum + accelRate);
        } else {
            // Desaceleración progresiva al soltar W
            this.rideMomentum = Math.max(0.0F, this.rideMomentum - 0.05F);
        }
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        float baseSpeed = (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED);
        // Paso controlado a galope pesado (0.75x a 1.45x)
        return baseSpeed * (0.75F + this.rideMomentum * 0.70F);
    }

    // NeutralMob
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

    // Getters / Setters sincronizados
    public boolean isSitting() {
        return this.entityData.get(SITTING);
    }

    public void setSitting(boolean sitting) {
        this.entityData.set(SITTING, sitting);
    }

    public boolean isHoneyed() {
        return this.entityData.get(HONEYED);
    }

    public void setHoneyed(boolean honeyed) {
        this.entityData.set(HONEYED, honeyed);
        if (honeyed) {
            this.honeyedTime = 1200; // 60 segundos
        }
    }

    public boolean isEating() {
        return this.entityData.get(EATING);
    }

    public void setEating(boolean eating) {
        this.entityData.set(EATING, eating);
    }

    public boolean isSnowy() {
        return this.entityData.get(SNOWY);
    }

    public void setSnowy(boolean snowy) {
        this.entityData.set(SNOWY, snowy);
    }

    public int getCommand() {
        return this.entityData.get(COMMAND);
    }

    public void setCommand(int command) {
        this.entityData.set(COMMAND, command);
    }

    public int getBeehiveCooldown() {
        return this.beehiveCooldown;
    }

    public void setBeehiveCooldown(int cooldown) {
        this.beehiveCooldown = cooldown;
    }

    public float getSitProgress(float partialTicks) {
        return Mth.lerp(partialTicks, this.prevSitProgress, this.sitProgress);
    }

    // Meta de Combate
    private class GrizzlyMeleeGoal extends Goal {
        public GrizzlyMeleeGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = GrizzlyBearEntity.this.getTarget();
            return target != null && target.isAlive() && !GrizzlyBearEntity.this.isSitting() && !GrizzlyBearEntity.this.isBaby() && !GrizzlyBearEntity.this.isVehicle();
        }

        @Override
        public boolean canContinueToUse() {
            return !GrizzlyBearEntity.this.isVehicle() && super.canContinueToUse();
        }

        @Override
        public void tick() {
            LivingEntity target = GrizzlyBearEntity.this.getTarget();
            if (target != null && target.isAlive()) {
                double distSqr = GrizzlyBearEntity.this.distanceToSqr(target);
                GrizzlyBearEntity.this.getLookControl().setLookAt(target, 30.0F, 30.0F);

                if (distSqr <= 9.0 && GrizzlyBearEntity.this.attackCooldown <= 0) {
                    GrizzlyBearEntity.this.attackCooldown = 24; // 1.2s entre ataques

                    // 35% de probabilidad de ataque bípedo demoledor, 65% zarpazo normal
                    boolean doBiped = GrizzlyBearEntity.this.random.nextFloat() < 0.35F;

                    if (doBiped) {
                        GrizzlyBearEntity.this.level().broadcastEntityEvent(GrizzlyBearEntity.this, EVENT_MAUL);
                        target.hurtServer((ServerLevel) GrizzlyBearEntity.this.level(), GrizzlyBearEntity.this.damageSources().mobAttack(GrizzlyBearEntity.this), 10.0F);
                        Vec3 kb = target.position().subtract(GrizzlyBearEntity.this.position()).normalize().scale(0.5);
                        target.setDeltaMovement(target.getDeltaMovement().add(kb.x, 0.2, kb.z));
                    } else {
                        boolean right = GrizzlyBearEntity.this.random.nextBoolean();
                        GrizzlyBearEntity.this.level().broadcastEntityEvent(GrizzlyBearEntity.this, right ? EVENT_SWIPE_R : EVENT_SWIPE_L);
                        target.hurtServer((ServerLevel) GrizzlyBearEntity.this.level(), GrizzlyBearEntity.this.damageSources().mobAttack(GrizzlyBearEntity.this), 7.0F);

                        Vec3 kb = target.position().subtract(GrizzlyBearEntity.this.position()).normalize().scale(0.3);
                        target.setDeltaMovement(target.getDeltaMovement().add(kb.x, 0.1, kb.z));
                    }
                }

                GrizzlyBearEntity.this.getNavigation().moveTo(target, 1.18);
            }
        }

        @Override
        public void stop() {
        }
    }

    // Meta de Saqueo de Colmenas
    private static class GrizzlyBeehiveGoal extends MoveToBlockGoal {
        private final GrizzlyBearEntity bear;
        private int raidTicks = 0;

        public GrizzlyBeehiveGoal(GrizzlyBearEntity bear) {
            super(bear, 1.0, 24, 6);
            this.bear = bear;
        }

        @Override
        public boolean canUse() {
            return !this.bear.isBaby() && !this.bear.isTame() && this.bear.getBeehiveCooldown() <= 0 && this.bear.getTarget() == null && super.canUse();
        }

        @Override
        protected boolean isValidTarget(LevelReader world, BlockPos pos) {
            BlockState state = world.getBlockState(pos);
            // Parche 2: Solo nidos silvestres naturales en árboles (BEE_NEST), respetando colmenas caseras (BEEHIVE)
            if (state.is(Blocks.BEE_NEST) && state.hasProperty(BeehiveBlock.HONEY_LEVEL)) {
                return state.getValue(BeehiveBlock.HONEY_LEVEL) > 0;
            }
            return false;
        }

        @Override
        public void tick() {
            super.tick();
            BlockPos targetPos = this.getMoveToTarget();
            if (this.isReachedTarget()) {
                this.bear.getLookControl().setLookAt(targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5, 30.0F, 30.0F);

                if (++this.raidTicks >= 25) {
                    Level level = this.bear.level();
                    BlockState state = level.getBlockState(targetPos);
                    if (state.is(Blocks.BEE_NEST) && state.hasProperty(BeehiveBlock.HONEY_LEVEL) && state.getValue(BeehiveBlock.HONEY_LEVEL) > 0) {
                        // Parche 3: Desalojo forzado de emergencia de todas las abejas dentro del nido
                        if (level.getBlockEntity(targetPos) instanceof BeehiveBlockEntity beehiveBlockEntity) {
                            beehiveBlockEntity.emptyAllLivingFromHive(null, state, BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
                        }

                        level.setBlock(targetPos, state.setValue(BeehiveBlock.HONEY_LEVEL, 0), 3);
                        this.bear.level().broadcastEntityEvent(this.bear, EVENT_SWIPE_R);
                        this.bear.playSound(SoundEvents.HONEY_BLOCK_BREAK, 1.0F, 0.9F);

                        // Soltar 1-3 panales
                        int combs = 1 + this.bear.random.nextInt(3);
                        for (int i = 0; i < combs; i++) {
                            ItemEntity comb = new ItemEntity(level, targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5, new ItemStack(Items.HONEYCOMB));
                            level.addFreshEntity(comb);
                        }

                        this.bear.setHoneyed(true);
                        this.bear.setBeehiveCooldown(4800); // 240 segundos de cooldown estricto

                        // Enfurecer abejas
                        AABB beeScan = new AABB(targetPos).inflate(10.0);
                        List<Bee> bees = level.getEntitiesOfClass(Bee.class, beeScan);
                        for (Bee bee : bees) {
                            bee.setTimeToRemainAngry(120);
                            bee.setTarget(this.bear);
                        }
                    }
                    this.stop();
                }
            }
        }

        @Override
        public void stop() {
            super.stop();
            this.raidTicks = 0;
        }
    }

    // Meta de Alimentación por Ítems en el Suelo
    private class GrizzlyEatDroppedFoodGoal extends Goal {
        private ItemEntity targetItem;

        public GrizzlyEatDroppedFoodGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            // Parche 4: El temporizador corre continuamente en tick() general
            if (GrizzlyBearEntity.this.droppedFoodCooldown > 0) {
                return false;
            }
            if (GrizzlyBearEntity.this.getTarget() != null || GrizzlyBearEntity.this.isSitting() || GrizzlyBearEntity.this.isVehicle()) {
                return false;
            }

            AABB scan = GrizzlyBearEntity.this.getBoundingBox().inflate(10.0, 3.0, 10.0);
            List<ItemEntity> items = GrizzlyBearEntity.this.level().getEntitiesOfClass(ItemEntity.class, scan, item -> {
                return item.isAlive() && item.onGround() && !item.hasPickUpDelay() && GrizzlyBearEntity.isHealFood(item.getItem());
            });

            if (items.isEmpty()) return false;
            items.sort((a, b) -> Double.compare(GrizzlyBearEntity.this.distanceToSqr(a), GrizzlyBearEntity.this.distanceToSqr(b)));
            this.targetItem = items.get(0);
            return true;
        }

        @Override
        public void tick() {
            if (this.targetItem == null || !this.targetItem.isAlive()) return;
            GrizzlyBearEntity.this.getLookControl().setLookAt(this.targetItem, 30.0F, 30.0F);

            if (GrizzlyBearEntity.this.distanceToSqr(this.targetItem) <= 2.5) {
                ItemStack stack = this.targetItem.getItem();
                Player thrower = null;
                if (this.targetItem.getOwner() instanceof Player player) {
                    thrower = player;
                }

                ItemStack single = stack.copy();
                single.setCount(1);
                stack.shrink(1);
                if (stack.isEmpty()) {
                    this.targetItem.discard();
                }

                // Parche 5: Se unta de miel inmediatamente para efecto visual, pero NO cura aquí.
                // La curación de 10 HP y pacificación se otorgan únicamente al terminar de comer (finishEating)
                if (isHoneyItem(single)) {
                    GrizzlyBearEntity.this.setHoneyed(true);
                }

                GrizzlyBearEntity.this.startEating(single, thrower);
                GrizzlyBearEntity.this.droppedFoodCooldown = 80;
                this.targetItem = null;
            } else {
                GrizzlyBearEntity.this.getNavigation().moveTo(this.targetItem, 1.0);
            }
        }
    }
}
