package com.rpg.client.render.bear;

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
public class GrizzlyHoneyLayer extends RenderLayer<GrizzlyBearRenderState, GrizzlyBearModel> {

    private static final Identifier HONEY_TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/bear/grizzly_bear_honey.png"
    );

    public GrizzlyHoneyLayer(RenderLayerParent<GrizzlyBearRenderState, GrizzlyBearModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, GrizzlyBearRenderState state, float yRot, float xRot) {
        if (state.isHoneyed) {
            collector.order(1).submitModel(
                this.getParentModel(),
                state,
                poseStack,
                RenderTypes.entityTranslucent(HONEY_TEXTURE),
                light,
                LivingEntityRenderer.getOverlayCoords(state, 0.0F),
                state.outlineColor
            );
        }
    }
}
