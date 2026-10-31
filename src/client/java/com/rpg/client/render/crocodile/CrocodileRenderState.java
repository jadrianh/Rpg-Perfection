package com.rpg.client.render.crocodile;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

@Environment(EnvType.CLIENT)
public class CrocodileRenderState extends LivingEntityRenderState {
    public int entityId;
    public boolean isDesert;
    public boolean isCrowned;
    public boolean isSitting;
    public boolean isBaby;
    public float baskingProgress;
    public float swimProgress;
    public float grabProgress;
    public int baskingType;

    public final AnimationState lungeAnimationState = new AnimationState();
    public final AnimationState deathRollAnimationState = new AnimationState();
}
