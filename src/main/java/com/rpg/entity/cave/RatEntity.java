package com.rpg.entity.cave;

import com.rpg.handler.BloodMoonHandler;
import com.rpg.registry.ModEffects;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class RatEntity extends Monster {

    public static final EntityDataAccessor<Integer> DATA_VARIANT =
        SynchedEntityData.defineId(RatEntity.class, EntityDataSerializers.INT);

    public static final String[] VARIANTS = {"black", "blue", "brown", "gray", "white"};

    private int latchCooldown = 0;
    private int latchDurationTicks = 0;

    public RatEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 4;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 10.0D)
            .add(Attributes.ATTACK_DAMAGE, 2.5D)
            .add(Attributes.MOVEMENT_SPEED, 0.35D)
            .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, 0);
    }

    public int getVariantId() {
        return this.entityData.get(DATA_VARIANT);
    }

    public void setVariantId(int variant) {
        this.entityData.set(DATA_VARIANT, Math.floorMod(variant, VARIANTS.length));
    }

    public String getVariantName() {
        int id = getVariantId();
        if (id >= 0 && id < VARIANTS.length) {
            return VARIANTS[id];
        }
        return "black";
    }

    @Override
    public SpawnGroupData finalizeSpawn(
        ServerLevelAccessor level,
        DifficultyInstance difficulty,
        EntitySpawnReason reason,
        @Nullable SpawnGroupData spawnData
    ) {
        this.setVariantId(this.random.nextInt(VARIANTS.length));
        return super.finalizeSpawn(level, difficulty, reason, spawnData);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Variant", this.getVariantId());
        output.putInt("LatchCooldown", this.latchCooldown);
        output.putInt("LatchDuration", this.latchDurationTicks);
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setVariantId(input.getIntOr("Variant", 0));
        this.latchCooldown = input.getIntOr("LatchCooldown", 0);
        this.latchDurationTicks = input.getIntOr("LatchDuration", 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new RatLatchGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.25D, true));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        // En manada: atacar colectivamente si una rata es golpeada
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, RatEntity.class).setAlertOthers());

        // Hostiles hacia el jugador bajo condiciones de oscuridad abisal o Luna Sangrienta
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
            this,
            Player.class,
            10,
            true,
            false,
            (target, lvl) -> this.isHostileEnvironment()
        ));
    }

    public boolean isHostileEnvironment() {
        Level lvl = this.level();
        if (BloodMoonHandler.isBloodMoon(lvl)) {
            return true;
        }
        BlockPos pos = this.blockPosition();
        if (pos.getY() < 30) {
            int blockLight = lvl.getBrightness(LightLayer.BLOCK, pos);
            int skyLight = lvl.getBrightness(LightLayer.SKY, pos);
            return blockLight == 0 && (skyLight == 0 || !BloodMoonHandler.isDay(lvl));
        }
        return false;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof RatEntity) {
            return false;
        }
        return super.canAttack(target);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.latchCooldown > 0) {
            this.latchCooldown--;
        }

        if (!this.level().isClientSide()) {
            if (this.isPassenger() && this.getVehicle() instanceof LivingEntity target) {
                this.latchDurationTicks++;

                // Mordisco cada 25 ticks (1.25 segundos)
                if (this.latchDurationTicks % 25 == 0) {
                    this.playSound(ModSoundEvents.RAT_ATTACK, 0.8F, 1.1F);
                    target.hurt(this.damageSources().mobAttack(this), 1.5F);

                    // 25% de probabilidad de aplicar sangrado
                    if (this.random.nextFloat() < 0.25F) {
                        target.addEffect(new MobEffectInstance(ModEffects.BLEEDING, 60, 0));
                    }
                }

                // Condiciones de liberación: entrar en agua o cumplirse 100 ticks (5s)
                if (this.latchDurationTicks >= 100 || target.isInWater() || this.isInWater() || !target.isAlive()) {
                    this.stopRiding();
                    this.latchDurationTicks = 0;
                    this.latchCooldown = 120;
                }
            } else if (this.latchDurationTicks > 0) {
                this.latchDurationTicks = 0;
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        // Liberación inmediata si la rata recibe cualquier daño
        if (this.isPassenger()) {
            this.stopRiding();
            this.latchDurationTicks = 0;
            this.latchCooldown = 60;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity vehicle, EntityDimensions dimensions, float scale) {
        // Posición ajustada en el torso/hombro de la presa
        return new Vec3(0.0, vehicle.getBbHeight() * 0.65, 0.2);
    }

    public int getLatchCooldown() {
        return this.latchCooldown;
    }

    public void setLatchCooldown(int cooldown) {
        this.latchCooldown = cooldown;
    }

    public void resetLatchDuration() {
        this.latchDurationTicks = 0;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSoundEvents.RAT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSoundEvents.RAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSoundEvents.RAT_DEATH;
    }

    public static boolean checkRatSpawnRules(
        EntityType<RatEntity> type,
        ServerLevelAccessor level,
        EntitySpawnReason reason,
        BlockPos pos,
        RandomSource random
    ) {
        int rawLight = level.getRawBrightness(pos, 0);

        if (pos.getY() >= 40) {
            return level.getLevel().dimension() == Level.OVERWORLD
                && pos.getY() >= 50
                && rawLight <= 7
                && level.canSeeSky(pos)
                && BloodMoonHandler.isBloodMoon(level.getLevel())
                && Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
        }

        if (rawLight > 0) {
            return false;
        }
        return Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }
}
