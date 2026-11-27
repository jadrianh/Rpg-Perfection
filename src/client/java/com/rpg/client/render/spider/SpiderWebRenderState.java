package com.rpg.client.render.spider;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.AnimationState;

@Environment(EnvType.CLIENT)
public class SpiderWebRenderState extends EntityRenderState {
    public final AnimationState webDieAnimationState = new AnimationState();
}
