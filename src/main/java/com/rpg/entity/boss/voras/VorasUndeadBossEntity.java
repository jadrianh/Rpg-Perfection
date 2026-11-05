package com.rpg.entity.boss.voras;

import com.rpg.entity.boss.voras.ai.VorasChargeAndBreakGoal;
import com.rpg.registry.ModEntities;
import com.rpg.registry.ModSoundEvents;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class VorasUndeadBossEntity extends Monster {

    public static final String CONTROLLER_NAME = "voras_undead_controller";

    private static final EntityDataAccessor<Boolean> RISING = SynchedEntityData.defineId(VorasUndeadBossEntity.class, EntityDataSerializers.BOOLEAN);

    private final ServerBossEvent bossEvent = new ServerBossEvent(
        UUID.randomUUID(),
        Component.literal("Undead Voras"),
        BossEvent.BossBarColor.PINK,
        BossEvent.BossBarOverlay.NOTCHED_6
    );

    private int riseTimer = 160; // 8 segundos de levantamiento agónico
    private boolean initializedSpawn = false;

    public VorasUndeadBossEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.bossEvent.setVisible(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 100.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.MOVEMENT_SPEED, 0.35)
            .add(Attributes.FOLLOW_RANGE, 32.0)
            .add(Attributes.ATTACK_DAMAGE, 10.0)
            .add(Attributes.ARMOR, 2.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new VorasChargeAndBreakGoal(this));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RISING, true);
    }

    public boolean isRising() {
        return this.entityData.get(RISING);
    }

    public void setRising(boolean rising) {
        this.entityData.set(RISING, rising);
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.initializedSpawn && !this.level().isClientSide()) {
            this.initializedSpawn = true;
            this.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 160, 4, false, false));
            AzCommand.create(CONTROLLER_NAME, "death", AzPlayBehaviors.HOLD_ON_LAST_FRAME).sendForEntity(this);

            if (this.level() instanceof ServerLevel serverLevel) {
                // Partículas iniciales de renacimiento no-muerto
                serverLevel.sendParticles(
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STAINED_GLASS.magenta().defaultBlockState()),
                    this.getX(), this.getY() + 0.5, this.getZ(),
                    100, 0.4, 0.4, 0.4, 0.1
                );
                serverLevel.sendParticles(
                    ParticleTypes.FALLING_OBSIDIAN_TEAR,
                    this.getX(), this.getY() + 0.5, this.getZ(),
                    25, 0.5, 0.2, 0.5, 0.05
                );
            }
        }

        if (!this.level().isClientSide()) {
            if (this.isRising()) {
                this.getNavigation().stop();
                this.riseTimer--;

                // Al completar los 160 ticks (8 segundos), pasa al estado activo
                if (this.riseTimer <= 0) {
                    this.setRising(false);
                    this.removeAllEffects();
                    this.bossEvent.setVisible(true);
                    AzCommand.create(CONTROLLER_NAME, "walk_dead", AzPlayBehaviors.LOOP).sendForEntity(this);
                }
            }
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide()) {
            float healthRatio = Math.clamp(this.getHealth() / this.getMaxHealth(), 0.0F, 1.0F);
            this.bossEvent.setProgress(healthRatio);
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            // Sonido de muerte final
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), ModSoundEvents.VORAS_DEATH_SCREAM2, SoundSource.HOSTILE, 1.0F, 1.0F);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), ModSoundEvents.VORAS_MAGIC_POOF_LARGE, SoundSource.HOSTILE, 1.0F, 1.0F);

            // Secuencia de partículas finales: aliento de dragón, humo denso y destello flash
            serverLevel.sendParticles(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0F), this.getX(), this.getY() + 0.8, this.getZ(), 60, 1.2, 0.8, 1.2, 0.02);
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.8, this.getZ(), 80, 1.5, 1.0, 1.5, 0.05);
            serverLevel.sendParticles(ColorParticleOption.create(ParticleTypes.FLASH, 0xFFFFFF), this.getX(), this.getY() + 1.0, this.getZ(), 2, 0.0, 0.0, 0.0, 0.0);

            // Invocar la lápida de Voras 1 bloque al frente
            Vec3 forward = this.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
            double spawnX = this.getX() + forward.x;
            double spawnZ = this.getZ() + forward.z;

            VorasTombstoneEntity tombstone = new VorasTombstoneEntity(ModEntities.VORAS_TOMBSTONE, serverLevel);
            tombstone.snapTo(spawnX, this.getY(), spawnZ, this.getYRot(), 0.0F);
            serverLevel.addFreshEntity(tombstone);

            this.bossEvent.removeAllPlayers();
            this.discard();
            return;
        }

        super.die(damageSource);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSoundEvents.VORAS_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSoundEvents.VORAS_SCREAM;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSoundEvents.VORAS_DEATH_SCREAM2;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Rising", this.isRising());
        output.putInt("RiseTimer", this.riseTimer);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setRising(input.getBooleanOr("Rising", false));
        this.riseTimer = input.getIntOr("RiseTimer", 0);
    }
}
