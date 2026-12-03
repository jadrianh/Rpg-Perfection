package com.rpg.entity.zombie;

import com.rpg.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class ZombeeEntity extends Monster {

    private static final EntityDataAccessor<Float> SHIELD_HEALTH = SynchedEntityData.defineId(
        ZombeeEntity.class,
        EntityDataSerializers.FLOAT
    );

    private static final float MAX_SHIELD = 10.0F;

    public ZombeeEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new FlyingMoveControl<>(this, 20, true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 20.0)
            .add(Attributes.MOVEMENT_SPEED, 0.23)
            .add(Attributes.FLYING_SPEED, 0.35)
            .add(Attributes.ATTACK_DAMAGE, 6.5)
            .add(Attributes.ARMOR, 2.0)
            .add(Attributes.FOLLOW_RANGE, 35.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SHIELD_HEALTH, MAX_SHIELD);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new ZombeeFlyingAttackGoal(this));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomFlyingGoal(this, 1.0));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, ZombeeEntity.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
    }

    public boolean hasHiveHelmet() {
        return this.entityData.get(SHIELD_HEALTH) > 0.0F;
    }

    public float getShieldHealth() {
        return this.entityData.get(SHIELD_HEALTH);
    }

    public void setShieldHealth(float health) {
        this.entityData.set(SHIELD_HEALTH, Math.max(0.0F, health));
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        // Inmune al daño por caída gracias a las alas
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.setNoGravity(true);

        // Zumbido periódico de alas
        if (!this.level().isClientSide() && this.isAlive() && this.tickCount % 25 == 0) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BEE_LOOP, SoundSource.HOSTILE, 0.4F, 1.3F);
        }

        // Si se destruye el casco de panal, se quema de día como un zombi normal
        if (!this.level().isClientSide() && this.isAlive() && !this.hasHiveHelmet()) {
            boolean isDay = this.level().isBrightOutside();
            if (isDay) {
                float brightness = this.getLightLevelDependentMagicValue();
                BlockPos pos = BlockPos.containing(this.getX(), this.getEyeY(), this.getZ());
                boolean inSun = this.level().canSeeSky(pos);
                if (brightness > 0.5F && inSun && !this.isInWaterOrRain()) {
                    this.igniteForSeconds(8.0F);
                }
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isInvulnerableTo(level, source)) {
            return false;
        }

        float shield = this.getShieldHealth();
        if (shield > 0.0F && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (amount <= shield) {
                this.setShieldHealth(shield - amount);
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.HONEY_BLOCK_HIT, this.getSoundSource(), 1.0F, 1.1F);
                level.sendParticles(ParticleTypes.FALLING_HONEY, this.getX(), this.getY() + 1.5, this.getZ(), 8, 0.25, 0.2, 0.25, 0.05);
                return true;
            } else {
                float excess = amount - shield;
                this.setShieldHealth(0.0F);

                // Rotura del panal: sonido de rotura y partículas de miel
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.HONEY_BLOCK_BREAK, this.getSoundSource(), 1.2F, 0.9F);
                level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, Items.HONEYCOMB), this.getX(), this.getY() + 1.6, this.getZ(), 16, 0.25, 0.25, 0.25, 0.08);
                level.sendParticles(ParticleTypes.FALLING_HONEY, this.getX(), this.getY() + 1.5, this.getZ(), 12, 0.25, 0.2, 0.25, 0.05);
                return super.hurtServer(level, source, excess);
            }
        }

        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            // Aplica el efecto Honeyed por 8 segundos (160 ticks)
            living.addEffect(new MobEffectInstance(ModEffects.HONEYED, 160, 0), this);
            level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.PLAYERS, 1.0F, 1.0F);
            level.sendParticles(ParticleTypes.FALLING_HONEY, target.getX(), target.getY() + 1.0, target.getZ(), 10, 0.2, 0.3, 0.2, 0.05);
        }
        return hit;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        if (!recentlyHit) {
            return;
        }

        // 1-2 carne podrida garantizada
        int fleshCount = 1 + this.random.nextInt(2);
        this.spawnAtLocation(level, new ItemStack(Items.ROTTEN_FLESH, fleshCount));

        // Panal (honeycomb) con 50% de probabilidad solo si murió con el casco intacto
        if (this.hasHiveHelmet() && this.random.nextFloat() < 0.50F) {
            this.spawnAtLocation(level, new ItemStack(Items.HONEYCOMB));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ZOMBIE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }

    @Override
    public float getVoicePitch() {
        // Tono un poco más agudo para dar el efecto híbrido de zombi y abeja
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.25F;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putFloat("ShieldHealth", this.getShieldHealth());
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setShieldHealth(input.getFloatOr("ShieldHealth", MAX_SHIELD));
    }

    // Objetivo de ataque volador 3D hacia el objetivo
    static class ZombeeFlyingAttackGoal extends Goal {
        private final ZombeeEntity zombee;
        private int attackCooldown = 0;

        public ZombeeFlyingAttackGoal(ZombeeEntity zombee) {
            this.zombee = zombee;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.zombee.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.zombee.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void tick() {
            LivingEntity target = this.zombee.getTarget();
            if (target == null) return;

            this.zombee.getLookControl().setLookAt(target, 60.0F, 60.0F);

            double distSq = this.zombee.distanceToSqr(target);

            // Persecución aérea en 3D
            Vec3 targetPos = target.position().add(0, target.getEyeHeight() * 0.6, 0);
            this.zombee.getMoveControl().setWantedPosition(targetPos.x, targetPos.y, targetPos.z, 1.25);

            if (this.attackCooldown > 0) {
                this.attackCooldown--;
            }

            // Distancia de ataque cuerpo a cuerpo (radio ~1.8 bloques)
            if (distSq <= 3.8 && this.attackCooldown <= 0) {
                if (this.zombee.level() instanceof ServerLevel serverLevel) {
                    this.zombee.doHurtTarget(serverLevel, target);
                }
                this.attackCooldown = 20; // 1 segundo entre ataques
            }
        }
    }
}
