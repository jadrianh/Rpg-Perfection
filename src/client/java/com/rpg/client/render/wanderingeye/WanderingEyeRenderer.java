package com.rpg.client.render.wanderingeye;

import com.rpg.RpgPerfection;
import com.rpg.client.render.tiger.ModModelLayers;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class WanderingEyeRenderer extends MobRenderer<com.rpg.entity.wanderingeye.WanderingEyeEntity, WanderingEyeRenderState, WanderingEyeModel> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/wandering_eye.png"
    );

    public WanderingEyeRenderer(EntityRendererProvider.Context context) {
        super(context, new WanderingEyeModel(context.bakeLayer(ModModelLayers.WANDERING_EYE)), 0.5F);
    }

    @Override
    public WanderingEyeRenderState createRenderState() {
        return new WanderingEyeRenderState();
    }

    @Override
    public void extractRenderState(com.rpg.entity.wanderingeye.WanderingEyeEntity entity, WanderingEyeRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.flyAnimationState.copyFrom(entity.flyAnimationState);
    }

    @Override
    public Identifier getTextureLocation(WanderingEyeRenderState state) {
        return TEXTURE;
    }
}