package com.rpg.client.render.spider;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.rpg.RpgPerfection;
import com.rpg.entity.spider.SpiderWebEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class SpiderWebRenderer extends EntityRenderer<SpiderWebEntity, SpiderWebRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/webs/spider_web.png"
    );

    private final SpiderWebModel model;

    public SpiderWebRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new SpiderWebModel(context.bakeLayer(SpiderModelLayers.SPIDER_WEB));
    }

    @Override
    public SpiderWebRenderState createRenderState() {
        return new SpiderWebRenderState();
    }

    @Override
    public void extractRenderState(SpiderWebEntity entity, SpiderWebRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.webDieAnimationState.copyFrom(entity.webDieAnimationState);
    }

    @Override
    public void submit(SpiderWebRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        poseStack.pushPose();
        Matrix4f matrix = new Matrix4f();
        matrix.rotation(Axis.XP.rotationDegrees(180.0F));
        poseStack.mulPose(matrix);
        poseStack.translate(0.0, -1.5, 0.0);
        poseStack.scale(1.0F, 1.0F, 1.0F);
        this.model.setupAnim(state);
        collector.submitModel(
            this.model,
            state,
            poseStack,
            RenderTypes.armorCutoutNoCull(TEXTURE),
            state.lightCoords,
            OverlayTexture.NO_OVERLAY,
            state.outlineColor
        );
        poseStack.popPose();
        super.submit(state, poseStack, collector, cameraState);
    }
}
