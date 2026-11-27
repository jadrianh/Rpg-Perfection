package com.rpg.client.render.bear;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

@Environment(EnvType.CLIENT)
public class GrizzlyBearRenderState extends HoldingEntityRenderState {
    public float sitProgress;

    public boolean isSitting;
    public boolean isHoneyed;
    public boolean isEating;
    public boolean isSnowy;
    public boolean isTame;

    public final AnimationState swipeRightAnimationState = new AnimationState();
    public final AnimationState swipeLeftAnimationState = new AnimationState();
    public final AnimationState maulAnimationState = new AnimationState();
}
