package com.rpg.caves.block.entity;

import com.rpg.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FrozenTreasureChestBlockEntity extends ChestBlockEntity {

    public FrozenTreasureChestBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.FROZEN_TREASURE_CHEST_BLOCK_ENTITY, pos, blockState);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.rpg-perfection.frozen_treasure_chest");
    }
}
