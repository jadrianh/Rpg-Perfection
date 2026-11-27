package com.rpg.client.netcode;

import com.rpg.client.ui.dungeon.DungeonTerminalScreen;
import com.rpg.dungeon.network.OpenDungeonTerminalS2CPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ClientDungeonNetcode {

    private ClientDungeonNetcode() {}

    public static void registerReceivers() {
        ClientPlayNetworking.registerGlobalReceiver(OpenDungeonTerminalS2CPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                context.client().gui.setScreen(new DungeonTerminalScreen(payload));
            });
        });
    }
}
