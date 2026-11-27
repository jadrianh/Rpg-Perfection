package com.rpg.entity.boss.voras;

import com.rpg.registry.ModEntities;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class VorasTombstoneEntity extends PathfinderMob {

    private int transformTimer = 60; // 3 segundos antes de convertirse en cofre

    public VorasTombstoneEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 100.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.MOVEMENT_SPEED, 0.0);
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float damageMultiplier, net.minecraft.world.damagesource.DamageSource damageSource) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide()) {
            this.transformTimer--;
            if (this.transformTimer <= 0) {
                if (this.level() instanceof ServerLevel serverLevel) {
                    // Partículas de rotura de piedra musgosa
                    serverLevel.sendParticles(
                        new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSSY_COBBLESTONE.defaultBlockState()),
                        this.getX(),
                        this.getY() + 0.8,
                        this.getZ(),
                        80,
                        0.6,
                        0.5,
                        0.6,
                        0.15
                    );

                    serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        SoundEvents.STONE_BREAK,
                        SoundSource.BLOCKS,
                        1.0F,
                        0.9F
                    );

                    // Invocar VorasCrateEntity en su lugar
                    VorasCrateEntity crate = ModEntities.VORAS_CRATE.create(serverLevel, EntitySpawnReason.TRIGGERED);
                    if (crate != null) {
                        crate.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                        serverLevel.addFreshEntity(crate);
                    }
                }
                this.discard();
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("TransformTimer", this.transformTimer);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.transformTimer = input.getIntOr("TransformTimer", 60);
    }
}
