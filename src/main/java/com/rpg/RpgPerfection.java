package com.rpg;

import com.rpg.claim.event.ClaimProtectionEvents;
import com.rpg.command.BankCommand;
import com.rpg.command.BloodMoonCommand;
import com.rpg.command.ClaimCommand;import com.rpg.command.RpgNpcCommands;
import com.rpg.economy.EmeraldBankManager;
import com.rpg.entity.npc.NpcEntity;
import com.rpg.entity.npc.NpcManager;
import com.rpg.gravestone.GravestoneBlock;
import com.rpg.gravestone.GravestoneBlockEntity;
import com.rpg.gravestone.GravestoneManager;
import com.rpg.registry.ModBlockEntities;
import com.rpg.registry.ModBlocks;
import com.rpg.registry.ModEffects;
import com.rpg.registry.ModEntities;
import com.rpg.registry.ModItemGroups;
import com.rpg.registry.ModItems;
import com.rpg.registry.ModMenuTypes;
import com.rpg.registry.ModRecipeTypes;
import com.rpg.registry.ModSoundEvents;
import com.rpg.worldgen.CropGeneration;
import com.rpg.worldgen.BaobabGeneration;
import com.rpg.worldgen.PalmTreeGeneration;
import com.rpg.worldgen.TerrainDetailHandler;
import com.rpg.registry.ModFeatures;
import com.rpg.item.RpgItems;
import com.rpg.netcode.Payloads;
import com.rpg.netcode.ServerDialogueNetcode;
import com.rpg.network.VersionHandshake;
import com.rpg.network.payload.PresetRecoveryResultS2CPayload;
import com.rpg.network.payload.PresetSwitchResultS2CPayload;
import com.rpg.network.payload.RecoverPresetsC2SPayload;
import com.rpg.system.dialogue.DialogueTreeManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.Set;

public class RpgPerfection implements ModInitializer {
    public static final String MOD_ID = "rpg-perfection";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final ResourceKey<EntityType<?>> NPC_ENTITY_KEY = ResourceKey.create(
        Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(MOD_ID, "npc")
    );

    public static final EntityType<NpcEntity> NPC_ENTITY = Registry.register(
        BuiltInRegistries.ENTITY_TYPE,
        NPC_ENTITY_KEY,
        EntityType.Builder.<NpcEntity>of(NpcEntity::new, MobCategory.MISC)
            .sized(0.6f, 1.8f)
            .build(NPC_ENTITY_KEY)
    );

    public static final ResourceKey<Block> GRAVESTONE_BLOCK_KEY = ResourceKey.create(
        Registries.BLOCK,
        Identifier.fromNamespaceAndPath(MOD_ID, "gravestone")
    );

    public static final GravestoneBlock GRAVESTONE_BLOCK = Registry.register(
        BuiltInRegistries.BLOCK,
        GRAVESTONE_BLOCK_KEY,
        new GravestoneBlock(
            BlockBehaviour.Properties.of()
                .setId(GRAVESTONE_BLOCK_KEY)
                .destroyTime(-1.0f)
                .explosionResistance(3600000.0f)
                .pushReaction(PushReaction.IMMOVEABLE)
                .noOcclusion()
        )
    );

    public static final ResourceKey<BlockEntityType<?>> GRAVESTONE_BE_KEY = ResourceKey.create(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(MOD_ID, "gravestone")
    );

    public static final BlockEntityType<GravestoneBlockEntity> GRAVESTONE_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        GRAVESTONE_BE_KEY,
        new BlockEntityType<>(GravestoneBlockEntity::new, Set.of(GRAVESTONE_BLOCK))
    );

    @Override
    public void onInitialize() {
        LOGGER.info("Iniciando RPG Perfection...");
        VersionHandshake.register();
        com.rpg.config.RpgConfig.load();
        ModSoundEvents.init();
        com.rpg.caves.registry.IceCaveSounds.init();
        com.rpg.registry.ModAttributes.init();
        com.rpg.registry.ModDataComponents.init();
        ModEffects.init();
        com.rpg.registry.ModParticleTypes.init();
        com.rpg.registry.ModDecoratedPotPatterns.init();
        ModFeatures.init();
        ModBlocks.init();
        com.rpg.caves.registry.IceCaveBlocks.init();
        ModBlockEntities.init();
        ModRecipeTypes.init();
        ModMenuTypes.init();
        ModEntities.init();
        com.rpg.caves.registry.DesertCaveEntities.init();
        com.rpg.caves.registry.IceCaveEntities.init();
        ModItems.init();
        com.rpg.caves.registry.DesertCaveItems.init();
        com.rpg.caves.registry.IceCaveItems.init();
        RpgItems.init();
        ModItemGroups.init();
        com.rpg.equipment.armorset.ArmorSetRegistry.init();
        CropGeneration.init();
        BaobabGeneration.init();
        PalmTreeGeneration.init();
        TerrainDetailHandler.init();
        com.rpg.worldgen.RubyOreGeneration.init();
        com.rpg.worldgen.PlatinumOreGeneration.init();
        com.rpg.caves.worldgen.IceCaveGeneration.init();
        com.rpg.caves.worldgen.DesertCaveGeneration.init();
        com.rpg.caves.worldgen.structure.ModStructureTypes.init();
        FabricDefaultAttributeRegistry.register(NPC_ENTITY, NpcEntity.createAttributes());

        Payloads.registerCommon();
        com.rpg.cooking.recipe.GrillRecipeSyncPayload.registerServerSync();
        EmeraldBankManager.init();
        NpcManager.init();
        DialogueTreeManager.init();
        GravestoneManager.init();
        ServerDialogueNetcode.registerReceivers();
        com.rpg.dungeon.network.DungeonServerNetcode.registerReceivers();
        com.rpg.dungeon.session.DungeonSessionManager.init();
        com.rpg.entity.balloon.BalloonSpawnManager.init();
        com.rpg.treasure.world.TreasureChestSpawnManager.init();
        com.rpg.item.artifact.DecoyDummyManager.init();
        com.rpg.entity.goblin.GoblinPatrolManager.init();
        com.rpg.world.BloodMoonManager.init();
        com.rpg.handler.BloodMoonGameplayHandler.init();
        com.rpg.handler.BloodMoonSpawnHandler.init();
        com.rpg.handler.DifficultyCleanupHandler.init();
        com.rpg.temperature.TemperatureManager.init();
        com.rpg.temperature.TemperatureLootHandler.init();
        com.rpg.item.artifact.ArtifactLootHandler.init();
        com.rpg.handler.WanderingEyeFlockHandler.init();
        com.rpg.handler.SpawnTeleportHandler.init();

        // Manejo de muerte con Gravestones
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, damageSource, damageAmount) -> {
            if (entity instanceof ServerPlayer player) {
                // Si la regla keepInventory estÃ¡ habilitada, comportamiento vanilla prioritario
                if (Boolean.TRUE.equals(player.level().getGameRules().get(GameRules.KEEP_INVENTORY))) {
                    return true;
                }

                // Generar tumba y transferir inventario + 75% EXP
                GravestoneManager.handlePlayerDeath(player);
                return true; // Permitir que proceda la muerte de vanilla (con inventario ya vaciado hacia la tumba)
            }
            return true;
        });

        // Evento de racha de bajas para el Guante de Furia
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            com.rpg.equipment.artifact.rage.RageCombatManager.onLivingDeath(entity, damageSource);
        });

        // Ciclo de vida y persistencia de cuentas bancarias y artefactos
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            EmeraldBankManager.loadPlayer(player.getUUID());
            EmeraldBankManager.syncBalance(player);
            if (player instanceof com.rpg.inventory.artifact.IArtifactHolder holder) {
                var inv = holder.rpg$getArtifactInventory();
                java.util.List<net.minecraft.world.item.ItemStack> items = new java.util.ArrayList<>();
                for (int i = 0; i < inv.getContainerSize(); i++) {
                    items.add(inv.getItem(i).copy());
                }
                net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new com.rpg.netcode.Payloads.SyncArtifactInventoryPayload(items));
            }
            if (player instanceof com.rpg.equipment.preset.IEquipmentPresetHolder presetHolder) {
                presetHolder.rpg$getPresetManager().syncToClient(player);
            }
            if (player instanceof com.rpg.inventory.satchel.IHaveSatchelData satchelHolder) {
                var satchelData = satchelHolder.rpg$getSatchelData();
                if (satchelData != null) {
                    net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new com.rpg.network.payload.SatchelStatusS2CPayload(satchelData.isActive(), satchelData.getHotbarOffset()));
                }
            }
            com.rpg.world.BloodMoonManager.syncToPlayer(player);
        });

        net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            if (oldPlayer instanceof com.rpg.inventory.artifact.IArtifactHolder oldHolder && newPlayer instanceof com.rpg.inventory.artifact.IArtifactHolder newHolder) {
                newHolder.rpg$getArtifactInventory().copyFrom(oldHolder.rpg$getArtifactInventory());
                newHolder.rpg$copyCosmeticsFrom(oldHolder);
                if (alive) {
                    newHolder.rpg$getArtifactInventory().reapplyModifiers();
                }
            }
            if (oldPlayer instanceof com.rpg.inventory.satchel.IHaveSatchelData oldSatchel && newPlayer instanceof com.rpg.inventory.satchel.IHaveSatchelData newSatchel) {
                if (alive) {
                    newSatchel.rpg$getSatchelData().copyFrom(oldSatchel.rpg$getSatchelData());
                } else {
                    newSatchel.rpg$getSatchelData().getSatchelInventory().clearContent();
                    newSatchel.rpg$getSatchelData().setActive(false, false);
                }
            }
            if (oldPlayer instanceof com.rpg.equipment.preset.IEquipmentPresetHolder oldPresetHolder && newPlayer instanceof com.rpg.equipment.preset.IEquipmentPresetHolder newPresetHolder) {
                newPresetHolder.rpg$getPresetManager().copyFrom(oldPresetHolder.rpg$getPresetManager());
            }
            if (oldPlayer.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH) != null &&
                newPlayer.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH) != null) {
                var oldMax = oldPlayer.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
                var newMax = newPlayer.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
                var lifeMod = oldMax.getModifier(com.rpg.item.LifeCrystalItem.MODIFIER_ID);
                if (lifeMod != null) {
                    newMax.removeModifier(com.rpg.item.LifeCrystalItem.MODIFIER_ID);
                    newMax.addPermanentModifier(lifeMod);
                }
            }
            if (newPlayer instanceof ServerPlayer serverNewPlayer) {
                if (newPlayer instanceof com.rpg.equipment.preset.IEquipmentPresetHolder holder) {
                    holder.rpg$getPresetManager().syncToClient(serverNewPlayer);
                }
                if (newPlayer instanceof com.rpg.inventory.artifact.IArtifactHolder artHolder) {
                    java.util.List<ItemStack> artifactStacks = new java.util.ArrayList<>();
                    var inv = artHolder.rpg$getArtifactInventory();
                    for (int i = 0; i < inv.getContainerSize(); i++) {
                        artifactStacks.add(inv.getItem(i).copy());
                    }
                    net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(serverNewPlayer, new Payloads.SyncArtifactInventoryPayload(artifactStacks));
                }
            }
        });

        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(com.rpg.network.payload.SwitchPresetC2SPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                if (player instanceof com.rpg.equipment.preset.IEquipmentPresetHolder holder) {
                    var presetManager = holder.rpg$getPresetManager();
                    boolean cursorBefore = !player.containerMenu.getCarried().isEmpty();
                    var result = presetManager.switchPreset(player, payload.targetIndex());
                    ServerPlayNetworking.send(player, new PresetSwitchResultS2CPayload(result.ordinal(), payload.targetIndex()));
                    if (result != com.rpg.equipment.preset.EquipmentPresetManager.SwitchResult.SUCCESS) {
                        presetManager.syncToClient(player);
                    }
                    RpgPerfection.LOGGER.info(
                        "[Presets] intento jugador={} target={} activo={} combate={} cd={} cursorAntes={} resultado={}",
                        player.getName().getString(),
                        payload.targetIndex(),
                        presetManager.getActivePresetIndex(),
                        presetManager.getCombatLockTicks(),
                        presetManager.getSwitchCooldownTicks(),
                        cursorBefore,
                        result
                    );
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(RecoverPresetsC2SPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                if (player instanceof com.rpg.equipment.preset.IEquipmentPresetHolder holder) {
                    var presetManager = holder.rpg$getPresetManager();
                    var result = presetManager.recover(player, false);
                    ServerPlayNetworking.send(player, new PresetRecoveryResultS2CPayload(
                        result.cursorMoved(),
                        result.cursorBlocked(),
                        result.combatCleared(),
                        result.combatBlocked(),
                        result.cooldownCleared(),
                        result.rateLimited()
                    ));
                    RpgPerfection.LOGGER.info(
                        "[Presets] recuperacion jugador={} cursorMovido={} cursorBloqueado={} combateLimpiado={} combateBloqueado={} cdLimpiado={} limitado={}",
                        player.getName().getString(),
                        result.cursorMoved(),
                        result.cursorBlocked(),
                        result.combatCleared(),
                        result.combatBlocked(),
                        result.cooldownCleared(),
                        result.rateLimited()
                    );
                }
            });
        });

        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(com.rpg.network.payload.ToggleSatchelC2SPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                com.rpg.inventory.satchel.SatchelData data = com.rpg.inventory.satchel.SatchelData.get(player);
                if (data != null && data.canAccess()) {
                    data.setActive(payload.enabled(), true);
                    net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new com.rpg.network.payload.SatchelStatusS2CPayload(data.isActive(), data.getHotbarOffset()));
                    player.inventoryMenu.sendAllDataToRemote();
                    if (player.containerMenu != null && player.containerMenu != player.inventoryMenu) {
                        player.containerMenu.sendAllDataToRemote();
                    }
                }
            });
        });

        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(com.rpg.network.payload.SatchelOffsetUpdateC2SPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                com.rpg.inventory.satchel.SatchelData data = com.rpg.inventory.satchel.SatchelData.get(player);
                if (data != null) {
                    data.setHotbarOffset(payload.offset());
                    net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new com.rpg.network.payload.SatchelStatusS2CPayload(data.isActive(), data.getHotbarOffset()));
                    player.inventoryMenu.sendAllDataToRemote();
                    if (player.containerMenu != null && player.containerMenu != player.inventoryMenu) {
                        player.containerMenu.sendAllDataToRemote();
                    }
                }
            });
        });

        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(com.rpg.network.payload.TriggerArtifactC2SPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                if (player instanceof com.rpg.inventory.artifact.IArtifactHolder holder) {
                    var inv = holder.rpg$getArtifactInventory();
                    int slot = payload.slotIndex();
                    if (slot >= 0 && slot < inv.getContainerSize()) {
                        ItemStack stack = inv.getItem(slot);
                        com.rpg.api.artifact.ArtifactItem artifact = com.rpg.api.artifact.ArtifactItem.of(stack);
                        if (!stack.isEmpty() && artifact != null && artifact.hasActiveAbility(stack)) {
                            if (payload.actionType() == com.rpg.network.payload.TriggerArtifactC2SPayload.ACTION_PRESS) {
                                if (!inv.isCoolingDown(slot)) {
                                    artifact.onKeyTriggered(stack, player, slot);
                                }
                            } else if (payload.actionType() == com.rpg.network.payload.TriggerArtifactC2SPayload.ACTION_RELEASE) {
                                artifact.onKeyReleased(stack, player, slot);
                            }
                        }
                    }
                }
            });
        });

        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(Payloads.OpenEquippedBackpackPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                if (player.isAlive() && player instanceof com.rpg.inventory.artifact.IArtifactHolder holder) {
                    var inv = holder.rpg$getArtifactInventory();
                    if (inv != null) {
                        ItemStack backpack = inv.getItem(com.rpg.inventory.artifact.ArtifactInventory.BACK_SLOT);
                        if (!backpack.isEmpty() && backpack.getItem() instanceof com.rpg.item.BackpackItem) {
                            player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                                (containerId, playerInventory, p) -> new com.rpg.inventory.backpack.BackpackMenu(containerId, playerInventory, backpack, -1),
                                backpack.getHoverName()
                            ));
                            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER.value(), net.minecraft.sounds.SoundSource.PLAYERS, 0.85F, 1.1F);
                        } else {
                            if (!backpack.isEmpty() && backpack.getItem() instanceof com.rpg.item.SatchelItem) {
                                return; // Evitar mensaje de error de mochila si porta una bolsa
                            }
                            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("backpack.rpg-perfection.no_backpack_equipped").withStyle(net.minecraft.ChatFormatting.RED), true);
                        }
                    }
                }
            });
        });

        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(Payloads.OpenEquippedSatchelPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                if (player.isAlive()) {
                    var data = com.rpg.inventory.satchel.SatchelData.get(player);
                    if (data != null && data.canAccess()) {
                        ItemStack satchel = data.getSatchelStack();
                        player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                            (containerId, playerInventory, p) -> new com.rpg.inventory.satchel.SatchelMenu(containerId, playerInventory, data.getSatchelInventory(), satchel),
                            satchel.getHoverName()
                        ));
                    }
                }
            });
        });

        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(Payloads.ExtractFishtrapBaitPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                if (player.isAlive()) {
                    net.minecraft.core.BlockPos pos = payload.pos();
                    if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) < 64.0) {
                        net.minecraft.world.level.block.entity.BlockEntity be = player.level().getBlockEntity(pos);
                        if (be instanceof com.rpg.block.entity.FishtrapBlockEntity fishtrap) {
                            com.rpg.block.FishtrapBlock.extractBait(fishtrap, player.level(), pos, player);
                        }
                    }
                }
            });
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            EmeraldBankManager.unloadPlayer(handler.getPlayer().getUUID());
            com.rpg.temperature.TemperatureManager.onDisconnect(handler.getPlayer());
        });

        // Modo mantenimiento: bloquear entrada de no-ops
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            net.minecraft.server.level.ServerPlayer player = handler.getPlayer();
            net.minecraft.server.level.ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
            if (com.rpg.world.MaintenanceManager.isEnabled(level)) {
                if (!server.getPlayerList().isOp(new net.minecraft.server.players.NameAndId(player.getUUID(), player.getName().getString()))) {
                    player.connection.disconnect(net.minecraft.network.chat.Component.literal("§6§lMantenimiento\n§r§c" + com.rpg.world.MaintenanceManager.getReason(level)));
                } else {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§6[Mantenimiento] El servidor sigue en modo mantenimiento.").withStyle(net.minecraft.ChatFormatting.GOLD), false);
                }
            }
        });

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            Path worldDataDir = server.getWorldPath(LevelResource.ROOT).resolve("rpg_data");
            LOGGER.info("Inicializando almacenamiento de datos RPG en el mundo: {}", worldDataDir);
            EmeraldBankManager.setStorageDir(worldDataDir);
            NpcManager.setStorageDir(worldDataDir);
            GravestoneManager.setStorageDir(worldDataDir);
            com.rpg.shop.ShopManager.setStorageDir(worldDataDir);
            DialogueTreeManager.setStorageDir(worldDataDir);
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            LOGGER.info("Guardando y cerrando almacenamiento de datos RPG del mundo...");
            EmeraldBankManager.reset();
            NpcManager.reset();
            GravestoneManager.reset();
            com.rpg.shop.ShopManager.reset();
            DialogueTreeManager.reset();
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            RpgNpcCommands.register(dispatcher);
            BankCommand.register(dispatcher);
            ClaimCommand.register(dispatcher);
            BloodMoonCommand.register(dispatcher);
            com.rpg.command.MaintenanceCommand.register(dispatcher);
            com.rpg.command.PresetCommand.register(dispatcher);
            com.rpg.command.SpawnCommand.register(dispatcher);
        });

        // Inicializacion del sistema de protección de claims de territorio
        ClaimProtectionEvents.init();

        // Inicializacion del sistema de pickpocketing para comerciantes ambulantes
        com.rpg.system.backpack.TraderPickpocketManager.init();
        com.rpg.cosmetics.backpack.BackpackUnlockListeners.init();

        // Registro del DataPack loader de Mazmorras (SPEC-14)
        net.fabricmc.fabric.api.resource.v1.ResourceLoader.get(net.minecraft.server.packs.PackType.SERVER_DATA)
            .registerReloadListener(
                Identifier.fromNamespaceAndPath(MOD_ID, "dungeons_reloader"),
                new com.rpg.dungeon.loader.DungeonReloadListener()
            );
    }
}
