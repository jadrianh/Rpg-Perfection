package com.rpg.client.render.caves.ice;

import com.rpg.RpgPerfection;
import com.rpg.caves.entity.ice.YakEntity;
import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class YakRenderer extends AzEntityRenderer<YakEntity> {

    public static final Identifier GEO = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "geo/caves/ice/yak.geo.json"
    );
    public static final Identifier TEX = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/caves/ice/yak.png"
    );

    public YakRenderer(EntityRendererProvider.Context context) {
        super(createConfig(), context);
    }

    private static AzEntityRendererConfig<YakEntity> createConfig() {
        return AzEntityRendererConfig.<YakEntity>builder(
            entity -> GEO,
            entity -> TEX
        )
        .setAnimatorProvider(YakAnimator::new)
        .setShadowRadius(entity -> 1.0F)
        .build();
    }
}
