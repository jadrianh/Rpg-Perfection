package com.rpg.client.render.spider;

import com.rpg.RpgPerfection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class SpiderModelLayers {
    public static final ModelLayerLocation SPIDER_WEB = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "spider_web"),
        "main"
    );

    public static final ModelLayerLocation SPIDER_WEB_PROJECTILE = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "spider_web_projectile"),
        "main"
    );
}
