package com.rpg.client.ui.hud;

import com.rpg.RpgPerfection;
import com.rpg.client.temperature.TemperatureClientState;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class TemperatureHudOverlay implements HudElement {
    private static final Identifier[] ICON_COLD = new Identifier[4];
    private static final Identifier[] ICON_HEAT = new Identifier[4];
    private static final Identifier[] FRAME_COLD = new Identifier[4];
    private static final Identifier[] FRAME_HEAT = new Identifier[4];
    private static final Identifier ICON_NORMAL;
    private static final Identifier HAZE;

    static {
        for (int i = 0; i < 4; i++) {
            ICON_COLD[i] = texture("icon_temp_cold_" + i);
            ICON_HEAT[i] = texture("icon_temp_heat_" + i);
            FRAME_COLD[i] = texture("frame_temp_cold_" + i);
            FRAME_HEAT[i] = texture("frame_temp_heat_" + i);
        }
        ICON_NORMAL = texture("icon_temp_normal");
        HAZE = texture("haze");
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/gui/temperature/" + name + ".png");
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.hud.isHidden() || mc.player == null) return;

        float temp = TemperatureClientState.get();
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();

        // 4 fases para calor y 4 para frío; la base es el icono normal
        boolean hot = temp > 0f;
        float abs = Math.abs(temp);
        int phase = abs >= 5f ? Math.min(3, (int) (abs / 25f)) : -1;

        // Niebla gradual a partir de 50
        float severity = Math.max(0f, (abs - 50f) / 50f);
        if (severity > 0f) {
            float r = hot ? 0.9f : 0.2f;
            float g = hot ? 0.2f : 0.4f;
            float b = hot ? 0.0f : 0.9f;
            int argb = ARGB.colorFromFloat(severity * 0.6f, r, g, b);
            extractor.blit(RenderPipelines.GUI_TEXTURED, HAZE, 0, 0, 0.0f, 0.0f, sw, sh, sw, sh, argb);
        }

        // Centrado sobre la hotbar, justo encima de la barra de experiencia
        int x = sw / 2 - 10;
        int y = sh - 50;
        Identifier icon = phase < 0 ? ICON_NORMAL : (hot ? ICON_HEAT[phase] : ICON_COLD[phase]);
        extractor.blit(icon, x, y, x + 20, y + 20, 0.0f, 1.0f, 0.0f, 1.0f);

        // El marco va delante del icono y comparte exactamente la misma fase
        if (phase >= 0) {
            Identifier frame = hot ? FRAME_HEAT[phase] : FRAME_COLD[phase];
            extractor.blit(frame, x, y, x + 20, y + 20, 0.0f, 1.0f, 0.0f, 1.0f);
        }

        int color = phase < 0 ? 0xFFFFFFFF : (hot ? 0xFFFF8844 : 0xFF66CCFF);
        extractor.text(mc.font, Integer.toString(Math.round(temp)), x + 22, y + 6, color, true);
    }
}
