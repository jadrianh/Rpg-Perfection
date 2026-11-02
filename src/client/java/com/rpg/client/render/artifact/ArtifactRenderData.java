package com.rpg.client.render.artifact;

import net.minecraft.client.renderer.item.ItemStackRenderState;

public record ArtifactRenderData(ItemStackRenderState lanternState) {
    public boolean hasLantern() {
        return lanternState != null && !lanternState.isEmpty();
    }
}
