package com.rpg.client.render.illager;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationChannel.Interpolations;
import net.minecraft.client.animation.AnimationChannel.Targets;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

@Environment(EnvType.CLIENT)
public class EnchanterAnimations {

    public static final AnimationDefinition CASTING = AnimationDefinition.Builder.withLength(6.0F).looping()
        .addAnimation("arms", new AnimationChannel(Targets.SCALE,
            new Keyframe(0.0F, KeyframeAnimations.scaleVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
        ))
        .addAnimation("leftArm", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(6.3668F, 0.0F, -135.0F), Interpolations.LINEAR)
        ))
        .addAnimation("leftArm", new AnimationChannel(Targets.SCALE,
            new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), Interpolations.LINEAR)
        ))
        .addAnimation("rightArm", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(6.3668F, 0.0F, 135.0F), Interpolations.LINEAR)
        ))
        .addAnimation("rightArm", new AnimationChannel(Targets.SCALE,
            new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), Interpolations.LINEAR)
        ))
        .addAnimation("left", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, -20.0F, 0.0F), Interpolations.LINEAR)
        ))
        .addAnimation("left", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(1.0F, 0.0F, -6.0F), Interpolations.LINEAR),
            new Keyframe(4.0F, KeyframeAnimations.posVec(1.0F, 2.0F, -6.0F), Interpolations.LINEAR),
            new Keyframe(6.0F, KeyframeAnimations.posVec(1.0F, 0.0F, -6.0F), Interpolations.LINEAR)
        ))
        .addAnimation("right", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 20.0F, 0.0F), Interpolations.LINEAR)
        ))
        .addAnimation("right", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(-2.0F, 0.0F, -4.0F), Interpolations.LINEAR),
            new Keyframe(4.0F, KeyframeAnimations.posVec(-2.0F, 2.0F, -4.0F), Interpolations.LINEAR),
            new Keyframe(6.0F, KeyframeAnimations.posVec(-2.0F, 0.0F, -4.0F), Interpolations.LINEAR)
        ))
        .addAnimation("book", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(40.0F, 0.0F, 0.0F), Interpolations.LINEAR)
        ))
        .addAnimation("book", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 8.0F, -5.0F), Interpolations.LINEAR)
        ))
        .build();

    public static final AnimationDefinition GENERAL = AnimationDefinition.Builder.withLength(0.0F).looping()
        .addAnimation("arms", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(-55.47F, 0.0F, 0.0F), Interpolations.LINEAR)
        ))
        .addAnimation("arms", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -3.0F, -1.0F), Interpolations.LINEAR)
        ))
        .addAnimation("arms", new AnimationChannel(Targets.SCALE,
            new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), Interpolations.LINEAR)
        ))
        .addAnimation("leftArm", new AnimationChannel(Targets.SCALE,
            new Keyframe(0.0F, KeyframeAnimations.scaleVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
        ))
        .addAnimation("rightArm", new AnimationChannel(Targets.SCALE,
            new Keyframe(0.0F, KeyframeAnimations.scaleVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)
        ))
        .addAnimation("right", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 0.0F), Interpolations.LINEAR)
        ))
        .addAnimation("right", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 6.0F, -4.0F), Interpolations.LINEAR)
        ))
        .addAnimation("left", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(-30.0F, 180.0F, 0.0F), Interpolations.LINEAR)
        ))
        .addAnimation("left", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(1.0F, 5.0F, -4.0F), Interpolations.LINEAR)
        ))
        .build();
}
