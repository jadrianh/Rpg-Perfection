package com.rpg.client.render.bear;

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
public class GrizzlyBearAnimations {

    // Zarpazo derecho en 4 patas: limpio, rápido y natural
    public static final AnimationDefinition BEAR_SWIPE_R = Builder.withLength(0.50F)
        .addAnimation("body", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(0, -6, 0), Interpolations.LINEAR),
            new Keyframe(0.30F, KeyframeAnimations.degreeVec(0, 6, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("head", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(4, -8, 0), Interpolations.LINEAR),
            new Keyframe(0.30F, KeyframeAnimations.degreeVec(4, 6, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("right_arm", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(-35, 10, 15), Interpolations.LINEAR),
            new Keyframe(0.30F, KeyframeAnimations.degreeVec(45, -20, -10), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .build();

    // Zarpazo izquierdo en 4 patas
    public static final AnimationDefinition BEAR_SWIPE_L = Builder.withLength(0.50F)
        .addAnimation("body", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(0, 6, 0), Interpolations.LINEAR),
            new Keyframe(0.30F, KeyframeAnimations.degreeVec(0, -6, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("head", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(4, 8, 0), Interpolations.LINEAR),
            new Keyframe(0.30F, KeyframeAnimations.degreeVec(4, -6, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("left_arm", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(-35, -10, -15), Interpolations.LINEAR),
            new Keyframe(0.30F, KeyframeAnimations.degreeVec(45, 20, 10), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .build();

    // Ataque bípedo de aplastamiento: se alza en 2 patas, deja caer todo su peso y garras, y regresa a 4 patas
    public static final AnimationDefinition BEAR_MAUL = Builder.withLength(0.90F)
        .addAnimation("body", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.35F, KeyframeAnimations.posVec(0, 7, -2), Interpolations.LINEAR),
            new Keyframe(0.55F, KeyframeAnimations.posVec(0, -2, -4), Interpolations.LINEAR),
            new Keyframe(0.90F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("body", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(-65, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.55F, KeyframeAnimations.degreeVec(15, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.90F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("head", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(65, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.55F, KeyframeAnimations.degreeVec(-10, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.90F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("left_arm", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(75, 15, -10), Interpolations.LINEAR),
            new Keyframe(0.55F, KeyframeAnimations.degreeVec(-40, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.90F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("right_arm", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(75, -15, 10), Interpolations.LINEAR),
            new Keyframe(0.55F, KeyframeAnimations.degreeVec(-40, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.90F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("left_leg", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(65, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.55F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.90F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("right_leg", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.35F, KeyframeAnimations.degreeVec(65, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.55F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.90F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .build();

    // Olfateo
    public static final AnimationDefinition BEAR_SNIFF = Builder.withLength(0.50F)
        .addAnimation("head", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.15F, KeyframeAnimations.degreeVec(-10, 5, 0), Interpolations.LINEAR),
            new Keyframe(0.30F, KeyframeAnimations.degreeVec(20, -3, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .build();
}
