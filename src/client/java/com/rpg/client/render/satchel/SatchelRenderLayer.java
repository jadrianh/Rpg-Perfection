package com.rpg.client.render.satchel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rpg.RpgPerfection;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

public class SatchelRenderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {

    public static final RenderStateDataKey<SatchelRenderData> SATCHEL_DATA_KEY = RenderStateDataKey.create(
        () -> Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "satchel_render_data").toString()
    );

    private final List<BlockStateModelPart> partsBuffer = new ArrayList<>(4);

    public SatchelRenderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityRendererProvider.Context context) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, AvatarRenderState state, float yRot, float xRot) {
        SatchelRenderData data = state.getData(SATCHEL_DATA_KEY);
        if (data == null || !data.visible()) {
            return;
        }

        PlayerModel parentModel = this.getParentModel();

        poseStack.pushPose();
        parentModel.body.translateAndRotate(poseStack);

        // Alineación idéntica a la capa nativa de la bolsa (0.25 en Y, escala invertida)
        poseStack.translate(0.0F, 0.25F, 0.0F);
        poseStack.scale(-1.0F, -1.0F, 1.0F);

        BlockStateModel wornModel = SatchelModelRegistry.getWornModel();
        if (wornModel != null) {
            poseStack.pushPose();
            poseStack.translate(-0.5F, -0.5F, -0.5F);

            this.partsBuffer.clear();
            wornModel.collectParts(RandomSource.create(42L), this.partsBuffer);
            if (!this.partsBuffer.isEmpty()) {
                RenderType renderType = (wornModel.materialFlags() & BakedQuad.FLAG_TRANSLUCENT) != 0
                    ? Sheets.translucentBlockItemSheet()
                    : Sheets.cutoutBlockItemSheet();

                int[] tints = new int[]{ data.dyeColor() | 0xFF000000 };

                collector.submitBlockModel(
                    poseStack,
                    renderType,
                    this.partsBuffer,
                    tints,
                    packedLight,
                    OverlayTexture.NO_OVERLAY,
                    state.outlineColor
                );
            }
            poseStack.popPose();
        }

        poseStack.popPose();
    }
}
