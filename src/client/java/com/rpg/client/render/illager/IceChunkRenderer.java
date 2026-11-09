package com.rpg.client.render.illager;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.rpg.RpgPerfection;
import com.rpg.client.render.tiger.ModModelLayers;
import com.rpg.entity.illager.IceChunkEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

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
        Matrix4f matrix = new Matrix4f();
        matrix.rotation(Axis.XP.rotationDegrees(180.0F));
        poseStack.mulPose(matrix);
        poseStack.translate(0.0, -1.5, 0.0);

        if (state.isShaking) {
            float shakeX = Mth.sin(state.ageInTicks * 2.0F) * 0.05F;
            float shakeZ = Mth.cos(state.ageInTicks * 2.0F) * 0.05F;
            poseStack.translate(shakeX, 0.0, shakeZ);
        }

        this.model.setupAnim(state);
        collector.submitModel(
            this.model,
            state,
            poseStack,
            RenderTypes.entityCutout(TEXTURE),
            state.lightCoords,
            OverlayTexture.NO_OVERLAY,
            state.outlineColor
        );
        poseStack.popPose();
        super.submit(state, poseStack, collector, cameraState);
    }
}
