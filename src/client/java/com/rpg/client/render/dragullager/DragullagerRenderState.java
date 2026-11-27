package com.rpg.client.render.dragullager;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

@Environment(EnvType.CLIENT)
public class DragullagerRenderState extends LivingEntityRenderState {
    public boolean isAttacking;
}
