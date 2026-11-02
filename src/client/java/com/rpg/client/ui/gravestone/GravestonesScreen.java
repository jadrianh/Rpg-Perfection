package com.rpg.client.ui.gravestone;

import com.rpg.RpgPerfection;
import com.rpg.netcode.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import java.util.List;

public class GravestonesScreen extends Screen {

    private static final Identifier TEXTURE_MENU = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/gravestone/menu.png"
    );
    private static final Identifier TEXTURE_GRAVE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/gravestone/grave.png"
    );
    private static final Identifier TEXTURE_GRAVE_HOVER = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/gravestone/grave_hover.png"
    );
    private static final Identifier TEXTURE_GRAVE_PRESSED = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/gravestone/grave_pressed.png"
    );
    private static final Identifier TEXTURE_GRAVE_EMPTY = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/gravestone/grave_empty.png"
    );
    private static final Identifier TEXTURE_EXIT = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/exit.png"
    );
    private static final Identifier TEXTURE_EXIT_HOVER = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/exit_hover.png"
    );
    private static final Identifier TEXTURE_EXIT_PRESSED = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/exit_pressed.png"
    );
    private static final Identifier TEXTURE_INFO = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/info.png"
    );
    private static final Identifier TEXTURE_INFO_HOVER = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/info_hover.png"
    );

    private static final Identifier TEXTURE_L_CLICK = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/tooltip/l-click.png"
    );
    private static final Identifier TEXTURE_R_CLICK = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/tooltip/r-click.png"
    );
    private static final Identifier TEXTURE_R_CLICK_SHIFT = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/tooltip/r-click_shift.png"
    );

    private static final int MENU_WIDTH = 176;
    private static final int MENU_HEIGHT = 100;

    // Coordenadas verificadas según menu_example.png
    // Botón Salir (Lado izquierdo)
    private static final int EXIT_X = 8;
    private static final int EXIT_Y = 7;
    private static final int EXIT_W = 17;
    private static final int EXIT_H = 16;

    // Botón Información (Lado derecho)
    private static final int INFO_X = 157;
    private static final int INFO_Y = 10;
    private static final int INFO_W = 8;
    private static final int INFO_H = 11;

    // Pedestales de Tumbas
    private static final int[][] GRAVE_BUTTON_OFFSETS = {
        { 36, 35 },  // Tumba 1 (Izquierda)
        { 71, 27 },  // Tumba 2 (Podio central elevado)
        { 106, 35 }  // Tumba 3 (Derecha)
    };
    private static final int GRAVE_W = 31;
    private static final int GRAVE_H = 32;

    private final List<Payloads.GraveSummary> graves;
    private int pressedButton = -1; // 0, 1, 2 = tumbas, 3 = salir

    public GravestonesScreen(List<Payloads.GraveSummary> graves) {
        super(Component.literal("Tumbas Activas"));
        this.graves = graves != null ? graves : List.of();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        // Atenuado suave de fondo para destacar la ventana
        extractor.fill(0, 0, this.width, this.height, 0x66000000);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        int guiLeft = (this.width - MENU_WIDTH) / 2;
        int guiTop = (this.height - MENU_HEIGHT) / 2;

        // 1. Fondo del menú (176x100 dentro de textura 256x256)
        extractor.blit(
            TEXTURE_MENU,
            guiLeft,
            guiTop,
            guiLeft + MENU_WIDTH,
            guiTop + MENU_HEIGHT,
            0.0f,
            176.0f / 256.0f,
            0.0f,
            100.0f / 256.0f
        );

        List<ClientTooltipComponent> activeTooltip = null;

        // 2. Botón Salir (Lado izquierdo: 8, 7)
        int ex = guiLeft + EXIT_X;
        int ey = guiTop + EXIT_Y;
        boolean exitHovered = mouseX >= ex && mouseX < ex + EXIT_W && mouseY >= ey && mouseY < ey + EXIT_H;
        Identifier exitTex = (this.pressedButton == 3)
            ? TEXTURE_EXIT_PRESSED
            : (exitHovered ? TEXTURE_EXIT_HOVER : TEXTURE_EXIT);

        extractor.blit(exitTex, ex, ey, ex + EXIT_W, ey + EXIT_H, 0.0f, 1.0f, 0.0f, 1.0f);
        if (exitHovered) {
            activeTooltip = List.of(
                ClientTooltipComponent.create(Component.literal("§c§lCerrar").getVisualOrderText()),
                new ActionPromptTooltipComponent(TEXTURE_L_CLICK, Component.literal("§eSalir del menú"))
            );
        }

        // 3. Botón Info (Lado derecho: 157, 10)
        int ix = guiLeft + INFO_X;
        int iy = guiTop + INFO_Y;
        boolean infoHovered = mouseX >= ix && mouseX < ix + INFO_W && mouseY >= iy && mouseY < iy + INFO_H;
        Identifier infoTex = infoHovered ? TEXTURE_INFO_HOVER : TEXTURE_INFO;

        extractor.blit(infoTex, ix, iy, ix + INFO_W, iy + INFO_H, 0.0f, 1.0f, 0.0f, 1.0f);
        if (infoHovered) {
            activeTooltip = List.of(
                ClientTooltipComponent.create(Component.literal("§6§lInformación del Sistema").getVisualOrderText()),
                ClientTooltipComponent.create(Component.literal("§7Al morir, tus pertenencias y el 75% de tu EXP").getVisualOrderText()),
                ClientTooltipComponent.create(Component.literal("§7se almacenan en una lápida protegida.").getVisualOrderText()),
                ClientTooltipComponent.create(Component.literal("§7Puedes registrar hasta 3 tumbas activas.").getVisualOrderText()),
                ClientTooltipComponent.create(Component.literal("§7Si se supera el límite, la más antigua soltará").getVisualOrderText()),
                ClientTooltipComponent.create(Component.literal("§7sus pertenencias al suelo del mundo.").getVisualOrderText()),
                ClientTooltipComponent.create(Component.literal("§7El viaje seguro cuesta 250 esmeraldas.").getVisualOrderText())
            );
        }

        // 4. Botones de las 3 Tumbas
        for (int i = 0; i < 3; i++) {
            int gx = guiLeft + GRAVE_BUTTON_OFFSETS[i][0];
            int gy = guiTop + GRAVE_BUTTON_OFFSETS[i][1];
            boolean hovered = mouseX >= gx && mouseX < gx + GRAVE_W && mouseY >= gy && mouseY < gy + GRAVE_H;

            if (i < this.graves.size()) {
                Payloads.GraveSummary grave = this.graves.get(i);
                Identifier graveTex = (this.pressedButton == i)
                    ? TEXTURE_GRAVE_PRESSED
                    : (hovered ? TEXTURE_GRAVE_HOVER : TEXTURE_GRAVE);

                extractor.blit(graveTex, gx, gy, gx + GRAVE_W, gy + GRAVE_H, 0.0f, 1.0f, 0.0f, 1.0f);

                if (hovered && activeTooltip == null) {
                    activeTooltip = List.of(
                        ClientTooltipComponent.create(Component.literal("§6§lTumba #" + (i + 1)).getVisualOrderText()),
                        ClientTooltipComponent.create(Component.literal("§7Posición: §fX=" + grave.x() + " Y=" + grave.y() + " Z=" + grave.z()).getVisualOrderText()),
                        ClientTooltipComponent.create(Component.literal("§7Dimensión: §f" + formatDimension(grave.dimension())).getVisualOrderText()),
                        ClientTooltipComponent.create(Component.literal("§aCosto de viaje: §2250 Esmeraldas").getVisualOrderText()),
                        new ActionPromptTooltipComponent(TEXTURE_L_CLICK, Component.literal("§eViajar cerca de la tumba"))
                    );
                }
            } else {
                // Ranura vacía sin tumba activa
                extractor.blit(TEXTURE_GRAVE_EMPTY, gx, gy, gx + GRAVE_W, gy + GRAVE_H, 0.0f, 1.0f, 0.0f, 1.0f);

                if (hovered && activeTooltip == null) {
                    activeTooltip = List.of(
                        ClientTooltipComponent.create(Component.literal("§8Ranura vacía #" + (i + 1)).getVisualOrderText()),
                        ClientTooltipComponent.create(Component.literal("§7Sin tumba activa registrada.").getVisualOrderText())
                    );
                }
            }
        }

        // Renderizado del Tooltip nativo al frente
        if (activeTooltip != null) {
            extractor.tooltip(this.font, activeTooltip, mouseX, mouseY, DefaultTooltipPositioner.INSTANCE, null, false);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int btn = event.button();
        boolean isLeft = (btn == 0 || btn == 1 || (event.buttonInfo() != null && event.buttonInfo().button() == 1));
        if (isLeft) {
            int mx = (int) event.x();
            int my = (int) event.y();
            int guiLeft = (this.width - MENU_WIDTH) / 2;
            int guiTop = (this.height - MENU_HEIGHT) / 2;

            // 1. Clic en botón Salir (Izquierda: X=8, Y=7, 17x16)
            int ex = guiLeft + EXIT_X;
            int ey = guiTop + EXIT_Y;
            if (mx >= ex && mx < ex + EXIT_W && my >= ey && my < ey + EXIT_H) {
                this.pressedButton = 3;
                playClickSound();
                this.onClose();
                return true;
            }

            // 2. Clic en botón Info (Derecha: X=157, Y=10, 8x11)
            int ix = guiLeft + INFO_X;
            int iy = guiTop + INFO_Y;
            if (mx >= ix && mx < ix + INFO_W && my >= iy && my < iy + INFO_H) {
                playClickSound();
                return true;
            }

            // 3. Clic en botones de tumbas
            for (int i = 0; i < 3; i++) {
                int gx = guiLeft + GRAVE_BUTTON_OFFSETS[i][0];
                int gy = guiTop + GRAVE_BUTTON_OFFSETS[i][1];
                if (mx >= gx && mx < gx + GRAVE_W && my >= gy && my < gy + GRAVE_H) {
                    if (i < this.graves.size()) {
                        this.pressedButton = i;
                        playClickSound();
                        ClientPlayNetworking.send(new Payloads.RequestGraveTeleportPayload(this.graves.get(i).index()));
                        this.onClose();
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        this.pressedButton = -1;
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == 256) { // GLFW_KEY_ESCAPE
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    private void playClickSound() {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.5f, 1.0f);
        }
    }

    private String formatDimension(String rawDim) {
        if (rawDim == null) return "Overworld";
        if (rawDim.contains("the_nether")) return "Nether";
        if (rawDim.contains("the_end")) return "The End";
        if (rawDim.contains("overworld")) return "Overworld";
        return rawDim;
    }

    /**
     * Componente personalizado de tooltip que renderiza el botón de acción (icono PNG visual)
     * seguido de su texto explicativo, evitando el uso de emojis o caracteres planos.
     */
    private static class ActionPromptTooltipComponent implements ClientTooltipComponent {
        private final Identifier icon;
        private final Component text;

        public ActionPromptTooltipComponent(Identifier icon, Component text) {
            this.icon = icon;
            this.text = text;
        }

        @Override
        public int getHeight(Font font) {
            return 12;
        }

        @Override
        public int getWidth(Font font) {
            int iconWidth = (this.icon == TEXTURE_R_CLICK_SHIFT) ? 13 : 5;
            return iconWidth + 4 + font.width(this.text);
        }

        @Override
        public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor extractor) {
            int iconWidth = (this.icon == TEXTURE_R_CLICK_SHIFT) ? 13 : 5;
            extractor.blit(this.icon, x, y + 2, x + iconWidth, y + 2 + 7, 0.0f, 1.0f, 0.0f, 1.0f);
        }

        @Override
        public void extractText(GuiGraphicsExtractor extractor, Font font, int x, int y) {
            int iconWidth = (this.icon == TEXTURE_R_CLICK_SHIFT) ? 13 : 5;
            extractor.text(font, this.text, x + iconWidth + 4, y + 2, 0xFFFFFFFF, true);
        }
    }
}
