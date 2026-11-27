package com.rpg.architecture.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BookPileHorizontalBlock extends BookPileBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    private static final VoxelShape SHAPE_1_Z = Block.box(6.0, 0.0, 4.0, 10.0, 10.0, 12.0);
    private static final VoxelShape SHAPE_1_X = Block.box(4.0, 0.0, 6.0, 12.0, 10.0, 10.0);
    private static final VoxelShape SHAPE_2_Z = Block.box(3.0, 0.0, 4.0, 13.0, 10.0, 12.0);
    private static final VoxelShape SHAPE_2_X = Block.box(4.0, 0.0, 3.0, 12.0, 10.0, 13.0);
    private static final VoxelShape SHAPE_3_Z = Block.box(1.0, 0.0, 4.0, 15.0, 10.0, 12.0);
    private static final VoxelShape SHAPE_3_X = Block.box(4.0, 0.0, 1.0, 12.0, 10.0, 15.0);
    private static final VoxelShape SHAPE_4_Z = Block.box(0.0, 0.0, 4.0, 16.0, 10.0, 12.0);
    private static final VoxelShape SHAPE_4_X = Block.box(4.0, 0.0, 0.0, 12.0, 10.0, 16.0);

    public BookPileHorizontalBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(BOOKS, 1)
            .setValue(WATERLOGGED, false)
            .setValue(FACING, Direction.NORTH));
    }

    private static VoxelShape getVoxelShape(BlockState state, boolean x) {
        return switch (state.getValue(BOOKS)) {
            case 2 -> x ? SHAPE_2_X : SHAPE_2_Z;
            case 3 -> x ? SHAPE_3_X : SHAPE_3_Z;
            case 4 -> x ? SHAPE_4_X : SHAPE_4_Z;
            default -> x ? SHAPE_1_X : SHAPE_1_Z;
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean x = state.getValue(FACING).getAxis() == Direction.Axis.X;
        return getVoxelShape(state, x);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        BlockState current = level.getBlockState(pos);
        if (current.is(this)) {
            return current.setValue(BOOKS, Math.min(4, current.getValue(BOOKS) + 1));
        }

        FluidState fluidState = level.getFluidState(pos);
        return this.defaultBlockState()
            .setValue(BOOKS, 1)
            .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER)
            .setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected int getBookIndex(BlockState state, BlockPos pos, Vec3 location) {
        Direction dir = state.getValue(FACING);
        double dist = dir.getAxis() == Direction.Axis.X ? location.z - pos.getZ() : location.x - pos.getX();
        if (dir == Direction.SOUTH || dir == Direction.WEST) {
            dist = 1.0 - dist;
        }
        dist -= (1.0 - getVoxelShape(state, false).bounds().getXsize()) / 2.0;
        double f = dist / 0.25;
        return Mth.clamp((int) f, 0, state.getValue(BOOKS) - 1);
    }
}
