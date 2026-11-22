package com.rpg.client.render.marine;

import static com.rpg.client.render.marine.CustomModelCube.UV;
import static com.rpg.client.render.marine.CustomModelCube.createBox;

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
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class CrabModel extends EntityModel<CrabRenderState> {

    public final ModelPart body;
    public final ModelPart clawLeft;
    public final ModelPart clawRight;
    public final ModelPart legLeft1;
    public final ModelPart legLeft2;
    public final ModelPart legLeft3;
    public final ModelPart legRight1;
    public final ModelPart legRight2;
    public final ModelPart legRight3;

    public CrabModel() {
        this(createCustomRoot());
    }

    public CrabModel(ModelPart root) {
        super(root.hasChild("root") ? root.getChild("root") : root);
        ModelPart r = root.hasChild("root") ? root.getChild("root") : root;
        this.body = r.hasChild("body") ? r.getChild("body") : r;
        this.clawLeft = this.body.hasChild("claw_left") ? this.body.getChild("claw_left") : this.body;
        this.clawRight = this.body.hasChild("claw_right") ? this.body.getChild("claw_right") : this.body;
        this.legLeft1 = this.body.hasChild("leg_left_1") ? this.body.getChild("leg_left_1") : this.body;
        this.legLeft2 = this.body.hasChild("leg_left_2") ? this.body.getChild("leg_left_2") : this.body;
        this.legLeft3 = this.body.hasChild("leg_left_3") ? this.body.getChild("leg_left_3") : this.body;
        this.legRight1 = this.body.hasChild("leg_right_1") ? this.body.getChild("leg_right_1") : this.body;
        this.legRight2 = this.body.hasChild("leg_right_2") ? this.body.getChild("leg_right_2") : this.body;
        this.legRight3 = this.body.hasChild("leg_right_3") ? this.body.getChild("leg_right_3") : this.body;
    }

    private static ModelPart createCustomRoot() {
        float tw = 16.0F;
        float th = 16.0F;

        // --- Body Cubes ---
        List<ModelPart.Cube> bodyCubes = new ArrayList<>();

        // Base del cuerpo: [4.5, 2, 4.5] a [11.5, 5, 11.5]
        bodyCubes.add(createBox(
            -3.5F, -5.0F, -3.5F,
            7.0F, 3.0F, 7.0F,
            new UV(4.0F, 0.0F, 7.5F, 1.5F), // north
            new UV(5.5F, 1.5F, 9.0F, 3.0F), // east
            new UV(5.5F, 3.0F, 9.0F, 4.5F), // south
            new UV(7.0F, 4.5F, 10.5F, 6.0F), // west
            new UV(5.5F, 5.0F, 2.0F, 1.5F), // up (top)
            new UV(3.5F, 5.0F, 0.0F, 8.5F), // down (bottom)
            tw, th
        ));

        // Caparazón superior: [4.4, 2.9, 4.4] a [11.6, 6.1, 11.6]
        bodyCubes.add(createBox(
            -3.6F, -6.1F, -3.6F,
            7.2F, 3.2F, 7.2F,
            new UV(7.0F, 6.0F, 10.5F, 7.5F),
            new UV(7.5F, 0.0F, 11.0F, 1.5F),
            new UV(7.0F, 7.5F, 10.5F, 9.0F),
            new UV(0.0F, 8.5F, 3.5F, 10.0F),
            new UV(7.0F, 8.5F, 3.5F, 5.0F),
            null,
            tw, th
        ));

        // Ojo derecho: [5.5, 6, 4.45] a [6.5, 8, 5.45]
        UV eyeUV = new UV(2.5F, 0.5F, 3.0F, 1.5F);
        UV eyeSide = new UV(2.0F, 0.5F, 2.5F, 1.5F);
        UV eyeBack = new UV(3.5F, 0.5F, 4.0F, 1.5F);
        UV eyeTop = new UV(3.0F, 0.5F, 2.5F, 0.0F);
        UV eyeBottom = new UV(3.5F, 0.0F, 3.0F, 0.5F);
        bodyCubes.add(createBox(
            -2.5F, -8.0F, -3.55F,
            1.0F, 2.0F, 1.0F,
            eyeUV, eyeSide, eyeBack, eyeSide, eyeTop, eyeBottom,
            tw, th
        ));

        // Ojo izquierdo: [9.5, 6, 4.45] a [10.5, 8, 5.45]
        bodyCubes.add(createBox(
            1.5F, -8.0F, -3.55F,
            1.0F, 2.0F, 1.0F,
            eyeUV, eyeSide, eyeBack, eyeSide, eyeTop, eyeBottom,
            tw, th
        ));

        // Tallos oculares
        bodyCubes.add(createBox(
            -1.5F, -5.0F, -3.65F,
            1.0F, 2.0F, 0.1F,
            new UV(7.0F, 10.0F, 7.5F, 11.0F),
            null,
            new UV(7.5F, 10.0F, 8.0F, 11.0F),
            null, null, null,
            tw, th
        ));
        bodyCubes.add(createBox(
            0.5F, -5.0F, -3.65F,
            1.0F, 2.0F, 0.1F,
            new UV(6.0F, 10.0F, 6.5F, 11.0F),
            null,
            new UV(6.5F, 10.0F, 7.0F, 11.0F),
            null, null, null,
            tw, th
        ));

        // --- Patas ---
        UV legUV = new UV(0.5F, 0.5F, 1.0F, 2.5F);
        UV legSide = new UV(0.0F, 0.5F, 0.5F, 2.5F);
        UV legBack = new UV(1.5F, 0.5F, 2.0F, 2.5F);
        UV legTop = new UV(1.0F, 0.5F, 0.5F, 0.0F);
        UV legBottom = new UV(1.5F, 0.0F, 1.0F, 0.5F);

        // Patas izquierdas
        ModelPart legL1 = makeLeg(4.2F, -2.0F, -2.0F, 0.52F, legUV, legSide, legBack, legTop, legBottom, tw, th);
        ModelPart legL2 = makeLeg(4.2F, -2.0F, 0.0F, 0.52F, legUV, legSide, legBack, legTop, legBottom, tw, th);
        ModelPart legL3 = makeLeg(4.2F, -2.0F, 2.0F, 0.52F, legUV, legSide, legBack, legTop, legBottom, tw, th);

        // Patas derechas
        ModelPart legR1 = makeLeg(-4.2F, -2.0F, -2.0F, -0.52F, legUV, legSide, legBack, legTop, legBottom, tw, th);
        ModelPart legR2 = makeLeg(-4.2F, -2.0F, 0.0F, -0.52F, legUV, legSide, legBack, legTop, legBottom, tw, th);
        ModelPart legR3 = makeLeg(-4.2F, -2.0F, 2.0F, -0.52F, legUV, legSide, legBack, legTop, legBottom, tw, th);

        // --- Pinzas (Claws) ---
        // Brazo izquierdo: [9.5, 0.5, 2.4] a [13.5, 2.5, 4.4]
        List<ModelPart.Cube> clawLCubes = new ArrayList<>();
        clawLCubes.add(createBox(
            0.0F, -1.0F, -2.0F,
            4.0F, 2.0F, 2.0F,
            new UV(0.0F, 3.5F, 2.0F, 4.5F),
            new UV(5.0F, 10.0F, 6.0F, 11.0F),
            new UV(0.0F, 2.5F, 2.0F, 3.5F),
            new UV(4.0F, 10.0F, 5.0F, 11.0F),
            new UV(8.5F, 9.0F, 10.5F, 10.0F),
            new UV(0.0F, 10.0F, 2.0F, 11.0F),
            tw, th
        ));
        clawLCubes.add(createBox(
            -0.5F, -1.6F, -2.1F,
            5.2F, 3.2F, 2.2F,
            new UV(9.0F, 1.5F, 11.5F, 3.0F),
            new UV(3.0F, 10.0F, 4.0F, 11.5F),
            new UV(3.5F, 8.5F, 6.0F, 10.0F),
            new UV(2.0F, 10.0F, 3.0F, 11.5F),
            new UV(9.0F, 3.0F, 11.5F, 4.0F),
            new UV(6.0F, 9.0F, 8.5F, 10.0F),
            tw, th
        ));
        ModelPart clawL = new ModelPart(clawLCubes, Map.of());
        clawL.setInitialPose(PartPose.offsetAndRotation(3.5F, -2.0F, -2.5F, 0.0F, 0.74F, 0.0F));
        clawL.resetPose();

        // Brazo derecho: [2.5, 0.5, 2.4] a [6.5, 2.5, 4.4]
        List<ModelPart.Cube> clawRCubes = new ArrayList<>();
        clawRCubes.add(createBox(
            -4.0F, -1.0F, -2.0F,
            4.0F, 2.0F, 2.0F,
            new UV(0.0F, 2.5F, 2.0F, 3.5F),
            new UV(4.0F, 10.0F, 5.0F, 11.0F),
            new UV(0.0F, 3.5F, 2.0F, 4.5F),
            new UV(5.0F, 10.0F, 6.0F, 11.0F),
            new UV(10.5F, 10.0F, 8.5F, 9.0F),
            new UV(2.0F, 10.0F, 0.0F, 11.0F),
            tw, th
        ));
        clawRCubes.add(createBox(
            -4.7F, -1.6F, -2.1F,
            5.2F, 3.2F, 2.2F,
            new UV(3.5F, 8.5F, 6.0F, 10.0F),
            new UV(2.0F, 10.0F, 3.0F, 11.5F),
            new UV(9.0F, 1.5F, 11.5F, 3.0F),
            new UV(3.0F, 10.0F, 4.0F, 11.5F),
            new UV(9.0F, 3.0F, 11.5F, 4.0F),
            new UV(8.5F, 9.0F, 6.0F, 10.0F),
            tw, th
        ));
        ModelPart clawR = new ModelPart(clawRCubes, Map.of());
        clawR.setInitialPose(PartPose.offsetAndRotation(-3.5F, -2.0F, -2.5F, 0.0F, -0.74F, 0.0F));
        clawR.resetPose();

        // Ensamblaje de Body
        Map<String, ModelPart> bodyChildren = new HashMap<>();
        bodyChildren.put("leg_left_1", legL1);
        bodyChildren.put("leg_left_2", legL2);
        bodyChildren.put("leg_left_3", legL3);
        bodyChildren.put("leg_right_1", legR1);
        bodyChildren.put("leg_right_2", legR2);
        bodyChildren.put("leg_right_3", legR3);
        bodyChildren.put("claw_left", clawL);
        bodyChildren.put("claw_right", clawR);

        ModelPart bodyPart = new ModelPart(bodyCubes, bodyChildren);
        bodyPart.setInitialPose(PartPose.ZERO);
        bodyPart.resetPose();

        ModelPart rootPart = new ModelPart(List.of(), Map.of("body", bodyPart));
        rootPart.setInitialPose(PartPose.offset(0.0F, 24.0F, 0.0F));
        rootPart.resetPose();
        return rootPart;
    }

    private static ModelPart makeLeg(float x, float y, float z, float zRot, UV uv, UV side, UV back, UV top, UV bottom, float tw, float th) {
        List<ModelPart.Cube> cubes = List.of(createBox(
            -0.5F, 0.0F, -0.5F,
            1.0F, 4.0F, 1.0F,
            uv, side, back, side, top, bottom,
            tw, th
        ));
        ModelPart part = new ModelPart(cubes, Map.of());
        part.setInitialPose(PartPose.offsetAndRotation(x, y, z, 0.0F, 0.0F, zRot));
        part.resetPose();
        return part;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void setupAnim(CrabRenderState state) {
        super.setupAnim(state);
        this.root.resetPose();

        float limbSwing = state.walkAnimationPos;
        float limbSwingAmount = state.walkAnimationSpeed;

        // Movimiento de correteo de patas alternadas respecto a initialPose
        this.legLeft1.zRot += Mth.cos(limbSwing * 2.0F) * 0.4F * limbSwingAmount;
        this.legLeft2.zRot += Mth.cos(limbSwing * 2.0F + 1.0F) * 0.4F * limbSwingAmount;
        this.legLeft3.zRot += Mth.cos(limbSwing * 2.0F + 2.0F) * 0.4F * limbSwingAmount;

        this.legRight1.zRot -= Mth.cos(limbSwing * 2.0F) * 0.4F * limbSwingAmount;
        this.legRight2.zRot -= Mth.cos(limbSwing * 2.0F + 1.0F) * 0.4F * limbSwingAmount;
        this.legRight3.zRot -= Mth.cos(limbSwing * 2.0F + 2.0F) * 0.4F * limbSwingAmount;

        // Pinzas con balanceo sutil
        this.clawLeft.yRot += Mth.sin(state.ageInTicks * 0.1F) * 0.08F;
        this.clawRight.yRot -= Mth.sin(state.ageInTicks * 0.1F) * 0.08F;

        if (limbSwingAmount > 0.01F) {
            this.clawLeft.xRot += Mth.cos(limbSwing * 1.5F) * 0.25F * limbSwingAmount;
            this.clawRight.xRot -= Mth.cos(limbSwing * 1.5F) * 0.25F * limbSwingAmount;
        }
    }
}
