package com.rpg.client.render.goblin;

import com.rpg.RpgPerfection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;

/** Capas de modelo vanilla de las cuatro variantes goblin. */
@Environment(EnvType.CLIENT)
public final class GoblinModelLayers {

    public static final ModelLayerLocation GOBLIN = layer("goblin");
    public static final ModelLayerLocation SPEAR_GOBLIN = layer("spear_goblin");
    public static final ModelLayerLocation GOBLIN_RANGER = layer("goblin_ranger");
    public static final ModelLayerLocation BOMBER_GOBLIN = layer("bomber_goblin");

    private GoblinModelLayers() {
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "goblin/" + name), "main"
        );
    }
}
