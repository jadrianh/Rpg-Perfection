package com.rpg.client.render.illager;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class EnchanterRenderState extends LivingEntityRenderState {
    public boolean isCasting;
    public final AnimationState castingAnimationState = new AnimationState();
    public final AnimationState generalAnimationState = new AnimationState();

    @Nullable
    public Vec3 attackTargetPosition;
    public Vec3 eyePosition = Vec3.ZERO;
    public float attackTime;
    public float attackScale = 1.0F;
}
