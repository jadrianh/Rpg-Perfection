package com.rpg.entity.marine;

import com.rpg.registry.ModItems;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

public class JellyfishEntity extends WaterAnimal {

    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(
        JellyfishEntity.class, EntityDataSerializers.INT
    );

    private int pulseCooldown = 0;
    private int stingCooldown = 0;
    private int outOfWaterTicks = 0;

    public JellyfishEntity(EntityType<? extends WaterAnimal> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02F, 0.1F, true);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 8.0)
            .add(Attributes.MOVEMENT_SPEED, 0.15);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new JellyfishMidWaterSwimGoal(this));
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isEffectiveAi() && this.isInWater()) {
            this.moveRelative(0.015F, travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.92));
        } else {
            super.travel(travelVector);
        }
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
        this.setVariant(this.random.nextInt(5));
        return super.finalizeSpawn(level, difficulty, reason, spawnData);
    }

    public record WaterColumnInfo(int waterAbove, int waterBelow) {
        public int totalDepth() { return waterAbove + waterBelow; }
    }

    public WaterColumnInfo getWaterColumnInfo() {
        BlockPos current = this.blockPosition();
        int waterAbove = 0;
        while (waterAbove < 32 && this.level().getFluidState(current.above(waterAbove + 1)).is(FluidTags.WATER)) {
            waterAbove++;
        }
        int waterBelow = 0;
        while (waterBelow < 32 && this.level().getFluidState(current.below(waterBelow + 1)).is(FluidTags.WATER) 
               && !this.level().getBlockState(current.below(waterBelow + 1)).isSolid()) {
            waterBelow++;
        }
        return new WaterColumnInfo(waterAbove, waterBelow);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.isInWater()) {
            this.outOfWaterTicks = 0;

            WaterColumnInfo column = this.getWaterColumnInfo();
            // Mantenerse en el punto medio de la columna de agua (evitar superficie y fondo marino)
            double pushY;
            if (column.waterAbove <= 2) {
                // Demasiado cerca de la superficie: descender suavemente
                pushY = -0.06 - this.random.nextDouble() * 0.04;
            } else if (column.waterBelow <= 2) {
                // Demasiado cerca del fondo: ascender suavemente
                pushY = 0.07 + this.random.nextDouble() * 0.04;
            } else {
                // En columna de agua: equilibrar hacia el centro
                int diff = column.waterBelow - column.waterAbove;
                if (diff > 1) {
                    pushY = -0.02 - this.random.nextDouble() * 0.02; // suave descenso hacia el centro
                } else if (diff < -1) {
                    pushY = 0.02 + this.random.nextDouble() * 0.02;  // suave ascenso hacia el centro
                } else {
                    pushY = (this.random.nextDouble() - 0.5) * 0.02; // suspensión neutra
                }
            }

            if (this.pulseCooldown <= 0) {
                this.pulseCooldown = 30 + this.random.nextInt(30);
                float yawRad = this.getYRot() * ((float) Math.PI / 180.0F);
                double pushX = -Mth.sin(yawRad) * 0.05;
                double pushZ = Mth.cos(yawRad) * 0.05;

                this.setDeltaMovement(this.getDeltaMovement().add(pushX, pushY, pushZ));

                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(
                        ParticleTypes.BUBBLE,
                        this.getX(), this.getY(), this.getZ(),
                        2, 0.1, 0.1, 0.1, 0.01
                    );
                }
            } else {
                this.pulseCooldown--;
                // Amortiguación y suspensión neutra con micro-corrección
                Vec3 movement = this.getDeltaMovement();
                double vertCorrect = 0.0;
                if (column.waterAbove <= 1) {
                    vertCorrect = -0.015;
                } else if (column.waterBelow <= 1) {
                    vertCorrect = 0.015;
                }
                this.setDeltaMovement(movement.x * 0.90, (movement.y + vertCorrect) * 0.88, movement.z * 0.90);
            }
        } else {
            // Fuera del agua: cae lentamente, se sacude en tierra y se seca/asfixia rápidamente
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.04, 0.0));
            if (this.onGround()) {
                this.setDeltaMovement(this.getDeltaMovement().add(
                    (this.random.nextFloat() * 2.0F - 1.0F) * 0.05F,
                    0.15F,
                    (this.random.nextFloat() * 2.0F - 1.0F) * 0.05F
                ));
            }

            if (!this.level().isClientSide()) {
                this.outOfWaterTicks++;
                if (this.outOfWaterTicks > 60) { // Tras 3 segundos fuera del agua empieza a sufrir daño
                    if (this.outOfWaterTicks % 20 == 0) {
                        this.hurtServer((ServerLevel) this.level(), this.damageSources().dryOut(), 2.0F);
                        this.playSound(ModSoundEvents.JELLYFISH_HURT, 0.8F, 1.2F);
                    }
                }
            }
        }

        // Aguijón de medusa por colisión directa
        if (!this.level().isClientSide()) {
            if (this.stingCooldown > 0) {
                this.stingCooldown--;
            } else {
                AABB stingBox = this.getBoundingBox().inflate(0.1);
                List<LivingEntity> nearby = this.level().getEntitiesOfClass(LivingEntity.class, stingBox, e -> e != this && !(e instanceof JellyfishEntity));
                for (LivingEntity target : nearby) {
                    if (target.hurtServer((ServerLevel) this.level(), this.damageSources().mobAttack(this), 2.0F)) {
                        target.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), this);
                        this.playSound(ModSoundEvents.JELLYFISH_HURT, 1.0F, 1.0F);
                        this.stingCooldown = 25;
                        break;
                    }
                }
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        if (!recentlyHit) {
            return;
        }
        int slimeCount = 1 + this.random.nextInt(2);
        this.spawnAtLocation(level, new ItemStack(Items.SLIME_BALL, slimeCount));

        if (this.random.nextFloat() < 0.35F) {
            this.spawnAtLocation(level, new ItemStack(Items.GLOW_INK_SAC, 1));
        }

        if (this.random.nextFloat() < 0.20F) {
            this.spawnAtLocation(level, new ItemStack(ModItems.SEA_URCHIN_SPINES, 1));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSoundEvents.JELLYFISH_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSoundEvents.JELLYFISH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSoundEvents.JELLYFISH_DEATH;
    }

    public static class JellyfishMidWaterSwimGoal extends Goal {
        private final JellyfishEntity jellyfish;
        private double targetX;
        private double targetY;
        private double targetZ;

        public JellyfishMidWaterSwimGoal(JellyfishEntity jellyfish) {
            this.jellyfish = jellyfish;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!this.jellyfish.isInWater() || this.jellyfish.getRandom().nextInt(40) != 0) {
                return false;
            }
            WaterColumnInfo column = this.jellyfish.getWaterColumnInfo();
            // Calcular altura en el punto medio de la columna de agua
            double currentY = this.jellyfish.getY();
            double idealY = currentY - column.waterBelow + (column.totalDepth() / 2.0);

            // Elegir desplazamiento horizontal aleatorio manteniendo Y cerca del punto medio
            double angle = this.jellyfish.getRandom().nextDouble() * Math.PI * 2.0;
            double dist = 3.0 + this.jellyfish.getRandom().nextDouble() * 5.0;
            this.targetX = this.jellyfish.getX() + Math.cos(angle) * dist;
            this.targetZ = this.jellyfish.getZ() + Math.sin(angle) * dist;
            this.targetY = idealY + (this.jellyfish.getRandom().nextDouble() - 0.5) * 1.5;

            BlockPos targetPos = BlockPos.containing(this.targetX, this.targetY, this.targetZ);
            return this.jellyfish.level().getFluidState(targetPos).is(FluidTags.WATER);
        }

        @Override
        public boolean canContinueToUse() {
            return !this.jellyfish.getNavigation().isDone() && this.jellyfish.isInWater();
        }

        @Override
        public void start() {
            this.jellyfish.getNavigation().moveTo(this.targetX, this.targetY, this.targetZ, 0.7);
        }
    }
}
