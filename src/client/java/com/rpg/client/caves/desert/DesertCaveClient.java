package com.rpg.client.caves.desert;

import com.rpg.caves.registry.DesertCaveEntities;
import com.rpg.client.render.caves.desert.DesertCreeperModel;
import com.rpg.client.render.caves.desert.DesertCreeperRenderer;
import com.rpg.client.render.tiger.ModModelLayers;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;

@Environment(EnvType.CLIENT)
public class DesertCaveClient {

    public static void init() {
        ModelLayerRegistry.registerModelLayer(ModModelLayers.DESERT_CREEPER, DesertCreeperModel::createBodyLayer);
        EntityRenderers.register(DesertCaveEntities.DESERT_CREEPER, DesertCreeperRenderer::new);
    }
}
