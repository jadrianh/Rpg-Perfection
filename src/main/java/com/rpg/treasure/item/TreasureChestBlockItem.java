package com.rpg.treasure.item;

import com.rpg.treasure.TreasureChestVariant;
import com.rpg.treasure.block.TreasureChestBlock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.Block;

/**
 * BlockItem del cofre de tesoro con nombre dinámico según su variante en DataComponents.BLOCK_STATE.
 */
public class TreasureChestBlockItem extends BlockItem {

    public TreasureChestBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static TreasureChestVariant getVariant(ItemStack stack) {
        BlockItemStateProperties stateProps = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
        TreasureChestVariant variant = stateProps.get(TreasureChestBlock.VARIANT);
        return variant != null ? variant : TreasureChestVariant.WOODEN;
    }

    public static ItemStack createStack(Block block, TreasureChestVariant variant) {
        ItemStack stack = new ItemStack(block);
        stack.set(
            DataComponents.BLOCK_STATE,
            BlockItemStateProperties.EMPTY.with(TreasureChestBlock.VARIANT, variant)
        );
        return stack;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(getVariant(stack).getTranslationKey());
    }
}
