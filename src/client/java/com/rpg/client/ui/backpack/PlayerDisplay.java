package com.rpg.client.ui.backpack;

import com.mojang.math.Axis;
import com.rpg.RpgPerfection;
import com.rpg.client.render.backpack.BackpackRenderData;
import com.rpg.client.render.backpack.BackpackRenderLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix3x2fStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.function.Supplier;

public class PlayerDisplay extends AbstractWidget {

    private static final Identifier FRAME = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack/frame");

    private final Player player;
    private final Supplier<Identifier> cosmeticSupplier;
    private float rotationX = 35.0F;
    private float rotationY = 10.0F;
    private boolean grabbed;
    private int grabbedX;
    private int grabbedY;

    private float origBodyRot;
    private float origBodyRotOld;
    private float origYaw;
    private float origYawOld;
    private float origPitch;
    private float origPitchOld;
    private float origHeadYaw;
    private float origHeadYawOld;

    private int tickCount = 0;

    public PlayerDisplay(Player player, int x, int y, int width, int height, Supplier<Identifier> cosmeticSupplier) {
        super(x, y, width, height, CommonComponents.EMPTY);
        this.player = player;
        this.cosmeticSupplier = cosmeticSupplier;
    }

    public void tick() {
        this.tickCount++;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        int widgetX = this.getX();
        int widgetY = this.getY();
        int widgetWidth = this.getWidth();
        int widgetHeight = this.getHeight();

        // 1. Marco decorativo 9-slice
        extractor.blitSprite(RenderPipelines.GUI_TEXTURED, FRAME, widgetX, widgetY, widgetWidth, widgetHeight);

        // 2. Renderizado aislado del maniquí con recorte de scissor estricto
        Matrix3x2fStack pose = extractor.pose();
        pose.pushMatrix();
        extractor.enableScissor(widgetX + 4, widgetY + 4, widgetX + widgetWidth - 4, widgetY + widgetHeight - 4);
        this.renderPlayerModel(extractor, widgetX, widgetY, widgetWidth, widgetHeight, mouseX, mouseY);
        extractor.disableScissor();
        pose.popMatrix();
    }

    public static boolean isLeftClick(MouseButtonEvent event) {
        if (event == null) return false;
        int btn = event.button();
        return btn == 0 || btn == 1 || (event.buttonInfo() != null && event.buttonInfo().button() == 1);
    }

    public static boolean isPointInArea(int x, int y, int areaX, int areaY, int areaWidth, int areaHeight) {
        return x >= areaX && x < areaX + areaWidth && y >= areaY && y < areaY + areaHeight;
    }

    public boolean isGrabbed() {
        return this.grabbed;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.active && this.visible && isLeftClick(event)) {
            if (isPointInArea((int) event.x(), (int) event.y(), this.getX() + 4, this.getY() + 4, this.getWidth() - 8, this.getHeight() - 8) && !this.grabbed) {
                this.grabbed = true;
                this.grabbedX = (int) event.x();
                this.grabbedY = (int) event.y();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.grabbed && isLeftClick(event)) {
            this.grabbed = false;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (this.grabbed) {
            this.rotationX += (float) (deltaX * 1.5);
            this.rotationY = Mth.clamp(this.rotationY + (float) (deltaY * 1.5), -89.0F, 89.0F);
            return true;
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    private void renderPlayerModel(GuiGraphicsExtractor extractor, int x, int y, int width, int height, int mouseX, int mouseY) {
        if (this.player == null) {
            return;
        }

        this.captureValues();
        this.overrideValues();

        Quaternionf playerRotation = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf cameraRotation = new Quaternionf();
        cameraRotation.mul(Axis.XN.rotationDegrees(this.rotationY));
        cameraRotation.mul(Axis.YP.rotationDegrees(this.rotationX));
        playerRotation.mul(cameraRotation);

        EntityRenderState state = createPlayerRenderState(this.player);

        if (state instanceof LivingEntityRenderState livingState) {
            livingState.bodyRot = 0.0F;
            livingState.yRot = 0.0F;
            livingState.xRot = 0.0F;
            livingState.boundingBoxWidth /= livingState.scale;
            livingState.boundingBoxHeight /= livingState.scale;
            livingState.scale = 1.0F;
        }

        if (state instanceof AvatarRenderState avatarState) {
            Identifier cosmetic = this.cosmeticSupplier != null ? this.cosmeticSupplier.get() : null;
            avatarState.setData(BackpackRenderLayer.BACKPACK_DATA_KEY, new BackpackRenderData(
                cosmetic,
                0.0,
                0.0F,
                (float) this.tickCount,
                true
            ));
            avatarState.showCape = false;
        }

        Vector3f box = new Vector3f(0.0F, state.boundingBoxHeight / 2.0F + 0.0625F, 0.0F);
        extractor.entity(state, 70.0F, box, playerRotation, cameraRotation, x, y, x + width, y + height);

        this.restoreValues();
    }

    private static EntityRenderState createPlayerRenderState(LivingEntity entity) {
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        EntityRenderer<? super LivingEntity, ?> renderer = dispatcher.getRenderer(entity);
        EntityRenderState state = renderer.createRenderState(entity, 1.0F);
        state.lightCoords = 15728880;
        state.shadowPieces.clear();
        state.outlineColor = 0;
        return state;
    }

    private void captureValues() {
        this.origBodyRot = this.player.yBodyRot;
        this.origBodyRotOld = this.player.yBodyRotO;
        this.origYaw = this.player.getYRot();
        this.origYawOld = this.player.yRotO;
        this.origPitch = this.player.getXRot();
        this.origPitchOld = this.player.xRotO;
        this.origHeadYaw = this.player.yHeadRot;
        this.origHeadYawOld = this.player.yHeadRotO;
    }

    private void overrideValues() {
        this.player.yBodyRot = 0.0F;
        this.player.yBodyRotO = 0.0F;
        this.player.setYRot(0.0F);
        this.player.yRotO = 0.0F;
        this.player.setXRot(15.0F);
        this.player.xRotO = 15.0F;
        this.player.yHeadRot = 0.0F;
        this.player.yHeadRotO = 0.0F;
    }

    private void restoreValues() {
        this.player.yBodyRot = this.origBodyRot;
        this.player.yBodyRotO = this.origBodyRotOld;
        this.player.setYRot(this.origYaw);
        this.player.yRotO = this.origYawOld;
        this.player.setXRot(this.origPitch);
        this.player.xRotO = this.origPitchOld;
        this.player.yHeadRot = this.origHeadYaw;
        this.player.yHeadRotO = this.origHeadYawOld;
    }
}
