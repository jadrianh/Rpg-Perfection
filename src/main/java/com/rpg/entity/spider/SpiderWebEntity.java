package com.rpg.entity.spider;

import com.rpg.registry.ModEffects;
import com.rpg.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class SpiderWebEntity extends Entity {
    private static final EntityDataAccessor<Integer> DATA_OWNER_ID =
        SynchedEntityData.defineId(SpiderWebEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_DYING =
        SynchedEntityData.defineId(SpiderWebEntity.class, EntityDataSerializers.BOOLEAN);

    public static final int MAX_LIFETIME = 100; // 5 seconds duration
    public static final float BASE_HEALTH = 4.0F; // 4 punches with bare hands, 1 hit with sword

    public final AnimationState webDieAnimationState = new AnimationState();
    private boolean isDieAnimationRunning = false;
    private int lifeTicks = 0;
    private float webHealth = BASE_HEALTH;

    public SpiderWebEntity(EntityType<? extends SpiderWebEntity> entityType, Level level) {
        super(entityType, level);
    }

    public SpiderWebEntity(Level level, double x, double y, double z) {
        this(ModEntities.SPIDER_WEB, level);
        this.setPos(x, y, z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_OWNER_ID, -1);
        builder.define(DATA_DYING, false);
    }

    public void setOwner(Entity owner) {
        if (owner != null) {
            this.entityData.set(DATA_OWNER_ID, owner.getId());
        }
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        // Creative mode instantly destroys the web
        if (source.isCreativePlayer()) {
            this.destroyWeb(level, source, true);
            return true;
        }

        // Fire damage burns silk web instantly
        if (source.is(DamageTypeTags.IS_FIRE)) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8F, 1.2F);
            level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.4, this.getZ(), 8, 0.2, 0.2, 0.2, 0.02);
            this.destroyWeb(level, source, false);
            return true;
        }

        Entity attacker = source.getEntity();
        float damageDealt = 1.0F;

        if (attacker instanceof LivingEntity living) {
            ItemStack weapon = living.getMainHandItem();
            if (weapon.is(ItemTags.SWORDS) || weapon.is(Items.SHEARS)) {
                // Swords and shears cut through webs instantly (Vanilla cobweb mechanic)
                damageDealt = this.webHealth;
            } else if (weapon.is(ItemTags.AXES)) {
                // Axes chop through webs in 2 hits
                damageDealt = 2.0F;
            } else {
                // Bare hands and other tools take multiple hits (4 hits total)
                damageDealt = 1.0F;
            }
        }

        this.webHealth -= damageDealt;

        if (this.webHealth <= 0.0F) {
            this.destroyWeb(level, source, true);
        } else {
            // Web took damage but was not yet severed: play stretch/cut sound and small particles
            level.playSound(
                null,
                this.getX(),
                this.getY(),
                this.getZ(),
                SoundEvents.WOOL_HIT,
                SoundSource.BLOCKS,
                0.9F,
                0.8F + (this.random.nextFloat() * 0.4F)
            );
            level.sendParticles(
                ParticleTypes.POOF,
                this.getX(),
                this.getY() + 0.4,
                this.getZ(),
                3,
                0.2,
                0.15,
                0.2,
                0.02
            );
        }

        return true;
    }

    private void destroyWeb(ServerLevel level, DamageSource source, boolean playBreakSound) {
        if (playBreakSound) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.4, this.getZ(), 10, 0.3, 0.2, 0.3, 0.05);
        }

        // If a living entity broke the web, free them immediately from Webbed
        if (source != null && source.getEntity() instanceof LivingEntity living) {
            living.removeEffect(ModEffects.WEBBED);
        }

        this.discard();
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            if (this.entityData.get(DATA_DYING) && !this.isDieAnimationRunning) {
                this.webDieAnimationState.start(this.tickCount);
                this.isDieAnimationRunning = true;
            }
            return;
        }

        // Server logic
        if (this.isOnFire() || this.isInLava()) {
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8F, 1.2F);
                serverLevel.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.4, this.getZ(), 6, 0.2, 0.2, 0.2, 0.02);
            }
            this.discard();
            return;
        }

        this.lifeTicks++;

        // Start dying shrink animation in the last 60 ticks (3 seconds)
        if (this.lifeTicks >= MAX_LIFETIME - 60 && !this.entityData.get(DATA_DYING)) {
            this.entityData.set(DATA_DYING, true);
        }

        // Trap non-spider entities in range
        AABB trapBox = this.getBoundingBox().inflate(0.1);
        List<LivingEntity> entities = this.level().getEntitiesOfClass(
            LivingEntity.class,
            trapBox,
            e -> e.isAlive() && !(e instanceof Spider)
        );

        for (LivingEntity target : entities) {
            target.addEffect(new MobEffectInstance(ModEffects.WEBBED, 60, 0, false, false, true));
            target.setDeltaMovement(target.getDeltaMovement().multiply(0.2, 0.5, 0.2));

            // Alert nearby spiders to attack the trapped victim
            List<Spider> nearbySpiders = this.level().getEntitiesOfClass(
                Spider.class,
                this.getBoundingBox().inflate(16.0),
                spider -> spider.isAlive() && spider.getTarget() == null
            );
            for (Spider spider : nearbySpiders) {
                spider.setTarget(target);
            }
        }

        if (this.lifeTicks >= MAX_LIFETIME) {
            this.discard();
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.lifeTicks = input.getIntOr("LifeTicks", 0);
        this.webHealth = input.getFloatOr("WebHealth", BASE_HEALTH);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("LifeTicks", this.lifeTicks);
        output.putFloat("WebHealth", this.webHealth);
    }
}
