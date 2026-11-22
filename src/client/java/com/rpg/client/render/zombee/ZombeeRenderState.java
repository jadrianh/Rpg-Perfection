package com.rpg.client.render.zombee;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;

@Environment(EnvType.CLIENT)
public class ZombeeRenderState extends ArmedEntityRenderState {
    public boolean hasHiveHelmet = true;
    public float ageInTicks;
}
