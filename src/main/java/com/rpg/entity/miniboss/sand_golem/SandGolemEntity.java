package com.rpg.entity.miniboss.sand_golem;

import com.rpg.handler.BossSpawnAnnouncer;
import com.rpg.registry.ModBlocks;
import com.rpg.registry.ModItems;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;

public class SandGolemEntity extends Monster {

    public static final String CONTROLLER_NAME = "sand_golem_controller";
    public static final String ANIM_WALK = "walk";
    public static final String ANIM_ATTACK_BASIC = "attack_basic";
    public static final String ANIM_ATTACK_SMASH = "attack_smash";
    public static final String ANIM_ATTACK_RANGED = "attack_ranged";

    public static final int STATE_IDLE = 0;
    public static final int STATE_ATTACK_BASIC = 1;
    public static final int STATE_ATTACK_SMASH = 2;
    public static final int STATE_ATTACK_RANGED = 3;

    private static final EntityDataAccessor<Integer> ATTACK_STATE = SynchedEntityData.defineId(
        SandGolemEntity.class, EntityDataSerializers.INT
    );

    private int smashCooldownTicks = 0;
    private int rangedCooldownTicks = 0;

    public SandGolemEntity(EntityType<? extends SandGolemEntity> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 60;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 160.0)
            .add(Attributes.ATTACK_DAMAGE, 11.0)
            .add(Attributes.ARMOR, 10.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.MOVEMENT_SPEED, 0.23)
            .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ATTACK_STATE, STATE_IDLE);
    }

    public int getAttackState() {
        return this.entityData.get(ATTACK_STATE);
    }

    public void setAttackState(int state) {
        this.entityData.set(ATTACK_STATE, state);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new SandGolemRangedGoal(this));
        this.goalSelector.addGoal(2, new SandGolemSmashGoal(this));
        this.goalSelector.addGoal(3, new SandGolemMeleeGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, SandGolemEntity.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public boolean isSensitiveToWater() {
        return false;
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel serverLevel, DamageSource damageSource) {
        if (damageSource.is(DamageTypes.CACTUS) ||
            damageSource.is(DamageTypes.IN_WALL) ||
            damageSource.is(DamageTypes.FALLING_BLOCK)) {
            return true;
        }
        return super.isInvulnerableTo(serverLevel, damageSource);
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 motionMultiplier) {
        if (state.is(ModBlocks.QUICKSAND)) {
            // Inmune al frenado y hundimiento en arenas movedizas
            return;
        }
        super.makeStuckInBlock(state, motionMultiplier);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.smashCooldownTicks > 0) {
            this.smashCooldownTicks--;
        }
        if (this.rangedCooldownTicks > 0) {
            this.rangedCooldownTicks--;
        }

        // Tormenta de Polvo Pasiva (Dust Cloud) en combate
        if (this.getTarget() != null && this.level().isClientSide()) {
            if (this.random.nextFloat() < 0.4F) {
                double ox = this.getX() + (this.random.nextDouble() - 0.5) * 6.0;
                double oy = this.getY() + this.random.nextDouble() * 3.0;
                double oz = this.getZ() + (this.random.nextDouble() - 0.5) * 6.0;
                this.level().addParticle(
                    new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
                    ox, oy, oz,
                    (this.random.nextDouble() - 0.5) * 0.08, -0.05, (this.random.nextDouble() - 0.5) * 0.08
                );
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel serverLevel, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(serverLevel, damageSource, recentlyHit);
        if (!recentlyHit) {
            return;
        }

        // 1. Esmeraldas garantizadas: 15 a 40
        int emeralds = 15 + this.random.nextInt(26);
        this.spawnAtLocation(serverLevel, new ItemStack(Items.EMERALD, emeralds));

        // 2. Sand / Quicksand / Wet Sand: 2 a 12 unidades en total
        int sandTotal = 2 + this.random.nextInt(11);
        for (int i = 0; i < sandTotal; i++) {
            int type = this.random.nextInt(3);
            ItemStack stack = switch (type) {
                case 0 -> new ItemStack(Blocks.SAND);
                case 1 -> new ItemStack(ModBlocks.QUICKSAND.asItem());
                default -> new ItemStack(ModBlocks.WET_SAND.asItem());
            };
            this.spawnAtLocation(serverLevel, stack);
        }

        // 3. Runa de Fuego (Fire Rune): ~16% de probabilidad
        if (this.random.nextFloat() < 0.16F) {
            this.spawnAtLocation(serverLevel, new ItemStack(ModItems.FIRE_RUNE));
        }

        // 4. Rubíes (Ruby): ~6% de probabilidad de drop raro (1 a 3 rubíes)
        if (this.random.nextFloat() < 0.06F) {
            int rubies = 1 + this.random.nextInt(3);
            this.spawnAtLocation(serverLevel, new ItemStack(ModItems.RUBY, rubies));
        }
    }

    public int getSmashCooldownTicks() {
        return smashCooldownTicks;
    }

    public void setSmashCooldownTicks(int ticks) {
        this.smashCooldownTicks = ticks;
    }

    public int getRangedCooldownTicks() {
        return rangedCooldownTicks;
    }

    public void setRangedCooldownTicks(int ticks) {
        this.rangedCooldownTicks = ticks;
    }

    public static boolean checkSandGolemSpawnRules(
        EntityType<SandGolemEntity> type,
        ServerLevelAccessor level,
        EntitySpawnReason reason,
        BlockPos pos,
        RandomSource random
    ) {
        // Máximo 1 Sand Golem en un radio de 80 bloques
        AABB checkArea = new AABB(pos).inflate(80.0);
        if (!level.getEntitiesOfClass(SandGolemEntity.class, checkArea).isEmpty()) {
            return false;
        }

        return Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);
        if (reason == EntitySpawnReason.NATURAL && level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            BossSpawnAnnouncer.announce(serverLevel, this, "boss_spawn.sand_golem");
        }
        return data;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.IRON_GOLEM_STEP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    // Goal para Ataque Básico: Tajo de Duna (Dune Cleave) - Sincronizado 1:1 con attack_basic (20 ticks)
    public static class SandGolemMeleeGoal extends Goal {
        private final SandGolemEntity golem;
        private int attackTick = -1;
        private int attackCooldown = 0;

        public SandGolemMeleeGoal(SandGolemEntity golem) {
            this.golem = golem;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.attackCooldown > 0) {
                this.attackCooldown--;
                return false;
            }
            LivingEntity target = this.golem.getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }
            if (this.golem.getAttackState() != STATE_IDLE && this.golem.getAttackState() != STATE_ATTACK_BASIC) {
                return false;
            }
            return true;
        }

        @Override
        public void start() {
            this.attackTick = -1;
        }

        @Override
        public void tick() {
            LivingEntity target = this.golem.getTarget();
            if (target == null) return;

            this.golem.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double distSq = this.golem.distanceToSqr(target);

            if (this.attackTick < 0) {
                if (distSq <= 16.0) { // En rango de impacto cuerpo a cuerpo (<= 4.0 bloques)
                    this.attackTick = 0;
                    this.golem.getNavigation().stop();
                    this.golem.setDeltaMovement(0, this.golem.getDeltaMovement().y, 0);
                    this.golem.setAttackState(STATE_ATTACK_BASIC);
                    AzCommand.create(CONTROLLER_NAME, ANIM_ATTACK_BASIC, AzPlayBehaviors.PLAY_ONCE).sendForEntity(this.golem);
                    this.golem.level().playSound(null, this.golem.getX(), this.golem.getY(), this.golem.getZ(), SoundEvents.IRON_GOLEM_ATTACK, SoundSource.HOSTILE, 1.2F, 0.8F);
                } else {
                    // Perseguir al objetivo
                    this.golem.getNavigation().moveTo(target, 1.15);
                }
            } else {
                this.golem.getNavigation().stop();
                this.golem.setDeltaMovement(0, this.golem.getDeltaMovement().y, 0);
                this.attackTick++;

                // Impacto sincronizado exactamente en t = 0.60s (tick 12) del keyframe
                if (this.attackTick == 12 && target.isAlive()) {
                    if (distSq <= 20.25) { // 4.5 bloques de alcance
                        this.golem.doHurtTarget(getServerLevel(this.golem.level()), target);

                        if (this.golem.level() instanceof ServerLevel serverLevel) {
                            serverLevel.sendParticles(
                                new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
                                target.getX(), target.getEyeY(), target.getZ(),
                                25, 0.25, 0.25, 0.25, 0.1
                            );
                        }

                        target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0));
                        this.golem.level().playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.SAND_HIT, SoundSource.HOSTILE, 1.2F, 0.8F);
                    }
                }

                // Finalización completa de la animación attack_basic (1.0s = exactamente 20 ticks)
                if (this.attackTick >= 20) {
                    this.attackTick = -1;
                    this.golem.setAttackState(STATE_IDLE);
                    this.attackCooldown = 10; // Pequeño enfriamiento de 0.5s entre ataques
                }
            }
        }

        @Override
        public boolean canContinueToUse() {
            if (this.attackTick >= 0) {
                // Durante la ejecución del golpe, debe completarse sin cortes
                return this.attackTick < 20;
            }
            LivingEntity target = this.golem.getTarget();
            if (target == null || !target.isAlive()) return false;
            return this.golem.getAttackState() == STATE_IDLE || this.golem.getAttackState() == STATE_ATTACK_BASIC;
        }

        @Override
        public void stop() {
            this.attackTick = -1;
            if (this.golem.getAttackState() == STATE_ATTACK_BASIC) {
                this.golem.setAttackState(STATE_IDLE);
            }
        }
    }

    // Goal para Ataque Sísmico: Terremoto de Arenisca (Sandstone Quake Smash) - Sincronizado 1:1 con attack_smash (30 ticks)
    public static class SandGolemSmashGoal extends Goal {
        private final SandGolemEntity golem;
        private int attackTick = 0;
        private Vec3 waveDirection = Vec3.ZERO;

        public SandGolemSmashGoal(SandGolemEntity golem) {
            this.golem = golem;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.golem.getTarget();
            if (target == null || !target.isAlive() || this.golem.getAttackState() != STATE_IDLE || this.golem.getSmashCooldownTicks() > 0) {
                return false;
            }
            double distSq = this.golem.distanceToSqr(target);
            return distSq >= 9.0 && distSq <= 144.0; // 3 a 12 bloques
        }

        @Override
        public void start() {
            this.attackTick = 0;
            this.golem.getNavigation().stop();
            this.golem.setDeltaMovement(0, this.golem.getDeltaMovement().y, 0);
            LivingEntity target = this.golem.getTarget();
            if (target != null) {
                this.golem.getLookControl().setLookAt(target, 30.0F, 30.0F);
                this.waveDirection = target.position().subtract(this.golem.position()).normalize();
            }
            this.golem.setAttackState(STATE_ATTACK_SMASH);
            AzCommand.create(CONTROLLER_NAME, ANIM_ATTACK_SMASH, AzPlayBehaviors.PLAY_ONCE).sendForEntity(this.golem);
            this.golem.level().playSound(null, this.golem.getX(), this.golem.getY(), this.golem.getZ(), SoundEvents.IRON_GOLEM_ATTACK, SoundSource.HOSTILE, 1.2F, 0.5F);
        }

        @Override
        public void tick() {
            this.golem.getNavigation().stop();
            this.golem.setDeltaMovement(0, this.golem.getDeltaMovement().y, 0);
            LivingEntity target = this.golem.getTarget();
            if (target != null && this.attackTick < 12) {
                this.golem.getLookControl().setLookAt(target, 30.0F, 30.0F);
                this.waveDirection = target.position().subtract(this.golem.position()).normalize();
            }
            this.attackTick++;

            // Impacto sísmico en el suelo exactamente en t = 0.85s (tick 17) del keyframe
            if (this.attackTick == 17 && this.golem.level() instanceof ServerLevel serverLevel) {
                this.golem.level().playSound(null, this.golem.getX(), this.golem.getY(), this.golem.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.1F, 0.6F);
                this.golem.level().playSound(null, this.golem.getX(), this.golem.getY(), this.golem.getZ(), SoundEvents.SAND_BREAK, SoundSource.HOSTILE, 1.4F, 0.6F);
                this.golem.level().playSound(null, this.golem.getX(), this.golem.getY(), this.golem.getZ(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.0F, 0.5F);

                Vec3 start = this.golem.position().add(0, 0.2, 0);
                for (int i = 1; i <= 12; i++) {
                    Vec3 stepPos = start.add(this.waveDirection.scale(i));
                    serverLevel.sendParticles(
                        new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
                        stepPos.x, stepPos.y + 0.3, stepPos.z,
                        8, 0.3, 0.4, 0.3, 0.05
                    );
                    serverLevel.sendParticles(
                        new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SANDSTONE.defaultBlockState()),
                        stepPos.x, stepPos.y + 0.2, stepPos.z,
                        6, 0.25, 0.3, 0.25, 0.1
                    );

                    AABB hitBox = new AABB(
                        stepPos.x - 1.4, stepPos.y - 0.8, stepPos.z - 1.4,
                        stepPos.x + 1.4, stepPos.y + 1.8, stepPos.z + 1.4
                    );
                    List<LivingEntity> hits = serverLevel.getEntitiesOfClass(LivingEntity.class, hitBox, e -> e != this.golem && e.isAlive());
                    for (LivingEntity victim : hits) {
                        victim.hurtServer(serverLevel, this.golem.damageSources().mobAttack(this.golem), 14.0F);
                        victim.setDeltaMovement(victim.getDeltaMovement().x * 0.3, -0.9, victim.getDeltaMovement().z * 0.3);
                        victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 2));
                        this.golem.level().playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.SAND_BREAK, SoundSource.HOSTILE, 1.0F, 0.8F);
                    }
                }
            }
        }

        @Override
        public boolean canContinueToUse() {
            // Duración completa de la animación attack_smash (1.5s = exactamente 30 ticks)
            return this.attackTick < 30;
        }

        @Override
        public void stop() {
            this.golem.setAttackState(STATE_IDLE);
            this.golem.setSmashCooldownTicks(200); // 10 segundos
        }
    }

    // Goal para Ataque a Distancia: Lanzamiento de Peñasco (Boulder Hurl) - Sincronizado 1:1 con attack_ranged (26 ticks)
    public static class SandGolemRangedGoal extends Goal {
        private final SandGolemEntity golem;
        private int attackTick = 0;

        public SandGolemRangedGoal(SandGolemEntity golem) {
            this.golem = golem;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.golem.getTarget();
            if (target == null || !target.isAlive() || this.golem.getAttackState() != STATE_IDLE || this.golem.getRangedCooldownTicks() > 0) {
                return false;
            }
            double distSq = this.golem.distanceToSqr(target);
            boolean onPillar = (target.getY() - this.golem.getY()) >= 2.0 && distSq <= 484.0;
            boolean rangedDistance = distSq >= 36.0 && distSq <= 484.0; // 6 a 22 bloques

            return rangedDistance || onPillar;
        }

        @Override
        public void start() {
            this.attackTick = 0;
            this.golem.getNavigation().stop();
            this.golem.setDeltaMovement(0, this.golem.getDeltaMovement().y, 0);
            LivingEntity target = this.golem.getTarget();
            if (target != null) {
                this.golem.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
            this.golem.setAttackState(STATE_ATTACK_RANGED);
            AzCommand.create(CONTROLLER_NAME, ANIM_ATTACK_RANGED, AzPlayBehaviors.PLAY_ONCE).sendForEntity(this.golem);
            this.golem.level().playSound(null, this.golem.getX(), this.golem.getY(), this.golem.getZ(), SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 1.2F, 0.8F);
        }

        @Override
        public void tick() {
            this.golem.getNavigation().stop();
            this.golem.setDeltaMovement(0, this.golem.getDeltaMovement().y, 0);
            LivingEntity target = this.golem.getTarget();
            if (target != null) {
                this.golem.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
            this.attackTick++;

            // Lanzamiento del peñasco en t = 0.75s (tick 15) del keyframe
            if (this.attackTick == 15 && !this.golem.level().isClientSide() && target != null) {
                Vec3 eyePos = this.golem.getEyePosition().subtract(0, 0.2, 0);
                Vec3 targetPos = target.getEyePosition();
                Vec3 dir = targetPos.subtract(eyePos);
                double dist = Math.sqrt(dir.x * dir.x + dir.z * dir.z);

                SandstoneBoulderProjectileEntity boulder = new SandstoneBoulderProjectileEntity(this.golem.level(), this.golem);
                boulder.setPos(eyePos.x, eyePos.y, eyePos.z);
                boulder.shoot(dir.x, dir.y + dist * 0.18, dir.z, 1.25F, 1.0F);
                this.golem.level().addFreshEntity(boulder);

                this.golem.level().playSound(null, this.golem.getX(), this.golem.getY(), this.golem.getZ(), SoundEvents.WIND_CHARGE_THROW, SoundSource.HOSTILE, 1.2F, 0.7F);
                this.golem.level().playSound(null, this.golem.getX(), this.golem.getY(), this.golem.getZ(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 1.0F, 0.8F);
            }
        }

        @Override
        public boolean canContinueToUse() {
            // Duración completa de la animación attack_ranged (1.3s = exactamente 26 ticks)
            return this.attackTick < 26;
        }

        @Override
        public void stop() {
            this.golem.setAttackState(STATE_IDLE);
            this.golem.setRangedCooldownTicks(140); // 7 segundos (140 ticks)
        }
    }
}
