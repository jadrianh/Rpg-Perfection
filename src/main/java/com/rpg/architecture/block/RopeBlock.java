package com.rpg.architecture.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RopeBlock extends Block implements SimpleWaterloggedBlock {
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty KNOT = BooleanProperty.create("knot");
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    protected static final VoxelShape VERTICAL_SHAPE = Block.box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0);
    protected static final VoxelShape NS_SHAPE = Block.box(6.0, 6.0, 0.0, 10.0, 10.0, 16.0);
    protected static final VoxelShape EW_SHAPE = Block.box(0.0, 6.0, 6.0, 16.0, 10.0, 10.0);
    protected static final VoxelShape KNOT_SHAPE = Block.box(5.0, 5.0, 5.0, 11.0, 11.0, 11.0);

    public RopeBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(UP, true)
            .setValue(DOWN, true)
            .setValue(NORTH, false)
            .setValue(EAST, false)
            .setValue(SOUTH, false)
            .setValue(WEST, false)
            .setValue(KNOT, false)
            .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UP, DOWN, NORTH, EAST, SOUTH, WEST, KNOT, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean up = state.getValue(UP);
        boolean down = state.getValue(DOWN);
        boolean north = state.getValue(NORTH);
        boolean south = state.getValue(SOUTH);
        boolean east = state.getValue(EAST);
        boolean west = state.getValue(WEST);

        if (up || down) {
            return VERTICAL_SHAPE;
        }
        if (north || south) {
            return (east || west) ? Shapes.or(NS_SHAPE, EW_SHAPE) : NS_SHAPE;
        }
        if (east || west) {
            return EW_SHAPE;
        }
        return KNOT_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        // No solid lateral collision: completely pass-through so players and mobs can climb freely
        return Shapes.empty();
    }

    public static boolean isSupportingCeiling(LevelReader level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof RopeBlock || state.getBlock() instanceof RopeKnotBlock) {
            return true;
        }
        if (state.is(BlockTags.FENCES) || state.is(BlockTags.WALLS)) {
            return true;
        }
        return state.isFaceSturdy(level, pos, Direction.DOWN);
    }

    public boolean canConnectTo(LevelReader level, BlockPos pos, Direction direction) {
        BlockPos neighborPos = pos.relative(direction);
        BlockState neighbor = level.getBlockState(neighborPos);

        if (direction == Direction.UP) {
            return isSupportingCeiling(level, neighborPos);
        }

        if (direction == Direction.DOWN) {
            if (neighbor.getBlock() instanceof RopeBlock || neighbor.getBlock() instanceof RopeKnotBlock) {
                return true;
            }
            if (neighbor.is(BlockTags.FENCES) || neighbor.is(BlockTags.WALLS)) {
                return true;
            }
            // If supported from above, rope hangs all the way down through this block space
            if (isSupportingCeiling(level, pos.above())) {
                return true;
            }
            return false;
        }

        // Horizontal connections
        if (neighbor.getBlock() instanceof RopeBlock || neighbor.getBlock() instanceof RopeKnotBlock) {
            return true;
        }
        if (neighbor.is(BlockTags.FENCES) || neighbor.is(BlockTags.WALLS)) {
            return true;
        }
        return neighbor.isFaceSturdy(level, neighborPos, direction.getOpposite());
    }

    public static boolean hasMiddleKnot(boolean up, boolean down, boolean north, boolean south, boolean east, boolean west) {
        // Continuous straight vertical line: NO KNOT
        if (up && down && !north && !south && !east && !west) {
            return false;
        }
        // Continuous straight horizontal N-S line: NO KNOT
        if (!up && !down && north && south && !east && !west) {
            return false;
        }
        // Continuous straight horizontal E-W line: NO KNOT
        if (!up && !down && !north && !south && east && west) {
            return false;
        }
        // All other combinations (corners, T-junctions, endpoints, bends) have a knot
        return true;
    }

    public BlockState makeConnections(BlockState state, LevelReader level, BlockPos pos) {
        boolean up = canConnectTo(level, pos, Direction.UP);
        boolean down = canConnectTo(level, pos, Direction.DOWN);
        boolean north = canConnectTo(level, pos, Direction.NORTH);
        boolean east = canConnectTo(level, pos, Direction.EAST);
        boolean south = canConnectTo(level, pos, Direction.SOUTH);
        boolean west = canConnectTo(level, pos, Direction.WEST);

        // Fallback for standalone rope in air: default to vertical hanging rope
        if (!up && !down && !north && !east && !south && !west) {
            up = true;
            down = true;
        }

        boolean knot = hasMiddleKnot(up, down, north, south, east, west);

        return state
            .setValue(UP, up)
            .setValue(DOWN, down)
            .setValue(NORTH, north)
            .setValue(EAST, east)
            .setValue(SOUTH, south)
            .setValue(WEST, west)
            .setValue(KNOT, knot);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        FluidState fluidState = level.getFluidState(pos);

        BlockState state = makeConnections(this.defaultBlockState(), level, pos);
        return state.setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTick, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            scheduledTick.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        return makeConnections(state, level, pos);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(this.asItem())) {
            // Traverse down to lowest rope in column
            BlockPos.MutableBlockPos target = pos.mutable();
            while (level.getBlockState(target.below()).is(this)) {
                target.move(Direction.DOWN);
            }

            BlockPos placePos = target.below();
            if (placePos.getY() >= level.getMinY()) {
                BlockState placeState = level.getBlockState(placePos);
                if (placeState.canBeReplaced()) {
                    FluidState fluidState = level.getFluidState(placePos);
                    BlockState newRope = makeConnections(this.defaultBlockState(), level, placePos)
                        .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
                    level.setBlock(placePos, newRope, Block.UPDATE_ALL);
                    level.playSound(player, placePos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);

                    if (!player.isCreative()) {
                        stack.shrink(1);
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
}
