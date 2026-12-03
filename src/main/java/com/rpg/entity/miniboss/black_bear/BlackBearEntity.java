package com.rpg.entity.miniboss.black_bear;

import com.rpg.handler.BossSpawnAnnouncer;
import com.rpg.registry.ModItems;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

public class BlackBearEntity extends Monster {

    public static final String CONTROLLER_NAME = "black_bear_controller";

    private int headbuttCooldownTicks = 0;

    public BlackBearEntity(EntityType<? extends BlackBearEntity> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 45;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 110.0)
            .add(Attributes.ATTACK_DAMAGE, 8.0)
            .add(Attributes.ARMOR, 4.0)
            .add(Attributes.MOVEMENT_SPEED, 0.30)
            .add(Attributes.FOLLOW_RANGE, 32.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new BlackBearHeadbuttGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.15, true) {
            @Override
            public boolean canUse() {
                return super.canUse() && headbuttCooldownTicks <= 140; // No atacar melee durante el inicio de cabezazo
            }

            @Override
            protected void checkAndPerformAttack(LivingEntity target) {
                if (this.canPerformAttack(target)) {
                    this.resetAttackCooldown();
                    this.mob.swingForAttack(this.mob.getUsedItemHand());
                    this.mob.doHurtTarget(getServerLevel(BlackBearEntity.this.level()), target);
                    AzCommand.create(CONTROLLER_NAME, "Attack", AzPlayBehaviors.PLAY_ONCE).sendForEntity(BlackBearEntity.this);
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
    public void tick() {
        super.tick();
        if (this.headbuttCooldownTicks > 0) {
            this.headbuttCooldownTicks--;
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel serverLevel, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(serverLevel, damageSource, recentlyHit);
        if (!recentlyHit) {
            return;
        }

        // Drops garantizados de minijefe
        int emeralds = 10 + this.random.nextInt(21); // 10 a 30 esmeraldas
        this.spawnAtLocation(serverLevel, new ItemStack(Items.EMERALD, emeralds));

        int fur = 3 + this.random.nextInt(4); // 3 a 6 bear_fur
        this.spawnAtLocation(serverLevel, new ItemStack(ModItems.BEAR_FUR, fur));

        if (this.random.nextFloat() < 0.08F) { // 8% slot_rune
            this.spawnAtLocation(serverLevel, new ItemStack(ModItems.SLOT_RUNE));
        }
    }


    public int getHeadbuttCooldownTicks() {
        return headbuttCooldownTicks;
    }

    public void setHeadbuttCooldownTicks(int ticks) {
        this.headbuttCooldownTicks = ticks;
    }

    public static boolean checkBlackBearSpawnRules(
        EntityType<BlackBearEntity> type,
        ServerLevelAccessor level,
        EntitySpawnReason reason,
        BlockPos pos,
        RandomSource random
    ) {
        // Solo 1 oso negro en un radio de 96 bloques
        AABB checkArea = new AABB(pos).inflate(96.0);
        if (!level.getEntitiesOfClass(BlackBearEntity.class, checkArea).isEmpty()) {
            return false;
        }

        return Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);
        if (reason == EntitySpawnReason.NATURAL && level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            BossSpawnAnnouncer.announce(serverLevel, this, "boss_spawn.black_bear");
        }
        return data;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.POLAR_BEAR_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.POLAR_BEAR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.POLAR_BEAR_DEATH;
    }

    // Goal especializado para el ataque de cabezazo con animación y embestida
    public static class BlackBearHeadbuttGoal extends Goal {
        private final BlackBearEntity bear;
        private int attackTick = 0;

        public BlackBearHeadbuttGoal(BlackBearEntity bear) {
            this.bear = bear;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.bear.getTarget();
            if (target == null || !target.isAlive() || this.bear.getHeadbuttCooldownTicks() > 0) {
                return false;
            }
            double distSq = this.bear.distanceToSqr(target);
            return distSq >= 4.0 && distSq <= 25.0; // 2 a 5 bloques
        }

        @Override
        public void start() {
            this.attackTick = 0;
            LivingEntity target = this.bear.getTarget();
            if (target != null) {
                this.bear.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
            AzCommand.create(CONTROLLER_NAME, "Headbutt", AzPlayBehaviors.PLAY_ONCE).sendForEntity(this.bear);
            this.bear.level().playSound(null, this.bear.getX(), this.bear.getY(), this.bear.getZ(), SoundEvents.POLAR_BEAR_WARNING, SoundSource.HOSTILE, 1.2F, 0.8F);
        }

        @Override
        public void tick() {
            LivingEntity target = this.bear.getTarget();
            if (target == null) return;

            this.bear.getLookControl().setLookAt(target, 30.0F, 30.0F);
            this.attackTick++;

            // Preparación de 0.6s (12 ticks): embiste en el tick 12
            if (this.attackTick == 12) {
                Vec3 dir = target.position().subtract(this.bear.position()).normalize().scale(0.85).add(0, 0.15, 0);
                this.bear.setDeltaMovement(dir);

                if (this.bear.distanceToSqr(target) <= 12.0) {
                    target.hurtServer((ServerLevel) this.bear.level(), this.bear.damageSources().mobAttack(this.bear), 11.0F);
                    target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 2)); // Slowness III por 2s
                    this.bear.level().playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 1.2F, 0.9F);
                }
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.attackTick < 18 && this.bear.getTarget() != null;
        }

        @Override
        public void stop() {
            this.bear.setHeadbuttCooldownTicks(160); // Cooldown de 8 segundos (160 ticks)
        }
    }
}
