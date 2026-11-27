package com.rpg.entity.boss.voras.ai;

import com.rpg.entity.boss.voras.VorasBossEntity;
import com.rpg.entity.boss.voras.VorasWebProjectileEntity;
import com.rpg.registry.ModSoundEvents;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class VorasShootWebGoal extends Goal {

    private final VorasBossEntity boss;
    private int timer = 0;
    private int cooldown = 70;

    public VorasShootWebGoal(VorasBossEntity boss) {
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
        return distSq <= 1024.0; // radio de hasta 32 bloques
    }

    @Override
    public boolean canContinueToUse() {
        return this.timer > 0 && !this.boss.isStunned() && !this.boss.isCinematicSpawning();
    }

    @Override
    public void start() {
        this.timer = 70;
        this.boss.getNavigation().stop();
        this.boss.setAttackState(VorasBossEntity.STATE_WEB);
        this.boss.level().playSound(null, this.boss.getX(), this.boss.getY(), this.boss.getZ(), ModSoundEvents.VORAS_WEBS, SoundSource.HOSTILE, 1.0F, 1.0F);
        AzCommand.create(VorasBossEntity.CONTROLLER_NAME, "web", AzPlayBehaviors.PLAY_ONCE).sendForEntity(this.boss);
    }

    @Override
    public void tick() {
        LivingEntity target = this.boss.getTarget();
        if (target != null) {
            this.boss.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }

        this.timer--;

        // En los ticks 40, 25, 10 (3 disparos secuenciales de sacos con telaraña)
        if ((this.timer == 40 || this.timer == 25 || this.timer == 10) && target != null) {
            Vec3 origin = this.boss.getEyePosition().subtract(0, 0.4, 0);
            Vec3 targetPos = target.position().add(
                (this.boss.getRandom().nextDouble() - 0.5) * 3.0,
                0.0,
                (this.boss.getRandom().nextDouble() - 0.5) * 3.0
            );
            Vec3 dir = targetPos.subtract(origin);
            double distH = Math.sqrt(dir.x * dir.x + dir.z * dir.z);

            VorasWebProjectileEntity proj = new VorasWebProjectileEntity(this.boss.level(), this.boss);
            proj.setPos(origin.x, origin.y, origin.z);
            proj.shoot(dir.x, dir.y + distH * 0.25, dir.z, 1.1F, 2.0F);
            this.boss.level().addFreshEntity(proj);
        }
    }

    @Override
    public void stop() {
        this.timer = 0;
        this.boss.setAttackState(VorasBossEntity.STATE_IDLE);
        this.cooldown = 70;
    }
}
