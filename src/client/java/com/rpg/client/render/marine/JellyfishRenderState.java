package com.rpg.client.render.marine;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

@Environment(EnvType.CLIENT)
public class JellyfishRenderState extends LivingEntityRenderState {
    public int variant;
    public int entityId;
}
