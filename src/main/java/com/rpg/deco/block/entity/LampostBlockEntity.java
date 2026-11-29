package com.rpg.deco.block.entity;

import com.rpg.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class LampostBlockEntity extends BlockEntity {
    public LampostBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LAMPOST_BLOCK_ENTITY, pos, state);
    }
}