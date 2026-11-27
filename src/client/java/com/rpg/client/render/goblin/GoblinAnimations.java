package com.rpg.client.render.goblin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationChannel.Interpolations;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.AnimationDefinition.Builder;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/** Animaciones originales exportadas desde los .bbmodel de Blockbench. */
@Environment(EnvType.CLIENT)
public final class GoblinAnimations {

    private GoblinAnimations() {
    }

    public static final AnimationDefinition WALK = Builder.withLength(0.8F)
        .looping()
        .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            kf(0.0F, 0, 0, 0, true), kf(0.1F, 24.75F, 0, 0, true), kf(0.2F, 35, 0, 0, true),
            kf(0.3F, 24.75F, 0, 0, true), kf(0.4F, 0, 0, 0, true), kf(0.5F, -24.75F, 0, 0, true),
            kf(0.6F, -35, 0, 0, true), kf(0.7F, -24.75F, 0, 0, true), kf(0.8F, 0, 0, 0, true)))
        .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            kf(0.0F, 0, 0, -3, true), kf(0.1F, -21.21F, 0, -3, true), kf(0.2F, -30, 0, -3, true),
            kf(0.3F, -21.21F, 0, -3, true), kf(0.4F, 0, 0, -3, true), kf(0.5F, 21.21F, 0, -3, true),
            kf(0.6F, 30, 0, -3, true), kf(0.7F, 21.21F, 0, -3, true), kf(0.8F, 0, 0, -3, true)))
        .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            kf(0.0F, 0, 0, 0, true), kf(0.1F, -24.75F, 0, 0, true), kf(0.2F, -35, 0, 0, true),
            kf(0.3F, -24.75F, 0, 0, true), kf(0.4F, 0, 0, 0, true), kf(0.5F, 24.75F, 0, 0, true),
            kf(0.6F, 35, 0, 0, true), kf(0.7F, 24.75F, 0, 0, true), kf(0.8F, 0, 0, 0, true)))
        .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            kf(0.0F, 0, 0, 3, true), kf(0.1F, 21.21F, 0, 3, true), kf(0.2F, 30, 0, 3, true),
            kf(0.3F, 21.21F, 0, 3, true), kf(0.4F, 0, 0, 3, true), kf(0.5F, -21.21F, 0, 3, true),
            kf(0.6F, -30, 0, 3, true), kf(0.7F, -21.21F, 0, 3, true), kf(0.8F, 0, 0, 3, true)))
        .build();

    /** Ataque original del goblin común (los .bbmodel de las otras variantes no lo definen). */
    public static final AnimationDefinition ATTACK = Builder.withLength(0.5F)
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            kf(0.0F, 0, 0, 0, false), kf(0.125F, 2, -6, 0, false),
            kf(0.2F, -4, 0.5F, 0, false), kf(0.25F, -11, 5, 0, false),
            kf(0.375F, -5, 2, 0, true), kf(0.5F, 0, 0, 0, true)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
            pos(0.0F, 0, 0, 0, false), pos(0.125F, -0.018F, -0.003F, 0.174F, false),
            pos(0.2F, -0.003F, -0.012F, -0.349F, false),
            pos(0.25F, -0.053F, -0.037F, -0.607F, false),
            pos(0.375F, -0.009F, -0.007F, -0.262F, true), pos(0.5F, 0, 0, 0, true)))
        .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            kf(0.0F, 0, 0, 0, false), kf(0.125F, 2, -6, 0, false),
            kf(0.2F, -4, 0.5F, 0, false), kf(0.25F, -7, 5, 0, false),
            kf(0.375F, -3, 2, 0, true), kf(0.5F, 0, 0, 0, true)))
        .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
            pos(0.0F, 0, 0, 0, false), pos(0.125F, 0.002F, -0.002F, -0.175F, false),
            pos(0.2F, -0.002F, -0.01F, -0.253F, false),
            pos(0.25F, -0.031F, -0.03F, -0.224F, false),
            pos(0.375F, -0.005F, -0.005F, -0.105F, true), pos(0.5F, 0, 0, 0, true)))
        .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            kf(0.0F, 0, 0, 0, false), kf(0.125F, 120.448F, -11.327F, -14.415F, false),
            kf(0.2F, 61.966F, 2.004F, -7.124F, false),
            kf(0.25F, 30.147F, 9.657F, -10.766F, false),
            kf(0.375F, 11.859F, 4.781F, -4.161F, true), kf(0.5F, 0, 0, 0, true)))
        .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
            pos(0.0F, 0, 0, 0, false), pos(0.125F, -0.031F, -0.002F, 0.452F, false),
            pos(0.2F, -0.003F, -0.01F, -0.305F, false),
            pos(0.25F, -0.054F, -0.03F, -0.747F, false),
            pos(0.375F, -0.009F, -0.005F, -0.314F, true), pos(0.5F, 0, 0, 0, true)))
        .build();

    public static final AnimationDefinition THROW = Builder.withLength(0.6F)
        .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            kf(0.0F, 0, 0, 0, false), kf(0.1F, -90, 0, 0, false),
            kf(0.3F, -120, 0, 0, false), kf(0.5F, -30, 0, 0, true),
            kf(0.6F, 0, 0, 0, true)))
        .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
            pos(0.0F, 0, 0, 0, false), pos(0.3F, 0, 0, 0.2F, false),
            pos(0.6F, 0, 0, 0, true)))
        .build();

    public static final AnimationDefinition THROW_SPEAR = Builder.withLength(0.8F)
        .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            kf(0.0F, 0, 0, 0, false), kf(0.1F, -60, 0, 0, false),
            kf(0.25F, -140, 0, 0, false), kf(0.45F, -150, 0, 0, false),
            kf(0.6F, -40, 0, 0, true), kf(0.8F, 0, 0, 0, true)))
        .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
            pos(0.0F, 0, 0, 0, false), pos(0.25F, 0, 0, 0.3F, false),
            pos(0.45F, 0, 0, 0.35F, false), pos(0.8F, 0, 0, 0, true)))
        .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
            kf(0.0F, 0, 0, 0, false), kf(0.25F, -5, 0, 0, false),
            kf(0.45F, -10, 0, 0, false), kf(0.8F, 0, 0, 0, true)))
        .build();

    /**
     * Blockbench -> Java: X e Y se invierten, Z se conserva.
     * Los valores de los keyframes están en grados del .bbmodel.
     */
    private static Keyframe kf(float time, float x, float y, float z, boolean catmullrom) {
        return new Keyframe(time, KeyframeAnimations.degreeVec(-x, -y, z),
            catmullrom ? Interpolations.CATMULLROM : Interpolations.LINEAR);
    }

    /**
     * Los valores de posición del .bbmodel ya están en bloques. posVec() invierte Y,
     * así que pasamos X negado e Y original para obtener (-x, -y, z) en Java.
     */
    private static Keyframe pos(float time, float x, float y, float z, boolean catmullrom) {
        return new Keyframe(time, KeyframeAnimations.posVec(-x, y, z),
            catmullrom ? Interpolations.CATMULLROM : Interpolations.LINEAR);
    }
}
