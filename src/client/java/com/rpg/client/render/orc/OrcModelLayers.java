package com.rpg.client.render.orc;

import com.rpg.RpgPerfection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public final class OrcModelLayers {
    public static final ModelLayerLocation ORC = layer("orc");

    private OrcModelLayers() {
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "orc/" + name), "main"
        );
    }
}
