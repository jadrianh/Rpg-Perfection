package com.rpg.client.render.cave;

import com.rpg.RpgPerfection;
import com.rpg.client.render.tiger.ModModelLayers;
import com.rpg.entity.cave.RatEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class RatRenderer extends MobRenderer<RatEntity, RatRenderState, RatModel> {

    private static final Identifier[] TEXTURES = {
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/rat/black_rat.png"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/rat/blue_rat.png"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/rat/brown_rat.png"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/rat/gray_rat.png"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/rat/white_rat.png")
    };

    public RatRenderer(EntityRendererProvider.Context context) {
        super(context, new RatModel(context.bakeLayer(ModModelLayers.RAT)), 0.3F);
    }

    @Override
    public RatRenderState createRenderState() {
        return new RatRenderState();
    }

    @Override
    public void extractRenderState(RatEntity entity, RatRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.variantId = entity.getVariantId();
        state.isPassenger = entity.isPassenger();
    }

    @Override
    public Identifier getTextureLocation(RatRenderState state) {
        int id = state.variantId;
        if (id >= 0 && id < TEXTURES.length) {
            return TEXTURES[id];
        }
        return TEXTURES[0];
    }
}
