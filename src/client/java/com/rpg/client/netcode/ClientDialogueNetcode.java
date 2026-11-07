package com.rpg.client.netcode;

import com.rpg.client.ui.dialogue.DialoguePlayScreen;
import com.rpg.client.ui.editor.DialogueEditorScreen;
import com.rpg.client.ui.editor.NpcDirectoryScreen;
import com.rpg.client.ui.editor.NpcEditorScreen;
import com.rpg.client.ui.editor.NpcSpawnScreen;
import com.rpg.netcode.Payloads;
import com.rpg.system.dialogue.DialogueTree;
import com.rpg.system.dialogue.DialogueTreeManager;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screens.Screen;

public final class ClientDialogueNetcode {

    private ClientDialogueNetcode() {}

    public static void registerReceivers() {
        // Receptor para abrir el diálogo del NPC
        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenDialoguePlayPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                DialogueTree tree = DialogueTreeManager.fromJson(payload.treeJson());
                if (tree == null) {
                    tree = new DialogueTree(payload.treeId(), payload.speakerName());
                    DialogueTreeManager.validateAndClean(tree);
                }

                context.client().gui.setScreen(new DialoguePlayScreen(
                    payload.entityId(),
                    payload.speakerName(),
                    payload.speakerTitle(),
                    tree,
                    payload.startNodeId()
                ));
            });
        });

        // Receptor para abrir el editor de configuración del NPC
        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenNpcEditorPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                context.client().gui.setScreen(new NpcEditorScreen(payload));
            });
        });

        // Receptor para abrir el spawner de NPCs con coordenadas del bloque
        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenNpcSpawnerPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                context.client().gui.setScreen(new NpcSpawnScreen(payload));
            });
        });

        // Receptor para abrir el directorio de NPCs
        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenNpcDirectoryPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                context.client().gui.setScreen(new NpcDirectoryScreen(payload.npcs()));
            });
        });

        // Receptor para abrir el menú de tumbas activas
        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenGravestonesScreenPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                context.client().gui.setScreen(new com.rpg.client.ui.gravestone.GravestonesScreen(payload.graves()));
            });
        });

        // Receptor para animación y efectos del Totem of Keeping
        ClientPlayNetworking.registerGlobalReceiver(Payloads.TotemActivatedPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                var mc = context.client();
                if (mc.player != null) {
                    mc.player.displayItemActivation(new net.minecraft.world.item.ItemStack(com.rpg.item.RpgItems.TOTEM_OF_KEEPING));
                    mc.particleEngine.createTrackingEmitter(mc.player, net.minecraft.core.particles.ParticleTypes.TOTEM_OF_UNDYING, 30);
                    if (mc.level != null) {
                        mc.level.playLocalSound(
                            mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                            net.minecraft.sounds.SoundEvents.TOTEM_USE,
                            mc.player.getSoundSource(),
                            1.0f, 1.0f, false
                        );
                    }
                }
            });
        });

        // Receptor para abrir pantallas genéricas por identificador
        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenScreenPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                if ("npc_create".equalsIgnoreCase(payload.screenId())) {
                    context.client().gui.setScreen(new NpcSpawnScreen());
                } else if ("gravestones".equalsIgnoreCase(payload.screenId())) {
                    context.client().gui.setScreen(new com.rpg.client.ui.gravestone.GravestonesScreen(java.util.List.of()));
                }
            });
        });

        // Receptor para sincronización del balance de esmeraldas
        ClientPlayNetworking.registerGlobalReceiver(Payloads.SyncBalancePayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                com.rpg.client.economy.ClientBankData.setBalance(payload.balance());
            });
        });

        // Receptor para abrir el editor visual de árboles de diálogo
        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenDialogueEditorPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                DialogueTree tree = DialogueTreeManager.fromJson(payload.treeJson());
                if (tree == null) {
                    tree = new DialogueTree(payload.treeId(), "Diálogo: " + payload.treeId());
                    DialogueTreeManager.validateAndClean(tree);
                }

                Screen current = context.client().gui.screen();
                context.client().gui.setScreen(new DialogueEditorScreen(tree, current));
            });
        });

        // Receptor para feedback de guardado del árbol
        ClientPlayNetworking.registerGlobalReceiver(Payloads.DialogueTreeSavedPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                if (context.client().gui.screen() instanceof DialogueEditorScreen editorScreen) {
                    editorScreen.onSaveResult(payload.success(), payload.message());
                }
            });
        });

        // Receptores para el sistema de Comercio / Tienda
        ClientPlayNetworking.registerGlobalReceiver(Payloads.SyncShopDataPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                var mc = context.client();
                if (mc.player != null && mc.player.containerMenu instanceof com.rpg.shop.menu.ShopMenu menu) {
                    menu.setShopData(payload.shopId(), payload.title(), payload.trades(), payload.unlockedSlots());
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(Payloads.ShopSyncUnlocksPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                var mc = context.client();
                if (mc.player != null && mc.player.containerMenu instanceof com.rpg.shop.menu.ShopMenu menu) {
                    menu.updateUnlockedSlots(payload.unlockedSlots());
                }
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenShopEditorPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                Screen current = context.client().gui.screen();
                context.client().gui.setScreen(new com.rpg.client.ui.editor.ShopEditorScreen(payload.shopId(), payload.title(), payload.trades(), current));
            });
        });

        // Receptor para abrir el guardarropa / probador de mochilas
        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenBackpackCustomisePayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                context.client().gui.setScreen(new com.rpg.client.ui.backpack.BackpackCustomiseScreen(
                    payload.currentCosmetic(),
                    payload.unlockedCosmetics(),
                    payload.progressMap()
                ));
            });
        });
    }
}
