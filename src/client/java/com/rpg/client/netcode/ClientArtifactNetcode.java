package com.rpg.client.netcode;

import com.rpg.client.combat.ClientRageState;
import com.rpg.client.key.ArtifactKeyBindings;
import com.rpg.client.render.zoom.SpyglassZoomHandler;
import com.rpg.client.state.ArtifactClientState;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.netcode.Payloads;
import com.rpg.network.payload.ArtifactCooldownSyncS2CPayload;
import com.rpg.network.payload.RageSyncS2CPayload;
import com.rpg.network.payload.SyncPresetDataS2CPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class ClientArtifactNetcode {

    private ClientArtifactNetcode() {}

    public static void registerReceivers() {
        ClientPlayNetworking.registerGlobalReceiver(Payloads.SyncArtifactInventoryPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player instanceof IArtifactHolder holder) {
                    ArtifactInventory inventory = holder.rpg$getArtifactInventory();
                    List<ItemStack> items = payload.items();
                    for (int i = 0; i < Math.min(inventory.getContainerSize(), items.size()); i++) {
                        inventory.setItem(i, items.get(i).copy());
                    }
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncPresetDataS2CPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                ArtifactClientState.setActivePresetIndex(payload.activeIndex());
                ArtifactClientState.setSwitchCooldownTicks(payload.switchCooldownTicks());
                ArtifactClientState.setCombatLockTicks(payload.combatLockTicks());
                Minecraft mc = Minecraft.getInstance();
                if (mc.player instanceof com.rpg.equipment.preset.IEquipmentPresetHolder holder) {
                    holder.rpg$getPresetManager().setActivePresetIndex(payload.activeIndex());
                }
            });
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ArtifactClientState.resetPresetSyncState();
        });

        ClientPlayNetworking.registerGlobalReceiver(ArtifactCooldownSyncS2CPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player instanceof IArtifactHolder holder) {
                    ArtifactInventory inventory = holder.rpg$getArtifactInventory();
                    inventory.setCooldown(payload.slotIndex(), payload.durationTicks());
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(RageSyncS2CPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                ClientRageState.update(payload);
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(com.rpg.network.payload.SatchelStatusS2CPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) {
                    com.rpg.inventory.satchel.SatchelData data = com.rpg.inventory.satchel.SatchelData.get(mc.player);
                    if (data != null) {
                        data.setActive(payload.enabled(), false);
                        data.setHotbarOffset(payload.offset());
                        mc.player.inventoryMenu.sendAllDataToRemote();
                    }
                }
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ArtifactClientState.clientTick();
            ClientRageState.clientTick();
        });
    }
}
