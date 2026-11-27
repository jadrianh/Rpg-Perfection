package com.rpg.client.ui.backpack;

import com.rpg.RpgPerfection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

public class BackpackButton extends AbstractWidget {

    public static final WidgetSprites SPRITES = new WidgetSprites(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/button_enabled"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/button_disabled"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/button_enabled_focused")
    );

    @FunctionalInterface
    public interface OnPress {
        void onPress(BackpackButton button);
    }

    private final OnPress onPress;
    private Identifier icon;
    private int iconWidth = 10;
    private int iconHeight = 10;

    public BackpackButton(int x, int y, int width, int height, Component label, OnPress onPress) {
        super(x, y, width, height, label != null ? label : CommonComponents.EMPTY);
        this.onPress = onPress;
    }

    public BackpackButton setIcon(Identifier icon, int iconWidth, int iconHeight) {
        this.icon = icon;
        this.iconWidth = iconWidth;
        this.iconHeight = iconHeight;
        return this;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        Identifier sprite = SPRITES.get(this.active, this.isHoveredOrFocused());
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, this.getX(), this.getY(), this.getWidth(), this.getHeight());

        // 1. Icono centrado si existe
        if (this.icon != null) {
            int ix = this.getX() + (this.getWidth() - this.iconWidth) / 2;
            int iy = this.getY() + (this.getHeight() - this.iconHeight) / 2;
            extractor.blitSprite(RenderPipelines.GUI_TEXTURED, this.icon, ix, iy, this.iconWidth, this.iconHeight);
        }

        // 2. Texto centrado si existe
        Component msg = this.getMessage();
        if (msg != null && !msg.getString().isEmpty()) {
            Font font = Minecraft.getInstance().font;
            int textWidth = font.width(msg);
            int tx = this.getX() + (this.getWidth() - textWidth) / 2;
            int ty = this.getY() + (this.getHeight() - 8) / 2;
            int color = this.active ? 0xFFFFFFFF : 0xFFA0A0A0;
            extractor.text(font, msg, tx, ty, color, true);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.active && this.visible && PlayerDisplay.isLeftClick(event)) {
            int mx = (int) event.x();
            int my = (int) event.y();
            if (PlayerDisplay.isPointInArea(mx, my, this.getX(), this.getY(), this.getWidth(), this.getHeight())) {
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                if (this.onPress != null) {
                    this.onPress.onPress(this);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!this.active || !this.visible) {
            return false;
        }
        if (event.key() == 257 || event.key() == 32 || event.key() == 335) { // Enter, Space, Numpad Enter
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            if (this.onPress != null) {
                this.onPress.onPress(this);
            }
            return true;
        }
        return false;
    }
}
