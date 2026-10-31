package com.rpg.client.render.crocodile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rpg.RpgPerfection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class CrocodileCrownLayer extends RenderLayer<CrocodileRenderState, CrocodileModel> {

    private static final Identifier CROWN_TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/crocodile/crocodile_crown.png"
    );

    public CrocodileCrownLayer(RenderLayerParent<CrocodileRenderState, CrocodileModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, CrocodileRenderState state, float yRot, float xRot) {
        if (state.isCrowned) {
            collector.order(1).submitModel(
                this.getParentModel(),
                state,
                poseStack,
                RenderTypes.entityCutout(CROWN_TEXTURE),
                light,
                LivingEntityRenderer.getOverlayCoords(state, 0.0F),
                state.outlineColor
            );
        }
    }
}
