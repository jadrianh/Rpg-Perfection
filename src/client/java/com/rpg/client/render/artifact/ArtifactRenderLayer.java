package com.rpg.client.render.artifact;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.rpg.RpgPerfection;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class ArtifactRenderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {

    public static final RenderStateDataKey<ArtifactRenderData> ARTIFACT_DATA_KEY = RenderStateDataKey.create(
        () -> Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "artifact_render_data").toString()
    );

    public ArtifactRenderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityRendererProvider.Context context) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, AvatarRenderState state, float yRot, float xRot) {
        ArtifactRenderData data = state.getData(ARTIFACT_DATA_KEY);
        if (data == null || !data.hasLantern()) {
            return;
        }

        PlayerModel parentModel = this.getParentModel();

        // Linterna de Almas vinculada al TORSO, en la cintura / espalda baja izquierda
        poseStack.pushPose();
        parentModel.body.translateAndRotate(poseStack);

        // Posición en el torso (cintura / zona del cinturón):
        // X = +0.18F (lado izquierdo de la espalda)
        // Y = +0.30F (cintura / espalda baja, elevado para no colgar hacia las piernas/pies)
        // Z = +0.16F (apoyado en la espalda del jugador)
        poseStack.translate(0.18F, 0.30F, 0.16F);

        // Inclinación estética hacia afuera y ligera rotación
        poseStack.rotateDegrees(Axis.YP, 15.0F);
        poseStack.rotateDegrees(Axis.ZP, -5.0F);

        // Escala del modelo (~48% de bloque para ajustarse proporcionadamente a la cintura)
        float s = 0.48F;
        poseStack.scale(s, -s, -s);

        // Centrado: el modelo Blockbench tiene el anillo en (X=8, Y=11, Z=8) en unidades de 1/16
        poseStack.translate(-0.5F, -11.0F / 16.0F, -0.5F);

        // Renderizado del modelo 3D con caras completas y mapeo UV exacto
        data.lanternState().submit(poseStack, collector, packedLight, OverlayTexture.NO_OVERLAY, 0);

        poseStack.popPose();
    }
}
