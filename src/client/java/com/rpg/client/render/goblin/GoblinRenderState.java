package com.rpg.client.render.goblin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/** Estado de render de los goblins: animaciones originales y arma como malla. */
@Environment(EnvType.CLIENT)
public class GoblinRenderState extends HoldingEntityRenderState {

    public boolean isLeader;
    public int skin;
    public boolean isBowAiming;
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState throwAnimationState = new AnimationState();
}
