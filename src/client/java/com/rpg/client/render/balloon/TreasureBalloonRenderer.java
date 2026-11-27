package com.rpg.client.render.balloon;

import com.rpg.RpgPerfection;
import com.rpg.client.render.tiger.ModModelLayers;
import com.rpg.entity.balloon.TreasureBalloonEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class TreasureBalloonRenderer extends MobRenderer<TreasureBalloonEntity, TreasureBalloonRenderState, TreasureBalloonModel> {

    private static final Identifier CHEST_TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/balloon/treasure_balloon_chest.png"
    );

    public TreasureBalloonRenderer(EntityRendererProvider.Context context) {
        super(context, new TreasureBalloonModel(context.bakeLayer(ModModelLayers.TREASURE_BALLOON)), 0.5F);
        this.addLayer(new BalloonRarityLayer(this));
    }

    @Override
    public TreasureBalloonRenderState createRenderState() {
        return new TreasureBalloonRenderState();
    }

    @Override
    public void extractRenderState(TreasureBalloonEntity entity, TreasureBalloonRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.rarity = entity.getRarityId();
        state.isPopped = entity.isPopped();
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
    }

    @Override
    public Identifier getTextureLocation(TreasureBalloonRenderState state) {
        return CHEST_TEXTURE;
    }
}
