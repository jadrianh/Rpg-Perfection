package com.rpg.client.render.crocodile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class CrocodileModel extends EntityModel<CrocodileRenderState> {

    public final ModelPart body;
    public final ModelPart leftLeg;
    public final ModelPart leftFoot;
    public final ModelPart rightLeg;
    public final ModelPart rightFoot;
    public final ModelPart leftArm;
    public final ModelPart leftHand;
    public final ModelPart rightArm;
    public final ModelPart rightHand;
    public final ModelPart tail1;
    public final ModelPart tail2;
    public final ModelPart tail3;
    public final ModelPart neck;
    public final ModelPart head;
    public final ModelPart crown;
    public final ModelPart jaw;

    private final KeyframeAnimation lungeAnimation;
    private final KeyframeAnimation deathRollAnimation;

    public CrocodileModel(ModelPart root) {
        super(root.getChild("root"));

        ModelPart rootPart = root.getChild("root");
        this.body = rootPart.getChild("body");
        this.leftLeg = this.body.getChild("left_leg");
        this.leftFoot = this.leftLeg.getChild("left_foot");
        this.rightLeg = this.body.getChild("right_leg");
        this.rightFoot = this.rightLeg.getChild("right_foot");
        this.leftArm = this.body.getChild("left_arm");
        this.leftHand = this.leftArm.getChild("left_hand");
        this.rightArm = this.body.getChild("right_arm");
        this.rightHand = this.rightArm.getChild("right_hand");
        this.tail1 = this.body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.crown = this.head.getChild("crown");
        this.jaw = this.head.getChild("jaw");

        this.lungeAnimation = CrocodileAnimations.CROCODILE_LUNGE.bake(root);
        this.deathRollAnimation = CrocodileAnimations.CROCODILE_DEATHROLL.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();

        PartDefinition rootPart = rootDef.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition body = rootPart.addOrReplaceChild(
            "body",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-8.0F, -7.0F, -13.0F, 16.0F, 12.0F, 27.0F),
            PartPose.offset(0.0F, -9.0F, 0.0F)
        );

        PartDefinition leftLeg = body.addOrReplaceChild(
            "left_leg",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-2.0F, -2.0F, -5.0F, 5.0F, 8.0F, 8.0F),
            PartPose.offset(8.0F, 3.0F, 10.0F)
        );

        leftLeg.addOrReplaceChild(
            "left_foot",
            CubeListBuilder.create()
                .texOffs(45, 42)
                .addBox(-2.0F, -0.01F, -5.0F, 5.0F, 0.0F, 6.0F),
            PartPose.offset(2.0F, 6.0F, -3.0F)
        );

        PartDefinition rightLeg = body.addOrReplaceChild(
            "right_leg",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .mirror()
                .addBox(-3.0F, -2.0F, -5.0F, 5.0F, 8.0F, 8.0F),
            PartPose.offset(-8.0F, 3.0F, 10.0F)
        );

        rightLeg.addOrReplaceChild(
            "right_foot",
            CubeListBuilder.create()
                .texOffs(45, 42)
                .mirror()
                .addBox(-3.0F, -0.01F, -5.0F, 5.0F, 0.0F, 6.0F),
            PartPose.offset(-2.0F, 6.0F, -3.0F)
        );

        PartDefinition leftArm = body.addOrReplaceChild(
            "left_arm",
            CubeListBuilder.create()
                .texOffs(0, 40)
                .addBox(-2.0F, -2.0F, -2.0F, 4.0F, 10.0F, 4.0F),
            PartPose.offset(9.0F, 1.0F, -9.0F)
        );

        leftArm.addOrReplaceChild(
            "left_hand",
            CubeListBuilder.create()
                .texOffs(0, 17)
                .addBox(-2.0F, -0.01F, -7.0F, 6.0F, 0.0F, 7.0F),
            PartPose.offset(0.0F, 8.0F, 1.0F)
        );

        PartDefinition rightArm = body.addOrReplaceChild(
            "right_arm",
            CubeListBuilder.create()
                .texOffs(0, 40)
                .mirror()
                .addBox(-2.0F, -2.0F, -2.0F, 4.0F, 10.0F, 4.0F),
            PartPose.offset(-9.0F, 1.0F, -9.0F)
        );

        rightArm.addOrReplaceChild(
            "right_hand",
            CubeListBuilder.create()
                .texOffs(0, 17)
                .mirror()
                .addBox(-4.0F, -0.01F, -7.0F, 6.0F, 0.0F, 7.0F),
            PartPose.offset(0.0F, 8.0F, 1.0F)
        );

        PartDefinition tail1 = body.addOrReplaceChild(
            "tail1",
            CubeListBuilder.create()
                .texOffs(0, 40)
                .addBox(-5.0F, -5.0F, -2.0F, 10.0F, 10.0F, 24.0F)
                .texOffs(45, 51)
                .addBox(-5.0F, -7.0F, -2.0F, 10.0F, 2.0F, 24.0F),
            PartPose.offset(0.0F, 0.0F, 16.0F)
        );

        PartDefinition tail2 = tail1.addOrReplaceChild(
            "tail2",
            CubeListBuilder.create()
                .texOffs(62, 15)
                .addBox(-3.0F, -3.0F, -2.0F, 6.0F, 7.0F, 25.0F)
                .texOffs(43, 78)
                .addBox(-2.0F, -5.0F, -2.0F, 4.0F, 2.0F, 20.0F),
            PartPose.offset(0.0F, 1.0F, 24.0F)
        );

        tail2.addOrReplaceChild(
            "tail3",
            CubeListBuilder.create()
                .texOffs(0, 75)
                .addBox(0.0F, -6.0F, 0.0F, 0.0F, 10.0F, 21.0F),
            PartPose.offset(0.0F, 0.0F, 18.0F)
        );

        PartDefinition neck = body.addOrReplaceChild(
            "neck",
            CubeListBuilder.create()
                .texOffs(80, 89)
                .addBox(-6.0F, -5.0F, -10.0F, 12.0F, 10.0F, 12.0F)
                .texOffs(60, 0)
                .addBox(-4.0F, -6.0F, -10.0F, 8.0F, 1.0F, 12.0F),
            PartPose.offset(0.0F, 0.0F, -15.0F)
        );

        PartDefinition head = neck.addOrReplaceChild(
            "head",
            CubeListBuilder.create()
                .texOffs(72, 78)
                .addBox(-5.0F, -4.0F, -5.0F, 10.0F, 4.0F, 6.0F)
                .texOffs(60, 14)
                .addBox(-4.0F, -5.0F, -5.0F, 8.0F, 1.0F, 5.0F)
                .texOffs(22, 78)
                .addBox(-3.0F, -4.0F, -17.0F, 6.0F, 4.0F, 12.0F),
            PartPose.offset(0.0F, 1.0F, -11.0F)
        );

        head.addOrReplaceChild(
            "crown",
            CubeListBuilder.create()
                .texOffs(49, 54)
                .addBox(-1.5F, -5.0F, -2.0F, 3.0F, 5.0F, 3.0F),
            PartPose.offset(0.0F, -5.0F, -2.0F)
        );

        head.addOrReplaceChild(
            "left_upperteeth",
            CubeListBuilder.create()
                .texOffs(104, 23)
                .addBox(0.0F, 0.0F, -0.025F, 3.0F, 2.0F, 11.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 0.0F, 0.0F, -0.0873F)
        );

        head.addOrReplaceChild(
            "right_upperteeth",
            CubeListBuilder.create()
                .texOffs(104, 23)
                .mirror()
                .addBox(-3.0F, 0.0F, -0.025F, 3.0F, 2.0F, 11.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 0.0F, 0.0F, 0.0873F)
        );

        PartDefinition jaw = head.addOrReplaceChild(
            "jaw",
            CubeListBuilder.create()
                .texOffs(100, 7)
                .addBox(-5.5F, -2.0F, -6.0F, 11.0F, 5.0F, 7.0F)
                .texOffs(90, 48)
                .addBox(-3.0F, 0.0F, -17.0F, 6.0F, 3.0F, 11.0F),
            PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        jaw.addOrReplaceChild(
            "left_lowerteeth",
            CubeListBuilder.create()
                .texOffs(105, 67)
                .addBox(0.0F, -2.0F, -0.025F, 3.0F, 2.0F, 11.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 0.0F, 0.0F, 0.0873F)
        );

        jaw.addOrReplaceChild(
            "right_lowerteeth",
            CubeListBuilder.create()
                .texOffs(105, 67)
                .mirror()
                .addBox(-3.0F, -2.0F, -0.025F, 3.0F, 2.0F, 11.0F),
            PartPose.offsetAndRotation(0.0F, 0.0F, -17.0F, 0.0F, 0.0F, -0.0873F)
        );

        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(CrocodileRenderState state) {
        super.setupAnim(state);
        this.root.resetPose();

        this.crown.visible = state.isCrowned;

        this.lungeAnimation.apply(state.lungeAnimationState, state.ageInTicks);
        this.deathRollAnimation.apply(state.deathRollAnimationState, state.ageInTicks);

        float limbSwing = state.walkAnimationPos;
        float limbSwingAmount = state.walkAnimationSpeed;

        boolean inWater = state.swimProgress > 0.0F;
        float swimProgress = state.swimProgress / 10.0F;
        float baskProgress = state.baskingProgress / 10.0F;
        float grabProgress = state.grabProgress / 10.0F;

        if (inWater) {
            float swimSpeed = 1.0F;
            float swimDegree = 0.25F;

            this.body.yRot += Mth.cos(limbSwing * swimSpeed) * swimDegree * 0.7F * limbSwingAmount;
            this.neck.yRot += Mth.cos(limbSwing * swimSpeed + 0.5F) * swimDegree * 0.5F * limbSwingAmount;
            this.head.yRot += Mth.cos(limbSwing * swimSpeed + 1.0F) * swimDegree * 0.3F * limbSwingAmount;
            this.tail1.yRot += Mth.cos(limbSwing * swimSpeed - 1.0F) * swimDegree * 1.5F * limbSwingAmount;
            this.tail2.yRot += Mth.cos(limbSwing * swimSpeed - 2.0F) * swimDegree * 2.0F * limbSwingAmount;
            this.tail3.yRot += Mth.cos(limbSwing * swimSpeed - 3.0F) * swimDegree * 2.5F * limbSwingAmount;

            this.rightArm.xRot = Mth.lerp(swimProgress, this.rightArm.xRot, 1.3F);
            this.rightArm.zRot = Mth.lerp(swimProgress, this.rightArm.zRot, 1.57F);
            this.leftArm.xRot = Mth.lerp(swimProgress, this.leftArm.xRot, 1.3F);
            this.leftArm.zRot = Mth.lerp(swimProgress, this.leftArm.zRot, -1.57F);
            this.rightLeg.xRot = Mth.lerp(swimProgress, this.rightLeg.xRot, 1.3F);
            this.rightLeg.zRot = Mth.lerp(swimProgress, this.rightLeg.zRot, 1.57F);
            this.leftLeg.xRot = Mth.lerp(swimProgress, this.leftLeg.xRot, 1.3F);
            this.leftLeg.zRot = Mth.lerp(swimProgress, this.leftLeg.zRot, -1.57F);
        } else {
            float walkSpeed = 0.7F;
            float walkDegree = 0.7F;

            this.rightArm.xRot += Mth.cos(limbSwing * walkSpeed) * walkDegree * limbSwingAmount;
            this.leftArm.xRot += Mth.cos(limbSwing * walkSpeed + (float) Math.PI) * walkDegree * limbSwingAmount;
            this.rightLeg.xRot += Mth.cos(limbSwing * walkSpeed + (float) Math.PI) * walkDegree * limbSwingAmount;
            this.leftLeg.xRot += Mth.cos(limbSwing * walkSpeed) * walkDegree * limbSwingAmount;

            this.body.yRot += Mth.cos(limbSwing * walkSpeed) * walkDegree * 0.1F * limbSwingAmount;
            this.tail1.yRot += Mth.cos(limbSwing * walkSpeed - 1.0F) * walkDegree * 0.4F * limbSwingAmount;
            this.tail2.yRot += Mth.cos(limbSwing * walkSpeed - 2.0F) * walkDegree * 0.4F * limbSwingAmount;
            this.tail3.yRot += Mth.cos(limbSwing * walkSpeed - 3.0F) * walkDegree * 0.4F * limbSwingAmount;
        }

        if (baskProgress > 0.0F) {
            float side = (state.baskingType == 1) ? -1.0F : 1.0F;
            this.body.yRot = Mth.lerp(baskProgress, this.body.yRot, side * 0.12F);
            this.tail1.yRot = Mth.lerp(baskProgress, this.tail1.yRot, -side * 0.5F);
            this.tail2.yRot = Mth.lerp(baskProgress, this.tail2.yRot, -side * 0.35F);
            this.neck.yRot = Mth.lerp(baskProgress, this.neck.yRot, side * 0.17F);
            this.head.xRot = Mth.lerp(baskProgress, this.head.xRot, -1.0F);
            this.jaw.xRot = Mth.lerp(baskProgress, this.jaw.xRot, 1.0F);
        }

        if (grabProgress > 0.0F) {
            this.jaw.xRot = Mth.lerp(grabProgress, this.jaw.xRot, 0.52F);
            this.head.xRot = Mth.lerp(grabProgress, this.head.xRot, -0.17F);
        }

        if (baskProgress <= 0.0F && !state.deathRollAnimationState.isStarted()) {
            this.head.yRot += state.yRot * ((float) Math.PI / 180.0F) * 0.5F;
            this.neck.yRot += state.yRot * ((float) Math.PI / 180.0F) * 0.3F;
            this.head.xRot += state.xRot * ((float) Math.PI / 180.0F) * 0.7F;
        }

        if (state.isBaby) {
            this.head.xScale = 1.35F;
            this.head.yScale = 1.35F;
            this.head.zScale = 1.35F;
        } else {
            this.head.xScale = 1.0F;
            this.head.yScale = 1.0F;
            this.head.zScale = 1.0F;
        }
    }
}
