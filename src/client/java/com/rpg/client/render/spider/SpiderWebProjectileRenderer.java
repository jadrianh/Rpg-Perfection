package com.rpg.client.render.spider;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.rpg.RpgPerfection;
import com.rpg.entity.spider.SpiderWebProjectileEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class SpiderWebProjectileRenderer extends ArrowRenderer<SpiderWebProjectileEntity, ArrowRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/webs/spider_web_flying.png"
    );

    private final SpiderWebProjectileModel model;

    public SpiderWebProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new SpiderWebProjectileModel(context.bakeLayer(SpiderModelLayers.SPIDER_WEB_PROJECTILE));
    }

    @Override
    public ArrowRenderState createRenderState() {
        return new ArrowRenderState();
    }

    @Override
    public void extractRenderState(SpiderWebProjectileEntity entity, ArrowRenderState state, float partialTick) {
        if (entity == null || state == null) {
            return;
        }
        super.extractRenderState(entity, state, partialTick);
    }

    @Override
    protected Identifier getTextureLocation(ArrowRenderState state) {
        return TEXTURE;
    }

    @Override
    public void submit(ArrowRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        poseStack.pushPose();
        Matrix4f m1 = new Matrix4f();
        m1.rotation(Axis.YP.rotationDegrees(state.yRot - 90.0F));
        poseStack.mulPose(m1);
        Matrix4f m2 = new Matrix4f();
        m2.rotation(Axis.ZP.rotationDegrees(state.xRot));
        poseStack.mulPose(m2);
        poseStack.scale(0.8F, 0.8F, 0.8F);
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
    }
}
