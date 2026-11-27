package com.rpg.client.render.marine;

import com.rpg.RpgPerfection;
import com.rpg.client.render.tiger.ModModelLayers;
import com.rpg.entity.marine.TideguardEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class TideguardRenderer extends MobRenderer<TideguardEntity, TideguardRenderState, TideguardModel> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/tideguard/tideguard.png"
    );

    public TideguardRenderer(EntityRendererProvider.Context context) {
        super(context, new TideguardModel(), 0.6F);
    }

    @Override
    public TideguardRenderState createRenderState() {
        return new TideguardRenderState();
    }

    @Override
    public void extractRenderState(TideguardEntity entity, TideguardRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entityId = entity.getId();
        state.shields = entity.getShields();
    }

    @Override
    public Identifier getTextureLocation(TideguardRenderState state) {
        return TEXTURE;
    }
}
