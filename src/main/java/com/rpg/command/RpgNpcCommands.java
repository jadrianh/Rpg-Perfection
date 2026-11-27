package com.rpg.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.rpg.RpgPerfection;
import com.rpg.entity.npc.NpcManager;
import com.rpg.item.RpgItems;
import com.rpg.netcode.Payloads;
import com.rpg.system.dialogue.DialogueTree;
import com.rpg.system.dialogue.DialogueTreeManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class RpgNpcCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        RpgPerfection.LOGGER.info("Iniciando despacho de nodos para /npc en Brigadier...");

        var root = Commands.literal("npc")
            // Comando de prueba directo sin validaciones
            .then(Commands.literal("test")
                .executes(context -> {
                    context.getSource().sendSuccess(() -> Component.literal("§a[RPG] El sistema de comandos /npc esta respondiendo correctamente."), false);
                    return 1;
                })
            )
            // /npc axe
            .then(Commands.literal("axe")
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    player.getInventory().add(new ItemStack(RpgItems.NPC_AXE));
                    context.getSource().sendSuccess(() -> Component.literal("§aHacha de administracion agregada al inventario."), false);
                    return 1;
                })
            )
            // /npc create
            .then(Commands.literal("create")
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    ServerPlayNetworking.send(player, new Payloads.OpenScreenPayload("npc_create"));
                    return 1;
                })
            )
            // /npc directory
            .then(Commands.literal("directory")
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    NpcManager.openDirectoryForPlayer(player);
                    return 1;
                })
            )
            .then(Commands.literal("list")
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    NpcManager.openDirectoryForPlayer(player);
                    return 1;
                })
            )
            // /npc edit <id>
            .then(Commands.literal("edit")
                .then(Commands.argument("id", StringArgumentType.string())
                    .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(NpcManager.getNpcs().keySet(), builder))
                    .executes(context -> {
                        ServerPlayer player = context.getSource().getPlayerOrException();
                        String id = StringArgumentType.getString(context, "id");
                        if (NpcManager.getNpcs().containsKey(id)) {
                            NpcManager.openEditorForPlayer(player, id);
                            return 1;
                        }
                        context.getSource().sendFailure(Component.literal("§cNo se encontro el NPC: " + id));
                        return 0;
                    })
                )
            )
            // /npc dialogue <treeId>
            .then(Commands.literal("dialogue")
                .then(Commands.argument("treeId", StringArgumentType.string())
                    .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(DialogueTreeManager.getAllTreeIds(), builder))
                    .executes(context -> {
                        ServerPlayer player = context.getSource().getPlayerOrException();
                        String treeId = StringArgumentType.getString(context, "treeId");
                        DialogueTree tree = DialogueTreeManager.getTree(treeId);
                        if (tree == null) {
                            tree = new DialogueTree(treeId, "Dialogo: " + treeId);
                            DialogueTreeManager.validateAndClean(tree);
                            DialogueTreeManager.saveTree(tree);
                        }
                        String json = DialogueTreeManager.toJson(tree);
                        ServerPlayNetworking.send(player, new Payloads.OpenDialogueEditorPayload(tree.getId(), json));
                        return 1;
                    })
                )
            )
            // /npc remove <id>
            .then(Commands.literal("remove")
                .then(Commands.argument("id", StringArgumentType.string())
                    .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(NpcManager.getNpcs().keySet(), builder))
                    .executes(context -> {
                        String id = StringArgumentType.getString(context, "id");
                        if (NpcManager.removeNpc(id)) {
                            context.getSource().sendSuccess(() -> Component.literal("§aNPC eliminado: " + id), true);
                            return 1;
                        }
                        context.getSource().sendFailure(Component.literal("§cNo se encontro el NPC: " + id));
                        return 0;
                    })
                )
            );

        // /npc shop [shopId]
        root.then(Commands.literal("shop")
            .executes(context -> {
                ServerPlayer player = context.getSource().getPlayerOrException();
                com.rpg.shop.ShopManager.openShop(player, "default");
                return 1;
            })
            .then(Commands.argument("shopId", StringArgumentType.string())
                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(com.rpg.shop.ShopManager.getAllShopIds(), builder))
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    String shopId = StringArgumentType.getString(context, "shopId");
                    com.rpg.shop.ShopManager.openShop(player, shopId);
                    return 1;
                })
            )
        );

        // /npc shopedit [shopId]
        root.then(Commands.literal("shopedit")
            .executes(context -> {
                ServerPlayer player = context.getSource().getPlayerOrException();
                var cfg = com.rpg.shop.ShopManager.getShop("default");
                ServerPlayNetworking.send(player, new Payloads.OpenShopEditorPayload(cfg.getId(), cfg.getTitle(), cfg.getTradesList()));
                return 1;
            })
            .then(Commands.argument("shopId", StringArgumentType.string())
                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(com.rpg.shop.ShopManager.getAllShopIds(), builder))
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    String shopId = StringArgumentType.getString(context, "shopId");
                    var cfg = com.rpg.shop.ShopManager.getShop(shopId);
                    ServerPlayNetworking.send(player, new Payloads.OpenShopEditorPayload(cfg.getId(), cfg.getTitle(), cfg.getTradesList()));
                    return 1;
                })
            )
        );

        dispatcher.register(root);
        RpgPerfection.LOGGER.info("Nodo /npc registrado exitosamente en el dispatcher.");
    }
}