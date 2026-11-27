package com.rpg.client.render.backpack;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.rpg.cosmetics.backpack.BackpackCosmetics;
import net.minecraft.client.model.npc.VillagerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;

public class WanderingTraderBackpackRenderLayer extends RenderLayer<VillagerRenderState, VillagerModel> {

    public WanderingTraderBackpackRenderLayer(RenderLayerParent<VillagerRenderState, VillagerModel> parent, EntityRendererProvider.Context context) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, VillagerRenderState state, float yRot, float xRot) {
        if (state.isInvisible) {
            return;
        }

        VillagerModel parentModel = this.getParentModel();
        poseStack.pushPose();
        parentModel.root().getChild("body").translateAndRotate(poseStack);

        poseStack.rotateDegrees(Axis.YP, 180.0F);
        poseStack.scale(1.0F, -1.0F, -1.0F);
        poseStack.translate(0.0D, -0.06D, 0.21875D);

        BlockStateModel baseModel = BackpackModelRegistry.getBaseModel(BackpackCosmetics.WANDERING_BAG);
        if (baseModel != null) {
            BackpackRenderLayer.drawModel(baseModel, poseStack, collector, packedLight, state.outlineColor);
        }

        poseStack.popPose();
    }
}
