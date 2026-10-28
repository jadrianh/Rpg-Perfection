package com.rpg.client.ui.hud;

import com.rpg.RpgPerfection;
import com.rpg.client.economy.ClientBankData;
import com.rpg.client.mixin.AbstractContainerScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;

public final class EmeraldBadgeRenderer {
    private static final Identifier EMERALD_ICON = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/gui/common/emerald.png");

    public static final int BADGE_WIDTH = 70;
    public static final int BADGE_HEIGHT = 18;

    private EmeraldBadgeRenderer() {}

    public static void render(GuiGraphicsExtractor extractor, Screen screen, int mouseX, int mouseY) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        long balance = ClientBankData.getBalance();

        int x;
        int y;

        if (screen instanceof AbstractContainerScreenAccessor container) {
            x = container.getLeftPos() + container.getImageWidth() - BADGE_WIDTH;
            y = container.getTopPos() - BADGE_HEIGHT - 3;
            if (y < 4) {
                // Si la pantalla está muy arriba, ubicarlo en la esquina superior derecha del panel
                y = container.getTopPos() + 4;
            }
        } else {
            int windowX = (screen.width - 176) / 2;
            int windowY = (screen.height - 166) / 2;
            x = windowX + 176 - BADGE_WIDTH;
            y = windowY - BADGE_HEIGHT - 3;
        }

        renderAt(extractor, x, y, mouseX, mouseY, balance);
    }

    public static void renderAt(GuiGraphicsExtractor extractor, int x, int y, int mouseX, int mouseY, long balance) {
        Minecraft mc = Minecraft.getInstance();

        // Caja rectangular oscura (0xCC101520) con contorno (0xFF2E3D52)
        extractor.fill(x, y, x + BADGE_WIDTH, y + BADGE_HEIGHT, 0xCC101520);
        extractor.outline(x, y, BADGE_WIDTH, BADGE_HEIGHT, 0xFF2E3D52);
        extractor.outline(x + 1, y + 1, BADGE_WIDTH - 2, BADGE_HEIGHT - 2, 0xFF1A2330);

        // Blit 2D de la esmeralda
        float u0 = 2.0f / 15.0f;
        float u1 = 13.0f / 15.0f;
        float v0 = 1.0f / 15.0f;
        float v1 = 14.0f / 15.0f;
        extractor.blit(EMERALD_ICON, x + 5, y + 4, x + 13, y + 14, u0, u1, v0, v1);

        // Saldo compacto en fuente vanilla blanca con sombra
        String formatted = ClientBankData.formatCompact(balance);
        Component textComponent = Component.literal(formatted);
        extractor.text(mc.font, textComponent, x + 17, y + 5, 0xFFFFFFFF, true);

        // Tooltip al pasar el cursor
        if (mouseX >= x && mouseX <= x + BADGE_WIDTH && mouseY >= y && mouseY <= y + BADGE_HEIGHT) {
            extractor.setComponentTooltipForNextFrame(mc.font, List.of(
                Component.literal("§aEmerald Vault"),
                Component.literal("§7Current Balance: §f" + ClientBankData.formatFull(balance) + " §aEmeralds"),
                Component.literal("§8Manage with /bank")
            ), mouseX, mouseY);
        }
    }
}
