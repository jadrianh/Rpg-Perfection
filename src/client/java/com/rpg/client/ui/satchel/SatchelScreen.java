package com.rpg.client.ui.satchel;

import com.rpg.RpgPerfection;
import com.rpg.client.key.SatchelKeyBinding;
import com.rpg.inventory.satchel.SatchelMenu;
import com.rpg.item.SatchelItem;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;

public class SatchelScreen extends AbstractContainerScreen<SatchelMenu> {

    private static final Identifier TEXTURE_CONTAINER = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final Identifier SATCHEL_INVENTORY_SPRITE = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "satchel_inventory");

    public SatchelScreen(SatchelMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 132);
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 39;
    }

    @Override
    protected void init() {
        super.init();
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(ModSoundEvents.SATCHEL_OPEN, 1.0F, 1.0F);
        }
    }

    @Override
    public void onClose() {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(ModSoundEvents.SATCHEL_CLOSE, 1.0F, 1.2F);
        }
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(extractor, mouseX, mouseY, partialTick);

        // Fondo atenuado
        extractor.fill(0, 0, this.width, this.height, 0x55000000);

        // 1. Parte superior del marco (176x32)
        extractor.blit(
            TEXTURE_CONTAINER,
            this.leftPos,
            this.topPos,
            this.leftPos + this.imageWidth,
            this.topPos + 32,
            0.0f,
            176.0f / 256.0f,
            0.0f,
            32.0f / 256.0f
        );

        // 2. Sección del inventario del jugador (176x100)
        extractor.blit(
            TEXTURE_CONTAINER,
            this.leftPos,
            this.topPos + 32,
            this.leftPos + this.imageWidth,
            this.topPos + this.imageHeight,
            0.0f,
            176.0f / 256.0f,
            126.0f / 256.0f,
            222.0f / 256.0f
        );

        // 3. Contenedor estilizado de la bolsa (118x27) centrado horizontalmente
        int dyeColor = SatchelItem.getColor(this.menu.getSatchelStack());
        extractor.blitSprite(
            RenderPipelines.GUI_TEXTURED,
            SATCHEL_INVENTORY_SPRITE,
            this.leftPos + 29,
            this.topPos + 13,
            118,
            27,
            dyeColor | 0xFF000000
        );
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (super.keyPressed(event)) {
            return true;
        }

        // Si se presiona la tecla de la bolsa (B) o de inventario (E), cerrar
        if ((SatchelKeyBinding.TOGGLE_SATCHEL != null && SatchelKeyBinding.TOGGLE_SATCHEL.matches(event))
            || (this.minecraft != null && this.minecraft.options.keyInventory.matches(event))) {
            this.onClose();
            return true;
        }

        return false;
    }
}
