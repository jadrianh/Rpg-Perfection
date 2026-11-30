package com.rpg.client.temperature;

import com.rpg.RpgPerfection;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class TemperatureClientEffects {
    private static final Identifier HEAT_BLUR = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "post_effect/heat_blur");
    private static boolean active = false;

    private TemperatureClientEffects() {
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                if (active) {
                    client.gameRenderer.getRequestedPostEffects().remove(HEAT_BLUR);
                    active = false;
                }
                return;
            }
            float t = TemperatureClientState.get();
            java.util.List<net.minecraft.resources.Identifier> requested = client.gameRenderer.getRequestedPostEffects();
            if (t >= 60f) {
                if (!requested.contains(HEAT_BLUR)) {
                    requested.add(HEAT_BLUR);
                }
                active = true;
            } else {
                requested.remove(HEAT_BLUR);
                active = false;
            }
        });
    }
}