package com.rpg.client.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public class PassThroughFoliageHandler {

    /**
     * Determines whether a block state is non-solid passable foliage (grass, flowers, crops, saplings, etc.).
     */
    public static boolean isPassableFoliage(BlockState state, Level level, BlockPos pos) {
        if (state.isAir()) {
            return true;
        }
        if (state.is(Blocks.COBWEB)) {
            return false;
        }
        if (state.is(BlockTags.REPLACEABLE) || state.is(BlockTags.FLOWERS)
                || state.is(BlockTags.CROPS) || state.is(BlockTags.SAPLINGS)
                || state.is(BlockTags.SWORD_INSTANTLY_MINES)) {
            return true;
        }
        return state.getCollisionShape(level, pos).isEmpty();
    }

    /**
     * Attempts to find an entity behind passable foliage when crosshair raycasting hits foliage.
     */
    public static HitResult tryPassThrough(Entity cameraEntity, HitResult originalHit, double entityRange, float partialTicks, boolean isSneaking) {
        if (isSneaking) {
            return originalHit;
        }

        if (!(originalHit instanceof BlockHitResult blockHit)) {
            return originalHit;
        }

        Level level = cameraEntity.level();
        BlockPos hitPos = blockHit.getBlockPos();
        BlockState hitState = level.getBlockState(hitPos);

        if (!isPassableFoliage(hitState, level, hitPos)) {
            return originalHit;
        }

        Vec3 eyePos = cameraEntity.getEyePosition(partialTicks);
        Vec3 viewVec = cameraEntity.getViewVector(partialTicks);
        Vec3 endVec = eyePos.add(viewVec.x * entityRange, viewVec.y * entityRange, viewVec.z * entityRange);
        AABB aabb = cameraEntity.getBoundingBox().expandTowards(viewVec.scale(entityRange)).inflate(1.0D, 1.0D, 1.0D);
        double entityRangeSqr = entityRange * entityRange;

        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                cameraEntity,
                eyePos,
                endVec,
                aabb,
                e -> EntitySelector.CAN_BE_PICKED.test(e) && e != cameraEntity && e != cameraEntity.getVehicle() && e.isAlive() && !e.isSpectator(),
                entityRangeSqr
        );

        if (entityHit == null) {
            return originalHit;
        }

        Vec3 entityHitLoc = entityHit.getLocation();
        double distToEntitySqr = eyePos.distanceToSqr(entityHitLoc);
        if (distToEntitySqr > entityRangeSqr) {
            return originalHit;
        }

        // Ensure no solid obstacles (e.g. stone wall) between eye and the entity
        BlockHitResult solidCheck = level.clip(new ClipContext(
                eyePos,
                entityHitLoc,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                cameraEntity
        ));

        if (solidCheck.getType() != HitResult.Type.MISS) {
            double distToSolidSqr = eyePos.distanceToSqr(solidCheck.getLocation());
            if (distToSolidSqr < distToEntitySqr) {
                return originalHit;
            }
        }

        return entityHit;
    }

    /**
     * Intercepts left-click attack when the crosshair is currently over passable foliage,
     * ensuring that nearby entities are attacked instead of breaking the foliage.
     */
    public static boolean onAttack(Minecraft mc) {
        if (mc.player == null || mc.level == null || mc.gameMode == null) {
            return false;
        }
        if (mc.player.isShiftKeyDown()) {
            return false;
        }

        HitResult hit = mc.hitResult;
        if (!(hit instanceof BlockHitResult blockHit)) {
            return false;
        }

        BlockPos hitPos = blockHit.getBlockPos();
        BlockState state = mc.level.getBlockState(hitPos);
        if (!isPassableFoliage(state, mc.level, hitPos)) {
            return false;
        }

        double reach = mc.player.entityInteractionRange();
        Vec3 eyePos = mc.player.getEyePosition();
        Vec3 lookVec = mc.player.getViewVector(1.0F);

        AABB searchBox = mc.player.getBoundingBox().expandTowards(lookVec.scale(reach)).inflate(1.2D, 1.2D, 1.2D);
        List<LivingEntity> candidates = mc.level.getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                e -> e != mc.player && e != mc.player.getVehicle() && e.isAlive() && !e.isSpectator()
        );

        LivingEntity bestTarget = null;
        double bestDistSqr = reach * reach;

        for (LivingEntity candidate : candidates) {
            AABB cBox = candidate.getBoundingBox().inflate(candidate.getPickRadius());
            Optional<Vec3> optHit = cBox.clip(eyePos, eyePos.add(lookVec.scale(reach)));
            double distSqr;
            if (optHit.isPresent()) {
                distSqr = eyePos.distanceToSqr(optHit.get());
            } else {
                Vec3 toCandidate = candidate.position().add(0, candidate.getBbHeight() * 0.5, 0).subtract(eyePos);
                double d = toCandidate.length();
                if (d <= reach && lookVec.dot(toCandidate.normalize()) > 0.45) {
                    distSqr = d * d;
                } else {
                    continue;
                }
            }

            if (distSqr <= bestDistSqr) {
                BlockHitResult wallCheck = mc.level.clip(new ClipContext(
                        eyePos,
                        candidate.getEyePosition(),
                        ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE,
                        mc.player
                ));
                if (wallCheck.getType() == HitResult.Type.MISS || eyePos.distanceToSqr(wallCheck.getLocation()) >= distSqr) {
                    bestDistSqr = distSqr;
                    bestTarget = candidate;
                }
            }
        }

        if (bestTarget != null) {
            mc.gameMode.attack(mc.player, bestTarget);
            mc.player.swing(InteractionHand.MAIN_HAND, mc.player.getMainHandItem().getAttackAnimation(), false);
            return true;
        }

        return false;
    }
}
