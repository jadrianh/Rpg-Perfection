package com.rpg.entity.marine;

import com.rpg.registry.ModEntities;
import com.rpg.registry.ModItems;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import org.jetbrains.annotations.Nullable;

public class CrabEntity extends Animal {

    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(
        CrabEntity.class, EntityDataSerializers.INT
    );

    private int surfaceTicks = 0;
    private int timeUnderwater = 0;

    public CrabEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.25));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, stack -> stack.is(Items.SEAGRASS) || stack.is(Items.KELP), false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
            .add(Attributes.MAX_HEALTH, 10.0)
            .add(Attributes.MOVEMENT_SPEED, 0.18)
            .add(Attributes.ARMOR, 4.0)
            .add(Attributes.ATTACK_DAMAGE, 2.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, 0);
    }

    public int getVariant() {
        return this.entityData.get(VARIANT);
    }

    public void setVariant(int variant) {
        this.entityData.set(VARIANT, Math.max(0, Math.min(4, variant)));
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Variant", this.getVariant());
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setVariant(input.getIntOr("Variant", 0));
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
        int v = this.random.nextInt(5);
        this.setVariant(v);
        return super.finalizeSpawn(level, difficulty, reason, spawnData);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.isInWater()) {
            if (this.surfaceTicks > 0) {
                // Ascendiendo suavemente a la superficie
                this.surfaceTicks--;
                Vec3 move = this.getDeltaMovement();
                this.setDeltaMovement(move.x * 0.95, 0.1, move.z * 0.95);

                if (this.level() instanceof ServerLevel serverLevel && this.random.nextInt(3) == 0) {
                    serverLevel.sendParticles(
                        ParticleTypes.BUBBLE,
                        this.getX(), this.getY() + 0.3, this.getZ(),
                        2, 0.2, 0.2, 0.2, 0.01
                    );
                }
            } else {
                // Flotabilidad negativa: se hunde constantemente hacia el lecho marino
                if (!this.onGround()) {
                    Vec3 move = this.getDeltaMovement();
                    this.setDeltaMovement(move.x * 0.9, -0.06, move.z * 0.9);
                }

                // Periódicamente (cada 20 a 45 segundos bajo el agua) sube a la superficie
                this.timeUnderwater++;
                if (this.timeUnderwater > 400 + this.random.nextInt(500)) {
                    this.surfaceTicks = 120 + this.random.nextInt(60);
                    this.timeUnderwater = 0;
                }
            }
        } else {
            this.timeUnderwater = 0;
            this.surfaceTicks = 0;
        }
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.SEAGRASS) || stack.is(Items.KELP);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        CrabEntity baby = ModEntities.CRAB.create(level, EntitySpawnReason.BREEDING);
        if (baby != null) {
            int variant = this.random.nextBoolean() ? this.getVariant() : (otherParent instanceof CrabEntity crab ? crab.getVariant() : this.getVariant());
            baby.setVariant(variant);
        }
        return baby;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        if (!recentlyHit) {
            return;
        }
        int meatCount = 1 + this.random.nextInt(2);
        this.spawnAtLocation(level, new ItemStack(ModItems.CRAB_MEAT, meatCount));

        if (this.random.nextFloat() < 0.15F) {
            this.spawnAtLocation(level, new ItemStack(ModItems.PEARL, 1));
        }

        if (this.getVariant() == 3 && this.random.nextFloat() < 0.25F) {
            this.spawnAtLocation(level, new ItemStack(ModItems.CRAB_STICK, 1));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSoundEvents.CRAB_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSoundEvents.CRAB_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSoundEvents.CRAB_DEATH;
    }
}
