package com.rpg.client.netcode;

import com.rpg.client.combat.ClientRageState;
import com.rpg.client.key.ArtifactKeyBindings;
import com.rpg.client.render.zoom.SpyglassZoomHandler;
import com.rpg.client.state.ArtifactClientState;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.netcode.Payloads;
import com.rpg.network.payload.ArtifactCooldownSyncS2CPayload;
import com.rpg.network.payload.PresetRecoveryResultS2CPayload;
import com.rpg.network.payload.PresetSwitchResultS2CPayload;
import com.rpg.network.payload.RageSyncS2CPayload;
import com.rpg.network.payload.SyncPresetDataS2CPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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

        ClientPlayNetworking.registerGlobalReceiver(PresetSwitchResultS2CPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                Component message = buildSwitchResultMessage(payload);
                ArtifactClientState.showPresetFeedback(message, 60);
                pushToChatIfNotInventory(context.client(), message);
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(PresetRecoveryResultS2CPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                ArtifactClientState.setExpanded(true);
                Component message = buildRecoveryMessage(payload);
                ArtifactClientState.showPresetFeedback(message, 100);
                pushToChatIfNotInventory(context.client(), message);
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

    private static Component buildSwitchResultMessage(PresetSwitchResultS2CPayload payload) {
        var values = com.rpg.equipment.preset.EquipmentPresetManager.SwitchResult.values();
        if (payload.result() < 0 || payload.result() >= values.length) {
            return Component.translatable("rpg.preset.switch.failed").withStyle(ChatFormatting.RED);
        }
        return switch (values[payload.result()]) {
            case SUCCESS -> Component.translatable("rpg.preset.switch.success", payload.targetIndex() + 1)
                .withStyle(ChatFormatting.GREEN);
            case SAME_INDEX -> Component.translatable("rpg.preset.switch.same_index")
                .withStyle(ChatFormatting.YELLOW);
            case COMBAT_LOCKED -> combatLockedMessage();
            case COOLDOWN -> Component.translatable("rpg.preset.switch.blocked_cooldown")
                .withStyle(ChatFormatting.GOLD);
            case INVENTORY_FULL -> Component.translatable("rpg.preset.switch.inventory_full")
                .withStyle(ChatFormatting.RED);
            case INVALID_INDEX -> Component.translatable("rpg.preset.switch.failed")
                .withStyle(ChatFormatting.RED);
        };
    }

    private static Component buildRecoveryMessage(PresetRecoveryResultS2CPayload payload) {
        if (payload.rateLimited()) {
            return Component.translatable("rpg.preset.recover.rate_limited").withStyle(ChatFormatting.GRAY);
        }

        MutableComponent message = Component.empty();
        boolean empty = true;
        empty = appendRecoveryPart(message, empty, payload.cursorMoved(),
            "rpg.preset.recover.cursor_moved", ChatFormatting.GREEN);
        empty = appendRecoveryPart(message, empty, payload.cursorBlocked(),
            "rpg.preset.recover.cursor_blocked", ChatFormatting.RED);
        empty = appendRecoveryPart(message, empty, payload.combatCleared(),
            "rpg.preset.recover.combat_cleared", ChatFormatting.GREEN);
        if (payload.combatBlocked()) {
            if (!empty) {
                message.append(Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY));
            }
            message.append(combatLockedMessage());
            empty = false;
        }
        empty = appendRecoveryPart(message, empty, payload.cooldownCleared(),
            "rpg.preset.recover.cooldown_cleared", ChatFormatting.YELLOW);

        if (empty) {
            return Component.translatable("rpg.preset.recover.unchanged").withStyle(ChatFormatting.GRAY);
        }
        return message;
    }

    private static Component combatLockedMessage() {
        int ticks = ArtifactClientState.getCombatLockTicks();
        if (ticks <= 0) {
            return Component.translatable("rpg.preset.switch.blocked_combat").withStyle(ChatFormatting.RED);
        }
        int seconds = Math.max(1, (ticks + 19) / 20);
        return Component.translatable("rpg.preset.switch.blocked_combat_seconds", seconds)
            .withStyle(ChatFormatting.RED);
    }

    private static boolean appendRecoveryPart(
        MutableComponent message,
        boolean first,
        boolean condition,
        String key,
        ChatFormatting color
    ) {
        if (!condition) {
            return first;
        }
        if (!first) {
            message.append(Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY));
        }
        message.append(Component.translatable(key).withStyle(color));
        return false;
    }

    private static void pushToChatIfNotInventory(Minecraft mc, Component message) {
        if (mc.player == null) {
            return;
        }
        // El banner solo se dibuja dentro de InventoryScreen; en cualquier otra
        // pantalla, el chat es el canal de respaldo visible.
        if (!(mc.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen)) {
            mc.player.sendSystemMessage(message);
        }
    }
}
