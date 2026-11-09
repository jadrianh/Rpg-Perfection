package com.rpg.entity.illager;

import com.rpg.registry.ModEffects;
import com.rpg.registry.ModEntities;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class IceChunkEntity extends Entity implements TraceableEntity {

    public static final EntityDataAccessor<Boolean> DATA_SHAKING = SynchedEntityData.defineId(
        IceChunkEntity.class, EntityDataSerializers.BOOLEAN
    );
    public static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(
        IceChunkEntity.class, EntityDataSerializers.INT
    );

    public static final int PHASE_HOVER = 0;
    public static final int PHASE_PAUSED = 1;
    public static final int PHASE_FALLING = 2;

    private LivingEntity owner;
    private LivingEntity target;
    private int targetId = -1;
    private int ageTicks = 0;

    public IceChunkEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    public IceChunkEntity(Level level, LivingEntity owner, LivingEntity target) {
        this(ModEntities.ICE_CHUNK, level);
        this.owner = owner;
        this.target = target;
        if (target != null) {
            this.targetId = target.getId();
            this.setPos(target.getX(), target.getEyeY() + 3.5D, target.getZ());
        } else {
            this.setPos(owner.getX(), owner.getEyeY() + 3.5D, owner.getZ());
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_SHAKING, false);
        builder.define(DATA_PHASE, PHASE_HOVER);
    }

    public boolean isShaking() {
        return this.entityData.get(DATA_SHAKING);
    }

    public int getPhase() {
        return this.entityData.get(DATA_PHASE);
    }

    @Nullable
    @Override
    public LivingEntity getOwner() {
        return this.owner;
    }

    public void setOwner(@Nullable LivingEntity owner) {
        this.owner = owner;
    }

    @Override
    public void tick() {
        super.tick();
        this.ageTicks++;

        if (!this.level().isClientSide()) {
            if (this.target == null && this.targetId != -1) {
                Entity entity = this.level().getEntity(this.targetId);
                if (entity instanceof LivingEntity living && living.isAlive()) {
                    this.target = living;
                }
            }

            // Fase 0: Suspensión y seguimiento por encima del objetivo (ticks 0 a 28)
            if (this.ageTicks < 28) {
                this.entityData.set(DATA_PHASE, PHASE_HOVER);
                this.entityData.set(DATA_SHAKING, true);
                if (this.target != null && this.target.isAlive()) {
                    double targetX = this.target.getX();
                    double targetY = this.target.getEyeY() + 3.2D;
                    double targetZ = this.target.getZ();

                    // Movimiento suave hacia arriba de la cabeza del objetivo
                    Vec3 currentPos = this.position();
                    double dx = (targetX - currentPos.x) * 0.2D;
                    double dy = (targetY - currentPos.y) * 0.2D;
                    double dz = (targetZ - currentPos.z) * 0.2D;
                    this.setPos(currentPos.x + dx, currentPos.y + dy, currentPos.z + dz);
                }

                if (this.ageTicks == 1) {
                    this.level().playSound(
                        null, this.getX(), this.getY(), this.getZ(),
                        ModSoundEvents.ICECHUNK_SUMMON, SoundSource.HOSTILE, 1.0F, 1.0F
                    );
                }

                if (this.random.nextFloat() < 0.3F && this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(
                        ParticleTypes.SNOWFLAKE,
                        this.getX() + (this.random.nextDouble() - 0.5D) * 1.5D,
                        this.getY() - 0.2D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 1.5D,
                        3, 0.1D, 0.1D, 0.1D, 0.02D
                    );
                }
            }
            // Fase 1: Pausa en el aire (ticks 28 a 38, aprox 0.5s / 10 ticks)
            else if (this.ageTicks < 38) {
                this.entityData.set(DATA_PHASE, PHASE_PAUSED);
                this.entityData.set(DATA_SHAKING, true);
                // Se detiene completamente en seco en las coordenadas actuales
                this.setDeltaMovement(Vec3.ZERO);
            }
            // Fase 2: Caída en picada e impacto (ticks 38+)
            else {
                this.entityData.set(DATA_PHASE, PHASE_FALLING);
                this.entityData.set(DATA_SHAKING, false);
                this.noPhysics = false;

                // Desciende a alta velocidad
                this.setDeltaMovement(0.0D, -1.35D, 0.0D);
                this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());

                // Detecta impacto con el suelo o colisión vertical
                if (this.onGround() || this.verticalCollision || this.ageTicks > 55) {
                    this.impact();
                    return;
                }
            }
        }
    }

    private void impact() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        // Sonido de rotura de hielo e impacto sísmico
        serverLevel.playSound(
            null, this.getX(), this.getY(), this.getZ(),
            ModSoundEvents.ICECHUNK_HIT, SoundSource.HOSTILE, 1.3F, 0.9F + this.random.nextFloat() * 0.2F
        );

        // Partículas de rotura de bloque de hielo compacto
        serverLevel.levelEvent(2001, this.blockPosition(), Block.getId(Blocks.PACKED_ICE.defaultBlockState()));
        serverLevel.sendParticles(
            ParticleTypes.SNOWFLAKE,
            this.getX(), this.getY() + 0.3D, this.getZ(),
            30, 1.2D, 0.4D, 1.2D, 0.15D
        );
        serverLevel.sendParticles(
            new ItemParticleOption(ParticleTypes.ITEM, Items.ICE),
            this.getX(), this.getY() + 0.3D, this.getZ(),
            20, 1.0D, 0.3D, 1.0D, 0.12D
        );

        // Área de impacto de 3.5 bloques de radio
        AABB hitBox = this.getBoundingBox().inflate(3.5D, 1.5D, 3.5D);
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, hitBox);

        for (LivingEntity entity : targets) {
            if (entity == this.owner || entity instanceof AbstractIllager) {
                continue;
            }

            // Daño mágico y aturdimiento por congelación
            entity.hurtServer(serverLevel, this.damageSources().magic(), 10.0F);
            entity.addEffect(new MobEffectInstance(ModEffects.FREEZING, 100, 0)); // 5s congelado / aturdido
            entity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 3)); // Lentitud IV
            entity.setTicksFrozen(200);
        }

        this.discard();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource damageSource, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.ageTicks = input.getIntOr("AgeTicks", 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("AgeTicks", this.ageTicks);
    }
}
