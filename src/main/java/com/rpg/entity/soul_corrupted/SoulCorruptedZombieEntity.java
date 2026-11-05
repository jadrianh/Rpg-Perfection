package com.rpg.entity.soul_corrupted;

import com.rpg.registry.ModEffects;
import com.rpg.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public class SoulCorruptedZombieEntity extends Zombie {

    public SoulCorruptedZombieEntity(EntityType<? extends Zombie> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 8; // 50% more XP than vanilla
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
            .add(Attributes.MAX_HEALTH, 50.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.25D)
            .add(Attributes.ATTACK_DAMAGE, 7.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.4D);
    }

    @Override
    protected boolean isSunSensitive() {
        return false;
    }

    @Override
    public boolean isBaby() {
        return false; // Does not spawn as baby or mount jockeys
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hurt = super.doHurtTarget(level, target);
        if (hurt && target instanceof LivingEntity living) {
            // Apply Soulsick I for 10 seconds (200 ticks)
            living.addEffect(new MobEffectInstance(ModEffects.SOULSICK, 200, 0));
        }
        return hurt;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide()) {
            if (this.random.nextFloat() < 0.35F) {
                this.level().addParticle(
                    com.rpg.registry.ModParticleTypes.SOUL_ASCENDING,
                    this.getRandomX(0.6D),
                    this.getY() + this.random.nextDouble() * this.getBbHeight(),
                    this.getRandomZ(0.6D),
                    0.0D, 0.02D, 0.0D
                );
            }
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);

        // Remove any armor
        this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        this.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        this.setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
        this.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        this.setDropChance(EquipmentSlot.HEAD, 0.0F);
        this.setDropChance(EquipmentSlot.CHEST, 0.0F);
        this.setDropChance(EquipmentSlot.LEGS, 0.0F);
        this.setDropChance(EquipmentSlot.FEET, 0.0F);

        // Diamond sword with 0.5% drop rate (0.005F)
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.005F);

        // No riding
        if (this.isPassenger()) {
            this.stopRiding();
        }

        // Spawn 3 or 4 vanilla zombies nearby when spawning naturally
        if (reason == EntitySpawnReason.NATURAL && level instanceof ServerLevel serverLevel) {
            int companionCount = 3 + level.getRandom().nextInt(2);
            for (int i = 0; i < companionCount; i++) {
                Zombie companion = EntityTypes.ZOMBIE.create(serverLevel, EntitySpawnReason.NATURAL);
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
            // Vanilla zombie drops
            int fleshCount = this.random.nextInt(3);
            if (fleshCount > 0) {
                this.spawnAtLocation(level, new ItemStack(Items.ROTTEN_FLESH, fleshCount));
            }
            // Soul Shard drop
            int shardCount = 1 + this.random.nextInt(2);
            this.spawnAtLocation(level, new ItemStack(ModItems.SOUL_SHARD, shardCount));
        }
    }
}
