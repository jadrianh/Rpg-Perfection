package com.rpg.client.ui.backpack;

import com.rpg.RpgPerfection;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.mutable.MutableInt;

public class ScrollBar extends AbstractWidget {

    private static final WidgetSprites SCROLL_BAR_SPRITES = new WidgetSprites(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/scroll_bar"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/scroll_bar_disabled")
    );

    private static final int SCROLL_BAR_WIDTH = 12;
    private static final int SCROLL_BAR_HEIGHT = 15;

    private final MutableInt scroll;
    private boolean grabbed;
    private int grabbedY;

    public ScrollBar(int x, int y, int height, MutableInt scroll) {
        super(x, y, SCROLL_BAR_WIDTH, height, CommonComponents.EMPTY);
        this.scroll = scroll;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        int s = this.active ? this.scroll.intValue() : 0;
        if (this.grabbed) {
            s += mouseY - this.grabbedY;
        }

        int scrollBarY = this.getY() + Mth.clamp(s, 0, this.getMaxScroll());
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLL_BAR_SPRITES.get(this.active, false), this.getX(), scrollBarY, SCROLL_BAR_WIDTH, SCROLL_BAR_HEIGHT);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.active && this.visible && PlayerDisplay.isLeftClick(event)) {
            int mx = (int) event.x();
            int my = (int) event.y();

            // Clic directo sobre el thumb del scroll
            if (PlayerDisplay.isPointInArea(mx, my, this.getX(), this.getY() + this.scroll.intValue(), SCROLL_BAR_WIDTH, SCROLL_BAR_HEIGHT) && !this.grabbed) {
                this.grabbed = true;
                this.grabbedY = my;
                return true;
            }
            // Clic en la barra fuera del thumb para saltar inmediatamente a esa posición
            else if (PlayerDisplay.isPointInArea(mx, my, this.getX(), this.getY(), this.getWidth(), this.getHeight())) {
                int targetY = my - this.getY() - (SCROLL_BAR_HEIGHT / 2);
                this.scroll.setValue(Mth.clamp(targetY, 0, this.getMaxScroll()));
                this.grabbed = true;
                this.grabbedY = my;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (this.grabbed) {
            int newScroll = this.scroll.intValue() + (int) (event.y() - this.grabbedY);
            this.scroll.setValue(Mth.clamp(newScroll, 0, this.getMaxScroll()));
            this.grabbedY = (int) event.y();
            return true;
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.grabbed && PlayerDisplay.isLeftClick(event)) {
            int newScroll = this.scroll.intValue() + (int) (event.y() - this.grabbedY);
            this.scroll.setValue(Mth.clamp(newScroll, 0, this.getMaxScroll()));
            this.grabbed = false;
            return true;
        }
        return false;
    }

    public int getMaxScroll() {
        return Math.max(1, this.getHeight() - SCROLL_BAR_HEIGHT);
    }

    public double getScroll(int mouseY) {
        int maxScroll = this.getMaxScroll();
        int s = this.active ? this.scroll.intValue() : 0;
        if (this.grabbed) {
            s += mouseY - this.grabbedY;
        }
        return maxScroll > 0 ? (double) Mth.clamp(s, 0, maxScroll) / maxScroll : 0.0;
    }

    public void scrollTo(double scrollAmount) {
        int maxScroll = this.getMaxScroll();
        int newScroll = Mth.ceil(maxScroll * Math.clamp(scrollAmount, 0.0, 1.0));
        this.scroll.setValue(Mth.clamp(newScroll, 0, maxScroll));
    }

    public boolean isGrabbed() {
        return this.grabbed;
    }
}
