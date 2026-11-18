package com.rpg.client.render.werewolf;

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
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class WerewolfModel extends EntityModel<WerewolfRenderState> {

    public final ModelPart body;
    public final ModelPart chest_r1;
    public final ModelPart tail;
    public final ModelPart leg_left;
    public final ModelPart leg_right;
    public final ModelPart arm_left;
    public final ModelPart arm_right;
    public final ModelPart head;

    public WerewolfModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.chest_r1 = this.body.getChild("chest_r1");
        this.tail = this.body.getChild("tail");
        this.leg_left = root.getChild("leg_left");
        this.leg_right = root.getChild("leg_right");
        this.arm_left = root.getChild("arm_left");
        this.arm_right = root.getChild("arm_right");
        this.head = root.getChild("head");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body",
            CubeListBuilder.create()
                .texOffs(0, 27).addBox(-5.0F, -2.0F, -4.0F, 10.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, 12.0F, 2.0F)
        );

        PartDefinition chest_r1 = body.addOrReplaceChild("chest_r1",
            CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.0F, -14.0F, -6.0F, 14.0F, 14.0F, 12.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.2094F, 0.0F, 0.0F)
        );

        PartDefinition tail = body.addOrReplaceChild("tail",
            CubeListBuilder.create()
                .texOffs(53, 13).addBox(-2.5F, -4.0F, 0.0F, 5.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, 0.3491F, 0.0F, 0.0F)
        );

        tail.addOrReplaceChild("tail_top_r1",
            CubeListBuilder.create()
                .texOffs(46, 57).addBox(-3.0F, 0.0F, 0.0F, 6.0F, 0.0F, 9.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, -4.3F, -0.5F, 0.0F, 0.0F, -0.7854F)
        );

        tail.addOrReplaceChild("tail_side_right_r1",
            CubeListBuilder.create()
                .texOffs(15, 81).addBox(0.0F, -6.0F, -3.0F, 0.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(2.7F, 1.0F, 4.0F, 0.0F, 0.0F, 0.4363F)
        );

        tail.addOrReplaceChild("tail_side_left_r1",
            CubeListBuilder.create()
                .texOffs(80, 13).addBox(0.0F, -6.0F, -3.0F, 0.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(-2.7F, 1.0F, 4.0F, 0.0F, 0.0F, -0.4363F)
        );

        tail.addOrReplaceChild("tail_tip_cross_b_r1",
            CubeListBuilder.create()
                .texOffs(50, 67).addBox(0.0F, -9.0F, -4.5F, 0.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(3.0F, -0.5F, 4.5F, 0.0F, 0.0F, -0.7854F)
        );

        tail.addOrReplaceChild("tail_tip_cross_a_r1",
            CubeListBuilder.create()
                .texOffs(77, 41).addBox(-4.5F, -9.0F, 0.0F, 9.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, 2.5F, 5.5F, 0.0F, -1.5708F, 0.0F)
        );

        partdefinition.addOrReplaceChild("leg_left",
            CubeListBuilder.create()
                .texOffs(69, 67).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 7.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(46, 44).addBox(-2.5F, 7.0F, -7.0F, 5.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)),
            PartPose.offset(-3.5F, 15.0F, 2.5F)
        );

        partdefinition.addOrReplaceChild("leg_right",
            CubeListBuilder.create()
                .texOffs(70, 27).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 7.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(53, 0).addBox(-2.5F, 7.0F, -7.0F, 5.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)),
            PartPose.offset(3.5F, 15.0F, 2.5F)
        );

        PartDefinition arm_left = partdefinition.addOrReplaceChild("arm_left",
            CubeListBuilder.create()
                .texOffs(0, 41).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 14.0F, 6.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(-9.5F, 0.0F, -2.0F, -0.1745F, 0.0F, 0.0698F)
        );

        arm_left.addOrReplaceChild("fist_left_r1",
            CubeListBuilder.create()
                .texOffs(0, 65).addBox(-2.5F, -0.5F, -3.5F, 5.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, -0.4363F, 0.0F, 0.0F)
        );

        PartDefinition arm_right = partdefinition.addOrReplaceChild("arm_right",
            CubeListBuilder.create()
                .texOffs(23, 44).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 14.0F, 6.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(9.5F, 0.0F, -2.0F, -0.1745F, 0.0F, -0.0698F)
        );

        arm_right.addOrReplaceChild("fist_right_r1",
            CubeListBuilder.create()
                .texOffs(25, 67).addBox(-2.5F, -0.5F, -3.5F, 5.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, -0.4363F, 0.0F, 0.0F)
        );

        PartDefinition head = partdefinition.addOrReplaceChild("head",
            CubeListBuilder.create()
                .texOffs(37, 27).addBox(-4.0F, -6.0F, -7.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(28, 81).addBox(-2.0F, -2.0F, -11.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(45, 81).addBox(-2.0F, 1.0F, -11.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(84, 5).addBox(1.0F, 1.0F, -11.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(83, 81).addBox(-4.0F, -9.0F, -4.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(84, 0).addBox(2.0F, -9.0F, -4.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, 7.0F, -10.0F)
        );

        head.addOrReplaceChild("cheek_right_front_r1",
            CubeListBuilder.create()
                .texOffs(76, 81).addBox(-1.5F, -5.0F, 0.0F, 3.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(4.5F, 1.5F, -6.5F, 0.0F, 0.0F, 0.5236F)
        );

        head.addOrReplaceChild("cheek_right_side_r1",
            CubeListBuilder.create()
                .texOffs(0, 79).addBox(0.0F, -5.0F, -3.5F, 0.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(4.0F, 1.5F, -3.0F, 0.0F, 0.0F, 0.384F)
        );

        head.addOrReplaceChild("cheek_left_front_r1",
            CubeListBuilder.create()
                .texOffs(69, 81).addBox(-1.5F, -5.0F, 0.0F, 3.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(-4.5F, 1.5F, -6.5F, 0.0F, 0.0F, -0.5236F)
        );

        head.addOrReplaceChild("cheek_left_side_r1",
            CubeListBuilder.create()
                .texOffs(77, 51).addBox(0.0F, -5.0F, -3.5F, 0.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(-4.0F, 1.5F, -3.0F, 0.0F, 0.0F, -0.384F)
        );

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(WerewolfRenderState state) {
        super.setupAnim(state);
        this.resetPose();

        this.head.yRot = state.yRot * ((float) Math.PI / 180.0F);
        this.head.xRot = state.xRot * ((float) Math.PI / 180.0F);

        this.leg_left.xRot = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.2F * state.walkAnimationSpeed;
        this.leg_right.xRot = Mth.cos(state.walkAnimationPos * 0.6662F + (float) Math.PI) * 1.2F * state.walkAnimationSpeed;

        this.arm_left.xRot = -0.1745F + Mth.cos(state.walkAnimationPos * 0.6662F + (float) Math.PI) * 0.8F * state.walkAnimationSpeed;
        this.arm_right.xRot = -0.1745F + Mth.cos(state.walkAnimationPos * 0.6662F) * 0.8F * state.walkAnimationSpeed;

        this.tail.yRot = Mth.sin(state.ageInTicks * 0.1F) * 0.2F;
    }
}
