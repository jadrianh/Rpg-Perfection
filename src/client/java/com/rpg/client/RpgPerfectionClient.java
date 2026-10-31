package com.rpg.client;

import com.rpg.RpgPerfection;
import com.rpg.client.netcode.ClientDialogueNetcode;
import com.rpg.client.render.bear.GrizzlyBearModel;
import com.rpg.client.render.bear.GrizzlyBearRenderer;
import com.rpg.client.render.crocodile.CrocodileModel;
import com.rpg.client.render.crocodile.CrocodileRenderer;
import com.rpg.client.render.npc.DynamicAzNpcRenderer;
import com.rpg.client.render.tiger.ModModelLayers;
import com.rpg.client.render.tiger.TigerModel;
import com.rpg.client.render.tiger.TigerRenderer;
import com.rpg.client.resource.NpcModelReloadListener;
import com.rpg.client.ui.cooking.GrillScreen;
import com.rpg.client.ui.hud.EmeraldBadgeRenderer;
import com.rpg.registry.ModEntities;
import com.rpg.registry.ModMenuTypes;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import com.rpg.client.ui.hud.EmeraldBankHudOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;

public class RpgPerfectionClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // 1. Recargador de definiciones de modelos
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(
            Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "npc_models_reloader"),
            new NpcModelReloadListener()
        );

        // 2. Registro del renderizador de AzureLib para el NPC y renderizador nativo del Tigre, Oso Grizzly y Cocodrilo
        ModelLayerRegistry.registerModelLayer(ModModelLayers.TIGER, TigerModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.GRIZZLY_BEAR, GrizzlyBearModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.CROCODILE, CrocodileModel::createBodyLayer);
        EntityRenderers.register(ModEntities.TIGER, TigerRenderer::new);
        EntityRenderers.register(ModEntities.GRIZZLY_BEAR, GrizzlyBearRenderer::new);
        EntityRenderers.register(ModEntities.CROCODILE, CrocodileRenderer::new);
        EntityRenderers.register(RpgPerfection.NPC_ENTITY, DynamicAzNpcRenderer::new);
        MenuScreens.register(ModMenuTypes.GRILL_MENU, GrillScreen::new);

        // 3. Receptores de red del cliente para dialogos y banco
        ClientDialogueNetcode.registerReceivers();

        // 4. Inyeccion del HUD de esmeraldas en la interfaz del juego
        HudElementRegistry.attachElementAfter(
            VanillaHudElements.HOTBAR,
            Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "emerald_hud"),
            new EmeraldBankHudOverlay()
        );

        // 5. Inyeccion del badge de saldo exclusivamente en el inventario del jugador (survival)
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof InventoryScreen) {
                ScreenEvents.afterExtract(screen).register((scr, extractor, mouseX, mouseY, delta) -> {
                    EmeraldBadgeRenderer.render(extractor, scr, mouseX, mouseY);
                });
            }
        });
    }
}
