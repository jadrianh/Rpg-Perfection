package com.rpg.entity.boss.voras;

import com.rpg.registry.ModEntities;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;

import java.util.List;

public class VorasWebProjectileEntity extends ThrowableProjectile {

    public VorasWebProjectileEntity(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public VorasWebProjectileEntity(Level level, LivingEntity shooter) {
        super(ModEntities.VORAS_WEB_PROJECTILE, shooter.getX(), shooter.getEyeY() - 0.1, shooter.getZ(), level);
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
                ParticleTypes.POOF,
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
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            // Invocar el saco de huevos (VorasEggSacEntity)
            VorasEggSacEntity eggSac = ModEntities.VORAS_EGG_SAC.create(serverLevel, EntitySpawnReason.TRIGGERED);
            if (eggSac != null) {
                eggSac.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                serverLevel.addFreshEntity(eggSac);
            }

            // Efecto de sonido de impacto
            serverLevel.playSound(
                null,
                this.getX(),
                this.getY(),
                this.getZ(),
                ModSoundEvents.VORAS_EGGSAC_LAND,
                SoundSource.HOSTILE,
                1.0F,
                1.0F
            );

            // Partículas de telaraña al impactar
            serverLevel.sendParticles(
                ParticleTypes.POOF,
                this.getX(),
                this.getY() + 0.2,
                this.getZ(),
                20,
                0.4,
                0.2,
                0.4,
                0.05
            );

            // Lentitud a entidades en un radio de 3 bloques
            AABB slowBox = this.getBoundingBox().inflate(3.0, 1.5, 3.0);
            List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, slowBox);
            Entity owner = this.getOwner();

            for (LivingEntity target : targets) {
                if (target != owner && !(target instanceof VorasEggSacEntity) && !(target instanceof VorasBabyEntity)) {
                    target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0), owner);
                }
            }

            this.discard();
        }
    }
}
