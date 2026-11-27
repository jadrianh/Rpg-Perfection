package com.rpg.entity.boss.voras.ai;

import com.rpg.entity.boss.voras.VorasBossEntity;
import com.rpg.registry.ModSoundEvents;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class VorasMeleeAttackGoal extends Goal {

    private final VorasBossEntity boss;
    private int phase = 0; // 0 = inactivo, 1 = attack1, 2 = attack1_2, 3 = attack2, 4 = attack2_2
    private int ticksInPhase = 0;
    private int cooldown = 0;

    public VorasMeleeAttackGoal(VorasBossEntity boss) {
        this.boss = boss;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        if (this.boss.isStunned() || this.boss.isCinematicSpawning() || this.boss.getAttackState() != VorasBossEntity.STATE_IDLE) {
            return false;
        }
        LivingEntity target = this.boss.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        double distSq = this.boss.distanceToSqr(target);
        return distSq <= 25.0; // radio de 5 bloques para iniciar melee
    }

    @Override
    public boolean canContinueToUse() {
        return this.phase != 0 && !this.boss.isStunned() && !this.boss.isCinematicSpawning();
    }

    @Override
    public void start() {
        LivingEntity target = this.boss.getTarget();
        if (target == null) return;

        this.boss.getNavigation().stop();
        this.boss.getLookControl().setLookAt(target, 30.0F, 30.0F);

        // 50% probabilidad de ataque de mordida (Attack 1) o barrido de pata (Attack 2)
        if (this.boss.getRandom().nextBoolean()) {
            startAttack1();
        } else {
            startAttack2();
        }
    }

    private void startAttack1() {
        this.phase = 1;
        this.ticksInPhase = 0;
        this.boss.setAttackState(VorasBossEntity.STATE_ATTACK_1);
        AzCommand.create(VorasBossEntity.CONTROLLER_NAME, "attack1", AzPlayBehaviors.PLAY_ONCE).sendForEntity(this.boss);
    }

    private void startAttack1_2() {
        this.phase = 2;
        this.ticksInPhase = 0;
        this.boss.setAttackState(VorasBossEntity.STATE_ATTACK_1_2);
        AzCommand.create(VorasBossEntity.CONTROLLER_NAME, "attack1_2", AzPlayBehaviors.PLAY_ONCE).sendForEntity(this.boss);
    }

    private void startAttack2() {
        this.phase = 3;
        this.ticksInPhase = 0;
        this.boss.setAttackState(VorasBossEntity.STATE_ATTACK_2);
        AzCommand.create(VorasBossEntity.CONTROLLER_NAME, "attack2", AzPlayBehaviors.PLAY_ONCE).sendForEntity(this.boss);
    }

    private void startAttack2_2() {
        this.phase = 4;
        this.ticksInPhase = 0;
        this.boss.setAttackState(VorasBossEntity.STATE_ATTACK_2_2);
        AzCommand.create(VorasBossEntity.CONTROLLER_NAME, "attack2_2", AzPlayBehaviors.PLAY_ONCE).sendForEntity(this.boss);
    }

    @Override
    public void tick() {
        LivingEntity target = this.boss.getTarget();
        if (target != null) {
            this.boss.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }

        this.ticksInPhase++;

        switch (this.phase) {
            case 1 -> { // Attack 1: mordida frontal
                if (this.ticksInPhase == 10) {
                    executeGapCloserAndDamage(target, 10.0F, false);
                }
                if (this.ticksInPhase >= 20) {
                    if (target != null && target.isAlive() && this.boss.distanceToSqr(target) <= 16.0 && this.boss.getRandom().nextFloat() < 0.5F) {
                        startAttack1_2();
                    } else {
                        finish();
                    }
                }
            }
            case 2 -> { // Attack 1 Combo: segunda mordida encadenada
                if (this.ticksInPhase == 10) {
                    executeGapCloserAndDamage(target, 10.0F, false);
                }
                if (this.ticksInPhase >= 20) {
                    finish();
                }
            }
            case 3 -> { // Attack 2: barrido de pata
                if (this.ticksInPhase == 15) {
                    executeGapCloserAndDamage(target, 10.0F, false);
                }
                if (this.ticksInPhase >= 20) {
                    if (target != null && target.isAlive() && this.boss.distanceToSqr(target) <= 16.0 && this.boss.getRandom().nextFloat() < 0.5F) {
                        startAttack2_2();
                    } else {
                        finish();
                    }
                }
            }
            case 4 -> { // Attack 2 Combo: barrido ascendente con lanzamiento vertical
                if (this.ticksInPhase == 5) {
                    executeGapCloserAndDamage(target, 10.0F, true);
                }
                if (this.ticksInPhase >= 25) {
                    finish();
                }
            }
        }
    }

    private void executeGapCloserAndDamage(LivingEntity target, float damage, boolean throwTarget) {
        if (target == null || !target.isAlive()) return;

        double dist = this.boss.distanceTo(target);
        if (dist > 2.0) {
            // Gap closer: lunge hacia el objetivo si está a >2 bloques
            Vec3 dir = target.position().subtract(this.boss.position()).normalize();
            this.boss.setDeltaMovement(dir.x * 0.7, 0.22, dir.z * 0.7);
        }

        if (this.boss.level() instanceof ServerLevel serverLevel) {
            target.hurtServer(serverLevel, this.boss.damageSources().mobAttack(this.boss), damage);

            if (throwTarget) {
                Vec3 knock = target.position().subtract(this.boss.position()).normalize();
                target.push(knock.x * 1.2, 0.7, knock.z * 1.2);
                serverLevel.playSound(null, this.boss.getX(), this.boss.getY(), this.boss.getZ(), ModSoundEvents.VORAS_SWING, SoundSource.HOSTILE, 1.0F, 1.0F);
            }
        }
    }

    private void finish() {
        this.phase = 0;
        this.ticksInPhase = 0;
        this.boss.setAttackState(VorasBossEntity.STATE_IDLE);
        this.cooldown = 40 + this.boss.getRandom().nextInt(20);
    }

    @Override
    public void stop() {
        this.phase = 0;
        this.ticksInPhase = 0;
        this.boss.setAttackState(VorasBossEntity.STATE_IDLE);
    }
}
