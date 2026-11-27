package com.rpg.item.artifact;

import com.rpg.api.artifact.ArtifactItem;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.equipment.artifact.ArtifactTooltipData;
import com.rpg.equipment.progression.ArtifactProgressionManager;
import com.rpg.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class FangCharmItem extends Item implements ArtifactItem {

    public FangCharmItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasActiveAbility(ItemStack stack) {
        return false;
    }

    @Override
    public int getBaseCooldownTicks(ItemStack stack) {
        return 0;
    }

    public static float getDamageBonusPercent(ItemStack stack) {
        int level = Math.max(1, stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1));
        return 0.15f + (level - 1) * 0.05f; // Nivel 1: +15%, Nivel 2: +20%, Nivel 3: +25%
    }

    public static boolean ignoresArmor(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.SPECIAL);
        return rarity == ArtifactRarity.UNIQUE;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(this.getDescriptionId()).withStyle(ChatFormatting.GOLD);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.SPECIAL);
        int level = stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1);
        int xp = stack.getOrDefault(ModDataComponents.ARTIFACT_XP, 0);
        int xpNeeded = ArtifactProgressionManager.getXpRequiredForNextLevel(level, rarity);

        String propertyText = Component.translatable("rpg.property.fang_charm").getString();

        return Optional.of(new ArtifactTooltipData(
            rarity,
            propertyText,
            0,
            level,
            xp,
            xpNeeded
        ));
    }
}
