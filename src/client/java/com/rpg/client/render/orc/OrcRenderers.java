package com.rpg.client.render.orc;

import com.rpg.registry.ModEntities;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;

@Environment(EnvType.CLIENT)
public final class OrcRenderers {

    private OrcRenderers() {
    }

    public static void register() {
        ModelLayerRegistry.registerModelLayer(
            OrcModelLayers.ORC, OrcModel::createBodyLayer
        );

        EntityRenderers.register(
            ModEntities.ORC,
            context -> new OrcRenderer(
                context,
                new OrcRenderer.ModelLayerLocationHolder(OrcModelLayers.ORC)
            )
        );
    }
}
