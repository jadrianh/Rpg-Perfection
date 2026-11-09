package com.rpg.dungeon.data;

import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import java.util.List;

public record DungeonLayoutDefinition(
    String variantId,
    String displaySubtitle,
    int weight,
    Identifier structure,
    Vec3 entryPoint,
    String bossDoorMarkerTag,
    List<DungeonRoom> rooms
) {
    public DungeonLayoutDefinition {
        if (weight <= 0) weight = 1;
        if (rooms == null) rooms = List.of();
        if (entryPoint == null) entryPoint = new Vec3(0, 0, 0);
        if (bossDoorMarkerTag == null) bossDoorMarkerTag = "";
        if (displaySubtitle == null) displaySubtitle = "";
    }
}
