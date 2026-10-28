package com.rpg;

import com.rpg.command.BankCommand;
import com.rpg.command.RpgNpcCommands;
import com.rpg.economy.EmeraldBankManager;
import com.rpg.entity.npc.NpcEntity;
import com.rpg.entity.npc.NpcManager;
import com.rpg.item.RpgItems;
import com.rpg.netcode.Payloads;
import com.rpg.netcode.ServerDialogueNetcode;
import com.rpg.system.dialogue.DialogueTreeManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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

    @Override
    public void onInitialize() {
        LOGGER.info("Iniciando RPG Perfection...");
        RpgItems.init();
        FabricDefaultAttributeRegistry.register(NPC_ENTITY, NpcEntity.createAttributes());

        Payloads.registerCommon();
        EmeraldBankManager.init();
        NpcManager.init();
        DialogueTreeManager.init();
        ServerDialogueNetcode.registerReceivers();

        // Ciclo de vida y persistencia de cuentas bancarias
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            EmeraldBankManager.loadPlayer(handler.getPlayer().getUUID());
            EmeraldBankManager.syncBalance(handler.getPlayer());
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            EmeraldBankManager.unloadPlayer(handler.getPlayer().getUUID());
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            EmeraldBankManager.saveAll();
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            RpgNpcCommands.register(dispatcher);
            BankCommand.register(dispatcher);
        });
    }
}