package com.rpg.client.gui.widget;

import com.rpg.RpgPerfection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.function.Consumer;

public class ArtifactExpandButton extends AbstractWidget {

    private static final Identifier TEXTURE_NORMAL = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/artifacts.png"
    );
    private static final Identifier TEXTURE_HOVER = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/artifacts_hover.png"
    );
    private static final Identifier TEXTURE_ACTIVE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/common/artifacts_active.png"
    );

    private boolean expanded = false;
    private final Consumer<ArtifactExpandButton> onPress;

    public ArtifactExpandButton(int x, int y, int width, int height, Consumer<ArtifactExpandButton> onPress) {
        super(x, y, width, height, Component.translatable("rpg.gui.artifacts"));
        this.onPress = onPress;
        this.updateTooltipText();
    }

    public boolean isExpanded() {
        return this.expanded;
    }

    public void setExpanded(boolean expanded) {
        this.expanded = expanded;
        this.updateTooltipText();
    }

    private void updateTooltipText() {
        Component text = this.expanded
            ? Component.translatable("rpg.gui.artifacts.collapse")
            : Component.translatable("rpg.gui.artifacts.expand");
        this.setTooltip(Tooltip.create(text));
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        int btn = event.button();
        boolean isLeft = (btn == 0 || btn == 1 || (event.buttonInfo() != null && event.buttonInfo().button() == 1));
        if (isLeft) {
            this.expanded = !this.expanded;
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
        if (this.expanded) {
            texture = TEXTURE_ACTIVE;
        } else if (hovered) {
            texture = TEXTURE_HOVER;
        } else {
            texture = TEXTURE_NORMAL;
        }

        extractor.blit(texture, x0, y0, x1, y1, 0.0f, 1.0f, 0.0f, 1.0f);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration) {
        this.defaultButtonNarrationText(narration);
    }
}
