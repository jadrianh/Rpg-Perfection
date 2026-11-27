package com.rpg.client.render.marine;

import static com.rpg.client.render.marine.CustomModelCube.UV;
import static com.rpg.client.render.marine.CustomModelCube.createBox;
import static com.rpg.client.render.marine.CustomModelCube.createQuad;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class JellyfishModel extends EntityModel<JellyfishRenderState> {

    public final ModelPart bell;
    public final ModelPart tentacles;

    public JellyfishModel() {
        this(createCustomRoot());
    }

    public JellyfishModel(ModelPart root) {
        super(root.hasChild("root") ? root.getChild("root") : root);
        ModelPart r = root.hasChild("root") ? root.getChild("root") : root;
        this.bell = r.hasChild("bell") ? r.getChild("bell") : r;
        this.tentacles = this.bell.hasChild("tentacles") ? this.bell.getChild("tentacles") : this.bell;
    }

    private static ModelPart createCustomRoot() {
        // En textura 64x32:
        // Lado izquierdo 0..31 es head (tw = 32.0, th = 16.0 en grid 0..16 de Blockbench)
        // Lado derecho 32..63 contiene tentacles (64x32 en coordenadas de textura)
        float tw = 32.0F;
        float th = 16.0F;

        List<ModelPart.Cube> bellCubes = new ArrayList<>();

        // 1. Capa superior (cúpula alta): [4.5, 13, 4.5] a [11.5, 14, 11.5]
        // Relativo a centro Y=7: Y = -7 a -6
        bellCubes.add(createBox(
            -3.5F, -7.0F, -3.5F,
            7.0F, 1.0F, 7.0F,
            new UV(5.5F, 14.5F, 9.0F, 15.0F),
            new UV(2.0F, 14.5F, 5.5F, 15.0F),
            new UV(12.5F, 14.5F, 16.0F, 15.0F),
            new UV(9.0F, 14.5F, 12.5F, 15.0F),
            new UV(9.0F, 14.5F, 5.5F, 11.0F),
            new UV(8.5F, 0.0F, 5.0F, 3.5F),
            tw, th
        ));

        // 2. Cúpula principal (domo central): [4, 10, 4] a [12, 13, 12]
        // Relativo a centro Y=7: Y = -6 a -3
        bellCubes.add(createBox(
            -4.0F, -6.0F, -4.0F,
            8.0F, 3.0F, 8.0F,
            new UV(4.0F, 8.0F, 8.0F, 9.5F),
            new UV(0.0F, 8.0F, 4.0F, 9.5F),
            new UV(9.0F, 0.0F, 13.0F, 1.5F),
            new UV(8.0F, 8.0F, 12.0F, 9.5F),
            new UV(9.0F, 4.0F, 5.0F, 0.0F),
            new UV(9.0F, 4.0F, 5.0F, 8.0F),
            tw, th
        ));

        // 3. Faldón / velo inferior en cruz: [4, 7, 8] a [12, 10, 8] y [8, 7, 4] a [8, 10, 12]
        // Relativo a centro Y=7: Y = -3 a 0
        List<ModelPart.Cube> skirtCubes = new ArrayList<>();
        UV skirtUV = new UV(0.5F, 3.5F, 4.5F, 5.0F);
        skirtCubes.add(createQuad(-4.0F, -3.0F, 0.0F, 4.0F, -3.0F, 0.0F, 4.0F, 0.0F, 0.0F, -4.0F, 0.0F, 0.0F, skirtUV, tw, th, Direction.NORTH, true));
        skirtCubes.add(createQuad(0.0F, -3.0F, -4.0F, 0.0F, -3.0F, 4.0F, 0.0F, 0.0F, 4.0F, 0.0F, 0.0F, -4.0F, skirtUV, tw, th, Direction.WEST, true));
        ModelPart skirtPart = new ModelPart(skirtCubes, Map.of());
        skirtPart.setInitialPose(PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.785398F, 0.0F));
        skirtPart.resetPose();

        // 4. Tentáculos colgantes en cruz
        List<ModelPart.Cube> tentacleCubes = new ArrayList<>();
        UV tentacleUV = new UV(33.0F, 0.0F, 43.0F, 7.0F);
        float realTw = 64.0F;
        float realTh = 32.0F;

        tentacleCubes.add(createQuad(-5.0F, 0.0F, 0.0F, 5.0F, 0.0F, 0.0F, 5.0F, 7.0F, 0.0F, -5.0F, 7.0F, 0.0F, tentacleUV, realTw, realTh, Direction.NORTH, true));
        tentacleCubes.add(createQuad(0.0F, 0.0F, -5.0F, 0.0F, 0.0F, 5.0F, 0.0F, 7.0F, 5.0F, 0.0F, 7.0F, -5.0F, tentacleUV, realTw, realTh, Direction.WEST, true));

        ModelPart tentaclePart = new ModelPart(tentacleCubes, Map.of());
        tentaclePart.setInitialPose(PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.785398F, 0.0F));
        tentaclePart.resetPose();

        Map<String, ModelPart> bellChildren = new HashMap<>();
        bellChildren.put("skirt", skirtPart);
        bellChildren.put("tentacles", tentaclePart);

        ModelPart bellPart = new ModelPart(bellCubes, bellChildren);
        bellPart.setInitialPose(PartPose.ZERO);
        bellPart.resetPose();

        ModelPart rootPart = new ModelPart(List.of(), Map.of("bell", bellPart));
        rootPart.setInitialPose(PartPose.offset(0.0F, 16.0F, 0.0F));
        rootPart.resetPose();
        return rootPart;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 16.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(JellyfishRenderState state) {
        super.setupAnim(state);
        this.root.resetPose();

        // Pulsación armónica marina de medusa
        float pulse = Mth.sin(state.ageInTicks * 0.15F);
        this.bell.yScale = 1.0F + pulse * 0.12F;
        this.bell.xScale = 1.0F - pulse * 0.08F;
        this.bell.zScale = 1.0F - pulse * 0.08F;

        // Ondulación elegante de los tentáculos sin desprenderse
        this.tentacles.xRot += Mth.cos(state.ageInTicks * 0.12F) * 0.15F;
        this.tentacles.zRot += Mth.sin(state.ageInTicks * 0.12F) * 0.15F;
    }
}
