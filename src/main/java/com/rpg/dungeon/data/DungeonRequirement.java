package com.rpg.dungeon.data;

import net.minecraft.resources.Identifier;
import java.util.List;

public record DungeonRequirement(
    String type,
    List<String> targetKeys,
    String markerTag,
    Identifier itemId,
    int count,
    List<String> roomIds
) {
    public static DungeonRequirement killNamedTargets(List<String> keys) {
        return new DungeonRequirement("kill_named_targets", keys != null ? keys : List.of(), "", null, 0, List.of());
    }

    public static DungeonRequirement reachCheckpoint(String markerTag) {
        return new DungeonRequirement("reach_checkpoint", List.of(), markerTag != null ? markerTag : "", null, 0, List.of());
    }

    public static DungeonRequirement collectItems(Identifier itemId, int count) {
        return new DungeonRequirement("collect_items", List.of(), "", itemId, count, List.of());
    }

    public static DungeonRequirement clearSpecificRooms(List<String> roomIds) {
        return new DungeonRequirement("clear_specific_rooms", List.of(), "", null, 0, roomIds != null ? roomIds : List.of());
    }
}
