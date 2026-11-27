package com.rpg.client.render.predator.dragullager;

import com.rpg.RpgPerfection;
import com.rpg.entity.predator.dragullager.VampireBatEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ambient.BatModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.BatRenderState;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class VampireBatRenderer extends MobRenderer<VampireBatEntity, BatRenderState, BatModel> {

    private static final Identifier BAT_LOCATION = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/dragullager/vampire_bat.png"
    );

    public VampireBatRenderer(EntityRendererProvider.Context context) {
        super(context, new BatModel(context.bakeLayer(ModelLayers.BAT)), 0.25F);
    }

    @Override
    public Identifier getTextureLocation(BatRenderState state) {
        return BAT_LOCATION;
    }

    @Override
    public BatRenderState createRenderState() {
        return new BatRenderState();
    }

    @Override
    public void extractRenderState(VampireBatEntity entity, BatRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.isResting = entity.isResting();
    }
}
