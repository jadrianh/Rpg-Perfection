package com.rpg.client.render.bear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class GrizzlyItemLayer extends RenderLayer<GrizzlyBearRenderState, GrizzlyBearModel> {

    public GrizzlyItemLayer(RenderLayerParent<GrizzlyBearRenderState, GrizzlyBearModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, GrizzlyBearRenderState state, float yRot, float xRot) {
        ItemStackRenderState heldItem = state.heldItem;
        if (heldItem.isEmpty()) {
            return;
        }

        poseStack.pushPose();

        if (state.isBaby) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
            poseStack.translate(0.0, 1.5, 0.1);
        }

        // Posicionar relativo al brazo derecho del modelo del oso
        this.getParentModel().translateToHand(poseStack);

        if (state.isSitting || state.isEating) {
            // Posición sentada estilo panda: sujetando la comida y llevándola hacia la boca
            float eatOffset = 0.0F;
            if (state.isEating) {
                eatOffset = Mth.sin(state.ageInTicks * 0.6F) * 0.04F;
            }

            poseStack.translate(0.08F, 0.72F + eatOffset, -0.25F);
            poseStack.rotateDegrees(Axis.YP, 15.0F);
            poseStack.rotateDegrees(Axis.XP, 85.0F);
            poseStack.scale(0.8F, 0.8F, 0.8F);
        } else {
            // En cuatro patas sosteniendo en la garra
            poseStack.translate(0.1F, 0.7F, -0.2F);
            poseStack.rotateDegrees(Axis.XP, 90.0F);
            poseStack.scale(0.7F, 0.7F, 0.7F);
        }

        heldItem.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }
}
