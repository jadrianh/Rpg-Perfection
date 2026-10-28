package com.rpg.client.ui.hud;

import com.rpg.RpgPerfection;
import com.rpg.client.economy.ClientBankData;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;

public class EmeraldBankHudOverlay implements HudElement {
    private static final Identifier EMERALD_ICON = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/gui/common/emerald_icon.png");

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.hud.isHidden() || mc.player == null) {
            return;
        }

        // Solicitar el saldo al servidor en el primer frame si aún no ha sincronizado
        ClientBankData.ensureRequested();

        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        int midX = screenWidth / 2;

        boolean hasHunger = mc.gameMode != null && mc.gameMode.canHurtPlayer();
        // Separación vertical de 2px respecto a la barra de hambre
        int y = screenHeight - (hasHunger ? 51 : 41);

        // Desplazamiento si hay burbujas de aire o barra de vida de montura
        boolean hasAir = mc.player.isEyeInFluid(FluidTags.WATER) || mc.player.getAirSupply() < mc.player.getMaxAirSupply();
        boolean hasMount = mc.player.getVehicle() instanceof LivingEntity living && living.isAlive();
        if (hasHunger && (hasAir || hasMount)) {
            y -= 10;
        }

        long balance = ClientBankData.getBalance();
        String formatted = ClientBankData.formatCompact(balance);
        Component textComponent = Component.literal(formatted);
        int textWidth = mc.font.width(textComponent);

        // Alineado a la derecha de la barra de comida (borde derecho en midX + 91)
        int iconW = 9;
        int iconH = 11;
        int iconX = midX + 91 - iconW;
        int textX = iconX - textWidth - 3;

        // Texto blanco con sombra
        extractor.text(mc.font, textComponent, textX, y, 0xFFFFFFFF, true);

        // Renderizado del icono 2D de esmeralda
        float u0 = 3.0f / 15.0f;
        float u1 = 12.0f / 15.0f;
        float v0 = 1.0f / 15.0f;
        float v1 = 14.0f / 15.0f;
        extractor.blit(EMERALD_ICON, iconX, y - 1, iconX + iconW, y - 1 + iconH, u0, u1, v0, v1);
    }
}
