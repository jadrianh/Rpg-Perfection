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
    public static final EntityDataAccessor<Integer> DATA_TARGET_ID = SynchedEntityData.defineId(
        IceChunkEntity.class, EntityDataSerializers.INT
    );

    public static final int PHASE_TRAVELING = 0;
    public static final int PHASE_PAUSED = 1;
    public static final int PHASE_FALLING = 2;

    private LivingEntity owner;
    private LivingEntity target;
    private int travelTicks = 0;
    private int pauseTicks = 0;
    private int fallTicks = 0;

    public IceChunkEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    public IceChunkEntity(Level level, LivingEntity owner, LivingEntity target) {
        this(ModEntities.ICE_CHUNK, level);
        this.owner = owner;
        this.target = target;

        // Spawnea directamente arriba de la cabeza del Iceologer
        if (owner != null) {
            this.setPos(owner.getX(), owner.getEyeY() + 2.2D, owner.getZ());
        } else if (target != null) {
            this.setPos(target.getX(), target.getEyeY() + 3.2D, target.getZ());
        }

        if (target != null) {
            this.entityData.set(DATA_TARGET_ID, target.getId());
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_SHAKING, false);
        builder.define(DATA_PHASE, PHASE_TRAVELING);
        builder.define(DATA_TARGET_ID, -1);
    }

    public boolean isShaking() {
        return this.entityData.get(DATA_SHAKING);
    }

    public int getPhase() {
        return this.entityData.get(DATA_PHASE);
    }

    public int getTargetId() {
        return this.entityData.get(DATA_TARGET_ID);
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

        // En el primer tick reproduce el sonido de invocación
        if (this.tickCount == 1 && !this.level().isClientSide()) {
            this.level().playSound(
                null, this.getX(), this.getY(), this.getZ(),
                ModSoundEvents.ICECHUNK_SUMMON, SoundSource.HOSTILE, 1.3F, 1.0F
            );
        }

        // Búsqueda del objetivo si aún no está en caché
        if (this.target == null) {
            int tId = this.getTargetId();
            if (tId != -1) {
                Entity e = this.level().getEntity(tId);
                if (e instanceof LivingEntity living && living.isAlive()) {
                    this.target = living;
                }
            }
        }

        int phase = this.getPhase();

        // --- LÓGICA DEL CLIENTE ---
        if (this.level().isClientSide()) {
            if (phase == PHASE_TRAVELING) {
                if (this.target != null && this.target.isAlive()) {
                    Vec3 targetHead = new Vec3(this.target.getX(), this.target.getEyeY() + 3.2D, this.target.getZ());
                    Vec3 dir = targetHead.subtract(this.position());
                    double dist = dir.length();
                    if (dist > 0.1D) {
                        Vec3 move = dir.normalize().scale(Math.min(dist, 0.65D));
                        this.setPos(this.getX() + move.x, this.getY() + move.y, this.getZ() + move.z);
                    }
                }
                // Estela de copos de nieve durante el viaje
                if (this.random.nextFloat() < 0.45F) {
                    this.level().addParticle(
                        ParticleTypes.SNOWFLAKE,
                        this.getX() + (this.random.nextDouble() - 0.5D) * 1.4D,
                        this.getY() + 0.2D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 1.4D,
                        0.0D, -0.02D, 0.0D
                    );
                }
            } else if (phase == PHASE_PAUSED) {
                if (this.target != null && this.target.isAlive()) {
                    this.setPos(this.target.getX(), this.target.getEyeY() + 3.2D, this.target.getZ());
                }
                // Nieve cayendo sobre la cabeza del objetivo advirtiendo el slam
                if (this.random.nextFloat() < 0.5F) {
                    this.level().addParticle(
                        ParticleTypes.SNOWFLAKE,
                        this.getX() + (this.random.nextDouble() - 0.5D) * 1.2D,
                        this.getY() - 0.1D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 1.2D,
                        0.0D, -0.08D, 0.0D
                    );
                }
            } else if (phase == PHASE_FALLING) {
                this.setPos(this.getX(), this.getY() - 1.45D, this.getZ());
            }
            return;
        }

        // --- LÓGICA DEL SERVIDOR ---

        // Fase 0: Viaje y rastreo desde arriba del Iceologer hacia arriba del jugador
        if (phase == PHASE_TRAVELING) {
            this.travelTicks++;
            this.entityData.set(DATA_SHAKING, false);

            if (this.target != null && this.target.isAlive()) {
                Vec3 targetHead = new Vec3(this.target.getX(), this.target.getEyeY() + 3.2D, this.target.getZ());
                Vec3 dir = targetHead.subtract(this.position());
                double dist = dir.length();
                double horizDist = Math.sqrt(dir.x * dir.x + dir.z * dir.z);

                if (dist > 0.1D) {
                    Vec3 move = dir.normalize().scale(Math.min(dist, 0.65D));
                    this.setDeltaMovement(move);
                    this.setPos(this.getX() + move.x, this.getY() + move.y, this.getZ() + move.z);
                }

                // Partículas del rastro del témpano
                if (this.random.nextFloat() < 0.35F && this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(
                        ParticleTypes.SNOWFLAKE,
                        this.getX(), this.getY() + 0.3D, this.getZ(),
                        3, 0.4D, 0.3D, 0.4D, 0.01D
                    );
                }

                // Si ha llegado encima de la cabeza del jugador o tras tiempo límite de vuelo
                if ((horizDist <= 0.85D && Math.abs(dir.y) <= 1.5D) || this.travelTicks >= 45) {
                    this.entityData.set(DATA_PHASE, PHASE_PAUSED);
                    this.pauseTicks = 0;
                }
            } else {
                // Si el objetivo desapareció o murió, pasa a caer donde esté
                this.entityData.set(DATA_PHASE, PHASE_FALLING);
            }
        }
        // Fase 1: Pausa en seco sobre la cabeza del objetivo (10 ticks / 0.5s de advertencia sísmica)
        else if (phase == PHASE_PAUSED) {
            this.pauseTicks++;
            this.entityData.set(DATA_SHAKING, true);

            if (this.target != null && this.target.isAlive()) {
                // Sigue la cabeza del objetivo sutilmente si este se mueve
                double tx = this.target.getX();
                double ty = this.target.getEyeY() + 3.2D;
                double tz = this.target.getZ();
                Vec3 currentPos = this.position();
                this.setPos(
                    currentPos.x + (tx - currentPos.x) * 0.3D,
                    ty,
                    currentPos.z + (tz - currentPos.z) * 0.3D
                );
            }

            // Tras 10 ticks (0.5s) de pausa y temblor, se precipita al slam
            if (this.pauseTicks >= 10) {
                this.entityData.set(DATA_PHASE, PHASE_FALLING);
                this.fallTicks = 0;
            }
        }
        // Fase 2: Caída vertical en picada e impacto sísmico (Slam)
        else if (phase == PHASE_FALLING) {
            this.fallTicks++;
            this.entityData.set(DATA_SHAKING, false);
            this.noPhysics = false;

            this.setDeltaMovement(0.0D, -1.45D, 0.0D);
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());

            double groundTargetY = this.target != null ? this.target.getY() : this.getY();

            // Detecta impacto con suelo, bloque o transcurridos 15 ticks de caída
            if (this.onGround() || this.verticalCollision || this.getY() <= groundTargetY + 0.3D || this.fallTicks >= 20) {
                this.impact();
            }
        }
    }

    private void impact() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        // SFX de impacto masivo de hielo de Minecraft Dungeons
        serverLevel.playSound(
            null, this.getX(), this.getY(), this.getZ(),
            ModSoundEvents.ICECHUNK_HIT, SoundSource.HOSTILE, 1.4F, 0.9F + this.random.nextFloat() * 0.2F
        );

        // Partículas de rotura de bloque de hielo compacto y escarcha sísmica
        serverLevel.levelEvent(2001, this.blockPosition(), Block.getId(Blocks.PACKED_ICE.defaultBlockState()));
        serverLevel.sendParticles(
            ParticleTypes.SNOWFLAKE,
            this.getX(), this.getY() + 0.3D, this.getZ(),
            35, 1.2D, 0.4D, 1.2D, 0.15D
        );
        serverLevel.sendParticles(
            new ItemParticleOption(ParticleTypes.ITEM, Items.ICE),
            this.getX(), this.getY() + 0.3D, this.getZ(),
            25, 1.0D, 0.3D, 1.0D, 0.12D
        );

        // Área de impacto sísmico de 3.5 bloques de radio
        AABB hitBox = this.getBoundingBox().inflate(3.5D, 1.5D, 3.5D);
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, hitBox);

        for (LivingEntity entity : targets) {
            if (entity == this.owner || entity instanceof AbstractIllager) {
                continue;
            }

            // Daño en área, congelación nativa vanilla y lentitud de aturdimiento
            entity.hurtServer(serverLevel, this.damageSources().magic(), 10.0F);
            entity.setTicksFrozen(260); // Congelación profunda vanilla (corazones de hielo azul y pantalla escarchada)
            entity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 3)); // Lentitud IV (aturdimiento de 5s)
            entity.addEffect(new MobEffectInstance(ModEffects.FREEZING, 100, 0)); // Efecto visual pulido con icono
        }

        this.discard();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource damageSource, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.travelTicks = input.getIntOr("TravelTicks", 0);
        this.pauseTicks = input.getIntOr("PauseTicks", 0);
        this.fallTicks = input.getIntOr("FallTicks", 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("TravelTicks", this.travelTicks);
        output.putInt("PauseTicks", this.pauseTicks);
        output.putInt("FallTicks", this.fallTicks);
    }
}
