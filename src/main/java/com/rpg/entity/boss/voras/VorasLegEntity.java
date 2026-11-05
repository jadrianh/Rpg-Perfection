package com.rpg.entity.boss.voras;

import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class VorasLegEntity extends PathfinderMob {

    private static final EntityDataAccessor<Boolean> LANDED = SynchedEntityData.defineId(VorasLegEntity.class, EntityDataSerializers.BOOLEAN);

    private int despawnTimer = 60; // 3 segundos en el suelo tras aterrizar

    public VorasLegEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 1.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.MOVEMENT_SPEED, 0.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LANDED, false);
    }

    public boolean isLanded() {
        return this.entityData.get(LANDED);
    }

    public void setLanded(boolean landed) {
        this.entityData.set(LANDED, landed);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            if (!this.isLanded()) {
                this.level().addParticle(
                    ParticleTypes.FALLING_OBSIDIAN_TEAR,
                    this.getX() + (this.random.nextDouble() - 0.5) * 0.3,
                    this.getY() + 0.3,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.3,
                    0.0, 0.0, 0.0
                );
            }
        } else {
            if (!this.isLanded()) {
                if (this.onGround()) {
                    this.setLanded(true);
                    this.setDeltaMovement(0.0, 0.0, 0.0);

                    // Sonido aleatorio de impacto
                    SoundEvent impactSound = switch (this.random.nextInt(3)) {
                        case 0 -> ModSoundEvents.VORAS_LEG_IMPACT;
                        case 1 -> ModSoundEvents.VORAS_LEG_REMOVE;
                        default -> ModSoundEvents.VORAS_LEG_IMPACT;
                    };

                    this.level().playSound(
                        null,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        impactSound,
                        SoundSource.HOSTILE,
                        1.0F,
                        1.0F
                    );
                }
            } else {
                this.despawnTimer--;
                if (this.despawnTimer <= 0) {
                    if (this.level() instanceof ServerLevel serverLevel) {
                        serverLevel.playSound(
                            null,
                            this.getX(),
                            this.getY(),
                            this.getZ(),
                            ModSoundEvents.VORAS_MAGIC_POOF_SMALL,
                            SoundSource.HOSTILE,
                            0.75F,
                            1.0F
                        );

                        serverLevel.sendParticles(ColorParticleOption.create(ParticleTypes.FLASH, 0xFFFFFF), this.getX(), this.getY() + 0.5, this.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
                        serverLevel.sendParticles(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0F), this.getX(), this.getY() + 0.5, this.getZ(), 15, 0.3, 0.3, 0.3, 0.02);
                        serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.5, this.getZ(), 25, 0.4, 0.4, 0.4, 0.05);
                    }
                    this.discard();
                }
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Landed", this.isLanded());
        output.putInt("DespawnTimer", this.despawnTimer);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setLanded(input.getBooleanOr("Landed", false));
        this.despawnTimer = input.getIntOr("DespawnTimer", 60);
    }
}
