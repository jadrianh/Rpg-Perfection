package com.rpg.entity.boss.voras.ai;

import com.rpg.entity.boss.voras.VorasBossEntity;
import com.rpg.entity.boss.voras.VorasVenomProjectileEntity;
import com.rpg.registry.ModSoundEvents;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class VorasShootVenomGoal extends Goal {

    private final VorasBossEntity boss;
    private int timer = 0;
    private int cooldown = 60;

    public VorasShootVenomGoal(VorasBossEntity boss) {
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
        return distSq >= 36.0 && distSq <= 1024.0; // entre 6 y 32 bloques
    }

    @Override
    public boolean canContinueToUse() {
        return this.timer > 0 && !this.boss.isStunned() && !this.boss.isCinematicSpawning();
    }

    @Override
    public void start() {
        this.timer = 40;
        this.boss.getNavigation().stop();
        this.boss.setAttackState(VorasBossEntity.STATE_SPIT);
        AzCommand.create(VorasBossEntity.CONTROLLER_NAME, "spit", AzPlayBehaviors.PLAY_ONCE).sendForEntity(this.boss);
    }

    @Override
    public void tick() {
        LivingEntity target = this.boss.getTarget();
        if (target != null) {
            this.boss.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }

        this.timer--;

        // En el tick 20 (a la mitad de la animación 'spit'), dispara 3 proyectiles parabólicos
        if (this.timer == 20 && target != null) {
            this.boss.level().playSound(null, this.boss.getX(), this.boss.getY(), this.boss.getZ(), ModSoundEvents.VORAS_ACID_BURN, SoundSource.HOSTILE, 1.0F, 1.0F);

            Vec3 origin = this.boss.getEyePosition().subtract(0, 0.4, 0);
            Vec3 targetPos = target.getEyePosition();
            Vec3 dir = targetPos.subtract(origin).normalize();

            // 3 proyectiles con dispersión horizontal
            double[] yawOffsets = {-0.15, 0.0, 0.15};
            for (double offset : yawOffsets) {
                VorasVenomProjectileEntity proj = new VorasVenomProjectileEntity(this.boss.level(), this.boss);
                proj.setPos(origin.x, origin.y, origin.z);
                Vec3 shotDir = new Vec3(dir.x + offset * dir.z, dir.y + 0.15, dir.z - offset * dir.x).normalize();
                proj.shoot(shotDir.x, shotDir.y, shotDir.z, 1.25F, 1.0F);
                this.boss.level().addFreshEntity(proj);
            }
        }
    }

    @Override
    public void stop() {
        this.timer = 0;
        this.boss.setAttackState(VorasBossEntity.STATE_IDLE);
        this.cooldown = 60;
    }
}
