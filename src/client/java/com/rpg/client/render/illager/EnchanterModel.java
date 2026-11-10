package com.rpg.client.render.illager;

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
public class EnchanterModel extends EntityModel<EnchanterRenderState> {

    public final ModelPart body;
    public final ModelPart book;
    public final ModelPart right;
    public final ModelPart left;
    public final ModelPart cape;
    public final ModelPart head;
    public final ModelPart nose;
    public final ModelPart arms;
    public final ModelPart leg0;
    public final ModelPart leg1;
    public final ModelPart rightArm;
    public final ModelPart rightItem;
    public final ModelPart leftArm;

    private final KeyframeAnimation castingAnimation;
    private final KeyframeAnimation generalAnimation;

    public EnchanterModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.book = root.getChild("book");
        this.right = this.book.getChild("right");
        this.left = this.book.getChild("left");
        this.cape = this.body.getChild("cape");
        this.head = this.body.getChild("head");
        this.nose = this.head.getChild("nose");
        this.arms = this.body.getChild("arms");
        this.leg0 = this.body.getChild("leg0");
        this.leg1 = this.body.getChild("leg1");
        this.rightArm = this.body.getChild("rightArm");
        this.rightItem = this.rightArm.getChild("rightItem");
        this.leftArm = this.body.getChild("leftArm");

        this.castingAnimation = EnchanterAnimations.CASTING.bake(root);
        this.generalAnimation = EnchanterAnimations.GENERAL.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body",
            CubeListBuilder.create()
                .texOffs(16, 20).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(0, 38).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 18.0F, 6.0F, new CubeDeformation(0.5F)),
            PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        PartDefinition book = partdefinition.addOrReplaceChild("book",
            CubeListBuilder.create(),
            PartPose.offset(2.0F, 3.0F, -2.0F)
        );

        book.addOrReplaceChild("right",
            CubeListBuilder.create()
                .texOffs(16, 112).addBox(-5.0F, 0.0F, -5.0F, 7.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(45, 113).addBox(-4.0F, 0.0F, -4.0F, 5.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        book.addOrReplaceChild("left",
            CubeListBuilder.create()
                .texOffs(0, 112).addBox(-3.0F, -23.0F, -7.0F, 7.0F, 9.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(33, 113).addBox(-2.0F, -23.0F, -6.0F, 5.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)),
            PartPose.offset(-2.0F, 23.0F, 4.0F)
        );

        PartDefinition cape = body.addOrReplaceChild("cape",
            CubeListBuilder.create()
                .texOffs(1, 66).addBox(-8.0F, 0.0F, 7.0F, 12.0F, 20.0F, 1.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(2.0F, 1.0F, -4.0F, 0.1309F, 0.0F, 0.0F)
        );

        PartDefinition head = body.addOrReplaceChild("head",
            CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(32, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.5F))
                .texOffs(0, 91).addBox(-5.0F, -15.0F, -5.0F, 10.0F, 9.0F, 10.0F, new CubeDeformation(0.5F)),
            PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        PartDefinition nose = head.addOrReplaceChild("nose",
            CubeListBuilder.create()
                .texOffs(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, -2.0F, 0.0F)
        );

        PartDefinition arms = body.addOrReplaceChild("arms",
            CubeListBuilder.create()
                .texOffs(44, 22).addBox(-8.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(44, 22).addBox(4.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(40, 38).addBox(-4.0F, 2.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, 2.0F, 0.0F)
        );

        PartDefinition leg0 = body.addOrReplaceChild("leg0",
            CubeListBuilder.create()
                .texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(-2.0F, 12.0F, 0.0F)
        );

        PartDefinition leg1 = body.addOrReplaceChild("leg1",
            CubeListBuilder.create()
                .texOffs(0, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false),
            PartPose.offset(2.0F, 12.0F, 0.0F)
        );

        PartDefinition rightArm = body.addOrReplaceChild("rightArm",
            CubeListBuilder.create()
                .texOffs(40, 46).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(40, 68).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.8F)),
            PartPose.offset(-5.0F, 2.0F, 0.0F)
        );

        PartDefinition rightItem = rightArm.addOrReplaceChild("rightItem",
            CubeListBuilder.create(),
            PartPose.offset(-0.5F, 6.0F, 0.5F)
        );

        PartDefinition leftArm = body.addOrReplaceChild("leftArm",
            CubeListBuilder.create()
                .texOffs(40, 46).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(38, 67).mirror().addBox(-2.0F, -2.0F, -2.0F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.8F)).mirror(false),
            PartPose.offset(5.0F, 2.0F, 0.0F)
        );

        return LayerDefinition.create(meshdefinition, 64, 128);
    }

    @Override
    public void setupAnim(EnchanterRenderState state) {
        super.setupAnim(state);
        this.resetPose();

        this.leg0.xRot = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.4F * state.walkAnimationSpeed * 0.5F;
        this.leg1.xRot = Mth.cos(state.walkAnimationPos * 0.6662F + (float) Math.PI) * 1.4F * state.walkAnimationSpeed * 0.5F;
        this.leg0.yRot = 0.0F;
        this.leg1.yRot = 0.0F;

        this.head.yRot = state.yRot * ((float) Math.PI / 180.0F);
        this.head.xRot = state.xRot * ((float) Math.PI / 180.0F);

        this.cape.xRot = 0.1309F + Mth.sin(state.walkAnimationPos * 0.6662F) * 0.1F * state.walkAnimationSpeed;

        if (state.isCasting) {
            this.castingAnimation.apply(state.castingAnimationState, state.ageInTicks);
        } else {
            this.generalAnimation.apply(state.generalAnimationState, state.ageInTicks);
        }
    }
}
