package com.rpg.client.render.bear;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.animation.KeyframeAnimation;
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
public class GrizzlyBearModel extends EntityModel<GrizzlyBearRenderState> {

    public final ModelPart body;
    public final ModelPart midbody;
    public final ModelPart head;
    public final ModelPart snout;
    public final ModelPart left_ear;
    public final ModelPart right_ear;
    public final ModelPart left_leg;
    public final ModelPart right_leg;
    public final ModelPart left_arm;
    public final ModelPart right_arm;

    private final KeyframeAnimation swipeRightAnimation;
    private final KeyframeAnimation swipeLeftAnimation;
    private final KeyframeAnimation maulAnimation;

    public GrizzlyBearModel(ModelPart root) {
        super(root.getChild("root"));

        ModelPart rootPart = root.getChild("root");
        this.body = rootPart.getChild("body");
        this.midbody = this.body.getChild("midbody");
        this.head = this.body.getChild("head");
        this.snout = this.head.getChild("snout");
        this.left_ear = this.head.getChild("left_ear");
        this.right_ear = this.head.getChild("right_ear");
        this.left_leg = this.body.getChild("left_leg");
        this.right_leg = this.body.getChild("right_leg");
        this.left_arm = this.body.getChild("left_arm");
        this.right_arm = this.body.getChild("right_arm");

        this.swipeRightAnimation = GrizzlyBearAnimations.BEAR_SWIPE_R.bake(root);
        this.swipeLeftAnimation = GrizzlyBearAnimations.BEAR_SWIPE_L.bake(root);
        this.maulAnimation = GrizzlyBearAnimations.BEAR_MAUL.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();

        PartDefinition root = rootDef.addOrReplaceChild(
            "root",
            CubeListBuilder.create(),
            PartPose.offset(0.0F, 24.0F, 0.0F)
        );

        PartDefinition body = root.addOrReplaceChild(
            "body",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-7.0F, -7.0F, -19.0F, 14.0F, 15.0F, 28.0F)
                .texOffs(0, 44)
                .addBox(-6.0F, 8.0F, -19.0F, 12.0F, 3.0F, 28.0F),
            PartPose.offset(0.0F, -19.0F, 6.0F)
        );

        body.addOrReplaceChild(
            "midbody",
            CubeListBuilder.create()
                .texOffs(27, 99)
                .addBox(-8.0F, -8.5F, -6.0F, 16.0F, 17.0F, 12.0F, new CubeDeformation(0.1F)),
            PartPose.offset(0.0F, 0.5F, -4.0F)
        );

        PartDefinition head = body.addOrReplaceChild(
            "head",
            CubeListBuilder.create()
                .texOffs(57, 0)
                .addBox(-5.0F, -5.0F, -6.0F, 10.0F, 10.0F, 8.0F),
            PartPose.offset(0.0F, -0.8F, -21.0F)
        );

        head.addOrReplaceChild(
            "snout",
            CubeListBuilder.create()
                .texOffs(0, 17)
                .addBox(-2.0F, 0.0F, -5.0F, 4.0F, 5.0F, 5.0F),
            PartPose.offset(0.0F, 0.0F, -6.0F)
        );

        head.addOrReplaceChild(
            "left_ear",
            CubeListBuilder.create()
                .texOffs(14, 17)
                .addBox(-1.5F, -2.0F, -1.0F, 3.0F, 2.0F, 2.0F),
            PartPose.offset(3.5F, -5.0F, -3.0F)
        );

        head.addOrReplaceChild(
            "right_ear",
            CubeListBuilder.create()
                .texOffs(14, 17)
                .mirror()
                .addBox(-1.5F, -2.0F, -1.0F, 3.0F, 2.0F, 2.0F),
            PartPose.offset(-3.5F, -5.0F, -3.0F)
        );

        body.addOrReplaceChild(
            "left_leg",
            CubeListBuilder.create()
                .texOffs(0, 76)
                .addBox(-3.0F, 0.0F, -3.0F, 6.0F, 11.0F, 8.0F),
            PartPose.offset(3.8F, 8.0F, 4.0F)
        );

        body.addOrReplaceChild(
            "right_leg",
            CubeListBuilder.create()
                .texOffs(0, 76)
                .mirror()
                .addBox(-3.0F, 0.0F, -3.0F, 6.0F, 11.0F, 8.0F),
            PartPose.offset(-3.8F, 8.0F, 4.0F)
        );

        body.addOrReplaceChild(
            "left_arm",
            CubeListBuilder.create()
                .texOffs(74, 78)
                .addBox(-3.0F, -3.0F, -3.0F, 6.0F, 18.0F, 7.0F),
            PartPose.offset(4.5F, 4.0F, -13.0F)
        );

        body.addOrReplaceChild(
            "right_arm",
            CubeListBuilder.create()
                .texOffs(74, 78)
                .mirror()
                .addBox(-3.0F, -3.0F, -3.0F, 6.0F, 18.0F, 7.0F),
            PartPose.offset(-4.5F, 4.0F, -13.0F)
        );

        return LayerDefinition.create(mesh, 128, 128);
    }

    public void translateToHand(PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        this.right_arm.translateAndRotate(poseStack);
    }

    @Override
    public void setupAnim(GrizzlyBearRenderState state) {
        super.setupAnim(state);
        this.root.resetPose();

        // Aplicar animaciones directas
        this.swipeRightAnimation.apply(state.swipeRightAnimationState, state.ageInTicks);
        this.swipeLeftAnimation.apply(state.swipeLeftAnimationState, state.ageInTicks);
        this.maulAnimation.apply(state.maulAnimationState, state.ageInTicks);

        float limbSwing = state.walkAnimationPos;
        float limbSwingAmount = state.walkAnimationSpeed;
        float sit = state.sitProgress / 10.0F;

        // Postura sentada (comando sentarse o mientras come)
        if (sit > 0.0F) {
            this.body.xRot = Mth.lerp(sit, this.body.xRot, -1.3962634F); // -80°
            this.body.y = Mth.lerp(sit, this.body.y, -8.5F); // Apoyar anca sobre el suelo sin hundirse
            this.head.xRot = Mth.lerp(sit, this.head.xRot, 1.3962634F); // +80° compensatorio al frente
            this.head.y = Mth.lerp(sit, this.head.y, 3.2F);
            this.head.z = Mth.lerp(sit, this.head.z, -22.0F);

            // Patas traseras: extendidas naturalmente hacia el frente sobre el suelo (media equilibrada)
            this.left_leg.xRot = Mth.lerp(sit, this.left_leg.xRot, -0.22F);
            this.right_leg.xRot = Mth.lerp(sit, this.right_leg.xRot, -0.22F);
            this.left_leg.y = Mth.lerp(sit, this.left_leg.y, 5.0F);
            this.right_leg.y = Mth.lerp(sit, this.right_leg.y, 5.0F);
            this.left_leg.z = Mth.lerp(sit, this.left_leg.z, 2.5F);
            this.right_leg.z = Mth.lerp(sit, this.right_leg.z, 2.5F);
            this.left_leg.yRot = Mth.lerp(sit, this.left_leg.yRot, 0.20F);
            this.right_leg.yRot = Mth.lerp(sit, this.right_leg.yRot, -0.20F);
            this.left_leg.zRot = Mth.lerp(sit, this.left_leg.zRot, -0.08F);
            this.right_leg.zRot = Mth.lerp(sit, this.right_leg.zRot, 0.08F);

            if (state.isEating) {
                // Brazos en la media equilibrada: sujetando el alimento frente a la boca y el hocico (estilo Panda)
                this.left_arm.xRot = Mth.lerp(sit, this.left_arm.xRot, -0.75F);
                this.right_arm.xRot = Mth.lerp(sit, this.right_arm.xRot, -0.75F);
                this.left_arm.yRot = Mth.lerp(sit, this.left_arm.yRot, -0.28F);
                this.right_arm.yRot = Mth.lerp(sit, this.right_arm.yRot, 0.28F);
                this.left_arm.zRot = Mth.lerp(sit, this.left_arm.zRot, -0.12F);
                this.right_arm.zRot = Mth.lerp(sit, this.right_arm.zRot, 0.12F);
                this.left_arm.x = Mth.lerp(sit, this.left_arm.x, 2.0F);
                this.right_arm.x = Mth.lerp(sit, this.right_arm.x, -2.0F);
                this.left_arm.y = Mth.lerp(sit, this.left_arm.y, 3.0F);
                this.right_arm.y = Mth.lerp(sit, this.right_arm.y, 3.0F);
                this.left_arm.z = Mth.lerp(sit, this.left_arm.z, -13.5F);
                this.right_arm.z = Mth.lerp(sit, this.right_arm.z, -13.5F);

                // Movimiento dinámico de masticar y llevar comida a la boca (Panda Style)
                float eatBob = Mth.sin(state.ageInTicks * 0.6F) * 0.08F;
                this.right_arm.xRot += eatBob;
                this.left_arm.xRot += eatBob;
                this.head.xRot += Mth.cos(state.ageInTicks * 0.6F) * 0.06F;
                this.snout.xRot += Mth.sin(state.ageInTicks * 0.8F) * 0.12F;
                this.head.zRot += Mth.cos(state.ageInTicks * 0.3F) * 0.03F;
            } else {
                // Postura sentada normal (reposo): los brazos descansan apoyados sobre el suelo al frente
                this.left_arm.xRot = Mth.lerp(sit, this.left_arm.xRot, 0.20F);
                this.right_arm.xRot = Mth.lerp(sit, this.right_arm.xRot, 0.20F);
                this.left_arm.yRot = Mth.lerp(sit, this.left_arm.yRot, 0.15F);
                this.right_arm.yRot = Mth.lerp(sit, this.right_arm.yRot, -0.15F);
                this.left_arm.z = Mth.lerp(sit, this.left_arm.z, -12.5F);
                this.right_arm.z = Mth.lerp(sit, this.right_arm.z, -12.5F);
                this.left_arm.y = Mth.lerp(sit, this.left_arm.y, 4.0F);
                this.right_arm.y = Mth.lerp(sit, this.right_arm.y, 4.0F);

                // Animación Idle de respiración suave mientras está sentado
                float breath = Mth.cos(state.ageInTicks * 0.08F) * 0.025F;
                this.body.xRot += breath;
                this.head.xRot -= breath;
                this.left_arm.xRot += breath * 0.5F;
                this.right_arm.xRot += breath * 0.5F;
            }
        }

        // Rotación de cabeza según pitch y yaw
        if (sit > 0.5F) {
            this.head.zRot += state.yRot * ((float) Math.PI / 180.0F);
            this.head.xRot += state.xRot * ((float) Math.PI / 180.0F);
        } else {
            this.head.yRot += state.yRot * ((float) Math.PI / 180.0F);
            this.head.xRot += state.xRot * ((float) Math.PI / 180.0F);
        }

        // Marcha cuadrúpeda natural en 4 patas
        float walkSpeed = 0.7F;
        float walkDegree = 0.7F;
        this.left_leg.xRot += Mth.cos(limbSwing * walkSpeed) * walkDegree * limbSwingAmount;
        this.right_leg.xRot += Mth.cos(limbSwing * walkSpeed + (float) Math.PI) * walkDegree * limbSwingAmount;

        if (sit == 0.0F) {
            this.right_arm.xRot += Mth.cos(limbSwing * walkSpeed) * walkDegree * limbSwingAmount;
            this.left_arm.xRot += Mth.cos(limbSwing * walkSpeed + (float) Math.PI) * walkDegree * limbSwingAmount;
            this.midbody.zRot += Mth.cos(limbSwing * walkSpeed * 0.5F) * 0.08F * limbSwingAmount;
            this.body.zRot += Mth.cos(limbSwing * walkSpeed * 0.5F) * 0.08F * limbSwingAmount;
        }

        if (state.isBaby) {
            this.head.xScale = 1.40F;
            this.head.yScale = 1.40F;
            this.head.zScale = 1.40F;
        } else {
            this.head.xScale = 1.0F;
            this.head.yScale = 1.0F;
            this.head.zScale = 1.0F;
        }
    }
}
