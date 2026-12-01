package com.rpg.client.render.orc;

import com.rpg.RpgPerfection;
import com.rpg.entity.orc.OrcEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;

@Environment(EnvType.CLIENT)
public class OrcRenderer extends MobRenderer<OrcEntity, OrcRenderState, OrcModel> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/orc/orc.png"
    );

    public OrcRenderer(EntityRendererProvider.Context context, ModelLayerLocationHolder layer) {
        super(context, new OrcModel(context.bakeLayer(layer.location())), 0.5F);
        this.addLayer(new OrcItemLayer(this));
    }

    public static record ModelLayerLocationHolder(net.minecraft.client.model.geom.ModelLayerLocation location) {
    }

    @Override
    public OrcRenderState createRenderState() {
        return new OrcRenderState();
    }

    @Override
    public void extractRenderState(OrcEntity entity, OrcRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        this.itemModelResolver.updateForLiving(
            state.heldItem,
            entity.getMainHandItem(),
            ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
            entity
        );
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.blockAnimationState.copyFrom(entity.blockAnimationState);
    }

    @Override
    public Identifier getTextureLocation(OrcRenderState state) {
        return TEXTURE;
    }
}
