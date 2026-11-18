package com.rpg.lighting.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class CandelabraBlock extends Block {
    public static final IntegerProperty CANDLES = BlockStateProperties.CANDLES;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final EnumProperty<AttachFace> FACE = BlockStateProperties.ATTACH_FACE;
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    protected static final VoxelShape SHAPE_FLOOR = Block.box(5.0, 0.0, 5.0, 11.0, 11.0, 11.0);
    protected static final VoxelShape SHAPE_WALL_NORTH = Block.box(5.0, 0.0, 11.0, 11.0, 13.0, 16.0);
    protected static final VoxelShape SHAPE_WALL_SOUTH = Block.box(5.0, 0.0, 0.0, 11.0, 13.0, 5.0);
    protected static final VoxelShape SHAPE_WALL_WEST = Block.box(11.0, 0.0, 5.0, 16.0, 13.0, 11.0);
    protected static final VoxelShape SHAPE_WALL_EAST = Block.box(0.0, 0.0, 5.0, 5.0, 13.0, 11.0);
    protected static final VoxelShape SHAPE_CEILING = Block.box(5.0, 3.0, 5.0, 11.0, 16.0, 11.0);

    public CandelabraBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(CANDLES, 1)
            .setValue(LIT, true)
            .setValue(FACE, AttachFace.FLOOR)
            .setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CANDLES, LIT, FACE, FACING);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        AttachFace face = state.getValue(FACE);
        if (face == AttachFace.FLOOR) {
            return SHAPE_FLOOR;
        } else if (face == AttachFace.CEILING) {
            return SHAPE_CEILING;
        } else {
            return switch (state.getValue(FACING)) {
                case SOUTH -> SHAPE_WALL_SOUTH;
                case WEST -> SHAPE_WALL_WEST;
                case EAST -> SHAPE_WALL_EAST;
                default -> SHAPE_WALL_NORTH;
            };
        }
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        if (!context.isSecondaryUseActive() && context.getItemInHand().is(this.asItem()) && state.getValue(CANDLES) < 4) {
            return true;
        }
        return super.canBeReplaced(state, context);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState clickedState = context.getLevel().getBlockState(context.getClickedPos());
        if (clickedState.is(this)) {
            return clickedState.setValue(CANDLES, Math.min(4, clickedState.getValue(CANDLES) + 1));
        }

        Direction clickedFace = context.getClickedFace();

        AttachFace face;
        Direction facing;
        if (clickedFace == Direction.UP) {
            face = AttachFace.FLOOR;
            facing = context.getHorizontalDirection().getOpposite();
        } else if (clickedFace == Direction.DOWN) {
            face = AttachFace.CEILING;
            facing = context.getHorizontalDirection().getOpposite();
        } else {
            face = AttachFace.WALL;
            facing = clickedFace;
        }

        BlockState state = this.defaultBlockState()
            .setValue(CANDLES, 1)
            .setValue(LIT, true)
            .setValue(FACE, face)
            .setValue(FACING, facing);

        if (this.canSurvive(state, context.getLevel(), context.getClickedPos())) {
            return state;
        }
        return null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        AttachFace face = state.getValue(FACE);
        if (face == AttachFace.FLOOR) {
            return canSupportCenter(level, pos.below(), Direction.UP);
        } else if (face == AttachFace.CEILING) {
            return canSupportCenter(level, pos.above(), Direction.DOWN);
        } else {
            Direction direction = state.getValue(FACING);
            BlockPos attachedPos = pos.relative(direction.getOpposite());
            BlockState attachedState = level.getBlockState(attachedPos);
            return attachedState.isFaceSturdy(level, attachedPos, direction);
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess tickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (!this.canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        // Adding candle or candelabra to accumulate on candelabra
        if (stack.is(this.asItem()) || stack.is(ItemTags.CANDLES)) {
            int current = state.getValue(CANDLES);
            if (current < 4) {
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
                level.playSound(player, pos, SoundEvents.CANDLE_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.setBlock(pos, state.setValue(CANDLES, current + 1), Block.UPDATE_ALL);
                return InteractionResult.SUCCESS;
            }
        }

        // Lighting
        if (!state.getValue(LIT)) {
            if (stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE)) {
                level.playSound(player, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
                level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
                if (!player.isCreative()) {
                    if (stack.is(Items.FLINT_AND_STEEL)) {
                        stack.hurtAndBreak(1, player, hand);
                    } else {
                        stack.shrink(1);
                    }
                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (state.getValue(LIT) && player.isShiftKeyDown()) {
            level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
            return InteractionResult.SUCCESS;
        } else if (!state.getValue(LIT) && player.isShiftKeyDown() && state.getValue(CANDLES) > 1) {
            int current = state.getValue(CANDLES);
            level.setBlock(pos, state.setValue(CANDLES, current - 1), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.CANDLE_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
            popResource(level, pos, new ItemStack(this));
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && !player.isCreative() && player.hasCorrectToolForDrops(state)) {
            int count = state.getValue(CANDLES);
            popResource(level, pos, new ItemStack(this, count));
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;

        AttachFace face = state.getValue(FACE);
        int candles = state.getValue(CANDLES);
        double baseY = face == AttachFace.CEILING ? pos.getY() + 0.5 : pos.getY() + 0.65;

        // Particle offsets according to candle count
        if (candles == 1) {
            spawnCandleParticle(level, pos.getX() + 0.5, baseY, pos.getZ() + 0.5);
        } else if (candles == 2) {
            spawnCandleParticle(level, pos.getX() + 0.38, baseY, pos.getZ() + 0.5);
            spawnCandleParticle(level, pos.getX() + 0.62, baseY, pos.getZ() + 0.5);
        } else if (candles == 3) {
            spawnCandleParticle(level, pos.getX() + 0.5, baseY, pos.getZ() + 0.38);
            spawnCandleParticle(level, pos.getX() + 0.38, baseY, pos.getZ() + 0.62);
            spawnCandleParticle(level, pos.getX() + 0.62, baseY, pos.getZ() + 0.62);
        } else {
            spawnCandleParticle(level, pos.getX() + 0.38, baseY, pos.getZ() + 0.38);
            spawnCandleParticle(level, pos.getX() + 0.62, baseY, pos.getZ() + 0.38);
            spawnCandleParticle(level, pos.getX() + 0.38, baseY, pos.getZ() + 0.62);
            spawnCandleParticle(level, pos.getX() + 0.62, baseY, pos.getZ() + 0.62);
        }
    }

    private void spawnCandleParticle(Level level, double x, double y, double z) {
        level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.0, 0.0);
        level.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0.0, 0.0, 0.0);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
