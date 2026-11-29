package com.rpg.client.netcode;

import com.rpg.network.payload.BloodMoonSyncPayload;
import com.rpg.world.BloodMoonManager;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ClientBloodMoonNetcode {

    private ClientBloodMoonNetcode() {
    }

    public static void registerReceivers() {
        ClientPlayNetworking.registerGlobalReceiver(BloodMoonSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> BloodMoonManager.setClientActive(payload.active()));
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            BloodMoonManager.setClientActive(false);
        });
    }
}