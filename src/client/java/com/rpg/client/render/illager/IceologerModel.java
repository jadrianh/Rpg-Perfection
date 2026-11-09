package com.rpg.client.render.illager;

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
public class IceologerModel extends EntityModel<IceologerRenderState> {

    public final ModelPart head;
    public final ModelPart nose;
    public final ModelPart headwear;
    public final ModelPart body;
    public final ModelPart arms;
    public final ModelPart left_arm;
    public final ModelPart right_arm;
    public final ModelPart left_leg;
    public final ModelPart right_leg;

    public IceologerModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.nose = root.getChild("nose");
        this.headwear = root.getChild("headwear");
        this.body = root.getChild("body");
        this.arms = root.getChild("arms");
        this.left_arm = root.getChild("left_arm");
        this.right_arm = root.getChild("right_arm");
        this.left_leg = root.getChild("left_leg");
        this.right_leg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("head",
            CubeListBuilder.create()
                .texOffs(28, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        partdefinition.addOrReplaceChild("nose",
            CubeListBuilder.create()
                .texOffs(56, 36).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, -2.0F, 0.0F)
        );

        partdefinition.addOrReplaceChild("headwear",
            CubeListBuilder.create()
                .texOffs(0, 26).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 11.0F, 8.0F, new CubeDeformation(0.45F)),
            PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        partdefinition.addOrReplaceChild("body",
            CubeListBuilder.create()
                .texOffs(32, 18).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 20.0F, 6.0F, new CubeDeformation(0.5F)),
            PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        PartDefinition arms = partdefinition.addOrReplaceChild("arms",
            CubeListBuilder.create()
                .texOffs(32, 36).addBox(-4.0F, 2.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(60, 0).addBox(-8.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, 2.95F, -1.05F, -0.7505F, 0.0F, 0.0F)
        );

        arms.addOrReplaceChild("mirrored",
            CubeListBuilder.create()
                .texOffs(60, 12).addBox(4.0F, -23.05F, -3.05F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, 21.05F, 1.05F)
        );

        partdefinition.addOrReplaceChild("left_arm",
            CubeListBuilder.create()
                .texOffs(32, 44).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(5.0F, 2.0F, 0.0F)
        );

        partdefinition.addOrReplaceChild("right_arm",
            CubeListBuilder.create()
                .texOffs(0, 45).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(-5.0F, 2.0F, 0.0F)
        );

        partdefinition.addOrReplaceChild("left_leg",
            CubeListBuilder.create()
                .texOffs(16, 45).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(2.0F, 12.0F, 0.0F)
        );

        partdefinition.addOrReplaceChild("right_leg",
            CubeListBuilder.create()
                .texOffs(48, 44).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(-2.0F, 12.0F, 0.0F)
        );

        return LayerDefinition.create(meshdefinition, 80, 80);
    }

    @Override
    public void setupAnim(IceologerRenderState state) {
        super.setupAnim(state);
        this.resetPose();

        this.head.yRot = state.yRot * ((float) Math.PI / 180.0F);
        this.head.xRot = state.xRot * ((float) Math.PI / 180.0F);
        this.headwear.yRot = this.head.yRot;
        this.headwear.xRot = this.head.xRot;
        this.nose.yRot = this.head.yRot;
        this.nose.xRot = this.head.xRot;

        this.right_leg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.4F * state.walkAnimationSpeed * 0.5F;
        this.left_leg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F + (float) Math.PI) * 1.4F * state.walkAnimationSpeed * 0.5F;
        this.right_leg.yRot = 0.0F;
        this.left_leg.yRot = 0.0F;

        if (state.isCastingSpell) {
            // Brazos alzados en invocación de magia helada
            this.arms.visible = false;
            this.left_arm.visible = true;
            this.right_arm.visible = true;

            this.right_arm.xRot = Mth.cos(state.ageInTicks * 0.4F) * 0.15F - 2.35F;
            this.right_arm.zRot = 0.25F;
            this.left_arm.xRot = Mth.cos(state.ageInTicks * 0.4F) * 0.15F - 2.35F;
            this.left_arm.zRot = -0.25F;
        } else {
            // Brazos cruzados estándar
            this.arms.visible = true;
            this.left_arm.visible = false;
            this.right_arm.visible = false;
        }
    }
}
