package com.rpg.entity.goblin;

import com.rpg.registry.ModEntities;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Bloque de dinamita lanzado por el bomber goblin. Explota al impacto con daño
 * en área, pero con un cráter muy pequeño (misma idea que el peñasco del sand golem).
 */
public class DynamiteProjectileEntity extends ThrowableProjectile implements ItemSupplier {

    private static final float BLAST_RADIUS = 2.6F;
    private static final float BLOCK_RADIUS = 1.35F;

    public DynamiteProjectileEntity(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public DynamiteProjectileEntity(Level level, LivingEntity shooter) {
        super(ModEntities.DYNAMITE_PROJECTILE, shooter.getX(), shooter.getEyeY() - 0.2D,
            shooter.getZ(), level);
        this.setOwner(shooter);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04D;
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(Blocks.TNT);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            this.level().addParticle(
                ParticleTypes.SMOKE,
                this.getX() + (this.random.nextDouble() - 0.5D) * 0.25D,
                this.getY() + 0.2D,
                this.getZ() + (this.random.nextDouble() - 0.5D) * 0.25D,
                0.0D, 0.02D, 0.0D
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
        if (this.level().isClientSide() || !(this.level() instanceof ServerLevel server)) {
            return;
        }

        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();

        server.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 2, 0.2D, 0.2D, 0.2D, 0.0D);
        server.sendParticles(
            new BlockParticleOption(ParticleTypes.BLOCK, Blocks.TNT.defaultBlockState()),
            x, y, z, 24, 0.6D, 0.6D, 0.6D, 0.12D
        );
        this.level().playSound(
            null, x, y, z, SoundEvents.GENERIC_EXPLODE.value(),
            SoundSource.HOSTILE, 1.0F, 1.1F
        );

        Entity owner = this.getOwner();

        // La explosión vanilla solo se usa para el cráter: si también dañara entidades,
        // el jugador recibiría dos veces el impacto (vanilla + nuestro daño en área).
        server.explode(
            this,
            this.damageSources().explosion(this, owner instanceof LivingEntity l ? l : null),
            new ExplosionDamageCalculator() {
                @Override
                public boolean shouldDamageEntity(net.minecraft.world.level.Explosion explosion,
                                                  net.minecraft.world.entity.Entity entity) {
                    return false;
                }

                @Override
                public float getKnockbackMultiplier(net.minecraft.world.entity.Entity entity) {
                    return 0.0F;
                }
            },
            x, y, z, BLOCK_RADIUS, false, Level.ExplosionInteraction.BLOCK
        );


        AABB area = new AABB(
            x - BLAST_RADIUS, y - BLAST_RADIUS, z - BLAST_RADIUS,
            x + BLAST_RADIUS, y + BLAST_RADIUS, z + BLAST_RADIUS
        );
        List<LivingEntity> victims = server.getEntitiesOfClass(
            LivingEntity.class, area,
            e -> e.isAlive() && e != owner && !(e instanceof AbstractGoblinEntity)
        );

        for (LivingEntity victim : victims) {
            double distance = Math.sqrt(victim.distanceToSqr(x, y, z));
            if (distance > BLAST_RADIUS) {
                continue;
            }
            float damage = (float) (8.0D * (1.0D - distance / BLAST_RADIUS));
            if (damage > 0.0F) {
                victim.hurtServer(
                    server,
                    this.damageSources().explosion(this, owner instanceof LivingEntity l ? l : null),
                    damage
                );

                Vec3 pushDir = victim.position().subtract(this.position());
                double dist = pushDir.length();
                if (dist > 0.001) {
                    pushDir = pushDir.normalize().scale(0.6D);
                } else {
                    pushDir = new Vec3(0.0D, -0.3D, 0.0D);
                }
                victim.setDeltaMovement(
                    victim.getDeltaMovement().add(pushDir.x, -0.3D, pushDir.z)
                );
            }
        }

        this.discard();
    }
}
