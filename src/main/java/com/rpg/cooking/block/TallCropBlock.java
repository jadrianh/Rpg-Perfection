package com.rpg.cooking.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

public class TallCropBlock extends Block implements BonemealableBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_7;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

    private static final VoxelShape SHAPE_LOWER = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    private static final VoxelShape SHAPE_UPPER = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 14.0D, 14.0D);

    private final Supplier<ItemLike> seedSupplier;
    private final Supplier<ItemLike> fruitSupplier;

    public TallCropBlock(BlockBehaviour.Properties properties, Supplier<ItemLike> seedSupplier, Supplier<ItemLike> fruitSupplier) {
        super(properties);
        this.seedSupplier = seedSupplier;
        this.fruitSupplier = fruitSupplier;
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, HALF);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? SHAPE_LOWER : SHAPE_UPPER;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER && state.getValue(AGE) < 7;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(HALF) != DoubleBlockHalf.LOWER) {
            return;
        }

        int age = state.getValue(AGE);
        if (age < 7 && level.getRawBrightness(pos, 0) >= 9) {
            if (random.nextInt(5) == 0) {
                int nextAge = age + 1;
                if (nextAge >= 4) {
                    BlockPos abovePos = pos.above();
                    BlockState aboveState = level.getBlockState(abovePos);
                    if (aboveState.isAir() || (aboveState.is(this) && aboveState.getValue(HALF) == DoubleBlockHalf.UPPER)) {
                        level.setBlock(pos, state.setValue(AGE, nextAge), Block.UPDATE_CLIENTS);
                        level.setBlock(abovePos, state.setValue(HALF, DoubleBlockHalf.UPPER).setValue(AGE, nextAge), Block.UPDATE_CLIENTS);
                    }
                } else {
                    level.setBlock(pos, state.setValue(AGE, nextAge), Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            BlockState below = level.getBlockState(pos.below());
            return below.is(this) && below.getValue(HALF) == DoubleBlockHalf.LOWER;
        } else {
            BlockState below = level.getBlockState(pos.below());
            return below.is(Blocks.FARMLAND) || below.is(BlockTags.DIRT);
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction dir, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        DoubleBlockHalf half = state.getValue(HALF);
        if (half == DoubleBlockHalf.UPPER) {
            if (dir == Direction.DOWN && (!neighborState.is(this) || neighborState.getValue(HALF) != DoubleBlockHalf.LOWER)) {
                return Blocks.AIR.defaultBlockState();
            }
        } else {
            if (dir == Direction.DOWN && !this.canSurvive(state, level, pos)) {
                return Blocks.AIR.defaultBlockState();
            }
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, dir, neighborPos, neighborState, random);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(AGE) == 7) {
            if (!level.isClientSide()) {
                BlockPos lowerPos = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
                BlockPos upperPos = lowerPos.above();

                int count = 1 + level.getRandom().nextInt(3);
                popResource(level, pos, new ItemStack(this.fruitSupplier.get(), count));

                level.setBlock(lowerPos, this.defaultBlockState().setValue(AGE, 1).setValue(HALF, DoubleBlockHalf.LOWER), Block.UPDATE_CLIENTS);
                if (level.getBlockState(upperPos).is(this)) {
                    level.removeBlock(upperPos, false);
                }

                level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + level.getRandom().nextFloat() * 0.4F);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.BONE_MEAL) && state.getValue(AGE) < 7) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (state.getValue(AGE) == 7) {
            return this.useWithoutItem(state, level, pos, player, hit);
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience) {
        super.spawnAfterBreak(state, level, pos, tool, dropExperience);
        if (state.getValue(HALF) == DoubleBlockHalf.LOWER) {
            if (state.getValue(AGE) == 7) {
                popResource(level, pos, new ItemStack(this.fruitSupplier.get(), 1 + level.getRandom().nextInt(3)));
                popResource(level, pos, new ItemStack(this.seedSupplier.get(), 1));
            } else {
                popResource(level, pos, new ItemStack(this.seedSupplier.get(), 1));
            }
        }
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(this.fruitSupplier.get());
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return state.getValue(AGE) < 7;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        BlockPos lowerPos = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
        BlockState lowerState = level.getBlockState(lowerPos);
        if (!lowerState.is(this)) {
            return;
        }

        int currentAge = lowerState.getValue(AGE);
        int newAge = Math.min(7, currentAge + 1 + random.nextInt(2));

        if (newAge >= 4) {
            BlockPos upperPos = lowerPos.above();
            BlockState upperState = level.getBlockState(upperPos);
            if (upperState.isAir() || (upperState.is(this) && upperState.getValue(HALF) == DoubleBlockHalf.UPPER)) {
                level.setBlock(lowerPos, lowerState.setValue(AGE, newAge), Block.UPDATE_CLIENTS);
                level.setBlock(upperPos, lowerState.setValue(HALF, DoubleBlockHalf.UPPER).setValue(AGE, newAge), Block.UPDATE_CLIENTS);
            } else {
                level.setBlock(lowerPos, lowerState.setValue(AGE, 3), Block.UPDATE_CLIENTS);
            }
        } else {
            level.setBlock(lowerPos, lowerState.setValue(AGE, newAge), Block.UPDATE_CLIENTS);
        }
    }
}
