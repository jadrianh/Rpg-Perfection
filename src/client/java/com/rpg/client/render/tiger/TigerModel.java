package com.rpg.client.render.tiger;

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
public class TigerModel extends EntityModel<TigerRenderState> {

    public final ModelPart body;
    public final ModelPart tail;
    public final ModelPart tail2;
    public final ModelPart head;
    public final ModelPart snout;
    public final ModelPart earleft;
    public final ModelPart earright;
    public final ModelPart legleft;
    public final ModelPart legright;
    public final ModelPart armleft;
    public final ModelPart armright;

    private final KeyframeAnimation pawRightAnimation;
    private final KeyframeAnimation pawLeftAnimation;
    private final KeyframeAnimation tailFlickAnimation;
    private final KeyframeAnimation leapAnimation;

    public TigerModel(ModelPart root) {
        super(root.getChild("root"));

        ModelPart rootPart = root.getChild("root");
        this.body = rootPart.getChild("body");
        this.head = this.body.getChild("head");
        this.tail = this.body.getChild("tail");
        this.tail2 = this.tail.getChild("tail2");
        this.snout = this.head.getChild("snout");
        this.earleft = this.head.getChild("earleft");
        this.earright = this.head.getChild("earright");
        this.legleft = this.body.getChild("legleft");
        this.legright = this.body.getChild("legright");
        this.armleft = this.body.getChild("armleft");
        this.armright = this.body.getChild("armright");

        this.pawRightAnimation = TigerAnimations.TIGER_PAW_R.bake(root);
        this.pawLeftAnimation = TigerAnimations.TIGER_PAW_L.bake(root);
        this.tailFlickAnimation = TigerAnimations.TIGER_TAIL_FLICK.bake(root);
        this.leapAnimation = TigerAnimations.TIGER_LEAP.bake(root);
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
                .addBox(-5.0F, -6.0F, -12.0F, 10.0F, 11.0F, 22.0F),
            PartPose.offset(0.0F, -14.0F, 0.0F)
        );

        PartDefinition tail = body.addOrReplaceChild(
            "tail",
            CubeListBuilder.create()
                .texOffs(46, 34)
                .addBox(-1.5F, -1.0F, 0.0F, 3.0F, 9.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, -4.0F, 8.6F, 0.0873F, 0.0F, 0.0F)
        );

        tail.addOrReplaceChild(
            "tail2",
            CubeListBuilder.create()
                .texOffs(43, 0)
                .addBox(-1.5F, 0.0F, 0.0F, 3.0F, 9.0F, 3.0F, new CubeDeformation(-0.1F)),
            PartPose.offsetAndRotation(0.0F, 7.9F, 0.0F, 0.2182F, 0.0F, 0.0F)
        );

        PartDefinition head = body.addOrReplaceChild(
            "head",
            CubeListBuilder.create()
                .texOffs(0, 34)
                .addBox(-4.0F, -4.0F, -6.0F, 8.0F, 7.0F, 6.0F)
                .texOffs(9, 15)
                .addBox(4.0F, -1.0F, -5.0F, 1.0F, 4.0F, 2.0F)
                .texOffs(9, 15)
                .mirror()
                .addBox(-5.0F, -1.0F, -5.0F, 1.0F, 4.0F, 2.0F),
            PartPose.offset(0.0F, -4.0F, -12.0F)
        );

        head.addOrReplaceChild(
            "earleft",
            CubeListBuilder.create()
                .texOffs(0, 15)
                .addBox(0.0F, -2.0F, -2.0F, 1.0F, 2.0F, 3.0F),
            PartPose.offset(3.0F, -4.0F, -2.0F)
        );

        head.addOrReplaceChild(
            "earright",
            CubeListBuilder.create()
                .texOffs(0, 15)
                .mirror()
                .addBox(-1.0F, -2.0F, -2.0F, 1.0F, 2.0F, 3.0F),
            PartPose.offset(-3.0F, -4.0F, -2.0F)
        );

        head.addOrReplaceChild(
            "snout",
            CubeListBuilder.create()
                .texOffs(43, 13)
                .addBox(-2.0F, 0.0F, -3.0F, 4.0F, 4.0F, 3.0F),
            PartPose.offsetAndRotation(0.0F, -1.0F, -6.0F, 0.1745F, 0.0F, 0.0F)
        );

        body.addOrReplaceChild(
            "legleft",
            CubeListBuilder.create()
                .texOffs(0, 48)
                .addBox(-2.0F, -2.0F, -3.0F, 4.0F, 11.0F, 5.0F),
            PartPose.offset(2.9F, 5.0F, 7.9F)
        );

        body.addOrReplaceChild(
            "legright",
            CubeListBuilder.create()
                .texOffs(0, 48)
                .mirror()
                .addBox(-2.0F, -2.0F, -3.0F, 4.0F, 11.0F, 5.0F),
            PartPose.offset(-2.9F, 5.0F, 7.9F)
        );

        body.addOrReplaceChild(
            "armleft",
            CubeListBuilder.create()
                .texOffs(29, 34)
                .addBox(-2.0F, -5.5F, -2.0F, 4.0F, 21.0F, 4.0F),
            PartPose.offset(3.5F, -1.5F, -9.0F)
        );

        body.addOrReplaceChild(
            "armright",
            CubeListBuilder.create()
                .texOffs(29, 34)
                .mirror()
                .addBox(-2.0F, -5.5F, -2.0F, 4.0F, 21.0F, 4.0F),
            PartPose.offset(-3.5F, -1.5F, -9.0F)
        );

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(TigerRenderState state) {
        super.setupAnim(state);
        this.root.resetPose();

        this.pawRightAnimation.apply(state.pawRightAnimationState, state.ageInTicks);
        this.pawLeftAnimation.apply(state.pawLeftAnimationState, state.ageInTicks);
        this.tailFlickAnimation.apply(state.tailFlickAnimationState, state.ageInTicks);
        this.leapAnimation.apply(state.leapAnimationState, state.ageInTicks);

        float limbSwing = state.walkAnimationPos;
        float limbSwingAmount = state.walkAnimationSpeed;

        if (state.isRunning) {
            float runSpeed = 1.0F;
            float runDegree = 0.8F;

            this.armleft.xRot += Mth.cos(limbSwing * runSpeed) * runDegree * 0.75F * limbSwingAmount;
            this.armright.xRot += Mth.cos(limbSwing * runSpeed) * runDegree * 0.75F * limbSwingAmount;
            this.legleft.xRot += Mth.cos(limbSwing * runSpeed + (float) Math.PI) * runDegree * 1.0F * limbSwingAmount;
            this.legright.xRot += Mth.cos(limbSwing * runSpeed + (float) Math.PI) * runDegree * 1.0F * limbSwingAmount;

            this.body.y += Mth.sin(limbSwing * runSpeed) * 2.0F * limbSwingAmount;
            this.head.y -= Mth.sin(limbSwing * runSpeed) * 1.0F * limbSwingAmount;
            this.tail.zRot += Mth.cos(limbSwing * runSpeed) * 0.5F * limbSwingAmount;
        } else {
            float walkSpeed = 0.7F;
            float walkDegree = 0.8F;

            this.armright.xRot += Mth.cos(limbSwing * walkSpeed) * walkDegree * 0.5F * limbSwingAmount;
            this.armleft.xRot += Mth.cos(limbSwing * walkSpeed + (float) Math.PI) * walkDegree * 0.5F * limbSwingAmount;
            this.legright.xRot += Mth.cos(limbSwing * walkSpeed + (float) Math.PI) * walkDegree * 0.8F * limbSwingAmount;
            this.legleft.xRot += Mth.cos(limbSwing * walkSpeed) * walkDegree * 0.8F * limbSwingAmount;

            this.tail.zRot += Mth.cos(limbSwing * walkSpeed) * walkDegree * 0.4F * limbSwingAmount;
            this.tail2.zRot += Mth.cos(limbSwing * walkSpeed) * walkDegree * 0.4F * limbSwingAmount;
        }

        float idleSpeed = 0.1F;
        this.tail.yRot += Mth.cos(state.ageInTicks * idleSpeed) * 0.15F;
        this.tail2.yRot += Mth.cos(state.ageInTicks * idleSpeed) * 0.25F;

        if (state.sitProgress > 0.0F) {
            float sit = state.sitProgress / 5.0F;
            this.body.y = Mth.lerp(sit, this.body.y, -8.5F);
            this.body.xRot = Mth.lerp(sit, this.body.xRot, -0.40F);

            this.legleft.xRot = Mth.lerp(sit, this.legleft.xRot, -1.5707F);
            this.legright.xRot = Mth.lerp(sit, this.legright.xRot, -1.5707F);
            this.legleft.yRot = Mth.lerp(sit, this.legleft.yRot, -0.26F);
            this.legright.yRot = Mth.lerp(sit, this.legright.yRot, 0.26F);
            this.legleft.y = Mth.lerp(sit, this.legleft.y, 4.0F);
            this.legright.y = Mth.lerp(sit, this.legright.y, 4.0F);
            this.legleft.z = Mth.lerp(sit, this.legleft.z, 7.5F);
            this.legright.z = Mth.lerp(sit, this.legright.z, 7.5F);

            this.armleft.xRot = Mth.lerp(sit, this.armleft.xRot, 0.40F);
            this.armright.xRot = Mth.lerp(sit, this.armright.xRot, 0.40F);
            this.armleft.yRot = Mth.lerp(sit, this.armleft.yRot, 0.0F);
            this.armright.yRot = Mth.lerp(sit, this.armright.yRot, 0.0F);
            this.armleft.z = Mth.lerp(sit, this.armleft.z, -8.0F);
            this.armright.z = Mth.lerp(sit, this.armright.z, -8.0F);

            this.head.xRot = Mth.lerp(sit, this.head.xRot, 0.40F);
            this.tail.xRot = Mth.lerp(sit, this.tail.xRot, 0.65F);
        }

        if (state.sleepProgress > 0.0F) {
            float sleep = state.sleepProgress / 5.0F;
            boolean leftSleep = (state.entityId % 2 == 0);
            float side = leftSleep ? -1.0F : 1.0F;

            this.body.zRot = Mth.lerp(sleep, this.body.zRot, side * 1.5707F);
            this.head.zRot = Mth.lerp(sleep, this.head.zRot, -side * 1.25F);
            this.body.y = Mth.lerp(sleep, this.body.y, -5.0F);
            this.head.y = Mth.lerp(sleep, this.head.y, -3.0F);

            this.armleft.xRot = Mth.lerp(sleep, this.armleft.xRot, -0.35F);
            this.armright.xRot = Mth.lerp(sleep, this.armright.xRot, -0.35F);
            this.legleft.xRot = Mth.lerp(sleep, this.legleft.xRot, -0.35F);
            this.legright.xRot = Mth.lerp(sleep, this.legright.xRot, -0.35F);
        }

        if (state.sleepProgress == 0.0F) {
            this.head.yRot += state.yRot * ((float) Math.PI / 180.0F);
            this.head.xRot += state.xRot * ((float) Math.PI / 180.0F);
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
