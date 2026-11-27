package com.rpg.equipment.artifact;

import net.minecraft.world.inventory.tooltip.TooltipComponent;

public record ArtifactTooltipData(
    ArtifactRarity rarity,
    String propertyText,
    int cooldownSeconds,
    int level,
    int xp,
    int xpNeeded
) implements TooltipComponent {

    public ArtifactTooltipData(ArtifactRarity rarity, String propertyText, int cooldownSeconds) {
        this(rarity, propertyText, cooldownSeconds, 0, 0, 0);
    }
}
