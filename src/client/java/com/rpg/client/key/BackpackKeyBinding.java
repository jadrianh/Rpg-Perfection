package com.rpg.client.key;

import com.mojang.blaze3d.platform.InputConstants;
import com.rpg.RpgPerfection;
import com.rpg.netcode.Payloads;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class BackpackKeyBinding {

    public static KeyMapping OPEN_BACKPACK;

    private BackpackKeyBinding() {}

    public static void init() {
        OPEN_BACKPACK = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.rpg-perfection.open_backpack",
            InputConstants.KEY_B,
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack"))
        ));
    }

    public static void clientTick(Minecraft mc) {
        if (mc.player == null || mc.gui.screen() != null) {
            return;
        }

        while (OPEN_BACKPACK.consumeClick()) {
            if (mc.player instanceof com.rpg.inventory.artifact.IArtifactHolder holder) {
                var inv = holder.rpg$getArtifactInventory();
                if (inv != null && inv.hasSatchel()) {
                    continue; // No enviar solicitud de mochila si el jugador porta una bolsa
                }
            }
            ClientPlayNetworking.send(new Payloads.OpenEquippedBackpackPayload());
        }
    }
}
