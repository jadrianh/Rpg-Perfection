package com.rpg.block;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;

public class GlazedDecoratedPotBlock extends DecoratedPotBlock {
    private final DyeColor color;

    public GlazedDecoratedPotBlock(DyeColor color, BlockBehaviour.Properties properties) {
        super(properties);
        this.color = color;
    }

    public DyeColor getColor() {
        return this.color;
    }

    public Item getDefaultMaterialItem() {
        return Blocks.GLAZED_TERRACOTTA.pick(this.color).asItem();
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof DecoratedPotBlockEntity pot && state.getValue(CRACKED)) {
            PotDecorations decorations = pot.getDecorations();
            if (decorations.equals(PotDecorations.EMPTY)) {
                Item defaultItem = getDefaultMaterialItem();
                builder.withDynamicDrop(SHERDS_DYNAMIC_DROP_ID, consumer -> {
                    for (int i = 0; i < 4; i++) {
                        consumer.accept(new ItemStack(defaultItem));
                    }
                });
            }
        }
        return super.getDrops(state, builder);
    }
}
