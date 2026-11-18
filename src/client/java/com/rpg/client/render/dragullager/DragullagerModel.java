package com.rpg.client.render.dragullager;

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
public class DragullagerModel extends EntityModel<DragullagerRenderState> {

    public final ModelPart head;
    public final ModelPart nose;
    public final ModelPart body;
    public final ModelPart cape;
    public final ModelPart arms;
    public final ModelPart mirrored;
    public final ModelPart left_arm;
    public final ModelPart right_arm;
    public final ModelPart left_leg;
    public final ModelPart right_leg;

    public DragullagerModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.nose = this.head.getChild("nose");
        this.body = root.getChild("body");
        this.cape = this.body.getChild("cape");
        this.arms = root.getChild("arms");
        this.mirrored = this.arms.getChild("mirrored");
        this.left_arm = root.getChild("left_arm");
        this.right_arm = root.getChild("right_arm");
        this.left_leg = root.getChild("left_leg");
        this.right_leg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition head = partdefinition.addOrReplaceChild("head",
            CubeListBuilder.create()
                .texOffs(28, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(0, 26).addBox(-5.0F, -6.0F, -4.0F, 10.0F, 6.0F, 9.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        head.addOrReplaceChild("nose",
            CubeListBuilder.create()
                .texOffs(28, 18).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, -2.0F, 0.0F)
        );

        PartDefinition body = partdefinition.addOrReplaceChild("body",
            CubeListBuilder.create()
                .texOffs(38, 18).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 20.0F, 6.0F, new CubeDeformation(0.5F)),
            PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        body.addOrReplaceChild("cape",
            CubeListBuilder.create()
                .texOffs(38, 36).addBox(-7.0F, 0.0F, 7.0F, 10.0F, 20.0F, 1.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(2.0F, 1.0F, -4.0F, 0.1309F, 0.0F, 0.0F)
        );

        PartDefinition arms = partdefinition.addOrReplaceChild("arms",
            CubeListBuilder.create()
                .texOffs(0, 41).addBox(-4.0F, 2.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(60, 0).addBox(-8.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, 2.95F, -1.05F, -0.7505F, 0.0F, 0.0F)
        );

        arms.addOrReplaceChild("mirrored",
            CubeListBuilder.create()
                .texOffs(60, 36).addBox(4.0F, -23.05F, -3.05F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, 21.05F, 1.05F)
        );

        partdefinition.addOrReplaceChild("left_arm",
            CubeListBuilder.create()
                .texOffs(0, 49).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(5.0F, 2.0F, 0.0F)
        );

        partdefinition.addOrReplaceChild("right_arm",
            CubeListBuilder.create()
                .texOffs(16, 49).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(-5.0F, 2.0F, 0.0F)
        );

        partdefinition.addOrReplaceChild("left_leg",
            CubeListBuilder.create()
                .texOffs(32, 57).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(2.0F, 12.0F, 0.0F)
        );

        partdefinition.addOrReplaceChild("right_leg",
            CubeListBuilder.create()
                .texOffs(48, 57).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(-2.0F, 12.0F, 0.0F)
        );

        return LayerDefinition.create(meshdefinition, 80, 80);
    }

    @Override
    public void setupAnim(DragullagerRenderState state) {
        super.setupAnim(state);
        this.resetPose();

        this.head.yRot = state.yRot * ((float) Math.PI / 180.0F);
        this.head.xRot = state.xRot * ((float) Math.PI / 180.0F);

        this.right_leg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.4F * state.walkAnimationSpeed * 0.5F;
        this.left_leg.xRot = Mth.cos(state.walkAnimationPos * 0.6662F + (float) Math.PI) * 1.4F * state.walkAnimationSpeed * 0.5F;

        this.cape.xRot = 0.1309F + Mth.sin(state.walkAnimationPos * 0.6662F) * 0.15F * state.walkAnimationSpeed;

        if (state.isAttacking) {
            this.arms.visible = false;
            this.left_arm.visible = true;
            this.right_arm.visible = true;

            this.right_arm.xRot = -2.1F + Mth.cos(state.ageInTicks * 0.3F) * 0.15F;
            this.left_arm.xRot = -2.1F + Mth.cos(state.ageInTicks * 0.3F) * 0.15F;
        } else {
            this.arms.visible = true;
            this.left_arm.visible = false;
            this.right_arm.visible = false;
        }
    }
}
