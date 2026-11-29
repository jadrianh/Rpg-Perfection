package com.rpg.world;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class MaintenanceManager {
    private MaintenanceManager() {}

    public static boolean isEnabled(ServerLevel level) {
        MaintenanceSavedData data = MaintenanceSavedData.get(level);
        return data != null && data.isEnabled();
    }

    public static String getReason(ServerLevel level) {
        MaintenanceSavedData data = MaintenanceSavedData.get(level);
        return data != null ? data.getReason() : MaintenanceSavedData.DEFAULT_REASON;
    }

    public static void setEnabled(ServerLevel level, boolean enabled, String reason) {
        MaintenanceSavedData data = MaintenanceSavedData.get(level);
        if (data == null) return;
        data.setEnabled(enabled);
        if (reason != null && !reason.isBlank()) {
            data.setReason(reason);
        }
        if (enabled) {
            Component msg = Component.literal("§6§lMantenimiento: §r§c" + data.getReason());
            for (ServerPlayer p : level.getServer().getPlayerList().getPlayers()) {
                if (!level.getServer().getPlayerList().isOp(new net.minecraft.server.players.NameAndId(p.getUUID(), p.getName().getString()))) {
                    p.connection.disconnect(msg);
                }
            }
        }
    }
}