package com.rpg.client.render.crocodile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rpg.RpgPerfection;
import com.rpg.client.render.tiger.ModModelLayers;
import com.rpg.entity.crocodile.CrocodileEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class CrocodileRenderer extends MobRenderer<CrocodileEntity, CrocodileRenderState, CrocodileModel> {

    private static final Identifier TEXTURE_SWAMP = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/crocodile/crocodile_0.png"
    );
    private static final Identifier TEXTURE_DESERT = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/crocodile/crocodile_1.png"
    );

    public CrocodileRenderer(EntityRendererProvider.Context context) {
        super(context, new CrocodileModel(context.bakeLayer(ModModelLayers.CROCODILE)), 0.8F);
        this.addLayer(new CrocodileCrownLayer(this));
    }

    @Override
    public CrocodileRenderState createRenderState() {
        return new CrocodileRenderState();
    }

    @Override
    public void extractRenderState(CrocodileEntity entity, CrocodileRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);

        state.entityId = entity.getId();
        state.isDesert = entity.isDesert();
        state.isCrowned = entity.isCrowned();
        state.isSitting = entity.isSitting();
        state.isBaby = entity.isBaby();

        state.baskingProgress = Mth.lerp(partialTicks, entity.prevBaskingProgress, entity.baskingProgress);
        state.swimProgress = Mth.lerp(partialTicks, entity.prevSwimProgress, entity.swimProgress);
        state.grabProgress = Mth.lerp(partialTicks, entity.prevGrabProgress, entity.grabProgress);
        state.baskingType = entity.getBaskingType();

        state.lungeAnimationState.copyFrom(entity.lungeAnimationState);
        state.deathRollAnimationState.copyFrom(entity.deathRollAnimationState);
    }

    @Override
    public Identifier getTextureLocation(CrocodileRenderState state) {
        return state.isDesert ? TEXTURE_DESERT : TEXTURE_SWAMP;
    }

    @Override
    protected void scale(CrocodileRenderState state, PoseStack poseStack) {
        super.scale(state, poseStack);
        if (state.isBaby) {
            poseStack.scale(0.4F, 0.4F, 0.4F);
            state.shadowRadius = 0.35F;
        } else {
            poseStack.scale(0.9F, 0.9F, 0.9F);
        }
    }
}
