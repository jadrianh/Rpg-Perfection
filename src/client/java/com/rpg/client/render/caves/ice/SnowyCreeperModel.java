package com.rpg.client.render.caves.ice;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class SnowyCreeperModel extends EntityModel<CreeperRenderState> {

    public final ModelPart root;
    public final ModelPart head;
    public final ModelPart leg4;
    public final ModelPart leg3;
    public final ModelPart leg2;
    public final ModelPart leg1;
    public final ModelPart body;

    public SnowyCreeperModel(ModelPart root) {
        super(root);
        this.root = root;
        this.head = root.getChild("head");
        this.leg4 = root.getChild("leg4");
        this.leg3 = root.getChild("leg3");
        this.leg2 = root.getChild("leg2");
        this.leg1 = root.getChild("leg1");
        this.body = root.getChild("body");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head",
            CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 10.0F, 10.0F)
                .texOffs(42, 31).addBox(5.0F, -9.0F, -2.0F, 4.0F, 3.0F, 3.0F)
                .texOffs(0, 4).addBox(7.0F, -11.0F, -1.5F, 2.0F, 2.0F, 2.0F)
                .texOffs(18, 39).addBox(6.0F, -11.0F, -1.5F, 1.0F, 1.0F, 2.0F)
                .texOffs(38, 31).addBox(-7.0F, -11.0F, -1.5F, 1.0F, 1.0F, 2.0F)
                .texOffs(40, 10).addBox(-9.0F, -9.0F, -2.0F, 4.0F, 3.0F, 3.0F)
                .texOffs(0, 0).addBox(-9.0F, -11.0F, -1.5F, 2.0F, 2.0F, 2.0F),
            PartPose.offset(0.0F, 9.0F, 0.0F)
        );

        head.addOrReplaceChild("head_r1",
            CubeListBuilder.create()
                .texOffs(28, 20).addBox(-12.0F, -30.0F, 2.0F, 18.0F, 11.0F, 0.0F),
            PartPose.offsetAndRotation(0.75F, 18.0F, -3.5F, 0.0F, 0.7854F, 0.0F)
        );

        head.addOrReplaceChild("head_r2",
            CubeListBuilder.create()
                .texOffs(28, 20).addBox(-7.0F, -30.0F, -2.0F, 18.0F, 11.0F, 0.0F),
            PartPose.offsetAndRotation(-3.0F, 18.0F, -0.25F, 0.0F, -0.7854F, 0.0F)
        );

        root.addOrReplaceChild("leg4",
            CubeListBuilder.create()
                .texOffs(24, 31).addBox(-2.0F, 0.0F, -2.0F, 5.0F, 8.0F, 4.0F),
            PartPose.offset(2.0F, 16.0F, -4.0F)
        );

        root.addOrReplaceChild("leg3",
            CubeListBuilder.create()
                .texOffs(0, 34).addBox(-3.0F, 0.0F, -2.0F, 5.0F, 8.0F, 4.0F),
            PartPose.offset(-2.0F, 16.0F, -4.0F)
        );

        root.addOrReplaceChild("leg2",
            CubeListBuilder.create()
                .texOffs(38, 39).addBox(-2.0F, 0.0F, -2.0F, 5.0F, 8.0F, 4.0F),
            PartPose.offset(2.0F, 16.0F, 4.0F)
        );

        root.addOrReplaceChild("leg1",
            CubeListBuilder.create()
                .texOffs(14, 43).addBox(-3.0F, 0.0F, -2.0F, 5.0F, 8.0F, 4.0F),
            PartPose.offset(-2.0F, 16.0F, 4.0F)
        );

        root.addOrReplaceChild("body",
            CubeListBuilder.create()
                .texOffs(0, 20).addBox(-4.0F, -9.0F, -3.0F, 8.0F, 8.0F, 6.0F),
            PartPose.offset(0.0F, 18.0F, 0.0F)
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

        this.leg1.xRot = Mth.cos(walkPos * 0.6662F) * 1.4F * walkSpeed;
        this.leg2.xRot = Mth.cos(walkPos * 0.6662F + (float) Math.PI) * 1.4F * walkSpeed;
        this.leg3.xRot = Mth.cos(walkPos * 0.6662F + (float) Math.PI) * 1.4F * walkSpeed;
        this.leg4.xRot = Mth.cos(walkPos * 0.6662F) * 1.4F * walkSpeed;
    }
}
