package com.rpg.client.key;

import com.mojang.blaze3d.platform.InputConstants;
import com.rpg.RpgPerfection;
import com.rpg.network.payload.RecoverPresetsC2SPayload;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.resources.Identifier;

/**
 * Atajo de recuperación segura del sistema de presets.
 *
 * <p>Por defecto Ctrl+Shift+P dentro de la pantalla del inventario. Es un soft reset:
 * devuelve el objeto del cursor al inventario, limpia el enfriamiento y solo elimina
 * el candado de combate si no hubo daño de combate reciente. Los keybinds normales
 * no se disparan con una pantalla abierta, por eso se usa {@link ScreenKeyboardEvents}.</p>
 */
public final class PresetRecoveryKeyBinding {

    public static KeyMapping RECOVER;

    private PresetRecoveryKeyBinding() {}

    public static void init() {
        RECOVER = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.rpg-perfection.recover_presets",
            InputConstants.KEY_P,
            KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "presets")
            )
        ));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof InventoryScreen)) {
                return;
            }
            ScreenKeyboardEvents.allowKeyPress(screen).register((scr, event) -> {
                if (!matches(event)) {
                    return true;
                }
                requestRecovery();
                return false;
            });
        });
    }

    public static boolean matches(KeyEvent event) {
        return RECOVER != null
            && RECOVER.matches(event)
            && event.hasControlDown()
            && event.hasShiftDown();
    }

    public static void requestRecovery() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        ClientPlayNetworking.send(new RecoverPresetsC2SPayload());
    }
}
