package com.rpg.entity.soul_corrupted;

import com.rpg.registry.ModEffects;
import com.rpg.registry.ModItems;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public class SoulCorruptedCreeperEntity extends Creeper {
    private boolean explodedEffectApplied = false;

    public SoulCorruptedCreeperEntity(EntityType<? extends Creeper> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 8; // 50% more XP than vanilla
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Creeper.createAttributes()
            .add(Attributes.MAX_HEALTH, 30.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.28D);
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide() && this.isAlive() && !this.explodedEffectApplied) {
            // Trigger soulsick III just before the explosion occurs at max swell
            if (this.getSwelling(1.0F) >= 1.0F) {
                this.explodedEffectApplied = true;
                applySoulsickInRadius(2, 8.0D, 300); // Soulsick III for 15 seconds
            }
        }
        super.tick();
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        // Instability activation: if defeated before completing full explosion fuse
        if (!this.level().isClientSide() && !this.explodedEffectApplied) {
            this.explodedEffectApplied = true;
            applySoulsickInRadius(0, 5.0D, 160); // Soulsick I for 8 seconds

            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                    com.rpg.registry.ModParticleTypes.SOUL_ASCENDING,
                    this.getX(),
                    this.getY() + 0.5D,
                    this.getZ(),
                    35,
                    0.5D, 0.5D, 0.5D,
                    0.08D
                );
                serverLevel.playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    SoundEvents.SOUL_ESCAPE,
                    SoundSource.HOSTILE,
                    1.2F,
                    1.0F
                );
            }
        }
    }

    private void applySoulsickInRadius(int amplifier, double radius, int durationTicks) {
        AABB box = AABB.ofSize(this.position(), radius * 2.0D, radius * 2.0D, radius * 2.0D);
        List<LivingEntity> nearby = this.level().getEntitiesOfClass(LivingEntity.class, box, entity ->
            entity != this && !(entity instanceof SoulCorruptedCreeperEntity) && entity.isAlive()
        );

        for (LivingEntity target : nearby) {
            target.addEffect(new MobEffectInstance(ModEffects.SOULSICK, durationTicks, amplifier));
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide()) {
            if (this.random.nextFloat() < 0.35F) {
                this.level().addParticle(
                    com.rpg.registry.ModParticleTypes.SOUL_ASCENDING,
                    this.getRandomX(0.5D),
                    this.getY() + this.random.nextDouble() * this.getBbHeight(),
                    this.getRandomZ(0.5D),
                    0.0D, 0.02D, 0.0D
                );
            }
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);

        // No riding
        if (this.isPassenger()) {
            this.stopRiding();
        }

        // Spawn 3 or 4 vanilla creepers nearby when spawning naturally
        if (reason == EntitySpawnReason.NATURAL && level instanceof ServerLevel serverLevel) {
            int companionCount = 3 + level.getRandom().nextInt(2);
            for (int i = 0; i < companionCount; i++) {
                Creeper companion = EntityTypes.CREEPER.create(serverLevel, EntitySpawnReason.NATURAL);
                if (companion != null) {
                    double offsetX = (level.getRandom().nextDouble() - 0.5D) * 6.0D;
                    double offsetZ = (level.getRandom().nextDouble() - 0.5D) * 6.0D;
                    companion.setPos(this.getX() + offsetX, this.getY(), this.getZ() + offsetZ);
                    companion.setYRot(this.getYRot());
                    companion.finalizeSpawn(level, difficulty, EntitySpawnReason.NATURAL, null);
                    level.addFreshEntity(companion);
                }
            }
        }

        return data;
    }

    @Override
    protected int getBaseExperienceReward(ServerLevel level) {
        return 8;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        if (recentlyHit) {
            // Vanilla creeper drops
            int powderCount = this.random.nextInt(3);
            if (powderCount > 0) {
                this.spawnAtLocation(level, new ItemStack(Items.GUNPOWDER, powderCount));
            }
            // Soul Shard drop
            int shardCount = 1 + this.random.nextInt(2);
            this.spawnAtLocation(level, new ItemStack(ModItems.SOUL_SHARD, shardCount));
        }
    }
}
