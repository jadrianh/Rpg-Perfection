package com.rpg.entity.predator.dragullager;

import com.rpg.registry.ModEntities;
import com.rpg.world.BloodMoonManager;
import com.rpg.registry.ModItems;
import com.rpg.registry.ModParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class DragullagerEntity extends Monster {

    public static final String CONTROLLER_NAME = "dragullager_controller";

    private int bloodProjectileCooldownTicks = 0;
    private int batSwarmCooldownTicks = 0;
    private int mistDispersionCooldownTicks = 0;

    public DragullagerEntity(EntityType<? extends DragullagerEntity> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 25;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 45.0)
            .add(Attributes.ATTACK_DAMAGE, 6.0)
            .add(Attributes.MOVEMENT_SPEED, 0.28)
            .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MistDispersionGoal(this));
        this.goalSelector.addGoal(3, new BatSwarmGoal(this));
        this.goalSelector.addGoal(4, new ShootBloodProjectileGoal(this));
        this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        // Arde bajo la luz directa del sol si no tiene casco ni techo
        if (this.isAlive() && !this.level().isClientSide()) {
            boolean inSunlight = this.level().getSkyDarken() < 4
                && !this.level().isRainingAt(this.blockPosition())
                && this.level().canSeeSky(this.blockPosition());
            if (inSunlight) {
                ItemStack helmet = this.getItemBySlot(EquipmentSlot.HEAD);
                if (!helmet.isEmpty()) {
                    if (helmet.isDamageableItem()) {
                        helmet.setDamageValue(helmet.getDamageValue() + this.random.nextInt(2));
                        if (helmet.getDamageValue() >= helmet.getMaxDamage()) {
                            this.onEquippedItemBroken(helmet, EquipmentSlot.HEAD);
                            this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                        }
                    }
                    inSunlight = false;
                }

                if (inSunlight) {
                    this.igniteForSeconds(8.0F);
                }
            }
        }

        super.aiStep();
    }

    @Override
    public void tick() {
        super.tick();

        if (this.bloodProjectileCooldownTicks > 0) this.bloodProjectileCooldownTicks--;
        if (this.batSwarmCooldownTicks > 0) this.batSwarmCooldownTicks--;
        if (this.mistDispersionCooldownTicks > 0) this.mistDispersionCooldownTicks--;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel serverLevel, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(serverLevel, damageSource, recentlyHit);
        if (!recentlyHit) {
            return;
        }

        // 2 a 6 esmeraldas (100%)
        int emeralds = 2 + this.random.nextInt(5);
        this.spawnAtLocation(serverLevel, new ItemStack(Items.EMERALD, emeralds));

        // 1 Bloody Tear (0.5%)
        if (this.random.nextFloat() < 0.005F) {
            this.spawnAtLocation(serverLevel, new ItemStack(ModItems.BLOODY_TEAR));
        }

        // 1 Totem of Undying (3%)
        if (this.random.nextFloat() < 0.03F) {
            this.spawnAtLocation(serverLevel, new ItemStack(Items.TOTEM_OF_UNDYING));
        }

        // 1 Tattered Tome (1.5%)
        if (this.random.nextFloat() < 0.015F) {
            this.spawnAtLocation(serverLevel, new ItemStack(ModItems.TATTERED_TOME));
        }

        // 1 Mask of Hunger (25% - drop exclusivo de Dragullager)
        if (this.random.nextFloat() < 0.25F) {
            this.spawnAtLocation(serverLevel, new ItemStack(ModItems.MASK_OF_HUNGER));
        }
    }

    public int getBloodProjectileCooldownTicks() { return bloodProjectileCooldownTicks; }
    public void setBloodProjectileCooldownTicks(int ticks) { this.bloodProjectileCooldownTicks = ticks; }

    public int getBatSwarmCooldownTicks() { return batSwarmCooldownTicks; }
    public void setBatSwarmCooldownTicks(int ticks) { this.batSwarmCooldownTicks = ticks; }

    public int getMistDispersionCooldownTicks() { return mistDispersionCooldownTicks; }
    public void setMistDispersionCooldownTicks(int ticks) { this.mistDispersionCooldownTicks = ticks; }

    public static boolean checkDragullagerSpawnRules(
        EntityType<DragullagerEntity> type,
        ServerLevelAccessor level,
        EntitySpawnReason reason,
        BlockPos pos,
        RandomSource random
    ) {
        if (Monster.checkMonsterSpawnRules(type, level, reason, pos, random)) {
            return true;
        }
        return level.getLevel().dimension() == Level.OVERWORLD
            && level.getLevel().getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL
            && BloodMoonManager.isBloodMoonActive(level.getLevel())
            && level.canSeeSky(pos)
            && level.getRawBrightness(pos, 0) <= 7;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.PILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PILLAGER_DEATH;
    }

    // 1. Proyectil de Sangre (rango 16 bloques, cooldown 3.5s / 70 ticks)
    public static class ShootBloodProjectileGoal extends Goal {
        private final DragullagerEntity dragullager;
        private int attackTick = 0;

        public ShootBloodProjectileGoal(DragullagerEntity dragullager) {
            this.dragullager = dragullager;
            this.setFlags(EnumSet.of(Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.dragullager.getTarget();
            if (target == null || !target.isAlive() || this.dragullager.getBloodProjectileCooldownTicks() > 0) {
                return false;
            }
            double distSq = this.dragullager.distanceToSqr(target);
            return distSq <= 256.0 && this.dragullager.hasLineOfSight(target); // 16 bloques
        }

        @Override
        public void start() {
            this.attackTick = 0;
        }

        @Override
        public void tick() {
            LivingEntity target = this.dragullager.getTarget();
            if (target == null) return;

            this.dragullager.getLookControl().setLookAt(target, 30.0F, 30.0F);
            this.attackTick++;

            if (this.attackTick == 10 && !this.dragullager.level().isClientSide()) {
                Vec3 shootVec = target.getEyePosition().subtract(this.dragullager.getEyePosition());
                BloodProjectileEntity projectile = new BloodProjectileEntity(this.dragullager.level(), this.dragullager);
                projectile.shoot(shootVec.x, shootVec.y, shootVec.z, 1.25F, 1.0F);
                this.dragullager.level().addFreshEntity(projectile);

                this.dragullager.level().playSound(null, this.dragullager.getX(), this.dragullager.getY(), this.dragullager.getZ(), SoundEvents.PHANTOM_BITE, SoundSource.HOSTILE, 1.0F, 1.4F);
                this.dragullager.setBloodProjectileCooldownTicks(70); // 3.5 segundos
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.attackTick < 12;
        }
    }

    // 2. Enjambre de Murciélagos (< 65% HP, cooldown 18s / 360 ticks)
    public static class BatSwarmGoal extends Goal {
        private final DragullagerEntity dragullager;

        public BatSwarmGoal(DragullagerEntity dragullager) {
            this.dragullager = dragullager;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.dragullager.getTarget();
            return target != null && target.isAlive()
                && this.dragullager.getHealth() < this.dragullager.getMaxHealth() * 0.65F
                && this.dragullager.getBatSwarmCooldownTicks() <= 0;
        }

        @Override
        public void start() {
            if (this.dragullager.level() instanceof ServerLevel serverLevel) {
                this.dragullager.level().playSound(null, this.dragullager.getX(), this.dragullager.getY(), this.dragullager.getZ(), SoundEvents.BAT_TAKEOFF, SoundSource.HOSTILE, 1.2F, 0.7F);
                serverLevel.sendParticles(ModParticleTypes.CRIMSON_ASCENDING, this.dragullager.getX(), this.dragullager.getY() + 1.0, this.dragullager.getZ(), 16, 0.4, 0.4, 0.4, 0.05);

                for (int i = 0; i < 3; i++) {
                    VampireBatEntity bat = new VampireBatEntity(ModEntities.VAMPIRE_BAT, serverLevel);
                    double ox = (this.dragullager.getRandom().nextDouble() - 0.5) * 2.0;
                    double oz = (this.dragullager.getRandom().nextDouble() - 0.5) * 2.0;
                    bat.snapTo(this.dragullager.getX() + ox, this.dragullager.getY() + 1.2, this.dragullager.getZ() + oz, this.dragullager.getYRot(), 0.0F);
                    bat.setSummoner(this.dragullager);
                    bat.setTarget(this.dragullager.getTarget());
                    serverLevel.addFreshEntity(bat);
                }
            }
            this.dragullager.setBatSwarmCooldownTicks(360); // 18 segundos
        }
    }

    // 3. Dispersión en Niebla y Murciélagos (cuando un jugador está a < 3 bloques, cooldown 12s / 240 ticks)
    public static class MistDispersionGoal extends Goal {
        private final DragullagerEntity dragullager;

        public MistDispersionGoal(DragullagerEntity dragullager) {
            this.dragullager = dragullager;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.dragullager.getMistDispersionCooldownTicks() > 0) return false;
            Player nearestPlayer = this.dragullager.level().getNearestPlayer(this.dragullager, 3.0);
            return nearestPlayer != null && nearestPlayer.isAlive() && !nearestPlayer.isCreative();
        }

        @Override
        public void start() {
            Level level = this.dragullager.level();
            if (level instanceof ServerLevel serverLevel) {
                // Emisión de humo rojo y partículas ascendentes
                serverLevel.sendParticles(ModParticleTypes.CRIMSON_ASCENDING, this.dragullager.getX(), this.dragullager.getY() + 1.0, this.dragullager.getZ(), 20, 0.4, 0.5, 0.4, 0.05);
                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.dragullager.getX(), this.dragullager.getY() + 1.0, this.dragullager.getZ(), 15, 0.3, 0.3, 0.3, 0.02);
                level.playSound(null, this.dragullager.getX(), this.dragullager.getY(), this.dragullager.getZ(), SoundEvents.BAT_TAKEOFF, SoundSource.HOSTILE, 1.2F, 0.9F);

                // Invisibilidad e invulnerabilidad por 25 ticks
                this.dragullager.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 25, 0, false, false));
                this.dragullager.setInvulnerableTime(25);

                // Reposicionarse a 7-9 bloques de distancia
                Player player = level.getNearestPlayer(this.dragullager, 5.0);
                if (player != null) {
                    double angle = this.dragullager.getRandom().nextDouble() * Math.PI * 2.0;
                    double distance = 7.0 + this.dragullager.getRandom().nextDouble() * 2.0;
                    double targetX = this.dragullager.getX() + Math.cos(angle) * distance;
                    double targetZ = this.dragullager.getZ() + Math.sin(angle) * distance;

                    BlockPos targetPos = new BlockPos(Mth.floor(targetX), Mth.floor(this.dragullager.getY()), Mth.floor(targetZ));
                    // Buscar suelo sólido
                    for (int dy = 3; dy >= -3; dy--) {
                        BlockPos check = targetPos.offset(0, dy, 0);
                        BlockState state = level.getBlockState(check);
                        BlockState above = level.getBlockState(check.above());
                        if (!state.isAir() && state.isSolidRender() && above.isAir()) {
                            this.dragullager.teleportTo(check.getX() + 0.5, check.getY() + 1.0, check.getZ() + 0.5);
                            serverLevel.sendParticles(ModParticleTypes.CRIMSON_ASCENDING, this.dragullager.getX(), this.dragullager.getY() + 1.0, this.dragullager.getZ(), 10, 0.3, 0.3, 0.3, 0.02);
                            break;
                        }
                    }
                }
            }
            this.dragullager.setMistDispersionCooldownTicks(240); // 12 segundos
        }
    }
}
