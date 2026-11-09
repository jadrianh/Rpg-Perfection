package com.rpg.entity.illager;

import com.rpg.registry.ModEffects;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

public class IceologerEntity extends SpellcasterIllager {

    public IceologerEntity(EntityType<? extends SpellcasterIllager> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 10;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new RaiderOpenDoorGoal(this));
        this.goalSelector.addGoal(2, new HoldGroundAttackGoal(this, 10.0F));
        this.goalSelector.addGoal(3, new IceChunkSpellGoal());
        this.goalSelector.addGoal(4, new ThrowFreezingPotionGoal(this));
        this.goalSelector.addGoal(5, new AvoidEntityGoal<>(this, Player.class, 5.0F, 0.75D, 1.1D));
        this.goalSelector.addGoal(5, new AvoidEntityGoal<>(this, IronGolem.class, 10.0F, 0.75D, 1.1D));
        this.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, true));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 32.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.32D)
            .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    public boolean canFreeze() {
        // El Iceologer es un maestro de las cumbres heladas y es inmune a la congelación
        return false;
    }

    @Override
    protected SoundEvent getCastingSoundEvent() {
        return ModSoundEvents.ICECHUNK_SUMMON;
    }

    @Override
    public SoundEvent getCelebrateSound() {
        return SoundEvents.EVOKER_CELEBRATE;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.EVOKER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.EVOKER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.EVOKER_DEATH;
    }

    @Override
    public void applyRaidBuffs(net.minecraft.server.level.ServerLevel level, int wave, boolean isLeader) {
        // En asaltos se mantiene como mago de control
    }

    /**
     * Hechizo: Invoca un témpano de hielo gigante (Ice Chunk) sobre el objetivo a distancia.
     */
    class IceChunkSpellGoal extends SpellcasterIllager.SpellcasterUseSpellGoal {

        IceChunkSpellGoal() {
            super();
        }

        @Override
        public boolean canUse() {
            if (!super.canUse()) {
                return false;
            }
            LivingEntity target = IceologerEntity.this.getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }
            double distSq = IceologerEntity.this.distanceToSqr(target);
            // Distancia de ataque para invocar el Ice Chunk: entre 6 y 24 bloques
            return distSq >= 36.0D && distSq <= 576.0D;
        }

        @Override
        protected int getCastingTime() {
            return 40; // 2 segundos de canalización mágica
        }

        @Override
        protected int getCastingInterval() {
            return 120; // 6 segundos de recarga
        }

        @Override
        protected void performSpellCasting() {
            LivingEntity target = IceologerEntity.this.getTarget();
            if (target != null && target.isAlive()) {
                IceChunkEntity iceChunk = new IceChunkEntity(IceologerEntity.this.level(), IceologerEntity.this, target);
                IceologerEntity.this.level().addFreshEntity(iceChunk);
            }
        }

        @Override
        protected SoundEvent getSpellPrepareSound() {
            return ModSoundEvents.ICECHUNK_SUMMON;
        }

        @Override
        protected IllagerSpell getSpell() {
            return IllagerSpell.FANGS;
        }
    }

    /**
     * Hechizo secundario: Lanza una poción arrojadiza de congelación cuando el objetivo se aproxima (3 a 10 bloques).
     */
    static class ThrowFreezingPotionGoal extends Goal {

        private final IceologerEntity iceologer;
        private int cooldown = 60;

        ThrowFreezingPotionGoal(IceologerEntity iceologer) {
            this.iceologer = iceologer;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.iceologer.getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }
            if (this.iceologer.isCastingSpell()) {
                return false;
            }
            double distSq = this.iceologer.distanceToSqr(target);
            return distSq >= 9.0D && distSq <= 100.0D && this.cooldown <= 0;
        }

        @Override
        public void start() {
            this.cooldown = 100; // 5 segundos de recarga
            LivingEntity target = this.iceologer.getTarget();
            if (target == null) {
                return;
            }

            this.iceologer.getLookControl().setLookAt(target, 30.0F, 30.0F);

            // Poción arrojadiza de congelación (Freezing + Slowness)
            ItemStack potionStack = new ItemStack(Items.SPLASH_POTION);
            potionStack.set(
                DataComponents.POTION_CONTENTS,
                new PotionContents(
                    Optional.empty(),
                    Optional.of(0x70C8FF),
                    List.of(
                        new MobEffectInstance(ModEffects.FREEZING, 100, 0),
                        new MobEffectInstance(MobEffects.SLOWNESS, 100, 1)
                    ),
                    Optional.empty()
                )
            );

            ThrownSplashPotion splashPotion = new ThrownSplashPotion(this.iceologer.level(), this.iceologer, potionStack);
            Vec3 targetPos = target.position().add(0.0D, target.getBbHeight() * 0.33D, 0.0D);
            Vec3 dir = targetPos.subtract(this.iceologer.getEyePosition());
            double horizontalDist = Math.sqrt(dir.x * dir.x + dir.z * dir.z);

            splashPotion.shoot(dir.x, dir.y + horizontalDist * 0.2D, dir.z, 0.75F, 6.0F);
            this.iceologer.level().playSound(
                null, this.iceologer.getX(), this.iceologer.getY(), this.iceologer.getZ(),
                SoundEvents.SPLASH_POTION_THROW, SoundSource.HOSTILE, 0.5F, 0.9F + this.iceologer.getRandom().nextFloat() * 0.2F
            );
            this.iceologer.level().addFreshEntity(splashPotion);
        }

        @Override
        public void tick() {
            if (this.cooldown > 0) {
                this.cooldown--;
            }
        }
    }
}
