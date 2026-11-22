package com.rpg.client.render.fishtrap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.rpg.block.entity.FishtrapBlockEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class FishtrapBlockEntityRenderer implements BlockEntityRenderer<FishtrapBlockEntity, FishtrapRenderState> {
    private final ItemModelResolver itemModelResolver;

    public FishtrapBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public FishtrapRenderState createRenderState() {
        return new FishtrapRenderState();
    }

    @Override
    public void extractRenderState(FishtrapBlockEntity blockEntity, FishtrapRenderState state, float partialTick, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderState.extractBase(blockEntity, state, crumblingOverlay);

        ItemStack catchItem = blockEntity.getFirstCatch();
        ItemStack baitItem = blockEntity.getBait();

        state.ageInTicks = blockEntity.getLevel() != null ? blockEntity.getLevel().getGameTime() + partialTick : 0.0F;

        if (!catchItem.isEmpty()) {
            state.hasItem = true;
            state.isCatch = true;
            this.itemModelResolver.updateForTopItem(state.itemState, catchItem, ItemDisplayContext.GROUND, blockEntity.getLevel(), null, 0);
        } else if (!baitItem.isEmpty()) {
            state.hasItem = true;
            state.isCatch = false;
            this.itemModelResolver.updateForTopItem(state.itemState, baitItem, ItemDisplayContext.GROUND, blockEntity.getLevel(), null, 0);
        } else {
            state.hasItem = false;
            state.isCatch = false;
            state.itemState.clear();
        }
    }

    @Override
    public void submit(FishtrapRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraRenderState) {
        if (!state.hasItem || state.itemState.isEmpty()) {
            return;
        }

        poseStack.pushPose();

        if (state.isCatch) {
            // El pez atrapado flota en el centro de la jaula con suave nado y oscilación
            float bobbing = Mth.sin(state.ageInTicks * 0.1F) * 0.025F;
            float swimYaw = Mth.sin(state.ageInTicks * 0.08F) * 18.0F;

            poseStack.translate(0.5, 0.28 + bobbing, 0.5);
            poseStack.rotateDegrees(Axis.YP, swimYaw + 45.0F);
            poseStack.rotateDegrees(Axis.XP, 20.0F);
            poseStack.scale(0.65F, 0.65F, 0.65F);
        } else {
            // El cebo descansa plano en el fondo de la red
            poseStack.translate(0.5, 0.12, 0.5);
            poseStack.rotateDegrees(Axis.XP, 90.0F);
            poseStack.scale(0.45F, 0.45F, 0.45F);
        }

        state.itemState.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }
}
