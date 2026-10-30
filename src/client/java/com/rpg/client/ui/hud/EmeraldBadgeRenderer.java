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

        // Mostrar únicamente en modo Supervivencia o Aventura
        if (mc.gameMode != null) {
            net.minecraft.world.level.GameType mode = mc.gameMode.getPlayerMode();
            if (mode != net.minecraft.world.level.GameType.SURVIVAL && mode != net.minecraft.world.level.GameType.ADVENTURE) {
                return;
            }
        }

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

        // Caja rectangular gris oscuro/neutro con contorno sutil
        extractor.fill(x, y, x + BADGE_WIDTH, y + BADGE_HEIGHT, 0xCC1E1E1E);
        extractor.outline(x, y, BADGE_WIDTH, BADGE_HEIGHT, 0xFF4A4A4A);
        extractor.outline(x + 1, y + 1, BADGE_WIDTH - 2, BADGE_HEIGHT - 2, 0xFF2B2B2B);

        // Blit 2D de la esmeralda preservando aspect ratio 11:15 (u=2..13, v=0..15, tamaño 9x12 centrado verticalmente)
        float u0 = 2.0f / 15.0f;
        float u1 = 13.0f / 15.0f;
        float v0 = 0.0f / 15.0f;
        float v1 = 15.0f / 15.0f;
        extractor.blit(EMERALD_ICON, x + 5, y + 3, x + 14, y + 15, u0, u1, v0, v1);

        // Saldo compacto en fuente vanilla blanco/gris claro con sombra
        String formatted = ClientBankData.formatCompact(balance);
        Component textComponent = Component.literal(formatted);
        extractor.text(mc.font, textComponent, x + 18, y + 5, 0xFFE0E0E0, true);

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
