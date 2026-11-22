package com.rpg.client.render.zombee;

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
public class ZombeeModel extends EntityModel<ZombeeRenderState> {
    public final ModelPart todo;
    public final ModelPart body;
    public final ModelPart head;
    public final ModelPart helmet;
    public final ModelPart left_arm;
    public final ModelPart right_arm;
    public final ModelPart ala;
    public final ModelPart ala2;
    public final ModelPart left_leg;
    public final ModelPart right_leg;

    public ZombeeModel(ModelPart root) {
        super(root);
        this.todo = root.getChild("todo");
        this.body = this.todo.getChild("body");
        this.head = this.body.getChild("head");
        this.helmet = this.head.getChild("helmet");
        this.left_arm = this.body.getChild("left_arm");
        this.right_arm = this.body.getChild("right_arm");
        this.ala = this.body.getChild("ala");
        this.ala2 = this.body.getChild("ala2");
        this.left_leg = this.todo.getChild("left_leg");
        this.right_leg = this.todo.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition todo = partdefinition.addOrReplaceChild("todo", CubeListBuilder.create(), PartPose.offset(0.0F, 18.0F, -3.0F));

        PartDefinition body = todo.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(28, 48).addBox(-4.0F, -12.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
            .texOffs(52, 48).addBox(-4.0F, -10.0F, 2.0F, 8.0F, 7.0F, 5.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, -6.0F, 3.0F)
        );

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(28, 32).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)),
            PartPose.offset(0.0F, -12.0F, 0.0F)
        );

        // Panal en la cabeza como hijo separado para alternar visibilidad cuando se rompe el escudo
        head.addOrReplaceChild("helmet", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-8.0F, -12.75F, -8.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(-2.5F)),
            PartPose.ZERO
        );

        body.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(64, 0).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
            .texOffs(0, 55).addBox(-2.0F, -3.0F, -3.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(-0.5F)),
            PartPose.offset(5.0F, -10.0F, 0.0F)
        );

        body.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(64, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
            .texOffs(0, 55).addBox(-4.0F, -3.0F, -3.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(-0.5F)),
            PartPose.offset(-5.0F, -10.0F, 0.0F)
        );

        PartDefinition ala = body.addOrReplaceChild("ala", CubeListBuilder.create(), PartPose.offset(1.0F, -6.5F, 8.0F));
        ala.addOrReplaceChild("cube_r1", CubeListBuilder.create()
            .texOffs(0, 52).addBox(0.0F, -4.5F, -1.0F, 0.0F, 6.0F, 14.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, -0.7418F, 0.0F, 0.0F)
        );
        ala.addOrReplaceChild("cube_r2", CubeListBuilder.create()
            .texOffs(0, 52).addBox(0.0F, -4.5F, -1.0F, 0.0F, 6.0F, 14.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.5F, 0.0F, 0.0F, 0.3054F, 0.0F, 0.0F)
        );

        PartDefinition ala2 = body.addOrReplaceChild("ala2", CubeListBuilder.create(), PartPose.offset(-1.0F, -6.5F, 8.0F));
        ala2.addOrReplaceChild("cube_r3", CubeListBuilder.create()
            .texOffs(0, 52).addBox(0.0F, -4.5F, -1.0F, 0.0F, 6.0F, 14.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, -0.7418F, 0.0F, 0.0F)
        );
        ala2.addOrReplaceChild("cube_r4", CubeListBuilder.create()
            .texOffs(0, 52).addBox(0.0F, -4.5F, -1.0F, 0.0F, 6.0F, 14.0F, new CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(-0.5F, 0.0F, 0.0F, 0.3054F, 0.0F, 0.0F)
        );

        todo.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(64, 16).addBox(-1.9F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(1.9F, -6.0F, 3.0F)
        );

        todo.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(64, 16).addBox(-2.1F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
            PartPose.offset(-1.9F, -6.0F, 3.0F)
        );

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(ZombeeRenderState state) {
        super.setupAnim(state);
        this.root.resetPose();

        this.helmet.visible = state.hasHiveHelmet;

        // Aleteo rápido de las alas de la abeja
        float wingFlap = Mth.cos(state.ageInTicks * 2.2F) * (float) Math.PI * 0.25F;
        this.ala.zRot = wingFlap;
        this.ala2.zRot = -wingFlap;
        this.ala.xRot = Mth.sin(state.ageInTicks * 2.2F) * 0.12F;
        this.ala2.xRot = this.ala.xRot;

        // Brazos extendidos hacia adelante estilo zombie
        this.right_arm.xRot = -((float) Math.PI / 2.2F) + Mth.sin(state.ageInTicks * 0.1F) * 0.05F;
        this.left_arm.xRot = -((float) Math.PI / 2.2F) - Mth.sin(state.ageInTicks * 0.1F) * 0.05F;
        this.right_arm.yRot = -0.08F;
        this.left_arm.yRot = 0.08F;

        // Piernas colgando suavemente en el aire
        this.left_leg.xRot = 0.25F + Mth.cos(state.ageInTicks * 0.1F) * 0.08F;
        this.right_leg.xRot = 0.25F - Mth.cos(state.ageInTicks * 0.1F) * 0.08F;

        // Rotación de la cabeza
        this.head.xRot = state.xRot * ((float) Math.PI / 180F);
        this.head.yRot = state.yRot * ((float) Math.PI / 180F);
    }
}
