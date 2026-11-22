package com.rpg.client.render.cave;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

@Environment(EnvType.CLIENT)
public class RatRenderState extends LivingEntityRenderState {
    public int variantId = 0;
    public boolean isPassenger = false;
}
