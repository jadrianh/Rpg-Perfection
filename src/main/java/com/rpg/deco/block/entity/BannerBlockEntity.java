package com.rpg.deco.block.entity;

import com.rpg.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BannerBlockEntity extends BlockEntity {
    public BannerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BANNER_BLOCK_ENTITY, pos, state);
    }
}