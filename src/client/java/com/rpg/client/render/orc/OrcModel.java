package com.rpg.client.render.orc;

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
public class OrcModel extends EntityModel<OrcRenderState> {

    private final ModelPart root;
    public final ModelPart body;
    public final ModelPart head;
    public final ModelPart right_arm;
    public final ModelPart right_item;
    public final ModelPart left_arm;
    public final ModelPart shield;
    public final ModelPart right_leg;
    public final ModelPart left_leg;

    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation attackAnimation;
    private final KeyframeAnimation blockAnimation;

    public OrcModel(ModelPart root) {
        super(root);
        this.root = root.getChild("root");
        this.body = this.root.getChild("body");
        this.head = this.body.getChild("head");
        this.right_arm = this.body.getChild("right_arm");
        this.right_item = this.right_arm.getChild("right_item");
        this.left_arm = this.body.getChild("left_arm");
        this.shield = this.left_arm.getChild("shield");
        this.right_leg = this.root.getChild("right_leg");
        this.left_leg = this.root.getChild("left_leg");

        this.walkAnimation = OrcAnimations.WALK.bake(root);
        this.attackAnimation = OrcAnimations.ATTACK.bake(root);
        this.blockAnimation = OrcAnimations.BLOCK.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -11.0F, -3.0F, 10.0F, 11.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -6.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(26, 16).addBox(-3.0F, -4.0F, -5.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
            .texOffs(16, 38).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -11.0F, 0.0F));

        PartDefinition ear_left_r1 = head.addOrReplaceChild("ear_left_r1", CubeListBuilder.create().texOffs(40, 39).addBox(-2.0F, -6.0F, -1.0F, 3.0F, 6.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.75F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));

        PartDefinition ear_right_r1 = head.addOrReplaceChild("ear_right_r1", CubeListBuilder.create().texOffs(16, 43).addBox(-2.0F, -6.0F, -1.0F, 3.0F, 6.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, 0.0F, -1.0F, 0.0F, 0.7854F, 0.0F));

        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(32, 0).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-6.5F, -10.0F, 0.0F));

        PartDefinition right_item = right_arm.addOrReplaceChild("right_item", CubeListBuilder.create(), PartPose.offset(0.0F, 9.5F, -2.0F));

        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(26, 28).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(6.5F, -10.0F, 0.0F));

        PartDefinition shield = left_arm.addOrReplaceChild("shield", CubeListBuilder.create().texOffs(0, 16).addBox(0.0F, -3.0F, -5.5F, 2.0F, 11.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offset(1.5F, 6.0F, 0.0F));

        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 38).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, -6.0F, 0.0F));

        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(40, 28).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, -6.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    public void translateToHand(PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.right_arm.translateAndRotate(poseStack);
        this.right_item.translateAndRotate(poseStack);
    }

    @Override
    public void setupAnim(OrcRenderState state) {
        super.setupAnim(state);
        this.root.resetPose();

        float speed = Mth.clamp(state.walkAnimationSpeed, 0.0F, 1.0F);
        if (speed > 0.01F) {
            this.walkAnimation.applyWalk(state.walkAnimationPos, speed, 1.0F, 1.0F);
        }
        if (this.attackAnimation != null) {
            this.attackAnimation.apply(state.attackAnimationState, state.ageInTicks);
        }
        if (this.blockAnimation != null) {
            this.blockAnimation.apply(state.blockAnimationState, state.ageInTicks);
        }
    }
}
