package com.rpg.deco.block.entity;

import com.rpg.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.UUID;

public class PlatinumBlockEntity extends BlockEntity {
    private UUID owner;

    public PlatinumBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PLATINUM_BLOCK_ENTITY, pos, state);
    }

    public UUID getOwner() {
        return owner;
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
        setChanged();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        String s = input.getString("owner").orElse(null);
        if (s != null && !s.isBlank()) {
            try { owner = UUID.fromString(s); } catch (IllegalArgumentException ignored) {}
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (owner != null) output.putString("owner", owner.toString());
    }
}