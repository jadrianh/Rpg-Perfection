package com.rpg.deco.block;

import com.rpg.deco.entity.SeatEntity;
import com.rpg.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class SeatBlock extends Block {
    private final int seatCount;

    public SeatBlock(Properties properties, int seatCount) {
        super(properties);
        this.seatCount = seatCount;
    }

    private float[][] offsets() {
        if (seatCount == 1) {
            return new float[][]{{0.5f, 0.4f, 0.5f}};
        }
        return new float[][]{{0.25f, 0.4f, 0.5f}, {0.75f, 0.4f, 0.5f}};
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (player.isPassenger()) {
            player.stopRiding();
            return InteractionResult.SUCCESS;
        }
        for (float[] off : offsets()) {
            Vec3 seatPos = new Vec3(pos.getX() + off[0], pos.getY() + off[1], pos.getZ() + off[2]);
            // find existing empty seat
            List<SeatEntity> existing = level.getEntitiesOfClass(SeatEntity.class, new AABB(seatPos, seatPos).inflate(0.3));
            SeatEntity target = null;
            for (SeatEntity s : existing) {
                if (s.getPassengers().isEmpty()) { target = s; break; }
            }
            if (target == null) {
                target = new SeatEntity(ModEntities.SEAT, level);
                target.setPos(seatPos.x, seatPos.y, seatPos.z);
                level.addFreshEntity(target);
            }
            if (player.startRiding(target, true, false)) {
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
}