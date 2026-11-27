package com.rpg.block.desert;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class QuicksandBlock extends Block {

    public QuicksandBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier applier, boolean isInside) {
        // Ralentiza drásticamente el movimiento de las entidades (0.25x horizontal, 0.05x vertical para hundimiento)
        entity.makeStuckInBlock(state, new Vec3(0.25D, 0.05D, 0.25D));

        // Aplica daño de asfixia cuando los ojos de la entidad quedan sumergidos en el bloque
        BlockPos eyePos = BlockPos.containing(entity.getEyePosition());
        if (level.getBlockState(eyePos).is(this)) {
            if (level instanceof ServerLevel serverLevel) {
                entity.hurtServer(serverLevel, level.damageSources().inWall(), 1.0F);
            }
        }
    }
}
