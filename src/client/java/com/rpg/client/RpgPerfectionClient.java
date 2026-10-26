package com.rpg.client;

import com.rpg.RpgPerfection;
import com.rpg.client.resource.NpcModelReloadListener;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;

public class RpgPerfectionClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(
            Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "npc_models_reloader"),
            new NpcModelReloadListener()
        );
    }
}
