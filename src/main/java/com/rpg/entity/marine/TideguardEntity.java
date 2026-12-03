package com.rpg.entity.marine;

import com.rpg.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class TideguardEntity extends Monster {

    private static final EntityDataAccessor<Integer> SHIELDS = SynchedEntityData.defineId(
        TideguardEntity.class, EntityDataSerializers.INT
    );

    private int shieldRegenTimer = 0;

    public TideguardEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 80.0)
            .add(Attributes.MOVEMENT_SPEED, 0.22)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.ATTACK_DAMAGE, 6.0)
            .add(Attributes.ARMOR, 6.0)
            .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new TideguardWaterAttackGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(4, new RandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SHIELDS, 4);
    }

    public int getShields() {
        return this.entityData.get(SHIELDS);
    }

    public void setShields(int count) {
        this.entityData.set(SHIELDS, Math.max(0, Math.min(4, count)));
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Shields", this.getShields());
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setShields(input.getIntOr("Shields", 4));
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.isInWater()) {
            Vec3 move = this.getDeltaMovement();
            this.setDeltaMovement(move.x, move.y * 0.9 + 0.01, move.z);
        }

        if (!this.level().isClientSide()) {
            if (this.getShields() < 4) {
                this.shieldRegenTimer++;
                if (this.shieldRegenTimer >= 240) { // 12 segundos regenera un escudo
                    this.setShields(this.getShields() + 1);
                    this.shieldRegenTimer = 0;
                    this.playSound(SoundEvents.CONDUIT_ACTIVATE, 1.0F, 1.5F);
                }
            }
        }
    }

    private boolean isMaceWeapon(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (stack.is(ItemTags.MACE_ENCHANTABLE)) return true;
        if (stack.getItem() instanceof MaceItem) return true;
        String name = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().toLowerCase();
        return name.contains("mace");
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.getShields() > 0) {
            // Si es un proyectil, deflectar completamente
            if (source.getDirectEntity() instanceof Projectile) {
                level.sendParticles(
                    ParticleTypes.SPLASH,
                    this.getX(), this.getY() + 1.0, this.getZ(),
                    25, 0.4, 0.4, 0.4, 0.15
                );
                this.playSound(SoundEvents.SHIELD_BLOCK.value(), 1.0F, 1.2F);
                return false;
            }

            LivingEntity attacker = source.getEntity() instanceof LivingEntity living ? living : null;
            ItemStack weapon = attacker != null ? attacker.getMainHandItem() : ItemStack.EMPTY;
            boolean isMace = isMaceWeapon(weapon);

            // Mazas destruyen 2 escudos (o todos si golpea cayendo con smash attack)
            int shieldsToBreak = 1;
            if (isMace) {
                if (attacker != null && attacker.fallDistance > 1.2F) {
                    shieldsToBreak = this.getShields(); // Smash aéreo de maza pulveriza todos los escudos
                } else {
                    shieldsToBreak = 2; // Ataque normal de maza rompe 2 escudos
                }
            }

            int prevShields = this.getShields();
            int newShields = Math.max(0, prevShields - shieldsToBreak);
            this.setShields(newShields);
            this.shieldRegenTimer = 0; // Reinicia tiempo de regeneración al recibir daño a los escudos

            // Efectos visuales y de sonido progresivos
            if (newShields == 0) {
                // Escudos completamente destruidos: gran explosión de agua y sonido atronador
                level.sendParticles(
                    ParticleTypes.SPLASH,
                    this.getX(), this.getY() + 1.0, this.getZ(),
                    60, 0.8, 0.8, 0.8, 0.25
                );
                level.sendParticles(
                    ParticleTypes.NAUTILUS,
                    this.getX(), this.getY() + 1.0, this.getZ(),
                    35, 0.7, 0.7, 0.7, 0.15
                );
                level.sendParticles(
                    ParticleTypes.BUBBLE_POP,
                    this.getX(), this.getY() + 1.0, this.getZ(),
                    40, 0.6, 0.6, 0.6, 0.1
                );
                this.playSound(SoundEvents.CONDUIT_DEACTIVATE, 1.5F, 0.8F);
                this.playSound(SoundEvents.ITEM_BREAK.value(), 1.2F, 0.6F);
                if (isMace) {
                    this.playSound(SoundEvents.MACE_SMASH_GROUND, 1.4F, 0.9F);
                }
            } else {
                // Pérdida progresiva de escudo
                level.sendParticles(
                    ParticleTypes.SPLASH,
                    this.getX(), this.getY() + 1.0, this.getZ(),
                    30, 0.5, 0.5, 0.5, 0.15
                );
                level.sendParticles(
                    ParticleTypes.NAUTILUS,
                    this.getX(), this.getY() + 1.0, this.getZ(),
                    15, 0.4, 0.4, 0.4, 0.1
                );
                level.sendParticles(
                    ParticleTypes.BUBBLE_POP,
                    this.getX(), this.getY() + 1.0, this.getZ(),
                    20, 0.4, 0.4, 0.4, 0.05
                );
                this.playSound(SoundEvents.SHIELD_BREAK.value(), 1.1F, 1.0F);
                this.playSound(SoundEvents.GLASS_BREAK, 1.0F, 0.85F);
                if (isMace) {
                    this.playSound(SoundEvents.MACE_SMASH_AIR, 1.2F, 1.1F);
                }
            }

            // Daño reducido un 30% mientras tenga escudos activos
            amount *= 0.7F;
        }

        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        if (!recentlyHit) {
            return;
        }

        // 100% drop de Piedra de la Vida
        this.spawnAtLocation(level, new ItemStack(ModItems.STONE_OF_LIFE, 1));

        // Prismarine Shards
        int shards = 1 + this.random.nextInt(3);
        this.spawnAtLocation(level, new ItemStack(Items.PRISMARINE_SHARD, shards));

        // Dark Prismarine Shard
        int darkShards = 1 + this.random.nextInt(2);
        this.spawnAtLocation(level, new ItemStack(ModItems.DARK_PRISMARINE_SHARD, darkShards));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.GUARDIAN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.GUARDIAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GUARDIAN_DEATH;
    }

    static class TideguardWaterAttackGoal extends Goal {
        private final TideguardEntity tideguard;
        private int attackCooldown = 0;

        public TideguardWaterAttackGoal(TideguardEntity tideguard) {
            this.tideguard = tideguard;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.tideguard.getTarget();
            return target != null && target.isAlive() && this.tideguard.distanceToSqr(target) > 9.0 && this.tideguard.distanceToSqr(target) < 400.0;
        }

        @Override
        public void start() {
            this.attackCooldown = 20;
        }

        @Override
        public void tick() {
            LivingEntity target = this.tideguard.getTarget();
            if (target == null) return;

            this.tideguard.getLookControl().setLookAt(target, 30.0F, 30.0F);

            if (this.attackCooldown > 0) {
                this.attackCooldown--;
            } else {
                this.attackCooldown = 50 + this.tideguard.getRandom().nextInt(20);

                double dx = target.getX() - this.tideguard.getX();
                double dy = target.getY(0.5) - this.tideguard.getEyeY();
                double dz = target.getZ() - this.tideguard.getZ();

                TideguardWaterProjectileEntity projectile = new TideguardWaterProjectileEntity(
                    this.tideguard.level(), this.tideguard
                );
                projectile.shoot(dx, dy, dz, 0.9F, 1.0F);
                this.tideguard.level().addFreshEntity(projectile);

                this.tideguard.level().playSound(
                    null, this.tideguard.getX(), this.tideguard.getY(), this.tideguard.getZ(),
                    SoundEvents.GUARDIAN_ATTACK, SoundSource.HOSTILE, 1.0F, 1.5F
                );
            }
        }
    }
}
