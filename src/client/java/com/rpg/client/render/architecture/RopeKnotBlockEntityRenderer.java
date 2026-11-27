package com.rpg.client.render.architecture;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rpg.architecture.block.RopeKnotBlock;
import com.rpg.architecture.block.entity.RopeKnotBlockEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class RopeKnotBlockEntityRenderer implements BlockEntityRenderer<RopeKnotBlockEntity, RopeKnotRenderState> {

    public RopeKnotBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public RopeKnotRenderState createRenderState() {
        return new RopeKnotRenderState();
    }

    @Override
    public void extractRenderState(RopeKnotBlockEntity blockEntity, RopeKnotRenderState state, float partialTick, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderState.extractBase(blockEntity, state, crumblingOverlay);
        state.movingBlock = null;

        BlockState heldState = blockEntity.getHeldBlock();
        if (heldState == null || heldState.isAir() || heldState.getBlock() instanceof RopeKnotBlock) {
            return;
        }

        Level level = blockEntity.getLevel();
        if (level instanceof ClientLevel clientLevel) {
            BlockPos pos = blockEntity.getBlockPos();
            Holder<Biome> biome = clientLevel.getBiome(pos);

            MovingBlockRenderState moving = new MovingBlockRenderState();
            moving.randomSeedPos = pos;
            moving.blockPos = pos;
            moving.blockState = heldState;
            moving.biome = biome;
            moving.cardinalLighting = clientLevel.cardinalLighting();
            moving.lightEngine = clientLevel.getLightEngine();

            state.movingBlock = moving;
        }
    }

    @Override
    public void submit(RopeKnotRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraRenderState) {
        if (state.movingBlock != null) {
            collector.submitMovingBlock(poseStack, state.movingBlock, 0);
        }
    }
}
