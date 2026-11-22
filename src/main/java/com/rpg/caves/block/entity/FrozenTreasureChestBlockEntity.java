package com.rpg.caves.block.entity;

import com.rpg.RpgPerfection;
import com.rpg.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;

public class FrozenTreasureChestBlockEntity extends ChestBlockEntity {

    public static final ResourceKey<LootTable> DEFAULT_LOOT_TABLE = ResourceKey.create(
        Registries.LOOT_TABLE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "chests/frozen_treasure_chest")
    );

    private boolean placedByPlayer = false;

    public FrozenTreasureChestBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.FROZEN_TREASURE_CHEST_BLOCK_ENTITY, pos, blockState);
        this.lootTable = DEFAULT_LOOT_TABLE;
    }

    public void setPlacedByPlayer(boolean placedByPlayer) {
        this.placedByPlayer = placedByPlayer;
        if (placedByPlayer) {
            this.lootTable = null;
        }
    }

    public boolean isPlacedByPlayer() {
        return this.placedByPlayer;
    }

    @Override
    public void unpackLootTable(@Nullable Player player) {
        if (this.lootTable == null && !this.placedByPlayer && this.isEmpty()) {
            this.setLootTable(DEFAULT_LOOT_TABLE, this.level != null ? this.level.getRandom().nextLong() : 0L);
        }
        super.unpackLootTable(player);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.placedByPlayer = input.getBooleanOr("placed_by_player", false);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean("placed_by_player", this.placedByPlayer);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.rpg-perfection.frozen_treasure_chest");
    }
}
