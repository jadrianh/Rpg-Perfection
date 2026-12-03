package com.rpg.entity.wanderingeye;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class WanderingEyeEntity extends Monster {

    public final AnimationState flyAnimationState = new AnimationState();

    public WanderingEyeEntity(EntityType<? extends WanderingEyeEntity> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 5;
        this.setNoGravity(true);
        this.moveControl = new FlyingMoveControl<>(this, 10, true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 24.0D)
            .add(Attributes.ATTACK_DAMAGE, 3.0D)
            .add(Attributes.FOLLOW_RANGE, 48.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.6D)
            .add(Attributes.FLYING_SPEED, 0.6D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new WanderingEyeFlyGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(
            this,
            Player.class,
            10,
            false,
            false,
            (player, level) -> this.canSeeThroughGlass(player)
        ));
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        return navigation;
    }

    @Override
    public void tick() {
        super.tick();
        this.flyAnimationState.startIfStopped(this.tickCount);
        if (!this.level().isClientSide()) {
            this.tryBreakNearbyGlass();
        }
    }

    private boolean isGlassPane(BlockState state) {
        Block b = state.getBlock();
        if (b == Blocks.GLASS_PANE) return true;
        if (b == Blocks.IRON_BARS) return false;
        for (DyeColor color : DyeColor.values()) {
            if (b == Blocks.STAINED_GLASS_PANE.pick(color)) return true;
        }
        return false;
    }

    private boolean canSeeThroughGlass(LivingEntity target) {
        Vec3 start = this.getEyePosition();
        Vec3 end = target.getEyePosition();
        Vec3 direction = end.subtract(start);
        double distance = direction.length();
        if (distance < 1.0E-6D) {
            return true;
        }
        direction = direction.scale(1.0D / distance);

        int maxSteps = (int) Math.ceil(distance * 2.0D) + 8;
        for (int step = 0; step < maxSteps; step++) {
            BlockHitResult hit = this.level().clip(new ClipContext(
                start,
                end,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                this
            ));
            if (hit.getType() == HitResult.Type.MISS) {
                return true;
            }

            BlockState state = this.level().getBlockState(hit.getBlockPos());
            if (!this.isTransparentGlass(state)) {
                return false;
            }

            start = advancePastBlock(hit.getLocation(), hit.getBlockPos(), direction);
            if (start.distanceToSqr(end) < 1.0E-6D) {
                return true;
            }
        }
        return false;
    }

    private boolean isTransparentGlass(BlockState state) {
        Block block = state.getBlock();
        if (block == Blocks.GLASS || this.isGlassPane(state)) {
            return true;
        }
        for (DyeColor color : DyeColor.values()) {
            if (block == Blocks.STAINED_GLASS.pick(color)) {
                return true;
            }
        }
        return false;
    }

    private static Vec3 advancePastBlock(Vec3 hit, BlockPos pos, Vec3 direction) {
        double distanceToBoundary = Double.POSITIVE_INFINITY;
        if (direction.x > 1.0E-7D) {
            distanceToBoundary = Math.min(distanceToBoundary, (pos.getX() + 1.0D - hit.x) / direction.x);
        } else if (direction.x < -1.0E-7D) {
            distanceToBoundary = Math.min(distanceToBoundary, (pos.getX() - hit.x) / direction.x);
        }
        if (direction.y > 1.0E-7D) {
            distanceToBoundary = Math.min(distanceToBoundary, (pos.getY() + 1.0D - hit.y) / direction.y);
        } else if (direction.y < -1.0E-7D) {
            distanceToBoundary = Math.min(distanceToBoundary, (pos.getY() - hit.y) / direction.y);
        }
        if (direction.z > 1.0E-7D) {
            distanceToBoundary = Math.min(distanceToBoundary, (pos.getZ() + 1.0D - hit.z) / direction.z);
        } else if (direction.z < -1.0E-7D) {
            distanceToBoundary = Math.min(distanceToBoundary, (pos.getZ() - hit.z) / direction.z);
        }

        if (!Double.isFinite(distanceToBoundary) || distanceToBoundary < 0.0D) {
            return hit.add(direction.scale(1.0E-3D));
        }
        return hit.add(direction.scale(distanceToBoundary + 1.0E-3D));
    }

    private void tryBreakNearbyGlass() {
        if (this.getTarget() == null) return;
        if (this.level() instanceof ServerLevel serverLevel && !Boolean.TRUE.equals(serverLevel.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING))) {
            return;
        }
        Level level = this.level();
        AABB box = this.getBoundingBox().inflate(1.0D);
        BlockPos center = null;
        for (BlockPos p : BlockPos.betweenClosed(
                BlockPos.containing(box.minX, box.minY, box.minZ),
                BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
            if (isGlassPane(level.getBlockState(p))) {
                center = p.immutable();
                break;
            }
        }
        if (center == null) return;

        BlockPos from = center.offset(-2, -2, -2);
        BlockPos to = center.offset(1, 1, 1);
        for (BlockPos p : BlockPos.betweenClosed(from, to)) {
            BlockState st = level.getBlockState(p);
            if (isGlassPane(st)) {
                level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                level.levelEvent(2001, p, Block.getId(st));
            }
        }
        level.playSound(null, center, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(GameEvent.BLOCK_DESTROY, center, GameEvent.Context.of(this, null));
    }

    public static boolean checkWanderingEyeSpawnRules(EntityType<WanderingEyeEntity> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        long timeInDay = level.getLevel().getOverworldClockTime() % 24000L;
        if (timeInDay < 13000L || timeInDay > 23000L) return false;
        if (!level.canSeeSky(pos)) return false;
        if (pos.getY() < level.getLevel().getSeaLevel()) return false;
        return Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    public static class WanderingEyeFlyGoal extends Goal {
        private final WanderingEyeEntity eye;
        private int attackCooldown;
        private Vec3 idleTarget;
        private Vec3 lastNavigationTarget;
        private int idleCooldown;
        private int navigationCooldown;
        private int sightCheckCooldown;
        private int unseenTicks;
        private LivingEntity sightTarget;

        public WanderingEyeFlyGoal(WanderingEyeEntity eye) {
            this.eye = eye;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = this.eye.getTarget();
            if (target != null && target.isAlive()) {
                if (this.sightTarget != target) {
                    this.sightTarget = target;
                    this.sightCheckCooldown = 0;
                    this.unseenTicks = 0;
                }
                this.idleTarget = null;
                this.chaseTarget(target);
            } else {
                this.sightTarget = null;
                this.sightCheckCooldown = 0;
                this.unseenTicks = 0;
                this.idleDrift();
            }
        }

        private void chaseTarget(LivingEntity target) {
            Vec3 toTarget = target.getEyePosition().subtract(this.eye.position());
            double dist = toTarget.length();

            if (this.sightCheckCooldown-- <= 0) {
                this.sightCheckCooldown = 10;
                if (this.eye.canSeeThroughGlass(target)) {
                    this.unseenTicks = 0;
                } else {
                    this.unseenTicks += 10;
                }
            }
            if (this.unseenTicks >= 60 && !this.eye.level().isClientSide()) {
                this.eye.setTarget(null);
                this.eye.getNavigation().stop();
                this.idleTarget = null;
                return;
            }

            this.eye.getLookControl().setLookAt(target);

            double angle = this.eye.tickCount * 0.025D + this.eye.getId() * 0.7D;
            Vec3 waypoint = target.position().add(
                Math.cos(angle) * 1.8D,
                target.getBbHeight() * 0.6D + Math.sin(angle * 0.5D) * 0.35D,
                Math.sin(angle) * 1.8D
            );
            this.navigateTo(waypoint, dist > 8.0D ? 1.1D : 0.85D);

            if (this.attackCooldown > 0) {
                this.attackCooldown--;
            }

            if (dist < 2.75D && this.attackCooldown <= 0 && this.eye.level() instanceof ServerLevel serverLevel) {
                this.eye.doHurtTarget(serverLevel, target);
                this.attackCooldown = 20;
            }
        }

        private void idleDrift() {
            if (this.idleCooldown > 0) {
                this.idleCooldown--;
            }
            if (this.idleTarget == null
                || this.idleCooldown <= 0
                || this.eye.position().distanceToSqr(this.idleTarget) < 4.0D) {
                Vec3 origin = this.eye.position();
                double tx = origin.x + (this.eye.getRandom().nextDouble() - 0.5D) * 12.0D;
                double tz = origin.z + (this.eye.getRandom().nextDouble() - 0.5D) * 12.0D;
                double ty = origin.y + (this.eye.getRandom().nextDouble() - 0.5D) * 6.0D;
                int surfaceY = this.eye.level().getHeight(
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (int) Math.floor(tx),
                    (int) Math.floor(tz)
                );
                ty = Math.max(ty, surfaceY + 2.0D);
                Vec3 candidate = new Vec3(tx, ty, tz);
                if (this.isClearAirTarget(candidate)) {
                    this.idleTarget = candidate;
                } else {
                    this.idleTarget = new Vec3(tx, surfaceY + 3.0D, tz);
                }
                this.idleCooldown = 100 + this.eye.getRandom().nextInt(100);
                this.lastNavigationTarget = null;
                this.navigationCooldown = 0;
                this.eye.getNavigation().stop();
            }
            this.navigateTo(this.idleTarget, 0.75D);
            this.eye.getLookControl().setLookAt(this.idleTarget.x, this.idleTarget.y, this.idleTarget.z);
        }

        private boolean isClearAirTarget(Vec3 target) {
            BlockPos pos = BlockPos.containing(target);
            Level level = this.eye.level();
            return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                && level.getFluidState(pos).isEmpty();
        }

        private void navigateTo(Vec3 target, double speed) {
            if (this.navigationCooldown > 0) {
                this.navigationCooldown--;
            }
            if (this.lastNavigationTarget != null
                && this.lastNavigationTarget.distanceToSqr(target) < 4.0D
                && this.navigationCooldown > 0) {
                return;
            }

            if (!this.eye.getNavigation().moveTo(target.x, target.y, target.z, speed) && this.isClearAirTarget(target)) {
                this.eye.getMoveControl().setWantedPosition(target.x, target.y, target.z, speed);
            }
            this.lastNavigationTarget = target;
            this.navigationCooldown = 10;
        }
    }
}
