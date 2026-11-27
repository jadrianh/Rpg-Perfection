package com.rpg.client.ui.blacksmith;

import com.rpg.RpgPerfection;
import com.rpg.blacksmith.menu.BlacksmithMenu;
import com.rpg.client.ui.tooltip.ActionPromptTooltipComponent;
import com.rpg.netcode.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;

public class BlacksmithScreen extends AbstractContainerScreen<BlacksmithMenu> {

    private static final Identifier TEXTURE_MENU_FORGE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/blacksmith/menu_forge.png"
    );
    private static final Identifier TEXTURE_MENU_SALVAGE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/blacksmith/menu_salvage.png"
    );

    private static final Identifier TEXTURE_FORGE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/blacksmith/forge.png"
    );
    private static final Identifier TEXTURE_FORGE_ACTIVE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/blacksmith/forge_active.png"
    );
    private static final Identifier TEXTURE_FORGE_HOVER = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/blacksmith/forge_hover.png"
    );

    private static final Identifier TEXTURE_SALVAGE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/blacksmith/salvage.png"
    );
    private static final Identifier TEXTURE_SALVAGE_ACTIVE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/blacksmith/salvage_active.png"
    );
    private static final Identifier TEXTURE_SALVAGE_HOVER = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/blacksmith/salvage_hover.png"
    );

    private static final Identifier TEXTURE_SALVAGE_BTN = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/blacksmith/salvage_btn.png"
    );
    private static final Identifier TEXTURE_SALVAGE_BTN_HOVER = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/blacksmith/salvage_btn_hover.png"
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

    // Dimensiones y coordenadas relativas al marco (176x186)
    private static final int EXIT_X = 8;
    private static final int EXIT_Y = 8;
    private static final int EXIT_W = 17;
    private static final int EXIT_H = 16;

    private static final int FORGE_TAB_X = 27;
    private static final int FORGE_TAB_Y = 8;
    private static final int FORGE_TAB_W = 34;
    private static final int FORGE_TAB_H = 15;

    private static final int SALVAGE_TAB_X = 61;
    private static final int SALVAGE_TAB_Y = 8;
    private static final int SALVAGE_TAB_W = 34;
    private static final int SALVAGE_TAB_H = 15;

    private static final int INFO_X = 156;
    private static final int INFO_Y = 11;
    private static final int INFO_W = 8;
    private static final int INFO_H = 11;

    private static final int SALVAGE_BTN_X = 77;
    private static final int SALVAGE_BTN_Y = 44;
    private static final int SALVAGE_BTN_W = 17;
    private static final int SALVAGE_BTN_H = 16;

    private int pressedButton = -1; // 0 = exit, 1 = salvage_btn

    public BlacksmithScreen(BlacksmithMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 186);
        this.titleLabelX = -1000;
        this.titleLabelY = -1000;
        this.inventoryLabelX = -1000;
        this.inventoryLabelY = -1000;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(extractor, mouseX, mouseY, partialTick);

        // Atenuado suave de fondo para resaltar la interfaz
        extractor.fill(0, 0, this.width, this.height, 0x66000000);

        Identifier bgTex = (this.menu.getActiveTab() == BlacksmithMenu.TAB_SALVAGE)
            ? TEXTURE_MENU_SALVAGE
            : TEXTURE_MENU_FORGE;

        // Blit del fondo principal (176x186 dentro de textura de 256x256)
        extractor.blit(
            bgTex,
            this.leftPos,
            this.topPos,
            this.leftPos + this.imageWidth,
            this.topPos + this.imageHeight,
            0.0f,
            176.0f / 256.0f,
            0.0f,
            186.0f / 256.0f
        );
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(extractor, mouseX, mouseY, partialTick);

        int currentTab = this.menu.getActiveTab();
        List<ClientTooltipComponent> activeTooltip = null;

        // 1. Botón Salir (8, 8)
        int ex = this.leftPos + EXIT_X;
        int ey = this.topPos + EXIT_Y;
        boolean exitHovered = mouseX >= ex && mouseX < ex + EXIT_W && mouseY >= ey && mouseY < ey + EXIT_H;
        Identifier exitTex = (this.pressedButton == 0)
            ? TEXTURE_EXIT_PRESSED
            : (exitHovered ? TEXTURE_EXIT_HOVER : TEXTURE_EXIT);
        extractor.blit(exitTex, ex, ey, ex + EXIT_W, ey + EXIT_H, 0.0f, 1.0f, 0.0f, 1.0f);

        if (exitHovered) {
            activeTooltip = List.of(
                ClientTooltipComponent.create(Component.literal("§c§lCerrar").getVisualOrderText()),
                ActionPromptTooltipComponent.leftClick("Salir de la herrería")
            );
        }

        // 2. Pestaña Forja (27, 8)
        int fx = this.leftPos + FORGE_TAB_X;
        int fy = this.topPos + FORGE_TAB_Y;
        boolean forgeHovered = mouseX >= fx && mouseX < fx + FORGE_TAB_W && mouseY >= fy && mouseY < fy + FORGE_TAB_H;
        Identifier forgeTex;
        if (currentTab == BlacksmithMenu.TAB_FORGE) {
            forgeTex = TEXTURE_FORGE_ACTIVE;
        } else {
            forgeTex = forgeHovered ? TEXTURE_FORGE_HOVER : TEXTURE_FORGE;
        }
        extractor.blit(forgeTex, fx, fy, fx + FORGE_TAB_W, fy + FORGE_TAB_H, 0.0f, 1.0f, 0.0f, 1.0f);

        if (forgeHovered && activeTooltip == null) {
            List<ClientTooltipComponent> list = new ArrayList<>();
            list.add(ClientTooltipComponent.create(Component.literal("§6§lModo Forja").getVisualOrderText()));
            if (currentTab != BlacksmithMenu.TAB_FORGE) {
                list.add(ActionPromptTooltipComponent.leftClick("Cambiar a Forja"));
            }
            activeTooltip = list;
        }

        // 3. Pestaña Desguace (61, 8)
        int sx = this.leftPos + SALVAGE_TAB_X;
        int sy = this.topPos + SALVAGE_TAB_Y;
        boolean salvageHovered = mouseX >= sx && mouseX < sx + SALVAGE_TAB_W && mouseY >= sy && mouseY < sy + SALVAGE_TAB_H;
        Identifier salvageTex;
        if (currentTab == BlacksmithMenu.TAB_SALVAGE) {
            salvageTex = TEXTURE_SALVAGE_ACTIVE;
        } else {
            salvageTex = salvageHovered ? TEXTURE_SALVAGE_HOVER : TEXTURE_SALVAGE;
        }
        extractor.blit(salvageTex, sx, sy, sx + SALVAGE_TAB_W, sy + SALVAGE_TAB_H, 0.0f, 1.0f, 0.0f, 1.0f);

        if (salvageHovered && activeTooltip == null) {
            List<ClientTooltipComponent> list = new ArrayList<>();
            list.add(ClientTooltipComponent.create(Component.literal("§6§lModo Desguace").getVisualOrderText()));
            if (currentTab != BlacksmithMenu.TAB_SALVAGE) {
                list.add(ActionPromptTooltipComponent.leftClick("Cambiar a Desguace"));
            }
            activeTooltip = list;
        }

        // 4. Botón Info (156, 11)
        int ix = this.leftPos + INFO_X;
        int iy = this.topPos + INFO_Y;
        boolean infoHovered = mouseX >= ix && mouseX < ix + INFO_W && mouseY >= iy && mouseY < iy + INFO_H;
        Identifier infoTex = infoHovered ? TEXTURE_INFO_HOVER : TEXTURE_INFO;
        extractor.blit(infoTex, ix, iy, ix + INFO_W, iy + INFO_H, 0.0f, 1.0f, 0.0f, 1.0f);

        if (infoHovered && activeTooltip == null) {
            activeTooltip = List.of(
                ClientTooltipComponent.create(Component.literal("§6§lHerrería del Reino").getVisualOrderText()),
                ClientTooltipComponent.create(Component.literal("§e[Forja] §7Base estructural para futuras recetas.").getVisualOrderText()),
                ClientTooltipComponent.create(Component.literal("§6[Desguace] §7Previsualiza los materiales del objeto.").getVisualOrderText()),
                ClientTooltipComponent.create(Component.literal("§7Pulsa el botón central para concretar:").getVisualOrderText()),
                ClientTooltipComponent.create(Component.literal("§7• Materiales al inventario").getVisualOrderText()),
                ClientTooltipComponent.create(Component.literal("§a• Esmeraldas a tu cuenta de banco").getVisualOrderText())
            );
        }

        // 5. Botón de Acción Desguace (77, 44) exclusivamente en modo desguace
        if (currentTab == BlacksmithMenu.TAB_SALVAGE) {
            int bx = this.leftPos + SALVAGE_BTN_X;
            int by = this.topPos + SALVAGE_BTN_Y;
            boolean hasInput = !this.menu.getSlot(BlacksmithMenu.SLOT_SALVAGE_INPUT).getItem().isEmpty();
            boolean btnHovered = mouseX >= bx && mouseX < bx + SALVAGE_BTN_W && mouseY >= by && mouseY < by + SALVAGE_BTN_H;
            Identifier btnTex = (btnHovered && hasInput) ? TEXTURE_SALVAGE_BTN_HOVER : TEXTURE_SALVAGE_BTN;
            extractor.blit(btnTex, bx, by, bx + SALVAGE_BTN_W, by + SALVAGE_BTN_H, 0.0f, 1.0f, 0.0f, 1.0f);

            if (btnHovered && activeTooltip == null) {
                if (hasInput) {
                    activeTooltip = List.of(
                        ClientTooltipComponent.create(Component.literal("§6§lDesguazar Objeto").getVisualOrderText()),
                        ClientTooltipComponent.create(Component.literal("§7Obtén los materiales previsualizados.").getVisualOrderText()),
                        ClientTooltipComponent.create(Component.literal("§aLas esmeraldas se añaden a tu banco.").getVisualOrderText()),
                        ActionPromptTooltipComponent.leftClick("Concretar desguace")
                    );
                } else {
                    activeTooltip = List.of(
                        ClientTooltipComponent.create(Component.literal("§6§lDesguazar Objeto").getVisualOrderText()),
                        ClientTooltipComponent.create(Component.literal("§7Coloca un objeto en la ranura").getVisualOrderText()),
                        ClientTooltipComponent.create(Component.literal("§7para previsualizar su rendimiento.").getVisualOrderText())
                    );
                }
            }
        }

        // 6. Costo de mejora de mochila en Modo Forja
        if (currentTab == BlacksmithMenu.TAB_FORGE && this.menu.isBackpackUpgrade()) {
            int cost = this.menu.getActiveBackpackUpgradeCost();
            long balance = com.rpg.client.economy.ClientBankData.getBalance();
            boolean canAfford = balance >= cost;
            Component costText = Component.translatable(
                "blacksmith.rpg-perfection.backpack_upgrade_cost",
                cost
            ).withStyle(canAfford ? net.minecraft.ChatFormatting.GREEN : net.minecraft.ChatFormatting.RED);
            int textWidth = this.font.width(costText);
            extractor.text(this.font, costText, this.leftPos + 88 - textWidth / 2, this.topPos + 72, 0xFFFFFFFF, true);
        }

        // Renderizado del tooltip si está sobre algún botón y no sobre un ítem con tooltip
        if (activeTooltip != null && this.hoveredSlot == null) {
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

            // 1. Clic en Salir
            int ex = this.leftPos + EXIT_X;
            int ey = this.topPos + EXIT_Y;
            if (mx >= ex && mx < ex + EXIT_W && my >= ey && my < ey + EXIT_H) {
                this.pressedButton = 0;
                playClickSound();
                this.onClose();
                return true;
            }

            // 2. Clic en Pestaña Forja
            int fx = this.leftPos + FORGE_TAB_X;
            int fy = this.topPos + FORGE_TAB_Y;
            if (mx >= fx && mx < fx + FORGE_TAB_W && my >= fy && my < fy + FORGE_TAB_H) {
                if (this.menu.getActiveTab() != BlacksmithMenu.TAB_FORGE) {
                    playClickSound();
                    ClientPlayNetworking.send(new Payloads.SwitchBlacksmithTabPayload(BlacksmithMenu.TAB_FORGE));
                }
                return true;
            }

            // 3. Clic en Pestaña Desguace
            int sx = this.leftPos + SALVAGE_TAB_X;
            int sy = this.topPos + SALVAGE_TAB_Y;
            if (mx >= sx && mx < sx + SALVAGE_TAB_W && my >= sy && my < sy + SALVAGE_TAB_H) {
                if (this.menu.getActiveTab() != BlacksmithMenu.TAB_SALVAGE) {
                    playClickSound();
                    ClientPlayNetworking.send(new Payloads.SwitchBlacksmithTabPayload(BlacksmithMenu.TAB_SALVAGE));
                }
                return true;
            }

            // 4. Clic en Botón Desguace
            if (this.menu.getActiveTab() == BlacksmithMenu.TAB_SALVAGE) {
                int bx = this.leftPos + SALVAGE_BTN_X;
                int by = this.topPos + SALVAGE_BTN_Y;
                if (mx >= bx && mx < bx + SALVAGE_BTN_W && my >= by && my < by + SALVAGE_BTN_H) {
                    if (!this.menu.getSlot(BlacksmithMenu.SLOT_SALVAGE_INPUT).getItem().isEmpty()) {
                        this.pressedButton = 1;
                        playClickSound();
                        ClientPlayNetworking.send(new Payloads.ExecuteSalvagePayload());
                    }
                    return true;
                }
            }

            // 5. Clic en Info
            int ix = this.leftPos + INFO_X;
            int iy = this.topPos + INFO_Y;
            if (mx >= ix && mx < ix + INFO_W && my >= iy && my < iy + INFO_H) {
                playClickSound();
                return true;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        this.pressedButton = -1;
        return super.mouseReleased(event);
    }

    private void playClickSound() {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.6f, 1.0f);
        }
    }
}
