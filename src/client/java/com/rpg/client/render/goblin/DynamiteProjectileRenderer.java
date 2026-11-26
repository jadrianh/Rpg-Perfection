package com.rpg.client.render.goblin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.rpg.entity.goblin.DynamiteProjectileEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.block.Blocks;

/** Renderiza la dinamita del bomber como un bloque de TNT girando en el aire. */
@Environment(EnvType.CLIENT)
public class DynamiteProjectileRenderer
    extends EntityRenderer<DynamiteProjectileEntity, DynamiteProjectileRenderState> {

    public DynamiteProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.35F;
    }

    @Override
    public boolean shouldRender(DynamiteProjectileEntity entity, Frustum frustum,
                                double camX, double camY, double camZ, float partialTicks) {
        return true;
    }

    @Override
    public DynamiteProjectileRenderState createRenderState() {
        return new DynamiteProjectileRenderState();
    }

    @Override
    public void extractRenderState(DynamiteProjectileEntity entity,
                                   DynamiteProjectileRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.ageInTicks = (float) entity.tickCount + partialTick;

        state.movingBlockRenderState.blockState = Blocks.TNT.defaultBlockState();
        state.movingBlockRenderState.blockPos = entity.blockPosition();
        state.movingBlockRenderState.randomSeedPos = entity.blockPosition();

        if (entity.level() instanceof ClientLevel clientLevel) {
            state.movingBlockRenderState.biome = clientLevel.getBiome(state.movingBlockRenderState.blockPos);
            state.movingBlockRenderState.cardinalLighting = clientLevel.cardinalLighting();
            state.movingBlockRenderState.lightEngine = clientLevel.getLightEngine();
        }
    }

    @Override
    public void submit(DynamiteProjectileRenderState state, PoseStack poseStack,
                       SubmitNodeCollector collector, CameraRenderState cameraState) {
        poseStack.pushPose();

        poseStack.translate(0.0D, 0.15D, 0.0D);
        poseStack.rotateDegrees(Axis.XP, state.ageInTicks * 20.0F);
        poseStack.rotateDegrees(Axis.YP, state.ageInTicks * 28.0F);
        poseStack.scale(0.55F, 0.55F, 0.55F);
        poseStack.translate(-0.5D, -0.5D, -0.5D);

        collector.submitMovingBlock(poseStack, state.movingBlockRenderState, state.outlineColor);

        poseStack.popPose();
        super.submit(state, poseStack, collector, cameraState);
    }
}
