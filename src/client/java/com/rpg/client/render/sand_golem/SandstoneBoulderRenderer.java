package com.rpg.client.render.sand_golem;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.rpg.entity.miniboss.sand_golem.SandstoneBoulderProjectileEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.block.Blocks;

@Environment(EnvType.CLIENT)
public class SandstoneBoulderRenderer extends EntityRenderer<SandstoneBoulderProjectileEntity, SandstoneBoulderRenderState> {

    public SandstoneBoulderRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    @Override
    public boolean shouldRender(SandstoneBoulderProjectileEntity entity, Frustum frustum, double camX, double camY, double camZ, float partialTicks) {
        return true;
    }

    @Override
    public SandstoneBoulderRenderState createRenderState() {
        return new SandstoneBoulderRenderState();
    }

    @Override
    public void extractRenderState(SandstoneBoulderProjectileEntity entity, SandstoneBoulderRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.ageInTicks = (float) entity.tickCount + partialTick;

        state.movingBlockRenderState.blockState = Blocks.SANDSTONE.defaultBlockState();
        state.movingBlockRenderState.blockPos = entity.blockPosition();
        state.movingBlockRenderState.randomSeedPos = entity.blockPosition();

        if (entity.level() instanceof ClientLevel clientLevel) {
            state.movingBlockRenderState.biome = clientLevel.getBiome(state.movingBlockRenderState.blockPos);
            state.movingBlockRenderState.cardinalLighting = clientLevel.cardinalLighting();
            state.movingBlockRenderState.lightEngine = clientLevel.getLightEngine();
        }
    }

    @Override
    public void submit(SandstoneBoulderRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        poseStack.pushPose();

        // Elevación al centro del proyectil
        poseStack.translate(0.0D, 0.25D, 0.0D);

        // Rotación continua 3D en los ejes X, Y y Z simulando peñasco rodante en el aire
        poseStack.rotateDegrees(Axis.XP, state.ageInTicks * 24.0F);
        poseStack.rotateDegrees(Axis.YP, state.ageInTicks * 18.0F);
        poseStack.rotateDegrees(Axis.ZP, state.ageInTicks * 12.0F);

        // Escala del bloque de arenisca visible
        poseStack.scale(0.85F, 0.85F, 0.85F);

        // Centrar el bloque en el eje de rotación
        poseStack.translate(-0.5D, -0.5D, -0.5D);

        // Enviar al pipeline de dibujo de bloques móviles
        collector.submitMovingBlock(poseStack, state.movingBlockRenderState, state.outlineColor);

        poseStack.popPose();
        super.submit(state, poseStack, collector, cameraState);
    }
}
