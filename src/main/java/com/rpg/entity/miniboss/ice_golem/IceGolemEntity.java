package com.rpg.entity.miniboss.ice_golem;

import com.rpg.handler.BossSpawnAnnouncer;
import com.rpg.registry.ModItems;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

public class IceGolemEntity extends Monster {

    public static final String CONTROLLER_NAME = "ice_golem_controller";

    private int smashCooldownTicks = 0;

    public IceGolemEntity(EntityType<? extends IceGolemEntity> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 60;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 150.0)
            .add(Attributes.ATTACK_DAMAGE, 10.0)
            .add(Attributes.ARMOR, 8.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.MOVEMENT_SPEED, 0.24)
            .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new IceGolemSmashGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.1, true) {
            @Override
            public boolean canUse() {
                return super.canUse() && smashCooldownTicks <= 180;
            }

            @Override
            protected void checkAndPerformAttack(LivingEntity target) {
                if (this.canPerformAttack(target)) {
                    this.resetAttackCooldown();
                    this.mob.swingForAttack(this.mob.getUsedItemHand());
                    this.mob.doHurtTarget(getServerLevel(IceGolemEntity.this.level()), target);
                    AzCommand.create(CONTROLLER_NAME, "animation.ice_golem.attack", AzPlayBehaviors.PLAY_ONCE).sendForEntity(IceGolemEntity.this);

                    // Congelamiento pesado por 140 ticks
                    target.setTicksFrozen(Math.max(target.getTicksFrozen(), 140));
                    IceGolemEntity.this.level().playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.HOSTILE, 1.0F, 0.9F);
                }
            }
        });
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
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
    public void tick() {
        super.tick();
        if (this.smashCooldownTicks > 0) {
            this.smashCooldownTicks--;
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel serverLevel, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(serverLevel, damageSource, recentlyHit);
        if (!recentlyHit) {
            return;
        }

        // Drops garantizados de Ice Golem
        int emeralds = 15 + this.random.nextInt(26); // 15 a 40 esmeraldas
        this.spawnAtLocation(serverLevel, new ItemStack(Items.EMERALD, emeralds));

        int fragments = 2 + this.random.nextInt(4); // 2 a 5 ice_fragment
        this.spawnAtLocation(serverLevel, new ItemStack(ModItems.ICE_FRAGMENT, fragments));

        if (this.random.nextFloat() < 0.12F) { // 12% ice_rune
            this.spawnAtLocation(serverLevel, new ItemStack(ModItems.ICE_RUNE));
        }
    }


    public int getSmashCooldownTicks() {
        return smashCooldownTicks;
    }

    public void setSmashCooldownTicks(int ticks) {
        this.smashCooldownTicks = ticks;
    }

    public static boolean checkIceGolemSpawnRules(
        EntityType<IceGolemEntity> type,
        ServerLevelAccessor level,
        EntitySpawnReason reason,
        BlockPos pos,
        RandomSource random
    ) {
        // Solo 1 Ice Golem en un radio de 80 bloques
        AABB checkArea = new AABB(pos).inflate(80.0);
        if (!level.getEntitiesOfClass(IceGolemEntity.class, checkArea).isEmpty()) {
            return false;
        }

        return Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);
        if (reason == EntitySpawnReason.NATURAL && level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            BossSpawnAnnouncer.announce(serverLevel, this, "boss_spawn.ice_golem");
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

    // Goal para el Impacto Sísmico (Smash) que dispara onda lineal de estacas de hielo hasta 12 bloques
    public static class IceGolemSmashGoal extends Goal {
        private final IceGolemEntity golem;
        private int attackTick = 0;
        private Vec3 waveDirection = Vec3.ZERO;

        public IceGolemSmashGoal(IceGolemEntity golem) {
            this.golem = golem;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.golem.getTarget();
            if (target == null || !target.isAlive() || this.golem.getSmashCooldownTicks() > 0) {
                return false;
            }
            double distSq = this.golem.distanceToSqr(target);
            return distSq >= 9.0 && distSq <= 144.0; // 3 a 12 bloques
        }

        @Override
        public void start() {
            this.attackTick = 0;
            LivingEntity target = this.golem.getTarget();
            if (target != null) {
                this.golem.getLookControl().setLookAt(target, 30.0F, 30.0F);
                this.waveDirection = target.position().subtract(this.golem.position()).normalize();
            }
            AzCommand.create(CONTROLLER_NAME, "animation.ice_golem.smash", AzPlayBehaviors.PLAY_ONCE).sendForEntity(this.golem);
            this.golem.level().playSound(null, this.golem.getX(), this.golem.getY(), this.golem.getZ(), SoundEvents.IRON_GOLEM_ATTACK, SoundSource.HOSTILE, 1.2F, 0.6F);
        }

        @Override
        public void tick() {
            LivingEntity target = this.golem.getTarget();
            if (target != null) {
                this.golem.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
            this.attackTick++;

            // Golpe en el suelo en el tick 15
            if (this.attackTick == 15 && this.golem.level() instanceof ServerLevel serverLevel) {
                this.golem.level().playSound(null, this.golem.getX(), this.golem.getY(), this.golem.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.0F, 1.2F);

                // Onda lineal de proyectiles / estacas de hielo hasta 12 bloques
                Vec3 start = this.golem.position().add(0, 0.2, 0);
                for (int i = 1; i <= 12; i++) {
                    Vec3 stepPos = start.add(this.waveDirection.scale(i));
                    serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, stepPos.x, stepPos.y + 0.3, stepPos.z, 6, 0.2, 0.3, 0.2, 0.05);
                    serverLevel.sendParticles(
                        new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()),
                        stepPos.x, stepPos.y + 0.2, stepPos.z,
                        4, 0.2, 0.2, 0.2, 0.1
                    );

                    AABB hitBox = new AABB(stepPos.x - 1.2, stepPos.y - 0.5, stepPos.z - 1.2, stepPos.x + 1.2, stepPos.y + 1.5, stepPos.z + 1.2);
                    List<LivingEntity> hits = serverLevel.getEntitiesOfClass(LivingEntity.class, hitBox, e -> e != this.golem && e.isAlive());
                    for (LivingEntity victim : hits) {
                        victim.hurtServer(serverLevel, this.golem.damageSources().freeze(), 9.0F);
                        victim.setDeltaMovement(victim.getDeltaMovement().add(0, 0.45, 0)); // Empuje vertical 0.45
                        victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1)); // Slowness II por 3s
                        victim.setTicksFrozen(Math.max(victim.getTicksFrozen(), 100));
                        this.golem.level().playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.0F, 0.9F);
                    }
                }
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.attackTick < 25;
        }

        @Override
        public void stop() {
            this.golem.setSmashCooldownTicks(200); // 10 segundos (200 ticks)
        }
    }
}
