package com.rpg.client.ui.backpack;

import com.rpg.RpgPerfection;
import com.rpg.inventory.backpack.BackpackMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public class BackpackScreen extends AbstractContainerScreen<BackpackMenu> {

    private static final Identifier TEXTURE_BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/shulker_box.png");
    private static final Identifier TEXTURE_LOCK = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/gui/backpack/lock.png");

    public BackpackScreen(BackpackMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 166);
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(extractor, mouseX, mouseY, partialTick);

        // Atenuado suave de fondo
        extractor.fill(0, 0, this.width, this.height, 0x55000000);

        // Marco del contenedor de 176x166
        extractor.blit(
            TEXTURE_BACKGROUND,
            this.leftPos,
            this.topPos,
            this.leftPos + this.imageWidth,
            this.topPos + this.imageHeight,
            0.0f,
            176.0f / 256.0f,
            0.0f,
            166.0f / 256.0f
        );
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(extractor, mouseX, mouseY, partialTick);

        int unlocked = this.menu.getUnlockedSlots();
        List<ClientTooltipComponent> activeTooltip = null;

        // Renderizado visual de casillas bloqueadas
        for (int i = unlocked; i < BackpackMenu.CONTAINER_SIZE; i++) {
            int col = i % 9;
            int row = i / 9;
            int sx = this.leftPos + 8 + (col * 18);
            int sy = this.topPos + 18 + (row * 18);

            // Capa oscura sobre la casilla inactiva
            extractor.fill(sx, sy, sx + 18, sy + 18, 0x88000000);

            // Icono de candado (12x12) centrado en la casilla
            extractor.blit(TEXTURE_LOCK, sx + 3, sy + 3, sx + 15, sy + 15, 0.0f, 1.0f, 0.0f, 1.0f);

            if (mouseX >= sx && mouseX < sx + 18 && mouseY >= sy && mouseY < sy + 18) {
                activeTooltip = List.of(
                    ClientTooltipComponent.create(Component.translatable("backpack.rpg-perfection.locked_slot").withStyle(ChatFormatting.RED, ChatFormatting.BOLD).getVisualOrderText()),
                    ClientTooltipComponent.create(Component.translatable("backpack.rpg-perfection.locked_slot_desc").withStyle(ChatFormatting.GRAY).getVisualOrderText())
                );
            }
        }

        if (activeTooltip != null && (this.hoveredSlot == null || !this.hoveredSlot.isActive())) {
            extractor.tooltip(this.font, activeTooltip, mouseX, mouseY, DefaultTooltipPositioner.INSTANCE, null, false);
        }
    }
}
