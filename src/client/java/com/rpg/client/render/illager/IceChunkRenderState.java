package com.rpg.client.render.illager;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

@Environment(EnvType.CLIENT)
public class IceChunkRenderState extends EntityRenderState {
    public boolean isShaking;
    public int phase;
    public float ageInTicks;
}
