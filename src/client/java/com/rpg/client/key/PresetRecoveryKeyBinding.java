package com.rpg.client.key;

import com.mojang.blaze3d.platform.InputConstants;
import com.rpg.RpgPerfection;
import com.rpg.network.payload.RecoverPresetsC2SPayload;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.resources.Identifier;

/**
 * Atajo de recuperación segura del sistema de presets.
 *
 * <p>Por defecto Ctrl+Shift+P dentro de la pantalla del inventario. Es un soft reset:
 * devuelve el objeto del cursor al inventario, limpia el enfriamiento y solo elimina
 * el candado de combate si no hubo daño de combate reciente.</p>
 *
 * <p>La pulsación se intercepta en {@code AbstractRecipeBookScreenArtifactMixin}
 * antes de que {@code AbstractRecipeBookScreen.keyPressed} consuma la P para abrir
 * el libro de recetas. El evento de pantalla de Fabric no sirve aquí porque esa
 * clase sobrescribe {@code keyPressed} y no llama a {@code super}.</p>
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
    }

    public static boolean matches(KeyEvent event) {
        return RECOVER != null
            && RECOVER.matches(event)
            && event.hasControlDown()
            && event.hasShiftDown();
    }

    public static void requestRecovery() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null) {
            return;
        }
        if (!ClientPlayNetworking.canSend(RecoverPresetsC2SPayload.TYPE)) {
            return;
        }
        ClientPlayNetworking.send(new RecoverPresetsC2SPayload());
    }
}
