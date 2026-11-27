package com.rpg.client.render.tiger;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

@Environment(EnvType.CLIENT)
public class TigerRenderState extends LivingEntityRenderState {
    public float sitProgress;
    public float sleepProgress;
    public float stealthProgress;

    public boolean isWhite;
    public boolean isAngry;
    public boolean isSitting;
    public boolean isSleeping;
    public boolean isStealth;
    public boolean isRunning;

    public int entityId;
    public int blockLight;
    public int skyLight;

    public final AnimationState pawRightAnimationState = new AnimationState();
    public final AnimationState pawLeftAnimationState = new AnimationState();
    public final AnimationState tailFlickAnimationState = new AnimationState();
    public final AnimationState leapAnimationState = new AnimationState();
}
