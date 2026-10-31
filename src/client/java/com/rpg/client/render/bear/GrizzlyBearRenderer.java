package com.rpg.client.render.bear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rpg.RpgPerfection;
import com.rpg.client.render.tiger.ModModelLayers;
import com.rpg.entity.bear.GrizzlyBearEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class GrizzlyBearRenderer extends MobRenderer<GrizzlyBearEntity, GrizzlyBearRenderState, GrizzlyBearModel> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/bear/grizzly_bear.png"
    );

    public GrizzlyBearRenderer(EntityRendererProvider.Context context) {
        super(context, new GrizzlyBearModel(context.bakeLayer(ModModelLayers.GRIZZLY_BEAR)), 0.8F);
        this.addLayer(new GrizzlyHoneyLayer(this));
        this.addLayer(new GrizzlySnowLayer(this));
        this.addLayer(new GrizzlyItemLayer(this));
    }

    @Override
    protected void scale(GrizzlyBearRenderState state, PoseStack poseStack) {
        super.scale(state, poseStack);
        if (state.isBaby) {
            poseStack.scale(0.42F, 0.42F, 0.42F);
            state.shadowRadius = 0.35F;
        }
    }

    @Override
    public GrizzlyBearRenderState createRenderState() {
        return new GrizzlyBearRenderState();
    }

    @Override
    public void extractRenderState(GrizzlyBearEntity entity, GrizzlyBearRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        HoldingEntityRenderState.extractHoldingEntityRenderState(entity, state, this.itemModelResolver);

        state.isSitting = entity.isSitting();
        state.isHoneyed = entity.isHoneyed();
        state.isEating = entity.isEating();
        state.isSnowy = entity.isSnowy();
        state.isTame = entity.isTame();

        state.sitProgress = entity.getSitProgress(partialTicks);

        state.swipeRightAnimationState.copyFrom(entity.swipeRightAnimationState);
        state.swipeLeftAnimationState.copyFrom(entity.swipeLeftAnimationState);
        state.maulAnimationState.copyFrom(entity.maulAnimationState);

        if (state.isBaby) {
            state.shadowRadius = 0.4F;
        } else {
            state.shadowRadius = 0.8F;
        }
    }

    @Override
    public Identifier getTextureLocation(GrizzlyBearRenderState state) {
        return TEXTURE;
    }
}
