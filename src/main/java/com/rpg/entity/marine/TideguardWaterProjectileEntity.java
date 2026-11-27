package com.rpg.entity.marine;

import com.rpg.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class TideguardWaterProjectileEntity extends ThrowableProjectile {

    public TideguardWaterProjectileEntity(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public TideguardWaterProjectileEntity(Level level, LivingEntity shooter) {
        super(ModEntities.TIDEGUARD_WATER_PROJECTILE, shooter.getX(), shooter.getEyeY() - 0.1, shooter.getZ(), level);
        this.setOwner(shooter);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected double getDefaultGravity() {
        return 0.005; // Trayectoria mayormente recta acuática
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            this.level().addParticle(
                ParticleTypes.BUBBLE,
                this.getX() + (this.random.nextDouble() - 0.5) * 0.3,
                this.getY() + (this.random.nextDouble() - 0.5) * 0.3,
                this.getZ() + (this.random.nextDouble() - 0.5) * 0.3,
                0.0, 0.02, 0.0
            );
            if (this.random.nextBoolean()) {
                this.level().addParticle(
                    ParticleTypes.SPLASH,
                    this.getX(), this.getY(), this.getZ(),
                    0.0, 0.05, 0.0
                );
            }
        }

        if (!this.level().isClientSide() && this.tickCount > 100) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        super.onHitEntity(entityHitResult);
        Entity target = entityHitResult.getEntity();

        if (target instanceof LivingEntity livingTarget && !this.level().isClientSide()) {
            Entity owner = this.getOwner();
            if (target != owner && !(target instanceof TideguardEntity)) {
                livingTarget.hurtServer(
                    (ServerLevel) this.level(),
                    this.damageSources().mobProjectile(this, owner instanceof LivingEntity l ? l : null),
                    6.0F
                );
                livingTarget.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1), owner);

                Vec3 delta = livingTarget.position().subtract(this.position()).normalize().scale(0.6);
                livingTarget.push(delta.x, 0.2, delta.z);

                this.level().playSound(
                    null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 1.0F, 1.2F
                );
                this.discard();
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
        if (!this.level().isClientSide()) {
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                    ParticleTypes.SPLASH,
                    this.getX(), this.getY(), this.getZ(),
                    10, 0.2, 0.2, 0.2, 0.1
                );
            }
            this.discard();
        }
    }
}
