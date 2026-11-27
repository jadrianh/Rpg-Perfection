package com.rpg.cooking.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Supplier;

public class BaseCropBlock extends CropBlock {
    private final Supplier<ItemLike> seedSupplier;
    private final Supplier<ItemLike> fruitSupplier;

    public BaseCropBlock(BlockBehaviour.Properties properties, Supplier<ItemLike> seedSupplier, Supplier<ItemLike> fruitSupplier) {
        super(properties);
        this.seedSupplier = seedSupplier;
        this.fruitSupplier = fruitSupplier;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return this.seedSupplier.get();
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(this.fruitSupplier.get());
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(Blocks.FARMLAND) || state.is(BlockTags.DIRT);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (this.isMaxAge(state)) {
            if (!level.isClientSide()) {
                int count = 1 + level.getRandom().nextInt(3);
                popResource(level, pos, new ItemStack(this.fruitSupplier.get(), count));
                level.setBlock(pos, state.setValue(this.getAgeProperty(), 1), Block.UPDATE_CLIENTS);
                level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + level.getRandom().nextFloat() * 0.4F);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.BONE_MEAL) && !this.isMaxAge(state)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (this.isMaxAge(state)) {
            return this.useWithoutItem(state, level, pos, player, hit);
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience) {
        super.spawnAfterBreak(state, level, pos, tool, dropExperience);
        if (this.isMaxAge(state)) {
            int count = 1 + level.getRandom().nextInt(3);
            popResource(level, pos, new ItemStack(this.fruitSupplier.get(), count));
            popResource(level, pos, new ItemStack(this.seedSupplier.get(), 1));
        } else {
            popResource(level, pos, new ItemStack(this.seedSupplier.get(), 1));
        }
    }
}
