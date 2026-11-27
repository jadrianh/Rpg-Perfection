package com.rpg.cooking.item;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class CropSeedItem extends BlockItem {
    private final boolean requiresFarmland;

    public CropSeedItem(Block block, Item.Properties properties, boolean requiresFarmland) {
        super(block, properties);
        this.requiresFarmland = requiresFarmland;
    }

    public CropSeedItem(Block block, Item.Properties properties) {
        this(block, properties, true);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (this.requiresFarmland) {
            BlockState clicked = context.getLevel().getBlockState(context.getClickedPos());
            if (!clicked.is(Blocks.FARMLAND)) {
                return InteractionResult.PASS;
            }
        }
        return super.useOn(context);
    }
}
