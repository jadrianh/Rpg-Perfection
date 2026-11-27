package com.rpg.entity.boss.voras;

import com.rpg.registry.ModEntities;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;

public class VorasVenomProjectileEntity extends ThrowableProjectile {

    public VorasVenomProjectileEntity(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public VorasVenomProjectileEntity(Level level, LivingEntity shooter) {
        super(ModEntities.VORAS_VENOM_PROJECTILE, shooter.getX(), shooter.getEyeY() - 0.1, shooter.getZ(), level);
        this.setOwner(shooter);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            this.level().addParticle(
                ParticleTypes.FALLING_OBSIDIAN_TEAR,
                this.getX() + (this.random.nextDouble() - 0.5) * 0.2,
                this.getY() + (this.random.nextDouble() - 0.5) * 0.2,
                this.getZ() + (this.random.nextDouble() - 0.5) * 0.2,
                0.0, 0.0, 0.0
            );
        }

        if (!this.level().isClientSide() && this.tickCount > 200) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        super.onHitEntity(entityHitResult);
        Entity target = entityHitResult.getEntity();

        if (target instanceof LivingEntity livingTarget && !this.level().isClientSide()) {
            Entity owner = this.getOwner();
            if (target != owner) {
                livingTarget.hurt(this.damageSources().mobProjectile(this, owner instanceof LivingEntity l ? l : null), 6.0F);
                livingTarget.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), owner);
                livingTarget.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0), owner);
            }
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);

        if (!this.level().isClientSide()) {
            this.level().playSound(
                null,
                this.getX(),
                this.getY(),
                this.getZ(),
                ModSoundEvents.VORAS_ACID_BURN,
                SoundSource.HOSTILE,
                1.0F,
                1.0F
            );

            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                    ParticleTypes.FALLING_OBSIDIAN_TEAR,
                    this.getX(),
                    this.getY() + 0.1,
                    this.getZ(),
                    25,
                    0.3,
                    0.3,
                    0.3,
                    0.05
                );
            }

            // Daño y efectos en área (radio 2.0 bloques)
            AABB splashBox = this.getBoundingBox().inflate(2.0, 1.0, 2.0);
            List<LivingEntity> nearby = this.level().getEntitiesOfClass(LivingEntity.class, splashBox);
            Entity owner = this.getOwner();

            for (LivingEntity living : nearby) {
                if (living != owner && living.isAlive()) {
                    living.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), owner);
                    living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0), owner);
                }
            }

            this.discard();
        }
    }
}
