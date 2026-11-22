package com.rpg.client.render.marine;

import com.rpg.RpgPerfection;
import com.rpg.client.render.tiger.ModModelLayers;
import com.rpg.entity.marine.CrabEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class CrabRenderer extends MobRenderer<CrabEntity, CrabRenderState, CrabModel> {

    private static final Identifier[] TEXTURES = new Identifier[] {
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/crab/crab_0.png"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/crab/crab_1.png"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/crab/crab_2.png"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/crab/crab_3.png"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/crab/crab_4.png")
    };

    public CrabRenderer(EntityRendererProvider.Context context) {
        super(context, new CrabModel(), 0.3F);
    }

    @Override
    public CrabRenderState createRenderState() {
        return new CrabRenderState();
    }

    @Override
    public void extractRenderState(CrabEntity entity, CrabRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entityId = entity.getId();
        state.variant = entity.getVariant();
    }

    @Override
    public Identifier getTextureLocation(CrabRenderState state) {
        int v = Math.max(0, Math.min(TEXTURES.length - 1, state.variant));
        return TEXTURES[v];
    }
}
