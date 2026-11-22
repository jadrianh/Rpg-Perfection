package com.rpg.client.render.satchel;

import com.rpg.RpgPerfection;
import com.rpg.inventory.satchel.SatchelData;
import com.rpg.inventory.satchel.SatchelInventory;
import com.rpg.item.SatchelItem;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

import java.awt.Color;

public class SatchelHotbarOverlay implements HudElement {

    public static final Identifier SATCHEL_HOTBAR = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "satchel_hotbar");
    public static final Identifier SATCHEL_HOTBAR_SELECTION = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "satchel_hotbar_selection");

    private long startTime = 0L;
    private long endTime = 0L;
    private boolean lastState = false;
    private float currentYOffset = 24.0F;
    private float yOffsetOnChange = 24.0F;
    private int lastColor = SatchelItem.DEFAULT_COLOR;

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui == null || mc.gui.hud == null || mc.gui.hud.isHidden() || mc.player == null) {
            return;
        }

        if (mc.gameMode != null && mc.gameMode.getPlayerMode() == GameType.SPECTATOR) {
            return;
        }

        SatchelData data = SatchelData.get(mc.player);
        boolean canAccess = (data != null && data.canAccess());

        if (canAccess) {
            int tint = SatchelItem.getColor(data.getSatchelStack());
            if (tint != -1) {
                this.lastColor = tint;
            }
        }

        boolean isActive = canAccess && data.isActive();
        long now = System.currentTimeMillis();

        if (isActive != this.lastState) {
            this.lastState = isActive;
            this.startTime = now;
            this.endTime = now + 300L;
            this.yOffsetOnChange = this.currentYOffset;
        }

        float progress = (this.endTime > this.startTime)
            ? Mth.clamp((float) (now - this.startTime) / (float) (this.endTime - this.startTime), 0.0F, 1.0F)
            : 1.0F;

        float targetY = isActive ? 0.0F : 24.0F;
        float eased = (progress == 1.0F) ? 1.0F : (float) (1.0D - Math.pow(2.0D, -10.0D * progress));
        this.currentYOffset = this.yOffsetOnChange + (targetY - this.yOffsetOnChange) * eased;

        if (this.currentYOffset >= 23.95F || data == null) {
            return; // Oculta bajo la pantalla cuando está inactiva
        }

        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        int startX = screenWidth / 2 - 91;
        int startY = screenHeight - 22;
        int drawY = Math.round(startY + this.currentYOffset);
        int offsetPixels = data.getHotbarOffset() * 20;

        extractor.nextStratum();

        // 1. Fondo de barra de acceso rápido de la bolsa (120x22 para 6 ranuras)
        extractor.blitSprite(
            RenderPipelines.GUI_TEXTURED,
            SATCHEL_HOTBAR,
            startX + 1 + offsetPixels,
            drawY,
            120,
            22,
            this.lastColor | 0xFF000000
        );

        // 2. Marco de selección de ranura si está en el rango de la satchel
        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        if (data.isSlotInSatchel(selectedSlot)) {
            int r = (this.lastColor >> 16) & 0xFF;
            int g = (this.lastColor >> 8) & 0xFF;
            int b = this.lastColor & 0xFF;
            float[] hsb = Color.RGBtoHSB(r, g, b, null);
            hsb[0] = Math.max(0.0F, hsb[0] - 0.01F);
            hsb[1] = Math.max(0.0F, hsb[1] - 0.10F);
            hsb[2] = Math.min(1.0F, hsb[2] + 0.10F);
            int selColor = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]) | 0xFF000000;

            extractor.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                SATCHEL_HOTBAR_SELECTION,
                startX - 1 + selectedSlot * 20,
                drawY - 1,
                24,
                24,
                selColor
            );
        }

        // 3. Renderizado de ítems contenidos en la bolsa
        SatchelInventory inv = data.getSatchelInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty()) {
                int itemX = startX + 3 + offsetPixels + i * 20;
                int itemY = drawY + 3;
                extractor.item(stack, itemX, itemY);
                extractor.itemDecorations(mc.font, stack, itemX, itemY);
            }
        }
    }
}
