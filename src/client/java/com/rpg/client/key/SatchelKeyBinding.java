package com.rpg.client.key;

import com.mojang.blaze3d.platform.InputConstants;
import com.rpg.RpgPerfection;
import com.rpg.inventory.satchel.SatchelData;
import com.rpg.network.payload.ToggleSatchelC2SPayload;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class SatchelKeyBinding {

    public static KeyMapping TOGGLE_SATCHEL;

    private SatchelKeyBinding() {}

    public static void init() {
        TOGGLE_SATCHEL = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.rpg-perfection.toggle_satchel",
            InputConstants.KEY_B,
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "satchel"))
        ));
    }

    public static void clientTick(Minecraft mc) {
        if (mc.player == null || mc.gui.screen() != null) {
            return;
        }

        while (TOGGLE_SATCHEL.consumeClick()) {
            SatchelData data = SatchelData.get(mc.player);
            if (data != null && data.canAccess()) {
                boolean next = !data.isActive();
                data.setActive(next, true);
                ClientPlayNetworking.send(new ToggleSatchelC2SPayload(next));
            }
        }
    }
}
