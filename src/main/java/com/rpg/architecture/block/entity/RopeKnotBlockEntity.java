package com.rpg.architecture.block.entity;

import com.rpg.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class RopeKnotBlockEntity extends BlockEntity {
    private BlockState heldBlock = Blocks.AIR.defaultBlockState();

    public RopeKnotBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ROPE_KNOT_BLOCK_ENTITY, pos, state);
    }

    public BlockState getHeldBlock() {
        return this.heldBlock;
    }

    public void setHeldBlock(BlockState heldBlock) {
        this.heldBlock = heldBlock != null ? heldBlock : Blocks.AIR.defaultBlockState();
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        int stateId = input.getInt("held_block").orElse(0);
        this.heldBlock = Block.stateById(stateId);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("held_block", Block.getId(this.heldBlock));
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
}
