package com.rpg.client.render.backpack;

import net.minecraft.resources.Identifier;

public record BackpackRenderData(
    Identifier cosmetic,
    double horizontalDelta,
    float walkAnimationPos,
    float ageInTicks,
    boolean visible
) {
    public static final BackpackRenderData EMPTY = new BackpackRenderData(null, 0.0, 0.0F, 0.0F, false);
}
