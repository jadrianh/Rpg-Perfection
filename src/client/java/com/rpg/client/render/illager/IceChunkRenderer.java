package com.rpg.client.render.illager;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rpg.RpgPerfection;
import com.rpg.client.render.tiger.ModModelLayers;
import com.rpg.entity.illager.IceChunkEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class IceChunkRenderer extends EntityRenderer<IceChunkEntity, IceChunkRenderState> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/illager/ice_chunk.png"
    );

    private final IceChunkModel model;

    public IceChunkRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new IceChunkModel(context.bakeLayer(ModModelLayers.ICE_CHUNK));
    }

    @Override
    public boolean shouldRender(IceChunkEntity entity, Frustum frustum, double camX, double camY, double camZ, float partialTicks) {
        // Garantiza que la entidad nunca sea ocultada prematuramente por el frustum culling
        return true;
    }

    @Override
    public IceChunkRenderState createRenderState() {
        return new IceChunkRenderState();
    }

    @Override
    public void extractRenderState(IceChunkEntity entity, IceChunkRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.isShaking = entity.isShaking();
        state.phase = entity.getPhase();
        state.ageInTicks = (float) entity.tickCount + partialTick;
    }

    @Override
    public void submit(IceChunkRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        poseStack.pushPose();
        // Transformación estándar de modelo de entidad (escala invertida para conservar orientación de normales):
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.501F, 0.0F);

        if (state.isShaking) {
            float shakeX = Mth.sin(state.ageInTicks * 3.0F) * 0.08F;
            float shakeZ = Mth.cos(state.ageInTicks * 3.0F) * 0.08F;
            poseStack.translate(shakeX, 0.0F, shakeZ);
        }

        this.model.setupAnim(state);
        // RenderType translúcido para el hielo con texturas ARGB
        collector.submitModel(
            this.model,
            state,
            poseStack,
            RenderTypes.entityTranslucent(TEXTURE),
            state.lightCoords,
            OverlayTexture.NO_OVERLAY,
            state.outlineColor
        );
        poseStack.popPose();
        super.submit(state, poseStack, collector, cameraState);
    }
}
