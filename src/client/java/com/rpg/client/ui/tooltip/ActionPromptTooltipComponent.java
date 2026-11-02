package com.rpg.client.ui.tooltip;

import com.rpg.RpgPerfection;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class ActionPromptTooltipComponent implements ClientTooltipComponent {

    public static final Identifier TEXTURE_L_CLICK = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/tooltip/l-click.png"
    );
    public static final Identifier TEXTURE_R_CLICK = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/tooltip/r-click.png"
    );
    public static final Identifier TEXTURE_R_CLICK_SHIFT = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/tooltip/r-click_shift.png"
    );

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
        int iconWidth = (this.icon.equals(TEXTURE_R_CLICK_SHIFT)) ? 13 : 5;
        return iconWidth + 4 + font.width(this.text);
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor extractor) {
        int iconWidth = (this.icon.equals(TEXTURE_R_CLICK_SHIFT)) ? 13 : 5;
        extractor.blit(this.icon, x, y + 2, x + iconWidth, y + 2 + 7, 0.0f, 1.0f, 0.0f, 1.0f);
    }

    @Override
    public void extractText(GuiGraphicsExtractor extractor, Font font, int x, int y) {
        int iconWidth = (this.icon.equals(TEXTURE_R_CLICK_SHIFT)) ? 13 : 5;
        extractor.text(font, this.text, x + iconWidth + 4, y + 2, 0xFFFFFFFF, true);
    }
}
