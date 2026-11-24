package com.rpg.client.render.caves.desert;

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
public class DesertCreeperModel extends EntityModel<CreeperRenderState> {

    public final ModelPart root;
    public final ModelPart leg4;
    public final ModelPart leg3;
    public final ModelPart leg2;
    public final ModelPart leg1;
    public final ModelPart body;

    public DesertCreeperModel(ModelPart root) {
        super(root);
        this.root = root;
        this.leg4 = root.getChild("leg4");
        this.leg3 = root.getChild("leg3");
        this.leg2 = root.getChild("leg2");
        this.leg1 = root.getChild("leg1");
        this.body = root.getChild("body");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("leg4",
            CubeListBuilder.create()
                .texOffs(36, 20).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 7.0F, 4.0F),
            PartPose.offset(3.0F, 18.0F, -4.0F)
        );

        root.addOrReplaceChild("leg3",
            CubeListBuilder.create()
                .texOffs(36, 31).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 7.0F, 4.0F),
            PartPose.offset(-3.0F, 18.0F, -4.0F)
        );

        root.addOrReplaceChild("leg2",
            CubeListBuilder.create()
                .texOffs(32, 42).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 7.0F, 4.0F),
            PartPose.offset(3.0F, 18.0F, 4.0F)
        );

        root.addOrReplaceChild("leg1",
            CubeListBuilder.create()
                .texOffs(0, 44).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 7.0F, 4.0F),
            PartPose.offset(-3.0F, 18.0F, 4.0F)
        );

        root.addOrReplaceChild("body",
            CubeListBuilder.create()
                .texOffs(16, 44).addBox(-1.0F, -24.0F, -2.0F, 4.0F, 4.0F, 4.0F)
                .texOffs(32, 12).addBox(-2.0F, -24.0F, -2.0F, 6.0F, 4.0F, 4.0F)
                .texOffs(32, 2).addBox(-1.0F, -23.0F, -3.0F, 4.0F, 3.0F, 6.0F)
                .texOffs(0, 0).addBox(-4.0F, -20.0F, -4.0F, 8.0F, 22.0F, 8.0F)
                .texOffs(0, 30).addBox(-9.0F, -22.0F, 0.0F, 18.0F, 14.0F, 0.0F),
            PartPose.offset(0.0F, 18.0F, 0.0F)
        );

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(CreeperRenderState state) {
        super.setupAnim(state);
        this.body.yRot = state.yRot * 0.017453292F * 0.2F;
        this.body.xRot = state.xRot * 0.017453292F * 0.1F;

        float walkSpeed = state.walkAnimationSpeed;
        float walkPos = state.walkAnimationPos;

        this.leg1.xRot = Mth.cos(walkPos * 0.6662F) * 1.4F * walkSpeed;
        this.leg2.xRot = Mth.cos(walkPos * 0.6662F + (float) Math.PI) * 1.4F * walkSpeed;
        this.leg3.xRot = Mth.cos(walkPos * 0.6662F + (float) Math.PI) * 1.4F * walkSpeed;
        this.leg4.xRot = Mth.cos(walkPos * 0.6662F) * 1.4F * walkSpeed;
    }
}
