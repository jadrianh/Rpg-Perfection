package com.rpg.client.render.goblin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationChannel.Interpolations;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/** Blockbench exports adapted to the vanilla 26.3 model animation API. */
@Environment(EnvType.CLIENT)
public final class GoblinAnimations {

    private GoblinAnimations() {
    }

    public static final AnimationDefinition GOBLIN_WALK = createGoblinWalk();
    public static final AnimationDefinition GOBLIN_ATTACK = createGoblinAttack();
    public static final AnimationDefinition RANGER_WALK = createRangerWalk();
    public static final AnimationDefinition SPEAR_WALK = createSpearWalk();
    public static final AnimationDefinition BOMBER_WALK = createBomberWalk();
    public static final AnimationDefinition BOMBER_THROW = createBomberThrow();
    public static final AnimationDefinition SPEAR_THROW = createSpearThrow();

    private static AnimationDefinition createGoblinWalk() {
        return AnimationDefinition.Builder.withLength(0.8F).looping()
            .addAnimation("left_leg", createGoblinWalkChannel0())
            .addAnimation("left_arm", createGoblinWalkChannel1())
            .addAnimation("right_leg", createGoblinWalkChannel2())
            .addAnimation("right_arm", createGoblinWalkChannel3())
            .build();
    }

    private static AnimationChannel createGoblinWalkChannel0() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(-24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(-35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(-24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createGoblinWalkChannel1() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(21.21F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(30.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(21.21F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(-21.21F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(-21.21F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createGoblinWalkChannel2() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(-24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(-35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(-24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createGoblinWalkChannel3() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(-21.21F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(-21.21F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(21.21F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(21.21F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationDefinition createGoblinAttack() {
        return AnimationDefinition.Builder.withLength(0.5F)
            .addAnimation("head", createGoblinAttackChannel0())
            .addAnimation("head", createGoblinAttackChannel1())
            .addAnimation("left_arm", createGoblinAttackChannel2())
            .addAnimation("left_arm", createGoblinAttackChannel3())
            .addAnimation("right_arm", createGoblinAttackChannel4())
            .addAnimation("right_arm", createGoblinAttackChannel5())
            .build();
    }

    private static AnimationChannel createGoblinAttackChannel0() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.125F, KeyframeAnimations.degreeVec(-2.0F, 6.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(4.0F, -0.5F, 0.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(11.0F, -5.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.375F, KeyframeAnimations.degreeVec(5.0F, -2.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createGoblinAttackChannel1() {
        return new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.125F, KeyframeAnimations.posVec(0.018F, -0.003F, 0.174F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.2F, KeyframeAnimations.posVec(0.003F, -0.012F, -0.349F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.posVec(0.053F, -0.037F, -0.607F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.375F, KeyframeAnimations.posVec(0.009F, -0.007F, -0.262F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createGoblinAttackChannel2() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.125F, KeyframeAnimations.degreeVec(-2.0F, 6.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(4.0F, -0.5F, 0.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(7.0F, -5.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.375F, KeyframeAnimations.degreeVec(3.0F, -2.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createGoblinAttackChannel3() {
        return new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.125F, KeyframeAnimations.posVec(-0.002F, -0.002F, -0.175F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.2F, KeyframeAnimations.posVec(0.002F, -0.01F, -0.253F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.posVec(0.031F, -0.03F, -0.224F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.375F, KeyframeAnimations.posVec(0.005F, -0.005F, -0.105F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createGoblinAttackChannel4() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.125F, KeyframeAnimations.degreeVec(-120.448F, 11.327F, -14.415F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(-61.966F, -2.004F, -7.124F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(-30.147F, -9.657F, -10.766F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.375F, KeyframeAnimations.degreeVec(-11.859F, -4.781F, -4.161F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createGoblinAttackChannel5() {
        return new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.125F, KeyframeAnimations.posVec(0.031F, -0.002F, 0.452F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.2F, KeyframeAnimations.posVec(0.003F, -0.01F, -0.305F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.posVec(0.054F, -0.03F, -0.747F), AnimationChannel.Interpolations.LINEAR),
            new Keyframe(0.375F, KeyframeAnimations.posVec(0.009F, -0.005F, -0.314F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationDefinition createRangerWalk() {
        return AnimationDefinition.Builder.withLength(0.8F).looping()
            .addAnimation("left_leg", createRangerWalkChannel0())
            .addAnimation("left_arm", createRangerWalkChannel1())
            .addAnimation("right_leg", createRangerWalkChannel2())
            .addAnimation("right_arm", createRangerWalkChannel3())
            .build();
    }

    private static AnimationChannel createRangerWalkChannel0() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(-24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(-35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(-24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createRangerWalkChannel1() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(21.21F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(30.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(21.21F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(-21.21F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(-21.21F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createRangerWalkChannel2() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(-24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(-35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(-24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createRangerWalkChannel3() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(-21.21F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(-21.21F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(21.21F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(21.21F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationDefinition createSpearWalk() {
        return AnimationDefinition.Builder.withLength(0.8F).looping()
            .addAnimation("left_leg", createSpearWalkChannel0())
            .addAnimation("left_arm", createSpearWalkChannel1())
            .addAnimation("right_leg", createSpearWalkChannel2())
            .addAnimation("right_arm", createSpearWalkChannel3())
            .build();
    }

    private static AnimationChannel createSpearWalkChannel0() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(-24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(-35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(-24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createSpearWalkChannel1() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(21.21F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(30.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(21.21F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(-21.21F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(-21.21F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createSpearWalkChannel2() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(-24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(-35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(-24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createSpearWalkChannel3() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(-21.21F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(-21.21F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(21.21F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(21.21F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationDefinition createBomberWalk() {
        return AnimationDefinition.Builder.withLength(0.8F).looping()
            .addAnimation("left_leg", createBomberWalkChannel0())
            .addAnimation("left_arm", createBomberWalkChannel1())
            .addAnimation("right_leg", createBomberWalkChannel2())
            .addAnimation("right_arm", createBomberWalkChannel3())
            .build();
    }

    private static AnimationChannel createBomberWalkChannel0() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(-24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(-35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(-24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createBomberWalkChannel1() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(21.21F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(30.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(21.21F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(-21.21F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(-21.21F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createBomberWalkChannel2() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(-24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(-35.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(-24.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createBomberWalkChannel3() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(-21.21F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(-21.21F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(21.21F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(21.21F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationDefinition createBomberThrow() {
        return AnimationDefinition.Builder.withLength(1.6F)
            .addAnimation("body", createBomberThrowChannel0())
            .addAnimation("body", createBomberThrowChannel1())
            .addAnimation("head", createBomberThrowChannel2())
            .addAnimation("head", createBomberThrowChannel3())
            .addAnimation("left_leg", createBomberThrowChannel4())
            .addAnimation("left_arm", createBomberThrowChannel5())
            .addAnimation("left_arm", createBomberThrowChannel6())
            .addAnimation("right_leg", createBomberThrowChannel7())
            .addAnimation("right_arm", createBomberThrowChannel8())
            .addAnimation("right_arm", createBomberThrowChannel9())
            .addAnimation("tnt", createBomberThrowChannel10())
            .addAnimation("tnt", createBomberThrowChannel11())
            .build();
    }

    private static AnimationChannel createBomberThrowChannel0() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.025F, KeyframeAnimations.degreeVec(0.118F, 0.118F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.05F, KeyframeAnimations.degreeVec(0.444F, 0.444F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.075F, KeyframeAnimations.degreeVec(0.937F, 0.937F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(1.556F, 1.556F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F, KeyframeAnimations.degreeVec(2.257F, 2.257F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(3.0F, 3.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.degreeVec(3.743F, 3.743F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(4.444F, 4.444F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.225F, KeyframeAnimations.degreeVec(5.062F, 5.062F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(5.556F, 5.556F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.275F, KeyframeAnimations.degreeVec(5.882F, 5.882F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(6.0F, 6.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.325F, KeyframeAnimations.degreeVec(6.222F, 6.296F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(6.778F, 7.037F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F, KeyframeAnimations.degreeVec(7.5F, 8.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(8.222F, 8.963F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.425F, KeyframeAnimations.degreeVec(8.778F, 9.704F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.475F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.55F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.575F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.65F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.675F, KeyframeAnimations.degreeVec(8.219F, 10.312F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(6.5F, 11.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.725F, KeyframeAnimations.degreeVec(4.781F, 11.687F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(4.0F, 12.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.775F, KeyframeAnimations.degreeVec(3.784F, 12.275F, -0.059F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(3.185F, 13.037F, -0.222F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.825F, KeyframeAnimations.degreeVec(2.281F, 14.187F, -0.469F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.85F, KeyframeAnimations.degreeVec(1.148F, 15.63F, -0.778F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F, KeyframeAnimations.degreeVec(-0.138F, 17.266F, -1.128F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.degreeVec(-1.5F, 19.0F, -1.5F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.925F, KeyframeAnimations.degreeVec(-2.862F, 20.734F, -1.872F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95F, KeyframeAnimations.degreeVec(-4.148F, 22.37F, -2.222F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.975F, KeyframeAnimations.degreeVec(-5.281F, 23.812F, -2.531F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.0F, KeyframeAnimations.degreeVec(-6.185F, 24.963F, -2.778F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.025F, KeyframeAnimations.degreeVec(-6.784F, 25.725F, -2.941F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.05F, KeyframeAnimations.degreeVec(-7.0F, 26.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.075F, KeyframeAnimations.degreeVec(-6.184F, 23.938F, -2.742F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.1F, KeyframeAnimations.degreeVec(-4.031F, 18.5F, -2.062F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.125F, KeyframeAnimations.degreeVec(-0.988F, 10.813F, -1.102F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.15F, KeyframeAnimations.degreeVec(2.5F, 2.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.175F, KeyframeAnimations.degreeVec(5.988F, -6.813F, 1.102F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.2F, KeyframeAnimations.degreeVec(9.031F, -14.5F, 2.062F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.225F, KeyframeAnimations.degreeVec(11.184F, -19.938F, 2.742F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.25F, KeyframeAnimations.degreeVec(12.0F, -22.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.275F, KeyframeAnimations.degreeVec(11.481F, -21.111F, 2.956F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.3F, KeyframeAnimations.degreeVec(10.185F, -18.889F, 2.834F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.325F, KeyframeAnimations.degreeVec(8.5F, -16.0F, 2.646F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.degreeVec(6.815F, -13.111F, 2.405F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.375F, KeyframeAnimations.degreeVec(5.519F, -10.889F, 2.125F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.degreeVec(5.0F, -10.0F, 1.819F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.425F, KeyframeAnimations.degreeVec(4.785F, -9.57F, 1.5F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.45F, KeyframeAnimations.degreeVec(4.219F, -8.438F, 1.181F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.475F, KeyframeAnimations.degreeVec(3.418F, -6.836F, 0.875F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.degreeVec(2.5F, -5.0F, 0.595F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.525F, KeyframeAnimations.degreeVec(1.582F, -3.164F, 0.354F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.55F, KeyframeAnimations.degreeVec(0.781F, -1.563F, 0.166F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.575F, KeyframeAnimations.degreeVec(0.215F, -0.43F, 0.044F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createBomberThrowChannel1() {
        return new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.025F, KeyframeAnimations.posVec(0.0F, -0.008F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.05F, KeyframeAnimations.posVec(0.0F, -0.03F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.075F, KeyframeAnimations.posVec(0.0F, -0.062F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.posVec(0.0F, -0.104F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F, KeyframeAnimations.posVec(0.0F, -0.15F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.posVec(0.0F, -0.2F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.posVec(0.0F, -0.25F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.posVec(0.0F, -0.296F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.225F, KeyframeAnimations.posVec(0.0F, -0.337F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, -0.37F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.275F, KeyframeAnimations.posVec(0.0F, -0.392F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.325F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.425F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.475F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.55F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.575F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.65F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.675F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.725F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F, KeyframeAnimations.posVec(0.0F, -0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.775F, KeyframeAnimations.posVec(0.0F, -0.388F, 0.016F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.posVec(0.0F, -0.356F, 0.059F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.825F, KeyframeAnimations.posVec(0.0F, -0.306F, 0.125F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.85F, KeyframeAnimations.posVec(0.0F, -0.244F, 0.207F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F, KeyframeAnimations.posVec(0.0F, -0.174F, 0.301F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.posVec(0.0F, -0.1F, 0.4F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.925F, KeyframeAnimations.posVec(0.0F, -0.026F, 0.499F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95F, KeyframeAnimations.posVec(0.0F, 0.044F, 0.593F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.975F, KeyframeAnimations.posVec(0.0F, 0.106F, 0.675F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.156F, 0.741F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.025F, KeyframeAnimations.posVec(0.0F, 0.188F, 0.784F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.05F, KeyframeAnimations.posVec(0.0F, 0.2F, 0.8F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.075F, KeyframeAnimations.posVec(0.0F, 0.166F, 0.705F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.1F, KeyframeAnimations.posVec(0.0F, 0.075F, 0.456F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.125F, KeyframeAnimations.posVec(0.0F, -0.053F, 0.104F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.15F, KeyframeAnimations.posVec(0.0F, -0.2F, -0.3F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.175F, KeyframeAnimations.posVec(0.0F, -0.347F, -0.704F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.2F, KeyframeAnimations.posVec(0.0F, -0.475F, -1.056F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.225F, KeyframeAnimations.posVec(0.0F, -0.566F, -1.305F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, -0.6F, -1.4F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.275F, KeyframeAnimations.posVec(0.0F, -0.591F, -1.341F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.3F, KeyframeAnimations.posVec(0.0F, -0.567F, -1.193F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.325F, KeyframeAnimations.posVec(0.0F, -0.529F, -1.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.posVec(0.0F, -0.481F, -0.807F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.375F, KeyframeAnimations.posVec(0.0F, -0.425F, -0.659F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.posVec(0.0F, -0.364F, -0.6F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.425F, KeyframeAnimations.posVec(0.0F, -0.3F, -0.574F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.45F, KeyframeAnimations.posVec(0.0F, -0.236F, -0.506F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.475F, KeyframeAnimations.posVec(0.0F, -0.175F, -0.41F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, -0.119F, -0.3F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.525F, KeyframeAnimations.posVec(0.0F, -0.071F, -0.19F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.55F, KeyframeAnimations.posVec(0.0F, -0.033F, -0.094F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.575F, KeyframeAnimations.posVec(0.0F, -0.009F, -0.026F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.6F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createBomberThrowChannel2() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.025F, KeyframeAnimations.degreeVec(0.433F, 0.059F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.05F, KeyframeAnimations.degreeVec(1.63F, 0.222F, -0.002F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.075F, KeyframeAnimations.degreeVec(3.437F, 0.469F, -0.008F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(5.703F, 0.778F, -0.021F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F, KeyframeAnimations.degreeVec(8.274F, 1.129F, -0.044F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(10.997F, 1.502F, -0.079F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.degreeVec(13.719F, 1.876F, -0.122F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(16.286F, 2.229F, -0.172F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.225F, KeyframeAnimations.degreeVec(18.548F, 2.541F, -0.224F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(20.351F, 2.791F, -0.269F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.275F, KeyframeAnimations.degreeVec(21.544F, 2.956F, -0.302F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(21.975F, 3.016F, -0.314F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.325F, KeyframeAnimations.degreeVec(22.194F, 3.167F, -0.342F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(22.739F, 3.543F, -0.416F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F, KeyframeAnimations.degreeVec(23.445F, 4.034F, -0.523F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(24.147F, 4.527F, -0.642F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.425F, KeyframeAnimations.degreeVec(24.683F, 4.908F, -0.742F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.degreeVec(24.897F, 5.061F, -0.784F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.475F, KeyframeAnimations.degreeVec(24.897F, 5.061F, -0.784F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(24.897F, 5.061F, -0.784F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(24.897F, 5.061F, -0.784F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.55F, KeyframeAnimations.degreeVec(24.897F, 5.061F, -0.784F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.575F, KeyframeAnimations.degreeVec(24.897F, 5.061F, -0.784F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(24.897F, 5.061F, -0.784F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F, KeyframeAnimations.degreeVec(24.897F, 5.061F, -0.784F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.65F, KeyframeAnimations.degreeVec(24.897F, 5.061F, -0.784F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.675F, KeyframeAnimations.degreeVec(23.603F, 5.208F, -0.739F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(20.535F, 5.535F, -0.625F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.725F, KeyframeAnimations.degreeVec(16.91F, 5.864F, -0.489F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(13.934F, 6.014F, -0.42F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.775F, KeyframeAnimations.degreeVec(11.515F, 6.151F, -0.466F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(8.998F, 6.528F, -0.586F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.825F, KeyframeAnimations.degreeVec(6.744F, 7.099F, -0.753F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.85F, KeyframeAnimations.degreeVec(5.116F, 7.816F, -0.935F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F, KeyframeAnimations.degreeVec(3.695F, 8.633F, -1.108F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.degreeVec(1.937F, 9.503F, -1.249F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.925F, KeyframeAnimations.degreeVec(0.013F, 10.379F, -1.348F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95F, KeyframeAnimations.degreeVec(-1.91F, 11.213F, -1.403F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.975F, KeyframeAnimations.degreeVec(-3.672F, 11.953F, -1.419F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.0F, KeyframeAnimations.degreeVec(-5.118F, 12.548F, -1.411F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.025F, KeyframeAnimations.degreeVec(-6.097F, 12.945F, -1.395F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.05F, KeyframeAnimations.degreeVec(-6.457F, 13.089F, -1.387F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.075F, KeyframeAnimations.degreeVec(-5.434F, 12.033F, -1.433F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.1F, KeyframeAnimations.degreeVec(-2.623F, 9.272F, -1.406F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.125F, KeyframeAnimations.degreeVec(1.556F, 5.407F, -1.008F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.15F, KeyframeAnimations.degreeVec(6.499F, 1.001F, -0.044F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.175F, KeyframeAnimations.degreeVec(11.425F, -3.425F, 1.457F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.2F, KeyframeAnimations.degreeVec(15.564F, -7.337F, 3.207F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.225F, KeyframeAnimations.degreeVec(18.331F, -10.149F, 4.697F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.25F, KeyframeAnimations.degreeVec(19.334F, -11.226F, 5.318F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.275F, KeyframeAnimations.degreeVec(18.778F, -10.755F, 5.083F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.3F, KeyframeAnimations.degreeVec(17.326F, -9.587F, 4.52F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.325F, KeyframeAnimations.degreeVec(15.306F, -8.085F, 3.836F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.degreeVec(13.095F, -6.601F, 3.187F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.375F, KeyframeAnimations.degreeVec(11.111F, -5.469F, 2.651F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.degreeVec(9.794F, -5.019F, 2.256F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.425F, KeyframeAnimations.degreeVec(8.735F, -4.802F, 1.9F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.45F, KeyframeAnimations.degreeVec(7.333F, -4.23F, 1.492F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.475F, KeyframeAnimations.degreeVec(5.732F, -3.424F, 1.079F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.degreeVec(4.079F, -2.502F, 0.704F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.525F, KeyframeAnimations.degreeVec(2.525F, -1.583F, 0.398F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.55F, KeyframeAnimations.degreeVec(1.224F, -0.781F, 0.177F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.575F, KeyframeAnimations.degreeVec(0.331F, -0.215F, 0.045F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createBomberThrowChannel3() {
        return new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.025F, KeyframeAnimations.posVec(0.0F, -0.008F, -0.01F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.05F, KeyframeAnimations.posVec(0.0F, -0.03F, -0.039F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.075F, KeyframeAnimations.posVec(-0.001F, -0.063F, -0.082F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.posVec(-0.004F, -0.106F, -0.136F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F, KeyframeAnimations.posVec(-0.008F, -0.154F, -0.197F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.posVec(-0.014F, -0.207F, -0.261F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.posVec(-0.021F, -0.26F, -0.326F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.posVec(-0.03F, -0.311F, -0.386F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.225F, KeyframeAnimations.posVec(-0.039F, -0.357F, -0.439F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F, KeyframeAnimations.posVec(-0.047F, -0.394F, -0.482F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.275F, KeyframeAnimations.posVec(-0.053F, -0.418F, -0.51F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.posVec(-0.055F, -0.427F, -0.52F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.325F, KeyframeAnimations.posVec(-0.059F, -0.429F, -0.539F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.posVec(-0.072F, -0.435F, -0.586F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F, KeyframeAnimations.posVec(-0.091F, -0.443F, -0.646F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.posVec(-0.111F, -0.451F, -0.706F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.425F, KeyframeAnimations.posVec(-0.129F, -0.459F, -0.752F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.posVec(-0.136F, -0.462F, -0.77F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.475F, KeyframeAnimations.posVec(-0.136F, -0.462F, -0.77F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.posVec(-0.136F, -0.462F, -0.77F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.posVec(-0.136F, -0.462F, -0.77F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.55F, KeyframeAnimations.posVec(-0.136F, -0.462F, -0.77F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.575F, KeyframeAnimations.posVec(-0.136F, -0.462F, -0.77F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.posVec(-0.136F, -0.462F, -0.77F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F, KeyframeAnimations.posVec(-0.136F, -0.462F, -0.77F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.65F, KeyframeAnimations.posVec(-0.136F, -0.462F, -0.77F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.675F, KeyframeAnimations.posVec(-0.128F, -0.451F, -0.703F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.posVec(-0.108F, -0.432F, -0.556F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.725F, KeyframeAnimations.posVec(-0.084F, -0.417F, -0.408F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F, KeyframeAnimations.posVec(-0.073F, -0.412F, -0.341F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.775F, KeyframeAnimations.posVec(-0.075F, -0.399F, -0.307F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.posVec(-0.082F, -0.364F, -0.211F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.825F, KeyframeAnimations.posVec(-0.09F, -0.311F, -0.068F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.85F, KeyframeAnimations.posVec(-0.095F, -0.246F, 0.111F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F, KeyframeAnimations.posVec(-0.095F, -0.175F, 0.312F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.posVec(-0.088F, -0.102F, 0.524F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.925F, KeyframeAnimations.posVec(-0.075F, -0.032F, 0.733F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95F, KeyframeAnimations.posVec(-0.056F, 0.033F, 0.927F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.975F, KeyframeAnimations.posVec(-0.034F, 0.088F, 1.096F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.0F, KeyframeAnimations.posVec(-0.014F, 0.132F, 1.229F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.025F, KeyframeAnimations.posVec(0.001F, 0.16F, 1.316F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.05F, KeyframeAnimations.posVec(0.007F, 0.17F, 1.348F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.075F, KeyframeAnimations.posVec(-0.02F, 0.141F, 1.198F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.1F, KeyframeAnimations.posVec(-0.068F, 0.063F, 0.79F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.125F, KeyframeAnimations.posVec(-0.08F, -0.054F, 0.189F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.15F, KeyframeAnimations.posVec(-0.008F, -0.205F, -0.518F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.175F, KeyframeAnimations.posVec(0.157F, -0.376F, -1.222F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.2F, KeyframeAnimations.posVec(0.374F, -0.547F, -1.816F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.225F, KeyframeAnimations.posVec(0.565F, -0.682F, -2.217F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.25F, KeyframeAnimations.posVec(0.645F, -0.736F, -2.364F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.275F, KeyframeAnimations.posVec(0.611F, -0.716F, -2.269F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.3F, KeyframeAnimations.posVec(0.529F, -0.666F, -2.029F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.325F, KeyframeAnimations.posVec(0.432F, -0.599F, -1.71F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.posVec(0.343F, -0.526F, -1.385F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.375F, KeyframeAnimations.posVec(0.275F, -0.455F, -1.131F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.posVec(0.234F, -0.388F, -1.029F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.425F, KeyframeAnimations.posVec(0.2F, -0.321F, -0.986F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.45F, KeyframeAnimations.posVec(0.157F, -0.252F, -0.87F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.475F, KeyframeAnimations.posVec(0.112F, -0.185F, -0.706F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.posVec(0.071F, -0.124F, -0.517F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.525F, KeyframeAnimations.posVec(0.039F, -0.073F, -0.328F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.55F, KeyframeAnimations.posVec(0.016F, -0.034F, -0.162F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.575F, KeyframeAnimations.posVec(0.004F, -0.009F, -0.045F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.6F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createBomberThrowChannel4() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.025F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.05F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.075F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.225F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.275F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.325F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.425F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.475F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.55F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.575F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.65F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.675F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.725F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.775F, KeyframeAnimations.degreeVec(-0.275F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(-1.037F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.825F, KeyframeAnimations.degreeVec(-2.187F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.85F, KeyframeAnimations.degreeVec(-3.63F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F, KeyframeAnimations.degreeVec(-5.266F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.degreeVec(-7.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.925F, KeyframeAnimations.degreeVec(-8.734F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95F, KeyframeAnimations.degreeVec(-10.37F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.975F, KeyframeAnimations.degreeVec(-11.812F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.0F, KeyframeAnimations.degreeVec(-12.963F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.025F, KeyframeAnimations.degreeVec(-13.725F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.05F, KeyframeAnimations.degreeVec(-14.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.075F, KeyframeAnimations.degreeVec(-13.656F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.1F, KeyframeAnimations.degreeVec(-12.75F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.125F, KeyframeAnimations.degreeVec(-11.469F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.15F, KeyframeAnimations.degreeVec(-10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.175F, KeyframeAnimations.degreeVec(-8.531F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.2F, KeyframeAnimations.degreeVec(-7.25F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.225F, KeyframeAnimations.degreeVec(-6.344F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.25F, KeyframeAnimations.degreeVec(-6.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.275F, KeyframeAnimations.degreeVec(-5.913F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.3F, KeyframeAnimations.degreeVec(-5.668F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.325F, KeyframeAnimations.degreeVec(-5.292F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.degreeVec(-4.81F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.375F, KeyframeAnimations.degreeVec(-4.251F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.degreeVec(-3.638F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.425F, KeyframeAnimations.degreeVec(-3.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.45F, KeyframeAnimations.degreeVec(-2.362F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.475F, KeyframeAnimations.degreeVec(-1.749F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.degreeVec(-1.19F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.525F, KeyframeAnimations.degreeVec(-0.708F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.55F, KeyframeAnimations.degreeVec(-0.332F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.575F, KeyframeAnimations.degreeVec(-0.087F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createBomberThrowChannel5() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.025F, KeyframeAnimations.degreeVec(-0.856F, 0.725F, -0.215F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.05F, KeyframeAnimations.degreeVec(-3.228F, 2.732F, -0.797F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.075F, KeyframeAnimations.degreeVec(-6.821F, 5.777F, -1.642F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(-11.337F, 9.614F, -2.644F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F, KeyframeAnimations.degreeVec(-16.47F, 13.992F, -3.706F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(-21.906F, 18.656F, -4.745F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.degreeVec(-27.329F, 23.344F, -5.695F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(-32.421F, 27.79F, -6.504F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.225F, KeyframeAnimations.degreeVec(-36.875F, 31.721F, -7.141F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(-40.398F, 34.866F, -7.594F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.275F, KeyframeAnimations.degreeVec(-42.711F, 36.952F, -7.863F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(-43.543F, 37.707F, -7.954F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.325F, KeyframeAnimations.degreeVec(-46.26F, 39.948F, -8.305F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(-52.968F, 45.556F, -9.081F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F, KeyframeAnimations.degreeVec(-61.431F, 52.856F, -9.805F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(-69.394F, 60.154F, -10.01F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.425F, KeyframeAnimations.degreeVec(-74.892F, 65.755F, -9.536F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.degreeVec(-76.833F, 67.987F, -9.089F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.475F, KeyframeAnimations.degreeVec(-79.512F, 67.987F, -9.089F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(-76.833F, 67.987F, -9.089F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(-70.366F, 67.987F, -9.089F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.55F, KeyframeAnimations.degreeVec(-76.833F, 67.987F, -9.089F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.575F, KeyframeAnimations.degreeVec(-83.3F, 67.987F, -9.089F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(-76.833F, 67.987F, -9.089F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F, KeyframeAnimations.degreeVec(-74.155F, 67.987F, -9.089F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.65F, KeyframeAnimations.degreeVec(-76.833F, 67.987F, -9.089F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.675F, KeyframeAnimations.degreeVec(-70.483F, 61.9F, -10.497F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(-52.844F, 48.464F, -9.787F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.725F, KeyframeAnimations.degreeVec(-33.202F, 35.135F, -6.899F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(-23.973F, 29.131F, -5.232F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.775F, KeyframeAnimations.degreeVec(-22.178F, 28.691F, -6.076F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(-17.489F, 27.527F, -8.277F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.825F, KeyframeAnimations.degreeVec(-10.955F, 25.845F, -11.314F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.85F, KeyframeAnimations.degreeVec(-3.62F, 23.869F, -14.67F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F, KeyframeAnimations.degreeVec(3.485F, 21.873F, -17.881F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.degreeVec(9.334F, 20.204F, -20.574F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.925F, KeyframeAnimations.degreeVec(12.906F, 19.279F, -22.485F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95F, KeyframeAnimations.degreeVec(13.179F, 19.558F, -23.446F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.975F, KeyframeAnimations.degreeVec(12.241F, 20.474F, -24.079F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.0F, KeyframeAnimations.degreeVec(12.683F, 21.095F, -24.992F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.025F, KeyframeAnimations.degreeVec(14.255F, 21.375F, -26.035F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.05F, KeyframeAnimations.degreeVec(16.723F, 21.29F, -27.057F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.075F, KeyframeAnimations.degreeVec(21.145F, 19.463F, -27.518F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.1F, KeyframeAnimations.degreeVec(27.931F, 15.19F, -27.151F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.125F, KeyframeAnimations.degreeVec(35.801F, 9.393F, -26.243F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.15F, KeyframeAnimations.degreeVec(43.421F, 2.869F, -25.008F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.175F, KeyframeAnimations.degreeVec(49.371F, -3.722F, -23.335F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.2F, KeyframeAnimations.degreeVec(52.673F, -9.795F, -21.224F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.225F, KeyframeAnimations.degreeVec(52.763F, -14.556F, -18.889F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.25F, KeyframeAnimations.degreeVec(49.285F, -16.939F, -16.461F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.275F, KeyframeAnimations.degreeVec(43.048F, -17.014F, -13.966F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.3F, KeyframeAnimations.degreeVec(35.749F, -15.885F, -11.483F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.325F, KeyframeAnimations.degreeVec(28.498F, -13.957F, -9.252F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.degreeVec(22.282F, -11.768F, -7.503F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.375F, KeyframeAnimations.degreeVec(17.967F, -9.958F, -6.441F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.degreeVec(16.349F, -9.208F, -6.255F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.425F, KeyframeAnimations.degreeVec(15.593F, -8.848F, -6.222F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.45F, KeyframeAnimations.degreeVec(13.622F, -7.884F, -5.615F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.475F, KeyframeAnimations.degreeVec(10.891F, -6.479F, -4.62F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.degreeVec(7.843F, -4.813F, -3.416F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.525F, KeyframeAnimations.degreeVec(4.884F, -3.091F, -2.18F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.55F, KeyframeAnimations.degreeVec(2.378F, -1.545F, -1.084F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.575F, KeyframeAnimations.degreeVec(0.647F, -0.428F, -0.3F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createBomberThrowChannel6() {
        return new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.025F, KeyframeAnimations.posVec(0.0F, -0.008F, -0.014F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.05F, KeyframeAnimations.posVec(0.0F, -0.03F, -0.054F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.075F, KeyframeAnimations.posVec(-0.001F, -0.063F, -0.115F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.posVec(-0.004F, -0.105F, -0.19F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F, KeyframeAnimations.posVec(-0.009F, -0.154F, -0.276F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.posVec(-0.015F, -0.205F, -0.366F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.posVec(-0.023F, -0.258F, -0.456F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.posVec(-0.033F, -0.308F, -0.542F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.225F, KeyframeAnimations.posVec(-0.043F, -0.353F, -0.616F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F, KeyframeAnimations.posVec(-0.052F, -0.389F, -0.676F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.275F, KeyframeAnimations.posVec(-0.058F, -0.413F, -0.715F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.posVec(-0.06F, -0.422F, -0.729F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.325F, KeyframeAnimations.posVec(-0.066F, -0.424F, -0.76F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.posVec(-0.08F, -0.428F, -0.836F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F, KeyframeAnimations.posVec(-0.102F, -0.434F, -0.935F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.posVec(-0.126F, -0.441F, -1.032F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.425F, KeyframeAnimations.posVec(-0.146F, -0.447F, -1.107F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.posVec(-0.154F, -0.449F, -1.137F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.475F, KeyframeAnimations.posVec(-0.154F, -0.449F, -1.137F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.posVec(-0.154F, -0.449F, -1.137F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.posVec(-0.154F, -0.449F, -1.137F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.55F, KeyframeAnimations.posVec(-0.154F, -0.449F, -1.137F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.575F, KeyframeAnimations.posVec(-0.154F, -0.449F, -1.137F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.posVec(-0.154F, -0.449F, -1.137F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F, KeyframeAnimations.posVec(-0.154F, -0.449F, -1.137F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.65F, KeyframeAnimations.posVec(-0.154F, -0.449F, -1.137F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.675F, KeyframeAnimations.posVec(-0.151F, -0.441F, -1.1F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.posVec(-0.142F, -0.426F, -1.017F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.725F, KeyframeAnimations.posVec(-0.13F, -0.414F, -0.934F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F, KeyframeAnimations.posVec(-0.124F, -0.41F, -0.897F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.775F, KeyframeAnimations.posVec(-0.129F, -0.394F, -0.88F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.posVec(-0.143F, -0.351F, -0.834F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.825F, KeyframeAnimations.posVec(-0.163F, -0.286F, -0.765F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.85F, KeyframeAnimations.posVec(-0.187F, -0.207F, -0.678F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F, KeyframeAnimations.posVec(-0.212F, -0.119F, -0.58F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.posVec(-0.235F, -0.028F, -0.478F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.925F, KeyframeAnimations.posVec(-0.256F, 0.061F, -0.376F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95F, KeyframeAnimations.posVec(-0.273F, 0.143F, -0.282F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.975F, KeyframeAnimations.posVec(-0.285F, 0.213F, -0.199F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.0F, KeyframeAnimations.posVec(-0.295F, 0.268F, -0.135F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.025F, KeyframeAnimations.posVec(-0.3F, 0.304F, -0.092F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.05F, KeyframeAnimations.posVec(-0.302F, 0.317F, -0.077F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.075F, KeyframeAnimations.posVec(-0.277F, 0.277F, -0.118F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.1F, KeyframeAnimations.posVec(-0.211F, 0.168F, -0.229F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.125F, KeyframeAnimations.posVec(-0.118F, 0.002F, -0.391F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.15F, KeyframeAnimations.posVec(-0.008F, -0.204F, -0.579F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.175F, KeyframeAnimations.posVec(0.104F, -0.428F, -0.762F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.2F, KeyframeAnimations.posVec(0.202F, -0.637F, -0.913F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.225F, KeyframeAnimations.posVec(0.269F, -0.794F, -1.012F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.25F, KeyframeAnimations.posVec(0.294F, -0.855F, -1.047F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.275F, KeyframeAnimations.posVec(0.283F, -0.836F, -1.003F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.3F, KeyframeAnimations.posVec(0.258F, -0.786F, -0.891F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.325F, KeyframeAnimations.posVec(0.226F, -0.718F, -0.741F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.posVec(0.193F, -0.64F, -0.589F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.375F, KeyframeAnimations.posVec(0.164F, -0.558F, -0.47F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.posVec(0.14F, -0.477F, -0.422F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.425F, KeyframeAnimations.posVec(0.117F, -0.394F, -0.404F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.45F, KeyframeAnimations.posVec(0.092F, -0.31F, -0.357F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.475F, KeyframeAnimations.posVec(0.068F, -0.228F, -0.29F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.posVec(0.045F, -0.154F, -0.212F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.525F, KeyframeAnimations.posVec(0.026F, -0.091F, -0.135F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.55F, KeyframeAnimations.posVec(0.012F, -0.042F, -0.066F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.575F, KeyframeAnimations.posVec(0.003F, -0.011F, -0.018F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.6F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createBomberThrowChannel7() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.025F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.05F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.075F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.225F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.275F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.325F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.425F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.475F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.55F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.575F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.65F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.675F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.725F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.775F, KeyframeAnimations.degreeVec(0.236F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(0.889F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.825F, KeyframeAnimations.degreeVec(1.875F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.85F, KeyframeAnimations.degreeVec(3.111F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F, KeyframeAnimations.degreeVec(4.514F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.degreeVec(6.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.925F, KeyframeAnimations.degreeVec(7.486F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95F, KeyframeAnimations.degreeVec(8.889F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.975F, KeyframeAnimations.degreeVec(10.125F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.0F, KeyframeAnimations.degreeVec(11.111F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.025F, KeyframeAnimations.degreeVec(11.764F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.05F, KeyframeAnimations.degreeVec(12.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.075F, KeyframeAnimations.degreeVec(11.055F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.1F, KeyframeAnimations.degreeVec(8.562F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.125F, KeyframeAnimations.degreeVec(5.039F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.15F, KeyframeAnimations.degreeVec(1.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.175F, KeyframeAnimations.degreeVec(-3.039F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.2F, KeyframeAnimations.degreeVec(-6.562F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.225F, KeyframeAnimations.degreeVec(-9.055F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.25F, KeyframeAnimations.degreeVec(-10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.275F, KeyframeAnimations.degreeVec(-9.556F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.3F, KeyframeAnimations.degreeVec(-8.444F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.325F, KeyframeAnimations.degreeVec(-7.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.degreeVec(-5.556F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.375F, KeyframeAnimations.degreeVec(-4.444F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.degreeVec(-4.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.425F, KeyframeAnimations.degreeVec(-3.828F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.45F, KeyframeAnimations.degreeVec(-3.375F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.475F, KeyframeAnimations.degreeVec(-2.734F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.525F, KeyframeAnimations.degreeVec(-1.266F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.55F, KeyframeAnimations.degreeVec(-0.625F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.575F, KeyframeAnimations.degreeVec(-0.172F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createBomberThrowChannel8() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.025F, KeyframeAnimations.degreeVec(-0.708F, -0.354F, -0.001F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.05F, KeyframeAnimations.degreeVec(-2.667F, -1.333F, -0.014F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.075F, KeyframeAnimations.degreeVec(-5.624F, -2.812F, -0.061F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(-9.329F, -4.664F, -0.169F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F, KeyframeAnimations.degreeVec(-13.528F, -6.764F, -0.357F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(-17.967F, -8.983F, -0.631F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.degreeVec(-22.394F, -11.197F, -0.985F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(-26.558F, -13.279F, -1.393F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.225F, KeyframeAnimations.degreeVec(-30.214F, -15.108F, -1.813F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(-33.119F, -16.561F, -2.189F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.275F, KeyframeAnimations.degreeVec(-35.037F, -17.52F, -2.459F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(-35.729F, -17.867F, -2.56F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.325F, KeyframeAnimations.degreeVec(-35.658F, -17.618F, -2.657F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(-35.483F, -17.014F, -2.902F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F, KeyframeAnimations.degreeVec(-35.262F, -16.263F, -3.229F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(-35.048F, -15.577F, -3.569F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.425F, KeyframeAnimations.degreeVec(-34.886F, -15.171F, -3.855F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.degreeVec(-34.811F, -15.263F, -4.014F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.475F, KeyframeAnimations.degreeVec(-34.62F, -15.683F, -4.085F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(-34.148F, -16.104F, -4.155F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(-33.488F, -16.506F, -4.224F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.55F, KeyframeAnimations.degreeVec(-32.736F, -16.875F, -4.286F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.575F, KeyframeAnimations.degreeVec(-31.985F, -17.191F, -4.34F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(-31.332F, -17.439F, -4.383F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F, KeyframeAnimations.degreeVec(-30.871F, -17.6F, -4.41F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.65F, KeyframeAnimations.degreeVec(-30.696F, -17.657F, -4.42F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.675F, KeyframeAnimations.degreeVec(-30.928F, -16.784F, -3.937F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(-31.399F, -14.836F, -2.943F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.725F, KeyframeAnimations.degreeVec(-31.822F, -12.854F, -2.042F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(-32.001F, -11.943F, -1.662F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.775F, KeyframeAnimations.degreeVec(-35.592F, -11.075F, -1.737F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(-45.515F, -8.679F, -1.973F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.825F, KeyframeAnimations.degreeVec(-60.494F, -5.068F, -2.41F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.85F, KeyframeAnimations.degreeVec(-79.269F, -0.561F, -3.09F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F, KeyframeAnimations.degreeVec(-100.598F, 4.521F, -4.043F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.degreeVec(-123.258F, 9.858F, -5.27F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.925F, KeyframeAnimations.degreeVec(-146.024F, 15.136F, -6.74F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95F, KeyframeAnimations.degreeVec(-167.654F, 20.051F, -8.375F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.975F, KeyframeAnimations.degreeVec(-186.864F, 24.319F, -10.042F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.0F, KeyframeAnimations.degreeVec(-202.316F, 27.673F, -11.546F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.025F, KeyframeAnimations.degreeVec(-212.619F, 29.865F, -12.635F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.05F, KeyframeAnimations.degreeVec(-216.362F, 30.652F, -13.049F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.075F, KeyframeAnimations.degreeVec(-208.025F, 28.13F, -11.999F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.1F, KeyframeAnimations.degreeVec(-186.381F, 21.374F, -9.548F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.125F, KeyframeAnimations.degreeVec(-156.408F, 11.605F, -6.7F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.15F, KeyframeAnimations.degreeVec(-122.647F, 0.171F, -4.081F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.175F, KeyframeAnimations.degreeVec(-89.256F, -11.449F, -1.983F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.2F, KeyframeAnimations.degreeVec(-60.247F, -21.697F, -0.519F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.225F, KeyframeAnimations.degreeVec(-39.707F, -28.989F, 0.305F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.25F, KeyframeAnimations.degreeVec(-31.895F, -31.763F, 0.566F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.275F, KeyframeAnimations.degreeVec(-30.67F, -30.752F, 0.684F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.3F, KeyframeAnimations.degreeVec(-27.578F, -28.176F, 0.947F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.325F, KeyframeAnimations.degreeVec(-23.501F, -24.717F, 1.216F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.degreeVec(-19.367F, -21.07F, 1.389F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.375F, KeyframeAnimations.degreeVec(-16.155F, -17.94F, 1.411F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.degreeVec(-14.876F, -16.041F, 1.27F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.425F, KeyframeAnimations.degreeVec(-14.265F, -14.553F, 1.07F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.45F, KeyframeAnimations.degreeVec(-12.603F, -12.363F, 0.885F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.475F, KeyframeAnimations.degreeVec(-10.228F, -9.746F, 0.698F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.degreeVec(-7.491F, -6.981F, 0.508F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.525F, KeyframeAnimations.degreeVec(-4.744F, -4.344F, 0.322F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.55F, KeyframeAnimations.degreeVec(-2.344F, -2.116F, 0.159F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.575F, KeyframeAnimations.degreeVec(-0.645F, -0.575F, 0.043F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createBomberThrowChannel9() {
        return new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.025F, KeyframeAnimations.posVec(0.0F, -0.008F, -0.002F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.05F, KeyframeAnimations.posVec(0.0F, -0.03F, -0.008F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.075F, KeyframeAnimations.posVec(-0.001F, -0.063F, -0.016F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.posVec(-0.002F, -0.105F, -0.027F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F, KeyframeAnimations.posVec(-0.004F, -0.154F, -0.039F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.posVec(-0.007F, -0.205F, -0.052F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.posVec(-0.011F, -0.258F, -0.065F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.posVec(-0.015F, -0.308F, -0.077F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.225F, KeyframeAnimations.posVec(-0.019F, -0.353F, -0.087F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F, KeyframeAnimations.posVec(-0.023F, -0.389F, -0.095F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.275F, KeyframeAnimations.posVec(-0.026F, -0.413F, -0.1F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.posVec(-0.027F, -0.422F, -0.102F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.325F, KeyframeAnimations.posVec(-0.029F, -0.424F, -0.102F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.posVec(-0.035F, -0.428F, -0.101F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F, KeyframeAnimations.posVec(-0.043F, -0.434F, -0.1F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.posVec(-0.052F, -0.441F, -0.098F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.425F, KeyframeAnimations.posVec(-0.06F, -0.447F, -0.096F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.posVec(-0.063F, -0.449F, -0.095F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.475F, KeyframeAnimations.posVec(-0.063F, -0.449F, -0.095F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.posVec(-0.063F, -0.449F, -0.095F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.posVec(-0.063F, -0.449F, -0.095F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.55F, KeyframeAnimations.posVec(-0.063F, -0.449F, -0.095F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.575F, KeyframeAnimations.posVec(-0.063F, -0.449F, -0.095F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.posVec(-0.063F, -0.449F, -0.095F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F, KeyframeAnimations.posVec(-0.063F, -0.449F, -0.095F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.65F, KeyframeAnimations.posVec(-0.063F, -0.449F, -0.095F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.675F, KeyframeAnimations.posVec(-0.054F, -0.441F, -0.026F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.posVec(-0.031F, -0.426F, 0.128F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.725F, KeyframeAnimations.posVec(-0.005F, -0.414F, 0.281F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F, KeyframeAnimations.posVec(0.008F, -0.41F, 0.351F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.775F, KeyframeAnimations.posVec(0.008F, -0.4F, 0.396F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.posVec(0.012F, -0.373F, 0.519F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.825F, KeyframeAnimations.posVec(0.02F, -0.334F, 0.706F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.85F, KeyframeAnimations.posVec(0.035F, -0.285F, 0.938F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F, KeyframeAnimations.posVec(0.06F, -0.231F, 1.201F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.posVec(0.094F, -0.176F, 1.476F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.925F, KeyframeAnimations.posVec(0.136F, -0.122F, 1.748F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95F, KeyframeAnimations.posVec(0.183F, -0.072F, 2.002F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.975F, KeyframeAnimations.posVec(0.231F, -0.029F, 2.223F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.0F, KeyframeAnimations.posVec(0.272F, 0.005F, 2.398F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.025F, KeyframeAnimations.posVec(0.302F, 0.027F, 2.512F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.05F, KeyframeAnimations.posVec(0.313F, 0.035F, 2.553F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.075F, KeyframeAnimations.posVec(0.246F, 0.015F, 2.316F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.1F, KeyframeAnimations.posVec(0.102F, -0.037F, 1.675F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.125F, KeyframeAnimations.posVec(-0.01F, -0.111F, 0.734F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.15F, KeyframeAnimations.posVec(-0.004F, -0.204F, -0.37F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.175F, KeyframeAnimations.posVec(0.148F, -0.313F, -1.474F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.2F, KeyframeAnimations.posVec(0.397F, -0.428F, -2.415F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.225F, KeyframeAnimations.posVec(0.635F, -0.524F, -3.058F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.25F, KeyframeAnimations.posVec(0.738F, -0.564F, -3.295F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.275F, KeyframeAnimations.posVec(0.694F, -0.547F, -3.164F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.3F, KeyframeAnimations.posVec(0.588F, -0.506F, -2.833F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.325F, KeyframeAnimations.posVec(0.465F, -0.452F, -2.395F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.posVec(0.355F, -0.395F, -1.95F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.375F, KeyframeAnimations.posVec(0.276F, -0.34F, -1.604F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.posVec(0.234F, -0.289F, -1.464F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.425F, KeyframeAnimations.posVec(0.203F, -0.239F, -1.402F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.45F, KeyframeAnimations.posVec(0.158F, -0.188F, -1.238F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.475F, KeyframeAnimations.posVec(0.111F, -0.137F, -1.004F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.posVec(0.068F, -0.092F, -0.735F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.525F, KeyframeAnimations.posVec(0.035F, -0.054F, -0.466F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.55F, KeyframeAnimations.posVec(0.014F, -0.025F, -0.23F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.575F, KeyframeAnimations.posVec(0.003F, -0.006F, -0.063F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.6F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createBomberThrowChannel10() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.025F, KeyframeAnimations.degreeVec(0.118F, 0.118F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.05F, KeyframeAnimations.degreeVec(0.444F, 0.444F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.075F, KeyframeAnimations.degreeVec(0.937F, 0.937F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.degreeVec(1.556F, 1.556F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F, KeyframeAnimations.degreeVec(2.257F, 2.257F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(3.0F, 3.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.degreeVec(3.743F, 3.743F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.degreeVec(4.444F, 4.444F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.225F, KeyframeAnimations.degreeVec(5.062F, 5.062F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(5.556F, 5.556F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.275F, KeyframeAnimations.degreeVec(5.882F, 5.882F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.degreeVec(6.0F, 6.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.325F, KeyframeAnimations.degreeVec(6.222F, 6.296F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(6.778F, 7.037F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F, KeyframeAnimations.degreeVec(7.5F, 8.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.degreeVec(8.222F, 8.963F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.425F, KeyframeAnimations.degreeVec(8.778F, 9.704F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.475F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.55F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.575F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.65F, KeyframeAnimations.degreeVec(9.0F, 10.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.675F, KeyframeAnimations.degreeVec(8.219F, 10.312F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.degreeVec(6.5F, 11.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.725F, KeyframeAnimations.degreeVec(4.781F, 11.687F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(4.0F, 12.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.775F, KeyframeAnimations.degreeVec(3.784F, 12.275F, -0.059F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.degreeVec(3.185F, 13.037F, -0.222F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.825F, KeyframeAnimations.degreeVec(2.281F, 14.187F, -0.469F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.85F, KeyframeAnimations.degreeVec(1.148F, 15.63F, -0.778F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F, KeyframeAnimations.degreeVec(-0.138F, 17.266F, -1.128F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.degreeVec(-1.5F, 19.0F, -1.5F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.925F, KeyframeAnimations.degreeVec(-2.862F, 20.734F, -1.872F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95F, KeyframeAnimations.degreeVec(-4.148F, 22.37F, -2.222F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.975F, KeyframeAnimations.degreeVec(-5.281F, 23.812F, -2.531F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.0F, KeyframeAnimations.degreeVec(-6.185F, 24.963F, -2.778F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.025F, KeyframeAnimations.degreeVec(-6.784F, 25.725F, -2.941F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.05F, KeyframeAnimations.degreeVec(-7.0F, 26.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.075F, KeyframeAnimations.degreeVec(-6.184F, 23.938F, -2.742F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.1F, KeyframeAnimations.degreeVec(-4.031F, 18.5F, -2.062F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.125F, KeyframeAnimations.degreeVec(-0.988F, 10.813F, -1.102F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.15F, KeyframeAnimations.degreeVec(2.5F, 2.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.175F, KeyframeAnimations.degreeVec(5.988F, -6.813F, 1.102F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.2F, KeyframeAnimations.degreeVec(9.031F, -14.5F, 2.062F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.225F, KeyframeAnimations.degreeVec(11.184F, -19.938F, 2.742F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.25F, KeyframeAnimations.degreeVec(12.0F, -22.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.275F, KeyframeAnimations.degreeVec(11.481F, -21.111F, 2.956F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.3F, KeyframeAnimations.degreeVec(10.185F, -18.889F, 2.834F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.325F, KeyframeAnimations.degreeVec(8.5F, -16.0F, 2.646F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.degreeVec(6.815F, -13.111F, 2.405F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.375F, KeyframeAnimations.degreeVec(5.519F, -10.889F, 2.125F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.degreeVec(5.0F, -10.0F, 1.819F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.425F, KeyframeAnimations.degreeVec(4.785F, -9.57F, 1.5F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.45F, KeyframeAnimations.degreeVec(4.219F, -8.438F, 1.181F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.475F, KeyframeAnimations.degreeVec(3.418F, -6.836F, 0.875F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.degreeVec(2.5F, -5.0F, 0.595F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.525F, KeyframeAnimations.degreeVec(1.582F, -3.164F, 0.354F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.55F, KeyframeAnimations.degreeVec(0.781F, -1.563F, 0.166F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.575F, KeyframeAnimations.degreeVec(0.215F, -0.43F, 0.044F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationChannel createBomberThrowChannel11() {
        return new AnimationChannel(AnimationChannel.Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.025F, KeyframeAnimations.posVec(0.0F, -0.008F, 0.01F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.05F, KeyframeAnimations.posVec(0.0F, -0.029F, 0.039F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.075F, KeyframeAnimations.posVec(0.001F, -0.062F, 0.082F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.1F, KeyframeAnimations.posVec(0.004F, -0.101F, 0.136F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.125F, KeyframeAnimations.posVec(0.009F, -0.146F, 0.197F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.15F, KeyframeAnimations.posVec(0.015F, -0.192F, 0.261F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.175F, KeyframeAnimations.posVec(0.023F, -0.237F, 0.326F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.2F, KeyframeAnimations.posVec(0.033F, -0.278F, 0.386F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.225F, KeyframeAnimations.posVec(0.043F, -0.314F, 0.439F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.25F, KeyframeAnimations.posVec(0.052F, -0.342F, 0.481F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.275F, KeyframeAnimations.posVec(0.058F, -0.361F, 0.509F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.3F, KeyframeAnimations.posVec(0.06F, -0.367F, 0.519F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.325F, KeyframeAnimations.posVec(0.065F, -0.365F, 0.537F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.35F, KeyframeAnimations.posVec(0.079F, -0.358F, 0.58F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.375F, KeyframeAnimations.posVec(0.099F, -0.349F, 0.636F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.4F, KeyframeAnimations.posVec(0.121F, -0.338F, 0.692F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.425F, KeyframeAnimations.posVec(0.14F, -0.33F, 0.734F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.45F, KeyframeAnimations.posVec(0.148F, -0.326F, 0.751F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.475F, KeyframeAnimations.posVec(0.148F, -0.326F, 0.751F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.5F, KeyframeAnimations.posVec(0.148F, -0.326F, 0.751F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.525F, KeyframeAnimations.posVec(0.148F, -0.326F, 0.751F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.55F, KeyframeAnimations.posVec(0.148F, -0.326F, 0.751F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.575F, KeyframeAnimations.posVec(0.148F, -0.326F, 0.751F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.6F, KeyframeAnimations.posVec(0.148F, -0.326F, 0.751F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.625F, KeyframeAnimations.posVec(0.148F, -0.326F, 0.751F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.65F, KeyframeAnimations.posVec(0.148F, -0.326F, 0.751F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.675F, KeyframeAnimations.posVec(0.137F, -0.338F, 0.665F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.7F, KeyframeAnimations.posVec(0.111F, -0.361F, 0.476F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.725F, KeyframeAnimations.posVec(0.081F, -0.379F, 0.287F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.75F, KeyframeAnimations.posVec(0.065F, -0.385F, 0.201F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.775F, KeyframeAnimations.posVec(0.067F, -0.374F, 0.19F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.8F, KeyframeAnimations.posVec(0.073F, -0.342F, 0.158F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.825F, KeyframeAnimations.posVec(0.077F, -0.293F, 0.111F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.85F, KeyframeAnimations.posVec(0.077F, -0.229F, 0.054F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.875F, KeyframeAnimations.posVec(0.069F, -0.154F, -0.01F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.9F, KeyframeAnimations.posVec(0.051F, -0.072F, -0.074F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.925F, KeyframeAnimations.posVec(0.024F, 0.012F, -0.135F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.95F, KeyframeAnimations.posVec(-0.009F, 0.094F, -0.189F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(0.975F, KeyframeAnimations.posVec(-0.045F, 0.168F, -0.234F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.0F, KeyframeAnimations.posVec(-0.078F, 0.228F, -0.267F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.025F, KeyframeAnimations.posVec(-0.102F, 0.268F, -0.288F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.05F, KeyframeAnimations.posVec(-0.111F, 0.283F, -0.296F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.075F, KeyframeAnimations.posVec(-0.064F, 0.239F, -0.291F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.1F, KeyframeAnimations.posVec(0.029F, 0.123F, -0.261F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.125F, KeyframeAnimations.posVec(0.078F, -0.033F, -0.185F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.15F, KeyframeAnimations.posVec(0.009F, -0.194F, -0.073F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.175F, KeyframeAnimations.posVec(-0.196F, -0.331F, 0.036F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.2F, KeyframeAnimations.posVec(-0.481F, -0.423F, 0.106F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.225F, KeyframeAnimations.posVec(-0.739F, -0.471F, 0.129F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.25F, KeyframeAnimations.posVec(-0.848F, -0.485F, 0.131F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.275F, KeyframeAnimations.posVec(-0.801F, -0.489F, 0.134F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.3F, KeyframeAnimations.posVec(-0.69F, -0.495F, 0.135F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.325F, KeyframeAnimations.posVec(-0.558F, -0.49F, 0.128F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.35F, KeyframeAnimations.posVec(-0.438F, -0.468F, 0.113F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.375F, KeyframeAnimations.posVec(-0.349F, -0.426F, 0.096F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.4F, KeyframeAnimations.posVec(-0.296F, -0.366F, 0.089F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.425F, KeyframeAnimations.posVec(-0.254F, -0.301F, 0.086F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.45F, KeyframeAnimations.posVec(-0.199F, -0.238F, 0.077F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.475F, KeyframeAnimations.posVec(-0.141F, -0.178F, 0.064F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.5F, KeyframeAnimations.posVec(-0.089F, -0.123F, 0.048F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.525F, KeyframeAnimations.posVec(-0.048F, -0.075F, 0.031F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.55F, KeyframeAnimations.posVec(-0.02F, -0.036F, 0.015F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.575F, KeyframeAnimations.posVec(-0.005F, -0.009F, 0.004F), AnimationChannel.Interpolations.CATMULLROM),
            new Keyframe(1.6F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)
            );
    }

    private static AnimationDefinition createSpearThrow() {
        return AnimationDefinition.Builder.withLength(0.8F)
            .addAnimation("right_arm", createSpearThrowArmRotation())
            .addAnimation("right_arm", createSpearThrowArmPosition())
            .addAnimation("head", createSpearThrowHeadRotation())
            .build();
    }

    private static AnimationChannel createSpearThrowArmRotation() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            kf(0.0F, 0, 0, 0, false), kf(0.1F, -60, 0, 0, false),
            kf(0.25F, -140, 0, 0, false), kf(0.45F, -150, 0, 0, false),
            kf(0.6F, -40, 0, 0, true), kf(0.8F, 0, 0, 0, true));
    }

    private static AnimationChannel createSpearThrowArmPosition() {
        return new AnimationChannel(AnimationChannel.Targets.POSITION,
            pos(0.0F, 0, 0, 0, false), pos(0.25F, 0, 0, 0.3F, false),
            pos(0.45F, 0, 0, 0.35F, false), pos(0.8F, 0, 0, 0, true));
    }

    private static AnimationChannel createSpearThrowHeadRotation() {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION,
            kf(0.0F, 0, 0, 0, false), kf(0.25F, -5, 0, 0, false),
            kf(0.45F, -10, 0, 0, false), kf(0.8F, 0, 0, 0, true));
    }

    private static Keyframe kf(float time, float x, float y, float z, boolean catmullrom) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(-x, -y, z),
            catmullrom ? Interpolations.CATMULLROM : Interpolations.LINEAR);
    }

    private static Keyframe pos(float time, float x, float y, float z, boolean catmullrom) {
        return new Keyframe(time, KeyframeAnimations.posVec(-x, y, z),
            catmullrom ? Interpolations.CATMULLROM : Interpolations.LINEAR);
    }
}
