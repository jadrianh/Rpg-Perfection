package com.rpg.architecture.block;

import com.rpg.architecture.block.entity.RopeKnotBlockEntity;
import com.rpg.registry.ModBlocks;
import com.rpg.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class RopeKnotBlock extends Block implements EntityBlock, SimpleWaterloggedBlock {
    public static final EnumProperty<PostType> POST_TYPE = EnumProperty.create("type", PostType.class);
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    protected static final VoxelShape DEFAULT_FENCE_SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0);
    protected static final VoxelShape DEFAULT_WALL_SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0);

    public RopeKnotBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(POST_TYPE, PostType.POST)
            .setValue(UP, false)
            .setValue(DOWN, false)
            .setValue(NORTH, false)
            .setValue(EAST, false)
            .setValue(SOUTH, false)
            .setValue(WEST, false)
            .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POST_TYPE, UP, DOWN, NORTH, EAST, SOUTH, WEST, WATERLOGGED);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RopeKnotBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (level.getBlockEntity(pos) instanceof RopeKnotBlockEntity knotBE) {
            BlockState held = knotBE.getHeldBlock();
            if (held != null && !held.isAir() && !(held.getBlock() instanceof RopeKnotBlock)) {
                return held.getShape(level, pos, context);
            }
        }
        return state.getValue(POST_TYPE) == PostType.WALL ? DEFAULT_WALL_SHAPE : DEFAULT_FENCE_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (level.getBlockEntity(pos) instanceof RopeKnotBlockEntity knotBE) {
            BlockState held = knotBE.getHeldBlock();
            if (held != null && !held.isAir() && !(held.getBlock() instanceof RopeKnotBlock)) {
                return held.getCollisionShape(level, pos, context);
            }
        }
        return state.getValue(POST_TYPE) == PostType.WALL ? DEFAULT_WALL_SHAPE : DEFAULT_FENCE_SHAPE;
    }

    public boolean canConnectTo(LevelReader level, BlockPos pos, Direction direction) {
        BlockPos neighborPos = pos.relative(direction);
        BlockState neighbor = level.getBlockState(neighborPos);

        if (neighbor.getBlock() instanceof RopeBlock || neighbor.getBlock() instanceof RopeKnotBlock) {
            return true;
        }

        if (direction == Direction.UP) {
            return RopeBlock.isSupportingCeiling(level, neighborPos);
        }

        return false;
    }

    public BlockState makeConnections(BlockState state, LevelReader level, BlockPos pos) {
        boolean up = canConnectTo(level, pos, Direction.UP);
        boolean down = canConnectTo(level, pos, Direction.DOWN);
        boolean north = canConnectTo(level, pos, Direction.NORTH);
        boolean east = canConnectTo(level, pos, Direction.EAST);
        boolean south = canConnectTo(level, pos, Direction.SOUTH);
        boolean west = canConnectTo(level, pos, Direction.WEST);

        return state
            .setValue(UP, up)
            .setValue(DOWN, down)
            .setValue(NORTH, north)
            .setValue(EAST, east)
            .setValue(SOUTH, south)
            .setValue(WEST, west);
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
        if (stack.is(Items.SHEARS)) {
            if (!level.isClientSide()) {
                BlockState heldState = Blocks.AIR.defaultBlockState();
                if (level.getBlockEntity(pos) instanceof RopeKnotBlockEntity knotBE) {
                    heldState = knotBE.getHeldBlock();
                }

                // Drop 1 rope
                Block.popResource(level, pos, new ItemStack(ModItems.ROPE));

                // Sound
                level.playSound(null, pos, SoundEvents.SHEARS_SNIP, SoundSource.BLOCKS, 1.0F, 1.0F);

                // Restore original fence/wall
                level.setBlock(pos, heldState, Block.UPDATE_ALL);
                level.updateNeighborsAt(pos, heldState.getBlock());

                stack.hurtAndBreak(1, player, hand);
            }
            return InteractionResult.SUCCESS;
        }

        if (stack.is(ModItems.ROPE)) {
            BlockPos.MutableBlockPos target = pos.mutable();
            while (level.getBlockState(target.below()).is(ModBlocks.ROPE)) {
                target.move(Direction.DOWN);
            }

            BlockPos placePos = target.below();
            if (placePos.getY() >= level.getMinY()) {
                BlockState placeState = level.getBlockState(placePos);
                if (placeState.canBeReplaced()) {
                    FluidState fluidState = level.getFluidState(placePos);
                    BlockState newRope = ModBlocks.ROPE.makeConnections(ModBlocks.ROPE.defaultBlockState(), level, placePos)
                        .setValue(RopeBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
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
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && !player.isCreative()) {
            // Drop 1 rope
            Block.popResource(level, pos, new ItemStack(ModItems.ROPE));

            // Drop held block's drops
            if (level.getBlockEntity(pos) instanceof RopeKnotBlockEntity knotBE) {
                BlockState held = knotBE.getHeldBlock();
                if (held != null && !held.isAir() && !(held.getBlock() instanceof RopeKnotBlock)) {
                    Block.dropResources(held, level, pos);
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        if (level.getBlockEntity(pos) instanceof RopeKnotBlockEntity knotBE) {
            BlockState held = knotBE.getHeldBlock();
            if (held != null && !held.isAir()) {
                return new ItemStack(held.getBlock().asItem());
            }
        }
        return new ItemStack(ModItems.ROPE);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
}
