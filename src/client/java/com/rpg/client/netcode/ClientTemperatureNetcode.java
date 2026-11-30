package com.rpg.client.netcode;

import com.rpg.client.temperature.TemperatureClientState;
import com.rpg.network.payload.TemperatureSyncPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ClientTemperatureNetcode {
    private ClientTemperatureNetcode() {
    }

    public static void registerReceivers() {
        ClientPlayNetworking.registerGlobalReceiver(TemperatureSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> TemperatureClientState.set(payload.temperature()));
        });
    }
}