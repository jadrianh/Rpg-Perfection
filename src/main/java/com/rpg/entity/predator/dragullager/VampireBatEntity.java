package com.rpg.entity.predator.dragullager;

import com.rpg.registry.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.UUID;

public class VampireBatEntity extends Bat {

    private UUID summonerUuid = null;
    private int attackCooldown = 0;

    public VampireBatEntity(EntityType<? extends VampireBatEntity> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 6.0)
            .add(Attributes.ATTACK_DAMAGE, 2.0)
            .add(Attributes.MOVEMENT_SPEED, 0.32)
            .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new VampireBatAttackGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public void setSummoner(LivingEntity summoner) {
        if (summoner != null) {
            this.summonerUuid = summoner.getUUID();
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            // Si el Dragullager que lo invocó ha muerto o desaparece, el murciélago se disuelve en humo
            if (this.summonerUuid != null) {
                Entity summoner = serverLevel.getEntity(this.summonerUuid);
                if (summoner == null || !summoner.isAlive()) {
                    serverLevel.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.3, this.getZ(), 8, 0.2, 0.2, 0.2, 0.05);
                    this.discard();
                }
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hurt = super.doHurtTarget(level, target);
        if (hurt && target instanceof LivingEntity livingTarget) {
            livingTarget.addEffect(new MobEffectInstance(ModEffects.BLEEDING, 60, 0));
        }
        return hurt;
    }

    public static class VampireBatAttackGoal extends Goal {
        private final VampireBatEntity bat;

        public VampireBatAttackGoal(VampireBatEntity bat) {
            this.bat = bat;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.bat.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void tick() {
            LivingEntity target = this.bat.getTarget();
            if (target == null) return;

            Vec3 toTarget = target.getEyePosition().subtract(this.bat.position());
            double distSq = toTarget.lengthSqr();

            if (distSq > 0.1) {
                Vec3 move = toTarget.normalize().scale(0.28);
                this.bat.setDeltaMovement(this.bat.getDeltaMovement().scale(0.6).add(move));
            }

            if (distSq < 2.25 && this.bat.attackCooldown <= 0 && this.bat.level() instanceof ServerLevel serverLevel) {
                this.bat.doHurtTarget(serverLevel, target);
                this.bat.attackCooldown = 20; // 1s cooldown
            }
        }
    }
}
