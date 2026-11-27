package com.rpg.client.render.balloon;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rpg.entity.balloon.TreasureBalloonRarity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class BalloonRarityLayer extends RenderLayer<TreasureBalloonRenderState, TreasureBalloonModel> {

    public BalloonRarityLayer(RenderLayerParent<TreasureBalloonRenderState, TreasureBalloonModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, TreasureBalloonRenderState state, float yRot, float xRot) {
        if (state.isPopped) {
            return;
        }

        Identifier texture = TreasureBalloonRarity.byId(state.rarity).getTextureLocation();
        RenderType renderType = RenderTypes.entityCutout(texture, false);
        collector.order(1).submitModel(this.getParentModel(), state, poseStack, renderType, light, OverlayTexture.NO_OVERLAY, -1);
    }
}
