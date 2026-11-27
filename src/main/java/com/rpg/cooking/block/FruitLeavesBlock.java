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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

public class FruitLeavesBlock extends Block implements BonemealableBlock {
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 4);
    public static final IntegerProperty HARVESTS = IntegerProperty.create("harvests", 0, 4);

    private static final VoxelShape SAPLING_SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 10.0D, 13.0D);
    private static final VoxelShape MID_SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);
    private static final VoxelShape MATURE_SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D);

    private final Supplier<ItemLike> seedSupplier;
    private final Supplier<ItemLike> fruitSupplier;

    public FruitLeavesBlock(BlockBehaviour.Properties properties, Supplier<ItemLike> seedSupplier, Supplier<ItemLike> fruitSupplier) {
        super(properties);
        this.seedSupplier = seedSupplier;
        this.fruitSupplier = fruitSupplier;
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(HARVESTS, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, HARVESTS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int age = state.getValue(AGE);
        if (age <= 1) {
            return SAPLING_SHAPE;
        } else if (age <= 3) {
            return MID_SHAPE;
        } else {
            return MATURE_SHAPE;
        }
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AGE) < 4;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int age = state.getValue(AGE);
        if (age < 4 && level.getRawBrightness(pos, 0) >= 9) {
            if (random.nextInt(6) == 0) {
                level.setBlock(pos, state.setValue(AGE, age + 1), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return below.is(BlockTags.DIRT)
                || below.is(BlockTags.GRASS_BLOCKS)
                || below.is(BlockTags.SUPPORTS_VEGETATION)
                || below.is(Blocks.GRASS_BLOCK)
                || below.is(Blocks.DIRT)
                || below.is(Blocks.FARMLAND)
                || below.is(Blocks.PODZOL)
                || below.is(Blocks.COARSE_DIRT);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess tickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        int age = state.getValue(AGE);
        if (age == 4) {
            if (!level.isClientSide()) {
                int count = 1 + level.getRandom().nextInt(3);
                popResource(level, pos, new ItemStack(this.fruitSupplier.get(), count));

                int harvests = state.getValue(HARVESTS);
                if (harvests + 1 >= 4) {
                    level.destroyBlock(pos, false);
                    popResource(level, pos, new ItemStack(Items.STICK, 1 + level.getRandom().nextInt(3)));
                    popResource(level, pos, new ItemStack(this.seedSupplier.get(), 1));
                } else {
                    level.setBlock(pos, state.setValue(AGE, 2).setValue(HARVESTS, harvests + 1), Block.UPDATE_CLIENTS);
                }

                level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + level.getRandom().nextFloat() * 0.4F);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.BONE_MEAL) && state.getValue(AGE) < 4) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (state.getValue(AGE) == 4) {
            return this.useWithoutItem(state, level, pos, player, hit);
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience) {
        super.spawnAfterBreak(state, level, pos, tool, dropExperience);
        if (state.getValue(AGE) == 4) {
            popResource(level, pos, new ItemStack(this.fruitSupplier.get(), 1 + level.getRandom().nextInt(3)));
            popResource(level, pos, new ItemStack(this.seedSupplier.get(), 1));
        } else if (level.getRandom().nextBoolean()) {
            popResource(level, pos, new ItemStack(this.seedSupplier.get(), 1));
        }
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(this.fruitSupplier.get());
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return state.getValue(AGE) < 4;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        int age = state.getValue(AGE);
        if (age < 4) {
            level.setBlock(pos, state.setValue(AGE, age + 1), Block.UPDATE_CLIENTS);
        }
    }
}
