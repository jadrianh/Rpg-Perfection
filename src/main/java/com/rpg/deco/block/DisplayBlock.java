package com.rpg.deco.block;

import com.rpg.deco.block.entity.DisplayBlockEntity;
import com.rpg.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class DisplayBlock extends BaseEntityBlock {
    public DisplayBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DisplayBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof DisplayBlockEntity display)) return InteractionResult.PASS;
        ItemStack held = player.getMainHandItem();
        if (display.getItem().isEmpty() && !held.isEmpty()) {
            display.setItem(held.copyWithCount(1));
            if (!player.isCreative()) held.shrink(1);
            display.setChanged();
            return InteractionResult.SUCCESS;
        } else if (!display.getItem().isEmpty()) {
            if (!player.getInventory().add(display.getItem())) {
                player.drop(display.getItem(), false, null);
            }
            display.setItem(ItemStack.EMPTY);
            display.setChanged();
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return null;
    }
}