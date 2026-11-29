package com.rpg.client.render.goblin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Modelo vanilla reconstruido desde los .java originales exportados por Blockbench.
 * Las animaciones son los keyframes reales de los .bbmodel, horneadas con la API vanilla.
 */
@Environment(EnvType.CLIENT)
public class GoblinModel extends EntityModel<GoblinRenderState> {

    public enum Variant {
        GOBLIN, SPEAR_GOBLIN, RANGER, BOMBER
    }

    public final ModelPart body;
    public final ModelPart head;
    public final ModelPart leftArm;
    public final ModelPart rightArm;
    public final ModelPart leftLeg;
    public final ModelPart rightLeg;

    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation attackAnimation;
    private final KeyframeAnimation bomberThrowAnimation;
    private final KeyframeAnimation throwSpearAnimation;

    public GoblinModel(ModelPart root, Variant variant) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.walkAnimation = (switch (variant) {
            case GOBLIN -> GoblinAnimations.GOBLIN_WALK;
            case SPEAR_GOBLIN -> GoblinAnimations.SPEAR_WALK;
            case RANGER -> GoblinAnimations.RANGER_WALK;
            case BOMBER -> GoblinAnimations.BOMBER_WALK;
        }).bake(root);
        this.attackAnimation = variant == Variant.GOBLIN
            ? GoblinAnimations.GOBLIN_ATTACK.bake(root)
            : null;
        this.bomberThrowAnimation = variant == Variant.BOMBER
            ? GoblinAnimations.BOMBER_THROW.bake(root)
            : null;
        this.throwSpearAnimation = variant == Variant.SPEAR_GOBLIN
            ? GoblinAnimations.SPEAR_THROW.bake(root)
            : null;
        this.variant = variant;
    }

    private final Variant variant;

    /** Cubos, UVs, pivotes y rotaciones de orejas tomados de los .java originales. */
    public static LayerDefinition createBodyLayer(Variant variant) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        boolean bomber = variant == Variant.BOMBER;

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(bodyU(variant), bodyV(variant))
            .addBox(-2.0F, bodyY(variant), -1.0F, 4.0F, bodyHeight(variant), 2.0F),
            PartPose.offset(-1.0F, bodyPivotY(variant), 0.0F));

        if (bomber) {
            root.addOrReplaceChild("tnt", CubeListBuilder.create()
                .texOffs(0, 13)
                .addBox(-4.0F, -11.0F, 1.0F, 6.0F, 6.0F, 6.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        }

        PartDefinition head = root.addOrReplaceChild("head", headCubes(variant),
            PartPose.offset(-1.0F, headPivotY(variant), 0.0F));
        head.addOrReplaceChild("cube_r1", CubeListBuilder.create()
            .texOffs(earU1(variant), earV1(variant))
            .addBox(-4.8263F, -4.0F, 4.0152F, 4.0F, 4.0F, 0.0F),
            PartPose.offsetAndRotation(-3.0F, earY(variant), -4.0F, 0.0F, 0.1745F, 0.0F));
        head.addOrReplaceChild("cube_r2", CubeListBuilder.create()
            .texOffs(earU2(variant), earV2(variant))
            .addBox(-5.0F, -4.0F, 5.0F, 4.0F, 4.0F, 0.0F),
            PartPose.offsetAndRotation(8.75F, earY(variant), -4.0F, 0.0F, -0.1745F, 0.0F));

        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(leftLegU(variant), leftLegV(variant))
            .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
            PartPose.offset(0.0F, 18.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(leftArmU(variant), leftArmV(variant))
            .addBox(-1.0F, leftArmY(variant), -1.0F, 2.0F, leftArmHeight(variant), 2.0F),
            PartPose.offset(2.0F, 14.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(rightLegU(variant), rightLegV(variant))
            .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
            PartPose.offset(-2.0F, 18.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(rightArmU(variant), rightArmV(variant))
            .addBox(-1.0F, rightArmY(variant), -1.0F, 2.0F, rightArmHeight(variant), 2.0F),
            PartPose.offset(-4.0F, rightArmPivotY(variant), 0.0F));

        return variant == Variant.GOBLIN
            ? LayerDefinition.create(mesh, 32, 32)
            : LayerDefinition.create(mesh, 48, 48);
    }

    private static CubeListBuilder headCubes(Variant variant) {
        CubeListBuilder builder = CubeListBuilder.create();
        switch (variant) {
            case GOBLIN -> builder
                .texOffs(0, 0).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 5.0F, 6.0F)
                .texOffs(24, 4).addBox(-1.0F, -3.0F, -4.0F, 2.0F, 3.0F, 1.0F);
            case SPEAR_GOBLIN -> builder
                .texOffs(0, 14).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 6.0F, 6.0F)
                .texOffs(28, 8).addBox(-1.0F, -3.0F, -4.0F, 2.0F, 3.0F, 1.0F)
                .texOffs(0, 0).addBox(-3.5F, -6.5F, -3.5F, 7.0F, 7.0F, 7.0F);
            case RANGER -> builder
                .texOffs(0, 13).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 5.0F, 6.0F)
                .texOffs(0, 0).addBox(-3.5F, -5.5F, -3.5F, 7.0F, 6.0F, 7.0F)
                .texOffs(28, 26).addBox(-1.0F, -3.0F, -4.0F, 2.0F, 3.0F, 1.0F);
            case BOMBER -> builder
                .texOffs(24, 13).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 5.0F, 6.0F)
                .texOffs(0, 0).addBox(-3.5F, -5.5F, -3.5F, 7.0F, 6.0F, 7.0F)
                .texOffs(32, 31).addBox(-1.0F, -3.0F, -4.0F, 2.0F, 3.0F, 1.0F);
        }
        return builder;
    }

    private static int bodyU(Variant v) {
        return switch (v) {
            case GOBLIN -> 0;
            case SPEAR_GOBLIN, BOMBER -> 24;
            case RANGER -> 0;
        };
    }

    private static int bodyV(Variant v) {
        return switch (v) {
            case GOBLIN -> 11;
            case SPEAR_GOBLIN -> 14;
            case RANGER, BOMBER -> 24;
        };
    }

    private static float bodyY(Variant v) {
        return v == Variant.SPEAR_GOBLIN ? -3.0F : -5.0F;
    }

    private static float bodyHeight(Variant v) {
        return v == Variant.SPEAR_GOBLIN ? 6.0F : 5.0F;
    }

    private static float bodyPivotY(Variant v) {
        return v == Variant.SPEAR_GOBLIN ? 15.0F : 18.0F;
    }

    private static float headPivotY(Variant v) {
        return v == Variant.SPEAR_GOBLIN ? 12.0F : 13.0F;
    }

    private static float earY(Variant v) {
        return v == Variant.SPEAR_GOBLIN ? -1.0F : 0.0F;
    }

    private static int earU1(Variant v) {
        return switch (v) {
            case GOBLIN -> 16;
            case SPEAR_GOBLIN -> 28;
            case RANGER -> 28;
            case BOMBER -> 24;
        };
    }

    private static int earV1(Variant v) {
        return switch (v) {
            case GOBLIN -> 20;
            case SPEAR_GOBLIN -> 4;
            case RANGER -> 8;
            case BOMBER -> 31;
        };
    }

    private static int earU2(Variant v) {
        return switch (v) {
            case GOBLIN -> 24;
            case SPEAR_GOBLIN, RANGER -> 28;
            case BOMBER -> 28;
        };
    }

    private static int earV2(Variant v) {
        return switch (v) {
            case GOBLIN -> 0;
            case SPEAR_GOBLIN -> 0;
            case RANGER -> 22;
            case BOMBER -> 8;
        };
    }

    private static int leftLegU(Variant v) {
        return switch (v) {
            case GOBLIN -> 8;
            case SPEAR_GOBLIN -> 24;
            case RANGER -> 20;
            case BOMBER -> 16;
        };
    }

    private static int leftLegV(Variant v) {
        return switch (v) {
            case GOBLIN -> 20;
            case SPEAR_GOBLIN -> 22;
            case RANGER -> 24;
            case BOMBER -> 25;
        };
    }

    private static int leftArmU(Variant v) {
        return switch (v) {
            case GOBLIN -> 12;
            case SPEAR_GOBLIN -> 0;
            case RANGER -> 12;
            case BOMBER -> 0;
        };
    }

    private static int leftArmV(Variant v) {
        return switch (v) {
            case GOBLIN -> 11;
            case SPEAR_GOBLIN -> 26;
            case RANGER -> 24;
            case BOMBER -> 25;
        };
    }

    private static float leftArmY(Variant v) {
        return v == Variant.SPEAR_GOBLIN ? -2.0F : -1.0F;
    }

    private static float leftArmHeight(Variant v) {
        return v == Variant.SPEAR_GOBLIN ? 8.0F : 7.0F;
    }

    private static int rightLegU(Variant v) {
        return switch (v) {
            case GOBLIN -> 20;
            case SPEAR_GOBLIN, BOMBER -> 8;
            case RANGER -> 28;
        };
    }

    private static int rightLegV(Variant v) {
        return switch (v) {
            case GOBLIN -> 11;
            case SPEAR_GOBLIN -> 26;
            case RANGER -> 0;
            case BOMBER -> 26;
        };
    }

    private static int rightArmU(Variant v) {
        return switch (v) {
            case GOBLIN -> 0;
            case SPEAR_GOBLIN -> 16;
            case RANGER -> 24;
            case BOMBER -> 8;
        };
    }

    private static int rightArmV(Variant v) {
        return switch (v) {
            case GOBLIN -> 18;
            case SPEAR_GOBLIN -> 26;
            case RANGER -> 13;
            case BOMBER -> 25;
        };
    }

    private static float rightArmY(Variant v) {
        return v == Variant.SPEAR_GOBLIN ? -1.0F : -1.0F;
    }

    private static float rightArmHeight(Variant v) {
        return v == Variant.SPEAR_GOBLIN ? 8.0F : 7.0F;
    }

    private static float rightArmPivotY(Variant v) {
        return v == Variant.SPEAR_GOBLIN ? 13.0F : 14.0F;
    }

    /** Mano derecha para posicionar el arma como malla. */
    public void translateToHand(PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.rightArm.translateAndRotate(poseStack);
    }

    @Override
    public void setupAnim(GoblinRenderState state) {
        super.setupAnim(state);
        this.root.resetPose();

        // El walk original es un clip de 0.8 s; se sincroniza con la velocidad real de marcha.
        float speed = Mth.clamp(state.walkAnimationSpeed, 0.0F, 1.0F);
        if (speed > 0.01F) {
            this.walkAnimation.applyWalk(state.walkAnimationPos, speed, 1.0F, 1.0F);
        }

        if (variant == Variant.RANGER && state.isBowAiming) {
            float headXRot = state.xRot * 0.017453292F;
            float headYRot = state.yRot * 0.017453292F;
            this.head.xRot = headXRot;
            this.head.yRot = headYRot;
            this.rightArm.xRot = -Mth.HALF_PI + headXRot;
            this.leftArm.xRot = -Mth.HALF_PI + headXRot;
            this.rightArm.yRot = -0.1F + headYRot;
            this.leftArm.yRot = 0.5F + headYRot;
        }
        if (this.attackAnimation != null) {
            this.attackAnimation.apply(state.attackAnimationState, state.ageInTicks);
        }
        if (this.bomberThrowAnimation != null) {
            this.bomberThrowAnimation.apply(state.throwAnimationState, state.ageInTicks);
        }
        if (this.throwSpearAnimation != null) {
            this.throwSpearAnimation.apply(state.throwAnimationState, state.ageInTicks);
        }
    }
}
