package com.rpg.client.render.wanderingeye;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

@Environment(EnvType.CLIENT)
public class WanderingEyeRenderState extends LivingEntityRenderState {
    public final AnimationState flyAnimationState = new AnimationState();
}