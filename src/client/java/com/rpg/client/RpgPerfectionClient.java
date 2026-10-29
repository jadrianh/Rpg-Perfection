package com.rpg.client;

import com.rpg.RpgPerfection;
import com.rpg.client.netcode.ClientDialogueNetcode;
import com.rpg.client.render.npc.DynamicAzNpcRenderer;
import com.rpg.client.resource.NpcModelReloadListener;
import com.rpg.client.ui.cooking.GrillScreen;
import com.rpg.client.ui.hud.EmeraldBadgeRenderer;
import com.rpg.registry.ModMenuTypes;
import net.minecraft.client.gui.screens.MenuScreens;
import com.rpg.client.ui.hud.EmeraldBankHudOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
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

        // 2. Registro del renderizador de AzureLib para el NPC
        EntityRenderers.register(RpgPerfection.NPC_ENTITY, DynamicAzNpcRenderer::new);
        MenuScreens.register(ModMenuTypes.GRILL_MENU, GrillScreen::new);

        // 3. Receptores de red del cliente para diálogos y banco
        ClientDialogueNetcode.registerReceivers();

        // 4. Inyección del HUD de esmeraldas en la interfaz del juego
        HudElementRegistry.attachElementAfter(
            VanillaHudElements.HOTBAR,
            Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "emerald_hud"),
            new EmeraldBankHudOverlay()
        );

        // 5. Inyección del badge de saldo en contenedores, inventario y aldeanos
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof AbstractContainerScreen<?>) {
                ScreenEvents.afterExtract(screen).register((scr, extractor, mouseX, mouseY, delta) -> {
                    EmeraldBadgeRenderer.render(extractor, scr, mouseX, mouseY);
                });
            }
        });
    }
}