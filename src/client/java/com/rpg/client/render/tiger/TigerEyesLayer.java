package com.rpg.client.render.tiger;

import com.rpg.RpgPerfection;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class TigerEyesLayer extends EyesLayer<TigerRenderState, TigerModel> {

    private static final RenderType EYES = RenderTypes.eyes(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/tiger/tiger_eyes.png")
    );
    private static final RenderType EYES_WHITE = RenderTypes.eyes(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/tiger/tiger_white_eyes.png")
    );
    private static final RenderType EYES_ANGRY = RenderTypes.eyes(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/tiger/tiger_angry_eyes.png")
    );

    public TigerEyesLayer(RenderLayerParent<TigerRenderState, TigerModel> renderer) {
        super(renderer);
    }

    @Override
    public RenderType renderType() {
        return EYES;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, TigerRenderState state, float yRot, float xRot) {
        if (!state.isSleeping) {
            int brightness = Math.max(state.blockLight, state.skyLight);
            if (brightness < 7 || state.isAngry) {
                RenderType type = state.isAngry ? EYES_ANGRY : (state.isWhite ? EYES_WHITE : EYES);
                collector.order(1).submitModel(this.getParentModel(), state, poseStack, type, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
            }
        }
    }
}
