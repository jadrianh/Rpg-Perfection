package com.rpg.dungeon.data;

import java.util.List;

public record BossUnlockRequirementGroup(
    Mode mode,
    List<DungeonRequirement> requirements
) {
    public enum Mode {
        ALL,
        ANY
    }

    public static final BossUnlockRequirementGroup EMPTY = new BossUnlockRequirementGroup(Mode.ALL, List.of());
}
