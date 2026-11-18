package com.rpg.entity.predator.dragullager;

import com.rpg.registry.ModEffects;
import com.rpg.registry.ModEntities;
import com.rpg.registry.ModParticleTypes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class BloodProjectileEntity extends Projectile {

    public BloodProjectileEntity(EntityType<? extends BloodProjectileEntity> entityType, Level level) {
        super(entityType, level);
    }

    public BloodProjectileEntity(Level level, LivingEntity owner) {
        super(ModEntities.BLOOD_PROJECTILE, level);
        this.setOwner(owner);
        this.setPos(owner.getX(), owner.getEyeY() - 0.1, owner.getZ());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ModParticleTypes.CRIMSON_ASCENDING, this.getX(), this.getY(), this.getZ(), 2, 0.05, 0.05, 0.05, 0.01);
        }

        if (this.tickCount > 100) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        Entity target = hitResult.getEntity();

        if (target instanceof LivingEntity livingTarget && !this.level().isClientSide()) {
            ServerLevel serverLevel = (ServerLevel) this.level();
            Entity owner = this.getOwner();

            // 6.0f de daño mágico
            livingTarget.hurtServer(serverLevel, this.damageSources().magic(), 6.0F);

            // Bleeding I por 100 ticks (5s)
            livingTarget.addEffect(new MobEffectInstance(ModEffects.BLEEDING, 100, 0));

            // Curar 4.0 HP al Dragullager si está vivo
            if (owner instanceof LivingEntity livingOwner && livingOwner.isAlive()) {
                livingOwner.heal(4.0F);
                serverLevel.sendParticles(ParticleTypes.HEART, livingOwner.getX(), livingOwner.getY() + 1.2, livingOwner.getZ(), 3, 0.2, 0.2, 0.2, 0.05);
            }

            // Efectos audiovisuales de impacto
            serverLevel.sendParticles(ModParticleTypes.CRIMSON_ASCENDING, this.getX(), this.getY() + 0.3, this.getZ(), 8, 0.2, 0.2, 0.2, 0.05);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_HURT, SoundSource.HOSTILE, 1.0F, 0.8F);
        }

        this.discard();
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (!this.level().isClientSide()) {
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ModParticleTypes.CRIMSON_ASCENDING, this.getX(), this.getY(), this.getZ(), 6, 0.15, 0.15, 0.15, 0.02);
            }
            this.discard();
        }
    }

    @Override
    protected double getDefaultGravity() {
        return 0.01;
    }
}
