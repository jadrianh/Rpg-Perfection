package com.rpg.entity.boss.voras.ai;

import com.rpg.entity.boss.voras.VorasUndeadBossEntity;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;

public class VorasChargeAndBreakGoal extends Goal {

    private final VorasUndeadBossEntity boss;
    private int poisonTrailTimer = 0;
    private int tremorTimer = 0;
    private int retargetTimer = 0;

    public VorasChargeAndBreakGoal(VorasUndeadBossEntity boss) {
        this.boss = boss;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return !this.boss.isRising();
    }

    @Override
    public void tick() {
        LivingEntity target = this.boss.getTarget();
        if (target != null && target.isAlive()) {
            this.boss.getLookControl().setLookAt(target, 30.0F, 30.0F);
            this.retargetTimer--;
            if (this.retargetTimer <= 0) {
                this.retargetTimer = 10;
                this.boss.getNavigation().moveTo(target, 1.35);
            }
        }

        // 1. Destrucción continua de bloques de estalactitas / dripstone en radio de 3 bloques
        breakDripstonesNearby();

        // 2. Rastro de veneno en el suelo cada 5 ticks
        this.poisonTrailTimer++;
        if (this.poisonTrailTimer >= 5) {
            this.poisonTrailTimer = 0;
            spawnPoisonTrail();
        }

        // 3. Pulso de temblor sísmico y empuje cada 25 ticks
        this.tremorTimer++;
        if (this.tremorTimer >= 25) {
            this.tremorTimer = 0;
            executeTremorPulse();
        }
    }

    private void breakDripstonesNearby() {
        if (!(this.boss.level() instanceof ServerLevel serverLevel)) return;

        BlockPos center = this.boss.blockPosition();
        BlockPos.betweenClosedStream(center.offset(-3, -1, -3), center.offset(3, 3, 3)).forEach(pos -> {
            BlockState state = serverLevel.getBlockState(pos);
            if (state.is(Blocks.POINTED_DRIPSTONE) || state.is(Blocks.DRIPSTONE_BLOCK)) {
                serverLevel.destroyBlock(pos, false, this.boss);
            }
        });
    }

    private void spawnPoisonTrail() {
        if (this.boss.level().isClientSide()) return;

        AreaEffectCloud cloud = new AreaEffectCloud(this.boss.level(), this.boss.getX(), this.boss.getY(), this.boss.getZ());
        cloud.setOwner(this.boss);
        cloud.setRadius(1.2F);
        cloud.setDuration(40);
        cloud.setWaitTime(0);
        cloud.setCustomParticle(ParticleTypes.FALLING_OBSIDIAN_TEAR);
        cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 0));
        this.boss.level().addFreshEntity(cloud);
    }

    private void executeTremorPulse() {
        if (!(this.boss.level() instanceof ServerLevel serverLevel)) return;

        serverLevel.playSound(null, this.boss.getX(), this.boss.getY(), this.boss.getZ(), ModSoundEvents.VORAS_RUMBLE_NEAR, SoundSource.HOSTILE, 1.0F, 1.0F);

        serverLevel.sendParticles(
            ParticleTypes.FALLING_OBSIDIAN_TEAR,
            this.boss.getX(),
            this.boss.getY() + 0.2,
            this.boss.getZ(),
            25,
            0.5,
            0.1,
            0.5,
            0.1
        );

        // Daño de 10 puntos en radio de 3 bloques y empuje fuerte
        AABB box = this.boss.getBoundingBox().inflate(3.0);
        List<LivingEntity> nearby = serverLevel.getEntitiesOfClass(LivingEntity.class, box, e -> e != this.boss && e.isAlive());
        for (LivingEntity entity : nearby) {
            entity.hurtServer(serverLevel, this.boss.damageSources().mobAttack(this.boss), 10.0F);
            Vec3 knock = entity.position().subtract(this.boss.position()).normalize();
            entity.push(knock.x * 1.5, 0.6, knock.z * 1.5);
        }
    }
}
