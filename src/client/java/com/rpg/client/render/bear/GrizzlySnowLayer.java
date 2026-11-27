package com.rpg.client.render.bear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rpg.RpgPerfection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class GrizzlySnowLayer extends RenderLayer<GrizzlyBearRenderState, GrizzlyBearModel> {

    private static final Identifier SNOW_TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/bear/grizzly_bear_snowy.png"
    );

    public GrizzlySnowLayer(RenderLayerParent<GrizzlyBearRenderState, GrizzlyBearModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, GrizzlyBearRenderState state, float yRot, float xRot) {
        if (state.isSnowy) {
            renderColoredCutoutModel(this.getParentModel(), SNOW_TEXTURE, poseStack, collector, light, state, -1, state.outlineColor);
        }
    }
}
