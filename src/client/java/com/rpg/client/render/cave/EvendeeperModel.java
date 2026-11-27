package com.rpg.client.render.cave;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class EvendeeperModel extends EntityModel<CreeperRenderState> {

    public final ModelPart root;
    public final ModelPart head;
    public final ModelPart body;
    public final ModelPart rightHindLeg;
    public final ModelPart leftHindLeg;
    public final ModelPart rightFrontLeg;
    public final ModelPart leftFrontLeg;

    public EvendeeperModel(ModelPart root) {
        super(root);
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("head",
            CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -6.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(32, 0).addBox(-4.0F, -8.0F, -6.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.2F))
                .texOffs(32, 38).addBox(-4.0F, -10.0F, -6.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.19F)),
            PartPose.offset(0.0F, 6.0F, 0.0F)
        );

        root.addOrReplaceChild("body",
            CubeListBuilder.create()
                .texOffs(0, 16).addBox(-4.0F, -18.0F, -2.0F, 8.0F, 14.0F, 4.0F)
                .texOffs(32, 16).addBox(-4.0F, -18.0F, -2.0F, 8.0F, 14.0F, 4.0F, new CubeDeformation(0.2F)),
            PartPose.offset(0.0F, 24.0F, 0.0F)
        );

        root.addOrReplaceChild("right_hind_leg",
            CubeListBuilder.create().texOffs(16, 36)
                .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F),
            PartPose.offset(-2.0F, 20.0F, 4.0F)
        );

        root.addOrReplaceChild("left_hind_leg",
            CubeListBuilder.create().texOffs(0, 34)
                .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
            PartPose.offset(2.0F, 18.0F, 4.0F)
        );

        root.addOrReplaceChild("right_front_leg",
            CubeListBuilder.create().texOffs(0, 34)
                .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
            PartPose.offset(-2.0F, 18.0F, -4.0F)
        );

        root.addOrReplaceChild("left_front_leg",
            CubeListBuilder.create().texOffs(16, 36)
                .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F),
            PartPose.offset(2.0F, 20.0F, -4.0F)
        );

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(CreeperRenderState state) {
        super.setupAnim(state);
        this.head.yRot = state.yRot * 0.017453292F;
        this.head.xRot = state.xRot * 0.017453292F;

        float walkSpeed = state.walkAnimationSpeed;
        float walkPos = state.walkAnimationPos;

        this.rightHindLeg.xRot = Mth.cos(walkPos * 0.6662F) * 1.4F * walkSpeed;
        this.leftHindLeg.xRot = Mth.cos(walkPos * 0.6662F + (float) Math.PI) * 1.4F * walkSpeed;
        this.rightFrontLeg.xRot = Mth.cos(walkPos * 0.6662F + (float) Math.PI) * 1.4F * walkSpeed;
        this.leftFrontLeg.xRot = Mth.cos(walkPos * 0.6662F) * 1.4F * walkSpeed;
    }
}
