package com.rpg.client.render.balloon;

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
public class TreasureBalloonModel extends EntityModel<TreasureBalloonRenderState> {

    public final ModelPart treasureBalloon;
    public final ModelPart balloon;
    public final ModelPart rope;
    public final ModelPart box;

    private final KeyframeAnimation idleAnimation;

    public TreasureBalloonModel(ModelPart root) {
        super(root);
        this.treasureBalloon = root.getChild("treasure_balloon");
        this.balloon = this.treasureBalloon.getChild("balloon");
        this.rope = this.treasureBalloon.getChild("rope");
        this.box = this.treasureBalloon.getChild("box");

        this.idleAnimation = TreasureBalloonAnimations.IDLE.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition treasureBalloon = partdefinition.addOrReplaceChild(
            "treasure_balloon",
            CubeListBuilder.create(),
            PartPose.offset(0.0F, -12.0F, 0.0F)
        );

        PartDefinition balloon = treasureBalloon.addOrReplaceChild(
            "balloon",
            CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(-11.0F, -25.0F, -11.0F, 22.0F, 22.0F, 22.0F, new CubeDeformation(0.0F))
                .texOffs(14, 0)
                .addBox(-1.0F, -27.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(66, 22)
                .addBox(-11.0F, -3.0F, -11.0F, 0.0F, 9.0F, 22.0F, new CubeDeformation(0.0F))
                .texOffs(88, 0)
                .addBox(-5.0F, -3.0F, -5.0F, 10.0F, 8.0F, 10.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, 10.0F, 0.0F)
        );

        balloon.addOrReplaceChild(
            "net_back_r1",
            CubeListBuilder.create().texOffs(66, 22).addBox(0.0F, -4.5F, -11.0F, 0.0F, 9.0F, 22.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, 1.5F, 11.0F, 0.0F, 1.5708F, 0.0F)
        );
        balloon.addOrReplaceChild(
            "net_front_r1",
            CubeListBuilder.create().texOffs(66, 22).addBox(0.0F, -4.5F, -11.0F, 0.0F, 9.0F, 22.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, 1.5F, -11.0F, 0.0F, -1.5708F, 0.0F)
        );
        balloon.addOrReplaceChild(
            "net_left_r1",
            CubeListBuilder.create().texOffs(66, 22).addBox(0.0F, -4.5F, -11.0F, 0.0F, 9.0F, 22.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(11.0F, 1.5F, 0.0F, 0.0F, 3.1416F, 0.0F)
        );

        PartDefinition rope = treasureBalloon.addOrReplaceChild(
            "rope",
            CubeListBuilder.create(),
            PartPose.offset(0.0F, 13.0F, 0.0F)
        );

        rope.addOrReplaceChild(
            "rope_b_r1",
            CubeListBuilder.create().texOffs(0, 7).addBox(-1.0F, -11.0F, 0.0F, 2.0F, 14.0F, 0.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(-4.0F, 12.0F, 4.0F, 0.0F, 0.7854F, 0.0F)
        );
        rope.addOrReplaceChild(
            "rope_a_r1",
            CubeListBuilder.create().texOffs(0, 7).addBox(-1.0F, -16.0F, 0.0F, 2.0F, 14.0F, 0.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(-4.0F, 17.0F, 4.0F, 0.0F, -0.7854F, 0.0F)
        );
        rope.addOrReplaceChild(
            "rope_b_r2",
            CubeListBuilder.create().texOffs(0, 7).addBox(-1.0F, -11.0F, 0.0F, 2.0F, 14.0F, 0.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(-4.0F, 12.0F, -4.0F, 0.0F, 0.7854F, 0.0F)
        );
        rope.addOrReplaceChild(
            "rope_a_r2",
            CubeListBuilder.create().texOffs(0, 7).addBox(-1.0F, -16.0F, 0.0F, 2.0F, 14.0F, 0.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(-4.0F, 17.0F, -4.0F, 0.0F, -0.7854F, 0.0F)
        );
        rope.addOrReplaceChild(
            "rope_b_r3",
            CubeListBuilder.create().texOffs(0, 7).addBox(-1.0F, -11.0F, 0.0F, 2.0F, 14.0F, 0.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(4.0F, 12.0F, -4.0F, 0.0F, 0.7854F, 0.0F)
        );
        rope.addOrReplaceChild(
            "rope_a_r3",
            CubeListBuilder.create().texOffs(0, 7).addBox(-1.0F, -16.0F, 0.0F, 2.0F, 14.0F, 0.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(4.0F, 17.0F, -4.0F, 0.0F, -0.7854F, 0.0F)
        );
        rope.addOrReplaceChild(
            "rope_a_r4",
            CubeListBuilder.create().texOffs(0, 7).addBox(-1.0F, -16.0F, 0.0F, 2.0F, 14.0F, 0.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(4.0F, 17.0F, 4.0F, 0.0F, -0.7854F, 0.0F)
        );
        rope.addOrReplaceChild(
            "rope_b_r4",
            CubeListBuilder.create().texOffs(0, 7).addBox(-1.0F, -11.0F, 0.0F, 2.0F, 14.0F, 0.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(4.0F, 12.0F, 4.0F, 0.0F, 0.7854F, 0.0F)
        );

        // Box attached to treasureBalloon so it remains visible when rope is hidden
        treasureBalloon.addOrReplaceChild(
            "box",
            CubeListBuilder.create()
                .texOffs(0, 44)
                .addBox(-7.0F, 1.0F, -7.0F, 14.0F, 14.0F, 14.0F, new CubeDeformation(0.0F))
                .texOffs(0, 72)
                .addBox(-7.0F, 1.0F, -7.0F, 14.0F, 14.0F, 14.0F, new CubeDeformation(0.3F))
                .texOffs(0, 44)
                .addBox(-1.0F, 3.0F, -7.9F, 2.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, 21.0F, 0.0F)
        );

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(TreasureBalloonRenderState state) {
        super.setupAnim(state);
        this.root.resetPose();

        this.balloon.visible = !state.isPopped;
        this.rope.visible = !state.isPopped;
        this.box.visible = true;

        if (!state.isPopped) {
            this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
        }
    }
}
