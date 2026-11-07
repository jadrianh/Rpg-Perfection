package com.rpg.item.weapon;

import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.equipment.artifact.RarityTagTooltipData;
import com.rpg.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.Optional;
import java.util.function.Consumer;

public class WoodenWheelItem extends ShieldItem {

    public WoodenWheelItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.SPECIAL);
        return Component.translatable(this.getDescriptionId()).withColor(rarity.getColor());
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.SPECIAL);
        return Optional.of(new RarityTagTooltipData(rarity));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("item.rpg-perfection.wooden_wheel.perk").withStyle(ChatFormatting.DARK_AQUA));
    }
}
