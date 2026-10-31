package com.rpg.client.render.crocodile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationChannel.Interpolations;
import net.minecraft.client.animation.AnimationChannel.Targets;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.AnimationDefinition.Builder;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

@Environment(EnvType.CLIENT)
public class CrocodileAnimations {

    public static final AnimationDefinition CROCODILE_LUNGE = Builder.withLength(1.15F)
        .addAnimation("body", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.10F, KeyframeAnimations.posVec(0, 0, 2), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.posVec(0, 0, -14), Interpolations.LINEAR),
            new Keyframe(0.65F, KeyframeAnimations.posVec(0, 0, 3), Interpolations.LINEAR),
            new Keyframe(1.15F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("head", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.10F, KeyframeAnimations.degreeVec(-55, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(-15, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.65F, KeyframeAnimations.degreeVec(-10, 0, 0), Interpolations.LINEAR),
            new Keyframe(1.15F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("jaw", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.10F, KeyframeAnimations.degreeVec(60, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(20, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.65F, KeyframeAnimations.degreeVec(15, 0, 0), Interpolations.LINEAR),
            new Keyframe(1.15F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("right_arm", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.10F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(45, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("left_arm", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.10F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(45, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("right_leg", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.10F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(45, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("left_leg", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.10F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(45, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .build();

    public static final AnimationDefinition CROCODILE_DEATHROLL = Builder.withLength(2.0F)
        .addAnimation("body", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(1.5F, KeyframeAnimations.degreeVec(0, 0, -1080), Interpolations.LINEAR),
            new Keyframe(2.0F, KeyframeAnimations.degreeVec(0, 0, -1080), Interpolations.LINEAR)
        ))
        .build();
}
