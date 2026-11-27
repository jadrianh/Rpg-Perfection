package com.rpg.entity.boss.voras;

import com.rpg.registry.ModEntities;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class VorasEggSacEntity extends PathfinderMob {

    private int hatchTimer = 80; // 4 segundos para eclosionar

    public VorasEggSacEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 10.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.MOVEMENT_SPEED, 0.0);
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide()) {
            this.hatchTimer--;
            if (this.hatchTimer <= 0) {
                this.hatch();
            }
        }
    }

    private void hatch() {
        if (this.level() instanceof ServerLevel serverLevel) {
            // Sonido de rotura del saco
            serverLevel.playSound(
                null,
                this.getX(),
                this.getY(),
                this.getZ(),
                ModSoundEvents.VORAS_EGGSAC_BREAK,
                SoundSource.HOSTILE,
                1.0F,
                1.0F
            );

            // Nube de partículas de telaraña/rotura
            serverLevel.sendParticles(
                ParticleTypes.POOF,
                this.getX(),
                this.getY() + 0.3,
                this.getZ(),
                60,
                0.5,
                0.3,
                0.5,
                0.08
            );

            // Invocar 6 crías de Voras en un pequeño radio
            for (int i = 0; i < 6; i++) {
                VorasBabyEntity baby = ModEntities.VORAS_BABY.create(serverLevel, EntitySpawnReason.TRIGGERED);
                if (baby != null) {
                    double offsetX = (this.random.nextDouble() - 0.5) * 1.2;
                    double offsetZ = (this.random.nextDouble() - 0.5) * 1.2;
                    baby.snapTo(this.getX() + offsetX, this.getY(), this.getZ() + offsetZ, this.random.nextFloat() * 360.0F, 0.0F);
                    baby.setDeltaMovement(offsetX * 0.2, 0.25, offsetZ * 0.2);
                    serverLevel.addFreshEntity(baby);
                }
            }

            this.discard();
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            // Si el jugador lo destruye antes de tiempo, emite partículas pero NO nacen crías
            serverLevel.sendParticles(
                ParticleTypes.POOF,
                this.getX(),
                this.getY() + 0.3,
                this.getZ(),
                40,
                0.4,
                0.3,
                0.4,
                0.05
            );
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("HatchTimer", this.hatchTimer);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.hatchTimer = input.getIntOr("HatchTimer", 80);
    }
}
