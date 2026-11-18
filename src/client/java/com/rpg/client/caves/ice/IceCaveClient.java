package com.rpg.client.caves.ice;

import com.rpg.caves.registry.IceCaveEntities;
import com.rpg.client.render.caves.ice.*;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRenderers;

@Environment(EnvType.CLIENT)
public class IceCaveClient {

    public static void init() {
        EntityRenderers.register(IceCaveEntities.FROZEN_CREEPER, FrozenCreeperRenderer::new);
        EntityRenderers.register(IceCaveEntities.BLEAK_ZOMBIE, BleakZombieRenderer::new);
        EntityRenderers.register(IceCaveEntities.PALE_SPIDER, PaleSpiderRenderer::new);
        EntityRenderers.register(IceCaveEntities.YAK, YakRenderer::new);
    }
}
