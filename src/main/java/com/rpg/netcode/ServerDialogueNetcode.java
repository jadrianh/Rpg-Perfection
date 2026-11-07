package com.rpg.netcode;

import com.rpg.RpgPerfection;
import com.rpg.system.dialogue.DialogueTree;
import com.rpg.system.dialogue.DialogueTreeManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

public final class ServerDialogueNetcode {

    private static boolean hasAdminPermission(net.minecraft.server.MinecraftServer server, ServerPlayer player) {
        if (server == null || player == null) return false;
        return server.isSingleplayerOwner(player.nameAndId()) || server.getPlayerList().isOp(player.nameAndId());
    }

    public static void registerReceivers() {
        // Ejecucion de acciones con validacion autoritativa y proteccion anti-spoofing
        ServerPlayNetworking.registerGlobalReceiver(Payloads.ExecuteDialogueActionPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();

            context.server().execute(() -> {
                // 1. Validacion de Entidad y Distancia
                String authoritativeTreeId = payload.treeId();
                if (payload.entityId() >= 0) {
                    var entity = player.level().getEntity(payload.entityId());
                    if (entity == null) {
                        RpgPerfection.LOGGER.warn("Accion de dialogo rechazada: Entidad {} no encontrada para {}", payload.entityId(), player.getName().getString());
                        return;
                    }

                    if (entity instanceof com.rpg.entity.npc.NpcEntity npc) {
                        int range = npc.getCustomActivationRange();
                        if (range <= 0) range = 6;
                        double maxDist = range + 4.0;
                        if (player.distanceToSqr(npc) > maxDist * maxDist) {
                            RpgPerfection.LOGGER.warn("Accion de dialogo rechazada: Jugador {} fuera de rango del NPC {} ({})",
                                player.getName().getString(), npc.getNpcName(), payload.entityId());
                            return;
                        }
                        if (npc.getDialogueTreeId() != null && !npc.getDialogueTreeId().isBlank()) {
                            authoritativeTreeId = npc.getDialogueTreeId();
                        }
                    } else {
                        if (player.distanceToSqr(entity) > 100.0) {
                            return;
                        }
                    }
                } else {
                    // Previsualizacion desde el editor (entityId < 0) solo permitida a administradores
                    if (!hasAdminPermission(context.server(), player)) {
                        RpgPerfection.LOGGER.warn("Accion de dialogo rechazada: Jugador {} sin permisos intento ejecutar previsualizacion", player.getName().getString());
                        return;
                    }
                }

                // 2. Validacion Autoritativa del Arbol y Nodo en el Servidor
                if (authoritativeTreeId == null || authoritativeTreeId.isBlank()) {
                    return;
                }
                DialogueTree tree = DialogueTreeManager.getTree(authoritativeTreeId);
                if (tree == null) {
                    RpgPerfection.LOGGER.warn("Accion de dialogo rechazada: Arbol {} no encontrado en el servidor", authoritativeTreeId);
                    return;
                }

                var node = tree.getNode(payload.nodeId());
                if (node == null) {
                    RpgPerfection.LOGGER.warn("Accion de dialogo rechazada: Nodo {} no existe en arbol {}", payload.nodeId(), authoritativeTreeId);
                    return;
                }

                // 3. Resolucion autoritativa de la accion (ignora payload.actionId arbitrario del cliente)
                String actionToExecute = null;
                if (payload.optionId() != null && !payload.optionId().isBlank()) {
                    for (com.rpg.system.dialogue.DialogueOption opt : node.getResponses()) {
                        if (payload.optionId().equals(opt.getId())) {
                            actionToExecute = opt.getActionId();
                            break;
                        }
                    }
                    if (actionToExecute == null) {
                        RpgPerfection.LOGGER.warn("Accion de dialogo rechazada: Opcion {} no encontrada en nodo {}", payload.optionId(), payload.nodeId());
                        return;
                    }
                } else {
                    // Accion al entrar al nodo
                    actionToExecute = node.getActionId();
                }

                if (actionToExecute == null || actionToExecute.isBlank()) {
                    return;
                }

                // 4. Ejecucion controlada en el servidor
                String act = actionToExecute.trim();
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
                    } else if ("blacksmith".equalsIgnoreCase(screenId) || "forge".equalsIgnoreCase(screenId)) {
                        player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                            (containerId, playerInv, p) -> new com.rpg.blacksmith.menu.BlacksmithMenu(containerId, playerInv, com.rpg.blacksmith.menu.BlacksmithMenu.TAB_FORGE),
                            net.minecraft.network.chat.Component.translatable("gui.rpg-perfection.blacksmith")
                        ));
                    } else if ("salvage".equalsIgnoreCase(screenId)) {
                        player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                            (containerId, playerInv, p) -> new com.rpg.blacksmith.menu.BlacksmithMenu(containerId, playerInv, com.rpg.blacksmith.menu.BlacksmithMenu.TAB_SALVAGE),
                            net.minecraft.network.chat.Component.translatable("gui.rpg-perfection.blacksmith")
                        ));
                    } else if ("shop".equalsIgnoreCase(screenId) || screenId.startsWith("shop:")) {
                        String shopId = screenId.equalsIgnoreCase("shop") ? "default" : screenId.substring(5).trim();
                        com.rpg.shop.ShopManager.openShop(player, shopId);
                    } else if ("backpack_customise".equalsIgnoreCase(screenId) || "backpack_cosmetics".equalsIgnoreCase(screenId) || "wardrobe".equalsIgnoreCase(screenId)) {
                        openBackpackCustomise(player);
                    } else {
                        ServerPlayNetworking.send(player, new Payloads.OpenScreenPayload(screenId));
                    }
                } else if (act.equalsIgnoreCase("backpack_customise") || act.equalsIgnoreCase("wardrobe")) {
                    openBackpackCustomise(player);
                } else if (act.startsWith("shop:")) {
                    String shopId = act.substring(5).trim();
                    com.rpg.shop.ShopManager.openShop(player, shopId);
                } else {
                    RpgPerfection.LOGGER.warn("Accion de dialogo no reconocida: {}", act);
                }
            });
        });

        // Guardar arboles
        ServerPlayNetworking.registerGlobalReceiver(Payloads.SaveDialogueTreePayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            if (!hasAdminPermission(context.server(), player)) {
                RpgPerfection.LOGGER.warn("Jugador sin permisos {} intento guardar arbol de dialogo", player.getName().getString());
                ServerPlayNetworking.send(player, new Payloads.DialogueTreeSavedPayload(false, "Permisos insuficientes."));
                return;
            }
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
            if (!hasAdminPermission(context.server(), player)) return;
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
            if (!hasAdminPermission(context.server(), player)) return;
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
            ServerPlayer player = context.player();
            if (!hasAdminPermission(context.server(), player)) return;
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
                    entry.setPitch(payload.pitch());
                    entry.setLookAtPlayer(payload.lookAtPlayer());
                    entry.setNameplateMode(payload.nameplateMode());
                    entry.setNoGravity(payload.noGravity());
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
                        liveEntity.setNpcPitch(payload.pitch());
                        liveEntity.setLookAtPlayer(payload.lookAtPlayer());
                        liveEntity.setNameplateMode(payload.nameplateMode());
                        liveEntity.setNoGravity(payload.noGravity());
                        liveEntity.setInteractionSound(payload.interactionSound());
                    }
                }
            });
        });

        // Receptor para eliminar NPC desde el editor
        ServerPlayNetworking.registerGlobalReceiver(Payloads.DeleteNpcPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            if (!hasAdminPermission(context.server(), player)) return;
            context.server().execute(() -> {
                com.rpg.entity.npc.NpcManager.removeNpc(payload.npcId());
            });
        });

        // Receptor para crear e instanciar un nuevo NPC en el mundo
        ServerPlayNetworking.registerGlobalReceiver(Payloads.SpawnNpcAtTargetPayload.TYPE, (payload, context) -> {
            var player = context.player();
            if (!hasAdminPermission(context.server(), player)) return;
            context.server().execute(() -> {
                var level = player.level();

                String npcId = payload.customId();
                if (npcId == null || npcId.isBlank()) {
                    npcId = java.util.UUID.randomUUID().toString();
                }

                String treeId = payload.dialogueTreeId();
                if (treeId == null || treeId.isBlank() || "dialogue_default".equals(treeId)) {
                    treeId = npcId + "_tree";
                }

                // Asegurar que el árbol desacoplado existe en disco para este NPC
                DialogueTree tree = DialogueTreeManager.getTree(treeId);
                if (tree == null) {
                    String npcDisplayName = (payload.name() != null && !payload.name().isBlank()) ? payload.name() : "NPC";
                    tree = new DialogueTree(treeId, "Diálogo: " + npcDisplayName);
                    com.rpg.system.dialogue.DialogueNodeData root = new com.rpg.system.dialogue.DialogueNodeData("start", "¡Hola! Soy " + npcDisplayName + ", ¿en qué puedo ayudarte?", 120, 100);
                    root.addResponse(new com.rpg.system.dialogue.DialogueOption("opt_exit", "Adiós.", "[EXIT]"));
                    tree.getNodes().put("start", root);
                    tree.setRootNodeId("start");
                    DialogueTreeManager.saveTree(tree);
                }

                com.rpg.entity.npc.model.NpcConfigEntry entry = new com.rpg.entity.npc.model.NpcConfigEntry();
                entry.setId(npcId);
                entry.setName(payload.name());
                entry.setTitle(payload.title() != null ? payload.title() : "");
                entry.setDialogueTreeId(treeId);
                entry.setModel(payload.model());
                entry.setTexture(payload.texture());
                entry.setGroup(payload.group() != null ? payload.group() : "default");
                entry.setActivationRange(payload.activationRange());
                entry.setScale(payload.scale());
                entry.setYaw(payload.yaw());
                entry.setPitch(payload.pitch());
                entry.setLookAtPlayer(payload.lookAtPlayer());
                entry.setNameplateMode(payload.nameplateMode());
                entry.setNoGravity(payload.noGravity());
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
                entity.setXRot(payload.pitch());

                entity.setNpcConfigId(npcId);
                entity.setNpcName(payload.name());
                entity.setNpcTitle(payload.title() != null ? payload.title() : "");
                entity.setDialogueTreeId(treeId);
                entity.setModelId(payload.model());
                entity.setTextureId(payload.texture());
                entity.setNpcScale(payload.scale());
                entity.setNpcYaw(payload.yaw());
                entity.setNpcPitch(payload.pitch());
                entity.setCustomActivationRange(payload.activationRange());
                entity.setLookAtPlayer(payload.lookAtPlayer());
                entity.setNameplateMode(payload.nameplateMode());
                entity.setNoGravity(payload.noGravity());
                entity.setNpcGroup(payload.group() != null ? payload.group() : "default");
                entity.setInteractionSound(payload.interactionSound() != null ? payload.interactionSound() : "default");

                level.addFreshEntity(entity);
                com.rpg.entity.npc.NpcManager.registerLiveEntity(npcId, entity);

                RpgPerfection.LOGGER.info("NPC creado y desplegado: {} ({}) en [{}, {}, {}]", payload.name(), npcId, payload.x(), payload.y(), payload.z());
            });
        });

        // Receptor para abrir el editor de un NPC solicitado desde el directorio
        ServerPlayNetworking.registerGlobalReceiver(Payloads.RequestNpcEditorPayload.TYPE, (payload, context) -> {
            var player = context.player();
            if (!hasAdminPermission(context.server(), player)) return;
            context.server().execute(() -> {
                com.rpg.entity.npc.NpcManager.openEditorForPlayer(player, payload.npcId());
            });
        });

        // Receptor para teletransportar al jugador a la ubicación de un NPC
        ServerPlayNetworking.registerGlobalReceiver(Payloads.TeleportToNpcPayload.TYPE, (payload, context) -> {
            var player = context.player();
            if (!hasAdminPermission(context.server(), player)) return;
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

        // Receptor para cambio de pestaña en la Forja / Desguace
        ServerPlayNetworking.registerGlobalReceiver(Payloads.SwitchBlacksmithTabPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                if (player.containerMenu instanceof com.rpg.blacksmith.menu.BlacksmithMenu menu) {
                    menu.setActiveTab(payload.tabIndex());
                }
            });
        });

        // Receptor para ejecutar la acción de desguace
        ServerPlayNetworking.registerGlobalReceiver(Payloads.ExecuteSalvagePayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                if (player.containerMenu instanceof com.rpg.blacksmith.menu.BlacksmithMenu menu) {
                    menu.executeSalvage(player);
                }
            });
        });

        // Receptores para el sistema de Comercio / Tienda
        ServerPlayNetworking.registerGlobalReceiver(Payloads.ShopBuyPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                com.rpg.shop.ShopManager.buy(player, payload.shopId(), payload.slotIndex());
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(Payloads.ShopSellPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                com.rpg.shop.ShopManager.sell(player, payload.shopId(), payload.slotIndex(), payload.sellAll());
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(Payloads.ShopUnlockPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                com.rpg.shop.ShopManager.unlock(player, payload.shopId(), payload.slotIndex());
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(Payloads.RequestOpenShopEditorPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            if (!hasAdminPermission(context.server(), player)) return;
            context.server().execute(() -> {
                var cfg = com.rpg.shop.ShopManager.getShop(payload.shopId());
                ServerPlayNetworking.send(player, new Payloads.OpenShopEditorPayload(cfg.getId(), cfg.getTitle(), cfg.getTradesList()));
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(Payloads.SaveShopConfigPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            if (!hasAdminPermission(context.server(), player)) return;
            context.server().execute(() -> {
                var cfg = com.rpg.shop.ShopManager.getShop(payload.shopId());
                cfg.setTitle(payload.title());
                cfg.setTradesFromList(payload.trades());
                com.rpg.shop.ShopManager.saveShop(cfg);
                RpgPerfection.LOGGER.info("Tienda {} actualizada y guardada en disco por {}", payload.shopId(), player.getName().getString());
            });
        });

        // Receptor para seleccionar y equipar un cosmético de mochila
        ServerPlayNetworking.registerGlobalReceiver(Payloads.SelectBackpackCosmeticPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                net.minecraft.resources.Identifier cosmetic = com.rpg.cosmetics.backpack.BackpackCosmetics.normalize(payload.cosmetic());
                if (player instanceof com.rpg.inventory.artifact.IArtifactHolder holder) {
                    net.minecraft.world.item.ItemStack backpack = holder.rpg$getEquippedBackpack();
                    boolean isEquippedSlot = true;
                    if (backpack.isEmpty()) {
                        if (player.getMainHandItem().getItem() instanceof com.rpg.item.BackpackItem) {
                            backpack = player.getMainHandItem();
                            isEquippedSlot = false;
                        } else if (player.getOffhandItem().getItem() instanceof com.rpg.item.BackpackItem) {
                            backpack = player.getOffhandItem();
                            isEquippedSlot = false;
                        }
                    }

                    if (!backpack.isEmpty() && backpack.getItem() instanceof com.rpg.item.BackpackItem) {
                        if (!holder.rpg$isCosmeticUnlocked(cosmetic) && !player.isCreative()) {
                            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("backpack.rpg-perfection.cannot_equip").withStyle(net.minecraft.ChatFormatting.RED), true);
                            return;
                        }
                        com.rpg.item.BackpackItem.setCosmetic(backpack, cosmetic);
                        if (isEquippedSlot && holder.rpg$getArtifactInventory() != null) {
                            holder.rpg$getArtifactInventory().setItem(com.rpg.inventory.artifact.ArtifactInventory.BACK_SLOT, backpack);
                            holder.rpg$getArtifactInventory().setChanged();
                        }
                        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER.value(), net.minecraft.sounds.SoundSource.PLAYERS, 0.85F, 1.1F);
                        player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("gui.rpg-perfection.backpack.cosmetic_equipped", com.rpg.cosmetics.backpack.BackpackCosmetics.getDisplayName(cosmetic)).withStyle(net.minecraft.ChatFormatting.GREEN), true);
                    }
                }
            });
        });
    }

    private static void openBackpackCustomise(ServerPlayer player) {
        if (player instanceof com.rpg.inventory.artifact.IArtifactHolder holder) {
            net.minecraft.world.item.ItemStack backpack = holder.rpg$getEquippedBackpack();
            if (backpack.isEmpty()) {
                if (player.getMainHandItem().getItem() instanceof com.rpg.item.BackpackItem) {
                    backpack = player.getMainHandItem();
                } else if (player.getOffhandItem().getItem() instanceof com.rpg.item.BackpackItem) {
                    backpack = player.getOffhandItem();
                }
            }
            if (!backpack.isEmpty() && backpack.getItem() instanceof com.rpg.item.BackpackItem) {
                net.minecraft.resources.Identifier currentCosmetic = com.rpg.item.BackpackItem.getCosmetic(backpack);
                java.util.List<net.minecraft.resources.Identifier> unlocked;
                if (player.isCreative()) {
                    unlocked = new java.util.ArrayList<>(com.rpg.cosmetics.backpack.BackpackCosmetics.ALL);
                } else {
                    unlocked = new java.util.ArrayList<>(holder.rpg$getUnlockedCosmetics());
                }
                java.util.Map<net.minecraft.resources.Identifier, Integer> progress = new java.util.HashMap<>();
                for (net.minecraft.resources.Identifier id : com.rpg.cosmetics.backpack.BackpackCosmetics.ALL) {
                    progress.put(id, holder.rpg$getCosmeticProgress(id));
                }
                ServerPlayNetworking.send(player, new Payloads.OpenBackpackCustomisePayload(currentCosmetic, unlocked, progress));
            } else {
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("gui.rpg-perfection.backpack.no_backpack_equipped").withStyle(net.minecraft.ChatFormatting.RED), true);
            }
        }
    }
}
