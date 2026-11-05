package com.rpg.entity.soul_corrupted;

import com.rpg.registry.ModEffects;
import com.rpg.registry.ModItems;
import java.util.Optional;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public class SoulCorruptedSkeletonEntity extends Skeleton {

    public SoulCorruptedSkeletonEntity(EntityType<? extends Skeleton> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 8; // 50% more XP than vanilla
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Skeleton.createAttributes()
            .add(Attributes.MAX_HEALTH, 35.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.25D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.25D);
    }

    @Override
    protected void registerGoals() {
        // Excludes FleeSunGoal and RestrictSunGoal to prevent daylight fleeing
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Wolf.class, 6.0F, 1.0D, 1.2D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource damageSource, float amount) {
        // Immune to lightning
        if (damageSource.is(DamageTypes.LIGHTNING_BOLT)) {
            return false;
        }
        return super.hurtServer(level, damageSource, amount);
    }

    @Override
    protected AbstractArrow getArrow(ItemStack arrowStack, float velocity, @Nullable ItemStack weapon) {
        AbstractArrow arrow = super.getArrow(arrowStack, velocity, weapon);
        if (arrow instanceof Arrow tippedArrow) {
            // Apply Soulsick I on hit for 7 seconds (140 ticks)
            tippedArrow.addEffect(new MobEffectInstance(ModEffects.SOULSICK, 140, 0));
        }
        return arrow;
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

        // Enchanted bow with base drop rate (0.085F)
        ItemStack bow = new ItemStack(Items.BOW);
        if (level instanceof ServerLevel serverLevel) {
            EnchantmentHelper.enchantItem(
                serverLevel.getRandom(),
                bow,
                15 + serverLevel.getRandom().nextInt(15),
                serverLevel.registryAccess(),
                Optional.empty()
            );
        }
        this.setItemSlot(EquipmentSlot.MAINHAND, bow);
        this.setDropChance(EquipmentSlot.MAINHAND, 0.085F);

        // No riding (no spider jockeys)
        if (this.isPassenger()) {
            this.stopRiding();
        }

        // Spawn 3 or 4 vanilla skeletons nearby when spawning naturally
        if (reason == EntitySpawnReason.NATURAL && level instanceof ServerLevel serverLevel) {
            int companionCount = 3 + level.getRandom().nextInt(2);
            for (int i = 0; i < companionCount; i++) {
                Skeleton companion = EntityTypes.SKELETON.create(serverLevel, EntitySpawnReason.NATURAL);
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
            // Vanilla skeleton drops
            int boneCount = this.random.nextInt(3);
            if (boneCount > 0) {
                this.spawnAtLocation(level, new ItemStack(Items.BONE, boneCount));
            }
            int arrowCount = this.random.nextInt(3);
            if (arrowCount > 0) {
                this.spawnAtLocation(level, new ItemStack(Items.ARROW, arrowCount));
            }
            // Soul Shard drop
            int shardCount = 1 + this.random.nextInt(2);
            this.spawnAtLocation(level, new ItemStack(ModItems.SOUL_SHARD, shardCount));
        }
    }
}
