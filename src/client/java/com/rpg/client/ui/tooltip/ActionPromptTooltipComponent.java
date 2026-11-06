package com.rpg.client.ui.tooltip;

import com.rpg.RpgPerfection;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Componente oficial de tooltip para acciones del usuario con el ratón.
 * Estandariza los colores según la interacción nativa de los iconos:
 * - Clic derecho: Verde (§a)
 * - Clic izquierdo: Aqua (§b)
 * - Clic + Shift: Oro / Naranja (§6)
 */
public class ActionPromptTooltipComponent implements ClientTooltipComponent {

    public static final Identifier TEXTURE_L_CLICK = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/tooltip/l-click.png"
    );
    public static final Identifier TEXTURE_R_CLICK = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/tooltip/r-click.png"
    );
    public static final Identifier TEXTURE_L_CLICK_SHIFT = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/tooltip/l-click_shift.png"
    );
    public static final Identifier TEXTURE_R_CLICK_SHIFT = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/tooltip/r-click_shift.png"
    );

    private final Identifier icon;
    private final Component text;

    public ActionPromptTooltipComponent(Identifier icon, Component text) {
        this.icon = icon;
        this.text = standardizeColor(icon, text);
    }

    public static ActionPromptTooltipComponent leftClick(String label) {
        return new ActionPromptTooltipComponent(TEXTURE_L_CLICK, Component.literal(label));
    }

    public static ActionPromptTooltipComponent rightClick(String label) {
        return new ActionPromptTooltipComponent(TEXTURE_R_CLICK, Component.literal(label));
    }

    public static ActionPromptTooltipComponent leftClickShift(String label) {
        return new ActionPromptTooltipComponent(TEXTURE_L_CLICK_SHIFT, Component.literal(label));
    }

    public static ActionPromptTooltipComponent rightClickShift(String label) {
        return new ActionPromptTooltipComponent(TEXTURE_R_CLICK_SHIFT, Component.literal(label));
    }

    private static Component standardizeColor(Identifier icon, Component input) {
        String raw = input.getString();
        if (raw.startsWith("§") && raw.length() >= 2) {
            raw = raw.substring(2);
        } else if (raw.startsWith("&") && raw.length() >= 2) {
            raw = raw.substring(2);
        }

        String colorCode;
        if (icon.equals(TEXTURE_R_CLICK)) {
            colorCode = "§a"; // right click -> green (&a)
        } else if (icon.equals(TEXTURE_L_CLICK)) {
            colorCode = "§b"; // left click -> aqua (&b)
        } else if (icon.equals(TEXTURE_L_CLICK_SHIFT) || icon.equals(TEXTURE_R_CLICK_SHIFT)) {
            colorCode = "§6"; // left/right click + shift -> gold / orange (&6)
        } else {
            colorCode = "§f";
        }

        return Component.literal(colorCode + raw);
    }

    @Override
    public int getHeight(Font font) {
        return 12;
    }

    @Override
    public int getWidth(Font font) {
        int iconWidth = isWideIcon() ? 13 : 5;
        return iconWidth + 4 + font.width(this.text);
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor extractor) {
        int iconWidth = isWideIcon() ? 13 : 5;
        extractor.blit(this.icon, x, y + 2, x + iconWidth, y + 2 + 7, 0.0f, 1.0f, 0.0f, 1.0f);
    }

    @Override
    public void extractText(GuiGraphicsExtractor extractor, Font font, int x, int y) {
        int iconWidth = isWideIcon() ? 13 : 5;
        extractor.text(font, this.text, x + iconWidth + 4, y + 2, 0xFFFFFFFF, true);
    }

    private boolean isWideIcon() {
        return this.icon.equals(TEXTURE_R_CLICK_SHIFT) || this.icon.equals(TEXTURE_L_CLICK_SHIFT);
    }
}
