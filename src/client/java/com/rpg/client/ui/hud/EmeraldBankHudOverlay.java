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
import net.minecraft.world.level.GameType;

public class EmeraldBankHudOverlay implements HudElement {
    private static final Identifier EMERALD_ICON = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/gui/common/emerald_icon.png");

    private static final int ICON_WIDTH = 12;
    private static final int ICON_HEIGHT = 12;
    private static final int TEXT_ICON_GAP = 0; // Margen entre el número y el icono

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.hud.isHidden() || mc.player == null) {
            return;
        }

        // Mostrar únicamente en modo Supervivencia o Aventura
        if (mc.gameMode != null) {
            GameType mode = mc.gameMode.getPlayerMode();
            if (mode != GameType.SURVIVAL && mode != GameType.ADVENTURE) {
                return;
            }
        }

        // Solicitar el saldo al servidor de forma segura
        ClientBankData.ensureRequested();

        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        int midX = screenWidth / 2;

        boolean hasHunger = mc.gameMode != null && mc.gameMode.canHurtPlayer();
        int y = screenHeight - (hasHunger ? 51 : 41);

        // Ajuste acumulativo si coexisten montura y burbujas de oxígeno
        boolean hasMount = mc.player.getVehicle() instanceof LivingEntity living && living.isAlive();
        boolean hasAir = mc.player.isEyeInFluid(FluidTags.WATER) || mc.player.getAirSupply() < mc.player.getMaxAirSupply();

        if (hasHunger) {
            if (hasMount) y -= 10;
            if (hasAir) y -= 10;
        }

        long balance = ClientBankData.getBalance();
        String formatted = ClientBankData.formatCompact(balance);
        Component textComponent = Component.literal(formatted);
        int textWidth = mc.font.width(textComponent);

        // Posiciones horizontales
        int iconX = midX + 91 - ICON_WIDTH;
        int textX = iconX - textWidth - TEXT_ICON_GAP;

        // Centrado vertical: texto en 'y', icono 2 píxeles arriba
        int textY = y;
        int iconY = y - 2;

        // Renderizado
        extractor.text(mc.font, textComponent, textX, textY, 0xFFFFFFFF, true);
        extractor.blit(EMERALD_ICON, iconX, iconY, iconX + ICON_WIDTH, iconY + ICON_HEIGHT, 0.0f, 1.0f, 0.0f, 1.0f);
    }
}