package com.rpg.client.render.orc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

@Environment(EnvType.CLIENT)
public class OrcItemLayer extends RenderLayer<OrcRenderState, OrcModel> {

    public OrcItemLayer(RenderLayerParent<OrcRenderState, OrcModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light,
                       OrcRenderState state, float yRot, float xRot) {
        ItemStackRenderState heldItem = state.heldItem;
        if (heldItem.isEmpty()) return;

        poseStack.pushPose();
        this.getParentModel().translateToHand(poseStack);

        poseStack.rotateDegrees(Axis.XP, -90.0F);
        poseStack.rotateDegrees(Axis.YP, 180.0F);

        heldItem.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }
}
