package com.rpg.client.render.goblin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Arma como malla, anclada a la mano derecha del modelo vanilla. */
@Environment(EnvType.CLIENT)
public class GoblinItemLayer extends RenderLayer<GoblinRenderState, GoblinModel> {

    public GoblinItemLayer(RenderLayerParent<GoblinRenderState, GoblinModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light,
                       GoblinRenderState state, float yRot, float xRot) {
        ItemStackRenderState heldItem = state.heldItem;
        if (heldItem.isEmpty()) {
            return;
        }

        poseStack.pushPose();
        this.getParentModel().translateToHand(poseStack);

        // Mismo ajuste que ItemInHandLayer usa para los jugadores en tercera persona.
        // El transform de display del item ya viene aplicado desde el ItemDisplayContext,
        // así que aquí solo se coloca el origen en la palma de la mano.
        poseStack.rotateDegrees(Axis.XP, -90.0F);
        poseStack.rotateDegrees(Axis.YP, 180.0F);
        poseStack.translate(1.0F / 16.0F, 2.0F / 16.0F, -10.0F / 16.0F);

        heldItem.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }
}
