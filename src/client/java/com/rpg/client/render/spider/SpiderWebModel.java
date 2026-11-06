package com.rpg.client.render.spider;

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

@Environment(EnvType.CLIENT)
public class SpiderWebModel extends EntityModel<SpiderWebRenderState> {
    private final ModelPart web;
    private final KeyframeAnimation webDieAnimation;

    public SpiderWebModel(ModelPart root) {
        super(root);
        this.web = root.getChild("web");
        this.webDieAnimation = SpiderWebAnimations.WEB_DIE.bake(root);
    }

    public static LayerDefinition getTexturedModelData() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition web = root.addOrReplaceChild(
            "web",
            CubeListBuilder.create(),
            PartPose.offsetAndRotation(-0.163F, 33.3647F, -0.0993F, 0.0F, 0.0F, 0.0F)
        );

        web.addOrReplaceChild(
            "cube_r1",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-31.0F, -31.85F, 1.0F, 32.0F, 32.0F, 32.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(-0.837F, 27.6353F, -0.9007F, 0.6507F, -0.1978F, 0.6245F)
        );

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(SpiderWebRenderState state) {
        super.setupAnim(state);
        this.webDieAnimation.apply(state.webDieAnimationState, state.ageInTicks);
    }

    public ModelPart getWeb() {
        return this.web;
    }
}
