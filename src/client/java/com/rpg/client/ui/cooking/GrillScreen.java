package com.rpg.client.ui.cooking;

import com.rpg.RpgPerfection;
import com.rpg.cooking.menu.GrillMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class GrillScreen extends AbstractContainerScreen<GrillMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/gui/grill/grill.png");
    private static final Identifier FUEL_TEXTURE = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/gui/grill/fuel_length.png");
    private static final Identifier ARROW_TEXTURE = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/gui/grill/grill_overlay.png");

    public GrillScreen(GrillMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 166);
        this.titleLabelX = 30;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(extractor, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;

        extractor.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0.0f, 0.0f, this.imageWidth, this.imageHeight, 256, 256);

        if (this.menu.isLit()) {
            int flameHeight = Mth.ceil(this.menu.getLitProgress() * 15.0f);
            if (flameHeight > 0) {
                extractor.blit(
                    RenderPipelines.GUI_TEXTURED,
                    FUEL_TEXTURE,
                    x + 48,
                    y + 36 + 15 - flameHeight,
                    0.0f,
                    (float) (15 - flameHeight),
                    17,
                    flameHeight,
                    17,
                    15
                );
            }
        }

        int arrowWidth = Mth.ceil(this.menu.getBurnProgress() * 24.0f);
        if (arrowWidth > 0) {
            extractor.blit(
                RenderPipelines.GUI_TEXTURED,
                ARROW_TEXTURE,
                x + 89,
                y + 35,
                0.0f,
                0.0f,
                arrowWidth,
                16,
                24,
                16
            );
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(extractor, mouseX, mouseY, partialTick);
    }
}
