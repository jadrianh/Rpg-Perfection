package com.rpg.entity.wanderingeye;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class WanderingEyeEntity extends Monster {

    public WanderingEyeEntity(EntityType<? extends WanderingEyeEntity> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 5;
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 24.0D)
            .add(Attributes.ATTACK_DAMAGE, 7.0D)
            .add(Attributes.FOLLOW_RANGE, 48.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.32D)
            .add(Attributes.FLYING_SPEED, 0.32D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new WanderingEyeFlyGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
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
        private int attackCooldown = 0;
        private Vec3 idleTarget;
        private int idleCooldown = 0;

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
                this.idleTarget = null;
                this.chaseTarget(target);
            } else {
                this.idleDrift();
            }
        }

        private void chaseTarget(LivingEntity target) {
            Vec3 eyePos = this.eye.position();
            Vec3 toTarget = target.getEyePosition().subtract(eyePos);
            double dist = toTarget.length();

            Vec3 dir;
            if (dist > 8.0D) {
                // Approach from above while circling, phantom-style.
                Vec3 approach = target.position().add(0.0D, 6.0D, 0.0D).subtract(eyePos);
                approach = approach.lengthSqr() > 1.0E-6 ? approach.normalize() : toTarget.normalize();
                Vec3 horizontal = new Vec3(toTarget.x, 0.0D, toTarget.z);
                if (horizontal.lengthSqr() > 1.0E-6) {
                    Vec3 tangent = new Vec3(-horizontal.z, 0.0D, horizontal.x).normalize();
                    dir = approach.scale(0.85D).add(tangent.scale(0.35D)).normalize();
                } else {
                    dir = approach;
                }
            } else {
                dir = dist > 1.0E-6 ? toTarget.normalize() : Vec3.ZERO;
            }

            this.steer(dir, 0.14D);
            this.eye.getLookControl().setLookAt(target);

            if (this.attackCooldown > 0) this.attackCooldown--;

            if (dist < 2.5D && this.attackCooldown <= 0 && this.eye.level() instanceof ServerLevel serverLevel) {
                this.eye.doHurtTarget(serverLevel, target);
                this.attackCooldown = 20;
            }
        }

        private void idleDrift() {
            if (this.idleTarget == null || this.idleCooldown-- <= 0
                || this.eye.position().distanceToSqr(this.idleTarget) < 4.0D) {
                Vec3 origin = this.eye.position();
                this.idleTarget = origin.add(
                    (this.eye.getRandom().nextDouble() - 0.5D) * 16.0D,
                    (this.eye.getRandom().nextDouble() - 0.35D) * 8.0D,
                    (this.eye.getRandom().nextDouble() - 0.5D) * 16.0D
                );
                this.idleCooldown = 100 + this.eye.getRandom().nextInt(100);
            }
            Vec3 dir = this.idleTarget.subtract(this.eye.position());
            if (dir.lengthSqr() > 1.0E-6) {
                this.steer(dir.normalize(), 0.07D);
                this.eye.getLookControl().setLookAt(this.idleTarget.x, this.idleTarget.y, this.idleTarget.z);
            }
        }

        private void steer(Vec3 dir, double speed) {
            Vec3 desired = dir.scale(speed);
            this.eye.setDeltaMovement(this.eye.getDeltaMovement().scale(0.75D).add(desired));
        }
    }
}
