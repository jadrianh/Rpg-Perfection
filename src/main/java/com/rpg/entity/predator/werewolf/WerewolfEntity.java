package com.rpg.entity.predator.werewolf;

import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.world.BloodMoonManager;
import com.rpg.registry.ModDataComponents;
import com.rpg.registry.ModEffects;
import com.rpg.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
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
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class WerewolfEntity extends Monster {

    public static final String CONTROLLER_NAME = "werewolf_controller";

    private int leapCooldownTicks = 0;

    public WerewolfEntity(EntityType<? extends WerewolfEntity> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 45.0)
            .add(Attributes.ATTACK_DAMAGE, 7.5)
            .add(Attributes.MOVEMENT_SPEED, 0.36)
            .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new WerewolfLeapGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.25, true) {
            @Override
            protected void checkAndPerformAttack(LivingEntity target) {
                if (this.canPerformAttack(target)) {
                    this.resetAttackCooldown();
                    this.mob.swingForAttack(this.mob.getUsedItemHand());
                    this.mob.doHurtTarget(getServerLevel(WerewolfEntity.this.level()), target);

                    // 75% probabilidad de aplicar Bleeding I por 80 ticks (4s)
                    if (WerewolfEntity.this.random.nextFloat() < 0.75F) {
                        target.addEffect(new MobEffectInstance(ModEffects.BLEEDING, 80, 0));
                    }
                }
            }
        });
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.leapCooldownTicks > 0) {
            this.leapCooldownTicks--;
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel serverLevel, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(serverLevel, damageSource, recentlyHit);
        if (!recentlyHit) {
            return;
        }

        // 2 a 6 esmeraldas (100%)
        int emeralds = 2 + this.random.nextInt(5);
        this.spawnAtLocation(serverLevel, new ItemStack(Items.EMERALD, emeralds));

        // 1 Fang Charm (15% probabilidad, variantes menores: 80% Common, 20% Rare)
        if (this.random.nextFloat() < 0.15F) {
            ItemStack charm = new ItemStack(ModItems.FANG_CHARM);
            ArtifactRarity rarity = (this.random.nextFloat() < 0.80F) ? ArtifactRarity.COMMON : ArtifactRarity.RARE;
            charm.set(ModDataComponents.RARITY, rarity);
            charm.set(ModDataComponents.ARTIFACT_LEVEL, 1);
            charm.set(ModDataComponents.ARTIFACT_XP, 0);
            this.spawnAtLocation(serverLevel, charm);
        }

        // 1 Bloody Tear (0.5% probabilidad)
        if (this.random.nextFloat() < 0.005F) {
            this.spawnAtLocation(serverLevel, new ItemStack(ModItems.BLOODY_TEAR));
        }
    }

    public int getLeapCooldownTicks() {
        return leapCooldownTicks;
    }

    public void setLeapCooldownTicks(int ticks) {
        this.leapCooldownTicks = ticks;
    }

    public static boolean checkWerewolfSpawnRules(
        EntityType<WerewolfEntity> type,
        ServerLevelAccessor level,
        EntitySpawnReason reason,
        BlockPos pos,
        RandomSource random
    ) {
        if (Monster.checkMonsterSpawnRules(type, level, reason, pos, random)) {
            return true;
        }
        return level.getLevel().dimension() == Level.OVERWORLD
            && level.getLevel().getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL
            && BloodMoonManager.isBloodMoonActive(level.getLevel())
            && level.canSeeSky(pos)
            && level.getRawBrightness(pos, 0) <= 7;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.POLAR_BEAR_WARNING;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.POLAR_BEAR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.POLAR_BEAR_DEATH;
    }

    // Goal para el salto rápido hacia el objetivo a 5-9 bloques
    public static class WerewolfLeapGoal extends Goal {
        private final WerewolfEntity werewolf;

        public WerewolfLeapGoal(WerewolfEntity werewolf) {
            this.werewolf = werewolf;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.werewolf.getTarget();
            if (target == null || !target.isAlive() || this.werewolf.getLeapCooldownTicks() > 0 || !this.werewolf.onGround()) {
                return false;
            }
            double distSq = this.werewolf.distanceToSqr(target);
            return distSq >= 25.0 && distSq <= 81.0; // 5 a 9 bloques
        }

        @Override
        public void start() {
            LivingEntity target = this.werewolf.getTarget();
            if (target != null) {
                this.werewolf.getLookControl().setLookAt(target, 60.0F, 60.0F);

                Vec3 delta = target.position().subtract(this.werewolf.position());
                Vec3 horizontal = new Vec3(delta.x, 0, delta.z).normalize().scale(1.25);
                this.werewolf.setDeltaMovement(horizontal.x, 0.42, horizontal.z);

                this.werewolf.level().playSound(null, this.werewolf.getX(), this.werewolf.getY(), this.werewolf.getZ(), SoundEvents.POLAR_BEAR_WARNING, SoundSource.HOSTILE, 1.2F, 0.7F);
            }
            this.werewolf.setLeapCooldownTicks(160); // Cooldown de 8 segundos (160 ticks)
        }

        @Override
        public boolean canContinueToUse() {
            return !this.werewolf.onGround();
        }
    }
}
