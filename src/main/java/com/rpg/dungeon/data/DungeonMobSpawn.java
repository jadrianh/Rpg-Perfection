package com.rpg.dungeon.data;

import net.minecraft.resources.Identifier;

public record DungeonMobSpawn(
    String markerTag,
    Identifier entityType,
    int count,
    String targetKey
) {
    public DungeonMobSpawn(String markerTag, Identifier entityType, int count) {
        this(markerTag, entityType, count, "");
    }
}
