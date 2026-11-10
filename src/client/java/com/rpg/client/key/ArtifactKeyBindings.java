package com.rpg.client.key;

import com.mojang.blaze3d.platform.InputConstants;
import com.rpg.RpgPerfection;
import com.rpg.api.artifact.ArtifactItem;
import com.rpg.client.render.zoom.SpyglassZoomHandler;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.network.payload.TriggerArtifactC2SPayload;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class ArtifactKeyBindings {

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "artifacts")
    );
    private static final KeyMapping[] KEY_MAPPINGS = new KeyMapping[4];
    private static final boolean[] KEY_DOWN_PREVIOUS = new boolean[4];

    private ArtifactKeyBindings() {}

    public static void init() {
        KEY_MAPPINGS[0] = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.rpg_artifacts.slot_0",
            InputConstants.KEY_Z,
            CATEGORY
        ));
        KEY_MAPPINGS[1] = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.rpg_artifacts.slot_1",
            InputConstants.KEY_X,
            CATEGORY
        ));
        KEY_MAPPINGS[2] = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.rpg_artifacts.slot_2",
            InputConstants.KEY_C,
            CATEGORY
        ));
        KEY_MAPPINGS[3] = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.rpg_artifacts.slot_3",
            InputConstants.KEY_V,
            CATEGORY
        ));
    }

    public static void clientTick(Minecraft mc) {
        if (mc.player == null || mc.gui.screen() != null || mc.player.isDeadOrDying()) {
            for (int i = 0; i < 4; i++) {
                if (KEY_DOWN_PREVIOUS[i]) {
                    KEY_DOWN_PREVIOUS[i] = false;
                    releaseSlot(mc, i);
                }
            }
            SpyglassZoomHandler.setZooming(false);
            return;
        }

        if (!(mc.player instanceof IArtifactHolder holder)) {
            return;
        }
        ArtifactInventory inv = holder.rpg$getArtifactInventory();
        if (inv == null) {
            return;
        }

        for (int i = 0; i < 4; i++) {
            while (KEY_MAPPINGS[i].consumeClick()) {
                // Descartar clicks encolados para evitar repeticiones del sistema operativo
            }
            boolean isDown = KEY_MAPPINGS[i].isDown();
            boolean wasDown = KEY_DOWN_PREVIOUS[i];

            if (isDown && !wasDown) {
                KEY_DOWN_PREVIOUS[i] = true;
                if (i < inv.getContainerSize()) {
                    ItemStack stack = inv.getItem(i);
                    ArtifactItem artifact = ArtifactItem.of(stack);
                    if (!stack.isEmpty() && artifact != null && artifact.hasActiveAbility(stack)) {
                        ClientPlayNetworking.send(new TriggerArtifactC2SPayload(i, TriggerArtifactC2SPayload.ACTION_PRESS));
                        if (stack.is(net.minecraft.world.item.Items.SPYGLASS)) {
                            SpyglassZoomHandler.setZooming(true);
                        }
                    }
                }
            } else if (!isDown && wasDown) {
                KEY_DOWN_PREVIOUS[i] = false;
                releaseSlot(mc, i);
            }
        }
    }

    private static void releaseSlot(Minecraft mc, int slotIndex) {
        if (mc.player instanceof IArtifactHolder holder) {
            ArtifactInventory inv = holder.rpg$getArtifactInventory();
            if (inv != null && slotIndex < inv.getContainerSize()) {
                ItemStack stack = inv.getItem(slotIndex);
                ArtifactItem artifact = ArtifactItem.of(stack);
                if (!stack.isEmpty() && artifact != null && artifact.hasActiveAbility(stack)) {
                    ClientPlayNetworking.send(new TriggerArtifactC2SPayload(slotIndex, TriggerArtifactC2SPayload.ACTION_RELEASE));
                    if (stack.is(net.minecraft.world.item.Items.SPYGLASS)) {
                        SpyglassZoomHandler.setZooming(false);
                    }
                } else {
                    SpyglassZoomHandler.setZooming(false);
                }
            }
        }
    }
}
