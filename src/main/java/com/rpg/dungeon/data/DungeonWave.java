package com.rpg.dungeon.data;

import java.util.List;

public record DungeonWave(
    int delayTicks,
    List<DungeonMobSpawn> spawns
) {
    public DungeonWave {
        if (spawns == null) spawns = List.of();
    }
}
