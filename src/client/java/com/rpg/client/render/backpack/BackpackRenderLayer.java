package com.rpg.client.render.backpack;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.rpg.RpgPerfection;
import com.rpg.cosmetics.backpack.BackpackCosmetics;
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
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public class BackpackRenderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {

    public static final RenderStateDataKey<BackpackRenderData> BACKPACK_DATA_KEY = RenderStateDataKey.create(
        () -> Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack_render_data").toString()
    );

    private static final int[] EMPTY_TINTS = new int[0];
    private final List<BlockStateModelPart> partsBuffer = new ArrayList<>(4);

    public BackpackRenderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityRendererProvider.Context context) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, AvatarRenderState state, float yRot, float xRot) {
        BackpackRenderData data = state.getData(BACKPACK_DATA_KEY);
        if (data == null || !data.visible()) {
            return;
        }

        // Ocultar la mochila si el jugador lleva puestas Elytras
        if (state.chestEquipment != null && state.chestEquipment.is(Items.ELYTRA)) {
            return;
        }

        PlayerModel parentModel = this.getParentModel();

        poseStack.pushPose();
        parentModel.body.translateAndRotate(poseStack);

        poseStack.rotateDegrees(Axis.YP, 180.0F);
        poseStack.scale(1.05F, -1.05F, -1.05F);

        // Desplazamiento en Z según la armadura de pecho
        int offset = (state.chestEquipment != null && !state.chestEquipment.isEmpty()) ? 3 : 2;
        poseStack.translate(0.0D, -0.06D, offset * 0.0625D);

        Identifier cosmetic = data.cosmetic();

        // 1. Renderizado del cuerpo de la mochila (con balanceo / bobbing en la espalda)
        poseStack.pushPose();
        if (BackpackCosmetics.END_CRYSTAL.equals(cosmetic)) {
            // El end crystal flota verticalmente de forma suave
            float wave = Mth.sin(data.ageInTicks() * ((float) Math.PI * 2.0F / 20.0F)) * 0.0625F;
            poseStack.translate(0.0D, wave, 0.0D);
        } else {
            // Bobbing y vaivén dinámico al caminar
            double speed = Mth.clamp(data.horizontalDelta() * 5.0D, 0.0D, 1.0D);
            double bob = (Mth.cos((float) (state.walkAnimationPos * 1.0D)) + 1.0F) * 0.5F * 0.05D;
            poseStack.translate(0.0D, bob * speed, 0.0D);
            double sway = Mth.cos((float) (state.walkAnimationPos * 0.5D)) * 3.0F;
            poseStack.rotateDegrees(Axis.ZP, (float) (sway * speed));
        }

        int outlineColor = state.outlineColor;

        BlockStateModel baseModel = BackpackModelRegistry.getBaseModel(cosmetic);
        drawModel(baseModel, poseStack, collector, packedLight, outlineColor);

        // Renderizado especial: rueda dentada (Cogwheel)
        if (BackpackCosmetics.COGWHEEL.equals(cosmetic)) {
            BlockStateModel wheelModel = BackpackModelRegistry.getCogwheelWheelModel();
            if (wheelModel != null) {
                poseStack.pushPose();
                poseStack.translate(0.0D, -0.21875D, 0.0D);
                float wheelAngle = (data.ageInTicks() * 4.0F) + (state.walkAnimationPos * 16.0F);
                poseStack.rotateDegrees(Axis.ZP, wheelAngle);
                poseStack.translate(0.0D, 0.21875D, 0.0D);
                drawModel(wheelModel, poseStack, collector, packedLight, outlineColor);
                poseStack.popPose();
            }
        }
        // Renderizado especial: cristal del End (marco y núcleo rotatorios)
        else if (BackpackCosmetics.END_CRYSTAL.equals(cosmetic)) {
            BlockStateModel innerModel = BackpackModelRegistry.getEndCrystalInnerModel();
            if (innerModel != null) {
                drawModel(innerModel, poseStack, collector, packedLight, outlineColor);
            }
            BlockStateModel frameModel = BackpackModelRegistry.getEndCrystalFrameModel();
            if (frameModel != null) {
                poseStack.pushPose();
                poseStack.translate(0.0D, -0.1875D, 0.328125D);
                float frameRotY = (data.ageInTicks() * 3.0F) + (state.walkAnimationPos * 8.0F);
                poseStack.rotateDegrees(Axis.YP, frameRotY);
                poseStack.rotateDegrees(Axis.XP, 45.0F);
                poseStack.rotateDegrees(Axis.ZP, 30.0F);
                poseStack.translate(0.0D, 0.1875D, -0.328125D);
                drawModel(frameModel, poseStack, collector, packedLight, outlineColor);
                poseStack.popPose();
            }
        }
        poseStack.popPose();

        // 2. Renderizado de las correas (fijas al pecho / hombros, sin bobbing)
        BlockStateModel strapsModel = BackpackModelRegistry.getStrapsModel(cosmetic);
        drawModel(strapsModel, poseStack, collector, packedLight, outlineColor);

        poseStack.popPose();
    }

    public static void drawModel(BlockStateModel model, PoseStack poseStack, SubmitNodeCollector collector, int packedLight) {
        drawModel(model, poseStack, collector, packedLight, 0, new ArrayList<>(4));
    }

    public static void drawModel(BlockStateModel model, PoseStack poseStack, SubmitNodeCollector collector, int packedLight, int outlineColor) {
        drawModel(model, poseStack, collector, packedLight, outlineColor, new ArrayList<>(4));
    }

    public static void drawModel(BlockStateModel model, PoseStack poseStack, SubmitNodeCollector collector, int packedLight, List<BlockStateModelPart> buffer) {
        drawModel(model, poseStack, collector, packedLight, 0, buffer);
    }

    public static void drawModel(BlockStateModel model, PoseStack poseStack, SubmitNodeCollector collector, int packedLight, int outlineColor, List<BlockStateModelPart> buffer) {
        if (model == null) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(-0.5F, -0.5F, -0.5F);

        buffer.clear();
        model.collectParts(RandomSource.create(42L), buffer);
        if (!buffer.isEmpty()) {
            RenderType renderType = (model.materialFlags() & BakedQuad.FLAG_TRANSLUCENT) != 0
                ? Sheets.translucentBlockItemSheet()
                : Sheets.cutoutBlockItemSheet();

            collector.submitBlockModel(
                poseStack,
                renderType,
                buffer,
                EMPTY_TINTS,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                outlineColor
            );
        }

        poseStack.popPose();
    }
}
