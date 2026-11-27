package com.rpg.dungeon.data;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public record DungeonDefinition(
    Identifier id,
    Component displayName,
    Component description,
    Identifier bannerTexture,
    Identifier iconItem,
    int minPlayers,
    int maxPlayers,
    int timeLimitSeconds,
    Optional<Identifier> entryKeyItem,
    Map<String, DifficultyModifier> difficulties,
    LootPreviewData lootPreview,
    BossUnlockRequirementGroup bossUnlockConditions,
    List<DungeonLayoutDefinition> layouts
) {
    public DungeonLayoutDefinition selectRandomLayout(RandomSource random) {
        if (layouts == null || layouts.isEmpty()) {
            throw new IllegalStateException("La mazmorra " + id + " no tiene layouts configurados.");
        }
        int totalWeight = 0;
        for (DungeonLayoutDefinition layout : layouts) {
            totalWeight += Math.max(1, layout.weight());
        }
        int roll = random.nextInt(totalWeight);
        int current = 0;
        for (DungeonLayoutDefinition layout : layouts) {
            current += Math.max(1, layout.weight());
            if (roll < current) {
                return layout;
            }
        }
        return layouts.get(0);
    }
}
