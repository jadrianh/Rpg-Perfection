package com.rpg.client.caves.ice;

import com.rpg.caves.registry.IceCaveEntities;
import com.rpg.client.render.caves.ice.*;
import com.rpg.client.render.tiger.ModModelLayers;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;

@Environment(EnvType.CLIENT)
public class IceCaveClient {

    public static void init() {
        ModelLayerRegistry.registerModelLayer(ModModelLayers.SNOWY_CREEPER, SnowyCreeperModel::createBodyLayer);
        EntityRenderers.register(IceCaveEntities.SNOWY_CREEPER, SnowyCreeperRenderer::new);
        EntityRenderers.register(IceCaveEntities.BLEAK_ZOMBIE, BleakZombieRenderer::new);
        EntityRenderers.register(IceCaveEntities.PALE_SPIDER, PaleSpiderRenderer::new);
        EntityRenderers.register(IceCaveEntities.YAK, YakRenderer::new);
    }
}
