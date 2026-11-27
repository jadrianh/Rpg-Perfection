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

@Environment(EnvType.CLIENT)
public class IceChunkModel extends EntityModel<IceChunkRenderState> {

    public final ModelPart bone;

    public IceChunkModel(ModelPart root) {
        super(root);
        this.bone = root.getChild("bone");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("bone",
            CubeListBuilder.create()
                .texOffs(0, 48).addBox(-31.0F, -24.0F, -1.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(0, 80).addBox(-31.0F, -16.0F, 15.0F, 32.0F, 16.0F, 16.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(-15.0F, -24.0F, -1.0F, 16.0F, 24.0F, 24.0F, new CubeDeformation(0.0F)),
            PartPose.offset(15.0F, 24.0F, -15.0F)
        );

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(IceChunkRenderState state) {
        super.setupAnim(state);
        this.resetPose();
    }
}
