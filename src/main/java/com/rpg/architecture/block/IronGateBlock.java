package com.rpg.architecture.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class IronGateBlock extends FenceGateBlock implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    protected static final VoxelShape Z_SHAPE = Block.box(0.0, 0.0, 7.0, 16.0, 16.0, 9.0);
    protected static final VoxelShape X_SHAPE = Block.box(7.0, 0.0, 0.0, 9.0, 16.0, 16.0);

    protected static final VoxelShape Z_OPEN_SHAPE = Shapes.or(
        Block.box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0),
        Block.box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0)
    );
    protected static final VoxelShape X_OPEN_SHAPE = Shapes.or(
        Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0),
        Block.box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0)
    );

    public static final WoodType IRON_WOOD_TYPE = new WoodType(
        "iron",
        BlockSetType.IRON,
        SoundType.METAL,
        SoundType.HANGING_SIGN,
        SoundEvents.IRON_DOOR_CLOSE,
        SoundEvents.IRON_DOOR_OPEN
    );

    public IronGateBlock(BlockBehaviour.Properties properties) {
        super(IRON_WOOD_TYPE, properties);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(OPEN, false)
            .setValue(POWERED, false)
            .setValue(IN_WALL, true)
            .setValue(WATERLOGGED, false));
    }

    @Override
    protected SoundType getSoundType(BlockState state) {
        return SoundType.METAL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, POWERED, IN_WALL, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        if (state.getValue(OPEN)) {
            return (facing.getAxis() == Direction.Axis.X) ? X_OPEN_SHAPE : Z_OPEN_SHAPE;
        }
        return (facing.getAxis() == Direction.Axis.X) ? X_SHAPE : Z_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(OPEN)) {
            return Shapes.empty();
        }
        Direction facing = state.getValue(FACING);
        return (facing.getAxis() == Direction.Axis.X) ? X_SHAPE : Z_SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        FluidState fluidState = level.getFluidState(pos);
        Direction facing = context.getHorizontalDirection();

        boolean hasGateAbove = level.getBlockState(pos.above()).getBlock() instanceof IronGateBlock;
        boolean hasGateBelow = level.getBlockState(pos.below()).getBlock() instanceof IronGateBlock;
        boolean inWall = hasGateAbove || !hasGateBelow;

        boolean powered = level.hasNeighborSignal(pos);

        return this.defaultBlockState()
            .setValue(FACING, facing)
            .setValue(OPEN, powered)
            .setValue(POWERED, powered)
            .setValue(IN_WALL, inWall)
            .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTick, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, net.minecraft.util.RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            scheduledTick.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        if (direction == Direction.UP || direction == Direction.DOWN) {
            boolean hasGateAbove = level.getBlockState(pos.above()).getBlock() instanceof IronGateBlock;
            boolean hasGateBelow = level.getBlockState(pos.below()).getBlock() instanceof IronGateBlock;
            boolean inWall = hasGateAbove || !hasGateBelow;
            return state.setValue(IN_WALL, inWall);
        }

        return super.updateShape(state, level, scheduledTick, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!player.isShiftKeyDown()) {
            return this.useWithoutItem(state, level, pos, player, hitResult);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        boolean newOpen = !state.getValue(OPEN);
        BlockState newState = state.setValue(OPEN, newOpen);
        level.setBlock(pos, newState, Block.UPDATE_ALL);

        float pitch = level.getRandom().nextFloat() * 0.1F + 0.9F;
        level.playSound(player, pos, newOpen ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1.0F, pitch);

        // Double gate sync (above & below)
        syncNeighborGate(level, pos.above(), newOpen, state.getValue(FACING));
        syncNeighborGate(level, pos.below(), newOpen, state.getValue(FACING));

        return InteractionResult.SUCCESS;
    }

    private void syncNeighborGate(Level level, BlockPos neighborPos, boolean open, Direction facing) {
        BlockState neighbor = level.getBlockState(neighborPos);
        if (neighbor.getBlock() instanceof IronGateBlock && neighbor.getValue(OPEN) != open) {
            level.setBlock(neighborPos, neighbor.setValue(OPEN, open).setValue(FACING, facing), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @org.jetbrains.annotations.Nullable net.minecraft.world.level.redstone.Orientation orientation, boolean movedByPiston) {
        if (!level.isClientSide()) {
            boolean signal = level.hasNeighborSignal(pos);
            if (state.getValue(POWERED) != signal) {
                boolean newOpen = signal;
                level.setBlock(pos, state.setValue(POWERED, signal).setValue(OPEN, newOpen), Block.UPDATE_ALL);
                float pitch = level.getRandom().nextFloat() * 0.1F + 0.9F;
                level.playSound(null, pos, newOpen ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1.0F, pitch);

                syncNeighborGate(level, pos.above(), newOpen, state.getValue(FACING));
                syncNeighborGate(level, pos.below(), newOpen, state.getValue(FACING));
            }
        }
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
}
