package com.rpg.client.render.artifact;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.rpg.RpgPerfection;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;

public class ArtifactRenderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {

    public static final RenderStateDataKey<ArtifactRenderData> ARTIFACT_DATA_KEY = RenderStateDataKey.create(
        () -> Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "artifact_render_data").toString()
    );

    private static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();

    private final BlockModelResolver blockModelResolver;
    private final BlockModelRenderState lanternBlockState = new BlockModelRenderState();

    public ArtifactRenderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityRendererProvider.Context context) {
        super(parent);
        this.blockModelResolver = context.getBlockModelResolver();
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, AvatarRenderState state, float yRot, float xRot) {
        ArtifactRenderData data = state.getData(ARTIFACT_DATA_KEY);
        if (data == null || !data.hasLantern()) {
            return;
        }

        PlayerModel parentModel = this.getParentModel();

        // Linterna vinculada al TORSO, en la cintura / espalda baja izquierda pegada al cuerpo
        poseStack.pushPose();
        parentModel.body.translateAndRotate(poseStack);

        // Posición en la cintura / cadera izquierda posterior pegada al cuerpo:
        // X = +0.19F (lateral izquierdo de la cintura)
        // Y = +0.52F (nivel del cinturón/espalda baja, cayendo hacia el muslo)
        // Z = +0.14F (justo sobre la superficie de la espalda/cadera, sin flotar)
        poseStack.translate(0.19F, 0.52F, 0.14F);

        // Inclinación estética hacia afuera
        poseStack.rotateDegrees(Axis.YP, 10.0F);
        poseStack.rotateDegrees(Axis.ZP, -6.0F);

        // Escala del bloque (38% de tamaño para linterna compacta de cinturón)
        float s = 0.38F;
        poseStack.scale(s, -s, -s);

        // Centrado del modelo de bloque:
        // El centro horizontal de la linterna está en (X=0.5, Z=0.5) y la anilla superior en Y=11/16 (0.6875)
        poseStack.translate(-0.5F, -11.0F / 16.0F, -0.5F);

        // Renderizado del modelo 3D real de bloque de la linterna vanilla
        this.blockModelResolver.update(this.lanternBlockState, Blocks.LANTERN.defaultBlockState(), BLOCK_DISPLAY_CONTEXT);
        this.lanternBlockState.submit(poseStack, collector, packedLight, OverlayTexture.NO_OVERLAY, 0);

        poseStack.popPose();
    }
}
