package com.rpg.entity.boss.voras;

import com.rpg.entity.boss.voras.ai.VorasMeleeAttackGoal;
import com.rpg.entity.boss.voras.ai.VorasShootVenomGoal;
import com.rpg.entity.boss.voras.ai.VorasShootWebGoal;
import com.rpg.registry.ModEntities;
import com.rpg.registry.ModSoundEvents;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

public class VorasBossEntity extends Monster {

    public static final String CONTROLLER_NAME = "voras_controller";

    public static final int STATE_IDLE = 0;
    public static final int STATE_ATTACK_1 = 1;
    public static final int STATE_ATTACK_1_2 = 2;
    public static final int STATE_ATTACK_2 = 3;
    public static final int STATE_ATTACK_2_2 = 4;
    public static final int STATE_SPIT = 5;
    public static final int STATE_WEB = 6;
    public static final int STATE_DROP_LOOP = 7;
    public static final int STATE_DROP_LAND = 8;
    public static final int STATE_STUN = 9;
    public static final int STATE_STUN_HIT = 10;

    private static final EntityDataAccessor<Integer> DISMEMBER_STATE = SynchedEntityData.defineId(VorasBossEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK_STATE = SynchedEntityData.defineId(VorasBossEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> STUNNED = SynchedEntityData.defineId(VorasBossEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CINEMATIC_SPAWNING = SynchedEntityData.defineId(VorasBossEntity.class, EntityDataSerializers.BOOLEAN);

    private final ServerBossEvent bossEvent = new ServerBossEvent(
        UUID.randomUUID(),
        Component.literal("Voras"),
        BossEvent.BossBarColor.PINK,
        BossEvent.BossBarOverlay.NOTCHED_6
    );

    private int stunTimer = 0;
    private int landTimer = 0;
    private boolean initializedSpawn = false;

    public VorasBossEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.bossEvent.setVisible(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 500.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.MOVEMENT_SPEED, 0.32)
            .add(Attributes.FOLLOW_RANGE, 32.0)
            .add(Attributes.ATTACK_DAMAGE, 10.0)
            .add(Attributes.ARMOR, 4.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new VorasMeleeAttackGoal(this));
        this.goalSelector.addGoal(3, new VorasShootVenomGoal(this));
        this.goalSelector.addGoal(4, new VorasShootWebGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DISMEMBER_STATE, 0);
        builder.define(ATTACK_STATE, STATE_IDLE);
        builder.define(STUNNED, false);
        builder.define(CINEMATIC_SPAWNING, true);
    }

    public int getDismemberState() {
        return this.entityData.get(DISMEMBER_STATE);
    }

    public void setDismemberState(int state) {
        this.entityData.set(DISMEMBER_STATE, state);
    }

    public int getAttackState() {
        return this.entityData.get(ATTACK_STATE);
    }

    public void setAttackState(int state) {
        this.entityData.set(ATTACK_STATE, state);
    }

    public boolean isStunned() {
        return this.entityData.get(STUNNED);
    }

    public void setStunned(boolean stunned) {
        this.entityData.set(STUNNED, stunned);
    }

    public boolean isCinematicSpawning() {
        return this.entityData.get(CINEMATIC_SPAWNING);
    }

    public void setCinematicSpawning(boolean spawning) {
        this.entityData.set(CINEMATIC_SPAWNING, spawning);
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    @Override
    public void aiStep() {
        super.aiStep();

        // 1. Inicialización en el primer tick de spawn
        if (!this.initializedSpawn && !this.level().isClientSide()) {
            this.initializedSpawn = true;
            if (this.isCinematicSpawning()) {
                this.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 3, false, false));
                this.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 160, 4, false, false));
                setAttackState(STATE_DROP_LOOP);
                AzCommand.create(CONTROLLER_NAME, "drop_loop", AzPlayBehaviors.LOOP).sendForEntity(this);
            }
        }

        // 2. Manejo de aterrizaje cinemático
        if (!this.level().isClientSide() && this.isCinematicSpawning()) {
            if (this.onGround()) {
                this.setCinematicSpawning(false);
                this.removeEffect(MobEffects.SLOW_FALLING);
                this.setAttackState(STATE_DROP_LAND);
                this.landTimer = 25;

                AzCommand.create(CONTROLLER_NAME, "drop_land", AzPlayBehaviors.PLAY_ONCE).sendForEntity(this);
                this.bossEvent.setVisible(true);

                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), ModSoundEvents.VORAS_RUMBLE_NEAR, SoundSource.HOSTILE, 1.0F, 1.0F);
                    serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.2, this.getZ(), 40, 1.0, 0.2, 1.0, 0.05);
                }
            }
        }

        // 3. Temporizador de aterrizaje
        if (this.landTimer > 0) {
            this.landTimer--;
            if (this.landTimer <= 0 && this.getAttackState() == STATE_DROP_LAND) {
                this.setAttackState(STATE_IDLE);
            }
        }

        // 4. Repulsión pasiva para evitar atasco de jugadores dentro de la colisión masiva (3x2.2)
        if (!this.level().isClientSide()) {
            AABB repulseBox = this.getBoundingBox().inflate(0.3);
            List<Player> nearbyPlayers = this.level().getEntitiesOfClass(Player.class, repulseBox, p -> !p.isSpectator());
            for (Player player : nearbyPlayers) {
                Vec3 pushDir = player.position().subtract(this.position());
                double hDist = Math.sqrt(pushDir.x * pushDir.x + pushDir.z * pushDir.z);
                if (hDist < 0.001) {
                    pushDir = new Vec3(1.0, 0.0, 0.0);
                    hDist = 1.0;
                }
                player.push((pushDir.x / hDist) * 0.25, 0.05, (pushDir.z / hDist) * 0.25);
            }
        }

        // 5. Partículas de sangrado continuo si está desmembrado (50% o 25%)
        if (this.level().isClientSide() && this.getDismemberState() >= 1 && this.tickCount % 3 == 0) {
            this.level().addParticle(
                ParticleTypes.FALLING_OBSIDIAN_TEAR,
                this.getX() + (this.random.nextDouble() - 0.5) * 1.5,
                this.getY() + 1.2,
                this.getZ() + (this.random.nextDouble() - 0.5) * 1.5,
                0.0, 0.0, 0.0
            );
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide()) {
            // Actualización de la BossBar (estable, sin flood de paquetes)
            float healthRatio = Math.clamp(this.getHealth() / this.getMaxHealth(), 0.0F, 1.0F);
            this.bossEvent.setProgress(healthRatio);

            // Manejo del estado de aturdimiento (stun)
            if (this.isStunned()) {
                this.getNavigation().stop();
                this.stunTimer--;
                if (this.stunTimer <= 0) {
                    this.setStunned(false);
                    this.setAttackState(STATE_IDLE);
                }
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource damageSource, float amount) {
        // Si está en stun y recibe daño, reproduce stun_hit y partículas de impacto
        if (this.isStunned()) {
            AzCommand.create(CONTROLLER_NAME, "stun_hit", AzPlayBehaviors.PLAY_ONCE).sendForEntity(this);
            serverLevel.sendParticles(
                ParticleTypes.FALLING_OBSIDIAN_TEAR,
                this.getX(),
                this.getY() + 1.2,
                this.getZ(),
                20,
                0.4, 0.4, 0.4, 0.1
            );
            return super.hurtServer(serverLevel, damageSource, amount);
        }

        boolean hurt = super.hurtServer(serverLevel, damageSource, amount);

        if (hurt) {
            float currentHp = this.getHealth();

            // Desmembramiento 50% (250 HP)
            if (currentHp <= 250.0F && this.getDismemberState() == 0) {
                this.triggerDismember(serverLevel, 1, 1.0);
            }
            // Desmembramiento 25% (125 HP)
            else if (currentHp <= 125.0F && this.getDismemberState() == 1) {
                this.triggerDismember(serverLevel, 2, -1.0);
            }
        }

        return hurt;
    }

    private void triggerDismember(ServerLevel serverLevel, int newState, double sideSign) {
        this.setDismemberState(newState);
        this.setStunned(true);
        this.stunTimer = 80;
        this.setAttackState(STATE_STUN);
        this.getNavigation().stop();

        // Sonidos característicos de desprendimiento de miembro y grito agudo
        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), ModSoundEvents.VORAS_SCREAM, SoundSource.HOSTILE, 1.0F, 1.0F);
        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), ModSoundEvents.VORAS_LEG_REMOVE, SoundSource.HOSTILE, 1.0F, 1.0F);

        // Lanzar una extremidad arrancada (VorasLegEntity)
        VorasLegEntity leg = new VorasLegEntity(ModEntities.VORAS_LEG, serverLevel);
        leg.snapTo(this.getX() + sideSign * 1.0, this.getY() + 1.5, this.getZ(), this.random.nextFloat() * 360.0F, 0.0F);
        leg.setDeltaMovement(sideSign * 0.45 + (this.random.nextDouble() - 0.5) * 0.2, 0.55, (this.random.nextDouble() - 0.5) * 0.4);
        serverLevel.addFreshEntity(leg);

        // Disparar animación de stun
        AzCommand.create(CONTROLLER_NAME, "stun", AzPlayBehaviors.HOLD_ON_LAST_FRAME).sendForEntity(this);
    }

    @Override
    public void die(DamageSource damageSource) {
        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            // Sonido de muerte de Fase 1
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), ModSoundEvents.VORAS_DEATH_SCREAM, SoundSource.HOSTILE, 1.0F, 1.0F);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), ModSoundEvents.VORAS_DEATH, SoundSource.HOSTILE, 1.0F, 1.0F);

            // Eyectar 2 extremidades adicionales en su fallecimiento
            for (int i = 0; i < 2; i++) {
                VorasLegEntity extraLeg = new VorasLegEntity(ModEntities.VORAS_LEG, serverLevel);
                double angle = this.random.nextDouble() * Math.PI * 2.0;
                extraLeg.snapTo(this.getX(), this.getY() + 1.2, this.getZ(), this.random.nextFloat() * 360.0F, 0.0F);
                extraLeg.setDeltaMovement(Math.cos(angle) * 0.4, 0.5, Math.sin(angle) * 0.4);
                serverLevel.addFreshEntity(extraLeg);
            }

            // Invocar a Voras Undead (Fase 2) en la misma ubicación
            VorasUndeadBossEntity undead = new VorasUndeadBossEntity(ModEntities.VORAS_UNDEAD_BOSS, serverLevel);
            undead.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
            serverLevel.addFreshEntity(undead);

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
        return ModSoundEvents.VORAS_DEATH_SCREAM;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("DismemberState", this.getDismemberState());
        output.putInt("AttackState", this.getAttackState());
        output.putBoolean("IsStunned", this.isStunned());
        output.putInt("StunTimer", this.stunTimer);
        output.putBoolean("CinematicSpawning", this.isCinematicSpawning());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setDismemberState(input.getIntOr("DismemberState", 0));
        this.setAttackState(input.getIntOr("AttackState", STATE_IDLE));
        this.setStunned(input.getBooleanOr("IsStunned", false));
        this.stunTimer = input.getIntOr("StunTimer", 0);
        this.setCinematicSpawning(input.getBooleanOr("CinematicSpawning", false));
    }
}
