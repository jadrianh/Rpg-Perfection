package com.rpg.client.render.tiger;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rpg.RpgPerfection;
import com.rpg.entity.tiger.TigerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.LightLayer;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class TigerRenderer extends MobRenderer<TigerEntity, TigerRenderState, TigerModel> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/tiger/tiger.png"
    );
    private static final Identifier TEXTURE_ANGRY = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/tiger/tiger_angry.png"
    );
    private static final Identifier TEXTURE_SLEEPING = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/tiger/tiger_sleeping.png"
    );
    private static final Identifier TEXTURE_WHITE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/tiger/tiger_white.png"
    );
    private static final Identifier TEXTURE_WHITE_ANGRY = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/tiger/tiger_white_angry.png"
    );
    private static final Identifier TEXTURE_WHITE_SLEEPING = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/tiger/tiger_white_sleeping.png"
    );

    public TigerRenderer(EntityRendererProvider.Context context) {
        super(context, new TigerModel(context.bakeLayer(ModModelLayers.TIGER)), 0.6F);
        this.addLayer(new TigerEyesLayer(this));
    }

    @Override
    public TigerRenderState createRenderState() {
        return new TigerRenderState();
    }

    @Override
    public void extractRenderState(TigerEntity entity, TigerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);

        state.entityId = entity.getId();
        state.isWhite = entity.isWhite();
        state.isAngry = entity.isAngry();
        state.isSitting = entity.isSitting();
        state.isSleeping = entity.isSleeping();
        state.isStealth = entity.isStealth();
        state.isRunning = entity.isRunning();

        state.sitProgress = entity.getSitProgress(partialTicks);
        state.sleepProgress = entity.getSleepProgress(partialTicks);
        state.stealthProgress = entity.getStealthProgress(partialTicks);

        state.pawRightAnimationState.copyFrom(entity.pawRightAnimationState);
        state.pawLeftAnimationState.copyFrom(entity.pawLeftAnimationState);
        state.tailFlickAnimationState.copyFrom(entity.tailFlickAnimationState);
        state.leapAnimationState.copyFrom(entity.leapAnimationState);

        BlockPos pos = entity.blockPosition();
        state.blockLight = entity.level().getBrightness(LightLayer.BLOCK, pos);
        state.skyLight = entity.level().getBrightness(LightLayer.SKY, pos);

        float stealthFactor = Math.min(1.0F, state.stealthProgress / 10.0F);
        state.shadowRadius = 0.6F * (1.0F - stealthFactor * 0.8F);
    }

    @Override
    public Identifier getTextureLocation(TigerRenderState state) {
        if (state.isSleeping) {
            return state.isWhite ? TEXTURE_WHITE_SLEEPING : TEXTURE_SLEEPING;
        } else if (state.isAngry) {
            return state.isWhite ? TEXTURE_WHITE_ANGRY : TEXTURE_ANGRY;
        } else {
            return state.isWhite ? TEXTURE_WHITE : TEXTURE;
        }
    }

    @Nullable
    @Override
    protected RenderType getRenderType(TigerRenderState state, boolean bodyVisible, boolean translucent, boolean appearsGlowing) {
        if (state.isStealth || state.stealthProgress > 0.0F) {
            return RenderTypes.entityTranslucentCull(this.getTextureLocation(state));
        }
        return super.getRenderType(state, bodyVisible, translucent, appearsGlowing);
    }

    @Override
    protected void scale(TigerRenderState state, PoseStack poseStack) {
        super.scale(state, poseStack);
        if (state.isBaby) {
            poseStack.scale(0.48F, 0.48F, 0.48F);
            state.shadowRadius = 0.3F;
        }
    }
}
