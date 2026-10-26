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
                    ServerPlayNetworking.send(player, new Payloads.OpenScreenPayload(screenId));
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

        // Eliminar arbol
        ServerPlayNetworking.registerGlobalReceiver(Payloads.DeleteDialogueTreePayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                DialogueTreeManager.deleteTree(payload.treeId());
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
    }
}