package com.rpg.client.render.illager;

import com.rpg.RpgPerfection;
import com.rpg.client.render.tiger.ModModelLayers;
import com.rpg.entity.illager.IceologerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class IceologerRenderer extends MobRenderer<IceologerEntity, IceologerRenderState, IceologerModel> {

    private static final Identifier ICEOLOGER_LOCATION = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/illager/iceologer.png"
    );

    public IceologerRenderer(EntityRendererProvider.Context context) {
        super(context, new IceologerModel(context.bakeLayer(ModModelLayers.ICEOLOGER)), 0.5F);
    }

    @Override
    public IceologerRenderState createRenderState() {
        return new IceologerRenderState();
    }

    @Override
    public void extractRenderState(IceologerEntity entity, IceologerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isCastingSpell = entity.isCastingSpell();
    }

    @Override
    public Identifier getTextureLocation(IceologerRenderState state) {
        return ICEOLOGER_LOCATION;
    }
}
