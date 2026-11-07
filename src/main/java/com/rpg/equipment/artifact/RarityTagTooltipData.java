package com.rpg.equipment.artifact;

import net.minecraft.world.inventory.tooltip.TooltipComponent;

public record RarityTagTooltipData(ArtifactRarity rarity) implements TooltipComponent {
}
