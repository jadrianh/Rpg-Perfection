package com.rpg.dungeon.data;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;

public record DungeonAction(
    String type,
    String markerTag,
    BlockState blockState,
    Identifier entityType,
    int count,
    String targetKey,
    float baseHealth,
    Component title,
    Component subtitle,
    Identifier sound,
    float volume,
    float pitch
) {
    public static DungeonAction lockDoor(String markerTag, BlockState blockState) {
        return new DungeonAction("lock_door", markerTag, blockState, null, 0, "", 0f, null, null, null, 1f, 1f);
    }

    public static DungeonAction unlockDoor(String markerTag) {
        return new DungeonAction("unlock_door", markerTag, null, null, 0, "", 0f, null, null, null, 1f, 1f);
    }

    public static DungeonAction spawnBoss(Identifier bossType, String markerTag, float baseHealth) {
        return new DungeonAction("spawn_boss", markerTag, null, bossType, 1, "", baseHealth, null, null, null, 1f, 1f);
    }

    public static DungeonAction spawnEntity(Identifier entityType, String markerTag, int count, String targetKey) {
        return new DungeonAction("spawn_entity", markerTag, null, entityType, count, targetKey != null ? targetKey : "", 0f, null, null, null, 1f, 1f);
    }

    public static DungeonAction sendTitle(Component title, Component subtitle) {
        return new DungeonAction("send_title", "", null, null, 0, "", 0f, title, subtitle, null, 1f, 1f);
    }

    public static DungeonAction playSound(Identifier sound, float volume, float pitch) {
        return new DungeonAction("play_sound", "", null, null, 0, "", 0f, null, null, sound, volume, pitch);
    }

    public static DungeonAction openExitPortal(String markerTag) {
        return new DungeonAction("open_exit_portal", markerTag, null, null, 0, "", 0f, null, null, null, 1f, 1f);
    }
}
