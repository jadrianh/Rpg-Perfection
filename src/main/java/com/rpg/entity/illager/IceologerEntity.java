package com.rpg.entity.illager;

import com.rpg.registry.ModEffects;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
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

import java.util.List;
import java.util.Optional;

public class IceologerEntity extends SpellcasterIllager implements RangedAttackMob {

    public IceologerEntity(EntityType<? extends SpellcasterIllager> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 10;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SpellcasterCastingSpellGoal());
        this.goalSelector.addGoal(2, new RaiderOpenDoorGoal(this));
        this.goalSelector.addGoal(3, new HoldGroundAttackGoal(this, 10.0F));
        this.goalSelector.addGoal(4, new IceChunkSpellGoal());
        // Comportamiento de ataque a distancia estilo Bruja (Witch): arroja pociones splash con proyectil físico
        this.goalSelector.addGoal(5, new RangedAttackGoal(this, 0.7D, 65, 12.0F));
        this.goalSelector.addGoal(6, new AvoidEntityGoal<>(this, Player.class, 4.5F, 0.75D, 1.1D));
        this.goalSelector.addGoal(6, new AvoidEntityGoal<>(this, IronGolem.class, 10.0F, 0.75D, 1.1D));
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
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        if (this.isCastingSpell()) {
            return;
        }

        // Simula la mecánica de lanzamiento de poción física de la Bruja (Witch):
        // Se calcula la trayectoria física, se crea la poción arrojadiza con parábola y se lanza hacia el jugador.
        // El efecto FREEZING se aplicará únicamente cuando la poción salpique e impacte.
        Vec3 delta = target.getDeltaMovement();
        double dx = target.getX() + delta.x - this.getX();
        double dy = target.getEyeY() - 1.1D - this.getY();
        double dz = target.getZ() + delta.z - this.getZ();
        double horizontalDist = Math.sqrt(dx * dx + dz * dz);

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

        ThrownSplashPotion splashPotion = new ThrownSplashPotion(this.level(), this, potionStack);
        splashPotion.shoot(dx, dy + horizontalDist * 0.2D, dz, horizontalDist <= 3.0D ? 0.5F : 0.75F, 8.0F);

        this.level().playSound(
            null, this.getX(), this.getY(), this.getZ(),
            SoundEvents.WITCH_THROW, this.getSoundSource(), 1.0F, 0.8F + this.getRandom().nextFloat() * 0.4F
        );
        this.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT);
        this.level().addFreshEntity(splashPotion);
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
    protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        if (!recentlyHit) {
            return;
        }
        int emeralds = 6 + this.random.nextInt(25); // 6 ~ 30 esmeraldas
        this.spawnAtLocation(level, new ItemStack(Items.EMERALD, emeralds));
    }

    @Override
    public void applyRaidBuffs(net.minecraft.server.level.ServerLevel level, int wave, boolean isLeader) {
        // En asaltos se mantiene como mago de control
    }

    /**
     * Hechizo: Invoca un témpano de hielo gigante (Ice Chunk) sobre el objetivo a distancia (6 a 24 bloques).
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
            // Distancia de invocación del Ice Chunk: entre 6 y 24 bloques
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
}
