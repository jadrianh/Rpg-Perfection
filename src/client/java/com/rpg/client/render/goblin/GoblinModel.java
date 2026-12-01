package com.rpg.client.render.goblin;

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
public class GoblinModel extends EntityModel<GoblinRenderState> {

    public enum Variant {
        GOBLIN, SPEAR_GOBLIN, RANGER, BOMBER
    }

    public final ModelPart body;
    public final ModelPart jacket;
    public final ModelPart accessory;
    public final ModelPart carcaj;
    public final ModelPart barrel;
    public final ModelPart left_leg;
    public final ModelPart left_arm;
    public final ModelPart left_sleeve;
    public final ModelPart right_leg;
    public final ModelPart right_arm;
    public final ModelPart right_item;
    public final ModelPart right_sleeve;
    public final ModelPart head;
    public final ModelPart headwear;

    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation attackAnimation;
    private final KeyframeAnimation tntThrowAnimation;

    private final Variant variant;

    public GoblinModel(ModelPart root, Variant variant) {
        super(root);
        this.variant = variant;
        this.body = root.getChild("body");
        this.jacket = this.body.getChild("jacket");
        this.accessory = this.body.getChild("accessory");
        this.carcaj = this.accessory.getChild("carcaj");
        this.barrel = this.accessory.getChild("tnt");
        this.left_leg = root.getChild("left_leg");
        this.left_arm = root.getChild("left_arm");
        this.left_sleeve = this.left_arm.getChild("left_sleeve");
        this.right_leg = root.getChild("right_leg");
        this.right_arm = root.getChild("right_arm");
        this.right_item = this.right_arm.getChild("right_item");
        this.right_sleeve = this.right_arm.getChild("right_sleeve");
        this.head = root.getChild("head");
        this.headwear = this.head.getChild("headwear");

        this.walkAnimation = GoblinAnimations.WALK.bake(root);
        this.attackAnimation = GoblinAnimations.ATTACK.bake(root);
        this.tntThrowAnimation = (variant == Variant.BOMBER || variant == Variant.SPEAR_GOBLIN)
            ? GoblinAnimations.TNT_THROW.bake(root) : null;

        // Accesorios visibles segun variante
        boolean spear = variant == Variant.SPEAR_GOBLIN;
        boolean bomber = variant == Variant.BOMBER;
        this.carcaj.visible = spear;
        this.barrel.visible = bomber;
    }

    public static LayerDefinition createBodyLayer(Variant variant) {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 24).addBox(-2.0F, -5.0F, -1.0F, 4.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.0F, 18.0F, 0.0F));

        PartDefinition jacket = body.addOrReplaceChild("jacket", CubeListBuilder.create().texOffs(12, 24).addBox(-3.0F, -5.0F, -1.0F, 4.0F, 5.0F, 2.0F, new CubeDeformation(0.25F)), PartPose.offset(1.0F, 0.0F, 0.0F));

        PartDefinition accessory = body.addOrReplaceChild("accessory", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition carcaj = accessory.addOrReplaceChild("carcaj", CubeListBuilder.create(), PartPose.offset(1.0F, 6.0F, 0.0F));

        PartDefinition carcaj_r1 = carcaj.addOrReplaceChild("carcaj_r1", CubeListBuilder.create().texOffs(32, 13).addBox(-2.0F, -8.0F, -1.0F, 3.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.0F, -5.0F, 2.0F, 0.0F, 0.0F, 1.117F));

        PartDefinition barrel = accessory.addOrReplaceChild("tnt", CubeListBuilder.create().texOffs(36, 0).addBox(-4.0F, -11.0F, 1.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, 6.0F, 0.0F));

        PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(8, 31).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 18.0F, 0.0F));

        PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(24, 13).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, 14.0F, 0.0F));

        PartDefinition left_sleeve = left_arm.addOrReplaceChild("left_sleeve", CubeListBuilder.create().texOffs(28, 0).addBox(5.0F, -1.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.25F)), PartPose.offset(-6.0F, 0.0F, 0.0F));

        PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(16, 31).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 18.0F, 0.0F));

        PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(24, 22).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, 14.0F, 0.0F));

        PartDefinition right_item = right_arm.addOrReplaceChild("right_item", CubeListBuilder.create(), PartPose.offset(0.0F, 6.0F, 0.0F));

        PartDefinition right_sleeve = right_arm.addOrReplaceChild("right_sleeve", CubeListBuilder.create().texOffs(0, 31).addBox(-5.0F, -11.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.25F)), PartPose.offset(4.0F, 10.0F, 0.0F));

        PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 13).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.0F))
            .texOffs(24, 35).addBox(-1.0F, -3.0F, -4.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.0F, 13.0F, 0.0F));

        PartDefinition right_ear_r1 = head.addOrReplaceChild("right_ear_r1", CubeListBuilder.create().texOffs(28, 9).addBox(-4.8264F, -4.0F, 4.0152F, 4.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.5736F, 0.0F, -4.0152F, 0.0F, 0.3491F, 0.0F));

        PartDefinition left_ear_r1 = head.addOrReplaceChild("left_ear_r1", CubeListBuilder.create().texOffs(24, 31).addBox(-5.0F, -4.0F, 5.0F, 4.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(9.4F, 0.0F, -3.0F, 0.0F, -0.3491F, 0.0F));

        PartDefinition headwear = head.addOrReplaceChild("headwear", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -16.5F, -3.5F, 7.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, 11.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    public void translateToHand(PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.right_arm.translateAndRotate(poseStack);
        this.right_item.translateAndRotate(poseStack);
    }

    @Override
    public void setupAnim(GoblinRenderState state) {
        super.setupAnim(state);
        this.root.resetPose();

        float speed = Mth.clamp(state.walkAnimationSpeed, 0.0F, 1.0F);
        if (speed > 0.01F) {
            this.walkAnimation.applyWalk(state.walkAnimationPos, speed, 1.0F, 1.0F);
        }
        if (this.attackAnimation != null) {
            this.attackAnimation.apply(state.attackAnimationState, state.ageInTicks);
        }
        if ((this.variant == Variant.BOMBER || this.variant == Variant.SPEAR_GOBLIN) && this.tntThrowAnimation != null) {
            this.tntThrowAnimation.apply(state.throwAnimationState, state.ageInTicks);
        }
    }
}
