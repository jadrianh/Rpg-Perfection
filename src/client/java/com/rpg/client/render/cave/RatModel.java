package com.rpg.client.render.cave;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class RatModel extends EntityModel<RatRenderState> {
    public final ModelPart root;
    public final ModelPart body;
    public final ModelPart head;
    public final ModelPart tail;
    public final ModelPart rightHindLeg;
    public final ModelPart leftHindLeg;
    public final ModelPart rightFrontLeg;
    public final ModelPart leftFrontLeg;

    public RatModel(ModelPart root) {
        super(root);
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.tail = root.getChild("tail");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head",
            CubeListBuilder.create().texOffs(0, 13)
                .addBox(-1.5F, -2.0F, -6.0F, 3.0F, 3.0F, 6.0F),
            PartPose.offset(0.0F, 21.0F, -3.0F)
        );

        head.addOrReplaceChild("right_ear",
            CubeListBuilder.create().texOffs(0, 6)
                .addBox(-2.0F, -2.0F, -0.025F, 2.0F, 2.0F, 0.05F),
            PartPose.offset(-1.0F, -2.01F, -1.5F)
        );

        head.addOrReplaceChild("left_ear",
            CubeListBuilder.create().texOffs(0, 6).mirror()
                .addBox(0.0F, -2.0F, -0.025F, 2.0F, 2.0F, 0.05F),
            PartPose.offset(1.0F, -2.01F, -1.5F)
        );

        head.addOrReplaceChild("tooth",
            CubeListBuilder.create().texOffs(4, 0)
                .addBox(-0.5F, 1.0F, -5.0F, 1.0F, 1.0F, 0.0F),
            PartPose.ZERO
        );

        PartDefinition body = root.addOrReplaceChild("body",
            CubeListBuilder.create().texOffs(0, 0)
                .addBox(-2.5F, -3.0F, 0.0F, 5.0F, 5.0F, 8.0F),
            PartPose.offset(0.0F, 21.0F, -3.0F)
        );

        body.addOrReplaceChild("fur1",
            CubeListBuilder.create().texOffs(0, 22)
                .addBox(-3.5F, -3.0F, 0.0F, 7.0F, 6.0F, 0.0F),
            PartPose.offset(0.0F, -1.0F, 2.0F)
        );

        body.addOrReplaceChild("fur2",
            CubeListBuilder.create().texOffs(14, 22)
                .addBox(-3.5F, -3.0F, 0.0F, 7.0F, 6.0F, 0.0F),
            PartPose.offset(0.0F, -1.0F, 6.0F)
        );

        root.addOrReplaceChild("tail",
            CubeListBuilder.create().texOffs(12, 5)
                .addBox(0.0F, 0.0F, -1.0F, 0.0F, 1.0F, 8.0F),
            PartPose.offset(0.0F, 21.0F, 5.0F)
        );

        root.addOrReplaceChild("right_hind_leg",
            CubeListBuilder.create().texOffs(0, 0)
                .addBox(-0.5F, -1.0F, -2.0F, 1.0F, 2.0F, 2.0F),
            PartPose.offset(-2.0F, 23.0F, 4.0F)
        );

        root.addOrReplaceChild("left_hind_leg",
            CubeListBuilder.create().texOffs(0, 0)
                .addBox(-0.5F, -1.0F, -2.0F, 1.0F, 2.0F, 2.0F),
            PartPose.offset(2.0F, 23.0F, 4.0F)
        );

        root.addOrReplaceChild("right_front_leg",
            CubeListBuilder.create().texOffs(0, 0)
                .addBox(-0.5F, -1.0F, -2.0F, 1.0F, 2.0F, 2.0F),
            PartPose.offset(-2.0F, 23.0F, -1.0F)
        );

        root.addOrReplaceChild("left_front_leg",
            CubeListBuilder.create().texOffs(0, 0)
                .addBox(-0.5F, -1.0F, -2.0F, 1.0F, 2.0F, 2.0F),
            PartPose.offset(2.0F, 23.0F, -1.0F)
        );

        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void setupAnim(RatRenderState state) {
        super.setupAnim(state);

        float limbSwing = state.walkAnimationPos;
        float limbSwingAmount = state.walkAnimationSpeed;

        this.rightHindLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        this.leftHindLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        this.rightFrontLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        this.leftFrontLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;

        this.tail.yRot = Mth.cos(limbSwing * 0.6662F) * 0.4F * limbSwingAmount;
        this.head.xRot = state.xRot * ((float) Math.PI / 180F);
        this.head.yRot = state.yRot * ((float) Math.PI / 180F);
    }
}
