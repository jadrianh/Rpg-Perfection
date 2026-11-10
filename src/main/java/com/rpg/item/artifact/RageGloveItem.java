package com.rpg.item.artifact;

import com.rpg.api.artifact.ArtifactItem;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.equipment.artifact.ArtifactTooltipData;
import com.rpg.equipment.artifact.rage.RageCombatManager;
import com.rpg.equipment.progression.ArtifactProgressionManager;
import com.rpg.registry.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class RageGloveItem extends Item implements ArtifactItem {

    public static final int COOLDOWN_SECONDS = 120; // 2 minutos
    public static final int COOLDOWN_TICKS = COOLDOWN_SECONDS * 20; // 2400 ticks

    public RageGloveItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasActiveAbility(ItemStack stack) {
        return false;
    }

    @Override
    public int getBaseCooldownTicks(ItemStack stack) {
        return COOLDOWN_TICKS;
    }

    @Override
    public void onUnequip(ItemStack stack, Player player, int slotIndex) {
        RageCombatManager.onUnequip(player, slotIndex);
    }

    @Override
    public void artifactTick(ItemStack stack, Player player, int slotIndex) {
        RageCombatManager.onArtifactTick(player, stack, slotIndex);
    }

    @Override
    public Component getName(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.UNIQUE);
        return Component.translatable(this.getDescriptionId()).withColor(rarity.getColor());
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.UNIQUE);
        int level = stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1);
        int xp = stack.getOrDefault(ModDataComponents.ARTIFACT_XP, 0);
        int xpNeeded = ArtifactProgressionManager.getXpRequiredForNextLevel(level, rarity);

        String propertyText = Component.translatable("rpg.property.rage_in_combat").getString();

        return Optional.of(new ArtifactTooltipData(
            rarity,
            propertyText,
            COOLDOWN_SECONDS,
            level,
            xp,
            xpNeeded
        ));
    }
}
