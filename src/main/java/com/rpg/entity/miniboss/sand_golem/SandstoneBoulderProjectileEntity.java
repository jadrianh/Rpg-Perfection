package com.rpg.entity.miniboss.sand_golem;

import com.rpg.registry.ModEntities;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class SandstoneBoulderProjectileEntity extends ThrowableProjectile implements ItemSupplier {

    public SandstoneBoulderProjectileEntity(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public SandstoneBoulderProjectileEntity(Level level, LivingEntity shooter) {
        super(ModEntities.SANDSTONE_BOULDER, shooter.getX(), shooter.getEyeY() - 0.2, shooter.getZ(), level);
        this.setOwner(shooter);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04; // Trayectoria física parabólica de roca pesada
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(Blocks.CHISELED_SANDSTONE);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            for (int i = 0; i < 3; i++) {
                this.level().addParticle(
                    new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SANDSTONE.defaultBlockState()),
                    this.getX() + (this.random.nextDouble() - 0.5) * 0.4,
                    this.getY() + 0.2 + (this.random.nextDouble() - 0.5) * 0.4,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.4,
                    0.0, 0.0, 0.0
                );
            }
            this.level().addParticle(
                new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
                this.getX() + (this.random.nextDouble() - 0.5) * 0.3,
                this.getY() + 0.2,
                this.getZ() + (this.random.nextDouble() - 0.5) * 0.3,
                0.0, -0.05, 0.0
            );
        }

        if (!this.level().isClientSide() && this.tickCount > 200) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        super.onHitEntity(entityHitResult);
        this.explode();
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
        this.explode();
    }

    private void explode() {
        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            // Efectos audiovisuales de detonación e impacto
            serverLevel.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 2, 0.2, 0.2, 0.2, 0.0);
            serverLevel.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SANDSTONE.defaultBlockState()),
                this.getX(), this.getY() + 0.2, this.getZ(),
                35, 0.8, 0.6, 0.8, 0.15
            );
            serverLevel.sendParticles(
                new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
                this.getX(), this.getY() + 0.2, this.getZ(),
                30, 0.7, 0.7, 0.7, 0.1
            );

            this.level().playSound(
                null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.0F, 1.2F
            );
            this.level().playSound(
                null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 1.2F, 0.8F
            );

            // Daño en área (radio de 2.5 bloques) y derribo de pilares
            AABB area = new AABB(
                this.getX() - 2.5, this.getY() - 2.5, this.getZ() - 2.5,
                this.getX() + 2.5, this.getY() + 2.5, this.getZ() + 2.5
            );

            Entity owner = this.getOwner();
            List<LivingEntity> victims = serverLevel.getEntitiesOfClass(
                LivingEntity.class, area,
                e -> e.isAlive() && e != owner && !(e instanceof SandGolemEntity)
            );

            for (LivingEntity victim : victims) {
                victim.hurtServer(
                    serverLevel,
                    this.damageSources().mobProjectile(this, owner instanceof LivingEntity l ? l : null),
                    9.0F
                );

                // Empuje expansivo y derribo hacia abajo para bajar jugadores de pilares
                Vec3 pushDir = victim.position().subtract(this.position());
                double dist = pushDir.length();
                if (dist > 0.001) {
                    pushDir = pushDir.normalize().scale(0.8);
                } else {
                    pushDir = new Vec3(0, -0.4, 0);
                }
                victim.setDeltaMovement(victim.getDeltaMovement().add(pushDir.x, -0.4, pushDir.z));
            }

            this.discard();
        }
    }
}
