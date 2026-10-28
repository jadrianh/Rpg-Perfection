package com.rpg.netcode;

import com.rpg.RpgPerfection;
import com.rpg.system.dialogue.DialogueTree;
import com.rpg.system.dialogue.DialogueTreeManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

public final class ServerDialogueNetcode {

    public static void registerReceivers() {
        // Ejecucion de acciones
        ServerPlayNetworking.registerGlobalReceiver(Payloads.ExecuteDialogueActionPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            String action = payload.actionId();
            if (action == null || action.isBlank()) return;

            context.server().execute(() -> {
                String act = action.trim();
                if (act.startsWith("screen:")) {
                    String screenId = act.substring(7).trim();
                    if ("gravestones".equalsIgnoreCase(screenId)) {
                        List<com.rpg.gravestone.GravestoneManager.GraveRecord> graves = com.rpg.gravestone.GravestoneManager.getGraves(player.getUUID());
                        List<Payloads.GraveSummary> summaries = new ArrayList<>();
                        for (int i = 0; i < graves.size(); i++) {
                            var g = graves.get(i);
                            summaries.add(new Payloads.GraveSummary(i, g.dimension(), g.x(), g.y(), g.z(), g.timestamp()));
                        }
                        ServerPlayNetworking.send(player, new Payloads.OpenGravestonesScreenPayload(summaries));
                    } else {
                        ServerPlayNetworking.send(player, new Payloads.OpenScreenPayload(screenId));
                    }
                } else if (act.startsWith("cmd:") || act.startsWith("/")) {
                    String command = act.startsWith("/") ? act.substring(1) : act.substring(4);
                    context.server().getCommands().performPrefixedCommand(player.createCommandSourceStack(), command.trim());
                } else {
                    RpgPerfection.LOGGER.warn("Accion de dialogo no reconocida: {}", act);
                }
            });
        });

        // Guardar arboles
        ServerPlayNetworking.registerGlobalReceiver(Payloads.SaveDialogueTreePayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                DialogueTree tree = DialogueTreeManager.fromJson(payload.treeJson());
                boolean ok = false;
                String msg;
                if (tree != null) {
                    ok = DialogueTreeManager.saveTree(tree);
                    msg = ok ? "Arbol guardado correctamente" : "Error al escribir archivo JSON";
                } else {
                    msg = "JSON invalido";
                }
                ServerPlayNetworking.send(player, new Payloads.DialogueTreeSavedPayload(ok, msg));
            });
        });

        // Solicitar lista
        ServerPlayNetworking.registerGlobalReceiver(Payloads.RequestDialogueListPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                List<DialogueTree> trees = DialogueTreeManager.getAllTrees();
                List<String> ids = new ArrayList<>();
                List<String> names = new ArrayList<>();
                for (DialogueTree t : trees) {
                    ids.add(t.getId());
                    names.add(t.getDisplayName());
                }
                ServerPlayNetworking.send(player, new Payloads.SendDialogueListPayload(ids, names));
            });
        });

        // Solicitar editor
        ServerPlayNetworking.registerGlobalReceiver(Payloads.RequestDialogueEditorPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                String treeId = payload.treeId();
                if (treeId == null || treeId.isBlank()) {
                    treeId = "dialogue_default";
                }
                DialogueTree tree = DialogueTreeManager.getTree(treeId);
                if (tree == null) {
                    tree = new DialogueTree(treeId, "Dialogo: " + treeId);
                    DialogueTreeManager.validateAndClean(tree);
                    DialogueTreeManager.saveTree(tree);
                }
                String json = DialogueTreeManager.toJson(tree);
                ServerPlayNetworking.send(player, new Payloads.OpenDialogueEditorPayload(tree.getId(), json));
            });
        });

        // Receptor para aplicar cambios guardados desde NpcEditorScreen
        ServerPlayNetworking.registerGlobalReceiver(Payloads.SaveNpcEditorPayload.TYPE, (payload, context) -> {
            context.server().execute(() -> {
                var entry = com.rpg.entity.npc.NpcManager.getNpcs().get(payload.npcId());
                if (entry != null) {
                    entry.setName(payload.name());
                    entry.setTitle(payload.title());
                    entry.setDialogueTreeId(payload.dialogueTreeId());
                    entry.setModel(payload.model());
                    entry.setTexture(payload.texture());
                    entry.setGroup(payload.group());
                    entry.setActivationRange(payload.activationRange());
                    entry.setScale(payload.scale());
                    entry.setYaw(payload.yaw());
                    entry.setLookAtPlayer(payload.lookAtPlayer());
                    entry.setInteractionSound(payload.interactionSound());

                    com.rpg.entity.npc.NpcManager.saveNpcs();

                    // Si la entidad vive en memoria, actualizar sus datos sincronizados inmediatamente
                    var liveEntity = com.rpg.entity.npc.NpcManager.getLiveEntity(payload.npcId());
                    if (liveEntity != null && liveEntity.isAlive()) {
                        liveEntity.setNpcName(payload.name());
                        liveEntity.setNpcTitle(payload.title());
                        liveEntity.setDialogueTreeId(payload.dialogueTreeId());
                        liveEntity.setModelId(payload.model());
                        liveEntity.setTextureId(payload.texture());
                        liveEntity.setNpcGroup(payload.group());
                        liveEntity.setCustomActivationRange(payload.activationRange());
                        liveEntity.setNpcScale(payload.scale());
                        liveEntity.setNpcYaw(payload.yaw());
                        liveEntity.setLookAtPlayer(payload.lookAtPlayer());
                        liveEntity.setInteractionSound(payload.interactionSound());
                    }
                }
            });
        });

        // Receptor para eliminar NPC desde el editor
        ServerPlayNetworking.registerGlobalReceiver(Payloads.DeleteNpcPayload.TYPE, (payload, context) -> {
            context.server().execute(() -> {
                com.rpg.entity.npc.NpcManager.removeNpc(payload.npcId());
            });
        });

        // Receptor para crear e instanciar un nuevo NPC en el mundo
        ServerPlayNetworking.registerGlobalReceiver(Payloads.SpawnNpcAtTargetPayload.TYPE, (payload, context) -> {
            var player = context.player();
            context.server().execute(() -> {
                var level = player.level();

                com.rpg.entity.npc.model.NpcConfigEntry entry = new com.rpg.entity.npc.model.NpcConfigEntry();
                entry.setId(payload.customId());
                entry.setName(payload.name());
                entry.setTitle(payload.title() != null ? payload.title() : "");
                entry.setDialogueTreeId(payload.dialogueTreeId());
                entry.setModel(payload.model());
                entry.setTexture(payload.texture());
                entry.setGroup(payload.group() != null ? payload.group() : "default");
                entry.setActivationRange(6);
                entry.setScale(payload.scale());
                entry.setYaw(payload.yaw());
                entry.setLookAtPlayer(payload.lookAtPlayer());
                entry.setInteractionSound(payload.interactionSound() != null ? payload.interactionSound() : "default");
                entry.setDimension(payload.dimension());
                entry.setX(payload.x());
                entry.setY(payload.y());
                entry.setZ(payload.z());

                com.rpg.entity.npc.NpcManager.addNpc(entry);

                com.rpg.entity.npc.NpcEntity entity = new com.rpg.entity.npc.NpcEntity(RpgPerfection.NPC_ENTITY, level);
                entity.setPos(payload.x(), payload.y(), payload.z());
                entity.setYRot(payload.yaw());
                entity.setYHeadRot(payload.yaw());

                entity.setNpcConfigId(payload.customId());
                entity.setNpcName(payload.name());
                entity.setNpcTitle(payload.title() != null ? payload.title() : "");
                entity.setDialogueTreeId(payload.dialogueTreeId());
                entity.setModelId(payload.model());
                entity.setTextureId(payload.texture());
                entity.setNpcScale(payload.scale());
                entity.setNpcYaw(payload.yaw());
                entity.setCustomActivationRange(6);
                entity.setLookAtPlayer(payload.lookAtPlayer());
                entity.setNpcGroup(payload.group() != null ? payload.group() : "default");
                entity.setInteractionSound(payload.interactionSound() != null ? payload.interactionSound() : "default");

                level.addFreshEntity(entity);
                com.rpg.entity.npc.NpcManager.registerLiveEntity(payload.customId(), entity);

                RpgPerfection.LOGGER.info("NPC creado y desplegado: {} en [{}, {}, {}]", payload.name(), payload.x(), payload.y(), payload.z());
            });
        });

        // Receptor para abrir el editor de un NPC solicitado desde el directorio
        ServerPlayNetworking.registerGlobalReceiver(Payloads.RequestNpcEditorPayload.TYPE, (payload, context) -> {
            var player = context.player();
            context.server().execute(() -> {
                com.rpg.entity.npc.NpcManager.openEditorForPlayer(player, payload.npcId());
            });
        });

        // Receptor para teletransportar al jugador a la ubicación de un NPC
        ServerPlayNetworking.registerGlobalReceiver(Payloads.TeleportToNpcPayload.TYPE, (payload, context) -> {
            var player = context.player();
            context.server().execute(() -> {
                var entry = com.rpg.entity.npc.NpcManager.getNpcs().get(payload.npcId());
                if (entry != null) {
                    var targetLevel = context.server().getLevel(
                        net.minecraft.resources.ResourceKey.create(
                            net.minecraft.core.registries.Registries.DIMENSION,
                            net.minecraft.resources.Identifier.parse(entry.getDimension())
                        )
                    );
                    if (targetLevel != null) {
                        player.teleportTo(targetLevel, entry.getX(), entry.getY(), entry.getZ(), java.util.Set.of(), entry.getYaw(), 0.0f, true);
                    }
                }
            });
        });

        // Receptor para solicitar balance de banco
        ServerPlayNetworking.registerGlobalReceiver(Payloads.RequestBalancePayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                com.rpg.economy.EmeraldBankManager.syncBalance(player);
            });
        });

        // Receptor para teletransportar a una tumba pagando 250 esmeraldas
        ServerPlayNetworking.registerGlobalReceiver(Payloads.RequestGraveTeleportPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                com.rpg.gravestone.GravestoneManager.teleportToGrave(player, payload.graveIndex());
            });
        });
    }
}
