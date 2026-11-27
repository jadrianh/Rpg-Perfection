package com.rpg.dungeon.data;

import net.minecraft.world.phys.AABB;
import java.util.List;

public record DungeonRoom(
    String id,
    String triggerMarkerTag,
    double triggerRadius,
    AABB triggerBox,
    boolean isLockedArena,
    List<DungeonAction> onEnter,
    List<DungeonWave> waves,
    List<DungeonAction> onCleared
) {
    public DungeonRoom(
        String id,
        String triggerMarkerTag,
        double triggerRadius,
        AABB triggerBox,
        boolean isLockedArena,
        List<DungeonAction> onEnter,
        List<DungeonWave> waves,
        List<DungeonAction> onCleared
    ) {
        this.id = id != null ? id : "unnamed_room";
        this.triggerMarkerTag = triggerMarkerTag != null ? triggerMarkerTag : "";
        this.triggerRadius = triggerRadius > 0 ? triggerRadius : 10.0;
        this.triggerBox = triggerBox != null ? triggerBox : new AABB(0, 0, 0, 0, 0, 0);
        this.isLockedArena = isLockedArena;
        this.onEnter = onEnter != null ? onEnter : List.of();
        this.waves = waves != null ? waves : List.of();
        this.onCleared = onCleared != null ? onCleared : List.of();
    }

    public DungeonRoom(
        String id,
        AABB triggerBox,
        boolean isLockedArena,
        List<DungeonAction> onEnter,
        List<DungeonWave> waves,
        List<DungeonAction> onCleared
    ) {
        this(id, "", 10.0, triggerBox, isLockedArena, onEnter, waves, onCleared);
    }
}
