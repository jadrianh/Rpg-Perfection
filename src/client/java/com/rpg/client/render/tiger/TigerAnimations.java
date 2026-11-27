package com.rpg.client.render.tiger;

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
public class TigerAnimations {

    public static final AnimationDefinition TIGER_PAW_R = Builder.withLength(0.75F)
        .addAnimation("head", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(10, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(35, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(35, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("tail", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(10, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(50, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(50, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("tail2", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(10, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(10, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("body", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.posVec(0, 0, 3), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.posVec(0, -3, -3), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.posVec(0, -3, -3), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("body", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(-30, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(-30, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("armleft", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(-20, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(-30, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(10, 0, -10), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("armleft", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.posVec(0, 1, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("armright", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(-20, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(-70, 0, 20), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(-40, 0, -20), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("armright", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.posVec(0, 1, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.posVec(-1, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("legleft", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(30, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(30, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("legright", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(30, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(30, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .build();

    public static final AnimationDefinition TIGER_PAW_L = Builder.withLength(0.75F)
        .addAnimation("head", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(10, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(35, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(35, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("tail", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(10, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(50, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(50, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("tail2", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(10, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(10, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("body", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.posVec(0, 0, 3), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.posVec(0, -3, -3), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.posVec(0, -3, -3), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("body", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(-30, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(-30, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("armleft", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(-20, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(-70, 0, -20), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(-40, 0, 10), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("armleft", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.posVec(0, 1, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.posVec(1, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("armright", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(-20, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(-30, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(10, 0, 20), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("armright", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.posVec(0, 1, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("legleft", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(30, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(30, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("legright", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.40F, KeyframeAnimations.degreeVec(30, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(30, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .build();

    public static final AnimationDefinition TIGER_TAIL_FLICK = Builder.withLength(2.25F)
        .addAnimation("tail", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(10, 0, 30), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(10, 0, -30), Interpolations.LINEAR),
            new Keyframe(1.25F, KeyframeAnimations.degreeVec(10, 0, 30), Interpolations.LINEAR),
            new Keyframe(1.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(2.25F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("tail2", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(10, 0, 20), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(10, 0, -20), Interpolations.LINEAR),
            new Keyframe(1.25F, KeyframeAnimations.degreeVec(10, 0, 20), Interpolations.LINEAR),
            new Keyframe(1.75F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(2.25F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .build();

    public static final AnimationDefinition TIGER_LEAP = Builder.withLength(1.0F)
        .addAnimation("body", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.posVec(0, 1, 3), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.posVec(0, -5, 4), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.posVec(0, -5, 4), Interpolations.LINEAR),
            new Keyframe(1.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("body", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(10, 0, 0), Interpolations.LINEAR),
            new Keyframe(1.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("head", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.posVec(0, 2, 0), Interpolations.LINEAR),
            new Keyframe(1.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("head", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(-15, 0, 0), Interpolations.LINEAR),
            new Keyframe(1.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("armleft", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(-50, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(-60, 0, -30), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(-60, 0, -30), Interpolations.LINEAR),
            new Keyframe(1.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("armleft", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.posVec(0, 1, 2), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.posVec(1, -1, 1), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.posVec(1, -1, 1), Interpolations.LINEAR),
            new Keyframe(1.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("armright", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(-50, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(-60, 0, 30), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(-60, 0, 30), Interpolations.LINEAR),
            new Keyframe(1.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("armright", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.posVec(0, 1, 2), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.posVec(-1, -1, 1), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.posVec(-1, -1, 1), Interpolations.LINEAR),
            new Keyframe(1.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("legleft", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(-20, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(30, 0, -10), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(30, 0, -10), Interpolations.LINEAR),
            new Keyframe(1.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("legleft", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.posVec(0, -4, -1), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.posVec(0, -4, -1), Interpolations.LINEAR),
            new Keyframe(1.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("legright", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(-20, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(30, 0, 10), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(30, 0, 10), Interpolations.LINEAR),
            new Keyframe(1.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("legright", new AnimationChannel(Targets.POSITION,
            new Keyframe(0.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.posVec(0, -4, -1), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.posVec(0, -4, -1), Interpolations.LINEAR),
            new Keyframe(1.0F, KeyframeAnimations.posVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("tail", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.25F, KeyframeAnimations.degreeVec(10, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(90, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(90, 0, 0), Interpolations.LINEAR),
            new Keyframe(1.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .addAnimation("tail2", new AnimationChannel(Targets.ROTATION,
            new Keyframe(0.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.50F, KeyframeAnimations.degreeVec(-10, 0, 0), Interpolations.LINEAR),
            new Keyframe(0.75F, KeyframeAnimations.degreeVec(-10, 0, 0), Interpolations.LINEAR),
            new Keyframe(1.0F, KeyframeAnimations.degreeVec(0, 0, 0), Interpolations.LINEAR)
        ))
        .build();
}
