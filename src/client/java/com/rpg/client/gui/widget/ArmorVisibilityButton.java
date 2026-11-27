package com.rpg.client.gui.widget;

import com.rpg.RpgPerfection;
import com.rpg.client.state.ArtifactClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.function.Consumer;

public class ArmorVisibilityButton extends AbstractWidget {

    private static final Identifier TEXTURE_SHOW = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/armor_show.png"
    );
    private static final Identifier TEXTURE_SHOW_HOVER = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/armor_show_hover.png"
    );
    private static final Identifier TEXTURE_HIDE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/armor_hide.png"
    );
    private static final Identifier TEXTURE_HIDE_HOVER = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/armor_hide_hover.png"
    );

    private final Consumer<ArmorVisibilityButton> onPress;

    public ArmorVisibilityButton(int x, int y, int width, int height, Consumer<ArmorVisibilityButton> onPress) {
        super(x, y, width, height, Component.translatable("rpg.gui.armor"));
        this.onPress = onPress;
        this.updateTooltipText();
    }

    public void updateTooltipText() {
        Component text = ArtifactClientState.isArmorHidden()
            ? Component.translatable("rpg.gui.armor.show")
            : Component.translatable("rpg.gui.armor.hide");
        this.setTooltip(Tooltip.create(text));
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        int btn = event.button();
        boolean isLeft = (btn == 0 || btn == 1 || (event.buttonInfo() != null && event.buttonInfo().button() == 1));
        if (isLeft) {
            ArtifactClientState.toggleArmorHidden();
            playButtonClickSound(Minecraft.getInstance().getSoundManager());
            this.updateTooltipText();
            if (this.onPress != null) {
                this.onPress.accept(this);
            }
        }
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        int x0 = this.getX();
        int y0 = this.getY();
        int x1 = x0 + this.getWidth();
        int y1 = y0 + this.getHeight();
        boolean hovered = this.isHovered();

        Identifier texture;
        if (ArtifactClientState.isArmorHidden()) {
            texture = hovered ? TEXTURE_HIDE_HOVER : TEXTURE_HIDE;
        } else {
            texture = hovered ? TEXTURE_SHOW_HOVER : TEXTURE_SHOW;
        }

        extractor.blit(texture, x0, y0, x1, y1, 0.0f, 1.0f, 0.0f, 1.0f);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration) {
        this.defaultButtonNarrationText(narration);
    }
}
