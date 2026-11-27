package com.rpg.client.render.balloon;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

@Environment(EnvType.CLIENT)
public class TreasureBalloonRenderState extends LivingEntityRenderState {
    public int rarity = 1;
    public boolean isPopped = false;
    public final AnimationState idleAnimationState = new AnimationState();
}
