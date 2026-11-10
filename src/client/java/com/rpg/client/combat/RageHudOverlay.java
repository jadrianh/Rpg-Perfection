package com.rpg.client.combat;

import com.rpg.RpgPerfection;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.GameType;

/**
 * Overlay de HUD para el Guante de Furia.
 * Renderiza:
 * 1. Vignette rojizo de combate periférico con opacidad proporcional a la fase.
 * 2. Barra de tiempo restante de racha sobre la barra de experiencia.
 * 3. Icono de racha y contador de bajas acumuladas al lado derecho de la barra de acceso rápido (hotbar).
 */
public class RageHudOverlay implements HudElement {

    private static final Identifier RAGE_BAR_TEXTURE = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/gui/combat/warrior_rage_bar.png");
    private static final Identifier RAGE_OVERLAY_TEXTURE = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/gui/combat/warrior_rage_overlay.png");

    private static final int BAR_TEXTURE_WIDTH = 256;
    private static final int BAR_TEXTURE_HEIGHT = 256;
    private static final int BAR_MAX_WIDTH = 182;
    private static final int BAR_HEIGHT = 5;

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.hud.isHidden() || mc.player == null) {
            return;
        }

        if (mc.gameMode != null) {
            GameType mode = mc.gameMode.getPlayerMode();
            if (mode != GameType.SURVIVAL && mode != GameType.ADVENTURE) {
                return;
            }
        }

        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        // 1. Overlay / Vignette rojizo periférico según la fase de combate
        float overlayAlpha = ClientRageState.getOverlayAlpha();
        if (overlayAlpha > 0.002f) {
            int alphaInt = Mth.clamp((int) (overlayAlpha * 255.0f), 0, 255);
            if (alphaInt > 0) {
                int color = (alphaInt << 24) | 0x00FFFFFF;
                extractor.blit(
                    RenderPipelines.GUI_TEXTURED,
                    RAGE_OVERLAY_TEXTURE,
                    0, 0,
                    0.0f, 0.0f,
                    screenWidth, screenHeight,
                    screenWidth, screenHeight,
                    color
                );
            }
        }

        // 2. Barra e icono de racha activa
        if (ClientRageState.isActive()) {
            int midX = screenWidth / 2;

            // Barra de duración sobre la barra de experiencia (y = screenHeight - 29)
            int barX = midX - 91;
            int barY = screenHeight - 29;
            int fillWidth = (int) (ClientRageState.getProgress() * BAR_MAX_WIDTH);
            if (fillWidth > 0) {
                extractor.blit(
                    RenderPipelines.GUI_TEXTURED,
                    RAGE_BAR_TEXTURE,
                    barX, barY,
                    0.0f, 69.0f,
                    fillWidth, BAR_HEIGHT,
                    BAR_TEXTURE_WIDTH, BAR_TEXTURE_HEIGHT
                );
            }

            // Icono de Furia al lado derecho de la hotbar
            int iconX = midX + 94;
            int iconY = screenHeight - 16;
            extractor.blit(
                RenderPipelines.GUI_TEXTURED,
                RAGE_BAR_TEXTURE,
                iconX, iconY,
                0.0f, 0.0f,
                14, 14,
                BAR_TEXTURE_WIDTH, BAR_TEXTURE_HEIGHT
            );

            // Contador de bajas con color dinámico según la fase
            int phase = ClientRageState.getPhase();
            int textColor = switch (phase) {
                case 3 -> 0xFFFF3333; // Rojo furia máxima (Fase 3)
                case 2 -> 0xFFFFAA00; // Naranja intenso (Fase 2)
                case 1 -> 0xFFFFFF55; // Amarillo brillante (Fase 1)
                default -> 0xFFE0E0E0;
            };

            String killText = String.valueOf(ClientRageState.getKillCount());
            extractor.text(mc.font, Component.literal(killText), iconX + 16, iconY + 3, textColor, true);
        }
    }
}
