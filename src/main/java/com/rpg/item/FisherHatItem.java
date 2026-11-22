package com.rpg.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class FisherHatItem extends Item {

    public FisherHatItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("item.rpg-perfection.fisher_hat.bonus").withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.translatable("item.rpg-perfection.fisher_hat.desc").withStyle(ChatFormatting.AQUA));
    }
}
